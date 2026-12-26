package com.raineywrapper.converter

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Title, icon, system and storage mode for one ROM, then convert + install. */
class ConvertActivity : GamepadActivity() {

    companion object {
        const val EXTRA_ROM = "rom"
        private val IMAGE_EXTENSIONS = listOf("png", "jpg", "jpeg", "webp")
        private val IMAGE_FOLDERS = listOf("images", "covers", "boxart", "box art", "media/images", "media/covers", "media/box2dfront")
    }

    private lateinit var romFile: File
    private lateinit var pickedFile: File
    private lateinit var source: GameSource
    private lateinit var systems: List<GameSystem>
    private var image: File? = null
    private var busy = false
    private var previewJob: Job? = null
    private var unpackedDir: File? = null
    private var keepUnpacked = false
    private var showingSetup = false
    private var extractProgress: ProgressBar? = null
    private var extractStatus: TextView? = null

    private lateinit var form: LinearLayout
    private lateinit var iconView: ImageView
    private lateinit var iconNote: TextView
    private lateinit var titleInput: EditText
    private lateinit var systemSpinner: Spinner
    private lateinit var emulatorLabel: TextView
    private lateinit var emulatorSpinner: Spinner
    /** Installed emulator apps for the current external system (PS2), one per package. */
    private var installedEmulators: List<ExternalEmulator> = emptyList()
    private lateinit var embedRadio: RadioButton
    private lateinit var linkRadio: RadioButton
    private lateinit var info: TextView
    private lateinit var convertButton: Button
    private lateinit var progress: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var doneRow: LinearLayout

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val path = result.data?.getStringExtra(BrowserActivity.RESULT_PATH) ?: return@registerForActivityResult
        image = path.takeIf { it.isNotEmpty() }?.let(::File)
        refreshPreview()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pickedFile = File(intent.getStringExtra(EXTRA_ROM)!!)
        romFile = pickedFile
        systems = Systems.all(this)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!busy) finish()
            }
        })

        if (Archives.isArchive(pickedFile) && Systems.packedArchiveSystem(this, pickedFile) == null) {
            unpackThenContinue()
        } else {
            continueAfterReady()
        }
    }

    override fun onResume() {
        super.onResume()
        if (showingSetup && ::source.isInitialized && installedFor(source).isNotEmpty()) {
            showingSetup = false
            image = matchingImage()
            buildForm()
        }
    }

    override fun onDestroy() {
        if (!keepUnpacked) Archives.cleanup(unpackedDir)
        super.onDestroy()
    }

    private fun unpackThenContinue() {
        busy = true
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(32), dp(32), dp(32))
        }
        box.addView(label("Unpacking ${pickedFile.name}", 20f).apply { gravity = Gravity.CENTER })
        extractStatus = label("Checking free space…", 15f, Palette.SUBTLE).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }
        box.addView(extractStatus)
        extractProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            isIndeterminate = true
        }
        box.addView(extractProgress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(box)

        lifecycleScope.launch {
            try {
                val dest = Archives.unpackDir(pickedFile)
                unpackedDir = dest
                withContext(Dispatchers.IO) {
                    Archives.extract(this@ConvertActivity, pickedFile, dest) { text, p ->
                        runOnUiThread {
                            extractStatus?.text = text
                            extractProgress?.isIndeterminate = p == null
                            if (p != null) extractProgress?.progress = (p * 1000).toInt()
                        }
                    }
                }
                romFile = Archives.findGame(this@ConvertActivity, dest, pickedFile.name)
                busy = false
                continueAfterReady()
            } catch (e: UserError) {
                busy = false
                Archives.cleanup(unpackedDir)
                unpackedDir = null
                showFatal(e.message!!)
            } catch (e: Exception) {
                busy = false
                Archives.cleanup(unpackedDir)
                unpackedDir = null
                showFatal("Couldn't unpack ${pickedFile.name}: ${e.message}")
            }
        }
    }

    private fun continueAfterReady() {
        source = try {
            GameSource.resolve(this, romFile)
        } catch (e: UserError) {
            showFatal(e.message!!)
            return
        } catch (e: Exception) {
            showFatal("Couldn't read ${romFile.name}: ${e.message}")
            return
        }
        if (source.system.isExternal && installedFor(source).isEmpty()) {
            showSetup()
            return
        }
        image = matchingImage()
        buildForm()
    }

    private fun installedFor(game: GameSource): List<ExternalEmulator> {
        val installed = game.system.emulatorsFor(game.file).filter { isInstalled(it) }.distinctBy { it.packageName }
        if (game.system.id != "switch") return installed
        // Switch 1 defaults to Eden, unless Asterwake has a profile for this title.
        val titleId = SwitchTitleId.of(game.file)
        val asterwakeFirst = titleId != null && titleId in game.system.asterwakeTitles
        return installed.sortedBy { emulator ->
            val asterwake = emulator.packageName == "dev.asterwake.android"
            if (asterwakeFirst) if (asterwake) 0 else 1 else if (asterwake) 1 else 0
        }
    }

    private fun showSetup() {
        showingSetup = true
        val system = source.system
        val emulators = system.emulatorsFor(romFile).distinctBy { it.name + it.url }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(20), dp(28), dp(20))
        }
        box.addView(label("Install an emulator first", 22f))
        box.addView(label(
            "${system.name} games open in a separate app. RaineyWrapper does not include that emulator.",
            15f, Palette.SUBTLE,
        ).apply { setPadding(0, dp(8), 0, dp(12)) })
        val steps = system.setupSteps.ifEmpty {
            listOf(
                "Install ${emulators.joinToString(" or ") { it.name }}.",
                "Open it once and finish its first-run setup.",
                "Come back to RaineyWrapper. It checks again automatically.",
            )
        }
        steps.forEachIndexed { i, step ->
            box.addView(label("${i + 1}. $step", 16f).apply { setPadding(0, dp(4), 0, dp(4)) })
        }
        var firstButton: android.widget.Button? = null
        emulators.forEach { emulator ->
            val url = emulator.url ?: return@forEach
            val open = button("Get ${emulator.name}", primary = firstButton == null) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            box.addView(open, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(10) })
            if (firstButton == null) firstButton = open
        }
        val back = button("Back") { finish() }
        box.addView(back, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })
        setContentView(ScrollView(this).apply { addView(box) })
        defaultAction = firstButton ?: back
        (firstButton ?: back).requestFocus()
    }

    /**
     * A cover image with the same name as the ROM, next to it or in a media subfolder
     * that frontends commonly use, e.g. "snes/Game.sfc" + "snes/images/Game.jpg".
     */
    private fun matchingImage(): File? {
        val dirs = listOfNotNull(romFile.parentFile, pickedFile.parentFile).distinctBy { it.absolutePath }
        if (dirs.isEmpty()) return null
        val stems = setOf(
            romFile.nameWithoutExtension.lowercase(),
            pickedFile.nameWithoutExtension.lowercase(),
            File(source.displayName).nameWithoutExtension.lowercase(),
            titleFromFileName(source.displayName).lowercase(),
        )
        val folders = dirs + dirs.flatMap { dir -> IMAGE_FOLDERS.map { File(dir, it) } }
        return folders.asSequence()
            .filter { it.isDirectory }
            .flatMap { it.listFiles().orEmpty().asSequence() }
            .firstOrNull { it.ext in IMAGE_EXTENSIONS && it.nameWithoutExtension.lowercase() in stems }
    }

    private fun buildForm() {
        form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(24))
        }
        setContentView(ScrollView(this).apply { addView(form) })

        form.addView(label("Convert game", 22f))
        val pathText = if (pickedFile != romFile) "${pickedFile.name}  →  ${romFile.absolutePath}" else romFile.absolutePath
        form.addView(label(pathText, 13f, Palette.SUBTLE).apply { setPadding(0, dp(2), 0, dp(14)) })

        // Icon + title side by side; handhelds are landscape.
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val iconCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        iconView = ImageView(this)
        iconCol.addView(iconView, LinearLayout.LayoutParams(dp(112), dp(112)))
        iconNote = label("", 12f, Palette.SUBTLE).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, 0) }
        iconCol.addView(iconNote, LinearLayout.LayoutParams(dp(150), ViewGroup.LayoutParams.WRAP_CONTENT))
        iconCol.addView(button("Choose image…") {
            pickImage.launch(
                Intent(this, BrowserActivity::class.java)
                    .putExtra(BrowserActivity.EXTRA_PICK_IMAGE, true)
                    .putExtra(BrowserActivity.EXTRA_START_DIR, romFile.parent),
            )
        }, LinearLayout.LayoutParams(dp(150), dp(44)).apply { topMargin = dp(6) })
        top.addView(iconCol)

        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, 0, 0) }
        fields.addView(label("Title", 14f, Palette.SUBTLE))
        titleInput = EditText(this).apply {
            setText(titleFromFileName(source.displayName))
            setTextColor(Palette.TEXT)
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    refreshInfo()
                    if (image == null) refreshPreview(debounce = true)
                }
            })
        }
        fields.addView(titleInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        fields.addView(label("System", 14f, Palette.SUBTLE).apply { setPadding(0, dp(10), 0, 0) })
        systemSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@ConvertActivity, android.R.layout.simple_spinner_dropdown_item, systems.map { it.name })
            setSelection(systems.indexOf(source.system).coerceAtLeast(0))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                    val chosen = systems[position]
                    if (chosen != source.system) {
                        val resolved = runCatching { GameSource.resolve(this@ConvertActivity, romFile, chosen) }
                        if (resolved.isFailure) {
                            android.widget.Toast.makeText(
                                this@ConvertActivity,
                                resolved.exceptionOrNull()?.message ?: "That system doesn't match this file.",
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                            systemSpinner.setSelection(systems.indexOf(source.system).coerceAtLeast(0))
                            return
                        }
                        source = resolved.getOrThrow()
                        if (source.system.isExternal && installedFor(source).isEmpty()) {
                            showSetup()
                        } else {
                            applyStorageDefault()
                        }
                    }
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
        fields.addView(systemSpinner)
        emulatorLabel = label("Emulator", 14f, Palette.SUBTLE).apply { setPadding(0, dp(10), 0, 0) }
        fields.addView(emulatorLabel)
        emulatorSpinner = Spinner(this).apply {
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) = refreshInfo()
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
        fields.addView(emulatorSpinner)
        top.addView(fields, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        form.addView(top)

        form.addView(label("Storage", 14f, Palette.SUBTLE).apply { setPadding(0, dp(16), 0, 0) })
        val group = RadioGroup(this)
        embedRadio = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Put the game inside the app (works on its own; uses extra space)"
            setTextColor(Palette.TEXT)
        }
        linkRadio = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Play from where the file is now (small app; keep the file in place)"
            setTextColor(Palette.TEXT)
        }
        group.addView(embedRadio)
        group.addView(linkRadio)
        group.setOnCheckedChangeListener { _, _ -> refreshInfo() }
        form.addView(group)
        applyStorageDefault()

        info = label("", 14f, Palette.SUBTLE).apply { setPadding(0, dp(10), 0, dp(10)) }
        form.addView(info)

        convertButton = button("Convert and install", primary = true) { startConversion() }
        form.addView(convertButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { visibility = View.GONE; max = 1000 }
        form.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) })
        statusText = label("", 15f).apply { visibility = View.GONE }
        form.addView(statusText)
        doneRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; visibility = View.GONE }
        form.addView(doneRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) })

        refreshPreview()
        refreshInfo()
        // Start on Convert, not the title field, so pressing A converts rather than opening the keyboard.
        defaultAction = convertButton
        form.isFocusableInTouchMode = true
        form.defaultFocusHighlightEnabled = false
        focusHolder = form
        form.requestFocus()
    }

    private fun applyStorageDefault() {
        val external = source.system.isExternal
        linkRadio.isEnabled = source.canLink
        // External emulators read the file in place; PS2 images are too big to bundle anyway.
        embedRadio.isEnabled = !external
        val link = source.canLink && (source.system.disc || external)
        (if (link) linkRadio else embedRadio).isChecked = true

        installedEmulators = installedFor(source)
        emulatorLabel.visibility = if (external) View.VISIBLE else View.GONE
        emulatorSpinner.visibility = if (external && installedEmulators.isNotEmpty()) View.VISIBLE else View.GONE
        emulatorSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, emulatorSpinnerLabels())
        refreshInfo()
    }

    /**
     * True when this emulator activity is present. Checking the activity, not just the package,
     * matters for Eden Optimized: it uses Genshin Impact's package name, so a real Genshin install
     * must not count as Eden.
     */
    private fun isInstalled(emulator: ExternalEmulator) = try {
        packageManager.getActivityInfo(ComponentName(emulator.packageName, emulator.activity), 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    /** Same display name for every Eden package; add the package id when more than one is installed. */
    private fun emulatorSpinnerLabels(): List<String> {
        val counts = installedEmulators.groupingBy { it.name }.eachCount()
        return installedEmulators.map { e ->
            if ((counts[e.name] ?: 0) > 1) "${e.name} (${e.packageName})" else e.name
        }
    }

    /** The chosen emulator first, then the rest as fallbacks if it's uninstalled later. */
    private fun emulatorOrder(): List<ExternalEmulator> {
        val chosen = installedEmulators.getOrNull(emulatorSpinner.selectedItemPosition)
        return listOfNotNull(chosen) + source.system.emulatorsFor(source.file).filter { it != chosen }
    }

    private fun currentTitle() = titleInput.text.toString().trim().ifEmpty { titleFromFileName(source.displayName) }

    private fun refreshInfo() {
        if (!::info.isInitialized) return
        val appId = appIdFor(currentTitle())
        val lines = mutableListOf<String>()
        lines += "App: $appId"
        val installed = runCatching { packageManager.getPackageInfo(appId, 0) }.isSuccess
        if (installed) lines += "Already installed — it will be updated and its saves kept."
        if (source.system.biosRequired) {
            val bios = findBios(source.file, source.system)
            lines += if (bios.isEmpty()) {
                "⚠ ${source.system.name} needs a BIOS. Put your BIOS dump (.bin) in a \"bios\" folder (for example ps2/bios) and reopen this game."
            } else {
                "BIOS: ${bios.values.first().name}"
            }
        }
        source.system.note?.let { lines += "Note: ${it.replaceFirstChar { c -> c.uppercase() }}." }
        if (source.system.isExternal) {
            if (installedEmulators.isEmpty()) {
                val names = source.system.emulatorsFor(source.file).map { it.name }.distinct().joinToString(" or ")
                lines += "⚠ Install $names first; this game app opens the game in it."
            } else {
                val emulator = installedEmulators.getOrNull(emulatorSpinner.selectedItemPosition) ?: installedEmulators.first()
                lines += when {
                    emulator.openApp || source.system.id == "vita" ->
                        "Opens ${emulator.name}. ${source.system.note?.replaceFirstChar { it.uppercase() } ?: "Start the game from that app."} " +
                            "Game file: ${romFile.absolutePath}"
                    emulator.packageName == "dev.asterwake.android" ->
                        "Opens in Asterwake by title ID. Add the game in Asterwake and tap Prepare first. " +
                            "If it isn't prepared yet, the game icon shows those steps."
                    else ->
                        "Opens in ${emulator.name}. The game app asks once for file access, then hands the file over."
                }
            }
            if (unpackedDir != null && (source.system.disc || source.system.isExternal)) {
                lines += "Unpacked files stay in ${unpackedDir!!.absolutePath} so the game can keep reading them."
            }
        } else if (embedRadio.isChecked) {
            val need = Converter.spaceNeeded(source, true)
            val free = Converter.freeSpace(this)
            lines += "Needs about ${formatSize(need)} free while converting (${formatSize(free)} available)."
            if (free < need) lines += "⚠ Not enough space. Choose \"Play from where the file is now\"."
        } else {
            lines += "The game will ask once for file access, then read ${romFile.name} from its current folder."
        }
        info.text = lines.joinToString("\n")
    }

    private fun refreshPreview(debounce: Boolean = false) {
        previewJob?.cancel()
        previewJob = lifecycleScope.launch {
            if (debounce) delay(400)
            val title = currentTitle()
            val img = image
            val bitmap = withContext(Dispatchers.Default) { runCatching { IconMaker.preview(title, img, dp(112)) }.getOrNull() }
            iconView.setImageBitmap(bitmap)
            iconNote.text = img?.name ?: "Title icon (no image)"
        }
    }

    private fun startConversion() {
        if (busy) return
        if (!packageManager.canRequestPackageInstalls()) {
            statusText.visibility = View.VISIBLE
            statusText.setTextColor(Palette.TEXT)
            statusText.text = "Allow RaineyWrapper to install apps (one-time), then press Convert again."
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            return
        }
        if (source.system.isExternal && installedFor(source).isEmpty()) {
            showSetup()
            return
        }
        val request = Converter.Request(
            source, currentTitle(), appIdFor(currentTitle()), image, embedRadio.isChecked,
            if (source.system.isExternal) emulatorOrder() else emptyList(),
        )
        setBusy(true)
        lifecycleScope.launch {
            var apk: File? = null
            try {
                apk = withContext(Dispatchers.IO) {
                    Converter.convert(this@ConvertActivity, request) { text, p -> runOnUiThread { showStatus(text, p) } }
                }
                showStatus("Installing… (confirm on the next screen)", 0f)
                val result = Installer.install(this@ConvertActivity, apk, request.appId) { p ->
                    runOnUiThread { progress.progress = (p * 1000).toInt() }
                }
                when (result) {
                    is Installer.Result.Success -> {
                        keepUnpacked = unpackedDir != null && !request.embed
                        if (!keepUnpacked) {
                            Archives.cleanup(unpackedDir)
                            unpackedDir = null
                        }
                        showDone(request)
                    }
                    is Installer.Result.Failure -> showError(result.message)
                }
            } catch (e: UserError) {
                showError(e.message!!)
            } catch (e: Exception) {
                showError("Conversion failed: ${e.message ?: e.javaClass.simpleName}")
            } finally {
                withContext(Dispatchers.IO) { apk?.delete(); Converter.buildDir(this@ConvertActivity).deleteRecursively() }
                setBusy(false)
            }
        }
    }

    private fun setBusy(value: Boolean) {
        busy = value
        if (value) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        listOf(titleInput, systemSpinner, emulatorSpinner, convertButton).forEach { it.isEnabled = !value }
        embedRadio.isEnabled = !value && !source.system.isExternal
        linkRadio.isEnabled = !value && source.canLink
        if (value) {
            doneRow.visibility = View.GONE
            progress.visibility = View.VISIBLE
            statusText.visibility = View.VISIBLE
            statusText.setTextColor(Palette.TEXT)
        }
    }

    private fun showStatus(text: String, p: Float?) {
        statusText.text = text
        progress.isIndeterminate = p == null
        if (p != null) progress.progress = (p * 1000).toInt()
    }

    private fun showError(message: String) {
        progress.visibility = View.GONE
        statusText.visibility = View.VISIBLE
        statusText.setTextColor(Palette.ERROR)
        statusText.text = message
        defaultAction = convertButton
        convertButton.requestFocus()
    }

    private fun showDone(request: Converter.Request) {
        progress.visibility = View.GONE
        statusText.setTextColor(Palette.TEXT)
        statusText.text = "✓ ${request.title} is installed. Find it on your home screen or app drawer."
        doneRow.removeAllViews()
        val play = button("Play now", primary = true) {
            packageManager.getLaunchIntentForPackage(request.appId)?.let { startActivity(it) }
        }
        doneRow.addView(play, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(10) })
        doneRow.addView(button("Convert another") { finish() }, LinearLayout.LayoutParams(0, dp(52), 1f))
        doneRow.visibility = View.VISIBLE
        refreshInfo()
        defaultAction = play
        play.requestFocus()
    }

    private fun showFatal(message: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(32), dp(32), dp(32))
        }
        box.addView(label(message, 17f).apply { gravity = Gravity.CENTER })
        val back = button("Back") { finish() }
        box.addView(back, LinearLayout.LayoutParams(dp(160), dp(48)).apply { topMargin = dp(24) })
        setContentView(box)
        back.requestFocus()
    }
}
