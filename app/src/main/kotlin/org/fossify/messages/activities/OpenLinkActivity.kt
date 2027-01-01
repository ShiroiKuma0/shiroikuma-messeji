package org.fossify.messages.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Telephony.Threads
import androidx.core.net.toUri
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.automation.ScreenState
import org.fossify.messages.extensions.conversationsDB
import org.fossify.messages.helpers.THREAD_ID
import org.fossify.messages.helpers.THREAD_TITLE

/**
 * Opens a link of ours — `shiroikuma-messeji://conversation?thread=<thread id>`, the one
 * [ScreenState] hands out with a screenshot — and shows nothing itself.
 *
 * It is exported so that 白い熊 書類管理 can open the link of a filed picture, and for that reason
 * it **only opens**: the thread id is the one thing read from the link. No text, number or
 * attachment travels through here, so a link can never fill the compose field or send anything.
 *
 * A conversation that is gone opens the list instead. The lock of the app is asked for by the
 * screen that opens, as for every other way in.
 */
class OpenLinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val threadId = ScreenState.threadIdOf(intent?.data)
        if (threadId == null) {
            openList()
            return
        }
        ensureBackgroundThread {
            val cached = runCatching { conversationsDB.getConversationWithThreadId(threadId) }.getOrNull()
            val exists = cached != null || isInTelephony(threadId)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (exists) openConversation(threadId, cached?.title) else openList()
            }
        }
    }

    private fun isInTelephony(threadId: Long): Boolean = runCatching {
        contentResolver.query(
            "${Threads.CONTENT_URI}?simple=true".toUri(),
            arrayOf(Threads._ID),
            "${Threads._ID} = ?",
            arrayOf(threadId.toString()),
            null
        )?.use { it.count > 0 } ?: false
    }.getOrDefault(false)

    private fun openConversation(threadId: Long, title: String?) {
        startActivity(
            Intent(this, ThreadActivity::class.java).apply {
                putExtra(THREAD_ID, threadId)
                if (!title.isNullOrEmpty()) putExtra(THREAD_TITLE, title)
            }
        )
        finish()
    }

    private fun openList() {
        // with an action: this is not a start by hand, after which the list asks for the files access
        startActivity(
            Intent(this, MainActivity::class.java).setAction(Intent.ACTION_VIEW)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
        finish()
    }
}
