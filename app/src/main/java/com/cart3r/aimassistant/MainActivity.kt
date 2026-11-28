package com.cart3r.aimassistant

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val requestCodeOverlay = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(0xFF090909.toInt())
        }
        val title = TextView(this).apply {
            text = "CART3R • AIM ASSISTANT"
            textSize = 23f
            setTextColor(0xFFFF4055.toInt())
            gravity = Gravity.CENTER
        }
        val desc = TextView(this).apply {
            text = "\nAssistant indépendant : réglages manuels, minuteur de concentration et panneau flottant.\n\nCette application ne lit pas l'écran du jeu, ne déplace pas le viseur et n'envoie aucune entrée au jeu."
            textSize = 15f
            setTextColor(0xFFE0D6D8.toInt())
            gravity = Gravity.CENTER
        }
        val permission = Button(this).apply {
            text = "Autoriser l'affichage par-dessus les autres applis"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))
                    startActivityForResult(intent, requestCodeOverlay)
                } else {
                    Toast.makeText(this@MainActivity, "Autorisation déjà accordée", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val start = Button(this).apply {
            text = "Activer le panneau flottant"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "Accorde d'abord l'autorisation d'affichage", Toast.LENGTH_LONG).show()
                } else {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    Toast.makeText(this@MainActivity, "Panneau flottant activé", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val stop = Button(this).apply {
            text = "Arrêter le panneau flottant"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                Toast.makeText(this@MainActivity, "Panneau arrêté", Toast.LENGTH_SHORT).show()
            }
        }
        val footer = TextView(this).apply {
            text = "\nVersion 1.0 • Android 6.0+"
            textSize = 12f
            setTextColor(0xFF9B858A.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title)
        root.addView(desc)
        root.addView(permission, matchWrap())
        root.addView(start, matchWrap())
        root.addView(stop, matchWrap())
        root.addView(footer)
        setContentView(root)
    }

    private fun matchWrap(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = 18
        }
}
