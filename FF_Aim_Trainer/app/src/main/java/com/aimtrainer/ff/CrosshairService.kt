package com.aimtrainer.ff

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class CrosshairService : Service() {
    private lateinit var windowManager: WindowManager
    private var crosshair: CrosshairView? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("trainer", Context.MODE_PRIVATE)
        val size = prefs.getInt("size", 28)
        val color = prefs.getInt("color", Color.rgb(0, 255, 136))

        crosshair = CrosshairView(this, size, color)
        params = WindowManager.LayoutParams(
            size * 4, size * 4,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 250
            y = 500
        }

        crosshair?.setOnTouchListener { _, event ->
            val p = params ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    crosshair?.rememberTouch(event.rawX, event.rawY, p.x, p.y)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val delta = crosshair?.delta(event.rawX, event.rawY) ?: Pair(0f, 0f)
                    p.x = (crosshair?.startX ?: p.x).toInt() + delta.first.toInt()
                    p.y = (crosshair?.startY ?: p.y).toInt() + delta.second.toInt()
                    windowManager.updateViewLayout(crosshair, p)
                    true
                }
                else -> true
            }
        }
        windowManager.addView(crosshair, params)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onDestroy() {
        crosshair?.let {
            if (it.isAttachedToWindow) windowManager.removeView(it)
        }
        crosshair = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    class CrosshairView(context: Context, private var size: Int, private var color: Int) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        }
        private var downX = 0f
        private var downY = 0f
        var startX = 0f
            private set
        var startY = 0f
            private set

        fun rememberTouch(rawX: Float, rawY: Float, x: Int, y: Int) {
            downX = rawX
            downY = rawY
            startX = x.toFloat()
            startY = y.toFloat()
        }

        fun delta(rawX: Float, rawY: Float) = Pair(rawX - downX, rawY - downY)

        fun update(size: Int, color: Int) {
            this.size = size
            this.color = color
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            paint.color = color
            val cx = width / 2f
            val cy = height / 2f
            val arm = size.toFloat()
            val gap = size * 0.30f
            canvas.drawLine(cx - arm, cy, cx - gap, cy, paint)
            canvas.drawLine(cx + gap, cy, cx + arm, cy, paint)
            canvas.drawLine(cx, cy - arm, cx, cy - gap, paint)
            canvas.drawLine(cx, cy + gap, cx, cy + arm, paint)
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, 3.5f, paint)
            paint.style = Paint.Style.STROKE
        }
    }

    companion object {
        fun updateSettings(context: Context, size: Int, color: Int) {
            context.getSharedPreferences("trainer", Context.MODE_PRIVATE).edit()
                .putInt("size", size).putInt("color", color).apply()
            // As configurações serão aplicadas na próxima ativação da sobreposição.
        }
    }
}
