
package com.violencebtw.potatosensitivity

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("potato_settings", Context.MODE_PRIVATE)
    }

    private lateinit var preview: PixelPreview

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 25)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        fun heading(s: String, size: Float = 18f) {
            root.addView(TextView(this).apply {
                text = s
                textSize = size
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 12, 0, 8)
            })
        }

        heading("POTATO SENSITIVITY", 25f)
        heading("by @violencebtw", 13f)
        heading("STANDOFF 2 GRAPHICS", 18f)

        preview = PixelPreview(this)

        root.addView(preview,
            LinearLayout.LayoutParams(-1, 170))

        addSlider(root, "SATURATION", 0, 200, 100) {
            preview.saturation = it / 100f
            preview.invalidate()
        }

        addSlider(root, "PIXEL TEXTURES", 1, 20, 5) {
            preview.pixelSize = it
            preview.invalidate()
        }

        addSlider(root, "PIXEL LIGHT", 0, 100, 35) {
            preview.light = it / 100f
            preview.invalidate()
        }

        heading("SENSITIVITY", 18f)

        addSlider(root, "FIX SENS", 1, 200, 100) {}

        addSlider(root, "SHARP SENS", 1, 100, 50) {}

        heading("PROFILES", 18f)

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
            text = "RESET"
            setOnClickListener {
                prefs.edit().clear().apply()
                recreate()
            }
        }
        root.addView(reset)

        heading("POTATO SENSITIVITY v1.0", 12f)

        root.addView(TextView(this).apply {
            text = "Graphics controls affect the app preview. " +
                "Sensitivity controls save profile values. " +
                "They do not directly modify Standoff 2."
            textSize = 12f
            setTextColor(Color.LTGRAY)
        })
    }

    private fun addSlider(
        root: LinearLayout,
        name: String,
        min: Int,
        max: Int,
        initial: Int,
        changed: (Int) -> Unit
    ) {
        val saved = prefs.getInt(name, initial)

        val label = TextView(this).apply {
            text = "$name: $saved"
            textSize = 14f
            setTextColor(Color.WHITE)
        }

        root.addView(label)

        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (saved - min).coerceIn(0, max - min)

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        bar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        val value = progress + min

                        label.text = "$name: $value"

                        prefs.edit()
                            .putInt(name, value)
                            .apply()

                        changed(value)
                    }

                    override fun onStartTrackingTouch(
                        bar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        bar: SeekBar?
                    ) {}
                }
            )
        }

        root.addView(seek)
        changed(saved)
    }
}

class PixelPreview(context: Context) : View(context) {

    var saturation = 1f
    var pixelSize = 5
    var light = 0.35f

    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cell = (pixelSize * 3).toFloat()
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawColor(Color.BLACK)

        var y = 0f

        while (y < h) {
            var x = 0f

            while (x < w) {

                val t = (x / w + y / h) / 2f

                val r = (80 + 150 * t).toInt()
                val g = (100 + 100 * (1 - t)).toInt()
                val b = (180 - 100 * t).toInt()

                val gray = (r + g + b) / 3

                fun adjust(c: Int): Int {
                    val color = gray +
                        (c - gray) * saturation

                    return (color * (0.6f + light))
                        .toInt().coerceIn(0, 255)
                }

                paint.color = Color.rgb(
                    adjust(r),
                    adjust(g),
                    adjust(b)
                )

                canvas.drawRect(
                    x, y,
                    x + cell + 1,
                    y + cell + 1,
                    paint
                )

                x += cell
            }

            y += cell
        }
    }
}
