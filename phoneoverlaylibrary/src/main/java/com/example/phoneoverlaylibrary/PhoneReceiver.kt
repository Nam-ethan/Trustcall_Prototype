package com.example.phoneoverlaylibrary

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log

class PhoneReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == "android.intent.action.PHONE_STATE") {
            val telephonyManager = context?.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            telephonyManager.listen(object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    when (state) {
                        TelephonyManager.CALL_STATE_RINGING -> {
                            Log.d("PhoneReceiver", "Phone state: RINGING, Incoming number: $phoneNumber")
                            val overlayIntent = Intent(context, OverlayService::class.java)
                            overlayIntent.putExtra("phone_number", phoneNumber)
                            context?.startService(overlayIntent)
                        }
                        TelephonyManager.CALL_STATE_OFFHOOK, TelephonyManager.CALL_STATE_IDLE -> {
                            Log.d("PhoneReceiver", "Phone state: ${if (state == TelephonyManager.CALL_STATE_OFFHOOK) "OFFHOOK" else "IDLE"}, Incoming number: $phoneNumber")
                            val stopIntent = Intent(context, OverlayService::class.java)
                            context?.stopService(stopIntent)
                        }
                    }
                }
            }, PhoneStateListener.LISTEN_CALL_STATE)
        }
    }
}
