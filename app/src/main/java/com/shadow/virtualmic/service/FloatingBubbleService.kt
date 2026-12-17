package com.shadow.virtualmic.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.shadow.virtualmic.R
import com.shadow.virtualmic.audio.SoundEngine
import com.shadow.virtualmic.audio.SoundRepository
import kotlin.math.abs

class FloatingBubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var soundEngine: SoundEngine

    private var bubbleView: View? = null
    private var expandedView: View? = null

    private var bubbleParams: WindowManager.LayoutParams? = null
    private var isExpanded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        try {
            windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            soundEngine = SoundEngine(this)

            startForegroundNotification()
            createFloatingBubble()
            createExpandedPanel()
        } catch (e: Exception) {
            e.printStackTrace()
            stopSelf()
        }
    }

    private fun startForegroundNotification() {
        val channelId = "virtual_sound_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Virtual Sound Floating Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Virtual Sound Active")
            .setContentText("Soundboard overlay is running")
            .setSmallIcon(R.drawable.ic_logo)
            .setOngoing(true)
            .build()

        startForeground(101, notification)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createFloatingBubble() {
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        bubbleParams = WindowManager.LayoutParams(
            dpToPx(56),
            dpToPx(56),
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 200
        }

        val frame = FrameLayout(this).apply {
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0B0B18"))
                setStroke(dpToPx(2), Color.parseColor("#00F0FF"))
            }
            background = bg

            val icon = ImageView(context).apply {
                setImageResource(R.drawable.ic_logo)
                setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8))
            }
            addView(icon)
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isClick = false

        frame.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = bubbleParams!!.x
                    initialY = bubbleParams!!.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isClick = true
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) {
                        isClick = false
                    }
                    bubbleParams!!.x = initialX + dx
                    bubbleParams!!.y = initialY + dy
                    windowManager.updateViewLayout(bubbleView, bubbleParams)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (isClick) {
                        toggleExpandedPanel()
                    }
                    true
                }
                else -> false
            }
        }

        bubbleView = frame
        windowManager.addView(bubbleView, bubbleParams)
    }

    private fun createExpandedPanel() {
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val panelParams = WindowManager.LayoutParams(
            dpToPx(310),
            dpToPx(380),
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12))

            val bg = GradientDrawable().apply {
                setColor(Color.parseColor("#12121E"))
                cornerRadius = dpToPx(18).toFloat()
                setStroke(dpToPx(1), Color.parseColor("#25254A"))
            }
            background = bg

            val header = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                val title = TextView(context).apply {
                    text = "VIRTUAL SOUND"
                    setTextColor(Color.parseColor("#00F0FF"))
                    textSize = 15f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                addView(title)

                val minimizeBtn = ImageView(context).apply {
                    setImageResource(R.drawable.ic_minimize)
                    setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
                    setOnClickListener { toggleExpandedPanel() }
                }
                addView(minimizeBtn)
            }
            addView(header)

            val stopBtn = Button(context).apply {
                text = "■ STOP AUDIO"
                setTextColor(Color.parseColor("#FF3B5C"))
                setBackgroundColor(Color.parseColor("#1F1318"))
                textSize = 11f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(36)
                ).apply {
                    topMargin = dpToPx(8)
                    bottomMargin = dpToPx(8)
                }
                setOnClickListener { 
                    try { soundEngine.stopSound() } catch(_: Exception){} 
                }
            }
            addView(stopBtn)

            val scroll = ScrollView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )

                val grid = GridLayout(context).apply {
                    columnCount = 2
                    alignmentMode = GridLayout.ALIGN_BOUNDS
                    isRowOrderPreserved = false

                    SoundRepository.BUILT_IN_SOUNDS.forEach { sound ->
                        val btn = Button(context).apply {
                            text = sound.title
                            textSize = 11f
                            setTextColor(Color.parseColor("#EEF0FF"))
                            val bBg = GradientDrawable().apply {
                                setColor(Color.parseColor("#07070D"))
                                cornerRadius = dpToPx(8).toFloat()
                                setStroke(dpToPx(1), Color.parseColor("#25254A"))
                            }
                            background = bBg

                            setOnClickListener {
                                try { soundEngine.playSound(sound) } catch(_: Exception){}
                            }
                        }

                        val params = GridLayout.LayoutParams().apply {
                            width = dpToPx(136)
                            height = dpToPx(40)
                            setMargins(dpToPx(2), dpToPx(3), dpToPx(2), dpToPx(3))
                        }
                        addView(btn, params)
                    }
                }
                addView(grid)
            }
            addView(scroll)
        }

        expandedView = panel
        panel.layoutParams = panelParams
    }

    private fun toggleExpandedPanel() {
        try {
            if (isExpanded) {
                windowManager.removeView(expandedView)
                bubbleView?.visibility = View.VISIBLE
                isExpanded = false
            } else {
                bubbleView?.visibility = View.GONE
                windowManager.addView(expandedView, expandedView?.layoutParams)
                isExpanded = true
            }
        } catch (_: Exception) {}
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            soundEngine.stopSound()
            if (isExpanded) windowManager.removeView(expandedView)
            if (bubbleView != null) windowManager.removeView(bubbleView)
        } catch (_: Exception) {}
    }
}
