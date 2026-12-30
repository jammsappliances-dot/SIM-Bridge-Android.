package com.example.simbridge

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.Payload
import java.nio.charset.StandardCharsets
import java.util.concurrent.CopyOnWriteArraySet

/** In-process transport registry. Production builds must persist pairing keys and authenticate messages. */
object NearbySession {
    @Volatile private var appContext: Context? = null
    private val endpoints = CopyOnWriteArraySet<String>()

    fun initialise(context: Context) { appContext = context.applicationContext }
    fun connected(endpointId: String) { endpoints.add(endpointId) }
    fun disconnected(endpointId: String) { endpoints.remove(endpointId) }
    fun hasConnections(): Boolean = endpoints.isNotEmpty()

    fun send(message: String) {
        val context = appContext ?: return
        val payload = Payload.fromBytes(message.toByteArray(StandardCharsets.UTF_8))
        endpoints.forEach { endpoint ->
            Nearby.getConnectionsClient(context).sendPayload(endpoint, payload)
        }
    }
}
