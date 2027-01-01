package org.fossify.messages.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Telephony
import android.provider.Telephony.Sms.MESSAGE_TYPE_QUEUED
import android.provider.Telephony.Sms.STATUS_NONE
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.telephony.SubscriptionInfo
import android.text.TextUtils
import android.text.format.DateUtils
import android.text.format.DateUtils.FORMAT_NO_YEAR
import android.text.format.DateUtils.FORMAT_SHOW_DATE
import android.text.format.DateUtils.FORMAT_SHOW_TIME
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.RelativeLayout
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.dialogs.PermissionRequiredDialog
import org.fossify.commons.dialogs.RadioGroupDialog
import org.fossify.commons.extensions.addBlockedNumber
import org.fossify.commons.extensions.adjustAlpha
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.getColoredDrawableWithColor
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.darkenColor
import org.fossify.commons.extensions.formatDate
import org.fossify.commons.extensions.getBottomNavigationBackgroundColor
import org.fossify.commons.extensions.getContrastColor
import org.fossify.commons.extensions.getFilenameFromPath
import org.fossify.commons.extensions.getFilenameFromUri
import org.fossify.commons.extensions.getMyContactsCursor
import org.fossify.commons.extensions.getMyFileUri
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.getTextSize
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.insetsController
import org.fossify.commons.extensions.isDynamicTheme
import org.fossify.commons.extensions.isVisible
import org.fossify.commons.extensions.launchActivityIntent
import org.fossify.commons.filedialog.ChooseDirectory
import org.fossify.commons.filedialog.DirectoryRequest
import org.fossify.commons.filedialog.OpenFile
import org.fossify.commons.filedialog.OpenRequest
import org.fossify.commons.filedialog.SaveFile
import org.fossify.commons.filedialog.SaveRequest
import org.fossify.commons.filedialog.SkFileKind
import org.fossify.commons.filedialog.SkFiles
import org.fossify.commons.extensions.maybeShowNumberPickerDialog
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.extensions.notificationManager
import org.fossify.commons.extensions.onTextChangeListener
import org.fossify.commons.extensions.openRequestExactAlarmSettings
import org.fossify.commons.extensions.realScreenSize
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.showKeyboard
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.withDialogBorder
import org.fossify.commons.extensions.value
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.ContactsHelper
import org.fossify.commons.helpers.ExportResult
import org.fossify.commons.helpers.KEY_PHONE
import org.fossify.commons.helpers.MyContactsContentProvider
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.PERMISSION_READ_PHONE_STATE
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.helpers.VcfExporter
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.helpers.isSPlus
import org.fossify.commons.models.PhoneNumber
import org.fossify.commons.models.RadioItem
import org.fossify.commons.models.SimpleContact
import org.fossify.messages.BuildConfig
import org.fossify.messages.R
import org.fossify.messages.adapters.AttachmentsAdapter
import org.fossify.messages.adapters.AutoCompleteTextViewAdapter
import org.fossify.messages.adapters.ThreadAdapter
import org.fossify.messages.automation.ScreenState
import org.fossify.messages.databinding.ActivityThreadBinding
import org.fossify.messages.databinding.ItemSelectedContactBinding
import org.fossify.messages.databinding.ItemSimChoiceBinding
import org.fossify.messages.dialogs.GroupMessageSendDialog
import org.fossify.messages.dialogs.InvalidNumberDialog
import org.fossify.messages.dialogs.RenameConversationDialog
import org.fossify.messages.dialogs.ScheduleMessageDialog
import org.fossify.messages.extensions.clearExpiredScheduledMessages
import org.fossify.messages.extensions.config
import org.fossify.messages.extensions.conversationsDB
import org.fossify.messages.extensions.copyToUri
import org.fossify.messages.extensions.createTemporaryThread
import org.fossify.messages.extensions.deleteConversation
import org.fossify.messages.extensions.deleteMessage
import org.fossify.messages.extensions.deleteScheduledMessage
import org.fossify.messages.extensions.deleteSmsDraft
import org.fossify.messages.extensions.dialNumber
import org.fossify.messages.extensions.emptyMessagesRecycleBinForConversation
import org.fossify.messages.extensions.filterNotInByKey
import org.fossify.messages.extensions.getAddresses
import org.fossify.messages.extensions.getDefaultKeyboardHeight
import org.fossify.messages.extensions.getFileSizeFromUri
import org.fossify.messages.extensions.getMessages
import org.fossify.messages.extensions.getSmsDraft
import org.fossify.messages.extensions.getThreadId
import org.fossify.messages.extensions.getThreadParticipants
import org.fossify.messages.extensions.getThreadTitle
import org.fossify.messages.extensions.indexOfFirstOrNull
import org.fossify.messages.extensions.isGifMimeType
import org.fossify.messages.extensions.isImageMimeType
import org.fossify.messages.extensions.launchConversationDetails
import org.fossify.messages.extensions.markMessageRead
import org.fossify.messages.extensions.markThreadMessagesRead
import org.fossify.messages.extensions.markThreadMessagesUnread
import org.fossify.messages.extensions.messagesDB
import org.fossify.messages.extensions.moveMessageToRecycleBin
import org.fossify.messages.extensions.onScroll
import org.fossify.messages.extensions.pillBackground
import org.fossify.messages.extensions.removeDiacriticsIfNeeded
import org.fossify.messages.extensions.renameConversation
import org.fossify.messages.extensions.restoreAllMessagesFromRecycleBinForConversation
import org.fossify.messages.extensions.restoreMessageFromRecycleBin
import org.fossify.messages.extensions.saveSmsDraft
import org.fossify.messages.extensions.shouldUnarchive
import org.fossify.messages.extensions.showWithAnimation
import org.fossify.messages.extensions.subscriptionManagerCompat
import org.fossify.messages.extensions.ThemeSlot
import org.fossify.messages.extensions.themeColor
import org.fossify.messages.extensions.toArrayList
import org.fossify.messages.extensions.toSortedMessages
import org.fossify.messages.extensions.updateConversationArchivedStatus
import org.fossify.messages.extensions.updateLastConversationMessage
import org.fossify.messages.extensions.updateScheduledMessagesThreadId
import org.fossify.messages.helpers.AudioPlayerManager
import org.fossify.messages.helpers.CAPTURE_AUDIO_INTENT
import org.fossify.messages.helpers.CAPTURE_PHOTO_INTENT
import org.fossify.messages.helpers.CAPTURE_VIDEO_INTENT
import org.fossify.messages.helpers.FILE_SIZE_NONE
import org.fossify.messages.helpers.IS_LAUNCHED_FROM_SHORTCUT
import org.fossify.messages.helpers.IS_RECYCLE_BIN
import org.fossify.messages.helpers.MESSAGES_LIMIT
import org.fossify.messages.helpers.PICK_CONTACT_INTENT
import org.fossify.messages.helpers.FileKinds
import org.fossify.messages.helpers.asContent
import org.fossify.messages.helpers.createNewFile
import org.fossify.messages.helpers.kindToSave
import org.fossify.messages.helpers.nameToSave
import org.fossify.messages.helpers.SEARCHED_MESSAGE_ID
import org.fossify.messages.helpers.THREAD_ATTACHMENT_URI
import org.fossify.messages.helpers.THREAD_ATTACHMENT_URIS
import org.fossify.messages.helpers.THREAD_ID
import org.fossify.messages.helpers.THREAD_NUMBER
import org.fossify.messages.helpers.THREAD_TEXT
import org.fossify.messages.helpers.THREAD_TITLE
import org.fossify.messages.helpers.generateRandomId
import org.fossify.messages.helpers.refreshConversations
import org.fossify.messages.helpers.SimBadgeStyle
import org.fossify.messages.helpers.refreshMessages
import org.fossify.messages.helpers.showSimBadge
import org.fossify.messages.helpers.simSelectorSizeOf
import org.fossify.messages.messaging.cancelScheduleSendPendingIntent
import org.fossify.messages.messaging.isLongMmsMessage
import org.fossify.messages.messaging.isShortCodeWithLetters
import org.fossify.messages.messaging.scheduleMessage
import org.fossify.messages.messaging.sendMessageCompat
import org.fossify.messages.models.Attachment
import org.fossify.messages.models.AttachmentSelection
import org.fossify.messages.models.Conversation
import org.fossify.messages.models.Events
import org.fossify.messages.models.Message
import org.fossify.messages.models.MessageAttachment
import org.fossify.messages.bridge.Bridge
import org.fossify.messages.models.SIMCard
import org.fossify.messages.models.ThreadItem
import org.fossify.messages.models.ThreadItem.ThreadDateTime
import org.fossify.messages.views.ComposeBarBackground
import org.fossify.messages.helpers.MenuPills
import org.fossify.messages.helpers.ROUTE_OFF
import org.fossify.messages.helpers.Rindenwa
import org.fossify.messages.helpers.setContactRoute
import org.fossify.messages.helpers.contactRouteOf
import org.fossify.messages.helpers.callByRoute
import org.fossify.messages.helpers.effectiveRouteOf
import org.fossify.messages.helpers.ownRouteOf
import org.fossify.messages.helpers.routeBadgeStyle
import org.fossify.messages.helpers.setOwnRoute
import org.fossify.messages.dialogs.pickCallRoute
import org.fossify.messages.extensions.formatPhoneNumberDashed
import androidx.appcompat.widget.PopupMenu
import org.fossify.messages.extensions.alignThreadTextSizes
import org.fossify.messages.extensions.dayCode
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.joda.time.DateTime
import java.io.File
import org.fossify.messages.extensions.frameBox
import org.fossify.commons.extensions.rippleDrawable

class ThreadActivity : SimpleActivity() {
    private var threadId = 0L
    private var currentSIMCardIndex = 0
    private var isActivityVisible = false
    private var refreshedSinceSent = false
    private var threadItems: List<ThreadItem> = emptyList()
    private var bus: EventBus? = null
    private var conversation: Conversation? = null
    private var participants = ArrayList<SimpleContact>()
    private var privateContacts = ArrayList<SimpleContact>()
    private var messages: List<Message> = emptyList()
    private val availableSIMCards = ArrayList<SIMCard>()
    // Kept through a fold of the phone, which rebuilds this screen under the open file dialog.
    class PendingSave : ViewModel() {
        var attachments: List<Attachment>? = null
    }

    private val pendingSave by lazy { ViewModelProvider(this)[PendingSave::class.java] }

    private val attachmentPicker = registerForActivityResult(OpenFile()) { uri ->
        if (uri != null) addAttachment(asContent(uri))
    }

    private val attachmentSaver = registerForActivityResult(SaveFile()) { uri ->
        if (uri != null) saveAttachments(uri, isDirectory = false)
    }

    private val attachmentsSaver = registerForActivityResult(ChooseDirectory()) { uri ->
        if (uri != null) saveAttachments(uri, isDirectory = true)
    }
    private var capturedImageUri: Uri? = null
    private var loadingOlderMessages = false
    private var allMessagesFetched = false
    private var isJumpingToMessage = false
    private var isRecycleBin = false
    private var isLaunchedFromShortcut = false

    private var isScheduledMessage: Boolean = false
    private var isGroupMessageConfirmationVisible = false
    private var messageToResend: Long? = null
    private var scheduledMessage: Message? = null
    private lateinit var scheduledDateTime: DateTime

    private var isAttachmentPickerVisible = false

