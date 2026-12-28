package com.muaz.accountfinder

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import android.text.InputType
import java.net.URI
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 10, 16)
    private val panel = Color.rgb(12, 23, 31)
    private val panel2 = Color.rgb(17, 35, 43)
    private val neon = Color.rgb(0, 235, 177)
    private val cyan = Color.rgb(36, 190, 220)
    private val muted = Color.rgb(151, 176, 184)
    private val prefs by lazy { getSharedPreferences("muaz_v2", Context.MODE_PRIVATE) }
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout
    private var active = "Home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        val shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 12, 18, 12) }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(content) }
        shell.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(6, 8, 6, 10); background = gradient(panel, panel2, 18)
        }
        shell.addView(nav, LinearLayout.LayoutParams(-1, 62))
        setContentView(shell)
        render("Home")
    }

    private fun render(tab: String) {
        active = tab
        content.removeAllViews()
        when (tab) {
            "Home" -> home()
            "Scan" -> scan()
            "Tools" -> tools()
            "Alerts" -> alerts()
        }
        renderNav()
    }

    private fun home() {
        content.addView(topBar("MUAZ SECURITY", "DEVICE PROTECTED"))
        content.addView(space(18))
        val gaugeCard = card()
        gaugeCard.addView(text("Device Protection", 18, Color.WHITE, true))
        gaugeCard.addView(space(6))
        gaugeCard.addView(ProtectionGauge(this, 96), LinearLayout.LayoutParams(-1, 205))
        val status = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        status.addView(metric("VPN Activity", "Not connected", cyan))
        status.addView(metric("Firewall", "Not monitored", neon))
        status.addView(metric("Protection", "Local checks", neon))
        gaugeCard.addView(status)
        content.addView(gaugeCard)
        content.addView(space(14))
        content.addView(sectionHeader("Alerts Log", "See All") { render("Alerts") })
        val logs = getLogs()
        if (logs.isEmpty()) {
            content.addView(alertRow("shield-check", "Protection dashboard ready", "No scan has been run yet.", neon))
        } else logs.take(3).forEach { content.addView(alertRow("activity", it.first, it.second, neon)) }
        content.addView(space(14))
        content.addView(sectionHeader("Quick Actions", ""))
        val actions = listOf("Scan a URL" to "Scan", "Security tools" to "Tools", "My account inventory" to "Tools")
        actions.forEach { (label, target) -> content.addView(actionRow(label, "Open $label") { render(target) }) }
    }

    private fun scan() {
        content.addView(topBar("SECURITY SCAN", "URL SAFETY CHECK"))
        content.addView(space(20))
        content.addView(card().apply {
            addView(text("Check a website link", 20, Color.WHITE, true))
            addView(text("Checks the URL format and common warning signs on this device. It does not access private accounts or guarantee a site is safe.", 13, muted, false))
            addView(space(14))
            val input = EditText(this@MainActivity).apply {
                hint = "https://example.com"; setHintTextColor(muted); setTextColor(Color.WHITE)
                textSize = 14f; inputType = InputType.TYPE_TEXT_VARIATION_URI
                setPadding(14, 13, 14, 13); background = rounded(panel2, 12)
            }
            addView(input)
            addView(space(10))
            val button = primaryButton("START SAFE URL CHECK")
            addView(button)
            button.setOnClickListener {
                val raw = input.text.toString().trim()
                val result = inspectUrl(raw)
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(input.windowToken, 0)
                addLog(result.first, result.second)
                showResult(result.first, result.second)
            }
        })
        content.addView(space(14))
        content.addView(card().apply {
            addView(text("What this scan can check", 16, neon, true))
            addView(bullet("URL syntax and supported web address"))
            addView(bullet("HTTPS usage"))
            addView(bullet("Suspicious wording and URL patterns"))
            addView(bullet("Obvious IP-address based links"))
            addView(text("This is a lightweight heuristic, not a malware scanner or a reputation database.", 12, muted, false))
        })
    }

    private fun tools() {
        content.addView(topBar("SECURITY TOOLS", "SAFE UTILITIES"))
        content.addView(space(16))
        val toolItems = listOf(
            Triple("My Account Inventory", "Save names of your own connected accounts locally.", "inventory"),
            Triple("Password Strength Guide", "Evaluate a password locally; never upload it.", "password"),
            Triple("SHA-256 File Hash", "Integrity-check files using a trusted external tool in a future release.", "hash"),
            Triple("Privacy Checklist", "Review important account and device safety settings.", "privacy")
        )
        toolItems.forEach { (title, desc, key) ->
            content.addView(actionRow(title, desc) {
                when (key) {
                    "inventory" -> showInventory()
                    "password" -> showPasswordTool()
                    "privacy" -> showPrivacy()
                    else -> dialog("SHA-256 File Hash", "This tool is planned for the next maintenance update. No file is uploaded or scanned in this version.")
                }
            })
            content.addView(space(8))
        }
    }

    private fun alerts() {
        content.addView(topBar("ALERTS LOG", "LOCAL ACTIVITY"))
        content.addView(space(16))
        val logs = getLogs()
        if (logs.isEmpty()) content.addView(card().apply {
            addView(text("No alerts yet", 17, Color.WHITE, true))
            addView(text("Run a URL safety check to create a local scan event.", 13, muted, false))
        })
        logs.forEach { content.addView(alertRow("notifications", it.first, it.second, neon)); content.addView(space(7)) }
        if (logs.isNotEmpty()) {
            val clear = primaryButton("CLEAR ALERT HISTORY")
            content.addView(clear)
            clear.setOnClickListener { prefs.edit().remove("logs").apply(); render("Alerts") }
        }
    }

    private fun showInventory() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val platform = EditText(this).apply { hint = "Platform (e.g. Instagram)"; setTextColor(Color.WHITE); setHintTextColor(muted) }
        val label = EditText(this).apply { hint = "Username or label (optional)"; setTextColor(Color.WHITE); setHintTextColor(muted) }
        val consent = CheckBox(this).apply { text = "My account / I have permission"; setTextColor(Color.WHITE) }
        box.addView(platform); box.addView(label); box.addView(consent)
        val entries = (prefs.getString("inventory", "") ?: "").split("|").filter { it.isNotBlank() }
        val existing = TextView(this).apply {
            text = "Saved accounts (${entries.size}):\n" + if (entries.isEmpty()) "No accounts added" else entries.joinToString("\n")
            setTextColor(muted); setPadding(0, 10, 0, 10)
        }
        box.addView(existing)
        AlertDialog.Builder(this).setTitle("My Account Inventory").setView(box)
            .setPositiveButton("Add") { _, _ ->
                val p = platform.text.toString().trim()
                if (p.isNotBlank() && consent.isChecked) {
                    val value = (p + " • " + label.text.toString().trim()).replace("|", " ")
                    val old = prefs.getString("inventory", "") ?: ""
                    prefs.edit().putString("inventory", if (old.isBlank()) value else "$old|$value").apply()
                    toast("Saved on this device")
                } else toast("Enter a platform and confirm permission")
            }.setNegativeButton("Close", null).show()
    }

    private fun showPasswordTool() {
        val field = EditText(this).apply {
            hint = "Enter a password locally"; setHintTextColor(muted); setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this).setTitle("Password Strength Guide").setMessage("Your password stays on this device.")
            .setView(field).setPositiveButton("Check") { _, _ ->
                val p = field.text.toString()
                val score = listOf(p.length >= 12, p.any { it.isUpperCase() }, p.any { it.isLowerCase() },
                    p.any { it.isDigit() }, p.any { !it.isLetterOrDigit() }).count { it }
                val level = when { score >= 5 -> "Strong pattern"; score >= 3 -> "Moderate pattern"; else -> "Needs improvement" }
                dialog("Local result", "$level ($score/5 checks). Avoid reusing passwords and enable two-factor authentication.")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showPrivacy() = dialog("Privacy checklist",
        "• Use unique passwords.\n• Enable two-factor authentication.\n• Review active sessions.\n• Remove unknown connected apps.\n• Keep Android and apps updated.\n• Never share OTP or recovery codes.")

    private fun inspectUrl(raw: String): Pair<String, String> {
        if (raw.isBlank()) return "URL check not run" to "Enter a website URL to start."
        return try {
            val normalized = if (raw.contains("://")) raw else "https://$raw"
            val uri = URI(normalized)
            val host = uri.host ?: return "Invalid URL" to "The address could not be parsed. Check the spelling."
            val flags = mutableListOf<String>()
            if (!uri.scheme.equals("https", true)) flags.add("The link does not use HTTPS.")
            if (host.matches(Regex("""\d{1,3}(\.\d{1,3}){3}"""))) flags.add("The host is an IP address rather than a domain name.")
            if (host.contains("xn--", true)) flags.add("The domain uses internationalized/punycode encoding.")
            if (host.count { it == '-' } >= 3) flags.add("The domain contains several hyphens.")
            if (listOf("login", "verify", "secure", "account", "password", "wallet").any { it in raw.lowercase() } &&
                host.split(".").size > 3) flags.add("The URL combines account-related wording with a deeply nested hostname.")
            if (flags.isEmpty()) "No obvious warning signs" to "Basic format check passed for $host. This does not prove the website is trustworthy."
            else "Review this link carefully" to (flags.joinToString("\n") + "\nDo not enter passwords or OTPs unless you independently trust the site.")
        } catch (_: Exception) {
            "Invalid URL" to "This address could not be parsed. Do not open unexpected links."
        }
    }

    private fun showResult(title: String, body: String) = AlertDialog.Builder(this)
        .setTitle(title).setMessage(body).setPositiveButton("OK", null).show()

    private fun getLogs(): List<Pair<String, String>> {
        return (prefs.getString("logs", "") ?: "").split("|").filter { it.contains("~") }
            .map { val p = it.split("~", limit = 2); p[0] to p[1] }.reversed()
    }
    private fun addLog(title: String, body: String) {
        val time = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(Date())
        val entry = "$title~$time — ${body.replace("|", " ").replace("\n", " ")}"
        val old = prefs.getString("logs", "") ?: ""
        val all = (if (old.isBlank()) listOf(entry) else old.split("|") + entry).takeLast(30)
        prefs.edit().putString("logs", all.joinToString("|")).apply()
    }

    private fun renderNav() {
        nav.removeAllViews()
        listOf("Home", "Scan", "Tools", "Alerts").forEach { item ->
            val activeNow = active == item
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(4, 2, 4, 2)
                setOnClickListener { render(item) }
            }
            cell.addView(text(when(item) { "Home" -> "⌂"; "Scan" -> "⌕"; "Tools" -> "▦"; else -> "♧" },
                21, if (activeNow) neon else muted, true).apply { gravity = Gravity.CENTER })
            cell.addView(text(item, 10, if (activeNow) neon else muted, activeNow).apply { gravity = Gravity.CENTER })
            nav.addView(cell, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun topBar(title: String, subtitle: String): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.addView(text(title, 20, Color.WHITE, true))
        left.addView(text(subtitle, 10, muted, true))
        row.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text("◈", 25, neon, true))
        return row
    }
    private fun sectionHeader(title: String, action: String, click: (() -> Unit)? = null): View {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(text(title, 18, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        if (action.isNotBlank()) row.addView(text(action, 12, neon, true).apply { setOnClickListener { click?.invoke() } })
        return row
    }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(16, 15, 16, 15); background = gradient(panel2, panel, 20)
    }
    private fun alertRow(icon: String, title: String, desc: String, color: Int): View {
        val box = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(text("◉", 18, color, true))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 0, 0, 0) }
        labels.addView(text(title, 14, Color.WHITE, true))
        labels.addView(text(desc, 11, muted, false))
        row.addView(labels)
        box.addView(row)
        return box
    }
    private fun actionRow(title: String, desc: String, click: () -> Unit): View {
        val row = card()
        row.orientation = LinearLayout.HORIZONTAL
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(text(title, 15, Color.WHITE, true))
        labels.addView(text(desc, 12, muted, false))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text("›", 26, neon, true))
        row.setOnClickListener { click() }
        return row
    }
    private fun metric(title: String, value: String, color: Int): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(3, 7, 3, 5) }
        col.addView(text("●", 13, color, true))
        col.addView(text(title, 10, Color.WHITE, true))
        col.addView(text(value, 9, muted, false))
        return col
    }
    private fun bullet(s: String) = text("•  $s", 13, muted, false)
    private fun primaryButton(label: String) = TextView(this).apply {
        text = label; gravity = Gravity.CENTER; textSize = 13f; setTypeface(null, android.graphics.Typeface.BOLD)
        setTextColor(Color.rgb(0, 30, 29)); setPadding(16, 15, 16, 15); background = gradient(neon, cyan, 30)
    }
    private fun text(s: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply { text = s; textSize = size.toFloat(); setTextColor(color); if (bold) setTypeface(null, android.graphics.Typeface.BOLD); setPadding(0, 3, 0, 3) }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h) }
    private fun gradient(a: Int, b: Int, radius: Int) = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(a, b)).apply { cornerRadius = radius.toFloat(); setStroke(1, Color.argb(90, 50, 220, 190)) }
    private fun rounded(c: Int, radius: Int) = GradientDrawable().apply { setColor(c); cornerRadius = radius.toFloat(); setStroke(1, Color.argb(100, 0, 235, 177)) }
    private fun dialog(title: String, message: String) = AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK", null).show()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private class ProtectionGauge(ctx: Context, private val score: Int) : View(ctx) {
        private val p = Paint(3)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f; val cy = height * .52f; val r = minOf(width * .30f, height * .39f)
            p.style = Paint.Style.STROKE; p.strokeWidth = 15f; p.strokeCap = Paint.Cap.ROUND
            p.color = Color.rgb(35, 56, 68)
            canvas.drawArc(cx-r, cy-r, cx+r, cy+r, 135f, 270f, false, p)
            p.shader = SweepGradient(cx, cy, intArrayOf(Color.rgb(104, 105, 255), Color.rgb(0, 235, 177), Color.rgb(0, 180, 210)), null)
            canvas.save(); canvas.rotate(135f, cx, cy)
            canvas.drawArc(cx-r, cy-r, cx+r, cy+r, 0f, 270f * score / 100f, false, p)
            canvas.restore(); p.shader = null; p.style = Paint.Style.FILL
            p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create("sans-serif", Typeface.NORMAL); p.textSize = 13f
            canvas.drawText("LOCAL STATUS", cx, cy-12, p)
            p.textSize = 29f; p.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            canvas.drawText("$score/100", cx, cy+20, p)
            p.textSize = 10f; p.color = Color.rgb(151, 176, 184); p.typeface = Typeface.DEFAULT
            canvas.drawText("UI indicator — not a security certification", cx, cy+r+27, p)
        }
    }
}
