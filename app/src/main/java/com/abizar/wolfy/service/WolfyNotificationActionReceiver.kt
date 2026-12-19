package com.abizar.wolfy.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.abizar.wolfy.data.local.PreferencesManager
import com.abizar.wolfy.data.local.WolfyDatabase
import com.abizar.wolfy.data.repository.WolfyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WolfyNotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingId = intent.getLongExtra(WolfyNotificationListenerService.EXTRA_PENDING_ID, -1L)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        if (pendingId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = WolfyDatabase.getInstance(context.applicationContext)
                val prefs = PreferencesManager(context.applicationContext)
                val repo = WolfyRepository(db, prefs)

                when (intent.action) {
                    ACTION_RECORD -> repo.approvePendingNotification(pendingId)
                    ACTION_DISMISS -> repo.dismissPendingNotification(pendingId)
                }
                if (notifId > 0) {
                    NotificationManagerCompat.from(context.applicationContext).cancel(notifId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_RECORD = "com.abizar.wolfy.ACTION_RECORD_NOTIF_TX"
        const val ACTION_DISMISS = "com.abizar.wolfy.ACTION_DISMISS_NOTIF_TX"
        const val EXTRA_NOTIF_ID = "extra_android_notif_id"
    }
}
