package com.codexayat.app

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.ClipData
import android.content.ClipboardManager

class MainActivity : Activity() {
    private val red = Color.rgb(235, 42, 52)
    private val downloadUrl = "https://github.com/talharishalat-sketch/Ayat/raw/refs/heads/main/AYAT_GUILD_GLORY_V21.zip"
    private val fileName = "AYAT_GUILD_GLORY_V21.zip"
    private val prefs by lazy { getSharedPreferences("codex_ayat_download", Context.MODE_PRIVATE) }
    private lateinit var terminal: TextView
    private lateinit var commandInput: EditText
    private lateinit var progress: ProgressBar
    private lateinit var progressText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var downloadId = -1L
    private var polling = false
    private val overlayRequest = 701

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        buildUi()
        appendLog("[SYSTEM] CODEX AYAT initialized.")
        appendLog("[GITHUB] Source: talharishalat-sketch/Ayat")
        beginOrResumeDownload()
    }

    private fun buildUi() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(4, 4, 7))
            setPadding(dp(14), dp(14), dp(14), dp(12))
        }
        setContentView(page)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = glossy(Color.rgb(18,18,23), red, 22)
            setPadding(dp(12), dp(10), dp(10), dp(10))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codex_ayat_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.BLACK)
                setStroke(dp(2), red)
            }
            clipToOutline = true
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(48), dp(48)))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(4), 0)
        }
        brand.addView(text("CODEX AYAT", 17, Color.WHITE, true))
        brand.addView(text("● GITHUB DOWNLOAD", 10, Color.rgb(255,110,110), true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val join = glossyButton("JOIN ↗").apply {
            setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/CODEX_AYAT"))) }
        }
        header.addView(join, LinearLayout.LayoutParams(dp(88), dp(42)).apply { marginEnd = dp(8) })
        val minus = glossyButton("−").apply {
            textSize = 25f
            setOnClickListener { minimizeToBubble() }
        }
        header.addView(minus, LinearLayout.LayoutParams(dp(46), dp(42)))
        page.addView(header, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        val terminalCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossy(Color.rgb(8,8,12), red, 18)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        progressText = text("DOWNLOAD: WAITING", 11, Color.rgb(255,110,110), true)
        terminalCard.addView(progressText, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(red)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.DKGRAY)
        }
        terminalCard.addView(progress, LinearLayout.LayoutParams(-1, dp(6)).apply { bottomMargin = dp(10) })
        terminal = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.rgb(225,225,230))
            typeface = Typeface.MONOSPACE
            setPadding(dp(6), dp(4), dp(6), dp(4))
        }
        val scroll = ScrollView(this).apply { addView(terminal); isFillViewport = true }
        terminalCard.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        page.addView(terminalCard, LinearLayout.LayoutParams(-1, 0, 1f).apply { bottomMargin = dp(12) })

        val quick = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("1", "2", "3", "BD", "IND").forEach { item ->
            quick.addView(glossyButton(item).apply {
                setOnClickListener { appendLog("[SELECT] $item") }
            }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
        }
        page.addView(quick, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = glossy(Color.rgb(15,15,20), red, 24)
            setPadding(dp(10), dp(4), dp(6), dp(4))
        }
        inputRow.addView(text("ZX>", 13, red, true))
        commandInput = EditText(this).apply {
            hint = " Enter note..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 13f
            singleLine = true
            background = null
            setPadding(dp(8), dp(8), dp(4), dp(8))
        }
        inputRow.addView(commandInput, LinearLayout.LayoutParams(0, dp(48), 1f))
        inputRow.addView(glossyButton("SEND").apply {
            setOnClickListener {
                val value = commandInput.text.toString().trim()
                if (value.isNotEmpty()) {
                    appendLog("[NOTE] $value")
                    commandInput.text.clear()
                }
            }
        }, LinearLayout.LayoutParams(dp(76), dp(42)))
        page.addView(inputRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val restart = glossyButton("RESTART").apply {
            setOnClickListener { restartDownload() }
        }
        val clear = glossyButton("CLEAR").apply { setOnClickListener { terminal.text = "" } }
        val copy = glossyButton("COPY LOG").apply {
            setOnClickListener {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("CODEX AYAT log", terminal.text))
                Toast.makeText(this@MainActivity, "Log copied", Toast.LENGTH_SHORT).show()
            }
        }
        listOf(restart, clear, copy).forEachIndexed { index, button ->
            actions.addView(button, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                if (index < 2) marginEnd = dp(6)
            })
        }
        page.addView(actions)
    }

    private fun beginOrResumeDownload() {
        val saved = prefs.getLong("download_id", -1L)
        if (saved != -1L && queryDownload(saved) == DownloadManager.STATUS_RUNNING ||
            saved != -1L && queryDownload(saved) == DownloadManager.STATUS_PENDING ||
            saved != -1L && queryDownload(saved) == DownloadManager.STATUS_PAUSED) {
            downloadId = saved
            appendLog("[GITHUB] Existing download found. Resuming status check...")
            pollDownload()
            return
        }
        if (saved != -1L && queryDownload(saved) == DownloadManager.STATUS_SUCCESSFUL) {
            downloadId = saved
            progress.progress = 100
            progressText.text = "DOWNLOAD: COMPLETE"
            appendLog("[SUCCESS] $fileName is already downloaded.")
            return
        }
        enqueueDownload()
    }

    private fun enqueueDownload() {
        try {
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(downloadUrl))
                .setTitle("CODEX AYAT - $fileName")
                .setDescription("Downloading ZIP from GitHub")
                .setMimeType("application/zip")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName)
            downloadId = manager.enqueue(request)
            prefs.edit().putLong("download_id", downloadId).apply()
            progress.progress = 0
            progressText.text = "DOWNLOAD: STARTING"
            appendLog("[GITHUB] Download request sent.")
            appendLog("[FILE] $fileName")
            pollDownload()
        } catch (e: Exception) {
            appendLog("[ERROR] Could not start download: ${e.message}")
            progressText.text = "DOWNLOAD: FAILED"
        }
    }

    private fun restartDownload() {
        val old = prefs.getLong("download_id", -1L)
        if (old != -1L) {
            try { (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).remove(old) } catch (_: Exception) {}
        }
        prefs.edit().remove("download_id").apply()
        progress.progress = 0
        appendLog("[SYSTEM] Starting a fresh GitHub download...")
        enqueueDownload()
    }

    private fun queryDownload(id: Long): Int {
        return try {
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val cursor: Cursor? = manager.query(DownloadManager.Query().setFilterById(id))
            cursor?.use {
                if (it.moveToFirst()) it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                else -1
            } ?: -1
        } catch (_: Exception) { -1 }
    }

    private fun pollDownload() {
        if (polling) return
        polling = true
        val task = object : Runnable {
            override fun run() {
                val id = downloadId
                if (id == -1L) { polling = false; return }
                try {
                    val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                    val cursor = manager.query(DownloadManager.Query().setFilterById(id))
                    var keepGoing = false
                    cursor?.use {
                        if (it.moveToFirst()) {
                            val status = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                            val soFar = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                            val total = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                            val pct = if (total > 0) ((soFar * 100) / total).toInt() else 0
                            progress.progress = pct
                            when (status) {
                                DownloadManager.STATUS_PENDING -> { progressText.text = "DOWNLOAD: QUEUED"; appendOnce("pending", "[GITHUB] Waiting for network..."); keepGoing = true }
                                DownloadManager.STATUS_RUNNING -> { progressText.text = "DOWNLOAD: $pct%"; keepGoing = true }
                                DownloadManager.STATUS_PAUSED -> { progressText.text = "DOWNLOAD: PAUSED"; keepGoing = true }
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    progress.progress = 100
                                    progressText.text = "DOWNLOAD: COMPLETE"
                                    appendOnce("success_$id", "[SUCCESS] Download complete: $fileName")
                                    appendLog("[SAVED] App-specific Downloads folder.")
                                }
                                DownloadManager.STATUS_FAILED -> {
                                    progressText.text = "DOWNLOAD: FAILED"
                                    val reason = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                                    appendLog("[ERROR] GitHub download failed. Reason: $reason")
                                }
                            }
                        } else {
                            progressText.text = "DOWNLOAD: NOT FOUND"
                            appendLog("[ERROR] Download record not found.")
                        }
                    }
                    if (keepGoing) handler.postDelayed(this, 700)
                    else polling = false
                } catch (e: Exception) {
                    polling = false
                    appendLog("[ERROR] Status check failed: ${e.message}")
                }
            }
        }
        handler.post(task)
    }

    private fun appendOnce(key: String, line: String) {
        if (!prefs.getBoolean(key, false)) {
            appendLog(line)
            prefs.edit().putBoolean(key, true).apply()
        }
    }

    private fun appendLog(line: String) {
        if (::terminal.isInitialized) {
            terminal.append("$line\n")
        }
    }

    private fun minimizeToBubble() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow Display over other apps for CODEX AYAT.", Toast.LENGTH_LONG).show()
            startActivityForResult(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")), overlayRequest)
            return
        }
        val intent = Intent(this, FloatingBubbleService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        moveTaskToBack(true)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == overlayRequest && Settings.canDrawOverlays(this)) {
            val intent = Intent(this, FloatingBubbleService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
            moveTaskToBack(true)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        polling = false
        super.onDestroy()
    }

    private fun glossyButton(value: String) = TextView(this).apply {
        text = value; textSize = 12f; letterSpacing = 0.04f
        setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = glossy(Color.rgb(25,25,31), red, 24)
        isClickable = true; isFocusable = true
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun glossy(start: Int, stroke: Int, radius: Int) = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(Color.rgb(85,85,94), start, Color.rgb(7,7,10))
    ).apply { cornerRadius = dp(radius).toFloat(); setStroke(dp(1), stroke) }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
