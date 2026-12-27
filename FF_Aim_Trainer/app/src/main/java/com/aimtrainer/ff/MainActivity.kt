package com.aimtrainer.ff

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var selectedColor = Color.rgb(0, 255, 136)
    private var selectedSize = 28

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(Color.rgb(16, 20, 24))
        }

        val title = TextView(this).apply {
            text = "FF AIM TRAINER"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Treine posicionamento e consistência da mira"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 28)
        }
        root.addView(subtitle, matchWrap())

        val permissionInfo = TextView(this).apply {
            text = "A mira aparece como uma sobreposição visual. Ela não detecta jogadores, não movimenta a mira do jogo e não dispara automaticamente."
            textSize = 14f
            setTextColor(Color.rgb(190, 205, 215))
            setPadding(0, 0, 0, 20)
        }
        root.addView(permissionInfo, matchWrap())

        root.addView(section("Tamanho da mira"))
        val sizeLabel = TextView(this).apply {
            text = "Tamanho: $selectedSize"
            setTextColor(Color.WHITE)
        }
        root.addView(sizeLabel, matchWrap())

        val sizeBar = SeekBar(this).apply {
            max = 70
            progress = selectedSize - 10
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    selectedSize = progress + 10
                    sizeLabel.text = "Tamanho: $selectedSize"
                    CrosshairService.updateSettings(this@MainActivity, selectedSize, selectedColor)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        root.addView(sizeBar, matchWrap())

        root.addView(section("Cor"))
        val colors = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val palette = listOf(
            "Verde" to Color.rgb(0, 255, 136),
            "Vermelho" to Color.RED,
            "Azul" to Color.CYAN,
            "Amarelo" to Color.YELLOW,
            "Branco" to Color.WHITE
        )
        palette.forEach { (name, color) ->
            val b = Button(this).apply {
                text = name
                setOnClickListener {
                    selectedColor = color
                    CrosshairService.updateSettings(this@MainActivity, selectedSize, selectedColor)
                    Toast.makeText(this@MainActivity, "Cor: $name", Toast.LENGTH_SHORT).show()
                }
            }
            colors.addView(b, LinearLayout.LayoutParams(0, 52, 1f).apply {
                setMargins(2, 4, 2, 4)
            })
        }
        root.addView(colors, matchWrap())

        val start = Button(this).apply {
            text = "ATIVAR MIRA FLUTUANTE"
            setOnClickListener { enableOverlay() }
        }
        root.addView(start, matchWrap())

        val stop = Button(this).apply {
            text = "DESATIVAR MIRA"
            setOnClickListener {
                stopService(Intent(this@MainActivity, CrosshairService::class.java))
                Toast.makeText(this@MainActivity, "Mira desativada", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(stop, matchWrap())

        val hint = TextView(this).apply {
            text = "Dica: depois de ativar, arraste a mira pela tela. Para removê-la, volte ao app e toque em Desativar."
            setTextColor(Color.LTGRAY)
            textSize = 13f
            setPadding(0, 20, 0, 0)
        }
        root.addView(hint, matchWrap())
        setContentView(root)
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Permita 'Sobrepor a outros apps' e volte aqui.", Toast.LENGTH_LONG).show()
            return
        }
        CrosshairService.updateSettings(this, selectedSize, selectedColor)
        startService(Intent(this, CrosshairService::class.java))
        Toast.makeText(this, "Mira flutuante ativada", Toast.LENGTH_SHORT).show()
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 17f
        setTextColor(Color.rgb(0, 255, 136))
        setPadding(0, 18, 0, 6)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
