package com.abizar.wolfy.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.abizar.wolfy.MainActivity
import com.abizar.wolfy.R
import com.abizar.wolfy.data.local.PendingNotificationEntity
import com.abizar.wolfy.data.local.PreferencesManager
import com.abizar.wolfy.data.local.WolfyDatabase
import com.abizar.wolfy.data.repository.WolfyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class WolfyNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == applicationContext.packageName) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val bigText = extras.getCharSequence("android.bigText")?.toString().orEmpty()
        val text = bigText.ifBlank { extras.getCharSequence("android.text")?.toString().orEmpty() }
        if (title.isBlank() && text.isBlank()) return

        val appLabel = try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            ""
        }

        serviceScope.launch {
            val db = WolfyDatabase.getInstance(applicationContext)
            val prefs = PreferencesManager(applicationContext)
            val repo = WolfyRepository(db, prefs)
            val created = repo.processIncomingBankNotification(
                packageName = pkg,
                title = title,
                text = text,
                timestampMillis = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
                appLabelHint = appLabel
            )
            if (created != null) {
                showTransactionPromptNotification(applicationContext, created)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "wolfy_tx_prompt_channel"
        const val EXTRA_PENDING_ID = "extra_pending_notif_id"
        const val EXTRA_ACTION_MODE = "extra_notif_action_mode"
        const val MODE_CHANGE_CATEGORY = "CHANGE_CATEGORY"
        const val MODE_MANUAL_AMOUNT = "MANUAL_AMOUNT"

        fun isNotificationListenerEnabled(context: Context): Boolean {
            val cn = ComponentName(context, WolfyNotificationListenerService::class.java)
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
            return flat.split(":").any {
                ComponentName.unflattenFromString(it) == cn || it.contains(context.packageName)
            }
        }

        fun openNotificationListenerSettingsIntent(): Intent =
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_tx_prompt_name),
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = context.getString(R.string.notif_channel_tx_prompt_desc)
                    }
                    mgr.createNotificationChannel(channel)
                }
            }
        }

        fun showTransactionPromptNotification(context: Context, pending: PendingNotificationEntity) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            ensureChannel(context)

            val notifId = pending.id.toInt() + 10_000
            val amountLabel = if (pending.isAmountHidden || pending.amount == null) {
                "Nominal disembunyikan — ketuk Catat untuk isi manual"
            } else {
                val syms = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ',' }
                "Rp ${DecimalFormat("#,###", syms).format(pending.amount)}"
            }

            // 1. Catat action
            val catatIntent: PendingIntent = if (pending.isAmountHidden || pending.amount == null) {
                val activityIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_PENDING_ID, pending.id)
                    putExtra(EXTRA_ACTION_MODE, MODE_MANUAL_AMOUNT)
                }
                PendingIntent.getActivity(
                    context,
                    notifId * 10 + 1,
                    activityIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                val broadcast = Intent(context, WolfyNotificationActionReceiver::class.java).apply {
                    action = WolfyNotificationActionReceiver.ACTION_RECORD
                    putExtra(EXTRA_PENDING_ID, pending.id)
                    putExtra(WolfyNotificationActionReceiver.EXTRA_NOTIF_ID, notifId)
                }
                PendingIntent.getBroadcast(
                    context,
                    notifId * 10 + 1,
                    broadcast,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            // 2. Tolak action
            val tolakIntent = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 2,
                Intent(context, WolfyNotificationActionReceiver::class.java).apply {
                    action = WolfyNotificationActionReceiver.ACTION_DISMISS
                    putExtra(EXTRA_PENDING_ID, pending.id)
                    putExtra(WolfyNotificationActionReceiver.EXTRA_NOTIF_ID, notifId)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // 3. Ganti kategori action (opens in-app category picker for this merchant)
            val gantiKatIntent = PendingIntent.getActivity(
                context,
                notifId * 10 + 3,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_PENDING_ID, pending.id)
                    putExtra(EXTRA_ACTION_MODE, MODE_CHANGE_CATEGORY)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val contentIntent = PendingIntent.getActivity(
                context,
                notifId * 10 + 4,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_PENDING_ID, pending.id)
                    putExtra(
                        EXTRA_ACTION_MODE,
                        if (pending.isAmountHidden || pending.amount == null) MODE_MANUAL_AMOUNT else MODE_CHANGE_CATEGORY
                    )
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("${pending.sourceApp} · ${pending.merchant}")
                .setContentText("$amountLabel · Kategori: ${pending.suggestedCategory}")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("$amountLabel\nKategori: ${pending.suggestedCategory}\nKetuk Catat untuk simpan ke Wolfy.")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .addAction(0, "Catat", catatIntent)
                .addAction(0, "Tolak", tolakIntent)
                .addAction(0, "Ganti kategori", gantiKatIntent)
                .build()

            NotificationManagerCompat.from(context).notify(notifId, notif)
        }
    }
}
