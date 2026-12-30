package com.example.simbridge

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    private val serviceId = "com.example.simbridge"
    private lateinit var status: TextView
    private var role = if (BuildConfig.DEFAULT_ROLE == "GATEWAY") Role.GATEWAY else Role.CLIENT

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        status.text = if (result.values.all { it }) "Permissions granted. Choose a device role."
        else "Some permissions were denied. Enable required permissions in Android Settings."
    }

    private val lifecycle = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(id: String, info: ConnectionInfo) {
            // Never silently trust an unknown nearby device.
            runOnUiThread {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Pair with ${info.endpointName}?")
                    .setMessage("Compare this code on both phones: ${info.authenticationToken}. Accept only if the codes match.")
                    .setNegativeButton("Reject") { _, _ -> Nearby.getConnectionsClient(this@MainActivity).rejectConnection(id) }
                    .setPositiveButton("Accept") { _, _ -> Nearby.getConnectionsClient(this@MainActivity).acceptConnection(id, payloadCallback) }
                    .setCancelable(false).show()
            }
        }
        override fun onConnectionResult(id: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                NearbySession.connected(id)
                status.text = "Connected. SMS relay is ready while this gateway session is active."
                if (role == Role.GATEWAY) NearbySession.send("SIMBRIDGE_READY")
            } else status.text = "Connection failed: ${result.status.statusCode}"
        }
        override fun onDisconnected(id: String) {
            NearbySession.disconnected(id)
            status.text = "Disconnected. Reconnect from the device screen."
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(id: String, payload: Payload) {
            val message = payload.asBytes()?.toString(StandardCharsets.UTF_8) ?: return
            runOnUiThread { status.text = when {
                message == "SIMBRIDGE_READY" -> "Gateway connected. Ready to relay messages."
                message.startsWith("SMS_RECEIVED|") -> {
                    val parts = message.split("|", limit = 3)
                    if (parts.size == 3) "SMS from ${parts[1]}: ${parts[2]}" else "Received SMS event"
                }
                message.startsWith("CLIENT_SMS|") -> "SMS request received (sending is not enabled in this starter UI)."
                else -> "Received: $message"
            } }
        }
        override fun onPayloadTransferUpdate(id: String, update: PayloadTransferUpdate) {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NearbySession.initialise(this)
        status = TextView(this).apply { text = "SIM Bridge v0.2 — Android 12 gateway compatible"; textSize = 16f }
        val ask = Button(this).apply { text = "Request permissions"; setOnClickListener { requestPermissions() } }
        val gateway = Button(this).apply { text = "Use as Xiaomi SIM Gateway"; setOnClickListener { role = Role.GATEWAY; startKeepAlive(); startAdvertising() } }
        val client = Button(this).apply { text = "Use as Samsung Client"; setOnClickListener { role = Role.CLIENT; startKeepAlive(); startDiscovery() } }
        val stop = Button(this).apply { text = "Stop connection advertising/discovery"; setOnClickListener {
            Nearby.getConnectionsClient(this@MainActivity).stopAdvertising()
            Nearby.getConnectionsClient(this@MainActivity).stopDiscovery()
            status.text = "Advertising/discovery stopped. Existing connections may remain active."
        } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 32)
            addView(status); addView(ask); addView(gateway); addView(client); addView(stop)
        })
    }

    private fun startKeepAlive() {
        val intent = Intent(this, ConnectionKeepAliveService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.SEND_SMS, Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_PHONE_STATE, Manifest.permission.READ_CALL_LOG,
            Manifest.permission.CALL_PHONE
        )
        if (Build.VERSION.SDK_INT >= 33) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
            permissions += Manifest.permission.NEARBY_WIFI_DEVICES
        }
        if (Build.VERSION.SDK_INT >= 31) {
            permissions += Manifest.permission.BLUETOOTH_SCAN
            permissions += Manifest.permission.BLUETOOTH_ADVERTISE
            permissions += Manifest.permission.BLUETOOTH_CONNECT
        } else permissions += Manifest.permission.ACCESS_FINE_LOCATION
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun startAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(Strategy.P2P_POINT_TO_POINT).build()
        Nearby.getConnectionsClient(this).startAdvertising(android.os.Build.MODEL, serviceId, lifecycle, options)
            .addOnSuccessListener { status.text = "Xiaomi gateway advertising. Start Client on Samsung." }
            .addOnFailureListener { status.text = "Advertising error: ${it.localizedMessage}" }
    }

    private fun startDiscovery() {
        val options = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_POINT_TO_POINT).build()
        Nearby.getConnectionsClient(this).startDiscovery(serviceId, object : EndpointDiscoveryCallback() {
            override fun onEndpointFound(id: String, info: DiscoveredEndpointInfo) {
                status.text = "Found ${info.endpointName}. Requesting secure pairing..."
                Nearby.getConnectionsClient(this@MainActivity).requestConnection(android.os.Build.MODEL, id, lifecycle)
            }
            override fun onEndpointLost(id: String) {}
        }, options).addOnSuccessListener { status.text = "Searching for Xiaomi gateway..." }
            .addOnFailureListener { status.text = "Discovery error: ${it.localizedMessage}" }
    }

    enum class Role { GATEWAY, CLIENT }
}
