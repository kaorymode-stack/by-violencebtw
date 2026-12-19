
package com.violencebtw.potatosensitivity

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.content.Context

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("potato", Context.MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        title("POTATO SENSITIVITY", 26)
        title("by @violencebtw", 14)

        title("GRAPHICS SETTINGS", 18)

        slider("SATURATION", 0, 200, 100)
        slider("PIXEL TEXTURES", 1, 20, 5)
        slider("PIXEL LIGHT", 0, 100, 35)

        title("SENSITIVITY SETTINGS", 18)

        slider("FIX SENS", 1, 200, 100)
        slider("SHARP SENS", 1, 100, 50)

        val save = Button(this).apply {
            text = "SAVE PROFILE"
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "PROFILE SAVED",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        root.addView(save)

        val reset = Button(this).apply {
            text = "RESET SETTINGS"
            setOnClickListener {
                prefs.edit().clear().apply()
                recreate()
            }
        }

        root.addView(reset)

        title("STANDOFF 2 • ANDROID", 12)
    }

    private fun title(value: String, size: Int) {
        root.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 14, 0, 8)
        })
    }

    private fun slider(
        name: String,
        min: Int,
        max: Int,
        initial: Int
    ) {
        val label = TextView(this).apply {
            text = "$name: $initial"
            textSize = 14f
            setTextColor(Color.WHITE)
        }

        root.addView(label)

        val bar = SeekBar(this).apply {
            this.max = max - min
            progress = initial - min

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        val value = progress + min
                        label.text = "$name: $value"

                        prefs.edit()
                            .putInt(name, value)
                            .apply()
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        root.addView(bar)
    }
}
