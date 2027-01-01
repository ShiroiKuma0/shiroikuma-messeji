package org.fossify.messages.dialogs

import androidx.appcompat.app.AlertDialog
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.getAlertDialogBuilder
import org.fossify.commons.extensions.getCurrentFormattedDateTime
import org.fossify.commons.extensions.isAValidFilename
import org.fossify.commons.extensions.setupDialogStuff
import org.fossify.commons.extensions.showKeyboard
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.value
import org.fossify.messages.R
import org.fossify.messages.databinding.DialogExportBlockedKeywordsBinding
import org.fossify.messages.helpers.BLOCKED_KEYWORDS_EXPORT_EXTENSION

/** Asks for the name of the export; where it goes is chosen in the file dialog that [callback] opens. */
class ExportBlockedKeywordsDialog(activity: BaseSimpleActivity, callback: (fileName: String) -> Unit) {
    init {
        val view = DialogExportBlockedKeywordsBinding.inflate(activity.layoutInflater, null, false)
        view.exportBlockedKeywordsFilename.setText(
            "${activity.getString(R.string.blocked_keywords)}_${activity.getCurrentFormattedDateTime()}"
        )

        activity.getAlertDialogBuilder()
            .setPositiveButton(org.fossify.commons.R.string.ok, null)
            .setNegativeButton(org.fossify.commons.R.string.cancel, null)
            .apply {
                activity.setupDialogStuff(
                    view = view.root,
                    dialog = this,
                    titleId = R.string.export_blocked_keywords
                ) { alertDialog ->
                    alertDialog.showKeyboard(view.exportBlockedKeywordsFilename)
                    alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val filename = view.exportBlockedKeywordsFilename.value
                        when {
                            filename.isEmpty() -> activity.toast(org.fossify.commons.R.string.empty_name)
                            filename.isAValidFilename() -> {
                                callback("$filename$BLOCKED_KEYWORDS_EXPORT_EXTENSION")
                                alertDialog.dismiss()
                            }

                            else -> activity.toast(org.fossify.commons.R.string.invalid_name)
                        }
                    }
                }
            }
    }
}