    private val binding by viewBinding(ActivityThreadBinding::inflate)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        finish()
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alignThreadTextSizes()
        setContentView(binding.root)
        setupOptionsMenu()
        refreshMenuItems()
        setupEdgeToEdge(
            // the header floats over the list, so the list's holder itself keeps clear of the status bar
            padTopSystem = listOf(binding.threadHolder),
            padBottomImeAndSystem = listOf(
                binding.messageHolder.root,
                binding.shortCodeHolder.root
            )
        )
        setupMessagingEdgeToEdge()
        setupMaterialScrollListener(null, binding.threadAppbar)

        val extras = intent.extras
        if (extras == null) {
            toast(org.fossify.commons.R.string.unknown_error_occurred)
            finish()
            return
        }

        threadId = intent.getLongExtra(THREAD_ID, 0L)
        intent.getStringExtra(THREAD_TITLE)?.let {
            binding.threadToolbar.title = it
            binding.threadHeaderTitle.text = it
        }
        setupFloatingHeader()
        isRecycleBin = intent.getBooleanExtra(IS_RECYCLE_BIN, false)
        isLaunchedFromShortcut = intent.getBooleanExtra(IS_LAUNCHED_FROM_SHORTCUT, false)

        bus = EventBus.getDefault()
        bus!!.register(this)

        loadConversation()
        setupAttachmentPickerView()
        hideAttachmentPicker()
        maybeSetupRecycleBinView()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(
            topAppBar = binding.threadAppbar,
            navigationIcon = NavigationIcon.Arrow,
            topBarColor = themeColor(ThemeSlot.STATUS_BAR)
        )
        applyHeaderColor()

        isActivityVisible = true
        ScreenState.shown(this)
        applySimSelectorSize() // fork: pick up a size changed on the UI settings page

        notificationManager.cancel(threadId.hashCode())

        ensureBackgroundThread {
            val newConv = conversationsDB.getConversationWithThreadId(threadId)
            if (newConv != null) {
                conversation = newConv
                runOnUiThread {
                    setupThreadTitle()
                }
            }

            val smsDraft = getSmsDraft(threadId)
            if (smsDraft.isNotEmpty()) {
                runOnUiThread {
                    binding.messageHolder.threadTypeMessage.setText(smsDraft)
                    binding.messageHolder.threadTypeMessage.setSelection(smsDraft.length)
                }
            }

            markThreadMessagesRead(threadId)
        }

        val bottomBarColor = getBottomBarColor()
        // Fork: the compose bar is a tinted band under a thin darker-accent line, its text field a squared box;
        // the same line closes the header at the top.
        binding.messageHolder.root.background =
            ComposeBarBackground(this, themeColor(ThemeSlot.COMPOSE_BAND), themeColor(ThemeSlot.COMPOSE_LINE))
        binding.messageHolder.threadTypeMessage.background = ComposeBarBackground.fieldBox(
            this, themeColor(ThemeSlot.COMPOSE_FIELD_GROUND), themeColor(ThemeSlot.COMPOSE_FIELD_FRAME)
        )
        binding.shortCodeHolder.root.setBackgroundColor(bottomBarColor)

