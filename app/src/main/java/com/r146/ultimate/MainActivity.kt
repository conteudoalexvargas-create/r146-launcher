package com.r146.ultimate

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    data class Theme(val name: String, val bg1: Int, val bg2: Int, val accent: Int, val card: Int)
    private val themes = listOf(
        Theme("Premium Blue", Color.rgb(5,13,27), Color.rgb(13,39,65), Color.rgb(35,174,255), Color.rgb(18,35,55)),
        Theme("Sport Red", Color.rgb(18,8,10), Color.rgb(62,12,19), Color.rgb(255,65,75), Color.rgb(43,20,25)),
        Theme("Luxury Gold", Color.rgb(13,12,10), Color.rgb(48,38,20), Color.rgb(222,180,85), Color.rgb(35,31,23)),
        Theme("Emerald", Color.rgb(4,17,16), Color.rgb(9,54,45), Color.rgb(42,218,166), Color.rgb(15,42,37)),
        Theme("Violet", Color.rgb(14,9,25), Color.rgb(43,20,70), Color.rgb(177,113,255), Color.rgb(33,23,50)),
        Theme("Clean Silver", Color.rgb(17,22,29), Color.rgb(48,59,71), Color.rgb(125,205,255), Color.rgb(34,45,57))
    )
    private var selected = 0
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var themeLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selected = getPreferences(MODE_PRIVATE).getInt("theme", 0)
        buildUi()
        updateClock()
        val handler = android.os.Handler(mainLooper)
        val tick = object : Runnable {
            override fun run() { updateClock(); handler.postDelayed(this, 1000) }
        }
        handler.post(tick)
    }

    private fun buildUi() {
        val t = themes[selected]
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 18, 28, 18)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(t.bg1, t.bg2))
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = TextView(this).apply {
            text = "R146  /  ULTIMATE"; textSize = 17f; setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.12f
        }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        themeLabel = TextView(this).apply { text = t.name.uppercase(); textSize = 12f; setTextColor(t.accent) }
        top.addView(themeLabel)
        root.addView(top)

        val middle = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 14, 0, 12)
        }
        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL }
        clock = TextView(this).apply {
            textSize = 62f; setTextColor(Color.WHITE); typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        date = TextView(this).apply { textSize = 17f; setTextColor(Color.LTGRAY) }
        left.addView(clock)
        left.addView(date)
        val hint = TextView(this).apply {
            text = "DIRIJA COM\nSEGURANÇA"; textSize = 15f; gravity = Gravity.CENTER
            setTextColor(t.accent); typeface = Typeface.DEFAULT_BOLD
        }
        middle.addView(left, LinearLayout.LayoutParams(0, -2, 1.2f))
        middle.addView(hint, LinearLayout.LayoutParams(0, 110, 0.8f))
        root.addView(middle)

        val appRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val apps = listOf(
            Triple("Waze", "com.waze", "W"),
            Triple("Google Maps", "com.google.android.apps.maps", "M"),
            Triple("Spotify", "com.spotify.music", "♫"),
            Triple("YouTube", "com.google.android.youtube", "▶"),
            Triple("Bluetooth", "com.android.bluetooth", "B")
        )
        apps.forEach { (label, pkg, glyph) ->
            appRow.addView(appTile(label, pkg, glyph, t), LinearLayout.LayoutParams(0, 112, 1f).apply {
                setMargins(5, 4, 5, 4)
            })
        }
        root.addView(appRow)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 12, 0, 0)
        }
        val themeButton = makeButton("TEMAS", t) { showThemes() }
        val appsButton = makeButton("APLICATIVOS", t) { showApps() }
        val settingsButton = makeButton("CONFIGURAÇÕES", t) { openSystemSettings() }
        bottom.addView(themeButton, LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(5,0,5,0) })
        bottom.addView(appsButton, LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(5,0,5,0) })
        bottom.addView(settingsButton, LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(5,0,5,0) })
        root.addView(bottom)
        setContentView(root)
    }

    private fun updateClock() {
        if (!::clock.isInitialized) return
        val now = Date()
        clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        date.text = SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR")).format(now)
    }

    private fun appTile(label: String, pkg: String, glyph: String, t: Theme): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = rounded(t.card, 20)
            isClickable = true; isFocusable = true
            setOnClickListener { launchPackage(pkg) }
        }
        val icon = TextView(this).apply {
            text = glyph; textSize = 31f; gravity = Gravity.CENTER
            setTextColor(t.accent); typeface = Typeface.DEFAULT_BOLD
        }
        val name = TextView(this).apply {
            text = label; textSize = 12f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }
        box.addView(icon)
        box.addView(name)
        return box
    }

    private fun makeButton(label: String, t: Theme, action: () -> Unit): View =
        TextView(this).apply {
            text = label; textSize = 11f; gravity = Gravity.CENTER
            setTextColor(t.accent); typeface = Typeface.DEFAULT_BOLD
            background = rounded(t.card, 14); isClickable = true; setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
        setStroke(1, Color.argb(65, 255, 255, 255))
    }

    private fun showThemes() {
        val names = themes.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Escolha seu tema — todos gratuitos")
            .setSingleChoiceItems(names, selected) { dialog, which ->
                selected = which
                getPreferences(MODE_PRIVATE).edit().putInt("theme", selected).apply()
                dialog.dismiss()
                buildUi()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun showApps() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .sortedBy { it.loadLabel(pm).toString().lowercase(Locale.getDefault()) }
        val labels = activities.map { it.loadLabel(pm).toString() }.toTypedArray()
        val components = activities.map { it.activityInfo.packageName to it.activityInfo.name }
        AlertDialog.Builder(this).setTitle("Aplicativos instalados")
            .setItems(labels) { _, which ->
                val (pkg, cls) = components[which]
                try { startActivity(Intent().setClassName(pkg, cls)) }
                catch (_: Exception) { Toast.makeText(this, "Não foi possível abrir o aplicativo", Toast.LENGTH_SHORT).show() }
            }.setNegativeButton("Fechar", null).show()
    }

    private fun launchPackage(pkg: String) {
        try {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) startActivity(launch)
            else Toast.makeText(this, "Aplicativo não encontrado: $pkg", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir o aplicativo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSystemSettings() {
        try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        catch (_: Exception) { }
    }
}
