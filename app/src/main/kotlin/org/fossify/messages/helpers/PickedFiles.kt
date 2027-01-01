@file:Suppress("MatchingDeclarationName") // the kinds and the helpers for what the dialog gives back belong together

package org.fossify.messages.helpers

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import org.fossify.commons.extensions.getMyFileUri
import org.fossify.commons.filedialog.SkFileKind
import org.fossify.commons.filedialog.SkFiles
import org.fossify.messages.R
import org.fossify.messages.models.Attachment
import java.io.File
import java.util.Locale

/** The kinds of file this app opens and saves through the commons' file dialog, beside the ones that has itself. */
object FileKinds {
    val ANY = SkFileKind(R.string.files_kind_any, emptySet(), arrayOf("*/*"))
    val VIDEO = SkFileKind(
        R.string.files_kind_video,
        setOf("mp4", "3gp", "3g2", "m4v", "webm", "mkv", "mov", "avi", "ts"),
        arrayOf("video/*")
    )
    // what Fonts.importFont takes: no TTC
    val FONT = SkFileKind(0, setOf("ttf", "otf"), arrayOf("*/*"))
    val ARCHIVE = SkFileKind(0, setOf("zip"), arrayOf("application/zip", "application/octet-stream", "*/*"))
    val KEYWORDS = SkFileKind(0, setOf("txt"), arrayOf("text/plain"))
    val MESSAGES = SkFileKind(0, setOf("json"), arrayOf("application/json"))
    val MESSAGES_TO_IMPORT = SkFileKind(
        0,
        setOf("json", "xml", "txt"),
        arrayOf("application/json", "application/xml", "text/xml", "application/octet-stream")
    )
}

/** A picked file as a "content:" address: it has a type and can go to other apps, which a "file:" one cannot. */
fun Context.asContent(uri: Uri): Uri = if (SkFiles.isPath(uri)) getMyFileUri(File(uri.path!!)) else uri

/**
 * A new file in [parent], never one that is there: a taken name gets a number (SkFiles.createIn). [name] is taken as
 * the name alone, whatever path it may claim; the commons would refuse such a name, not clean it.
 */
fun createNewFile(parent: DocumentFile, mime: String, name: String): DocumentFile? =
    SkFiles.createIn(parent, mime, plainName(name))

// An attachment's name comes from whoever sent the message: nothing of it may lead out of the chosen directory.
private fun plainName(name: String): String =
    name.replace('\\', '/').substringAfterLast('/').filterNot { it.isISOControl() }
        .trim().trimStart('.').ifEmpty { "attachment" }

/** The name an attachment is saved under: its own, with the ending of its type where it has none. */
fun Attachment.nameToSave(): String {
    val plain = plainName(filename.ifBlank { uriString })
    if (SkFiles.ending(plain).isNotEmpty()) return plain
    val ending = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimetype.lowercase(Locale.ROOT)) ?: return plain
    return "${plain.trimEnd('.')}.$ending"
}

/** The kind an attachment is saved as: that of its own ending. */
fun Attachment.kindToSave(): SkFileKind {
    val ending = SkFiles.ending(nameToSave())
    val label = if (ending.isEmpty()) R.string.files_kind_any else 0
    return SkFileKind(label, setOfNotNull(ending.ifEmpty { null }), arrayOf(mimetype))
}
