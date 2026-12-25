package com.raineywrapper.converter

import android.content.Context
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.StatFs
import me.zhanghai.android.libarchive.Archive
import me.zhanghai.android.libarchive.ArchiveEntry
import me.zhanghai.android.libarchive.ArchiveException
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.zip.ZipFile

/** Archive types the converter can unpack, same idea as a .zip today. */
val ARCHIVE_EXTENSIONS = setOf("zip", "rar", "7z")

private val INSTALLER_EXE = Regex(
    """(?i)^(setup|install|unins\d*|vcredist.*|dxsetup|unitycrashhandler.*|crashreport.*|dotnetfx.*|vc_redist.*)(\.exe)?$""",
)

/**
 * Unpacks .zip / .rar / .7z into shared storage so disc games, multi-file sets and PC folders
 * can be converted the same way as loose files. Temporary leftovers are cleaned up by the caller.
 */
object Archives {
    private const val MARGIN = 150L shl 20

    fun isArchive(file: File) = file.ext in ARCHIVE_EXTENSIONS

    fun unpackDir(archive: File): File {
        val root = File(Environment.getExternalStorageDirectory(), "RaineyWrapper/unpacked")
        val stamp = "${archive.nameWithoutExtension}-${archive.length()}-${archive.lastModified()}"
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
        return File(root, stamp)
    }

    fun extract(context: Context, archive: File, dest: File, onProgress: (String, Float?) -> Unit) {
        if (!archive.canRead()) throw UserError("Can't read ${archive.name}.")
        dest.deleteRecursively()
        dest.mkdirs()
        val needed = estimatedUnpackedSize(archive) + MARGIN
        val free = StatFs(dest.absolutePath).availableBytes
        if (needed > 0 && free < needed) {
            dest.deleteRecursively()
            throw UserError(
                "Not enough free space to unpack ${archive.name}.\n\n" +
                    "Needs about ${formatSize(needed)}, ${formatSize(free)} available.",
            )
        }
        try {
            when (archive.ext) {
                "zip" -> extractZip(archive, dest, onProgress)
                "7z" -> extract7z(archive, dest, onProgress)
                "rar" -> extractRar(archive, dest, onProgress)
                else -> throw UserError("${archive.name}: .${archive.ext} archives aren't supported.")
            }
        } catch (e: UserError) {
            dest.deleteRecursively()
            throw e
        } catch (e: Exception) {
            dest.deleteRecursively()
            val message = e.message.orEmpty()
            if (message.contains("password", ignoreCase = true) || message.contains("encrypted", ignoreCase = true)) {
                throw UserError("${archive.name} is password-protected.\n\nExtract it yourself, then pick the game file.")
            }
            throw UserError("Couldn't unpack ${archive.name}: ${e.message ?: e.javaClass.simpleName}")
        }
        if (dest.walkTopDown().none { it.isFile }) {
            dest.deleteRecursively()
            throw UserError("${archive.name} is empty.")
        }
    }

    /** Picks the game file inside an unpacked archive: .cue/.gdi first, then a ROM, then a PC .exe. */
    fun findGame(context: Context, root: File, archiveName: String): File {
        val files = root.walkTopDown().filter { it.isFile && !it.name.startsWith(".") }.toList()
        val sheets = files.filter { it.ext == "cue" || it.ext == "gdi" }
        if (sheets.size == 1) return sheets.first()
        if (sheets.size > 1) {
            val named = sheets.firstOrNull { it.nameWithoutExtension.equals(File(archiveName).nameWithoutExtension, true) }
            return named ?: sheets.minBy { it.relativeTo(root).path.length }
        }

        val supported = Systems.supportedExtensions(context) - ARCHIVE_EXTENSIONS - "desktop"
        val roms = files.filter { it.ext in supported && it.ext !in TRACK_EXTENSIONS_FOR_ARCHIVES }
        if (roms.isNotEmpty()) return pickBest(roms, archiveName, root)

        val desktops = files.filter { it.ext == "desktop" }
        if (desktops.isNotEmpty()) return pickBest(desktops, archiveName, root)

        val exes = files.filter { it.ext == "exe" && !INSTALLER_EXE.matches(it.name) }
        if (exes.isNotEmpty()) return pickBest(exes, archiveName, root)
        val anyExe = files.filter { it.ext == "exe" }
        if (anyExe.isNotEmpty()) {
            throw UserError(
                "${archiveName} looks like a PC installer, not a game.\n\n" +
                    "Install the game first, then pick its .exe (the one you use to play).",
            )
        }
        throw UserError(
            "${archiveName} doesn't contain a supported game.\n\n" +
                "Arcade, DOS and Vita zips should stay packed: put them in a folder named arcade, dos or vita.",
        )
    }

