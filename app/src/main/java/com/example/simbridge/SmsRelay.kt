package com.example.simbridge

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast

object SmsRelay {
    @Volatile var latestReceived: Pair<String, String>? = null

    @Suppress("DEPRECATION")
    fun send(context: Context, destination: String, body: String) {
        try {
            SmsManager.getDefault().sendTextMessage(destination, null, body, null, null)
            Toast.makeText(context, "SMS submitted to cellular network", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "SMS failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
