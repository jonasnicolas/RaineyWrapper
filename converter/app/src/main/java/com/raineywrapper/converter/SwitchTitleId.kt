package com.raineywrapper.converter

import java.io.File
import java.io.RandomAccessFile

/**
 * Switch title IDs are 16 hex digits. Scene dumps usually put the base ID in the
 * file name, e.g. "Game [010015100B514000][v0].xci". When the name has none,
 * read it from the NSP or XCI file table (a .cnmt.nca or ticket name).
 * Compressed .nsz / .xcz copies are left to the file name.
 */
object SwitchTitleId {
    private val ID = Regex("""(?i)(?<![0-9A-F])((?:0100|0400)[0-9A-F]{12})(?![0-9A-F])""")

    fun of(file: File): String? {
        fromName(file.name)?.let { return it }
        return try {
            when (file.ext) {
                "nsp" -> fromPartition(file, 0, "PFS0", entrySize = 0x18)
                "xci" -> fromXci(file)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun fromName(name: String): String? = ID.find(name)?.groupValues?.get(1)?.uppercase()

    private fun fromXci(file: File): String? {
        RandomAccessFile(file, "r").use { raf ->
            // Full dumps keep the card header at 0x1000; trimmed dumps start it at 0.
            for (header in longArrayOf(0x1000, 0x0)) {
                if (raf.length() < header + 0x138) continue
                raf.seek(header + 0x100)
                val magic = ByteArray(4).also { raf.readFully(it) }
                if (String(magic, Charsets.US_ASCII) != "HEAD") continue
                raf.seek(header + 0x130)
                val part = raf.readLongLe()
                fromPartition(file, part, "HFS0", entrySize = 0x40)?.let { return it }
            }
        }
        return null
    }

    private fun fromPartition(file: File, offset: Long, magic: String, entrySize: Int, depth: Int = 0): String? {
        if (depth > 2 || offset < 0) return null
        RandomAccessFile(file, "r").use { raf ->
            if (raf.length() < offset + 0x10) return null
            raf.seek(offset)
            val head = ByteArray(0x10).also { raf.readFully(it) }
            if (String(head, 0, 4, Charsets.US_ASCII) != magic) return null
            val count = head.u32(4)
            val strings = head.u32(8)
            if (count <= 0 || count > 4096 || strings <= 0 || strings > 1_000_000) return null
            val tableAt = offset + 0x10
            val stringAt = tableAt + count.toLong() * entrySize
            if (raf.length() < stringAt + strings) return null
            raf.seek(stringAt)
            val table = ByteArray(strings).also { raf.readFully(it) }
            val nested = mutableListOf<Long>()
            for (i in 0 until count) {
                raf.seek(tableAt + i.toLong() * entrySize)
                val entry = ByteArray(0x18).also { raf.readFully(it) }
                val dataOff = entry.u64(0)
                val nameOff = entry.u32(0x10)
                if (nameOff < 0 || nameOff >= table.size) continue
                val name = cString(table, nameOff)
                fromName(name)?.let { return it }
                if (magic == "HFS0" && name in setOf("secure", "normal", "update", "logo")) {
                    nested += offset + 0x10 + count.toLong() * entrySize + strings + dataOff
                }
            }
            for (child in nested) {
                fromPartition(file, child, "HFS0", entrySize = 0x40, depth = depth + 1)?.let { return it }
            }
        }
        return null
    }

    private fun cString(table: ByteArray, at: Int): String {
        var end = at
        while (end < table.size && table[end] != 0.toByte()) end++
        return String(table, at, end - at, Charsets.US_ASCII)
    }

    private fun ByteArray.u32(at: Int): Int =
        (this[at].toInt() and 0xFF) or
            ((this[at + 1].toInt() and 0xFF) shl 8) or
            ((this[at + 2].toInt() and 0xFF) shl 16) or
            ((this[at + 3].toInt() and 0xFF) shl 24)

    private fun ByteArray.u64(at: Int): Long {
        var v = 0L
        for (i in 0 until 8) v = v or ((this[at + i].toLong() and 0xFF) shl (8 * i))
        return v
    }

    private fun RandomAccessFile.readLongLe(): Long {
        val b = ByteArray(8).also { readFully(it) }
        return b.u64(0)
    }
}

/** Windows setup programs, not a game you can play. */
fun isWindowsInstaller(file: File): Boolean {
    if (file.ext != "exe") return false
    val name = file.name.lowercase()
    if (name == "setup.exe" || name == "install.exe" || name == "installer.exe") return true
    if (name.startsWith("setup") && name.endsWith(".exe")) return true
    if (name.startsWith("unins") && name.endsWith(".exe")) return true
    return name.startsWith("vcredist") || name.startsWith("vc_redist") ||
        name.startsWith("dxsetup") || name.startsWith("dotnetfx") ||
        name.startsWith("unitycrashhandler") || name.startsWith("crashreport")
}

const val INSTALLER_MESSAGE =
    "This is a Windows installer, not a game file.\n\n" +
        "Setup programs such as Setup.exe cannot be played. Install the game first, then pick the game's own .exe."