    fun cleanup(dir: File?) {
        dir?.deleteRecursively()
        val root = File(Environment.getExternalStorageDirectory(), "RaineyWrapper/unpacked")
        if (root.isDirectory && root.listFiles().isNullOrEmpty()) root.delete()
    }

    private fun pickBest(files: List<File>, archiveName: String, root: File): File {
        val stem = File(archiveName).nameWithoutExtension
        return files.firstOrNull { it.nameWithoutExtension.equals(stem, true) }
            ?: files.minWith(compareBy<File> { it.relativeTo(root).path.count { ch -> ch == '/' } }.thenByDescending { it.length() })
    }

    private fun estimatedUnpackedSize(archive: File): Long = try {
        when (archive.ext) {
            "zip" -> ZipFile(archive).use { zip ->
                zip.entries().asSequence().filter { !it.isDirectory }.sumOf { it.size.coerceAtLeast(0) }
            }
            "7z" -> SevenZFile.builder().setFile(archive).get().use { seven ->
                seven.entries.sumOf { it.size.coerceAtLeast(0) }
            }
            "rar" -> rarUnpackedSize(archive)
            else -> archive.length() * 2
        }
    } catch (_: Exception) {
        archive.length() * 3
    }

    private fun extractZip(archive: File, dest: File, onProgress: (String, Float?) -> Unit) {
        ZipFile(archive).use { zip ->
            val entries = zip.entries().asSequence().filter { !it.isDirectory }.toList()
            val total = entries.sumOf { it.size.coerceAtLeast(0) }.coerceAtLeast(1)
            var done = 0L
            for (entry in entries) {
                val out = safeOutput(dest, entry.name)
                out.parentFile?.mkdirs()
                zip.getInputStream(entry).use { input ->
                    FileOutputStream(out).use { output ->
                        val buf = ByteArray(1 shl 16)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            done += n
                            onProgress("Unpacking ${archive.name}… ${formatSize(done)} of ${formatSize(total)}", done.toFloat() / total)
                        }
                    }
                }
            }
        }
    }

    private fun extract7z(archive: File, dest: File, onProgress: (String, Float?) -> Unit) {
        SevenZFile.builder().setFile(archive).setMaxMemoryLimitKiB(256 * 1024).get().use { seven ->
            val entries = seven.entries.filter { !it.isDirectory }
            val total = entries.sumOf { it.size.coerceAtLeast(0) }.coerceAtLeast(1)
            var done = 0L
            var entry = seven.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val out = safeOutput(dest, entry.name)
                    out.parentFile?.mkdirs()
                    FileOutputStream(out).use { output ->
                        val buf = ByteArray(1 shl 16)
                        while (true) {
                            val n = seven.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            done += n
                            onProgress("Unpacking ${archive.name}… ${formatSize(done)} of ${formatSize(total)}", done.toFloat() / total)
                        }
                    }
                }
                entry = seven.nextEntry
            }
        }
    }

    private fun extractRar(archive: File, dest: File, onProgress: (String, Float?) -> Unit) {
        ParcelFileDescriptor.open(archive, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            val handle = Archive.readNew()
            try {
                Archive.readSupportFilterAll(handle)
                Archive.readSupportFormatRar(handle)
                Archive.readSupportFormatRar5(handle)
                Archive.readOpenFd(handle, pfd.fd, 10240)
                if (Archive.readHasEncryptedEntries(handle) > 0) {
                    throw UserError("${archive.name} is password-protected.\n\nExtract it yourself, then pick the game file.")
                }
                var done = 0L
                val totalGuess = archive.length().coerceAtLeast(1)
                val buffer = ByteBuffer.allocateDirect(1 shl 16)
                while (true) {
                    val entry = Archive.readNextHeader(handle)
                    if (entry == 0L) break
                    if (ArchiveEntry.isEncrypted(entry) || ArchiveEntry.isDataEncrypted(entry)) {
                        throw UserError("${archive.name} is password-protected.\n\nExtract it yourself, then pick the game file.")
                    }
                    val name = ArchiveEntry.pathnameUtf8(entry)
                        ?: ArchiveEntry.pathname(entry)?.toString(Charsets.UTF_8)
                        ?: continue
                    val type = ArchiveEntry.filetype(entry)
                    if (type == ArchiveEntry.AE_IFDIR || name.endsWith("/")) {
                        safeOutput(dest, name).mkdirs()
                        continue
                    }
                    if (type != 0 && type != ArchiveEntry.AE_IFREG) {
                        Archive.readDataSkip(handle)
                        continue
                    }
                    val out = safeOutput(dest, name)
                    out.parentFile?.mkdirs()
                    FileOutputStream(out).use { output ->
                        while (true) {
                            buffer.clear()
                            Archive.readData(handle, buffer)
                            val n = buffer.position()
                            if (n <= 0) break
                            buffer.flip()
                            val bytes = ByteArray(n)
                            buffer.get(bytes)
                            output.write(bytes)
                            done += n
                            onProgress("Unpacking ${archive.name}… ${formatSize(done)}", (done.toFloat() / (done + totalGuess)).coerceAtMost(0.99f))
                        }
                    }
                }
                onProgress("Unpacked ${archive.name}", 1f)
            } catch (e: ArchiveException) {
                throw UserError("Couldn't unpack ${archive.name}: ${e.message ?: "RAR error"}")
            } finally {
                Archive.free(handle)
            }
        }
    }

    private fun rarUnpackedSize(archive: File): Long {
        var total = 0L
        ParcelFileDescriptor.open(archive, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            val handle = Archive.readNew()
            try {
                Archive.readSupportFilterAll(handle)
                Archive.readSupportFormatRar(handle)
                Archive.readSupportFormatRar5(handle)
                Archive.readOpenFd(handle, pfd.fd, 10240)
                while (true) {
                    val entry = Archive.readNextHeader(handle)
                    if (entry == 0L) break
                    if (ArchiveEntry.sizeIsSet(entry)) total += ArchiveEntry.size(entry).coerceAtLeast(0)
                    Archive.readDataSkip(handle)
                }
            } finally {
                Archive.free(handle)
            }
        }
        return total
    }

    /** Rejects zip-slip paths so an archive can't write outside [dest]. */
    private fun safeOutput(dest: File, entryName: String): File {
        val cleaned = entryName.replace('\\', '/').trimStart('/')
        if (cleaned.isEmpty() || cleaned.split('/').any { it == ".." }) {
            throw UserError("This archive contains an unsafe path and was not unpacked.")
        }
        val out = File(dest, cleaned).canonicalFile
        val root = dest.canonicalFile
        if (out != root && !out.path.startsWith(root.path + File.separator)) {
            throw UserError("This archive contains an unsafe path and was not unpacked.")
        }
        return out
    }
}

/** Track files that only make sense together with a .cue/.gdi sheet. */
private val TRACK_EXTENSIONS_FOR_ARCHIVES = setOf("bin", "img", "iso", "wav")
