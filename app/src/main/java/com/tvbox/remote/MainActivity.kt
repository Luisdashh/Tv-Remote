package com.tvbox.remote

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

private data class TrailPoint(val x: Float, val y: Float, val pressure: Float)

class MainActivity : Activity() {

    private var currentVolume = 8
    private var isMuted = false
    private var isMediaMode = false
    private var isPlaying = false

    private lateinit var volumeOverlay: FrameLayout
    private lateinit var dpadContainer: LinearLayout
    private lateinit var mediaContainer: LinearLayout
    private lateinit var padTitleText: TextView

    private val colorBg = Color.parseColor("#0E1116")
    private val colorCardBg = Color.parseColor("#171B22")
    private val colorBtnBg = Color.parseColor("#262B34")
    private val colorBtnPressed = Color.parseColor("#444C59")
    private val colorOkBg = Color.parseColor("#333A44")
    private val colorBorder = Color.parseColor("#4A5260")
    private val colorBorderBright = Color.parseColor("#E2E7F0")
    private val colorTextPrimary = Color.parseColor("#F2F4F7")
    private val colorTextSecondary = Color.parseColor("#9AA2AF")
    private val colorOverlayBg = Color.parseColor("#F00A0C10")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = colorBg
        window.navigationBarColor = colorBg

        val root = FrameLayout(this).apply {
            setBackgroundColor(colorBg)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        mainLayout.addView(buildHeader())
        mainLayout.addView(spaceV(14))
        mainLayout.addView(buildControlPadCard())
        mainLayout.addView(spaceV(12))

        val touchCard = buildTouchSurfaceCard()
        mainLayout.addView(
            touchCard,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )

        mainLayout.addView(spaceV(12))
        mainLayout.addView(buildBottomButtons())

        root.addView(mainLayout)

        volumeOverlay = buildVolumeOverlay()
        volumeOverlay.visibility = View.GONE
        root.addView(volumeOverlay)

        setContentView(root)
    }

