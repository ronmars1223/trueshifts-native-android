package example.trueshifts.preview

import android.app.*
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.facebook.react.ReactPackage
import com.facebook.react.bridge.*
import com.facebook.react.uimanager.ViewManager
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

private const val CHANNEL = "staff_updates"
private const val OPEN = "example.trueshifts.OPEN_INBOX"
private const val NOTICE = 501

private fun prefs(c: Context) = c.getSharedPreferences(CHANNEL, Context.MODE_PRIVATE)
private fun show(c: Context): Boolean {
    val manager = c.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel(CHANNEL, "Staff updates", NotificationManager.IMPORTANCE_DEFAULT))
    if (!manager.areNotificationsEnabled() || manager.getNotificationChannel(CHANNEL).importance == 0) return false
    val intent = Intent(c, MainActivity::class.java).setAction(OPEN)
    val tap = PendingIntent.getActivity(c, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val notification = NotificationCompat.Builder(c, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("True Shifts").setContentText("Open your inbox for an update.")
        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).setAutoCancel(true).setContentIntent(tap).build()
    return try { manager.notify(NOTICE, notification); true } catch (_: SecurityException) { false }
}

// Data-only dispatch. Never render provider text or use a remote navigation target.
class StaffMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val current = prefs(this).getString("registration", null) ?: return
        if (message.data["registration"] == current && message.data["event"] == "inbox") show(this)
    }
    override fun onNewToken(token: String) {
        // A rotated token needs a fresh binding at the next authenticated sync.
        prefs(this).edit().remove("registration").apply()
    }
}

class StaffAlerts(private val context: ReactApplicationContext) : ReactContextBaseJavaModule(context) {
    override fun getName() = "StaffAlerts"
    @ReactMethod fun permission(p: Promise) =
        p.resolve(context.getSystemService(NotificationManager::class.java).areNotificationsEnabled())
    @ReactMethod fun preview(p: Promise) = p.resolve(show(context))
    @ReactMethod fun takeTap(p: Promise) {
        UiThreadUtil.runOnUiThread {
            val intent = context.currentActivity?.intent
            val tapped = intent?.action == OPEN
            if (tapped) intent?.action = Intent.ACTION_MAIN
            p.resolve(tapped)
        }
    }
    @ReactMethod fun token(p: Promise) {
        if (FirebaseApp.getApps(context).isEmpty()) { p.resolve(null); return }
        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            p.resolve(if (it.isSuccessful) it.result else null)
        }
    }
    @ReactMethod fun bind(registration: String) {
        prefs(context).edit().putString("registration", registration).apply()
    }
    @ReactMethod fun disable() {
        prefs(context).edit().remove("registration").apply()
        context.getSystemService(NotificationManager::class.java).cancel(NOTICE)
    }
}

class StaffAlertsPackage : ReactPackage {
    override fun createNativeModules(context: ReactApplicationContext) = listOf<NativeModule>(StaffAlerts(context), EvidencePicker(context))
    override fun createViewManagers(context: ReactApplicationContext) = emptyList<ViewManager<*, *>>()
}
