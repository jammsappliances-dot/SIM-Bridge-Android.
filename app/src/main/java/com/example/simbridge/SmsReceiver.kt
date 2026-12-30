package com.example.simbridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return
        val sender = messages.firstOrNull()?.originatingAddress.orEmpty()
        val body = messages.joinToString("") { it.messageBody.orEmpty() }
        // The content is sent only to an explicitly paired, currently connected client.
        // No SMS content is written to Logcat or persistent storage by this receiver.
        NearbySession.send("SMS_RECEIVED|${sender.replace('|', ' ')}|${body.replace('|', ' ')}")
    }
}