        // reflect any per-element color/font changes made in Settings
        (binding.threadMessagesList.adapter as? ThreadAdapter)?.refreshTheme()
    }

    override fun onPause() {
        super.onPause()
        saveDraftMessage()
        bus?.post(Events.RefreshConversations())
        isActivityVisible = false
        ScreenState.hidden(this)
    }

    override fun onStop() {
        super.onStop()
        AudioPlayerManager.release()
        saveDraftMessage()
    }

    override fun onBackPressedCompat(): Boolean {
        isAttachmentPickerVisible = false
        return if (binding.messageHolder.attachmentPickerHolder.isVisible()) {
            hideAttachmentPicker()
            true
        } else {
            false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        bus?.unregister(this)
    }

    private fun saveDraftMessage() {
        val draftMessage = binding.messageHolder.threadTypeMessage.value
        ensureBackgroundThread {
            if (draftMessage.isNotEmpty() && getAttachmentSelections().isEmpty()) {
                saveSmsDraft(draftMessage, threadId)
            } else {
                deleteSmsDraft(threadId)
            }
        }
    }

    // Fork: the floating header's parts — outlined in the accent on the background colour, so the
    // conversation scrolling beneath never shows through them. Everything in it is in the accent.
    private fun applyHeaderColor() {
        val icons = themeColor(ThemeSlot.HEADER_ICON)
        val density = resources.displayMetrics.density
        fun plate() = GradientDrawable().apply {
            cornerRadius = HEADER_RADIUS_DP * density
            setColor(themeColor(ThemeSlot.HEADER_GROUND))
            setStroke((HEADER_FRAME_DP * density).toInt().coerceAtLeast(1), themeColor(ThemeSlot.HEADER_FRAME))
        }
        binding.apply {
            listOf(threadHeaderBack, threadHeaderPlate, threadHeaderCall, threadHeaderMore).forEach { it.background = plate() }
            listOf(threadHeaderBack, threadHeaderCallIcon, threadHeaderMore).forEach { it.applyColorFilter(icons) }
            threadHeaderTitle.setTextColor(themeColor(ThemeSlot.HEADER_NAME))
            threadHeaderNumber.setTextColor(themeColor(ThemeSlot.HEADER_NUMBER))
        }
        showCallRoute()
    }

    private fun setupFloatingHeader() {
        binding.threadHeaderBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.threadHeaderMore.setOnClickListener { showHeaderMenu() }
        // a long-press on ⋮ opens the 白い熊 メッセージ UI page, as on the main screen
        binding.threadHeaderMore.setOnLongClickListener {
            startActivity(Intent(this, ThemeActivity::class.java))
            true
        }
        binding.threadHeaderCall.setOnClickListener {
            if (participants.isNotEmpty()) dialNumber()
        }
        binding.threadHeaderCall.setOnLongClickListener {
            pickContactRoute()
            true
        }
    }

    // The conversation's menu, dropped from the header's ⋮: the toolbar's own items in their current
    // state. The call item is left out — it is the button beside it.
    private fun showHeaderMenu() {
        if (participants.isEmpty()) return
        refreshMenuItems()
        val source = binding.threadToolbar.menu
        PopupMenu(this, binding.threadHeaderMore).apply {
            menuInflater.inflate(R.menu.menu_thread, menu)
            for (i in 0 until menu.size()) {
                val item = menu.getItem(i)
                val original = source.findItem(item.itemId)
                item.isVisible = original?.isVisible == true && item.itemId != R.id.dial_number
                item.title = original?.title ?: item.title
            }
            setOnMenuItemClickListener { handleMenuItemAction(it) }
            show()
        }
    }

    // ---- The call button: by the contact's call route (helpers/Rindenwa.kt) ----

    private var callRoute = ROUTE_OFF

    private fun callNumber(): String? = participants.firstOrNull()?.phoneNumbers?.firstOrNull()?.normalizedNumber

    /** Works out the route a tap would use and shows its badge in front of the phone icon. */
    private fun refreshCallRoute() {
        val number = callNumber()
        val shown = participants.size == 1 && !isSpecialNumber() && !isRecycleBin && !number.isNullOrEmpty()
        binding.threadHeaderCall.beVisibleIf(shown)
        if (!shown) return
        ensureBackgroundThread {
            if (Rindenwa.isInstalled(this)) Rindenwa.refreshAccounts(this)
            val route = effectiveRouteOf(number!!)
            runOnUiThread {
                callRoute = route
                showCallRoute()
            }
        }
    }

    private fun showCallRoute() {
        val style = routeBadgeStyle(callRoute)
        binding.threadHeaderRoute.beVisibleIf(style != null)
        if (style != null) {
            val height = (HEADER_BADGE_DP * resources.displayMetrics.density).toInt()
            showSimBadge(
                icon = binding.threadHeaderRouteIcon,
                label = binding.threadHeaderRouteText,
                style = style,
                cardHeightPx = height,
                textSizePx = height * HEADER_BADGE_TEXT_SHARE,
            )
        }
    }

    /** A long-press on the call button: choose the route this contact is called by from now on. */
    private fun pickContactRoute() {
        val number = callNumber() ?: return
        // the contact's route lives in 白い熊 連絡先 where it has the route door: asked and stored off the main thread
        ensureBackgroundThread {
            val current = contactRouteOf(number)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                pickCallRoute(
                    title = getString(R.string.route_for_contact),
                    current = current,
                    noneLabel = getString(R.string.route_use_default),
                ) { route ->
                    ensureBackgroundThread {
                        setContactRoute(number, route)
                        runOnUiThread { refreshCallRoute() }
                    }
                }
            }
        }
    }

    private fun refreshMenuItems() {
        val firstPhoneNumber = participants.firstOrNull()?.phoneNumbers?.firstOrNull()?.value
        val archiveAvailable = config.isArchiveAvailable
        binding.threadToolbar.menu.apply {
            findItem(R.id.delete).isVisible = threadItems.isNotEmpty()
            findItem(R.id.restore).isVisible = threadItems.isNotEmpty() && isRecycleBin
            findItem(R.id.archive).isVisible =
                threadItems.isNotEmpty() && conversation?.isArchived == false && !isRecycleBin && archiveAvailable
            findItem(R.id.unarchive).isVisible =
                threadItems.isNotEmpty() && conversation?.isArchived == true && !isRecycleBin && archiveAvailable
            findItem(R.id.rename_conversation).isVisible =
                participants.size > 1 && conversation != null && !isRecycleBin
            findItem(R.id.conversation_details).isVisible = conversation != null && !isRecycleBin
            findItem(R.id.block_number).title =
                getString(org.fossify.commons.R.string.block_number)
            findItem(R.id.block_number).isVisible = !isRecycleBin
            findItem(R.id.dial_number).isVisible =
                participants.size == 1 && !isSpecialNumber() && !isRecycleBin
            findItem(R.id.manage_people).isVisible = !isSpecialNumber() && !isRecycleBin
            findItem(R.id.mark_as_unread).isVisible = threadItems.isNotEmpty() && !isRecycleBin

            // allow saving number in cases when we don't have it stored yet
            findItem(R.id.add_number_to_contact).isVisible =
                participants.size == 1 && participants.first().name == firstPhoneNumber && !isRecycleBin
            findItem(R.id.copy_number).isVisible =
                participants.size == 1 && !firstPhoneNumber.isNullOrEmpty() && !isRecycleBin
        }
    }

    private fun setupOptionsMenu() {
        binding.threadToolbar.setOnMenuItemClickListener { menuItem ->
            if (participants.isEmpty()) return@setOnMenuItemClickListener true
            return@setOnMenuItemClickListener handleMenuItemAction(menuItem)
        }
    }

    private fun handleMenuItemAction(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.block_number -> blockNumber()
            R.id.delete -> askConfirmDelete()
            R.id.restore -> askConfirmRestoreAll()
            R.id.archive -> archiveConversation()
            R.id.unarchive -> unarchiveConversation()
            R.id.rename_conversation -> renameConversation()
            R.id.conversation_details -> launchConversationDetails(threadId)
            R.id.add_number_to_contact -> addNumberToContact()
            R.id.copy_number -> copyNumberToClipboard()
            R.id.dial_number -> dialNumber()
            R.id.manage_people -> managePeople()
            R.id.mark_as_unread -> markAsUnread()
            else -> return false
        }

        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (resultCode != Activity.RESULT_OK) return
        val data = resultData?.data
        messageToResend = null

        if (requestCode == CAPTURE_PHOTO_INTENT && capturedImageUri != null) {
            addAttachment(capturedImageUri!!)
        } else if (data != null) {
            when (requestCode) {
                CAPTURE_VIDEO_INTENT,
                CAPTURE_AUDIO_INTENT -> addAttachment(data)

                PICK_CONTACT_INTENT -> addContactAttachment(data)
            }
        }
    }

    private fun setupCachedMessages(callback: () -> Unit) {
        ensureBackgroundThread {
            messages = try {
                if (isRecycleBin) {
                    messagesDB.getThreadMessagesFromRecycleBin(threadId)
                } else {
                    if (config.useRecycleBin) {
                        messagesDB.getNonRecycledThreadMessages(threadId)
                    } else {
                        messagesDB.getThreadMessages(threadId)
                    }
                }
            } catch (e: Exception) {
                emptyList()
            }
            clearExpiredScheduledMessages(threadId, messages)
            messages = messages
                .filterNot { it.isScheduled && it.millis() < System.currentTimeMillis() }
                .toSortedMessages()
            if (messages.size > MESSAGES_LIMIT) {
                messages = messages.takeLast(MESSAGES_LIMIT)
            }

            setupParticipants()
            setupAdapter()

            runOnUiThread {
                if (messages.isEmpty() && !isSpecialNumber()) {
                    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
                    binding.messageHolder.threadTypeMessage.requestFocus()
                }

                setupThreadTitle()
                setupSIMSelector()
                updateMessageType()
                callback()
            }
        }
    }

    private fun setupThread(callback: () -> Unit) {
        if (conversation == null && isLaunchedFromShortcut) {
            if (isTaskRoot) {
                Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    action = Intent.ACTION_VIEW // not a start by hand: no question about the files access
                    startActivity(this)
                }
            }
            finish()
            return
        }
        val privateCursor = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ensureBackgroundThread {
            privateContacts = MyContactsContentProvider.getSimpleContacts(this, privateCursor)

            val cachedMessagesCode = messages.hashCode()
            if (!isRecycleBin) {
                messages = getMessages(threadId)
                if (config.useRecycleBin) {
                    val recycledMessages = messagesDB.getThreadMessagesFromRecycleBin(threadId)
                    messages = messages.filterNotInByKey(recycledMessages) { it.getStableId() }
                }
                messages = messages.toSortedMessages()
            }

            val providerParticipantsChanged = reconcileProviderParticipants()
            val hasParticipantWithoutName = participants.any { contact ->
                contact.phoneNumbers.map { it.normalizedNumber }.contains(contact.name)
            }

            try {
                if (canReuseLoadedThread(providerParticipantsChanged, cachedMessagesCode, hasParticipantWithoutName)) {
                    setupAdapter()
                    runOnUiThread { callback() }
                    return@ensureBackgroundThread
                }
            } catch (ignored: Exception) {
            }

            setupParticipants()

            // check if no participant came from a privately stored contact in Simple Contacts
            if (privateContacts.isNotEmpty()) {
                val senderNumbersToReplace = HashMap<String, String>()
                participants.filter { it.doesHavePhoneNumber(it.name) }.forEach { participant ->
                    privateContacts.firstOrNull { it.doesHavePhoneNumber(participant.phoneNumbers.first().normalizedNumber) }
                        ?.apply {
                            senderNumbersToReplace[participant.phoneNumbers.first().normalizedNumber] =
                                name
                            participant.name = name
                            participant.photoUri = photoUri
                        }
                }

                messages.forEach { message ->
                    if (senderNumbersToReplace.keys.contains(message.senderName)) {
                        message.senderName = senderNumbersToReplace[message.senderName]!!
                    }
                }
            }

            if (participants.isEmpty()) {
                val name = intent.getStringExtra(THREAD_TITLE) ?: ""
                val numbers = getPhoneNumbersFromIntent()
                if (numbers.isEmpty()) {
                    toast(org.fossify.commons.R.string.unknown_error_occurred)
                    finish()
                    return@ensureBackgroundThread
                }

                numbers.forEach { number ->
                    val phoneNumber = PhoneNumber(number, 0, "", number)
                    val contact = SimpleContact(
                        rawId = number.hashCode(),
                        contactId = number.hashCode(),
                        name = if (numbers.size == 1) name.ifBlank { number } else number,
                        photoUri = "",
                        phoneNumbers = arrayListOf(phoneNumber),
                        birthdays = ArrayList(),
                        anniversaries = ArrayList()
                    )
                    participants.add(contact)
                }
            }

            if (!isRecycleBin) {
                messages.chunked(30).forEach { currentMessages ->
                    messagesDB.insertMessages(*currentMessages.toTypedArray())
                }
            }

            setupAdapter()
            runOnUiThread {
                setupThreadTitle()
                setupSIMSelector()
                callback()
            }
        }
    }

    private fun canReuseLoadedThread(
        providerParticipantsChanged: Boolean,
        cachedMessagesCode: Int,
        hasParticipantWithoutName: Boolean,
    ): Boolean {
        if (providerParticipantsChanged || participants.isEmpty() || hasParticipantWithoutName) {
            return false
        }

        return messages.hashCode() == cachedMessagesCode
    }

    private fun getOrCreateThreadAdapter(): ThreadAdapter {
        var currAdapter = binding.threadMessagesList.adapter
        if (currAdapter == null) {
            currAdapter = ThreadAdapter(
                activity = this,
                recyclerView = binding.threadMessagesList,
                itemClick = { handleItemClick(it) },
                isRecycleBin = isRecycleBin,
                deleteMessages = { messages, toRecycleBin, fromRecycleBin ->
                    deleteMessages(
                        messages,
                        toRecycleBin,
                        fromRecycleBin
                    )
                }
            )

            binding.threadMessagesList.adapter = currAdapter
        }
        return currAdapter as ThreadAdapter
    }

    private fun setupAdapter() {
        val latestThreadItems = getThreadItems()

        val privateContactsSnapshot = privateContacts.toList()
        runOnUiThread {
            threadItems = latestThreadItems
            refreshMenuItems()
            getOrCreateThreadAdapter().apply {
                setPrivateContacts(privateContactsSnapshot)
                val layoutManager = binding.threadMessagesList.layoutManager as LinearLayoutManager
                val lastPosition = itemCount - 1
                val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()
                // Fork: follow a new message in when the list was at (or one item short of) its end.
                // Stock required the last item to be hidden (difference exactly 1), so with the
                // conversation scrolled to the bottom — difference 0 — a message arriving while the
                // thread was open was appended below the visible edge and never shown.
                val wasAtBottom = lastPosition < 0 || lastVisiblePosition >= lastPosition - 1
                val shouldScrollToBottom =
                    currentList.lastOrNull() != latestThreadItems.lastOrNull() && wasAtBottom
                updateMessages(
                    newMessages = latestThreadItems,
                    scrollPosition = if (shouldScrollToBottom) latestThreadItems.lastIndex else -1,
                    smoothScroll = lastPosition >= 0,
                )
            }
        }

        SimpleContactsHelper(this).getAvailableContacts(false) { contacts ->
            contacts.addAll(privateContacts)
            runOnUiThread {
                val adapter = AutoCompleteTextViewAdapter(this, contacts)
                binding.addContactOrNumber.setAdapter(adapter)
                binding.addContactOrNumber.imeOptions = EditorInfo.IME_ACTION_NEXT
                binding.addContactOrNumber.setOnItemClickListener { _, _, position, _ ->
                    val currContacts =
                        (binding.addContactOrNumber.adapter as AutoCompleteTextViewAdapter).resultList
                    val selectedContact = currContacts[position]
                    maybeShowNumberPickerDialog(selectedContact.phoneNumbers) { phoneNumber ->
                        val contactWithSelectedNumber = selectedContact.copy(
                            phoneNumbers = arrayListOf(phoneNumber)
                        )
                        addSelectedContact(contactWithSelectedNumber)
                    }
                }

                binding.addContactOrNumber.onTextChangeListener {
                    binding.confirmInsertedNumber.beVisibleIf(it.length > 2)
                }
            }
        }

        runOnUiThread {
            binding.confirmInsertedNumber.setOnClickListener {
                val number = binding.addContactOrNumber.value
                val phoneNumber = PhoneNumber(number, 0, "", number)
                val contact = SimpleContact(
                    rawId = number.hashCode(),
                    contactId = number.hashCode(),
                    name = number,
                    photoUri = "",
                    phoneNumbers = arrayListOf(phoneNumber),
                    birthdays = ArrayList(),
                    anniversaries = ArrayList()
                )
                addSelectedContact(contact)
            }
        }
    }

    private fun scrollToBottom() {
        val position = getOrCreateThreadAdapter().currentList.lastIndex
        if (position >= 0) {
            binding.threadMessagesList.smoothScrollToPosition(position)
        }
    }

    private fun setupScrollListener() {
        binding.threadMessagesList.onScroll(
            onScrolled = { dx, dy ->
                tryLoadMoreMessages()
                val layoutManager = binding.threadMessagesList.layoutManager as LinearLayoutManager
                val lastVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition()
                val isCloseToBottom =
                    lastVisibleItemPosition >= getOrCreateThreadAdapter().itemCount - SCROLL_TO_BOTTOM_FAB_LIMIT
                val fab = binding.scrollToBottomFab
                if (isCloseToBottom) fab.hide() else fab.show()
            },
            onScrollStateChanged = { newState ->
                if (newState == RecyclerView.SCROLL_STATE_IDLE) tryLoadMoreMessages()
            }
        )
    }

    private fun handleItemClick(any: Any) {
        when {
            any is Message && any.isScheduled -> showScheduledMessageInfo(any)
            // Fork: a failed bubble is its own "tap to retry" — there is no separate error row.
            any is Message && any.type == Telephony.Sms.MESSAGE_TYPE_FAILED -> {
                binding.messageHolder.threadTypeMessage.setText(any.body)
                messageToResend = any.id
            }
        }
    }

    private fun deleteMessages(
        messagesToRemove: List<Message>,
        toRecycleBin: Boolean,
        fromRecycleBin: Boolean,
    ) {
        val messagesToRemoveSet = messagesToRemove.toSet()
        val deletePosition = threadItems.indexOf(messagesToRemove.first())
        messages = messages.toSortedMessages()
            .filterNot { it in messagesToRemoveSet }
        val latestThreadItems = getThreadItems()
        val hasMessages = messages.isNotEmpty()

        runOnUiThread {
            messagesToRemove.forEach { message ->
                message.attachment?.attachments?.forEach { AudioPlayerManager.release(it.getUri()) }
            }
            threadItems = latestThreadItems
            if (!hasMessages) {
                finish()
            } else {
                getOrCreateThreadAdapter().apply {
                    updateMessages(latestThreadItems, scrollPosition = deletePosition)
                    finishActMode()
                }
            }
        }

        messagesToRemove.forEach { message ->
            val messageId = message.id
            if (message.isScheduled) {
                deleteScheduledMessage(messageId)
                cancelScheduleSendPendingIntent(messageId)
            } else {
                if (toRecycleBin) {
                    moveMessageToRecycleBin(messageId)
                } else if (fromRecycleBin) {
                    restoreMessageFromRecycleBin(messageId)
                } else {
                    deleteMessage(messageId, message.isMMS)
                }
            }
        }
        updateLastConversationMessage(threadId)

        // move all scheduled messages to a temporary thread when there are no real messages left
        if (messages.isNotEmpty() && messages.all { it.isScheduled }) {
            val scheduledMessage = messages.last()
            val fakeThreadId = generateRandomId()
            createTemporaryThread(scheduledMessage, fakeThreadId, conversation)
            updateScheduledMessagesThreadId(messages, fakeThreadId)
            threadId = fakeThreadId
        }
    }

    private fun jumpToMessage(messageId: Long) {
        if (messages.any { it.id == messageId }) {
            val index = threadItems.indexOfFirst { (it as? Message)?.id == messageId }
            if (index != -1) binding.threadMessagesList.smoothScrollToPosition(index)
            return
        }

        ensureBackgroundThread {
            if (loadingOlderMessages) return@ensureBackgroundThread
            loadingOlderMessages = true
            isJumpingToMessage = true

            var cutoff = messages.toSortedMessages().firstOrNull()?.date ?: Int.MAX_VALUE
            var found = false
            var loops = 0

            // not the best solution, but this will do for now.
            while (!found && !allMessagesFetched) {
                if (fetchOlderMessages(cutoff).isEmpty() || loops >= 1000) break
                val messageSnapshot = messages.toSortedMessages()
                cutoff = messageSnapshot.first().date
                found = messageSnapshot.any { it.id == messageId }
                loops++
            }

            val latestThreadItems = getThreadItems()
            runOnUiThread {
                threadItems = latestThreadItems
                loadingOlderMessages = false
                val index = latestThreadItems.indexOfFirst { (it as? Message)?.id == messageId }
                getOrCreateThreadAdapter().updateMessages(
                    newMessages = latestThreadItems, scrollPosition = index, smoothScroll = true
                )
                isJumpingToMessage = false
            }
        }
    }

    private fun tryLoadMoreMessages() {
        if (isJumpingToMessage) return
        val layoutManager = binding.threadMessagesList.layoutManager as LinearLayoutManager
        if (layoutManager.findFirstVisibleItemPosition() <= PREFETCH_THRESHOLD) {
            loadMoreMessages()
        }
    }

    private fun loadMoreMessages() {
        val messageSnapshot = messages.toSortedMessages()
        if (messageSnapshot.isEmpty() || allMessagesFetched || loadingOlderMessages) return
        loadingOlderMessages = true
        val cutoff = messageSnapshot.first().date
        ensureBackgroundThread {
            fetchOlderMessages(cutoff)
            val latestThreadItems = getThreadItems()
            runOnUiThread {
                threadItems = latestThreadItems
                loadingOlderMessages = false
                getOrCreateThreadAdapter().updateMessages(latestThreadItems)
            }
        }
    }

    private fun fetchOlderMessages(cutoff: Int): List<Message> {
        val olderFromProvider = getMessages(threadId, cutoff)
        val messageSnapshot = messages.toSortedMessages()
        val older = olderFromProvider.filterNotInByKey(messageSnapshot) { it.getStableId() }

        if (older.isEmpty()) {
            allMessagesFetched = true
            return older
        }

        messages = (older + messageSnapshot).toSortedMessages()
        return older
    }

    private fun loadConversation() {
        handlePermission(PERMISSION_READ_PHONE_STATE) { granted ->
            if (granted) {
                setupButtons()
                setupConversation()
                setupCachedMessages {
                    setupThread {
                        val searchedMessageId = intent.getLongExtra(SEARCHED_MESSAGE_ID, -1L)
                        intent.removeExtra(SEARCHED_MESSAGE_ID)
                        if (searchedMessageId != -1L) {
                            jumpToMessage(searchedMessageId)
                        }
                    }
                    setupScrollListener()
                }
            } else {
                finish()
            }
        }
    }

    private fun setupConversation() {
        ensureBackgroundThread {
            conversation = conversationsDB.getConversationWithThreadId(threadId)
        }
    }

    private fun setupButtons() = binding.apply {
        updateTextColors(threadHolder)
        val sendColor = themeColor(ThemeSlot.COMPOSE_SEND)
        val dividerColor = themeColor(ThemeSlot.LIST_DIVIDER)
        listOf(messageDividerOne, messageDividerTwo, messageHolder.attachmentPickerDivider).forEach { it.setBackgroundColor(dividerColor) }
        val iconColor = themeColor(ThemeSlot.COMPOSE_ICON)

        binding.messageHolder.apply {
            threadSendMessage.setTextColor(sendColor)
            threadSendMessage.compoundDrawables.forEach {
                it?.applyColorFilter(sendColor)
            }

            confirmManageContacts.applyColorFilter(themeColor(ThemeSlot.NEWCONV_CONFIRM))
            threadAddAttachment.applyColorFilter(iconColor)
            // after updateTextColors, which paints every text view of the screen in the one text colour
            threadTypeMessage.setTextColor(themeColor(ThemeSlot.COMPOSE_TEXT))
            threadTypeMessage.setHintTextColor(themeColor(ThemeSlot.COMPOSE_HINT))
            threadCharacterCounter.setTextColor(themeColor(ThemeSlot.COMPOSE_COUNTER))

            threadMessagesFastscroller.updateColors(themeColor(ThemeSlot.FASTSCROLL_THUMB))

            threadCharacterCounter.beVisibleIf(config.showCharacterCounter)
            threadCharacterCounter.setTextSize(TypedValue.COMPLEX_UNIT_PX, getTextSize())

            // Fork: what 白い熊 types is as big as the messages above it
            val messageSp = config.getFontSize(ThemeSlot.THREAD_SENT_TEXT.key)
            if (messageSp > 0) {
                threadTypeMessage.setTextSize(TypedValue.COMPLEX_UNIT_SP, messageSp.toFloat())
            } else {
                threadTypeMessage.setTextSize(TypedValue.COMPLEX_UNIT_PX, getTextSize())
            }
            threadSendMessage.setOnClickListener {
                sendMessage()
            }

            threadSendMessage.setOnLongClickListener {
                if (!isScheduledMessage) {
                    launchScheduleSendDialog()
                }
                true
            }

            threadSendMessage.isClickable = false
            threadTypeMessage.onTextChangeListener {
                messageToResend = null
                checkSendMessageAvailability()
                val messageString = if (config.useSimpleCharacters) {
                    it.normalizeString()
                } else {
                    it
                }
                val messageLength = SmsMessage.calculateLength(messageString, false)
                @SuppressLint("SetTextI18n")
                threadCharacterCounter.text = "${messageLength[2]}/${messageLength[0]}"
            }

            if (config.sendOnEnter) {
                threadTypeMessage.inputType = EditorInfo.TYPE_TEXT_FLAG_CAP_SENTENCES
                threadTypeMessage.imeOptions = EditorInfo.IME_ACTION_SEND
                threadTypeMessage.setOnEditorActionListener { _, action, _ ->
                    if (action == EditorInfo.IME_ACTION_SEND) {
                        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                        return@setOnEditorActionListener true
                    }
                    false
                }

                threadTypeMessage.setOnKeyListener { _, keyCode, event ->
                    if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {
                        sendMessage()
                        return@setOnKeyListener true
                    }
                    false
                }
            }

            confirmManageContacts.setOnClickListener {
                hideKeyboard()
                threadAddContacts.beGone()

                val numbers = HashSet<String>()
                participants.forEach { contact ->
                    contact.phoneNumbers.forEach {
                        numbers.add(it.normalizedNumber)
                    }
                }

                val newThreadId = getThreadId(numbers)
                if (threadId != newThreadId) {
                    hideKeyboard()
                    Intent(this@ThreadActivity, ThreadActivity::class.java).apply {
                        putExtra(THREAD_ID, newThreadId)
                        putExtra(THREAD_NUMBER, Gson().toJson(numbers))
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(this)
                    }
                }
            }

            threadTypeMessage.setText(intent.getStringExtra(THREAD_TEXT))
            threadAddAttachment.setOnClickListener {
                if (attachmentPickerHolder.isVisible()) {
                    isAttachmentPickerVisible = false
                    hideAttachmentPicker()
                    window.insetsController(binding.messageHolder.threadTypeMessage)
                        .show(WindowInsetsCompat.Type.ime())
                } else {
                    isAttachmentPickerVisible = true
                    showAttachmentPicker()
                    window.insetsController(binding.messageHolder.threadTypeMessage)
                        .hide(WindowInsetsCompat.Type.ime())
                }
                binding.messageHolder.threadTypeMessage.requestApplyInsets()
            }

            if (intent.extras?.containsKey(THREAD_ATTACHMENT_URI) == true) {
                val uri = intent.getStringExtra(THREAD_ATTACHMENT_URI)!!.toUri()
                addAttachment(uri)
            } else if (intent.extras?.containsKey(THREAD_ATTACHMENT_URIS) == true) {
                (intent.getSerializableExtra(THREAD_ATTACHMENT_URIS) as? ArrayList<Uri>)?.forEach {
                    addAttachment(it)
                }
            }
            scrollToBottomFab.setOnClickListener {
                scrollToBottom()
            }
            scrollToBottomFab.backgroundTintList = ColorStateList.valueOf(themeColor(ThemeSlot.FAB_GROUND))
            scrollToBottomFab.applyColorFilter(themeColor(ThemeSlot.FAB_ICON))
        }

        setupScheduleSendUi()
    }

    private fun askForExactAlarmPermissionIfNeeded(callback: () -> Unit = {}) {
        if (isSPlus()) {
            val alarmManager: AlarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
            if (alarmManager.canScheduleExactAlarms()) {
                callback()
            } else {
                PermissionRequiredDialog(
                    activity = this,
                    textId = org.fossify.commons.R.string.allow_alarm_scheduled_messages,
                    positiveActionCallback = {
                        openRequestExactAlarmSettings(BuildConfig.APPLICATION_ID)
                    },
                )
            }
        } else {
            callback()
        }
    }

    private fun hasOnlyScheduledMessages(): Boolean {
        return messages.isNotEmpty() && messages.all { it.isScheduled }
    }

    private fun getProviderThreadParticipants(): ArrayList<SimpleContact>? {
        if (isRecycleBin || threadId <= 0L || hasOnlyScheduledMessages()) {
            return null
        }

        return getThreadParticipants(threadId, null).takeIf { it.isNotEmpty() }
    }

    private fun reconcileProviderParticipants(): Boolean {
        val providerParticipants = getProviderThreadParticipants() ?: return false
        val participantsChanged = participants.getAddresses() != providerParticipants.getAddresses()
        participants = providerParticipants

        if (participantsChanged) {
            runOnUiThread {
                maybeDisableShortCodeReply()
            }
        }

        return participantsChanged
    }

    private fun setupParticipants() {
        if (participants.isEmpty()) {
            participants = if (messages.isEmpty()) {
                val intentNumbers = getPhoneNumbersFromIntent()
                val participants = getThreadParticipants(threadId, null)
                fixParticipantNumbers(participants, intentNumbers)
            } else {
                getProviderThreadParticipants() ?: messages.first().participants
            }
            runOnUiThread {
                maybeDisableShortCodeReply()
            }
        }
    }

    private fun isSpecialNumber(): Boolean {
        val addresses = participants.getAddresses()
        return addresses.any { isShortCodeWithLetters(it) }
    }

    private fun maybeDisableShortCodeReply() {
        if (isSpecialNumber() && !isRecycleBin) {
            currentFocus?.clearFocus()
            hideKeyboard()
            binding.messageHolder.threadTypeMessage.text?.clear()
            binding.messageHolder.root.beGone()
            binding.shortCodeHolder.root.beVisible()
            val textColor = themeColor(ThemeSlot.PLACEHOLDER)
            binding.shortCodeHolder.replyDisabledText.setTextColor(textColor)
            binding.shortCodeHolder.replyDisabledInfo.apply {
                applyColorFilter(textColor)
                setOnClickListener {
                    InvalidNumberDialog(
                        activity = this@ThreadActivity,
                        text = getString(R.string.invalid_short_code_desc)
                    )
                }
                tooltipText = getString(org.fossify.commons.R.string.more_info)
            }
        }
    }

    /**
     * What `screen_state` may tell about this screen: the thread id and the name its header shows —
     * or null when no conversation that a link could open again is in front (not resumed, opened
     * from the recycle bin, or not loaded yet). Main thread.
     *
     * The name is empty when the header shows a number instead of a name — a sender who is not a
     * contact, a short code, a group of unknown numbers — so that no number gets into the name or
     * the data of a screenshot (白い熊, 2026-12-29). A header without a single letter is a number.
     */
    fun shownConversation(): Pair<Long, String>? {
        if (!isActivityVisible || isRecycleBin || threadId <= 0L) return null
        val title = binding.threadHeaderTitle.text?.toString().orEmpty()
            .ifEmpty { binding.threadToolbar.title?.toString().orEmpty() }
        return threadId to title.takeIf { shown -> shown.any { it.isLetter() } }.orEmpty()
    }

    private fun setupThreadTitle() {
        val title = conversation?.title
        val shownTitle = if (!title.isNullOrEmpty()) {
            title
        } else {
            participants.getThreadTitle()
        }
        binding.threadToolbar.title = shownTitle
        binding.threadHeaderTitle.text = shownTitle

        // Fork: the number(s) the thread is with, under the name — a contact with several numbers
        // otherwise never says which one this conversation runs on. Left out when the title already
        // is the number.
        val numbers = participants.getAddresses().filter { it.isNotBlank() }.distinct()
            .ifEmpty { listOfNotNull(conversation?.phoneNumber?.takeIf { it.isNotBlank() }) }
        val subtitle = numbers.joinToString(", ") { it.formatPhoneNumberDashed() }
        val titleIsTheNumber = shownTitle.none { it.isLetter() } &&
            shownTitle.filter { it.isDigit() } == subtitle.filter { it.isDigit() }
        binding.threadToolbar.subtitle = subtitle.takeIf { it.isNotEmpty() && !titleIsTheNumber }
        binding.threadHeaderNumber.text = subtitle
        binding.threadHeaderNumber.beVisibleIf(subtitle.isNotEmpty() && !titleIsTheNumber)
        if (titleIsTheNumber) binding.threadHeaderTitle.text = subtitle
        refreshCallRoute()
    }

    @SuppressLint("MissingPermission")
    private fun setupSIMSelector() {
        val availableSIMs = subscriptionManagerCompat().activeSubscriptionInfoList.orEmpty()
        // Fork: bridge transports (pseudo-SIMs) join the real SIMs, after them, with their own badge
        // and colour. With any transport configured the selector shows even on a SIM-less phone.
        val transports = Bridge.transports(this)
        if (availableSIMs.size > 1 || transports.isNotEmpty()) {
            availableSIMCards.clear()
            availableSIMs.forEachIndexed { index, subscriptionInfo ->
                var label = subscriptionInfo.displayName?.toString() ?: ""
                if (subscriptionInfo.number?.isNotEmpty() == true) {
                    label += " (${subscriptionInfo.number})"
                }
                val simCard = SIMCard(index + 1, subscriptionInfo.subscriptionId, label)
                availableSIMCards.add(simCard)
            }
            transports.forEach { transport ->
                val id = availableSIMCards.size + 1
                availableSIMCards.add(
                    SIMCard(
                        id = id,
                        subscriptionId = transport.subId,
                        label = transport.name,
                        badge = transport.badge.ifEmpty { id.toString() },
                        color = transport.color,
                        textColor = transport.textColor,
                        borderColor = transport.borderColor,
                    )
                )
            }

            val numbers = ArrayList<String>()
            participants.forEach { contact ->
                contact.phoneNumbers.forEach {
                    numbers.add(it.normalizedNumber)
                }
            }

            if (numbers.isEmpty()) {
                return
            }

            currentSIMCardIndex = getProperSimIndex(numbers)
            binding.messageHolder.threadSelectSimIcon.beVisible()
            binding.messageHolder.threadSelectSimNumber.beVisible()

            if (availableSIMCards.isNotEmpty()) {
                // Fork: a tap opens a menu of every SIM and transport, by glyph and full name; picking
                // one selects it and remembers it for these numbers. (Stock rotated to the next SIM.)
                binding.messageHolder.threadSelectSimIcon.setOnClickListener { anchor ->
                    showSimMenu(anchor) { index ->
                        currentSIMCardIndex = index
                        val currentSIMCard = availableSIMCards[index]
                        showSimCard(currentSIMCard)
                        numbers.forEach {
                            config.saveUseSIMIdAtNumber(it, currentSIMCard.subscriptionId)
                        }
                    }
                }
            }

            try {
                showSimCard(availableSIMCards[currentSIMCardIndex])
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    /** The selector's badge: the SIM number, or a transport's own text and colours. */
    private fun showSimCard(card: SIMCard) {
        binding.messageHolder.threadSelectSimIcon.contentDescription = card.label
        applySimSelectorSize()
    }

    /** A SIM's badge look: real SIMs in the text colour; transports with their own fill, text and ring. */
    private fun badgeStyleOf(card: SIMCard) =
        SimBadgeStyle(card.badge, card.color ?: themeColor(ThemeSlot.COMPOSE_ICON), card.textColor, card.borderColor)

    /**
     * Fork: size the selector per the 白い熊 メッセージ UI setting. At full size the SIM glyph is as tall
     * as the send button beside it (arrow plus “SMS”), with no vertical padding, so it spans the row.
     */
    private fun applySimSelectorSize() {
        val card = availableSIMCards.getOrNull(currentSIMCardIndex) ?: return
        val size = simSelectorSizeOf(config.simSelectorSize)
        val metrics = resources.displayMetrics
        val glyph = (size.glyphDp * metrics.density).toInt()
        val sidePadding = resources.getDimensionPixelSize(org.fossify.commons.R.dimen.medium_margin)
        val verticalPadding = ((resources.getDimensionPixelSize(org.fossify.commons.R.dimen.normal_icon_size) - glyph) / 2)
            .coerceAtLeast(0)
        showSimBadge(
            icon = binding.messageHolder.threadSelectSimIcon,
            label = binding.messageHolder.threadSelectSimNumber,
            style = badgeStyleOf(card),
            cardHeightPx = glyph,
            textSizePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size.badgeSp, metrics),
            padHPx = sidePadding,
            padVPx = verticalPadding,
        )
    }

    /** Fork: the SIM menu — every SIM and transport as its tinted glyph and badge plus its full name. */
    private fun showSimMenu(anchor: View, onPick: (Int) -> Unit) {
        val textColor = themeColor(ThemeSlot.SIM_CHOICE_TEXT)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = resources.getDimensionPixelSize(org.fossify.commons.R.dimen.medium_margin)
            setPadding(0, pad, 0, pad)
        }
        val title = TextView(this).apply {
            text = getString(R.string.choose_sim)
            setTextColor(themeColor(ThemeSlot.HEADING))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            val pad = resources.getDimensionPixelSize(org.fossify.commons.R.dimen.activity_margin)
            setPadding(pad, 0, pad, resources.getDimensionPixelSize(org.fossify.commons.R.dimen.small_margin))
        }
        list.addView(title)
        val popup = PopupWindow(list, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)
        availableSIMCards.forEachIndexed { index, card ->
            val row = ItemSimChoiceBinding.inflate(layoutInflater, list, false)
            showSimBadge(
                icon = row.simChoiceIcon,
                label = row.simChoiceBadge,
                style = badgeStyleOf(card),
                cardHeightPx = (SIM_MENU_BADGE_DP * resources.displayMetrics.density).toInt(),
                textSizePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, SIM_MENU_BADGE_SP, resources.displayMetrics),
            )
            row.simChoiceLabel.text = card.label
            val isCurrent = index == currentSIMCardIndex
            row.simChoiceLabel.setTextColor(if (isCurrent) themeColor(ThemeSlot.SIM_CHOICE_CURRENT) else textColor)
            row.simChoiceLabel.setTypeface(null, if (isCurrent) Typeface.BOLD else Typeface.NORMAL)
            row.root.background = pillBackground(themeColor(ThemeSlot.MENU_FRAME))
            row.root.setOnClickListener {
                popup.dismiss()
                onPick(index)
            }
            list.addView(row.root)
        }
        val background = GradientDrawable().apply {
            cornerRadius = SIM_MENU_CORNER_DP * resources.displayMetrics.density
            setColor(themeColor(ThemeSlot.MENU_BACKGROUND))
        }
        popup.setBackgroundDrawable(withDialogBorder(background))
        popup.elevation = SIM_MENU_ELEVATION_DP * resources.displayMetrics.density
        list.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        // Open upwards from the selector, right edge on the selector's right edge.
        val location = IntArray(2)
        anchor.getLocationInWindow(location)
        val x = (location[0] + anchor.width - list.measuredWidth).coerceAtLeast(0)
        val y = (location[1] - list.measuredHeight).coerceAtLeast(0)
        popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y)
    }

    @SuppressLint("MissingPermission")
    private fun getProperSimIndex(numbers: List<String>): Int {
        val userPreferredSimId = config.getUseSIMIdAtNumber(numbers.first())
        val userPreferredSimIdx =
            availableSIMCards.indexOfFirstOrNull { it.subscriptionId == userPreferredSimId }

        // Fork: also for the last SENT message — on a transport thread the reply goes back the way
        // the conversation has been going, received or sent.
        val lastMessage = messages.lastOrNull()
        val senderPreferredSimIdx = if (lastMessage != null) {
            availableSIMCards.indexOfFirstOrNull { it.subscriptionId == lastMessage.subscriptionId }
        } else {
            null
        }

        val defaultSmsSubscriptionId = SmsManager.getDefaultSmsSubscriptionId()
        val systemPreferredSimIdx = if (defaultSmsSubscriptionId >= 0) {
            availableSIMCards.indexOfFirstOrNull { it.subscriptionId == defaultSmsSubscriptionId }
        } else {
            null
        }

        return userPreferredSimIdx ?: senderPreferredSimIdx ?: systemPreferredSimIdx ?: 0
    }

    private fun blockNumber() {
        val numbers = participants.getAddresses()
        val numbersString = TextUtils.join(", ", numbers)
        val question = String.format(
            resources.getString(org.fossify.commons.R.string.block_confirmation),
            numbersString
        )

        ConfirmationDialog(this, question) {
            ensureBackgroundThread {
                numbers.forEach {
                    addBlockedNumber(it)
                }
                refreshConversations()
                finish()
            }
        }
    }

    private fun askConfirmDelete() {
        val confirmationMessage = R.string.delete_whole_conversation_confirmation
        ConfirmationDialog(this, getString(confirmationMessage), destructive = true) {
            ensureBackgroundThread {
                if (isRecycleBin) {
                    emptyMessagesRecycleBinForConversation(threadId)
                } else {
                    deleteConversation(threadId)
                }
                runOnUiThread {
                    refreshConversations()
                    finish()
                }
            }
        }
    }

    private fun askConfirmRestoreAll() {
        ConfirmationDialog(this, getString(R.string.restore_confirmation)) {
            ensureBackgroundThread {
                restoreAllMessagesFromRecycleBinForConversation(threadId)
                runOnUiThread {
                    refreshConversations()
                    finish()
                }
            }
        }
    }

    private fun archiveConversation() {
        ensureBackgroundThread {
            updateConversationArchivedStatus(threadId, true)
            runOnUiThread {
                refreshConversations()
                finish()
            }
        }
    }

    private fun unarchiveConversation() {
        ensureBackgroundThread {
            updateConversationArchivedStatus(threadId, false)
            runOnUiThread {
                refreshConversations()
                finish()
            }
        }
    }

    private fun dialNumber() {
        val phoneNumber = participants.first().phoneNumbers.first().normalizedNumber
        callByRoute(phoneNumber, participants.first().name, callRoute)
    }

    private fun copyNumberToClipboard() {
        val phoneNumber = conversation?.phoneNumber
            ?.ifEmpty { participants.firstOrNull()?.phoneNumbers?.firstOrNull()?.value }
            ?: return
        copyToClipboard(phoneNumber)
    }

    private fun managePeople() {
        if (binding.threadAddContacts.isVisible()) {
            hideKeyboard()
            binding.threadAddContacts.beGone()
        } else {
            showSelectedContacts()
            binding.threadAddContacts.beVisible()
            binding.addContactOrNumber.requestFocus()
            showKeyboard(binding.addContactOrNumber)
        }
    }

    private fun showSelectedContacts() {
        val chipGround = themeColor(ThemeSlot.SELECTED_CHIP_GROUND)
        val chipText = themeColor(ThemeSlot.SELECTED_CHIP_TEXT)

        val views = ArrayList<View>()
        participants.forEach { contact ->
            ItemSelectedContactBinding.inflate(layoutInflater).apply {
                selectedContactHolder.background = GradientDrawable().apply {
                    cornerRadius = resources.getDimension(org.fossify.commons.R.dimen.material_button_corner_radius)
                    setColor(chipGround)
                }

                selectedContactName.text = contact.name
                selectedContactName.setTextColor(chipText)
                selectedContactRemove.applyColorFilter(chipText)

                selectedContactRemove.setOnClickListener {
                    if (contact.rawId != participants.first().rawId) {
                        removeSelectedContact(contact.rawId)
                    }
                }
                views.add(root)
            }
        }
        showSelectedContact(views)
    }

    private fun addSelectedContact(contact: SimpleContact) {
        binding.addContactOrNumber.setText("")
        if (participants.map { it.rawId }.contains(contact.rawId)) {
            return
        }

        participants.add(contact)
        showSelectedContacts()
        updateMessageType()
    }

    private fun markAsUnread() {
        ensureBackgroundThread {
            conversationsDB.markUnread(threadId)
            markThreadMessagesUnread(threadId)
            runOnUiThread {
                finish()
                bus?.post(Events.RefreshConversations())
            }
        }
    }

    private fun addNumberToContact() {
        val phoneNumber =
            participants.firstOrNull()?.phoneNumbers?.firstOrNull()?.normalizedNumber ?: return
        Intent().apply {
            action = Intent.ACTION_INSERT_OR_EDIT
            type = "vnd.android.cursor.item/contact"
            putExtra(KEY_PHONE, phoneNumber)
            launchActivityIntent(this)
        }
    }

    private fun renameConversation() {
        RenameConversationDialog(this, conversation!!) { title ->
            ensureBackgroundThread {
                conversation = renameConversation(conversation!!, newTitle = title)
                runOnUiThread {
                    setupThreadTitle()
                }
            }
        }
    }

    private fun getThreadItems(): List<ThreadItem> {
        if (isFinishing) {
            return emptyList()
        }

        val messageSnapshot = messages.toSortedMessages()
        val items = ArrayList<ThreadItem>()
        var prevDay = ""
        var hadUnreadItems = false
        for (message in messageSnapshot) {
            // Fork: one heading per day. Each bubble carries its own time, SIM badge and delivery
            // status in its footer, so there are no separate date or status rows.
            val day = message.millis().dayCode()
            if (day != prevDay) {
                items.add(ThreadDateTime(message.date))
                prevDay = day
            }
            items.add(message)

            // Fork: only while the conversation is on screen. A ThreadActivity left in the back stack
            // or behind another app still rebuilds on every new message, and used to mark it read
            // unseen; onResume marks the thread read when 白い熊 actually comes back to it.
            if (!message.read && isActivityVisible) {
                hadUnreadItems = true
                markMessageRead(message.id, message.isMMS)
                conversationsDB.markRead(threadId)
            }
        }

        if (hadUnreadItems) {
            bus?.post(Events.RefreshConversations())
        }

        return items
    }

    private fun launchActivityForResult(
        intent: Intent,
        requestCode: Int,
        @StringRes error: Int = org.fossify.commons.R.string.no_app_found,
    ) {
        hideKeyboard()
        try {
            startActivityForResult(intent, requestCode)
        } catch (e: ActivityNotFoundException) {
            showErrorToast(getString(error))
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    private fun getAttachmentsDir(): File {
        return File(cacheDir, "attachments").apply {
            if (!exists()) {
                mkdirs()
            }
        }
    }

    private fun launchCapturePhotoIntent() {
        val imageFile = File.createTempFile("attachment_", ".jpg", getAttachmentsDir())
        capturedImageUri = getMyFileUri(imageFile)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, capturedImageUri)
        }
        launchActivityForResult(intent, CAPTURE_PHOTO_INTENT)
    }

    private fun launchCaptureVideoIntent() {
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        launchActivityForResult(intent, CAPTURE_VIDEO_INTENT)
    }

    private fun launchCaptureAudioIntent() {
        val intent = Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
        launchActivityForResult(intent, CAPTURE_AUDIO_INTENT)
    }

    private fun pickAttachment(kind: SkFileKind) =
        launchFileDialog(attachmentPicker, OpenRequest(R.string.files_attach, kind))

    private fun <T> launchFileDialog(launcher: ActivityResultLauncher<T>, request: T) {
        try {
            launcher.launch(request)
        } catch (_: ActivityNotFoundException) {
            toast(org.fossify.commons.R.string.system_service_disabled, Toast.LENGTH_LONG)
        }
    }

    private fun launchPickContactIntent() {
        Intent(Intent.ACTION_PICK).apply {
            type = ContactsContract.Contacts.CONTENT_TYPE
            launchActivityForResult(this, PICK_CONTACT_INTENT)
        }
    }

    private fun addContactAttachment(contactUri: Uri) {
        ensureBackgroundThread {
            val contact = ContactsHelper(this).getContactFromUri(contactUri)
            if (contact != null) {
                val outputFile = File(getAttachmentsDir(), "${contact.contactId}.vcf")
                val outputStream = outputFile.outputStream()

                VcfExporter().exportContacts(
                    activity = this,
                    outputStream = outputStream,
                    contacts = arrayListOf(contact),
                    showExportingToast = false,
                ) {
                    if (it == ExportResult.EXPORT_OK) {
                        val vCardUri = getMyFileUri(outputFile)
                        runOnUiThread {
                            addAttachment(vCardUri)
                        }
                    } else {
                        toast(org.fossify.commons.R.string.unknown_error_occurred)
                    }
                }
            } else {
                toast(org.fossify.commons.R.string.unknown_error_occurred)
            }
        }
    }

    private fun getAttachmentsAdapter(): AttachmentsAdapter? {
        val adapter = binding.messageHolder.threadAttachmentsRecyclerview.adapter
        return adapter as? AttachmentsAdapter
    }

    private fun getAttachmentSelections() = getAttachmentsAdapter()?.attachments ?: emptyList()

    private fun addAttachment(uri: Uri) {
        val id = uri.toString()
        if (getAttachmentSelections().any { it.id == id }) {
            toast(R.string.duplicate_item_warning)
            return
        }

        val mimeType = contentResolver.getType(uri)
        if (mimeType == null) {
            toast(org.fossify.commons.R.string.unknown_error_occurred)
            return
        }
        val isImage = mimeType.isImageMimeType()
        val isGif = mimeType.isGifMimeType()
        if (isGif || !isImage) {
            // is it assumed that images will always be compressed below the max MMS size limit
            val fileSize = getFileSizeFromUri(uri)
            val mmsFileSizeLimit = config.mmsFileSizeLimit
            if (mmsFileSizeLimit != FILE_SIZE_NONE && fileSize > mmsFileSizeLimit) {
                toast(R.string.attachment_sized_exceeds_max_limit, length = Toast.LENGTH_LONG)
                return
            }
        }

        var adapter = getAttachmentsAdapter()
        if (adapter == null) {
            adapter = AttachmentsAdapter(
                activity = this,
                recyclerView = binding.messageHolder.threadAttachmentsRecyclerview,
                onAttachmentsRemoved = {
                    binding.messageHolder.threadAttachmentsRecyclerview.beGone()
                    checkSendMessageAvailability()
                },
                onReady = { checkSendMessageAvailability() }
            )
            binding.messageHolder.threadAttachmentsRecyclerview.adapter = adapter
        }

        binding.messageHolder.threadAttachmentsRecyclerview.beVisible()
        val attachment = AttachmentSelection(
            id = id,
            uri = uri,
            mimetype = mimeType,
            filename = getFilenameFromUri(uri),
            isPending = isImage && !isGif
        )
        adapter.addAttachment(attachment)
        checkSendMessageAvailability()
        // Fork: the panel has done its job once something is attached.
        closeAttachmentPicker()
    }

    private fun saveAttachments(destination: Uri, isDirectory: Boolean) {
        val attachments = pendingSave.attachments.orEmpty()
        pendingSave.attachments = null
        if (attachments.isEmpty()) {
            // the process was ended while the dialog was open: better said than a “File saved” without a file
            toast(org.fossify.commons.R.string.unknown_error_occurred)
            return
        }

        ensureBackgroundThread {
            try {
                if (isDirectory) {
                    val outputDir = SkFiles.document(this, destination) ?: error(SkFiles.shown(destination))
                    attachments.forEach { attachment ->
                        val name = attachment.nameToSave()
                        val file = createNewFile(outputDir, attachment.mimetype, name) ?: error(name)
                        copyToUri(src = attachment.getUri(), dst = file.uri)
                    }
                } else {
                    copyToUri(src = attachments.first().getUri(), dst = destination)
                }

                toast(org.fossify.commons.R.string.file_saved)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    private fun checkSendMessageAvailability() {
        binding.messageHolder.apply {
            if (threadTypeMessage.text!!.isNotEmpty() || (getAttachmentSelections().isNotEmpty() && !getAttachmentSelections().any { it.isPending })) {
                threadSendMessage.isEnabled = true
                threadSendMessage.isClickable = true
                threadSendMessage.alpha = 0.9f
            } else {
                threadSendMessage.isEnabled = false
                threadSendMessage.isClickable = false
                threadSendMessage.alpha = 0.4f
            }
        }

        updateMessageType()
    }

    private fun sendMessage() {
        var text = binding.messageHolder.threadTypeMessage.value
        if (text.isEmpty() && getAttachmentSelections().isEmpty()) {
            showErrorToast(getString(org.fossify.commons.R.string.unknown_error_occurred))
            return
        }
        scrollToBottom()

        text = removeDiacriticsIfNeeded(text)

        val subscriptionId = availableSIMCards.getOrNull(currentSIMCardIndex)?.subscriptionId
            ?: SmsManager.getDefaultSmsSubscriptionId()

        if (isScheduledMessage) {
            sendScheduledMessage(text, subscriptionId)
        } else if (!confirmGroupMessageSendIfNeeded()) {
            sendNormalMessage(text, subscriptionId)
        }
    }

    private fun confirmGroupMessageSendIfNeeded(): Boolean {
        if (config.isGroupMessageMmsPreferenceResolved ||
            participants.getAddresses().distinct().size < 2
        ) {
            return false
        }
        if (isGroupMessageConfirmationVisible) {
            return true
        }

        isGroupMessageConfirmationVisible = true
        GroupMessageSendDialog(
            activity = this,
            callback = { sendAsGroupMms ->
                config.sendGroupMessageMMS = sendAsGroupMms
                sendMessage()
            },
            onDismiss = { isGroupMessageConfirmationVisible = false }
        )
        return true
    }

    private fun sendScheduledMessage(text: String, subscriptionId: Int) {
        if (scheduledDateTime.millis < System.currentTimeMillis() + 1000L) {
            toast(R.string.must_pick_time_in_the_future)
            launchScheduleSendDialog(scheduledDateTime)
            return
        }

        if (confirmGroupMessageSendIfNeeded()) {
            return
        }

        refreshedSinceSent = false
        try {
            ensureBackgroundThread {
                val messageId = scheduledMessage?.id ?: generateRandomId()
                val message = buildScheduledMessage(text, subscriptionId, messageId)
                if (messages.isEmpty()) {
                    // create a temporary thread until a real message is sent
                    threadId = message.threadId
                    createTemporaryThread(message, message.threadId, conversation)
                }
                val conversation = conversationsDB.getConversationWithThreadId(threadId)
                if (conversation != null) {
                    val nowSeconds = (System.currentTimeMillis() / 1000).toInt()
                    conversationsDB.insertOrUpdate(
                        conversation.copy(
                            date = nowSeconds,
                            snippet = message.body
                        )
                    )
                }
                scheduleMessage(message)
                insertOrUpdateMessage(message)

                runOnUiThread {
                    clearCurrentMessage()
                    hideScheduleSendUi()
                    scheduledMessage = null
                }
            }
        } catch (e: Exception) {
            showErrorToast(
                e.localizedMessage ?: getString(org.fossify.commons.R.string.unknown_error_occurred)
            )
        }
    }

    private fun sendNormalMessage(text: String, subscriptionId: Int) {
        val addresses = participants.getAddresses()
        val attachments = buildMessageAttachments()

        try {
            refreshedSinceSent = false
            sendMessageCompat(text, addresses, subscriptionId, attachments, messageToResend)
            ensureBackgroundThread {
                val existingMessages = messages.toSortedMessages()
                val messages = getMessages(threadId, limit = maxOf(1, attachments.size))
                    .filterNotInByKey(existingMessages) { it.getStableId() }
                for (message in messages) {
                    insertOrUpdateMessage(message)
                }
            }
            clearCurrentMessage()

        } catch (e: Exception) {
            showErrorToast(e)
        } catch (e: Error) {
            showErrorToast(
                e.localizedMessage ?: getString(org.fossify.commons.R.string.unknown_error_occurred)
            )
        }
    }

    private fun clearCurrentMessage() {
        binding.messageHolder.threadTypeMessage.setText("")
        getAttachmentsAdapter()?.clear()
        checkSendMessageAvailability()
    }

    private fun insertOrUpdateMessage(message: Message) {
        val updatedMessages = messages.toSortedMessages().toMutableList()
        val messageIndex = updatedMessages.indexOfFirst { it.id == message.id }
        if (messageIndex != -1) {
            updatedMessages[messageIndex] = message
        } else {
            updatedMessages.add(message)
        }
        messages = updatedMessages.toSortedMessages()

        val newItems = getThreadItems()
        runOnUiThread {
            threadItems = newItems
            getOrCreateThreadAdapter().updateMessages(newItems, newItems.lastIndex)
            if (!refreshedSinceSent) {
                refreshMessages()
            }
        }
        messagesDB.insertOrUpdate(message)
        if (shouldUnarchive()) {
            updateConversationArchivedStatus(message.threadId, false)
            refreshConversations()
        }
    }

    // show selected contacts, properly split to new lines when appropriate
    // based on https://stackoverflow.com/a/13505029/1967672
    private fun showSelectedContact(views: ArrayList<View>) {
        binding.selectedContacts.removeAllViews()
        var newLinearLayout = LinearLayout(this)
        newLinearLayout.layoutParams =
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        newLinearLayout.orientation = LinearLayout.HORIZONTAL

        val sideMargin =
            (binding.selectedContacts.layoutParams as RelativeLayout.LayoutParams).leftMargin
        val mediumMargin = resources.getDimension(org.fossify.commons.R.dimen.medium_margin).toInt()
        val parentWidth = realScreenSize.x - sideMargin * 2
        val firstRowWidth =
            parentWidth - resources.getDimension(org.fossify.commons.R.dimen.normal_icon_size)
                .toInt() + sideMargin / 2
        var widthSoFar = 0
        var isFirstRow = true

        for (i in views.indices) {
            val layout = LinearLayout(this)
            layout.orientation = LinearLayout.HORIZONTAL
            layout.gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
            layout.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
            views[i].measure(0, 0)

            var params = LayoutParams(views[i].measuredWidth, LayoutParams.WRAP_CONTENT)
            params.setMargins(0, 0, mediumMargin, 0)
            layout.addView(views[i], params)
            layout.measure(0, 0)
            widthSoFar += views[i].measuredWidth + mediumMargin

            val checkWidth = if (isFirstRow) firstRowWidth else parentWidth
            if (widthSoFar >= checkWidth) {
                isFirstRow = false
                binding.selectedContacts.addView(newLinearLayout)
                newLinearLayout = LinearLayout(this)
                newLinearLayout.layoutParams =
                    LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                newLinearLayout.orientation = LinearLayout.HORIZONTAL
                params = LayoutParams(layout.measuredWidth, layout.measuredHeight)
                params.topMargin = mediumMargin
                newLinearLayout.addView(layout, params)
                widthSoFar = layout.measuredWidth
            } else {
                if (!isFirstRow) {
                    (layout.layoutParams as LayoutParams).topMargin = mediumMargin
                }
                newLinearLayout.addView(layout)
            }
        }
        binding.selectedContacts.addView(newLinearLayout)
    }

    private fun removeSelectedContact(id: Int) {
        participants =
            participants.filter { it.rawId != id }.toMutableList() as ArrayList<SimpleContact>
        showSelectedContacts()
        updateMessageType()
    }

    private fun getPhoneNumbersFromIntent(): ArrayList<String> {
        val numberFromIntent = intent.getStringExtra(THREAD_NUMBER)
        val numbers = ArrayList<String>()

        if (numberFromIntent != null) {
            if (numberFromIntent.startsWith('[') && numberFromIntent.endsWith(']')) {
                val type = object : TypeToken<List<String>>() {}.type
                numbers.addAll(Gson().fromJson(numberFromIntent, type))
            } else {
                numbers.add(numberFromIntent)
            }
        }
        return numbers
    }

    private fun fixParticipantNumbers(
        participants: ArrayList<SimpleContact>,
        properNumbers: ArrayList<String>,
    ): ArrayList<SimpleContact> {
        for (number in properNumbers) {
            for (participant in participants) {
                participant.phoneNumbers = participant.phoneNumbers.map {
                    val numberWithoutPlus = number.replace("+", "")
                    if (numberWithoutPlus == it.normalizedNumber.trim()) {
                        if (participant.name == it.normalizedNumber) {
                            participant.name = number
                        }
                        PhoneNumber(number, 0, "", number)
                    } else {
                        PhoneNumber(it.normalizedNumber, 0, "", it.normalizedNumber)
                    }
                } as ArrayList<PhoneNumber>
            }
        }

        return participants
    }

    fun saveMMS(attachments: List<Attachment>) {
        pendingSave.attachments = attachments
        val single = attachments.singleOrNull()
        if (single != null) {
            val request = SaveRequest(R.string.files_attachment_save, single.kindToSave(), single.nameToSave())
            launchFileDialog(attachmentSaver, request)
        } else {
            launchFileDialog(attachmentsSaver, DirectoryRequest(R.string.files_attachments_save))
        }
    }

    @Subscribe(threadMode = ThreadMode.ASYNC)
    fun refreshMessages(@Suppress("unused") event: Events.RefreshMessages) {
        if (isRecycleBin) {
            return
        }

        refreshedSinceSent = true
        allMessagesFetched = false

        if (isActivityVisible) {
            notificationManager.cancel(threadId.hashCode())
        }

        val messageSnapshot = messages.toSortedMessages()
        val lastMaxId = messageSnapshot.filterNot { it.isScheduled }.maxByOrNull { it.id }?.id ?: 0L
        val providerParticipantsChanged = reconcileProviderParticipants()
        val newThreadId = getThreadId(participants.getAddresses().toSet())
        val newMessages = getMessages(newThreadId, includeScheduledMessages = false)
        if (messageSnapshot.isNotEmpty() && messageSnapshot.all { it.isScheduled } && newMessages.isNotEmpty()) {
            // update scheduled messages with real thread id
            threadId = newThreadId
            updateScheduledMessagesThreadId(
                messages = messageSnapshot.filter { it.threadId != threadId },
                newThreadId = threadId
            )
        }

        messages = newMessages.apply {
            val scheduledMessages = messagesDB.getScheduledThreadMessages(threadId)
                .filterNot { it.isScheduled && it.millis() < System.currentTimeMillis() }
            addAll(scheduledMessages)
            if (config.useRecycleBin) {
                val recycledMessages = messagesDB.getThreadMessagesFromRecycleBin(threadId).toSet()
                removeAll(recycledMessages)
            }
        }.toSortedMessages()

        messages.filter { !it.isScheduled && !it.isReceivedMessage() && it.id > lastMaxId }
            .forEach { latestMessage ->
                messagesDB.insertOrIgnore(latestMessage)
            }

        setupAdapter()
        runOnUiThread {
            if (providerParticipantsChanged) {
                setupThreadTitle()
            }
            setupSIMSelector()
        }
    }

    private fun isMmsMessage(text: String): Boolean {
        val isGroupMms = participants.size > 1 && config.sendGroupMessageMMS
        val isLongMmsMessage = isLongMmsMessage(text)
        return getAttachmentSelections().isNotEmpty() || isGroupMms || isLongMmsMessage
    }

    private fun updateMessageType() {
        val text = binding.messageHolder.threadTypeMessage.text.toString()
        val stringId = if (isMmsMessage(text)) {
            R.string.mms
        } else {
            R.string.send_label
        }
        binding.messageHolder.threadSendMessage.setText(stringId)
    }

    private fun showScheduledMessageInfo(message: Message) {
        val items = arrayListOf(
            RadioItem(TYPE_EDIT, getString(R.string.update_message)),
            RadioItem(TYPE_SEND, getString(R.string.send_now)),
            RadioItem(TYPE_DELETE, getString(org.fossify.commons.R.string.delete))
        )
        RadioGroupDialog(
            activity = this,
            items = items,
            titleId = R.string.scheduled_message
        ) { any ->
            when (any as Int) {
                TYPE_DELETE -> cancelScheduledMessageAndRefresh(message.id)
                TYPE_EDIT -> editScheduledMessage(message)
                TYPE_SEND -> {
                    messages = messages.toSortedMessages()
                        .filterNot { message.id == it.id }
                    extractAttachments(message)
                    sendNormalMessage(message.body, message.subscriptionId)
                    cancelScheduledMessageAndRefresh(message.id)
                }
            }
        }
    }

    private fun extractAttachments(message: Message) {
        val messageAttachment = message.attachment
        if (messageAttachment != null) {
            for (attachment in messageAttachment.attachments) {
                addAttachment(attachment.getUri())
            }
        }
    }

    private fun editScheduledMessage(message: Message) {
        scheduledMessage = message
        clearCurrentMessage()
        binding.messageHolder.threadTypeMessage.setText(message.body)
        extractAttachments(message)
        scheduledDateTime = DateTime(message.millis())
        showScheduleMessageDialog()
    }

    private fun cancelScheduledMessageAndRefresh(messageId: Long) {
        messages.firstOrNull { it.id == messageId && it.isScheduled }?.attachment?.attachments?.forEach {
            AudioPlayerManager.release(it.getUri())
        }
        ensureBackgroundThread {
            deleteScheduledMessage(messageId)
            cancelScheduleSendPendingIntent(messageId)
            refreshMessages()
        }
    }

    private fun launchScheduleSendDialog(originalDateTime: DateTime? = null) {
        askForExactAlarmPermissionIfNeeded {
            ScheduleMessageDialog(this, originalDateTime) { newDateTime ->
                if (newDateTime != null) {
                    scheduledDateTime = newDateTime
                    showScheduleMessageDialog()
                    closeAttachmentPicker()
                }
            }
        }
    }

    private fun setupScheduleSendUi() = binding.messageHolder.apply {
        val textColor = themeColor(ThemeSlot.SCHEDULED_TEXT)
        scheduledMessageHolder.background = frameBox(themeColor(ThemeSlot.SCHEDULED_GROUND))
        scheduledMessageIcon.applyColorFilter(textColor)
        scheduledMessageButton.apply {
            background = rippleDrawable()
            setTextColor(textColor)
            setOnClickListener {
                launchScheduleSendDialog(scheduledDateTime)
            }
        }

        discardScheduledMessage.apply {
            applyColorFilter(textColor)
            setOnClickListener {
                hideScheduleSendUi()
                if (scheduledMessage != null) {
                    cancelScheduledMessageAndRefresh(scheduledMessage!!.id)
                    scheduledMessage = null
                }
            }
        }
    }

    private fun showScheduleMessageDialog() {
        isScheduledMessage = true
        updateSendButtonDrawable()
        binding.messageHolder.scheduledMessageHolder.beVisible()

        val dateTime = scheduledDateTime
        val millis = dateTime.millis
        binding.messageHolder.scheduledMessageButton.text =
            if (dateTime.yearOfCentury().get() > DateTime.now().yearOfCentury().get()) {
                millis.formatDate(this)
            } else {
                val flags = FORMAT_SHOW_TIME or FORMAT_SHOW_DATE or FORMAT_NO_YEAR
                DateUtils.formatDateTime(this, millis, flags)
            }
    }

    private fun hideScheduleSendUi() {
        isScheduledMessage = false
        binding.messageHolder.scheduledMessageHolder.beGone()
        updateSendButtonDrawable()
    }

    private fun updateSendButtonDrawable() {
        val drawableResId = if (isScheduledMessage) {
            R.drawable.ic_schedule_send_vector
        } else {
            R.drawable.ic_send_vector
        }
        ResourcesCompat.getDrawable(resources, drawableResId, theme)?.apply {
            applyColorFilter(themeColor(ThemeSlot.COMPOSE_SEND))
            binding.messageHolder.threadSendMessage.setCompoundDrawablesWithIntrinsicBounds(
                null, this, null, null
            )
        }
    }

    private fun buildScheduledMessage(text: String, subscriptionId: Int, messageId: Long): Message {
        val threadId = if (messages.isEmpty()) messageId else threadId
        return Message(
            id = messageId,
            body = text,
            type = MESSAGE_TYPE_QUEUED,
            status = STATUS_NONE,
            participants = participants,
            date = (scheduledDateTime.millis / 1000).toInt(),
            read = false,
            threadId = threadId,
            isMMS = isMmsMessage(text),
            attachment = MessageAttachment(messageId, text, buildMessageAttachments(messageId)),
            senderPhoneNumber = "",
            senderName = "",
            senderPhotoUri = "",
            subscriptionId = subscriptionId,
            isScheduled = true
        )
    }

    private fun buildMessageAttachments(messageId: Long = -1L) = getAttachmentSelections()
        .map { Attachment(null, messageId, it.uri.toString(), it.mimetype, 0, 0, it.filename) }
        .toArrayList()

    private fun setupAttachmentPickerView() = binding.messageHolder.attachmentPicker.apply {
        // Fork: each tile is a rounded frame round its icon and label — the frame and the bare icon in the
        // colour of what the tile does, the ground and the label from their own roles.
        val share = themeColor(ThemeSlot.MENU_ICON_SHARE)
        val tileGround = themeColor(ThemeSlot.ATTACH_TILE_GROUND)
        val density = resources.displayMetrics.density
        val frameWidth = (ATTACHMENT_FRAME_DP * density).toInt().coerceAtLeast(1)
        val radius = ATTACHMENT_RADIUS_DP * density
        listOf(
            Triple(choosePhoto, choosePhotoIcon, share),
            Triple(chooseVideo, chooseVideoIcon, share),
            Triple(takePhoto, takePhotoIcon, share),
            Triple(recordVideo, recordVideoIcon, share),
            Triple(recordAudio, recordAudioIcon, share),
            Triple(pickFile, pickFileIcon, share),
            Triple(pickContact, pickContactIcon, themeColor(ThemeSlot.MENU_ICON_CONTACT)),
            Triple(scheduleMessage, scheduleMessageIcon, themeColor(ThemeSlot.MENU_ICON_MESSAGE)),
        ).forEach { (tile, icon, color) ->
            val frame = GradientDrawable().apply {
                cornerRadius = radius
                setColor(tileGround)
                setStroke(frameWidth, color)
            }
            val mask = GradientDrawable().apply {
                cornerRadius = radius
                setColor(color)
            }
            tile.background = RippleDrawable(ColorStateList.valueOf(color.adjustAlpha(ATTACHMENT_RIPPLE_ALPHA)), frame, mask)
            icon.background = null
            icon.applyColorFilter(color)
        }

        val textColor = themeColor(ThemeSlot.ATTACH_LABEL)
        val labels = arrayOf(
            choosePhotoText,
            chooseVideoText,
            takePhotoText,
            recordVideoText,
            recordAudioText,
            pickFileText,
            pickContactText,
            scheduleMessageText
        )
        labels.forEach { it.setTextColor(textColor) }

        // A label may break between its words, never inside one: when the longest word of any label is
        // wider than its tile, all labels shrink together until it fits.
        var fittedWidth = 0
        root.addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
            val width = right - left
            if (width == fittedWidth || width == 0) return@addOnLayoutChangeListener
            fittedWidth = width
            var scale = 1f
            labels.forEach { label ->
                val room = (label.width - label.paddingLeft - label.paddingRight).toFloat()
                val widest = label.text.split(Regex("\\s+")).maxOfOrNull { label.paint.measureText(it) } ?: 0f
                if (room > 0 && widest > room) scale = minOf(scale, room / widest)
            }
            if (scale < 1f) {
                root.post { labels.forEach { it.setTextSize(TypedValue.COMPLEX_UNIT_PX, it.textSize * scale * ATTACHMENT_FIT_MARGIN) } }
            }
        }

        choosePhoto.setOnClickListener {
            pickAttachment(SkFileKind.PICTURE)
        }
        chooseVideo.setOnClickListener {
            pickAttachment(FileKinds.VIDEO)
        }
        takePhoto.setOnClickListener {
            launchCapturePhotoIntent()
        }
        recordVideo.setOnClickListener {
            launchCaptureVideoIntent()
        }
        recordAudio.setOnClickListener {
            launchCaptureAudioIntent()
        }
        pickFile.setOnClickListener {
            pickAttachment(FileKinds.ANY)
        }
        pickContact.setOnClickListener {
            launchPickContactIntent()
        }
        scheduleMessage.setOnClickListener {
            if (isScheduledMessage) {
                launchScheduleSendDialog(scheduledDateTime)
            } else {
                launchScheduleSendDialog()
            }
        }
    }

    private fun showAttachmentPicker() {
        binding.messageHolder.attachmentPickerDivider.showWithAnimation()
        binding.messageHolder.attachmentPickerHolder.showWithAnimation()
        animateAttachmentButton(rotation = -135f)
    }

    private fun maybeSetupRecycleBinView() {
        if (isRecycleBin) {
            binding.messageHolder.root.beGone()
        }
    }

    private fun hideAttachmentPicker() {
        binding.messageHolder.attachmentPickerDivider.beGone()
        // Fork: the panel is as tall as its tiles — not stretched to the keyboard's height, which left
        // dead space under them.
        binding.messageHolder.attachmentPickerHolder.beGone()
        animateAttachmentButton(rotation = 0f)
    }

    private fun closeAttachmentPicker() {
        if (binding.messageHolder.attachmentPickerHolder.isVisible()) {
            isAttachmentPickerVisible = false
            hideAttachmentPicker()
        }
    }

    private fun animateAttachmentButton(rotation: Float) {
        binding.messageHolder.threadAddAttachment.animate()
            .rotation(rotation)
            .setDuration(500L)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    private fun getBottomBarColor() = themeColor(ThemeSlot.NAV_BAR)

    fun setupMessagingEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(
            binding.messageHolder.threadTypeMessage
        ) { view, insets ->
            val type = WindowInsetsCompat.Type.ime()
            val isKeyboardVisible = insets.isVisible(type)
            if (isKeyboardVisible) {
                val keyboardHeight = insets.getInsets(type).bottom
                val bottomBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom

                // check keyboard height just to be sure, 150 seems like a good middle ground between ime and navigation bar
                config.keyboardHeight = if (keyboardHeight > 150) {
                    keyboardHeight - bottomBarHeight
                } else {
                    getDefaultKeyboardHeight()
                }
                hideAttachmentPicker()
            } else if (isAttachmentPickerVisible) {
                showAttachmentPicker()
            }

            insets
        }
    }

    companion object {
        private const val HEADER_RADIUS_DP = 100f
        private const val HEADER_FRAME_DP = 1.25f
        private const val HEADER_BADGE_DP = 30f
        private const val HEADER_BADGE_TEXT_SHARE = 0.6f
        private const val ATTACHMENT_FRAME_DP = 2f
        private const val ATTACHMENT_RADIUS_DP = 16f
        private const val ATTACHMENT_RIPPLE_ALPHA = 0.3f
        private const val ATTACHMENT_FIT_MARGIN = 0.97f
        private const val TYPE_EDIT = 14
        private const val TYPE_SEND = 15
        private const val TYPE_DELETE = 16
        private const val SCROLL_TO_BOTTOM_FAB_LIMIT = 20
        private const val PREFETCH_THRESHOLD = 45
        private const val SIM_MENU_CORNER_DP = 16f
        private const val SIM_MENU_ELEVATION_DP = 8f
        private const val SIM_MENU_BADGE_DP = 36f
        private const val SIM_MENU_BADGE_SP = 16f
    }
}
