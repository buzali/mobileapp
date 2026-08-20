package coredevices.ring.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import co.touchlab.kermit.Logger
import com.eygraber.uri.toKmpUriOrNull
import coredevices.ring.agent.ShortcutActionHandler
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Runs an index notification action's deep link without launching the app. The handler dispatches
 * onto its own scope, so [goAsync] only has to keep the process alive long enough for the work to
 * be handed over.
 */
class IndexNotificationActionReceiver: BroadcastReceiver(), KoinComponent {
    companion object {
        const val ACTION_DEEP_LINK = "coredevices.ring.service.NOTIFICATION_ACTION_DEEP_LINK"

        private val logger = Logger.withTag("IndexNotificationActionReceiver")
    }

    private val shortcutActionHandler: ShortcutActionHandler by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_DEEP_LINK) return
        val uri = intent.data?.toKmpUriOrNull()
        if (uri == null) {
            logger.e { "Notification action broadcast without a deep link" }
            return
        }
        val pendingResult = goAsync()
        try {
            if (!shortcutActionHandler.handleDeepLink(uri)) {
                logger.e { "Unhandled notification action deep link: $uri" }
            }
        } finally {
            pendingResult.finish()
        }
    }
}
