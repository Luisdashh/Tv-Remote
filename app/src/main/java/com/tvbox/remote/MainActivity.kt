package com.tvbox.remote

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private var currentVolume = 8
    private lateinit var volumeOverlay: FrameLayout

    private val colorBg = Color.parseColor("#1D2024")
    private val colorCardBg = Color.parseColor("#25292E")
    private val colorBtnBg = Color.parseColor("#4B515A")
    private val colorBtnPressed = Color.parseColor("#636B76")
    private val colorOkBg = Color.parseColor("#5A616C")
    private val colorBorder = Color.parseColor("#9BA1AA")
    private val colorBorderBright = Color.parseColor("#F0F2F5")
    private val colorTextPrimary = Color.parseColor("#F2F4F7")
    private val colorTextSecondary = Color.parseColor("#C2C7CF")
    private val colorOverlayBg = Color.parseColor("#E6141619")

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
            setPadding(dp(16), dp(22), dp(16), dp(16))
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
        val touchParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
        mainLayout.addView(touchCard, touchParams)

        mainLayout.addView(spaceV(12))
        mainLayout.addView(buildBottomButtons())

        val footer = TextView(this).apply {
            text = "CONCEPTO VISUAL · MONOCROMÁTICO"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(2))
        }
        mainLayout.addView(footer)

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
            setPadding(dp(4), 0, dp(4), dp(8))
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val title = TextView(this).apply {
            text = "REMOTE"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.06f
        }

        val subtitle = TextView(this).apply {
            text = "UNIVERSAL CONTROLLER"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            letterSpacing = 0.08f
        }

        titleCol.addView(title)
        titleCol.addView(subtitle)

        val statusBadge = TextView(this).apply {
            text = "OFFLINE"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            setPadding(dp(12), dp(5), dp(12), dp(5))
            background = makeRoundedBg(Color.parseColor("#353A42"), colorBorder, dp(12), dp(1))
        }

        header.addView(titleCol)
        header.addView(statusBadge)
        return header
    }

    private fun buildControlPadCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
            background = makeRoundedBg(colorCardBg, colorBorder, dp(18), dp(1))
        }

        val labelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, dp(2), dp(12))
        }

        val label = TextView(this).apply {
            text = "CONTROL PAD"
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val icon = TextView(this).apply {
            text = "⇄"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }

        labelRow.addView(label)
        labelRow.addView(icon)
        card.addView(labelRow)

        val upRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val upBtn = createPillButton("▲", 16f, isOk = false) {
            actionFeedback(it, "Arriba")
        }
        upRow.addView(upBtn, LinearLayout.LayoutParams(dp(118), dp(46)))
        card.addView(upRow)
        card.addView(spaceV(10))

        val midRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val leftBtn = createPillButton("‹", 24f, isOk = false) {
            actionFeedback(it, "Izquierda")
        }
        val okBtn = createPillButton("OK", 15f, isOk = true) {
            actionFeedback(it, "OK")
        }
        val rightBtn = createPillButton("›", 24f, isOk = false) {
            actionFeedback(it, "Derecha")
        }

        midRow.addView(leftBtn, LinearLayout.LayoutParams(0, dp(52), 1f))
        midRow.addView(spaceH(10))
        midRow.addView(okBtn, LinearLayout.LayoutParams(dp(118), dp(52)))
        midRow.addView(spaceH(10))
        midRow.addView(rightBtn, LinearLayout.LayoutParams(0, dp(52), 1f))
        card.addView(midRow)
        card.addView(spaceV(10))

        val downRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val downBtn = createPillButton("▼", 16f, isOk = false) {
            actionFeedback(it, "Abajo")
        }
        downRow.addView(downBtn, LinearLayout.LayoutParams(dp(118), dp(46)))
        card.addView(downRow)
        card.addView(spaceV(14))

        val sysRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val homeBtn = createTwoLineButton("⌂", "HOME") { actionFeedback(it, "HOME") }
        val backBtn = createTwoLineButton("↩", "BACK") { actionFeedback(it, "BACK") }
        val menuBtn = createTwoLineButton("≡", "MENU") { actionFeedback(it, "MENU") }

        sysRow.addView(homeBtn, LinearLayout.LayoutParams(0, dp(54), 1f))
        sysRow.addView(spaceH(10))
        sysRow.addView(backBtn, LinearLayout.LayoutParams(0, dp(54), 1f))
        sysRow.addView(spaceH(10))
        sysRow.addView(menuBtn, LinearLayout.LayoutParams(0, dp(54), 1f))
        card.addView(sysRow)

        return card
    }

    private fun buildTouchSurfaceCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
            background = makeRoundedBg(colorCardBg, colorBorder, dp(18), dp(1))
        }

        val labelRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), 0, dp(2), dp(10))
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
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
        }

        labelRow.addView(label)
        labelRow.addView(hintIcon)
        card.addView(labelRow)

        val touchArea = TouchSurfaceView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            background = makeRoundedBg(Color.parseColor("#3B4048"), colorBorder, dp(16), dp(1))
        }

        card.addView(touchArea)
        return card
    }

    private fun buildBottomButtons(): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val keyboardBtn = createTwoLineButton("⌨", "TECLADO") {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showKeyboardDialog()
        }

        val volumeBtn = createTwoLineButton("🔊", "VOLUMEN") {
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
            setOnClickListener {
                hideVolumeOverlay()
            }
        }

        val barContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(20), dp(28), dp(20))
            isClickable = true
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        val levelText = TextView(this).apply {
            text = currentVolume.toString()
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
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

            val trackBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(4).toFloat()
                setColor(Color.parseColor("#4B515A"))
                setSize(0, dp(3))
            }
            progressDrawable = trackBg

            thumb = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colorBorderBright)
                setSize(dp(22), dp(22))
                setStroke(dp(2), Color.parseColor("#1D2024"))
            }

            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val newVol = progress + 1
                    if (newVol != currentVolume) {
                        currentVolume = newVol
                        levelText.text = currentVolume.toString()
                        if (fromUser) {
                            sb?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        }
                    }
                }

                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val rangeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(14), dp(6), dp(14), 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val minLabel = TextView(this).apply {
            text = "1"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val maxLabel = TextView(this).apply {
            text = "15"
            setTextColor(colorTextSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        rangeRow.addView(minLabel)
        rangeRow.addView(maxLabel)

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
                if (txt.isNotEmpty()) {
                    Toast.makeText(this, "Texto listo: $txt", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun createPillButton(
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
            background = makeRoundedBg(baseBg, borderColor, dp(26), strokePx)
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.background = makeRoundedBg(colorBtnPressed, colorBorderBright, dp(26), strokePx)
                        v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(70).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.background = makeRoundedBg(baseBg, borderColor, dp(26), strokePx)
                        v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                    }
                }
                false
            }
            setOnClickListener(onClick)
        }
    }

    private fun createTwoLineButton(
        icon: String,
        label: String,
        onClick: (View) -> Unit
    ): LinearLayout {
        val btn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = makeRoundedBg(colorBtnBg, colorBorder, dp(20), dp(1))
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.background = makeRoundedBg(colorBtnPressed, colorBorderBright, dp(20), dp(1))
                        v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(70).start()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.background = makeRoundedBg(colorBtnBg, colorBorder, dp(20), dp(1))
                        v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                    }
                }
                false
            }
            setOnClickListener(onClick)
        }

        val iconTv = TextView(this).apply {
            this.text = icon
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
        }

        val labelTv = TextView(this).apply {
            this.text = label
            setTextColor(colorTextPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.06f
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, 0)
        }

        btn.addView(iconTv)
        btn.addView(labelTv)
        return btn
    }

    private fun actionFeedback(view: View, name: String) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        Toast.makeText(this, name, Toast.LENGTH_SHORT).show()
    }

    private fun makeRoundedBg(fillColor: Int, strokeColor: Int, radiusPx: Int, strokePx: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setColor(fillColor)
            setStroke(strokePx, strokeColor)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).roundToInt()
    }

    private fun spaceV(dpHeight: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(dpHeight)
            )
        }
    }

    private fun spaceH(dpWidth: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(dpWidth),
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }
    }

    private inner class TouchSurfaceView(activity: Activity) : View(activity) {
        private var touchX = -1f
        private var touchY = -1f
        private var isTouching = false

        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorderBright
            style = Paint.Style.FILL
        }

        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#66FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
        }

        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTextPrimary
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 13f, resources.displayMetrics
            )
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTextPrimary
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 20f, resources.displayMetrics
            )
            textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            canvas.drawText("☝", cx, cy - dp(6), iconPaint)
            canvas.drawText("Desliza para navegar", cx, cy + dp(18), textPaint)

            if (isTouching && touchX >= 0 && touchY >= 0) {
                canvas.drawCircle(touchX, touchY, dp(16).toFloat(), ringPaint)
                canvas.drawCircle(touchX, touchY, dp(5).toFloat(), dotPaint)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isTouching = true
                    touchX = event.x
                    touchY = event.y
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    touchX = event.x
                    touchY = event.y
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isTouching = false
                    invalidate()
                    return true
                }
            }
            return super.onTouchEvent(event)
        }
    }
}
