package com.example.phoneoverlaylibrary

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.bumptech.glide.Glide

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View
    private lateinit var telephonyManager: TelephonyManager
    private val TAG = "OverlayService"

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        telephonyManager = getSystemService(TELEPHONY_SERVICE) as TelephonyManager

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null, false)

        val layoutFlag = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        windowManager.addView(overlayView, params)

        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
    }

    private val phoneStateListener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            when (state) {
                TelephonyManager.CALL_STATE_RINGING -> {
                    Log.d(TAG, "Phone state: RINGING, Incoming number: $phoneNumber")
                    updateOverlay(phoneNumber)
                }
                TelephonyManager.CALL_STATE_OFFHOOK, TelephonyManager.CALL_STATE_IDLE -> {
                    Log.d(TAG, "Phone state: ${if (state == TelephonyManager.CALL_STATE_OFFHOOK) "OFFHOOK" else "IDLE"}, Incoming number: $phoneNumber")
                    stopSelf()
                }
            }
        }
    }

    private fun updateOverlay(phoneNumber: String?) {
        val callerInfo = CallerInfoUtils.getCallerInfo(this, phoneNumber)

        val callerNameTextView = overlayView.findViewById<TextView>(R.id.callerName)
        val callerNumberTextView = overlayView.findViewById<TextView>(R.id.callerNumber)
        val callerImageView = overlayView.findViewById<ImageView>(R.id.callerImage)

        callerNameTextView.text = callerInfo?.name ?: "Happy Day"
        callerNumberTextView.text = phoneNumber ?: "Unknown"

        val imageResId = callerInfo?.imageName?.let {
            resources.getIdentifier(it, "drawable", packageName)
        } ?: R.drawable.default_image

        Glide.with(this)
            .load(imageResId)
            .into(callerImageView)

        Log.d(TAG, "Caller info: name=${callerInfo?.name}, imageResId=$imageResId")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::overlayView.isInitialized) {
            windowManager.removeView(overlayView)
        }
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
    }
}
