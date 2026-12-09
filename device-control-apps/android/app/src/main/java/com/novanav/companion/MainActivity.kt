package com.novanav.companion

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.security.SecureRandom

class MainActivity : ComponentActivity() {
    private lateinit var serverInput: EditText
    private lateinit var roomView: TextView
    private lateinit var statusView: TextView
    private lateinit var remoteControlSwitch: Switch
    private val prefs by lazy { getSharedPreferences("companion", Context.MODE_PRIVATE) }
    private var approvalDialog: AlertDialog? = null

    private val captureConsent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val server = normalizeServer(serverInput.text.toString().trim())
            prefs.edit().putString("server", server).apply()
            val service = Intent(this, ScreenShareService::class.java).apply {
                action = ScreenShareService.ACTION_START
                putExtra(ScreenShareService.EXTRA_SERVER, server)
                putExtra(ScreenShareService.EXTRA_ROOM, currentRoom())
                putExtra(ScreenShareService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenShareService.EXTRA_RESULT_DATA, result.data)
            }
            ContextCompat.startForegroundService(this, service)
            setStatus("Starting — Android screen capture is active only after this consent.")
        } else {
            setStatus("Screen sharing is off. Android capture permission was not granted.")
        }
    }

    private val statusReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.getStringExtra(ScreenShareService.EXTRA_STATUS)?.let(::setStatus)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureRoom()
        buildUi()
        serverInput.setText(prefs.getString("server", "wss://your-server.example"))
        showRoom()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 73)
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(ScreenShareService.ACTION_STATUS)
        ContextCompat.registerReceiver(this, statusReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        RemoteControlGate.registerApprovalUi { connectionId ->
            runOnUiThread { showControlApproval(connectionId) }
        }
    }

    override fun onStop() {
        RemoteControlGate.unregisterApprovalUi()
        approvalDialog?.dismiss()
        approvalDialog = null
        try { unregisterReceiver(statusReceiver) } catch (_: IllegalArgumentException) { }
        super.onStop()
    }

    private fun showControlApproval(connectionId: String) {
        if (isFinishing || isDestroyed || !RemoteControlGate.isControllerActive() || !RemoteControlGate.isPending(connectionId)) {
            sendControlDecision(connectionId, false)
            return
        }
        approvalDialog?.dismiss()
        var decisionSent = false
        fun decide(allow: Boolean) {
            if (!decisionSent) { decisionSent = true; sendControlDecision(connectionId, allow) }
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Allow remote control?")
            .setMessage("A controller in the paired room is requesting permission to tap, swipe, Back, or Home on this phone. Approve only if you recognize the controller. Approval ends when this controller disconnects or sharing stops.")
            .setPositiveButton("Allow this controller") { _, _ -> decide(true) }
            .setNegativeButton("Deny") { _, _ -> decide(false) }
            .create()
        dialog.setOnCancelListener { decide(false) }
        dialog.setOnDismissListener {
            decide(false)
            if (approvalDialog === dialog) approvalDialog = null
        }
        approvalDialog = dialog
        dialog.show()
    }

    private fun sendControlDecision(connectionId: String, allow: Boolean) {
        val intent = Intent(this, ScreenShareService::class.java).apply {
            action = ScreenShareService.ACTION_CONTROL_DECISION
            putExtra(ScreenShareService.EXTRA_CONTROL_ID, connectionId)
            putExtra(ScreenShareService.EXTRA_CONTROL_ALLOW, allow)
        }
        startService(intent)
    }

    private fun buildUi() {
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        val scroll = ScrollView(this).apply { addView(column) }
        setContentView(scroll)

        column.addView(TextView(this).apply {
            text = "Opt-in Screen Companion"
            textSize = 24f
            setTextColor(0xff17253b.toInt())
        }, match())
        column.addView(TextView(this).apply {
            text = "Pair this phone with your controller using the private room code. Screen video starts only after you press Start and accept Android’s screen-capture prompt. Remote input is a separate, off-by-default choice, requires this app’s Accessibility service, and still needs your fresh approval on the phone for every controller connection. This setting alone never grants control. A persistent notification stays visible while sharing."
            textSize = 15f
            setPadding(0, 12, 0, 18)
        }, match())
        column.addView(TextView(this).apply {
            text = "Separate local consent for remote input (tap, swipe, Back, Home):"
            setPadding(0, 4, 0, 4)
        }, match())
        remoteControlSwitch = Switch(this).apply {
            text = "Allow remote input during screen sharing"
            isChecked = RemoteControlGate.isOptedIn(this@MainActivity)
            setOnCheckedChangeListener { _, enabled ->
                RemoteControlGate.setOptIn(this@MainActivity, enabled)
                setStatus(if (enabled) "Remote input locally opted in; Android Accessibility must also be enabled." else "Remote input disabled on this phone.")
            }
        }
        column.addView(remoteControlSwitch, match())
        column.addView(Button(this).apply {
            text = "Open Android Accessibility settings (required)"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Could not open Accessibility settings.", Toast.LENGTH_LONG).show()
                }
            }
        }, match())
        column.addView(TextView(this).apply {
            text = "Remote input is blocked in this app and common Android settings, permission, installer, lock-screen, and system UI windows."
            textSize = 13f
            setPadding(0, 4, 0, 18)
        }, match())
        column.addView(TextView(this).apply { text = "Signaling server (WSS required; WS is allowed only for localhost/dev):" }, match())
        serverInput = EditText(this).apply {
            hint = "wss://host.example"
            setSingleLine(true)
            setText(prefs.getString("server", ""))
        }
        column.addView(serverInput, match())
        column.addView(TextView(this).apply {
            text = "Device pairing code — 32 random bytes (keep private):"
            setPadding(0, 14, 0, 4)
        }, match())
        roomView = TextView(this).apply {
            textSize = 14f
            setTextIsSelectable(true)
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xffeef2f7.toInt())
        }
        column.addView(roomView, match())
        column.addView(Button(this).apply {
            text = "Reset / revoke pairing code"
            setOnClickListener {
                RemoteControlGate.endSession()
                stopService(Intent(this@MainActivity, ScreenShareService::class.java))
                prefs.edit().putString("room", createSecret()).apply()
                showRoom()
                setStatus("Pairing code revoked. Share the new code only with your controller.")
            }
        }, match())
        column.addView(Button(this).apply {
            text = "Start screen sharing"
            setOnClickListener { beginCaptureConsent() }
        }, match())
        column.addView(Button(this).apply {
            text = "Stop sharing now"
            setOnClickListener {
                RemoteControlGate.endSession()
                stopService(Intent(this@MainActivity, ScreenShareService::class.java))
                setStatus("Screen sharing stopped.")
            }
        }, match())
        statusView = TextView(this).apply {
            textSize = 14f
            setPadding(0, 16, 0, 0)
            gravity = Gravity.START
        }
        column.addView(statusView, match())
    }

    private fun beginCaptureConsent() {
        val rawServer = serverInput.text.toString().trim()
        val server = try { normalizeServer(rawServer) } catch (e: IllegalArgumentException) {
            Toast.makeText(this, e.message ?: "Invalid server URL", Toast.LENGTH_LONG).show()
            return
        }
        prefs.edit().putString("server", server).apply()
        captureConsent.launch((getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager).createScreenCaptureIntent())
    }

    private fun normalizeServer(raw: String): String {
        require(raw.isNotBlank()) { "Enter your signaling server URL." }
        val uri = Uri.parse(raw)
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        require(!host.isNullOrBlank()) { "Server URL needs a valid host." }
        val localHosts = setOf("localhost", "127.0.0.1", "::1", "10.0.2.2")
        require(scheme == "wss" || (scheme == "ws" && host in localHosts)) {
            "Use wss://. Plain ws:// is restricted to localhost/dev hosts."
        }
        require(uri.userInfo == null && uri.query == null && uri.fragment == null) { "Do not include credentials, query, or fragment in the server URL." }
        var base = raw.trim().trimEnd('/')
        if (!base.endsWith("/ws")) base += "/ws"
        return base
    }

    private fun ensureRoom() {
        if (prefs.getString("room", null).isNullOrBlank()) prefs.edit().putString("room", createSecret()).apply()
    }

    private fun currentRoom() = prefs.getString("room", "") ?: ""

    private fun showRoom() {
        roomView.text = currentRoom()
    }

    private fun createSecret(): String {
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun setStatus(text: String) {
        if (::statusView.isInitialized) statusView.text = "Status: $text"
    }

    private fun match() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}
