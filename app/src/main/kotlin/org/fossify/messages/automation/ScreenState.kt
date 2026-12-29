package org.fossify.messages.automation

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import org.fossify.messages.activities.ThreadActivity
import java.lang.ref.WeakReference
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * The `screen_state` automation method (first built as 1.10.3+009): which conversation is on the
 * screen, as a link that opens it again — and nothing of what is written in it.
 *
 * 白い熊 自由作業盤 takes a screenshot and asks the app in front what it shows; the answer is kept
 * with the picture, and 白い熊 書類管理 opens the link of a filed picture again with
 * `Intent(ACTION_VIEW, Uri.parse(url)).setPackage("shiroikuma.messeji")`.
 *
 * ## The answer
 *
 * A flat bundle of strings, while one conversation is in front:
 *
 * - `result` = `OK`
 * - `kind` = `conversation`
 * - `title` — the name of the conversation as its header shows it; **empty** when the header shows
 *   a number instead of a name (from 1.10.3+010)
 * - `url` — [link]: `shiroikuma-messeji://conversation?thread=<thread id>`
 *
 * **Nothing else, ever**: no message text, no `words`, no number or address. The link carries the
 * thread id alone, which means nothing outside this phone. For a sender who is not a contact the
 * header shows the number; the title is then empty, and the caller names the picture after the app.
 *
 * Anything else on the screen — the list of conversations, settings, a conversation opened from the
 * recycle bin, the lock screen of the app, or the app in the background — answers
 * `ERROR:no conversation on the screen`, which the caller reads as “no link”, never as a fault.
 * This app has no hidden, locked or private conversations, so `private` is never answered.
 *
 * ## Threads
 *
 * `call()` arrives on a binder thread; the conversation screen is read on the main thread. The
 * binder thread waits at most [TIMEOUT_MS] and then answers `ERROR:busy` rather than hold the
 * caller. It answers from what is on the screen now and starts nothing.
 *
 * ## The link
 *
 * [org.fossify.messages.activities.OpenLinkActivity] takes it. It only opens: it reads the thread
 * id and nothing else from the link, so no link can put a text into the compose field or send one.
 */
object ScreenState {
    const val METHOD = "screen_state"

    const val LINK_SCHEME = "shiroikuma-messeji"
    const val LINK_HOST = "conversation"
    const val LINK_THREAD = "thread"

    private const val KEY_RESULT = "result"
    private const val KEY_KIND = "kind"
    private const val KEY_TITLE = "title"
    private const val KEY_URL = "url"
    private const val KIND_CONVERSATION = "conversation"
    private const val NOTHING = "no conversation on the screen"
    private const val TIMEOUT_MS = 1500L

    @Volatile
    private var front: WeakReference<ThreadActivity>? = null

    /** The conversation screen came to the front (its `onResume`). */
    fun shown(activity: ThreadActivity) {
        front = WeakReference(activity)
    }

    /** The conversation screen left the front (its `onPause`). */
    fun hidden(activity: ThreadActivity) {
        if (front?.get() === activity) front = null
    }

    fun link(threadId: Long): String = "$LINK_SCHEME://$LINK_HOST?$LINK_THREAD=$threadId"

    /** The thread id of a link of ours, or null when [uri] is not one. */
    fun threadIdOf(uri: Uri?): Long? {
        if (uri == null || uri.scheme != LINK_SCHEME || uri.host != LINK_HOST) return null
        return runCatching { uri.getQueryParameter(LINK_THREAD) }.getOrNull()
            ?.toLongOrNull()?.takeIf { it > 0L }
    }

    /** Runs on the binder thread. */
    fun call(): Bundle {
        val answer = AtomicReference<Bundle>()
        val done = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post {
            answer.set(runCatching { read() }.getOrElse { error(it.javaClass.simpleName) })
            done.countDown()
        }
        return try {
            if (done.await(TIMEOUT_MS, TimeUnit.MILLISECONDS)) answer.get() ?: error("no answer") else error("busy")
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            error("interrupted")
        }
    }

    /** Main thread. */
    private fun read(): Bundle {
        val shown = front?.get()?.shownConversation() ?: return error(NOTHING)
        return Bundle().apply {
            putString(KEY_RESULT, "OK")
            putString(KEY_KIND, KIND_CONVERSATION)
            putString(KEY_TITLE, shown.second)
            putString(KEY_URL, link(shown.first))
        }
    }

    private fun error(why: String) = Bundle().apply { putString(KEY_RESULT, "ERROR:$why") }
}