    private fun buildHeader(): LinearLayout {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), dp(4))
        }

        val titleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val iconTv = TextView(this).apply {
            text = "◈"
            setTextColor(colorBorderBright)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setPadding(0, 0, dp(8), 0)
        }

        val title = TextView(this).apply {
            text = "REMOTE"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.08f
        }

        titleLayout.addView(iconTv)
        titleLayout.addView(title)

        val muteBtn = TextView(this).apply {
            text = "✕ MUTE"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.05f
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = makeGlassBg(Color.parseColor("#1D232C"), colorBorder, dp(14), dp(1))
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).setInterpolator(OvershootInterpolator()).start()
                    }
                }
                false
            }
            setOnClickListener {
                isMuted = !isMuted
                if (isMuted) {
                    text = "● MUTED"
                    background = makeGlassBg(colorBorderBright, colorBorderBright, dp(14), dp(1))
                    setTextColor(Color.parseColor("#0E1116"))
                    Toast.makeText(this@MainActivity, "Silenciado", Toast.LENGTH_SHORT).show()
                } else {
                    text = "✕ MUTE"
                    background = makeGlassBg(Color.parseColor("#1D232C"), colorBorder, dp(14), dp(1))
                    setTextColor(colorTextPrimary)
                    Toast.makeText(this@MainActivity, "Sonido activado", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val statusBadge = TextView(this).apply {
            text = "○ OFFLINE"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.05f
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = makeGlassBg(Color.parseColor("#151A21"), Color.parseColor("#2C323D"), dp(14), dp(1))
        }

        header.addView(titleLayout)
        header.addView(muteBtn)
        header.addView(spaceH(8))
        header.addView(statusBadge)
        return header
    }
    private fun buildControlPadCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = makeGlassCardBg(dp(22))
        }

        val labelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, dp(2), dp(12))
        }

        val accentBar = View(this).apply {
            background = makeGlassBg(colorBorderBright, colorBorderBright, dp(2), 0)
            layoutParams = LinearLayout.LayoutParams(dp(3), dp(14)).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }

        padTitleText = TextView(this).apply {
            text = "CONTROL PAD"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val switchBtn = TextView(this).apply {
            text = "⇄"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            background = makeGlassBg(Color.parseColor("#232932"), colorBorder, dp(10), dp(1))
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(60).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).setInterpolator(OvershootInterpolator()).start()
                    }
                }
                false
            }
            setOnClickListener { toggleControlMode() }
        }

        labelRow.addView(accentBar)
        labelRow.addView(padTitleText)
        labelRow.addView(switchBtn)
        card.addView(labelRow)

        dpadContainer = buildDpadSection()
        mediaContainer = buildMediaSection().apply { visibility = View.GONE }

        card.addView(dpadContainer)
        card.addView(mediaContainer)
        return card
    }

    private fun buildDpadSection(): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val upRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        upRow.addView(
            createAnimatedPillButton("▲", 15f, false) { actionFeedback(it, "Arriba") },
            LinearLayout.LayoutParams(dp(124), dp(46))
        )
        container.addView(upRow)
        container.addView(spaceV(10))

        val midRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        midRow.addView(
            createAnimatedPillButton("‹", 22f, false) { actionFeedback(it, "Izquierda") },
            LinearLayout.LayoutParams(0, dp(54), 1f)
        )
        midRow.addView(spaceH(10))
        midRow.addView(
            createAnimatedPillButton("OK", 15f, true) { actionFeedback(it, "OK") },
            LinearLayout.LayoutParams(dp(124), dp(54))
        )
        midRow.addView(spaceH(10))
        midRow.addView(
            createAnimatedPillButton("›", 22f, false) { actionFeedback(it, "Derecha") },
            LinearLayout.LayoutParams(0, dp(54), 1f)
        )
        container.addView(midRow)
        container.addView(spaceV(10))

        val downRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        downRow.addView(
            createAnimatedPillButton("▼", 15f, false) { actionFeedback(it, "Abajo") },
            LinearLayout.LayoutParams(dp(124), dp(46))
        )
        container.addView(downRow)
        container.addView(spaceV(12))

        val sysRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        sysRow.addView(
            createAnimatedTwoLineButton("⌂", "HOME") { actionFeedback(it, "HOME") },
            LinearLayout.LayoutParams(0, dp(54), 1f)
        )
        sysRow.addView(spaceH(10))
        sysRow.addView(
            createAnimatedTwoLineButton("↩", "BACK") { actionFeedback(it, "BACK") },
            LinearLayout.LayoutParams(0, dp(54), 1f)
        )
        sysRow.addView(spaceH(10))
        sysRow.addView(
            createAnimatedTwoLineButton("≡", "MENU") { actionFeedback(it, "MENU") },
            LinearLayout.LayoutParams(0, dp(54), 1f)
        )
        container.addView(sysRow)

        return container
    }

    private fun buildMediaSection(): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(16))
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val prevBtn = createAnimatedTwoLineButton("«", "ATRÁS") {
            actionFeedback(it, "Anterior")
        }

        val playPauseBtn = createAnimatedPillButton("▶ / ❚❚", 15f, true) { view ->
            isPlaying = !isPlaying
            val tv = view as TextView
            tv.text = if (isPlaying) "❚❚" else "▶"
            actionFeedback(view, if (isPlaying) "Reproducir" else "Pausa")
        }

        val nextBtn = createAnimatedTwoLineButton("»", "ADELANTE") {
            actionFeedback(it, "Siguiente")
        }

        row.addView(prevBtn, LinearLayout.LayoutParams(0, dp(68), 1f))
        row.addView(spaceH(10))
        row.addView(playPauseBtn, LinearLayout.LayoutParams(0, dp(68), 1.25f))
        row.addView(spaceH(10))
        row.addView(nextBtn, LinearLayout.LayoutParams(0, dp(68), 1f))

        container.addView(row)
        return container
    }

    private fun toggleControlMode() {
        isMediaMode = !isMediaMode
        if (isMediaMode) {
            padTitleText.text = "MULTIMEDIA"
            dpadContainer.visibility = View.GONE
            mediaContainer.visibility = View.VISIBLE
        } else {
            padTitleText.text = "CONTROL PAD"
            mediaContainer.visibility = View.GONE
            dpadContainer.visibility = View.VISIBLE
        }
    }
    private fun buildTouchSurfaceCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = makeGlassCardBg(dp(22))
        }

        val labelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, dp(2), dp(10))
        }

        val accentBar = View(this).apply {
            background = makeGlassBg(colorBorderBright, colorBorderBright, dp(2), 0)
            layoutParams = LinearLayout.LayoutParams(dp(3), dp(14)).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }

        val label = TextView(this).apply {
            text = "TOUCH SURFACE"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val hintIcon = TextView(this).apply {
            text = "●"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f)
        }

        labelRow.addView(accentBar)
        labelRow.addView(label)
        labelRow.addView(hintIcon)
        card.addView(labelRow)

        val touchArea = TouchSurfaceView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            background = makeGlassBg(Color.parseColor("#1B2028"), colorBorder, dp(18), dp(1))
        }

        card.addView(touchArea)
        return card
    }

    private fun buildBottomButtons(): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

        val keyboardBtn = createAnimatedTwoLineButton("⌨", "TECLADO") {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showKeyboardDialog()
        }

        val volumeBtn = createAnimatedTwoLineButton("◐", "VOLUMEN") {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showVolumeOverlay()
        }

        row.addView(keyboardBtn, LinearLayout.LayoutParams(0, dp(64), 1f))
        row.addView(spaceH(12))
        row.addView(volumeBtn, LinearLayout.LayoutParams(0, dp(64), 1f))
        return row
    }

    private fun buildVolumeOverlay(): FrameLayout {
        val overlay = FrameLayout(this).apply {
            setBackgroundColor(colorOverlayBg)
            isClickable = true
            isFocusable = true
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setOnClickListener { hideVolumeOverlay() }
        }

        val barContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(24), dp(28), dp(24))
            isClickable = true
            background = makeGlassCardBg(dp(24))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ).apply {
                setMargins(dp(24), 0, dp(24), 0)
            }
        }

        val levelText = TextView(this).apply {
            text = currentVolume.toString()
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(16))
        }

        val seekBar = SeekBar(this).apply {
            max = 14
            progress = currentVolume - 1
            splitTrack = false
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            progressDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(4).toFloat()
                setColor(Color.parseColor("#4B515A"))
                setSize(0, dp(3))
            }

            thumb = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colorBorderBright)
                setSize(dp(22), dp(22))
                setStroke(dp(2), Color.parseColor("#0E1116"))
            }

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val newVol = progress + 1
                    if (newVol != currentVolume) {
                        currentVolume = newVol
                        levelText.text = currentVolume.toString()
                        if (fromUser) sb?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val rangeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(14), dp(6), dp(14), 0)
        }

        rangeRow.addView(TextView(this).apply {
            text = "1"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        rangeRow.addView(TextView(this).apply {
            text = "15"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        barContainer.addView(levelText)
        barContainer.addView(seekBar)
        barContainer.addView(rangeRow)
        overlay.addView(barContainer)
        return overlay
    }

    private fun showVolumeOverlay() {
        volumeOverlay.alpha = 0f
        volumeOverlay.visibility = View.VISIBLE
        volumeOverlay.animate().alpha(1f).setDuration(180).start()
    }

    private fun hideVolumeOverlay() {
        volumeOverlay.animate().alpha(0f).setDuration(150).withEndAction {
            volumeOverlay.visibility = View.GONE
        }.start()
    }

    private fun showKeyboardDialog() {
        val input = EditText(this).apply {
            hint = "Escribe texto para el TV Box..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Teclado")
            .setView(input)
            .setPositiveButton("Enviar") { _, _ ->
                val txt = input.text.toString().trim()
                if (txt.isNotEmpty()) Toast.makeText(this, "Texto listo: $txt", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }
    private fun createAnimatedPillButton(
        text: String,
        textSizeSp: Float,
        isOk: Boolean,
        onClick: (View) -> Unit
    ): TextView {
        val baseBg = if (isOk) colorOkBg else colorBtnBg
        val borderColor = if (isOk) colorBorderBright else colorBorder
        val strokePx = if (isOk) dp(2) else dp(1)

        return TextView(this).apply {
            this.text = text
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER
            background = makeGlassBg(baseBg, borderColor, dp(26), strokePx, isOkGlow = isOk)
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        v.background = makeGlassBg(colorBtnPressed, colorBorderBright, dp(26), strokePx + dp(1), isOkGlow = isOk)
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.background = makeGlassBg(baseBg, borderColor, dp(26), strokePx, isOkGlow = isOk)
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).setInterpolator(OvershootInterpolator()).start()
                    }
                }
                false
            }
            setOnClickListener(onClick)
        }
    }

    private fun createAnimatedTwoLineButton(
        icon: String,
        label: String,
        onClick: (View) -> Unit
    ): LinearLayout {
        val btn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = makeGlassBg(colorBtnBg, colorBorder, dp(20), dp(1))
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        v.background = makeGlassBg(colorBtnPressed, colorBorderBright, dp(20), dp(2))
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.background = makeGlassBg(colorBtnBg, colorBorder, dp(20), dp(1))
                        v.animate().scaleX(1f).scaleY(1f).setDuration(120).setInterpolator(OvershootInterpolator()).start()
                    }
                }
                false
            }
            setOnClickListener(onClick)
        }

        btn.addView(TextView(this).apply {
            this.text = icon
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
        })

        btn.addView(TextView(this).apply {
            this.text = label
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, 0)
        })

        return btn
    }

    private fun actionFeedback(view: View, name: String) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        Toast.makeText(this, name, Toast.LENGTH_SHORT).show()
    }

    private fun makeGlassBg(
        fillColor: Int,
        strokeColor: Int,
        radiusPx: Int,
        strokePx: Int,
        isOkGlow: Boolean = false
    ): LayerDrawable {
        val topColor = blendColor(fillColor, Color.WHITE, 0.14f)
        val bottomColor = blendColor(fillColor, Color.BLACK, 0.28f)

        val body = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, fillColor, bottomColor)
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setStroke(strokePx, strokeColor)
        }

        val specularHighlight = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#42FFFFFF"), Color.parseColor("#00FFFFFF"))
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
        }

        if (isOkGlow) {
            val outerGlow = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = (radiusPx + dp(2)).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(dp(5), Color.parseColor("#2AFFFFFF"))
            }
            val midGlow = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = radiusPx.toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), Color.parseColor("#66E8EDF5"))
            }
            return LayerDrawable(arrayOf(outerGlow, midGlow, body, specularHighlight)).apply {
                setLayerInset(0, 0, 0, 0, 0)
                setLayerInset(1, dp(2), dp(2), dp(2), dp(2))
                setLayerInset(2, dp(2), dp(2), dp(2), dp(2))
                setLayerInset(3, dp(3), dp(3), dp(3), dp(14))
            }
        }

        return LayerDrawable(arrayOf(body, specularHighlight)).apply {
            setLayerInset(1, strokePx, strokePx, strokePx, dp(16))
        }
    }

    private fun makeGlassCardBg(radiusPx: Int): LayerDrawable {
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#202630"),
                Color.parseColor("#13171D"),
                Color.parseColor("#0D1014")
            )
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setStroke(dp(1), Color.parseColor("#3B4352"))
        }

        val topRimLight = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#55FFFFFF"), Color.parseColor("#00FFFFFF"))
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
        }

        val innerGlow = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = (radiusPx - dp(1)).toFloat()
            setColor(Color.TRANSPARENT)
            setStroke(dp(1), Color.parseColor("#22FFFFFF"))
        }

        return LayerDrawable(arrayOf(base, topRimLight, innerGlow)).apply {
            setLayerInset(1, dp(1), dp(1), dp(1), dp(180))
            setLayerInset(2, dp(1), dp(1), dp(1), dp(1))
        }
    }

    private fun blendColor(base: Int, target: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val r = (Color.red(base) * inv + Color.red(target) * ratio).roundToInt().coerceIn(0, 255)
        val g = (Color.green(base) * inv + Color.green(target) * ratio).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(base) * inv + Color.blue(target) * ratio).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun spaceV(dpHeight: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(dpHeight))
    }

    private fun spaceH(dpWidth: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(dpWidth), LinearLayout.LayoutParams.MATCH_PARENT)
    }

    private inner class TouchSurfaceView(activity: Activity) : View(activity) {
        private val trail = ArrayList<TrailPoint>()
        private val maxTrailPoints = 22
        private var isTouching = false

        private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat()
        }

        private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorderBright
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        private val tipDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorderBright
            style = Paint.Style.FILL
        }

        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTextPrimary
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 13f, resources.displayMetrics
            )
            textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f

            ripplePaint.alpha = 30
            canvas.drawCircle(cx, cy - dp(10), dp(46).toFloat(), ripplePaint)
            ripplePaint.alpha = 55
            canvas.drawCircle(cx, cy - dp(10), dp(30).toFloat(), ripplePaint)
            ripplePaint.alpha = 110
            canvas.drawCircle(cx, cy - dp(10), dp(14).toFloat(), ripplePaint)

            tipDotPaint.alpha = 200
            canvas.drawCircle(cx, cy - dp(10), dp(3).toFloat(), tipDotPaint)

            canvas.drawText("Desliza para navegar", cx, cy + dp(56), textPaint)

            if (trail.size >= 2) {
                val lastIdx = trail.size - 1
                for (i in 1..lastIdx) {
                    val prev = trail[i - 1]
                    val curr = trail[i]
                    val ratio = i.toFloat() / lastIdx.toFloat()
                    val tipMaxWidth = dp(10).toFloat() * curr.pressure.coerceIn(0.6f, 1.4f)
                    trailPaint.strokeWidth = 2f + (tipMaxWidth - 2f) * ratio
                    trailPaint.alpha = (45 + 210 * ratio).toInt().coerceIn(0, 255)
                    canvas.drawLine(prev.x, prev.y, curr.x, curr.y, trailPaint)
                }

                val tailStart = trail.first()
                tipDotPaint.alpha = 180
                canvas.drawCircle(tailStart.x, tailStart.y, 1.5f, tipDotPaint)
            }

            if (isTouching && trail.isNotEmpty()) {
                val tip = trail.last()
                val tipRadius = (dp(5) * tip.pressure.coerceIn(0.7f, 1.4f))
                tipDotPaint.alpha = 255
                canvas.drawCircle(tip.x, tip.y, tipRadius, tipDotPaint)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isTouching = true
                    trail.clear()
                    trail.add(TrailPoint(event.x, event.y, event.pressure))
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    trail.add(TrailPoint(event.x, event.y, event.pressure))
                    if (trail.size > maxTrailPoints) {
                        trail.removeAt(0)
                    }
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isTouching = false
                    trail.clear()
                    invalidate()
                    return true
                }
            }
            return super.onTouchEvent(event)
        }
    }
}
