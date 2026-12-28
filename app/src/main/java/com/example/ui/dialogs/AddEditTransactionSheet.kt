package com.example.ui.dialogs

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import com.example.ui.components.AppPermissionType
import com.example.ui.components.PermissionRationaleDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.LanguageMode
import com.example.data.model.MonthlyBudget
import com.example.data.model.Transaction
import com.example.data.model.TransactionSplitItem
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.TransactionWithDetails
import com.example.ui.components.DatePickerModal
import com.example.ui.components.PopupCalculatorDialog
import com.example.ui.components.TimePickerModal
import com.example.ui.theme.SolidExpense
import com.example.ui.theme.SolidExpenseDark
import com.example.ui.theme.SolidExpenseContainer
import com.example.ui.theme.SolidIncome
import com.example.ui.theme.SolidIncomeDark
import com.example.ui.theme.SolidIncomeContainer
import com.example.ui.theme.SolidPrimary
import com.example.ui.theme.SolidPrimaryContainer
import com.example.ui.theme.SolidTransfer
import com.example.ui.theme.SolidTransferDark
import com.example.ui.theme.SolidTransferContainer
import androidx.compose.ui.graphics.luminance
import com.example.util.AmountFormatPreferences
import com.example.util.AutofillConfig
import com.example.util.AutofillPreferences
import com.example.util.DateUtils
import com.example.util.DisplayFormatPreferences
import com.example.util.IconHelper
import com.example.util.ItemDisplayFormat
import com.example.util.LanguageHelper
import com.example.util.RmManagerHelper
import com.example.util.RmManagerPreferences
import com.example.util.TransactionConfig
import com.example.util.TransactionPreferences
import com.example.util.TransferFeePreferences
import com.example.util.UnnamedPayeeMode
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    accounts: List<Account>,
    categories: List<Category>,
    allTransactions: List<TransactionWithDetails> = emptyList(),
    monthlyBudgets: List<MonthlyBudget> = emptyList(),
    languageMode: LanguageMode,
    existingTransaction: Transaction? = null,
    defaultType: TransactionType = TransactionType.EXPENSE,
    initialCategoryId: Long? = null,
    initialSubCategoryId: Long? = null,
    initialAmount: Double? = null,
    initialNote: String? = null,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit,
    onSaveSplit: ((splitGroupId: String, baseTx: Transaction, items: List<TransactionSplitItem>, existingTxs: List<Transaction>) -> Unit)? = null,
    onDelete: ((Transaction) -> Unit)? = null,
    onAddNewCategory: ((Category) -> Unit)? = null,
    onAddNewAccount: ((Account) -> Unit)? = null,
    labelMap: Map<String, com.example.data.model.TransactionLabel> = emptyMap()
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val nameFocusRequester = remember { FocusRequester() }
    val amountFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    val txPrefs = remember { TransactionPreferences.getInstance(context) }
    val txConfig by txPrefs.config.collectAsStateWithLifecycle()
    val rmPrefs = remember { RmManagerPreferences.getInstance(context) }
    val rmConfig by rmPrefs.config.collectAsStateWithLifecycle()
    val autofillPrefs = remember { AutofillPreferences.getInstance(context) }
    val autofillConfig by autofillPrefs.config.collectAsState()
    val displayFormatPrefs = remember { DisplayFormatPreferences.getInstance(context) }
    val displayFormatConfig by displayFormatPrefs.config.collectAsStateWithLifecycle()
    val amountFormatPrefs = remember { AmountFormatPreferences.getInstance(context) }
    val amountFormatConfig by amountFormatPrefs.config.collectAsStateWithLifecycle()
    val transferFeePrefs = remember { TransferFeePreferences.getInstance(context) }

    LaunchedEffect(Unit) {
        if (existingTransaction == null && txConfig.showKeyboardImmediately) {
            kotlinx.coroutines.delay(200)
            try {
                nameFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {
            }
        }
    }

    var txType by remember {
        mutableStateOf(existingTransaction?.type ?: defaultType)
    }

    var selectedSign by remember {
        mutableStateOf(
            if (existingTransaction != null) {
                when (existingTransaction.type) {
                    TransactionType.EXPENSE -> if (existingTransaction.amount < 0.0) "+" else "−"
                    TransactionType.INCOME -> if (existingTransaction.amount < 0.0) "−" else "+"
                    TransactionType.TRANSFER -> "⇄"
                }
            } else {
                when (defaultType) {
                    TransactionType.EXPENSE -> "−"
                    TransactionType.INCOME -> "+"
                    TransactionType.TRANSFER -> "⇄"
                }
            }
        )
    }

    // Split Transaction State
    val existingSplitGroupId = remember(existingTransaction) {
        com.example.util.TransactionLinkHelper.getSplitGroupId(existingTransaction)
    }
    val existingSplitSiblings = remember(existingSplitGroupId, allTransactions) {
        if (existingSplitGroupId != null) {
            com.example.util.TransactionLinkHelper.findAllSplitsByGroupId(existingSplitGroupId, allTransactions)
        } else emptyList()
    }
    var isSplitActive by remember {
        mutableStateOf(existingSplitSiblings.isNotEmpty())
    }
    var splitGroupId by remember {
        mutableStateOf(existingSplitGroupId ?: java.util.UUID.randomUUID().toString())
    }
    val splitItems = remember {
        mutableStateListOf<TransactionSplitItem>().apply {
            if (existingSplitSiblings.isNotEmpty()) {
                addAll(
                    existingSplitSiblings.map { item ->
                        TransactionSplitItem(
                            id = item.transaction.id,
                            type = item.transaction.type,
                            categoryId = item.transaction.categoryId,
                            subCategoryId = item.transaction.subCategoryId,
                            debitAccountId = item.transaction.debitAccountId,
                            creditAccountId = item.transaction.creditAccountId,
                            amount = item.transaction.amount,
                            note = com.example.util.TransactionLinkHelper.getCleanNote(item.transaction.note),
                            payeeOrPayer = item.transaction.payeeOrPayer
                        )
                    }
                )
            }
        }
    }
    var showSplitDialog by remember { mutableStateOf(false) }

    val initialSplitTotal = remember(existingSplitSiblings, existingTransaction, initialAmount) {
        if (existingSplitSiblings.isNotEmpty()) {
            existingSplitSiblings.sumOf { it.transaction.amount }
        } else {
            Math.abs(existingTransaction?.amount ?: (initialAmount ?: 0.0))
        }
    }

    var amount by remember {
        mutableDoubleStateOf(initialSplitTotal)
    }

    var amountText by remember {
        mutableStateOf(
            if (initialSplitTotal > 0.0) {
                LanguageHelper.formatAmountNumber(
                    value = initialSplitTotal,
                    mode = LanguageMode.ENGLISH,
                    groupingSeparator = amountFormatConfig.effectiveGroupingSeparator,
                    decimalSeparator = amountFormatConfig.effectiveDecimalSeparator,
                    groupingStyle = amountFormatConfig.effectiveGroupingStyle,
                    decimalPlaces = 2
                )
            } else ""
        )
    }

    var amountTextFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = amountText,
                selection = TextRange(0, amountText.length)
            )
        )
    }

    LaunchedEffect(amountText) {
        if (amountTextFieldValue.text != amountText) {
            amountTextFieldValue = TextFieldValue(
                text = amountText,
                selection = TextRange(0, amountText.length)
            )
        }
    }

    var selectedDateEpochMs by remember {
        mutableLongStateOf(existingTransaction?.dateEpochMs ?: System.currentTimeMillis())
    }

    var payee by remember {
        mutableStateOf(existingTransaction?.payeeOrPayer ?: "")
    }

    var note by remember {
        mutableStateOf(existingTransaction?.note ?: (initialNote ?: ""))
    }

    var labelTag by remember {
        mutableStateOf(existingTransaction?.referenceNo ?: "")
    }

    var termType by remember {
        mutableStateOf(
            when {
                existingTransaction != null -> when {
                    existingTransaction.termType.equals("LONG", ignoreCase = true) -> "LONG"
                    existingTransaction.termType.equals("NONE", ignoreCase = true) -> "NONE"
                    else -> "SHORT"
                }
                defaultType == TransactionType.TRANSFER -> "NONE"
                else -> "SHORT"
            }
        )
    }

    val knownLabelNames = remember(allTransactions, labelMap) {
        val ordered = LinkedHashMap<String, String>()
        labelMap.values.forEach { lbl ->
            val trimmed = lbl.name.trim().removePrefix("#")
            if (trimmed.isNotBlank()) {
                ordered.putIfAbsent(trimmed.lowercase(), trimmed)
            }
        }
        allTransactions.forEach { tx ->
            tx.transaction.referenceNo.split(",").forEach { part ->
                val trimmed = part.trim().removePrefix("#")
                if (trimmed.isNotBlank()) {
                    ordered.putIfAbsent(trimmed.lowercase(), trimmed)
                }
            }
        }
        ordered.values.toList()
    }
    var autoMatchedLabelKeys by remember { mutableStateOf(emptySet<String>()) }
    var dismissedAutoLabelKeys by remember { mutableStateOf(emptySet<String>()) }

    fun syncAutoMatchedLabelsForName(newName: String) {
        val result = mergeAutoMatchedLabelsForName(
            name = newName,
            currentLabelTag = labelTag,
            availableLabels = knownLabelNames,
            autoMatchedKeys = autoMatchedLabelKeys,
            dismissedKeys = dismissedAutoLabelKeys
        )
        labelTag = result.updatedLabelTag
        autoMatchedLabelKeys = result.updatedAutoMatchedKeys
        dismissedAutoLabelKeys = result.updatedDismissedKeys
    }

    fun removeLabelChip(labelToRemove: String) {
        val removeKey = labelToRemove.trim().lowercase()
        val remaining = parseTransactionLabels(labelTag).filterNot { it.lowercase() == removeKey }
        labelTag = remaining.joinToString(", ")
        autoMatchedLabelKeys = autoMatchedLabelKeys - removeKey
        dismissedAutoLabelKeys = dismissedAutoLabelKeys + removeKey
    }

    var attachmentUri by remember {
        mutableStateOf(existingTransaction?.attachmentUri ?: "")
    }

    var status by remember {
        mutableStateOf(existingTransaction?.status ?: TransactionStatus.NONE)
    }

    var showNameDropdown by remember { mutableStateOf(false) }
    var isNameFocused by remember { mutableStateOf(false) }
    var keepFormOpen by remember { mutableStateOf(false) }

    // Double-entry Accounts
    var debitAccountId by remember {
        mutableStateOf(
            existingTransaction?.debitAccountId
                ?: (if (existingTransaction == null) txConfig.defaultAccountId else null)
        )
    }

    var creditAccountId by remember {
        mutableStateOf(
            existingTransaction?.creditAccountId
                ?: (if (existingTransaction == null) txConfig.defaultAccountId else null)
        )
    }

    // Categories
    var selectedCategoryId by remember {
        mutableStateOf(
            existingTransaction?.categoryId ?: initialCategoryId ?: (if (existingTransaction == null) {
                if ((existingTransaction?.type ?: defaultType) == TransactionType.EXPENSE)
                    txConfig.defaultExpenseCategoryId
                else
                    txConfig.defaultIncomeCategoryId
            } else null)
        )
    }

    var selectedSubCategoryId by remember {
        mutableStateOf(existingTransaction?.subCategoryId ?: initialSubCategoryId)
    }

    // Transfer Fee State
    val existingFeeItem = remember(existingTransaction, allTransactions) {
        if (existingTransaction != null && existingTransaction.type == TransactionType.TRANSFER) {
            com.example.util.TransactionLinkHelper.findLinkedFeeTransaction(existingTransaction, allTransactions)
        } else null
    }
    val existingFeeTx = existingFeeItem?.transaction

    var hasTransferFee by remember { mutableStateOf(existingFeeTx != null) }
    var transferFeeAmount by remember { mutableDoubleStateOf(existingFeeTx?.amount ?: 0.0) }
    var transferFeeAmountText by remember {
        mutableStateOf(
            if (existingFeeTx != null && existingFeeTx.amount > 0.0) {
                LanguageHelper.formatAmountNumber(
                    value = existingFeeTx.amount,
                    mode = LanguageMode.ENGLISH,
                    groupingSeparator = amountFormatConfig.effectiveGroupingSeparator,
                    decimalSeparator = amountFormatConfig.effectiveDecimalSeparator,
                    groupingStyle = amountFormatConfig.effectiveGroupingStyle,
                    decimalPlaces = 2
                )
            } else ""
        )
    }
    var transferFeeAccountId by remember {
        mutableStateOf<Long?>(existingFeeTx?.creditAccountId ?: (if (existingTransaction != null) existingTransaction.creditAccountId else null))
    }
    var transferFeeCategoryId by remember {
        mutableStateOf<Long?>(existingFeeTx?.categoryId)
    }
    var transferFeeSubCategoryId by remember {
        mutableStateOf<Long?>(existingFeeTx?.subCategoryId)
    }

    var transferFeeTextFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = transferFeeAmountText,
                selection = TextRange(0, transferFeeAmountText.length)
            )
        )
    }

    LaunchedEffect(transferFeeAmountText) {
        if (transferFeeTextFieldValue.text != transferFeeAmountText) {
            transferFeeTextFieldValue = TextFieldValue(
                text = transferFeeAmountText,
                selection = TextRange(0, transferFeeAmountText.length)
            )
        }
    }

    var showTransferFeeCalculator by remember { mutableStateOf(false) }
    var showTransferFeeCategoryPicker by remember { mutableStateOf(false) }

    // Account picker destination: 0 = source/credit (or regular), 1 = dest/debit, 2 = transfer fee account
    var accountPickerTarget by remember { mutableStateOf(0) }

    // Pickers & Modals
    var showCalculator by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePickerModal by remember { mutableStateOf(false) }
    var showCategoryPickerModal by remember { mutableStateOf(false) }
    var showAccountPickerModal by remember { mutableStateOf(false) }
    var showLabelDialog by remember { mutableStateOf(false) }
    var showAutofillSettingsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var showAttachmentSourceSheet by remember { mutableStateOf(false) }
    var showAttachmentRationaleDialog by remember { mutableStateOf<AppPermissionType?>(null) }
    var pendingAttachmentAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val file = File(context.cacheDir, "receipt_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                attachmentUri = Uri.fromFile(file).toString()
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    if (languageMode == LanguageMode.BANGLA) "ছবি সংরক্ষণ করতে ব্যর্থ" else "Failed to save photo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val attachmentPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingAttachmentAction?.invoke()
        }
        pendingAttachmentAction = null
    }

    // Attachment Picker for gallery
    val attachmentGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachmentUri = uri.toString()
        }
    }

    // Attachment Picker for file manager
    val attachmentFileManagerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachmentUri = uri.toString()
        }
    }

    val runWithAttachmentPermission = { type: AppPermissionType, action: () -> Unit ->
        val permission = if (type == AppPermissionType.CAMERA) Manifest.permission.CAMERA else null

        if (permission != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingAttachmentAction = action
            showAttachmentRationaleDialog = type
        } else {
            action()
        }
    }

    // Payee suggestions from previous entries with partial matching
    val pastPayees = remember(allTransactions) {
        allTransactions
            .map { it.transaction }
            .filter { tx ->
                tx.payeeOrPayer.isNotBlank() &&
                !tx.payeeOrPayer.endsWith("(Fee)", ignoreCase = true) &&
                !tx.payeeOrPayer.equals("Transfer Fee", ignoreCase = true) &&
                !tx.note.contains("[TransferTx:") &&
                !tx.note.startsWith("Transfer fee for", ignoreCase = true)
            }
            .map { it.payeeOrPayer.trim() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }
    val payeeSuggestions = remember(payee, pastPayees) {
        val q = payee.trim()
        if (q.isEmpty()) {
            pastPayees.take(8)
        } else {
            pastPayees.filter { it.contains(q, ignoreCase = true) }.take(8)
        }
    }

    // Usable Accounts (Strictly Active only, excluding inactive parents and children of inactive parents)
    val usableAccounts = remember(accounts) {
        val activeList = accounts.filter { acc ->
            if (!acc.isActive) return@filter false
            if (acc.parentId != null) {
                val parent = accounts.firstOrNull { it.id == acc.parentId }
                if (parent != null && !parent.isActive) return@filter false
            }
            true
        }
        val parentsWithChildren = activeList.filter { it.parentId != null }.mapNotNull { it.parentId }.toSet()
        activeList.filter { it.id !in parentsWithChildren }
    }

    // Auto-select default accounts if empty or inactive
    val isPrefilledRepayTransfer = remember(existingTransaction) {
        existingTransaction != null &&
            existingTransaction.id == 0L &&
            existingTransaction.type == TransactionType.TRANSFER &&
            existingTransaction.debitAccountId != null &&
            existingTransaction.creditAccountId == null
    }
    if (usableAccounts.isNotEmpty()) {
        val isCreditActive = accounts.firstOrNull { it.id == creditAccountId }?.isActive == true
        val isDebitActive = accounts.firstOrNull { it.id == debitAccountId }?.isActive == true
        if (txType == TransactionType.EXPENSE && (creditAccountId == null || !isCreditActive)) {
            creditAccountId = usableAccounts.firstOrNull()?.id
        } else if (txType == TransactionType.INCOME && (debitAccountId == null || !isDebitActive)) {
            debitAccountId = usableAccounts.firstOrNull()?.id
        } else if (txType == TransactionType.TRANSFER) {
            if (!isPrefilledRepayTransfer && (creditAccountId == null || !isCreditActive)) {
                creditAccountId = usableAccounts.firstOrNull { it.id != debitAccountId }?.id
                    ?: usableAccounts.firstOrNull()?.id
            }
            if ((debitAccountId == null || !isDebitActive) && usableAccounts.size > 1) {
                debitAccountId = usableAccounts.firstOrNull { it.id != creditAccountId }?.id
                    ?: usableAccounts.getOrNull(1)?.id
            }
        }
    }

    // Filter categories by type
    val relevantCategories = remember(categories, txType) {
        val targetType = when (txType) {
            TransactionType.EXPENSE -> CategoryType.EXPENSE
            TransactionType.INCOME -> CategoryType.INCOME
            TransactionType.TRANSFER -> null
        }
        if (targetType != null) {
            categories.filter { it.type == targetType && it.parentId == null && it.isActive }
        } else emptyList()
    }

    val othersCategoryGroup = remember(categories, txType) {
        val targetType = when (txType) {
            TransactionType.EXPENSE -> CategoryType.EXPENSE
            TransactionType.INCOME -> CategoryType.INCOME
            TransactionType.TRANSFER -> null
        }
        if (targetType != null) {
            categories.firstOrNull { it.type == targetType && it.parentId == null && it.nameEn.equals("Others", ignoreCase = true) }
                ?: relevantCategories.firstOrNull()
        } else null
    }

    if (selectedCategoryId == null && txType != TransactionType.TRANSFER) {
        selectedCategoryId = othersCategoryGroup?.id ?: relevantCategories.firstOrNull()?.id
    }

    val subCategoriesForSelectedGroup = remember(categories, selectedCategoryId) {
        if (selectedCategoryId != null) {
            categories.filter { it.parentId == selectedCategoryId && it.isActive }
        } else emptyList()
    }

    if (selectedSubCategoryId == null && subCategoriesForSelectedGroup.isNotEmpty() && txType != TransactionType.TRANSFER) {
        selectedSubCategoryId = subCategoriesForSelectedGroup.firstOrNull { it.nameEn.equals("Others", ignoreCase = true) }?.id
            ?: subCategoriesForSelectedGroup.first().id
    }

    val resolvedChildCat: Category? = remember(categories, selectedCategoryId, selectedSubCategoryId) {
        val sub = if (selectedSubCategoryId != null) categories.firstOrNull { it.id == selectedSubCategoryId } else null
        val cat = if (selectedCategoryId != null) categories.firstOrNull { it.id == selectedCategoryId } else null
        when {
            sub != null -> sub
            cat != null && cat.parentId != null -> cat
            else -> null
        }
    }

    val resolvedParentCat: Category? = remember(categories, selectedCategoryId, resolvedChildCat) {
        if (resolvedChildCat != null && resolvedChildCat.parentId != null) {
            categories.firstOrNull { it.id == resolvedChildCat.parentId }
        } else if (selectedCategoryId != null) {
            categories.firstOrNull { it.id == selectedCategoryId && it.parentId == null }
        } else null
    }

    val selectedCategory = resolvedParentCat ?: (if (selectedCategoryId != null) categories.firstOrNull { it.id == selectedCategoryId } else null)
    val selectedSubCategory = resolvedChildCat

    val selectedCreditAccount = remember(accounts, creditAccountId) {
        accounts.firstOrNull { it.id == creditAccountId }
    }
    val selectedDebitAccount = remember(accounts, debitAccountId) {
        accounts.firstOrNull { it.id == debitAccountId }
    }

    // Base Account Balance Calculations (excluding existing transaction if editing to avoid double-counting)
    val baseAccountBalances = remember(accounts, allTransactions, existingTransaction) {
        val baseTxs = if (existingTransaction != null) {
            allTransactions.filter { it.transaction.id != existingTransaction.id }
        } else {
            allTransactions
        }
        val debitSums = mutableMapOf<Long, Double>()
        val creditSums = mutableMapOf<Long, Double>()
        for (txWithDetails in baseTxs) {
            val tx = txWithDetails.transaction
            tx.debitAccountId?.let { id -> debitSums[id] = (debitSums[id] ?: 0.0) + tx.amount }
            tx.creditAccountId?.let { id -> creditSums[id] = (creditSums[id] ?: 0.0) + tx.amount }
        }
        accounts.associate { acc ->
            val dr = debitSums[acc.id] ?: 0.0
            val cr = creditSums[acc.id] ?: 0.0
            val bal = when (acc.type) {
                AccountType.ASSET, AccountType.EXPENSE -> acc.initialBalance + (dr - cr)
                AccountType.LIABILITY -> -(acc.initialBalance + (cr - dr))
                AccountType.EQUITY, AccountType.INCOME -> acc.initialBalance + (cr - dr)
            }
            acc.id to bal
        }
    }

    val formatAmountInput: (Double) -> String = { amt ->
        if (amt <= 0.0) "" else {
            LanguageHelper.formatAmountNumber(
                value = amt,
                mode = LanguageMode.ENGLISH,
                groupingSeparator = amountFormatConfig.effectiveGroupingSeparator,
                decimalSeparator = amountFormatConfig.effectiveDecimalSeparator,
                groupingStyle = amountFormatConfig.effectiveGroupingStyle,
                decimalPlaces = 2
            )
        }
    }

    val parseAmountInput: (String) -> Double = { text ->
        val clean = text
            .replace(amountFormatConfig.effectiveGroupingSeparator, "")
            .replace(amountFormatConfig.effectiveDecimalSeparator, ".")
            .filter { it.isDigit() || it == '.' }
        clean.toDoubleOrNull() ?: 0.0
    }

    // Live entered amount and signed calculations
    val liveParsedAmount = parseAmountInput(amountText).let { if (it > 0.0) it else amount }
    val isLiveRevertExpense = txType == TransactionType.EXPENSE && selectedSign == "+"
    val isLiveRevertIncome = txType == TransactionType.INCOME && (selectedSign == "−" || selectedSign == "-")
    val liveEffectiveAmount = if (isLiveRevertExpense || isLiveRevertIncome) -liveParsedAmount else liveParsedAmount

    // Live Account Projected Balances
    val creditAccountCurrentBalance = remember(selectedCreditAccount, baseAccountBalances) {
        selectedCreditAccount?.let { baseAccountBalances[it.id] ?: it.initialBalance } ?: 0.0
    }
    val creditAccountProjectedBalance = remember(
        selectedCreditAccount,
        creditAccountCurrentBalance,
        txType,
        liveEffectiveAmount,
        liveParsedAmount
    ) {
        if (selectedCreditAccount != null) {
            when (txType) {
                TransactionType.EXPENSE -> creditAccountCurrentBalance - liveEffectiveAmount
                TransactionType.TRANSFER -> creditAccountCurrentBalance - liveParsedAmount
                TransactionType.INCOME -> creditAccountCurrentBalance
            }
        } else 0.0
    }

    val debitAccountCurrentBalance = remember(selectedDebitAccount, baseAccountBalances) {
        selectedDebitAccount?.let { baseAccountBalances[it.id] ?: it.initialBalance } ?: 0.0
    }
    val debitAccountProjectedBalance = remember(
        selectedDebitAccount,
        debitAccountCurrentBalance,
        txType,
        liveEffectiveAmount,
        liveParsedAmount
    ) {
        if (selectedDebitAccount != null) {
            when (txType) {
                TransactionType.INCOME -> debitAccountCurrentBalance + liveEffectiveAmount
                TransactionType.TRANSFER -> debitAccountCurrentBalance + liveParsedAmount
                TransactionType.EXPENSE -> debitAccountCurrentBalance
            }
        } else 0.0
    }

    // Live Category Spending/Income Total (Current Month)
    val categoryCurrentMonthTotal = remember(
        selectedCategoryId,
        selectedSubCategoryId,
        selectedDateEpochMs,
        allTransactions,
        existingTransaction
    ) {
        val targetCatId = selectedSubCategoryId ?: selectedCategoryId
        if (targetCatId == null) 0.0
        else {
            val cal = Calendar.getInstance().apply { timeInMillis = selectedDateEpochMs }
            val yr = cal.get(Calendar.YEAR)
            val mo = cal.get(Calendar.MONTH) + 1
            val startMs = DateUtils.getStartOfMonth(yr, mo)
            val endMs = DateUtils.getEndOfMonth(yr, mo)
            val baseTxs = if (existingTransaction != null) {
                allTransactions.filter { it.transaction.id != existingTransaction.id }
            } else {
                allTransactions
            }
            baseTxs.filter { txwd ->
                val t = txwd.transaction
                t.dateEpochMs in startMs..endMs &&
                (t.subCategoryId == targetCatId || (t.subCategoryId == null && t.categoryId == targetCatId) || t.categoryId == targetCatId)
            }.sumOf { it.transaction.amount }
        }
    }
    val categoryProjectedTotal = categoryCurrentMonthTotal + liveEffectiveAmount

    // Live Category Budget Limit from Budget Maker / monthly_budgets table
    val categoryBudgetLimit = remember(
        monthlyBudgets,
        selectedDateEpochMs,
        txType,
        selectedCategoryId,
        selectedSubCategoryId,
        selectedCategory,
        selectedSubCategory
    ) {
        if (txType == TransactionType.TRANSFER) return@remember null
        val targetType = if (txType == TransactionType.EXPENSE) "EXPENSE" else "INCOME"
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateEpochMs }
        val yr = cal.get(Calendar.YEAR)
        val mo = cal.get(Calendar.MONTH) + 1

        val subId = selectedSubCategoryId
        val parentId = selectedCategoryId

        // 1. Check if subcategory has a budget in budget maker
        val subMonthBudget = if (subId != null) {
            monthlyBudgets.firstOrNull { it.year == yr && it.month == mo && it.itemType == targetType && it.itemId == subId && it.isEnabled }
                ?: monthlyBudgets.firstOrNull { it.itemType == targetType && it.itemId == subId && it.isEnabled }
        } else null

        // 2. Check if parent category has a budget in budget maker
        val parentMonthBudget = if (parentId != null) {
            monthlyBudgets.firstOrNull { it.year == yr && it.month == mo && it.itemType == targetType && it.itemId == parentId && it.isEnabled }
                ?: monthlyBudgets.firstOrNull { it.itemType == targetType && it.itemId == parentId && it.isEnabled }
        } else null

        when {
            subMonthBudget != null && subMonthBudget.budgetedAmount > 0.0 -> subMonthBudget.budgetedAmount
            parentMonthBudget != null && parentMonthBudget.budgetedAmount > 0.0 && subId == null -> parentMonthBudget.budgetedAmount
            subMonthBudget != null && subMonthBudget.budgetedAmount > 0.0 -> subMonthBudget.budgetedAmount
            parentMonthBudget != null && parentMonthBudget.budgetedAmount > 0.0 -> parentMonthBudget.budgetedAmount
            (selectedSubCategory?.budgetLimit ?: 0.0) > 0.0 -> selectedSubCategory?.budgetLimit
            (selectedCategory?.budgetLimit ?: 0.0) > 0.0 && subId == null -> selectedCategory?.budgetLimit
            (selectedCategory?.budgetLimit ?: 0.0) > 0.0 -> selectedCategory?.budgetLimit
            else -> null
        }
    }

    // Type Colors with theme-aware luminance contrast
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val effectiveIncomeColor = if (isDarkTheme) SolidIncomeDark else SolidIncome
    val effectiveExpenseColor = if (isDarkTheme) SolidExpenseDark else SolidExpense
    val effectiveTransferColor = if (isDarkTheme) SolidTransferDark else SolidTransfer

    val typePrimaryColor = when (txType) {
        TransactionType.EXPENSE -> effectiveExpenseColor
        TransactionType.INCOME -> effectiveIncomeColor
        TransactionType.TRANSFER -> effectiveTransferColor
    }
    val typeContainerColor = when (txType) {
        TransactionType.EXPENSE -> if (isDarkTheme) SolidExpense.copy(alpha = 0.22f) else SolidExpenseContainer
        TransactionType.INCOME -> if (isDarkTheme) SolidIncome.copy(alpha = 0.22f) else SolidIncomeContainer
        TransactionType.TRANSFER -> if (isDarkTheme) SolidTransfer.copy(alpha = 0.22f) else SolidTransferContainer
    }

    fun isTransferFeeTransaction(tx: Transaction): Boolean {
        return tx.type == TransactionType.EXPENSE && (
            tx.payeeOrPayer.endsWith("(Fee)", ignoreCase = true) ||
            tx.payeeOrPayer.equals("Transfer Fee", ignoreCase = true) ||
            tx.note.contains("[TransferTx:") ||
            tx.note.startsWith("Transfer fee for", ignoreCase = true) ||
            (tx.referenceNo.equals("Fee", ignoreCase = true) && tx.debitAccountId == null && tx.note.contains("Transfer fee", ignoreCase = true))
        )
    }

    fun findLatestTransactionForPayee(name: String): Transaction? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        return allTransactions
            .asSequence()
            .map { it.transaction }
            .filter { !isTransferFeeTransaction(it) }
            .firstOrNull { it.payeeOrPayer.trim().equals(trimmed, ignoreCase = true) }
            ?: allTransactions
                .asSequence()
                .map { it.transaction }
                .firstOrNull { it.payeeOrPayer.trim().equals(trimmed, ignoreCase = true) }
    }

    // Unified function to apply smart autofill from a matched previous transaction respecting user preferences
    fun applyAutofillFromTransaction(matchedTx: Transaction) {
        // Always switch transaction type to the matched transaction's type
        txType = matchedTx.type

        if (matchedTx.type != TransactionType.TRANSFER) {
            // Revert transfer fee state if switching from transfer to expense/income
            hasTransferFee = false
            transferFeeAmount = 0.0
            transferFeeAmountText = ""
            transferFeeTextFieldValue = TextFieldValue("")
            transferFeeAccountId = null
            transferFeeCategoryId = null
            transferFeeSubCategoryId = null

            if (autofillConfig.autofillCategory) {
                val targetCatId = matchedTx.subCategoryId ?: matchedTx.categoryId
                val targetCat = categories.firstOrNull { it.id == targetCatId }
                if (targetCat != null && targetCat.parentId != null) {
                    selectedCategoryId = targetCat.parentId
                    selectedSubCategoryId = targetCat.id
                } else {
                    selectedCategoryId = matchedTx.categoryId
                    selectedSubCategoryId = matchedTx.subCategoryId
                }
            }
        } else {
            // Matched a TRANSFER
            selectedCategoryId = null
            selectedSubCategoryId = null

            // Find previous linked transfer fee transactions or recorded fee preferences for this transfer payee
            val targetPayee = matchedTx.payeeOrPayer.trim()

            // Direct linked fee for this specific matchedTx (the previous entry)
            val directLinkedFee = com.example.util.TransactionLinkHelper.findLinkedFeeTransaction(matchedTx, allTransactions)?.transaction
                ?: if (targetPayee.isNotBlank()) {
                    allTransactions.mapNotNull { it.transaction }.firstOrNull { t ->
                        isTransferFeeTransaction(t) && Math.abs(t.dateEpochMs - matchedTx.dateEpochMs) <= 180000L && (
                            t.payeeOrPayer.equals("$targetPayee (Fee)", ignoreCase = true) ||
                            t.payeeOrPayer.startsWith("$targetPayee (Fee", ignoreCase = true) ||
                            t.note.contains("Transfer fee for $targetPayee", ignoreCase = true) ||
                            t.note.contains(targetPayee, ignoreCase = true)
                        )
                    }
                } else null

            // Transfer fee should ONLY be auto-on if the previous entry actually has a fee
            if (directLinkedFee != null) {
                hasTransferFee = true

                val rememberedCatId = if (targetPayee.isNotBlank()) transferFeePrefs.getFeeCategoryForPayee(targetPayee) else null
                val rememberedSubCatId = if (targetPayee.isNotBlank()) transferFeePrefs.getFeeSubCategoryForPayee(targetPayee) else null

                val rawFeeCatId = directLinkedFee.categoryId ?: rememberedCatId
                val rawFeeSubCatId = directLinkedFee.subCategoryId ?: rememberedSubCatId

                if (rawFeeCatId != null) {
                    val catObj = categories.firstOrNull { it.id == rawFeeCatId }
                    if (catObj != null && catObj.parentId != null) {
                        transferFeeCategoryId = catObj.parentId
                        transferFeeSubCategoryId = catObj.id
                    } else {
                        transferFeeCategoryId = rawFeeCatId
                        transferFeeSubCategoryId = rawFeeSubCatId
                    }
                }

                // Default Fee Account to creditAccountId of fee or matchedTx
                transferFeeAccountId = directLinkedFee.creditAccountId ?: matchedTx.creditAccountId

                val feeAmt = Math.abs(directLinkedFee.amount)
                if (feeAmt > 0.0) {
                    transferFeeAmount = feeAmt
                    val formatted = LanguageHelper.formatAmountNumber(
                        value = feeAmt,
                        mode = LanguageMode.ENGLISH,
                        groupingSeparator = amountFormatConfig.effectiveGroupingSeparator,
                        decimalSeparator = amountFormatConfig.effectiveDecimalSeparator,
                        groupingStyle = amountFormatConfig.effectiveGroupingStyle,
                        decimalPlaces = 2
                    )
                    transferFeeAmountText = formatted
                    transferFeeTextFieldValue = TextFieldValue(
                        text = formatted,
                        selection = TextRange(0, formatted.length)
                    )
                } else {
                    transferFeeAmount = 0.0
                    transferFeeAmountText = ""
                    transferFeeTextFieldValue = TextFieldValue("")
                }
            } else {
                // Previous entry did NOT have a fee -> keep transfer fee OFF
                hasTransferFee = false
                transferFeeAmount = 0.0
                transferFeeAmountText = ""
                transferFeeTextFieldValue = TextFieldValue("")

                // Still prefill category and account in background so if the user manually toggles fee ON,
                // the preferred category is ready without forcing the switch to be active.
                val rememberedCatId = if (targetPayee.isNotBlank()) transferFeePrefs.getFeeCategoryForPayee(targetPayee) else null
                val rememberedSubCatId = if (targetPayee.isNotBlank()) transferFeePrefs.getFeeSubCategoryForPayee(targetPayee) else null
                if (rememberedCatId != null) {
                    val catObj = categories.firstOrNull { it.id == rememberedCatId }
                    if (catObj != null && catObj.parentId != null) {
                        transferFeeCategoryId = catObj.parentId
                        transferFeeSubCategoryId = catObj.id
                    } else {
                        transferFeeCategoryId = rememberedCatId
                        transferFeeSubCategoryId = rememberedSubCatId
                    }
                }
                if (transferFeeAccountId == null) {
                    transferFeeAccountId = matchedTx.creditAccountId
                }
            }
        }

        if (autofillConfig.autofillAccount) {
            when (matchedTx.type) {
                TransactionType.EXPENSE -> {
                    creditAccountId = matchedTx.creditAccountId
                    debitAccountId = null
                }
                TransactionType.INCOME -> {
                    debitAccountId = matchedTx.debitAccountId
                    creditAccountId = null
                }
                TransactionType.TRANSFER -> {
                    creditAccountId = matchedTx.creditAccountId
                    debitAccountId = matchedTx.debitAccountId
                }
            }
        }

        if (autofillConfig.autofillAmount && Math.abs(matchedTx.amount) > 0) {
            val absAmt = Math.abs(matchedTx.amount)
            amount = absAmt
            val formatted = formatAmountInput(absAmt)
            amountText = formatted
            amountTextFieldValue = TextFieldValue(
                text = formatted,
                selection = TextRange(0, formatted.length)
            )
            selectedSign = when (matchedTx.type) {
                TransactionType.EXPENSE -> if (matchedTx.amount < 0.0) "+" else "−"
                TransactionType.INCOME -> if (matchedTx.amount < 0.0) "−" else "+"
                TransactionType.TRANSFER -> "⇄"
            }
        }

        if (autofillConfig.autofillNotes && matchedTx.note.isNotBlank()) {
            note = matchedTx.note
        }

        if (autofillConfig.autofillLabel && matchedTx.referenceNo.isNotBlank()) {
            labelTag = matchedTx.referenceNo
        }
    }

    // Function to apply autofill when a payee suggestion is tapped
    fun onSelectPayeeSuggestion(suggestedPayee: String) {
        payee = suggestedPayee
        showNameDropdown = false
        val latestMatch = findLatestTransactionForPayee(suggestedPayee)

        if (latestMatch != null) {
            applyAutofillFromTransaction(latestMatch)
        }
        syncAutoMatchedLabelsForName(suggestedPayee)

        coroutineScope.launch {
            kotlinx.coroutines.delay(60)
            try {
                focusManager.clearFocus()
                keyboardController?.hide()
                amountFocusRequester.requestFocus()
            } catch (_: Exception) {
                focusManager.clearFocus()
            }
        }
    }

    fun executeSave(isPlusOne: Boolean = false) {
        val parsedAmt = parseAmountInput(amountText).let { if (it > 0.0) it else amount }
        val absAmt = if (isSplitActive && splitItems.isNotEmpty()) splitItems.sumOf { it.amount } else Math.abs(parsedAmt)
        if (absAmt <= 0.0) {
            Toast.makeText(
                context,
                if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে টাকার পরিমাণ দিন" else "Please enter an amount",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Mandatory Account and Category Validation (when not split)
        if (!isSplitActive || splitItems.isEmpty()) {
            when (txType) {
                TransactionType.EXPENSE -> {
                    if (creditAccountId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে একটি অ্যাকাউন্ট নির্বাচন করুন" else "Please select an account",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                    if (selectedCategoryId == null && selectedSubCategoryId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে একটি ক্যাটাগরি নির্বাচন করুন" else "Please select a category",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                }
                TransactionType.INCOME -> {
                    if (debitAccountId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে একটি অ্যাকাউন্ট নির্বাচন করুন" else "Please select an account",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                    if (selectedCategoryId == null && selectedSubCategoryId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে একটি ক্যাটাগরি নির্বাচন করুন" else "Please select a category",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                }
                TransactionType.TRANSFER -> {
                    if (creditAccountId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে উৎস অ্যাকাউন্ট নির্বাচন করুন" else "Please select source (From) account",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                    if (debitAccountId == null) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "অনুগ্রহ করে গন্তব্য অ্যাকাউন্ট নির্বাচন করুন" else "Please select destination (To) account",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                    if (creditAccountId == debitAccountId) {
                        Toast.makeText(
                            context,
                            if (languageMode == LanguageMode.BANGLA) "উৎস ও গন্তব্য অ্যাকাউন্ট ভিন্ন হতে হবে" else "Source and destination accounts must be different",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                }
            }
        } else {
            // For split transactions, ensure at least 2 lines and all amounts > 0
            if (splitItems.size < 2 || splitItems.any { it.amount <= 0.0 }) {
                Toast.makeText(
                    context,
                    if (languageMode == LanguageMode.BANGLA) "সকল স্প্লিট আইটেমে পরিমাণ দিন" else "Please enter amounts for all split items",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        val isRevertExpense = txType == TransactionType.EXPENSE && selectedSign == "+"
        val isRevertIncome = txType == TransactionType.INCOME && (selectedSign == "−" || selectedSign == "-")
        val finalAmount = if (isRevertExpense || isRevertIncome) -absAmt else absAmt

        val finalCategoryId = if (txType != TransactionType.TRANSFER) {
            resolvedParentCat?.id ?: resolvedChildCat?.parentId ?: selectedCategoryId
        } else null

        val finalSubCategoryId = if (txType != TransactionType.TRANSFER) {
            resolvedChildCat?.id ?: selectedSubCategoryId
        } else null

        val finalPayee = if (payee.isNotBlank()) {
            payee.trim()
        } else {
            when (txConfig.unnamedPayeeMode) {
                UnnamedPayeeMode.DEFAULT_OTHERS -> if (languageMode == LanguageMode.BANGLA) "অন্যান্য" else "Others"
                UnnamedPayeeMode.CATEGORY_NAME -> {
                    val cat = categories.firstOrNull { it.id == (finalSubCategoryId ?: finalCategoryId) }
                    cat?.localizedName(languageMode) ?: (if (languageMode == LanguageMode.BANGLA) "অন্যান্য" else "Others")
                }
                UnnamedPayeeMode.ACCOUNT_NAME -> {
                    val acc = accounts.firstOrNull { it.id == (creditAccountId ?: debitAccountId) }
                    acc?.localizedName(languageMode) ?: (if (languageMode == LanguageMode.BANGLA) "অন্যান্য" else "Others")
                }
                UnnamedPayeeMode.CUSTOM_NAME -> txConfig.customDefaultPayee.ifBlank {
                    if (languageMode == LanguageMode.BANGLA) "অন্যান্য" else "Others"
                }
            }
        }

        val tx = Transaction(
            id = existingTransaction?.id ?: 0L,
            type = txType,
            amount = finalAmount,
            dateEpochMs = selectedDateEpochMs,
            note = note.trim(),
            referenceNo = labelTag.trim(),
            payeeOrPayer = finalPayee,
            attachmentUri = attachmentUri.trim(),
            status = status,
            debitAccountId = when (txType) {
                TransactionType.EXPENSE -> null
                TransactionType.INCOME -> debitAccountId
                TransactionType.TRANSFER -> debitAccountId
            },
            creditAccountId = when (txType) {
                TransactionType.EXPENSE -> creditAccountId
                TransactionType.INCOME -> null
                TransactionType.TRANSFER -> creditAccountId
            },
            categoryId = finalCategoryId,
            subCategoryId = finalSubCategoryId,
            termType = termType
        )

        // If split transaction is active, save via split handler
        if (isSplitActive && splitItems.size >= 2 && onSaveSplit != null) {
            val oldTxs = if (existingSplitSiblings.isNotEmpty()) {
                existingSplitSiblings.map { it.transaction }
            } else if (existingTransaction != null) {
                listOf(existingTransaction)
            } else {
                emptyList()
            }
            onSaveSplit(splitGroupId, tx, splitItems.toList(), oldTxs)
            if (!isPlusOne) {
                onDismiss()
                return
            }
        } else {
            // If user reverted a split transaction back to single, delete old siblings
            if (existingSplitSiblings.isNotEmpty()) {
                val siblingsToDelete = existingSplitSiblings.map { it.transaction }.filter { it.id != (existingTransaction?.id ?: 0L) }
                siblingsToDelete.forEach { onDelete?.invoke(it) }
            }
            onSave(tx)

            // If transfer with fee, create or update fee transaction as well
            if (txType == TransactionType.TRANSFER && hasTransferFee && transferFeeAmount > 0) {
                val feeAccId = transferFeeAccountId ?: creditAccountId
                val feeTx = Transaction(
                    id = existingFeeTx?.id ?: 0L,
                    type = TransactionType.EXPENSE,
                    amount = transferFeeAmount,
                    dateEpochMs = selectedDateEpochMs,
                    note = "Transfer fee for ${payee.ifBlank { "Transfer" }}",
                    referenceNo = if (labelTag.isNotBlank()) "$labelTag, Fee" else "Fee",
                    payeeOrPayer = if (payee.isNotBlank()) "$payee (Fee)" else "Transfer Fee",
                    attachmentUri = "",
                    status = status,
                    debitAccountId = null,
                    creditAccountId = feeAccId,
                    categoryId = transferFeeCategoryId,
                    subCategoryId = transferFeeSubCategoryId
                )
                onSave(feeTx)

                // Save remembered category in preferences
                if (transferFeeCategoryId != null) {
                    transferFeePrefs.setFeeCategoryForPayee(
                        payee,
                        transferFeeCategoryId!!,
                        transferFeeSubCategoryId
                    )
                }
            } else if (existingFeeTx != null && (!hasTransferFee || transferFeeAmount <= 0.0)) {
                onDelete?.invoke(existingFeeTx)
            }
        }

        if (isPlusOne) {
            // Clear or keep Amount
            if (txConfig.plusOneClearAmount) {
                amount = 0.0
                amountText = ""
                amountTextFieldValue = TextFieldValue("")
            }
            // Clear or keep Payee
            if (txConfig.plusOneClearPayee) {
                payee = ""
                showNameDropdown = false
            }
            // Clear or keep Note / auto-increment
            if (txConfig.plusOneClearNote) {
                note = ""
            } else if (txConfig.plusOneAutoIncrementNote && note.isNotBlank()) {
                val match = Regex("(.*?) #?(\\d+)$").find(note.trim())
                if (match != null) {
                    val prefix = match.groupValues[1]
                    val nextNum = (match.groupValues[2].toIntOrNull() ?: 1) + 1
                    note = "$prefix #$nextNum"
                } else {
                    note = "${note.trim()} #2"
                }
            }
            // Clear or keep Attachment
            if (txConfig.plusOneClearAttachment) {
                attachmentUri = ""
            }
            // Clear or keep Category
            if (!txConfig.plusOneKeepCategory && txType != TransactionType.TRANSFER) {
                selectedCategoryId = if (txType == TransactionType.EXPENSE) txConfig.defaultExpenseCategoryId else txConfig.defaultIncomeCategoryId
                selectedSubCategoryId = null
            }
            // Clear or keep Account
            if (!txConfig.plusOneKeepAccount) {
                creditAccountId = if (txType == TransactionType.EXPENSE) txConfig.defaultAccountId ?: usableAccounts.firstOrNull()?.id else null
                debitAccountId = if (txType == TransactionType.INCOME) txConfig.defaultAccountId ?: usableAccounts.firstOrNull()?.id else (usableAccounts.getOrNull(1)?.id ?: usableAccounts.firstOrNull()?.id)
            } else if (!txConfig.plusOneKeepTransferAccount && txType == TransactionType.TRANSFER) {
                debitAccountId = usableAccounts.getOrNull(1)?.id ?: usableAccounts.firstOrNull()?.id
            }
            // Clear or keep Date / Time
            if (!txConfig.plusOneKeepDate) {
                selectedDateEpochMs = System.currentTimeMillis()
            } else if (!txConfig.plusOneKeepTime) {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateEpochMs
                    val nowCal = Calendar.getInstance()
                    set(Calendar.HOUR_OF_DAY, nowCal.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, nowCal.get(Calendar.MINUTE))
                }
                selectedDateEpochMs = cal.timeInMillis
            }
            // Clear or keep Labels
            if (!txConfig.plusOneKeepLabels) {
                labelTag = ""
            }
            autoMatchedLabelKeys = emptySet()
            dismissedAutoLabelKeys = emptySet()
            // Reset fee and status
            hasTransferFee = false
            transferFeeAmount = 0.0
            transferFeeAmountText = ""
            status = TransactionStatus.NONE
            isSplitActive = false
            splitItems.clear()

            // Toast feedback
            if (txConfig.plusOneShowConfirmationToast) {
                Toast.makeText(
                    context,
                    if (languageMode == LanguageMode.BANGLA) "লেনদেন সংরক্ষণ (+১) সম্পন্ন হয়েছে" else "Transaction saved (+1)",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Keyboard / focus handling
            try {
                if (txConfig.autoFocusAmount) {
                    amountFocusRequester.requestFocus()
                } else if (txConfig.showKeyboardImmediately) {
                    nameFocusRequester.requestFocus()
                }
                keyboardController?.show()
            } catch (_: Exception) {}
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val view = LocalView.current
        val density = LocalDensity.current
        var keyboardHeightPx by remember { mutableIntStateOf(0) }
        var isKeyboardPhysicallyVisible by remember { mutableStateOf(false) }

        DisposableEffect(view) {
            val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                ?: (view.context as? android.app.Dialog)?.window
                ?: (view.context as? android.app.Activity)?.window

            // SOFT_INPUT_ADJUST_RESIZE allows the window manager and compose insets to natively size and push content above keyboard
            window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

            fun updateKeyboardState() {
                val insets = ViewCompat.getRootWindowInsets(view)
                val imeBottom = insets?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0
                val navBottom = insets?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0
                val imeVisible = insets?.isVisible(WindowInsetsCompat.Type.ime()) == true

                val rect = Rect()
                view.getWindowVisibleDisplayFrame(rect)
                val loc = IntArray(2)
                view.getLocationOnScreen(loc)
                val viewBottomOnScreen = loc[1] + view.height
                val keypadFromFrame = (viewBottomOnScreen - rect.bottom).coerceAtLeast(0)

                val effectiveHeight = maxOf(imeBottom, keypadFromFrame)
                val threshold = maxOf(navBottom + with(density) { 30.dp.roundToPx() }, with(density) { 80.dp.roundToPx() })
                val visible = effectiveHeight > threshold || imeVisible

                if (visible) {
                    keyboardHeightPx = effectiveHeight
                    isKeyboardPhysicallyVisible = true
                } else {
                    keyboardHeightPx = 0
                    isKeyboardPhysicallyVisible = false
                }
            }

            val layoutListener = ViewTreeObserver.OnGlobalLayoutListener {
                updateKeyboardState()
            }
            view.viewTreeObserver.addOnGlobalLayoutListener(layoutListener)

            val insetsListener = androidx.core.view.OnApplyWindowInsetsListener { _, insets ->
                val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
                if (imeVisible || imeBottom > 0) {
                    keyboardHeightPx = imeBottom
                    isKeyboardPhysicallyVisible = true
                }
                insets
            }
            ViewCompat.setOnApplyWindowInsetsListener(view, insetsListener)

            val animationCallback = object : androidx.core.view.WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_STOP) {
                override fun onProgress(
                    insets: androidx.core.view.WindowInsetsCompat,
                    runningAnimations: MutableList<androidx.core.view.WindowInsetsAnimationCompat>
                ): androidx.core.view.WindowInsetsCompat {
                    val imeHeight = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime()).bottom
                    val isImeAnimationRunning = runningAnimations.any {
                        (it.typeMask and androidx.core.view.WindowInsetsCompat.Type.ime()) != 0
                    }
                    if (isImeAnimationRunning || imeHeight > 0) {
                        keyboardHeightPx = imeHeight
                        isKeyboardPhysicallyVisible = imeHeight > 0
                    }
                    return insets
                }

                override fun onEnd(animation: androidx.core.view.WindowInsetsAnimationCompat) {
                    super.onEnd(animation)
                    updateKeyboardState()
                }
            }
            ViewCompat.setWindowInsetsAnimationCallback(view, animationCallback)

            onDispose {
                view.viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
                ViewCompat.setWindowInsetsAnimationCallback(view, null)
                ViewCompat.setOnApplyWindowInsetsListener(view, null)
            }
        }

        val imeBottomFromCompose = WindowInsets.ime.getBottom(density)
        val navBottomFromCompose = WindowInsets.navigationBars.getBottom(density)
        val effectiveKeyboardHeightPx = maxOf(imeBottomFromCompose, keyboardHeightPx)
        val isKeyboardOnScreen = effectiveKeyboardHeightPx > with(density) { 60.dp.roundToPx() } || isKeyboardPhysicallyVisible

        val targetKeyboardOffsetDp = if (isKeyboardOnScreen) {
            with(density) { maxOf(effectiveKeyboardHeightPx, imeBottomFromCompose).toDp() }
        } else {
            with(density) { navBottomFromCompose.toDp() }
        }

        val animatedKeyboardOffset by animateDpAsState(
            targetValue = targetKeyboardOffsetDp,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "animatedKeyboardOffset"
        )

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("add_transaction_dialog"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = animatedKeyboardOffset)
            ) {
                // Top App Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (existingTransaction == null) {
                                    LanguageHelper.getString("add", languageMode).ifEmpty { "Add" }
                                } else {
                                    LanguageHelper.getString("edit", languageMode).ifEmpty { "Edit" }
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Autofill Settings Shortcut Icon
                            IconButton(
                                onClick = { showAutofillSettingsDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Autofill Settings",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // "+1" button: saves current entry and clears/keeps parameters according to transaction setup rules
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { executeSave(true) }
                                    .testTag("btn_plus_one_transaction"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                shape = CircleShape
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+1",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Top Bar Save Icon Button
                            IconButton(
                                onClick = { executeSave() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("btn_top_save_transaction")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save Transaction",
                                    tint = typePrimaryColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            if (existingTransaction != null && onDelete != null) {
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { showDeleteConfirmDialog = true }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Body: Scrollable content layered beneath the floating action bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Main Form Content Scrollable (extends through the entire available height)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                focusManager.clearFocus()
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                    // 1. Title / Payee Name Field with Dropdown Suggestions & Partial Matching
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = payee,
                            onValueChange = {
                                payee = it
                                showNameDropdown = it.isNotBlank()
                                if (existingTransaction == null && it.isNotBlank()) {
                                    val exactMatch = findLatestTransactionForPayee(it)
                                    if (exactMatch != null) {
                                        applyAutofillFromTransaction(exactMatch)
                                    }
                                }
                                syncAutoMatchedLabelsForName(it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(nameFocusRequester)
                                .onFocusChanged { focusState ->
                                    isNameFocused = focusState.isFocused
                                    if (!focusState.isFocused) {
                                        showNameDropdown = false
                                    }
                                }
                                .testTag("tx_payee_input"),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    showNameDropdown = false
                                    try {
                                        focusManager.clearFocus()
                                        amountFocusRequester.requestFocus()
                                        showCalculator = true
                                    } catch (_: Exception) {
                                        showCalculator = true
                                    }
                                },
                                onDone = {
                                    showNameDropdown = false
                                    try {
                                        focusManager.clearFocus()
                                        amountFocusRequester.requestFocus()
                                        showCalculator = true
                                    } catch (_: Exception) {
                                        showCalculator = true
                                    }
                                }
                            ),
                            placeholder = {
                                Text(
                                    text = LanguageHelper.getString("payee_payer", languageMode).ifEmpty { "Name / Payee" },
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (payee.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                payee = ""
                                                showNameDropdown = false
                                                syncAutoMatchedLabelsForName("")
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Clear",
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    IconButton(onClick = { showAttachmentSourceSheet = true }) {
                                        Icon(
                                            Icons.Default.AttachFile,
                                            contentDescription = "Attach File/Image",
                                            tint = if (attachmentUri.isNotBlank()) SolidPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Inline Dropdown Suggestions: Shown while focused & typing
                        if (isNameFocused && showNameDropdown && payee.isNotBlank() && payeeSuggestions.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 6.dp,
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    payeeSuggestions.take(5).forEach { suggestion ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    payee = suggestion
                                                    showNameDropdown = false
                                                    onSelectPayeeSuggestion(suggestion)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = suggestion,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.NorthWest,
                                                contentDescription = "Autofill",
                                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Attachment Preview Bar if present
                    if (attachmentUri.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = null,
                                        tint = SolidPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = LanguageHelper.getString("attachment", languageMode) + ": " + attachmentUri.substringAfterLast('/'),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { attachmentUri = "" },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick Date Chips (Today, Yesterday, 2 Days Ago, Tomorrow)
                    if (txConfig.enableQuickDatePicker) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val oneDayMs = 24 * 60 * 60 * 1000L
                            val now = System.currentTimeMillis()
                            val dateChips = listOf(
                                0L to (if (languageMode == LanguageMode.BANGLA) "আজ" else "Today"),
                                -1L to (if (languageMode == LanguageMode.BANGLA) "গতকাল" else "Yesterday"),
                                -2L to (if (languageMode == LanguageMode.BANGLA) "২ দিন আগে" else "2 Days Ago")
                            )

                            dateChips.forEach { (offsetDays, label) ->
                                val targetCal = Calendar.getInstance().apply {
                                    timeInMillis = now
                                    add(Calendar.DAY_OF_YEAR, offsetDays.toInt())
                                    if (offsetDays == -1L || offsetDays == -2L) {
                                        set(Calendar.HOUR_OF_DAY, 21)
                                        set(Calendar.MINUTE, 30)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                }
                                val targetTime = targetCal.timeInMillis
                                val isSelected = DateUtils.isSameDay(selectedDateEpochMs, targetTime)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) SolidPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSelected) BorderStroke(1.dp, SolidPrimary) else null,
                                    modifier = Modifier
                                        .clickable {
                                            selectedDateEpochMs = targetTime
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) SolidPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // 2. Date, Time & Schedule Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Selectable Date Field
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showDatePicker = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = "Date",
                                        tint = SolidPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = DateUtils.formatDateFull(selectedDateEpochMs, languageMode),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Selectable Time Field
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showTimePickerModal = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = "Select Time",
                                        tint = SolidPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = DateUtils.formatTime(selectedDateEpochMs, languageMode),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "|  ${LanguageHelper.getString("schedule", languageMode)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SolidPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = SolidPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 3. Amount Container Card with +/- sign toggle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, typePrimaryColor.copy(alpha = if (isDarkTheme) 0.5f else 0.4f), RoundedCornerShape(16.dp)),
                        color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else typeContainerColor.copy(alpha = 0.35f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left Amount Indicator: Transfer Icon with Both Accounts for Transfer, or Dual Sign Selector Pill [ − ] [ + ] for Expense/Income
                                if (txType == TransactionType.TRANSFER) {
                                    val fromAcc = selectedCreditAccount
                                    val fromParent = if (fromAcc?.parentId != null) accounts.firstOrNull { it.id == fromAcc.parentId } else null
                                    val toAcc = selectedDebitAccount
                                    val toParent = if (toAcc?.parentId != null) accounts.firstOrNull { it.id == toAcc.parentId } else null

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                        border = BorderStroke(1.dp, typePrimaryColor.copy(alpha = if (isDarkTheme) 0.5f else 0.4f)),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .height(34.dp)
                                            .testTag("tx_transfer_indicator")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            IconHelper.AccountBadge(
                                                account = fromAcc,
                                                parentAccount = fromParent,
                                                size = 24.dp,
                                                iconSize = 15.dp,
                                                fallbackColor = SolidExpense,
                                                languageMode = languageMode
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Transfer",
                                                tint = typePrimaryColor,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            IconHelper.AccountBadge(
                                                account = toAcc,
                                                parentAccount = toParent,
                                                size = 24.dp,
                                                iconSize = 15.dp,
                                                fallbackColor = SolidIncome,
                                                languageMode = languageMode
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        shadowElevation = 1.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(2.5.dp)
                                                .clickable {
                                                    selectedSign = if (selectedSign == "+" || selectedSign == "⇄") "−" else "+"
                                                }
                                                .testTag("tx_sign_toggle_btn"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Minus Button (Default for Expense, Revert/Decrease for Income)
                                            val isMinusSelected = selectedSign == "−" || selectedSign == "-"
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isMinusSelected) effectiveExpenseColor else Color.Transparent,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        selectedSign = "−"
                                                    }
                                                    .testTag("tx_sign_minus_btn")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "−",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isMinusSelected) Color.White else effectiveExpenseColor
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(3.dp))

                                            // Plus Button (Default for Income, Revert/Decrease for Expense)
                                            val isPlusSelected = selectedSign == "+"
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isPlusSelected) effectiveIncomeColor else Color.Transparent,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        selectedSign = "+"
                                                    }
                                                    .testTag("tx_sign_plus_btn")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "+",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isPlusSelected) Color.White else effectiveIncomeColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Direct Numeric Amount Input
                                BasicTextField(
                                    value = amountTextFieldValue,
                                    onValueChange = { newVal ->
                                        val clean = newVal.text.filter {
                                            it.isDigit() || it == '.' || it.toString() == amountFormatConfig.effectiveGroupingSeparator || it.toString() == amountFormatConfig.effectiveDecimalSeparator
                                        }
                                        if (clean.length <= 16) {
                                            val selection = if (clean.length != newVal.text.length) {
                                                TextRange(clean.length)
                                            } else {
                                                newVal.selection
                                            }
                                            amountTextFieldValue = newVal.copy(text = clean, selection = selection)
                                            amountText = clean
                                            amount = parseAmountInput(clean)
                                        }
                                    },
                                    textStyle = TextStyle(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            selectedSign == "+" -> effectiveIncomeColor
                                            selectedSign == "−" || selectedSign == "-" -> effectiveExpenseColor
                                            else -> typePrimaryColor
                                        }
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            val parsed = parseAmountInput(amountText)
                                            if (parsed > 0.0) {
                                                amount = parsed
                                                val formatted = formatAmountInput(parsed)
                                                amountText = formatted
                                                amountTextFieldValue = TextFieldValue(formatted, selection = TextRange(0, formatted.length))
                                            }
                                        }
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(amountFocusRequester)
                                        .testTag("tx_amount_input")
                                        .onFocusChanged { focusState ->
                                            if (focusState.isFocused && amountTextFieldValue.text.isNotEmpty()) {
                                                amountTextFieldValue = amountTextFieldValue.copy(
                                                    selection = TextRange(0, amountTextFieldValue.text.length)
                                                )
                                            }
                                        }
                                        .pointerInput(amountTextFieldValue.text) {
                                            detectTapGestures {
                                                if (amountTextFieldValue.text.isNotEmpty()) {
                                                    amountTextFieldValue = amountTextFieldValue.copy(
                                                        selection = TextRange(0, amountTextFieldValue.text.length)
                                                    )
                                                }
                                            }
                                        },
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (amountTextFieldValue.text.isEmpty()) {
                                                Text(
                                                    text = "0",
                                                    fontSize = 26.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = (when {
                                                        selectedSign == "+" -> effectiveIncomeColor
                                                        selectedSign == "−" || selectedSign == "-" -> effectiveExpenseColor
                                                        else -> typePrimaryColor
                                                    }).copy(alpha = if (isDarkTheme) 0.5f else 0.35f)
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )

                                // Calculator Icon Button
                                IconButton(
                                    onClick = { showCalculator = true },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Calculate,
                                        contentDescription = "Calculator",
                                        tint = typePrimaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Currency Badge Pill
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = typePrimaryColor.copy(alpha = if (isDarkTheme) 0.22f else 0.15f)
                                ) {
                                    Text(
                                        text = LanguageHelper.activeCurrencyConfig.activeCode.ifBlank { "BDT" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = typePrimaryColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Sub-indicator info if sign is in Revert mode
                            val isRevertExpense = txType == TransactionType.EXPENSE && selectedSign == "+"
                            val isRevertIncome = txType == TransactionType.INCOME && (selectedSign == "−" || selectedSign == "-")
                            if (isRevertExpense || isRevertIncome) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isRevertExpense) SolidIncome.copy(alpha = 0.15f) else SolidExpense.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = if (isRevertExpense) {
                                                "↩ ${LanguageHelper.getString("revert_expense_hint", languageMode)}"
                                            } else {
                                                "↩ ${LanguageHelper.getString("revert_income_hint", languageMode)}"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isRevertExpense) SolidIncome else SolidExpense,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Amount Presets (+10, +50, +100, +500, +1000)
                    if (txConfig.enableQuickAmountPresets) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(10, 50, 100, 500, 1000).forEach { preset ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            val current = parseAmountInput(amountText)
                                            val newAmount = current + preset
                                            amount = newAmount
                                            amountText = formatAmountInput(newAmount)
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 3.5.dp)
                                    ) {
                                        Text(
                                            text = "+$preset",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Selector Rows (Category, Account, Transfer Fee, Split, Status, Label)
                    val isDoubleLine = displayFormatConfig.itemDisplayFormat == ItemDisplayFormat.TWO_LINES

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Row A: Category (For Expense & Income)
                            if (txType != TransactionType.TRANSFER) {
                                val catGroupName = (resolvedParentCat ?: if (resolvedChildCat?.parentId != null) categories.firstOrNull { it.id == resolvedChildCat.parentId } else null)?.localizedName(languageMode)
                                val subCatName = resolvedChildCat?.localizedName(languageMode) ?: catGroupName

                                val (catTitle, catSub) = when {
                                    isSplitActive && splitItems.isNotEmpty() -> {
                                        val title = if (languageMode == LanguageMode.BANGLA) "বিভাজন (${splitItems.size}টি ক্যাটাগরি)" else "Split (${splitItems.size} categories)"
                                        val sub = if (languageMode == LanguageMode.BANGLA) "ট্যাপ করে স্প্লিট বিবরণ দেখুন বা পরিবর্তন করুন" else "Tap to view or edit split allocations"
                                        Pair(title, sub)
                                    }
                                    catGroupName == null && subCatName == null -> Pair(LanguageHelper.getString("select_category", languageMode), null)
                                    catGroupName != null && subCatName != null -> {
                                        if (isDoubleLine) {
                                            Pair(catGroupName, subCatName)
                                        } else {
                                            if (catGroupName.equals(subCatName, ignoreCase = true)) {
                                                Pair(catGroupName, null)
                                            } else {
                                                Pair("$catGroupName > $subCatName", null)
                                            }
                                        }
                                    }
                                    catGroupName != null -> {
                                        if (isDoubleLine) Pair(catGroupName, catGroupName)
                                        else Pair(catGroupName, null)
                                    }
                                    subCatName != null -> {
                                        if (isDoubleLine) Pair(subCatName, subCatName)
                                        else Pair(subCatName, null)
                                    }
                                    else -> Pair(LanguageHelper.getString("select_category", languageMode), null)
                                }

                                OptionRowItem(
                                    icon = {
                                        IconHelper.AppIcon(
                                            iconName = if (isSplitActive) "CallSplit" else (selectedCategory?.iconName ?: "MoreHoriz"),
                                            contentDescription = "Category",
                                            tint = typePrimaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    title = catTitle,
                                    subTitle = catSub,
                                    isTwoLine = isSplitActive || (isDoubleLine && catSub != null),
                                    livePreview = if (!isSplitActive && (selectedCategory != null || selectedSubCategory != null)) {
                                        {
                                            LiveImpactPill(
                                                currentAmount = categoryCurrentMonthTotal,
                                                projectedAmount = categoryProjectedTotal,
                                                delta = liveEffectiveAmount,
                                                languageMode = languageMode,
                                                tintColor = typePrimaryColor,
                                                prefix = if (languageMode == LanguageMode.BANGLA) "মাসিক" else "Month",
                                                hasActiveInput = liveParsedAmount > 0.0,
                                                budgetLimit = categoryBudgetLimit
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        if (isSplitActive) {
                                            showSplitDialog = true
                                        } else {
                                            showCategoryPickerModal = true
                                        }
                                    }
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }

                            // Row B: Account Selection
                            if (txType != TransactionType.TRANSFER) {
                                val activeAcc = if (txType == TransactionType.EXPENSE) selectedCreditAccount else selectedDebitAccount
                                val parentAcc = if (activeAcc?.parentId != null) accounts.firstOrNull { it.id == activeAcc.parentId } else null
                                val (accTitle, accSub) = when {
                                    activeAcc == null -> Pair(LanguageHelper.getString("select_account", languageMode), null)
                                    parentAcc != null -> {
                                        if (isDoubleLine) Pair(parentAcc.localizedName(languageMode), activeAcc.localizedName(languageMode))
                                        else Pair("${parentAcc.localizedName(languageMode)} > ${activeAcc.localizedName(languageMode)}", null)
                                    }
                                    else -> Pair(activeAcc.localizedName(languageMode), null)
                                }

                                OptionRowItem(
                                    icon = {
                                        if (activeAcc != null) {
                                            IconHelper.AccountBadge(
                                                account = activeAcc,
                                                parentAccount = parentAcc,
                                                size = 28.dp,
                                                iconSize = 18.dp,
                                                fallbackColor = typePrimaryColor,
                                                languageMode = languageMode
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.CreditCard,
                                                contentDescription = "Account",
                                                tint = SolidPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    },
                                    title = accTitle,
                                    subTitle = accSub,
                                    isTwoLine = isDoubleLine && accSub != null,
                                    livePreview = if (activeAcc != null) {
                                        {
                                            val activeCurBal = if (txType == TransactionType.EXPENSE) creditAccountCurrentBalance else debitAccountCurrentBalance
                                            val activeProjBal = if (txType == TransactionType.EXPENSE) creditAccountProjectedBalance else debitAccountProjectedBalance
                                            val delta = activeProjBal - activeCurBal
                                            val changeColor = if (delta >= 0) SolidIncome else SolidExpense

                                            LiveImpactPill(
                                                currentAmount = activeCurBal,
                                                projectedAmount = activeProjBal,
                                                delta = delta,
                                                languageMode = languageMode,
                                                tintColor = changeColor,
                                                prefix = if (languageMode == LanguageMode.BANGLA) "ব্যালেন্স" else "Bal",
                                                hasActiveInput = liveParsedAmount > 0.0
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        accountPickerTarget = if (txType == TransactionType.EXPENSE) 0 else 1
                                        showAccountPickerModal = true
                                    }
                                )
                            } else {
                                // Transfer: Source Account Row (From)
                                val fromAcc = selectedCreditAccount
                                val fromParent = if (fromAcc?.parentId != null) accounts.firstOrNull { it.id == fromAcc.parentId } else null
                                val (fromTitle, fromSub) = when {
                                    fromAcc == null -> Pair(LanguageHelper.getString("source_account", languageMode).ifEmpty { "From Account" }, null)
                                    fromParent != null -> {
                                        if (isDoubleLine) Pair(fromParent.localizedName(languageMode), fromAcc.localizedName(languageMode))
                                        else Pair("${fromParent.localizedName(languageMode)} > ${fromAcc.localizedName(languageMode)}", null)
                                    }
                                    else -> Pair(fromAcc.localizedName(languageMode), null)
                                }

                                OptionRowItem(
                                    icon = {
                                        if (fromAcc != null) {
                                            IconHelper.AccountBadge(
                                                account = fromAcc,
                                                parentAccount = fromParent,
                                                size = 28.dp,
                                                iconSize = 18.dp,
                                                fallbackColor = SolidExpense,
                                                languageMode = languageMode
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = "From Account",
                                                tint = SolidExpense,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    },
                                    title = fromTitle,
                                    subTitle = fromSub,
                                    isTwoLine = isDoubleLine && fromSub != null,
                                    livePreview = if (fromAcc != null) {
                                        {
                                            val delta = creditAccountProjectedBalance - creditAccountCurrentBalance
                                            LiveImpactPill(
                                                currentAmount = creditAccountCurrentBalance,
                                                projectedAmount = creditAccountProjectedBalance,
                                                delta = delta,
                                                languageMode = languageMode,
                                                tintColor = SolidExpense,
                                                prefix = if (languageMode == LanguageMode.BANGLA) "ব্যালেন্স" else "Bal",
                                                hasActiveInput = liveParsedAmount > 0.0
                                            )
                                        }
                                    } else null,
                                    trailingContent = {
                                        IconButton(
                                            onClick = {
                                                val temp = creditAccountId
                                                creditAccountId = debitAccountId
                                                debitAccountId = temp
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SwapHoriz,
                                                contentDescription = "Swap Accounts",
                                                tint = SolidTransfer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        accountPickerTarget = 0
                                        showAccountPickerModal = true
                                    }
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )

                                // Transfer: Destination Account Row (To)
                                val toAcc = selectedDebitAccount
                                val toParent = if (toAcc?.parentId != null) accounts.firstOrNull { it.id == toAcc.parentId } else null
                                val (toTitle, toSub) = when {
                                    toAcc == null -> Pair(LanguageHelper.getString("destination_account", languageMode).ifEmpty { "To Account" }, null)
                                    toParent != null -> {
                                        if (isDoubleLine) Pair(toParent.localizedName(languageMode), toAcc.localizedName(languageMode))
                                        else Pair("${toParent.localizedName(languageMode)} > ${toAcc.localizedName(languageMode)}", null)
                                    }
                                    else -> Pair(toAcc.localizedName(languageMode), null)
                                }

                                OptionRowItem(
                                    icon = {
                                        if (toAcc != null) {
                                            IconHelper.AccountBadge(
                                                account = toAcc,
                                                parentAccount = toParent,
                                                size = 28.dp,
                                                iconSize = 18.dp,
                                                fallbackColor = SolidIncome,
                                                languageMode = languageMode
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = "To Account",
                                                tint = SolidIncome,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    },
                                    title = toTitle,
                                    subTitle = toSub,
                                    isTwoLine = isDoubleLine && toSub != null,
                                    livePreview = if (toAcc != null) {
                                        {
                                            val delta = debitAccountProjectedBalance - debitAccountCurrentBalance
                                            LiveImpactPill(
                                                currentAmount = debitAccountCurrentBalance,
                                                projectedAmount = debitAccountProjectedBalance,
                                                delta = delta,
                                                languageMode = languageMode,
                                                tintColor = SolidIncome,
                                                prefix = if (languageMode == LanguageMode.BANGLA) "ব্যালেন্স" else "Bal",
                                                hasActiveInput = liveParsedAmount > 0.0
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        accountPickerTarget = 1
                                        showAccountPickerModal = true
                                    }
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            // None / Short / Long Period Selector (All Transfers, plus RM / Liability transactions)
                            val involvesRmOrLiability = remember(
                                txType, debitAccountId, creditAccountId, labelTag, note, accounts, rmConfig.includeKeyword, rmConfig.excludeKeyword, existingTransaction
                            ) {
                                val selectedAccs = when (txType) {
                                    TransactionType.EXPENSE -> listOfNotNull(accounts.firstOrNull { it.id == creditAccountId })
                                    TransactionType.INCOME -> listOfNotNull(accounts.firstOrNull { it.id == debitAccountId })
                                    TransactionType.TRANSFER -> listOfNotNull(
                                        accounts.firstOrNull { it.id == creditAccountId },
                                        accounts.firstOrNull { it.id == debitAccountId }
                                    )
                                }
                                val hasAccMatch = selectedAccs.any { acc ->
                                    acc.type == AccountType.LIABILITY ||
                                        RmManagerHelper.isRmAccount(acc, rmConfig.includeKeyword, rmConfig.excludeKeyword) ||
                                        RmManagerHelper.isExcludedAccount(acc, rmConfig.excludeKeyword)
                                }
                                val combinedText = "$labelTag $note"
                                val hasRmTag = combinedText.contains("#RM", ignoreCase = true) ||
                                    combinedText.contains("#RestingMoney", ignoreCase = true) ||
                                    combinedText.contains("#আরএম", ignoreCase = true)
                                hasAccMatch || hasRmTag || existingTransaction?.termType.equals("LONG", ignoreCase = true)
                            }
                            if (rmConfig.enableShortLongPeriod && (txType == TransactionType.TRANSFER || involvesRmOrLiability)) {
                                val isBn = languageMode == LanguageMode.BANGLA
                                val iconTint = when (termType) {
                                    "LONG" -> MaterialTheme.colorScheme.tertiary
                                    "SHORT" -> SolidPrimary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("tx_term_type_selector"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isBn) "মেয়াদ" else "Period",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        val isNone = termType == "NONE"
                                        val isShort = termType == "SHORT"
                                        val isLong = termType == "LONG"
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isNone) MaterialTheme.colorScheme.surface else Color.Transparent,
                                            shadowElevation = if (isNone) 1.dp else 0.dp,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { termType = "NONE" }
                                                .testTag("tx_term_none_btn")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) "নেই" else "None",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isNone) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isNone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isShort) SolidPrimary else Color.Transparent,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { termType = "SHORT" }
                                                .testTag("tx_term_short_btn")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) "স্বল্প" else "Short",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isShort) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isShort) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isLong) MaterialTheme.colorScheme.tertiary else Color.Transparent,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { termType = "LONG" }
                                                .testTag("tx_term_long_btn")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    text = if (isBn) "দীর্ঘ" else "Long",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isLong) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isLong) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }

                            // Transfer Fee Section (Only for Transfer)
                            if (txType == TransactionType.TRANSFER) {
                                Surface(
                                    color = if (hasTransferFee) SolidTransfer.copy(alpha = 0.05f) else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val nextState = !hasTransferFee
                                                    hasTransferFee = nextState
                                                    if (nextState) {
                                                        if (transferFeeAccountId == null) transferFeeAccountId = creditAccountId
                                                        if (transferFeeCategoryId == null && payee.isNotBlank()) {
                                                            val remCat = transferFeePrefs.getFeeCategoryForPayee(payee)
                                                            val remSubCat = transferFeePrefs.getFeeSubCategoryForPayee(payee)
                                                            if (remCat != null) {
                                                                val catObj = categories.firstOrNull { it.id == remCat }
                                                                if (catObj != null && catObj.parentId != null) {
                                                                    transferFeeCategoryId = catObj.parentId
                                                                    transferFeeSubCategoryId = catObj.id
                                                                } else {
                                                                    transferFeeCategoryId = remCat
                                                                    transferFeeSubCategoryId = remSubCat
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.ReceiptLong,
                                                    contentDescription = "Transfer Fee",
                                                    tint = if (hasTransferFee) SolidTransfer else MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Text(
                                                    text = if (languageMode == LanguageMode.BANGLA) "ট্রান্সফার ফি যোগ করুন" else "Add Transfer Fee",
                                                    fontSize = 14.sp,
                                                    fontWeight = if (hasTransferFee) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = if (hasTransferFee) SolidTransfer else MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            androidx.compose.material3.Switch(
                                                checked = hasTransferFee,
                                                onCheckedChange = { checked ->
                                                    hasTransferFee = checked
                                                    if (checked) {
                                                        if (transferFeeAccountId == null) transferFeeAccountId = creditAccountId
                                                        if (transferFeeCategoryId == null && payee.isNotBlank()) {
                                                            val remCat = transferFeePrefs.getFeeCategoryForPayee(payee)
                                                            val remSubCat = transferFeePrefs.getFeeSubCategoryForPayee(payee)
                                                            if (remCat != null) {
                                                                val catObj = categories.firstOrNull { it.id == remCat }
                                                                if (catObj != null && catObj.parentId != null) {
                                                                    transferFeeCategoryId = catObj.parentId
                                                                    transferFeeSubCategoryId = catObj.id
                                                                } else {
                                                                    transferFeeCategoryId = remCat
                                                                    transferFeeSubCategoryId = remSubCat
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = SolidTransfer
                                                )
                                            )
                                        }

                                        if (hasTransferFee) {
                                            // Fee Amount Input Row
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (languageMode == LanguageMode.BANGLA) "ফি:" else "Fee:",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SolidTransfer,
                                                    modifier = Modifier.width(50.dp)
                                                )

                                                OutlinedTextField(
                                                    value = transferFeeTextFieldValue,
                                                    onValueChange = { newVal ->
                                                        val clean = newVal.text.filter { it.isDigit() || it == '.' }
                                                        val selection = if (clean.length != newVal.text.length) {
                                                            TextRange(clean.length)
                                                        } else {
                                                            newVal.selection
                                                        }
                                                        transferFeeTextFieldValue = newVal.copy(text = clean, selection = selection)
                                                        transferFeeAmountText = clean
                                                        transferFeeAmount = clean.toDoubleOrNull() ?: 0.0
                                                    },
                                                    placeholder = { Text("0.00", fontSize = 14.sp) },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Decimal,
                                                        imeAction = ImeAction.Done
                                                    ),
                                                    keyboardActions = KeyboardActions(
                                                        onDone = { focusManager.clearFocus() }
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 6.dp)
                                                        .onFocusChanged { focusState ->
                                                            if (focusState.isFocused && transferFeeTextFieldValue.text.isNotEmpty()) {
                                                                transferFeeTextFieldValue = transferFeeTextFieldValue.copy(
                                                                    selection = TextRange(0, transferFeeTextFieldValue.text.length)
                                                                )
                                                            }
                                                        }
                                                        .pointerInput(transferFeeTextFieldValue.text) {
                                                            detectTapGestures {
                                                                if (transferFeeTextFieldValue.text.isNotEmpty()) {
                                                                    transferFeeTextFieldValue = transferFeeTextFieldValue.copy(
                                                                        selection = TextRange(0, transferFeeTextFieldValue.text.length)
                                                                    )
                                                                }
                                                            }
                                                        },
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = SolidTransfer,
                                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                                    )
                                                )

                                                IconButton(
                                                    onClick = { showTransferFeeCalculator = true },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Calculate,
                                                        contentDescription = "Calculate Fee",
                                                        tint = SolidTransfer,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Fee Account Row (Default is Source Account)
                                            val effectiveFeeAccId = transferFeeAccountId ?: creditAccountId
                                            val feeAcc = accounts.firstOrNull { it.id == effectiveFeeAccId }
                                            val feeParent = if (feeAcc?.parentId != null) accounts.firstOrNull { it.id == feeAcc.parentId } else null
                                            val (feeAccTitle, feeAccSub) = when {
                                                feeAcc == null -> Pair(LanguageHelper.getString("select_account", languageMode), null)
                                                feeParent != null -> {
                                                    if (isDoubleLine) Pair(feeParent.localizedName(languageMode), feeAcc.localizedName(languageMode))
                                                    else Pair("${feeParent.localizedName(languageMode)} > ${feeAcc.localizedName(languageMode)}", null)
                                                }
                                                else -> Pair(feeAcc.localizedName(languageMode), null)
                                            }

                                            val feeAccCurBal = remember(feeAcc, baseAccountBalances) {
                                                feeAcc?.let { baseAccountBalances[it.id] ?: it.initialBalance } ?: 0.0
                                            }
                                            val feeAccStartingBal = when (effectiveFeeAccId) {
                                                creditAccountId -> creditAccountProjectedBalance
                                                debitAccountId -> debitAccountProjectedBalance
                                                else -> feeAccCurBal
                                            }
                                            val feeAccProjBal = if (feeAcc != null) {
                                                feeAccStartingBal - transferFeeAmount
                                            } else 0.0
                                            val feeDelta = -transferFeeAmount

                                            OptionRowItem(
                                                icon = {
                                                    if (feeAcc != null) {
                                                        IconHelper.AccountBadge(
                                                            account = feeAcc,
                                                            parentAccount = feeParent,
                                                            size = 28.dp,
                                                            iconSize = 18.dp,
                                                            fallbackColor = SolidTransfer,
                                                            languageMode = languageMode
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.CreditCard,
                                                            contentDescription = "Fee Account",
                                                            tint = SolidTransfer,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                },
                                                title = "${if (languageMode == LanguageMode.BANGLA) "ফি একাউন্ট: " else "Fee Account: "}$feeAccTitle",
                                                subTitle = feeAccSub,
                                                isTwoLine = isDoubleLine && feeAccSub != null,
                                                livePreview = if (feeAcc != null) {
                                                    {
                                                        LiveImpactPill(
                                                            currentAmount = feeAccStartingBal,
                                                            projectedAmount = feeAccProjBal,
                                                            delta = feeDelta,
                                                            languageMode = languageMode,
                                                            tintColor = SolidExpense,
                                                            prefix = if (languageMode == LanguageMode.BANGLA) "ব্যালেন্স" else "Bal",
                                                            hasActiveInput = transferFeeAmount > 0.0
                                                        )
                                                    }
                                                } else null,
                                                onClick = {
                                                    accountPickerTarget = 2
                                                    showAccountPickerModal = true
                                                }
                                            )

                                            // Fee Category Row (Remembered or Default)
                                            val feeCat = categories.firstOrNull { it.id == transferFeeCategoryId }
                                            val feeSubCat = categories.firstOrNull { it.id == transferFeeSubCategoryId }
                                            val (feeCatTitle, feeCatSub) = when {
                                                feeCat == null -> Pair(if (languageMode == LanguageMode.BANGLA) "ফি ক্যাটাগরি বাছাই করুন" else "Select Fee Category", null)
                                                feeSubCat != null && feeSubCat != feeCat -> {
                                                    if (isDoubleLine) Pair(feeCat.localizedName(languageMode), feeSubCat.localizedName(languageMode))
                                                    else Pair("${feeCat.localizedName(languageMode)} > ${feeSubCat.localizedName(languageMode)}", null)
                                                }
                                                else -> Pair(feeCat.localizedName(languageMode), null)
                                            }

                                            val targetFeeCatId = feeSubCat?.id ?: feeCat?.id
                                            val feeCatCurrentMonthTotal = remember(
                                                targetFeeCatId,
                                                selectedDateEpochMs,
                                                allTransactions,
                                                existingTransaction
                                            ) {
                                                if (targetFeeCatId == null) 0.0
                                                else {
                                                    val cal = Calendar.getInstance().apply { timeInMillis = selectedDateEpochMs }
                                                    val yr = cal.get(Calendar.YEAR)
                                                    val mo = cal.get(Calendar.MONTH) + 1
                                                    val startMs = DateUtils.getStartOfMonth(yr, mo)
                                                    val endMs = DateUtils.getEndOfMonth(yr, mo)
                                                    val baseTxs = if (existingTransaction != null) {
                                                        allTransactions.filter { it.transaction.id != existingTransaction.id }
                                                    } else {
                                                        allTransactions
                                                    }
                                                    baseTxs.filter { txwd ->
                                                        val t = txwd.transaction
                                                        t.dateEpochMs in startMs..endMs &&
                                                        (t.subCategoryId == targetFeeCatId || (t.subCategoryId == null && t.categoryId == targetFeeCatId) || t.categoryId == targetFeeCatId)
                                                    }.sumOf { it.transaction.amount }
                                                }
                                            }
                                            val feeCatProjectedTotal = feeCatCurrentMonthTotal + transferFeeAmount

                                            OptionRowItem(
                                                icon = {
                                                    IconHelper.AppIcon(
                                                        iconName = feeCat?.iconName ?: "Category",
                                                        contentDescription = "Fee Category",
                                                        tint = SolidExpense,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                title = "${if (languageMode == LanguageMode.BANGLA) "ফি ক্যাটাগরি: " else "Fee Category: "}$feeCatTitle",
                                                subTitle = feeCatSub,
                                                isTwoLine = isDoubleLine && feeCatSub != null,
                                                livePreview = if (targetFeeCatId != null) {
                                                    {
                                                        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateEpochMs }
                                                        val yr = cal.get(Calendar.YEAR)
                                                        val mo = cal.get(Calendar.MONTH) + 1
                                                        val feeCatMonthBudget = monthlyBudgets.firstOrNull {
                                                            it.year == yr && it.month == mo && it.itemType == "EXPENSE" && it.itemId == targetFeeCatId && it.isEnabled
                                                        } ?: monthlyBudgets.firstOrNull {
                                                            it.itemType == "EXPENSE" && it.itemId == targetFeeCatId && it.isEnabled
                                                        }
                                                        val feeCatBudget = when {
                                                            feeCatMonthBudget != null && feeCatMonthBudget.budgetedAmount > 0.0 -> feeCatMonthBudget.budgetedAmount
                                                            (feeCat?.budgetLimit ?: 0.0) > 0.0 -> feeCat?.budgetLimit
                                                            else -> null
                                                        }
                                                        LiveImpactPill(
                                                            currentAmount = feeCatCurrentMonthTotal,
                                                            projectedAmount = feeCatProjectedTotal,
                                                            delta = transferFeeAmount,
                                                            languageMode = languageMode,
                                                            tintColor = SolidExpense,
                                                            prefix = if (languageMode == LanguageMode.BANGLA) "মাসিক" else "Month",
                                                            hasActiveInput = transferFeeAmount > 0.0,
                                                            budgetLimit = feeCatBudget
                                                        )
                                                    }
                                                } else null,
                                                onClick = { showTransferFeeCategoryPicker = true }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }

                            // Row C: Split
                            val splitSubtitle = if (isSplitActive && splitItems.isNotEmpty()) {
                                if (txType == TransactionType.TRANSFER) {
                                    val summaries = splitItems.take(2).mapNotNull { item ->
                                        val srcAcc = accounts.firstOrNull { it.id == item.creditAccountId }
                                        val destAcc = accounts.firstOrNull { it.id == item.debitAccountId }
                                        val srcName = srcAcc?.localizedName(languageMode) ?: ""
                                        val destName = destAcc?.localizedName(languageMode) ?: ""
                                        val title = when {
                                            srcName.isNotBlank() && destName.isNotBlank() -> "$srcName → $destName"
                                            srcName.isNotBlank() -> srcName
                                            destName.isNotBlank() -> destName
                                            else -> "Transfer"
                                        }
                                        "$title: ${LanguageHelper.formatCurrency(item.amount, languageMode)}"
                                    }.joinToString(" • ")
                                    val extra = if (splitItems.size > 2) " +${splitItems.size - 2}" else ""
                                    "$summaries$extra"
                                } else {
                                    val catSummaries = splitItems.take(2).mapNotNull { item ->
                                        val cat = categories.firstOrNull { it.id == item.categoryId }
                                        val lineAccId = item.creditAccountId ?: item.debitAccountId
                                        val acc = accounts.firstOrNull { it.id == lineAccId }
                                        val catName = cat?.localizedName(languageMode) ?: ""
                                        val accName = acc?.localizedName(languageMode) ?: ""
                                        val title = when {
                                            catName.isNotBlank() && accName.isNotBlank() -> "$catName ($accName)"
                                            catName.isNotBlank() -> catName
                                            accName.isNotBlank() -> accName
                                            else -> "Split"
                                        }
                                        "$title: ${LanguageHelper.formatCurrency(item.amount, languageMode)}"
                                    }.joinToString(" • ")
                                    val extra = if (splitItems.size > 2) " +${splitItems.size - 2}" else ""
                                    "$catSummaries$extra"
                                }
                            } else null

                            OptionRowItem(
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.CallSplit,
                                        contentDescription = "Split",
                                        tint = if (isSplitActive) SolidPrimary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                title = if (isSplitActive) {
                                    if (languageMode == LanguageMode.BANGLA) "বিভাজন (${splitItems.size}টি আইটেম)" else "Split (${splitItems.size} items)"
                                } else {
                                    LanguageHelper.getString("split", languageMode)
                                },
                                subTitle = splitSubtitle,
                                isTwoLine = isSplitActive && splitSubtitle != null,
                                trailingContent = {
                                    if (isSplitActive) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SolidPrimary.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = if (languageMode == LanguageMode.BANGLA) "সম্পাদনা" else "Edit",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SolidPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        ) {
                                            Text(
                                                text = "+",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = { showSplitDialog = true }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            // Row D: Status (None / Cleared / Void / Reconciled - Default: None)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (status) {
                                            TransactionStatus.NONE -> Icons.Default.RadioButtonUnchecked
                                            TransactionStatus.CLEARED -> Icons.Default.CheckCircle
                                            TransactionStatus.VOID -> Icons.Default.Cancel
                                            TransactionStatus.RECONCILED -> Icons.Default.Lock
                                        },
                                        contentDescription = "Status",
                                        tint = when (status) {
                                            TransactionStatus.NONE -> MaterialTheme.colorScheme.outline
                                            TransactionStatus.CLEARED -> SolidIncome
                                            TransactionStatus.VOID -> SolidExpense
                                            TransactionStatus.RECONCILED -> SolidPrimary
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = LanguageHelper.getString("status", languageMode),
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TransactionStatus.values().forEach { st ->
                                        val isSel = status == st
                                        val activeColor = when (st) {
                                            TransactionStatus.NONE -> MaterialTheme.colorScheme.outline
                                            TransactionStatus.CLEARED -> SolidIncome
                                            TransactionStatus.VOID -> SolidExpense
                                            TransactionStatus.RECONCILED -> SolidPrimary
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isSel) activeColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            border = if (isSel) BorderStroke(1.dp, activeColor) else null,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { status = st }
                                        ) {
                                            Text(
                                                text = when (st) {
                                                    TransactionStatus.NONE -> LanguageHelper.getString("none", languageMode)
                                                    TransactionStatus.CLEARED -> LanguageHelper.getString("cleared", languageMode)
                                                    TransactionStatus.VOID -> LanguageHelper.getString("void", languageMode)
                                                    TransactionStatus.RECONCILED -> LanguageHelper.getString("reconciled", languageMode)
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSel) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.5.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 48.dp, end = 12.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            // Row E: Label / Tags Docker
                            val activeLabels = remember(labelTag) { parseTransactionLabels(labelTag) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize()
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showLabelDialog = true },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Label,
                                            contentDescription = "Label",
                                            tint = if (activeLabels.isNotEmpty()) SolidPrimary else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(
                                            text = LanguageHelper.getString("label", languageMode),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (activeLabels.isNotEmpty()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = SolidPrimary.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "${activeLabels.size}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SolidPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (activeLabels.isNotEmpty()) SolidPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showLabelDialog = true }
                                            .testTag("tx_label_add_button")
                                    ) {
                                        Text(
                                            text = if (activeLabels.isNotEmpty()) {
                                                if (languageMode == LanguageMode.BANGLA) "+ যোগ" else "+ Add"
                                            } else "+",
                                            fontSize = if (activeLabels.isNotEmpty()) 11.sp else 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activeLabels.isNotEmpty()) SolidPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(7.dp))

                                // Visual Label Docker
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDarkTheme) {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (activeLabels.isNotEmpty()) {
                                            SolidPrimary.copy(alpha = 0.26f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = activeLabels.isEmpty()) { showLabelDialog = true }
                                        .testTag("tx_label_docker")
                                ) {
                                    if (activeLabels.isEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Label,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (languageMode == LanguageMode.BANGLA) {
                                                    "লেবেল যোগ করতে ট্যাপ করুন"
                                                } else {
                                                    "Tap to add labels"
                                                },
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                            )
                                        }
                                    } else {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            activeLabels.forEach { labelName ->
                                                val labelObj = labelMap[labelName.lowercase()]
                                                val rawChipColor = parseItemColor(labelObj?.colorHex, SolidPrimary)
                                                val chipColor = if (isDarkTheme && rawChipColor.luminance() < 0.22f) {
                                                    SolidPrimary
                                                } else {
                                                    rawChipColor
                                                }
                                                Box(
                                                    modifier = Modifier.testTag("tx_label_chip_${labelName.lowercase()}")
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = chipColor.copy(alpha = if (isDarkTheme) 0.22f else 0.12f),
                                                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.45f)),
                                                        modifier = Modifier
                                                            .padding(top = 5.dp, end = 6.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .clickable { showLabelDialog = true }
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp)
                                                        ) {
                                                            if (labelObj != null) {
                                                                val isCustomImg = IconHelper.isCustomIcon(labelObj.iconName) || IconHelper.isDrawableIcon(labelObj.iconName)
                                                                IconHelper.AppIcon(
                                                                    iconName = labelObj.iconName,
                                                                    contentDescription = null,
                                                                    tint = chipColor,
                                                                    modifier = if (isCustomImg) {
                                                                        Modifier.size(15.dp).clip(RoundedCornerShape(3.dp))
                                                                    } else {
                                                                        Modifier.size(14.dp)
                                                                    }
                                                                )
                                                            } else {
                                                                Icon(
                                                                    imageVector = Icons.AutoMirrored.Filled.Label,
                                                                    contentDescription = null,
                                                                    tint = chipColor,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.width(5.dp))
                                                            Text(
                                                                text = labelName,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = chipColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f)),
                                                        shadowElevation = 1.dp,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(18.dp)
                                                            .clip(CircleShape)
                                                            .clickable { removeLabelChip(labelName) }
                                                            .testTag("tx_label_delete_${labelName.lowercase()}")
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Close,
                                                                contentDescription = "Remove $labelName",
                                                                tint = chipColor,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 5. Note Card Box
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            placeholder = {
                                Text(
                                    text = LanguageHelper.getString("notes", languageMode).ifEmpty { "Note" },
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            },
                            minLines = 2,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(64.dp))
                }

                // Bottom Action Bar: Type Selector Pills or Compact Floating Toolbar (Smoothly moves above Keyboard)
                val expenseActionColor = Color(0xFFEA580C) // Expense (orange)
                val incomeActionColor = SolidIncome        // Income (green)
                val transferActionColor = SolidTransfer    // Transfer (blue)
                val saveActionColor = SolidIncome          // Save (green)

                val switchActionType: (TransactionType) -> Unit = { newType ->
                    txType = newType
                    selectedSign = when (newType) {
                        TransactionType.EXPENSE -> "−"
                        TransactionType.INCOME -> "+"
                        TransactionType.TRANSFER -> "⇄"
                    }
                    if (newType != TransactionType.TRANSFER) {
                        val targetType = if (newType == TransactionType.EXPENSE) CategoryType.EXPENSE else CategoryType.INCOME
                        val relevant = categories.filter { it.type == targetType && it.parentId == null && it.isActive }
                        val defaultGroup = relevant.firstOrNull { it.nameEn.equals("Others", ignoreCase = true) } ?: relevant.firstOrNull()
                        selectedCategoryId = defaultGroup?.id
                        val subs = if (defaultGroup != null) categories.filter { it.parentId == defaultGroup.id && it.isActive } else emptyList()
                        selectedSubCategoryId = subs.firstOrNull()?.id
                        hasTransferFee = false
                        transferFeeAmount = 0.0
                        transferFeeAmountText = ""
                        transferFeeTextFieldValue = TextFieldValue("")
                    } else {
                        selectedCategoryId = null
                        selectedSubCategoryId = null
                        if (existingTransaction == null) {
                            if (payee.isNotBlank()) {
                                val match = findLatestTransactionForPayee(payee)
                                if (match != null && match.type == TransactionType.TRANSFER) {
                                    applyAutofillFromTransaction(match)
                                } else {
                                    hasTransferFee = false
                                    transferFeeAmount = 0.0
                                    transferFeeAmountText = ""
                                    transferFeeTextFieldValue = TextFieldValue("")
                                }
                            } else {
                                hasTransferFee = false
                                transferFeeAmount = 0.0
                                transferFeeAmountText = ""
                                transferFeeTextFieldValue = TextFieldValue("")
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .then(if (!isKeyboardOnScreen) Modifier.navigationBarsPadding() else Modifier)
                ) {
                    AnimatedContent(
                        targetState = isKeyboardOnScreen,
                        transitionSpec = {
                            if (targetState) {
                                // Keyboard open: smooth emergence of floating button island from bottom-right
                                (fadeIn(animationSpec = tween(180, easing = LinearOutSlowInEasing)) +
                                 scaleIn(
                                     initialScale = 0.86f,
                                     transformOrigin = TransformOrigin(1f, 1f),
                                     animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                 ) +
                                 slideInVertically(
                                     animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                 ) { it / 4 })
                                    .togetherWith(
                                        fadeOut(animationSpec = tween(100, easing = FastOutLinearInEasing)) +
                                        scaleOut(targetScale = 0.96f, animationSpec = tween(100))
                                    )
                            } else {
                                // Keyboard closed: smooth transition of floating buttons morphing back into full-width bottom bar
                                (fadeIn(animationSpec = tween(200, delayMillis = 20, easing = LinearOutSlowInEasing)) +
                                 scaleIn(
                                     initialScale = 0.94f,
                                     transformOrigin = TransformOrigin(0.5f, 1f),
                                     animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                 ) +
                                 slideInVertically(
                                     animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                 ) { it / 5 })
                                    .togetherWith(
                                        fadeOut(animationSpec = tween(100, easing = FastOutLinearInEasing)) +
                                        scaleOut(
                                            targetScale = 0.86f,
                                            transformOrigin = TransformOrigin(1f, 1f),
                                            animationSpec = tween(100)
                                        )
                                    )
                            }.using(SizeTransform(clip = false))
                        },
                        label = "BottomBarModeTransition"
                    ) { keyboardActive ->
                        if (keyboardActive) {
                            // Keyboard open: Tightly wrapped floating button island at bottom-right, NO full-width background, rest of row completely transparent
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 8.dp, bottom = 6.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                                    tonalElevation = 6.dp,
                                    shadowElevation = 8.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier.wrapContentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Redesigned Expense, Income, Transfer buttons (Expense on the left end)
                                        val iconTypeOptions = listOf(
                                            Triple(TransactionType.EXPENSE, Icons.Default.ArrowDownward, expenseActionColor),
                                            Triple(TransactionType.INCOME, Icons.Default.ArrowUpward, incomeActionColor),
                                            Triple(TransactionType.TRANSFER, Icons.Default.SwapHoriz, transferActionColor)
                                        )

                                        iconTypeOptions.forEach { (type, icon, color) ->
                                            val isSelected = txType == type
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) color else color.copy(alpha = 0.12f),
                                                shadowElevation = if (isSelected) 3.dp else 0.dp,
                                                border = if (isSelected) {
                                                    BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                                                } else {
                                                    BorderStroke(1.dp, color.copy(alpha = 0.35f))
                                                },
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { switchActionType(type) }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.fillMaxSize()
                                                ) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = type.name,
                                                        tint = if (isSelected) Color.White else color,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Save Button with increased length: fits nicely with expense, income, and transfer
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = saveActionColor,
                                            shadowElevation = 3.dp,
                                            modifier = Modifier
                                                .height(42.dp)
                                                .widthIn(min = 84.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { executeSave() }
                                                .testTag("save_transaction_btn")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Save,
                                                    contentDescription = "Save",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = LanguageHelper.getString("save", languageMode).ifEmpty { "Save" },
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Keyboard hidden: Full-width bottom bar with Expense (orange), Income (green), Transfer (blue), and Save (increased length, perfectly fitting)
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 6.dp,
                                shadowElevation = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        thickness = 0.8.dp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Segmented Type Buttons: EXPENSE (Orange), INCOME (Green), TRANSFER (Blue)
                                        val types = listOf(
                                            Triple(TransactionType.EXPENSE, LanguageHelper.getString("expense", languageMode).ifEmpty { "Expense" }, expenseActionColor),
                                            Triple(TransactionType.INCOME, LanguageHelper.getString("income", languageMode).ifEmpty { "Income" }, incomeActionColor),
                                            Triple(TransactionType.TRANSFER, LanguageHelper.getString("transfer", languageMode).ifEmpty { "Transfer" }, transferActionColor)
                                        )

                                        types.forEach { (type, label, color) ->
                                            val isSelected = txType == type
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) color else color.copy(alpha = 0.10f),
                                                border = if (isSelected) null else BorderStroke(1.dp, color.copy(alpha = 0.30f)),
                                                shadowElevation = if (isSelected) 3.dp else 0.dp,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { switchActionType(type) }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(horizontal = 2.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (isSelected) Color.White else color,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        // Save Button: Increased length fitting alongside expense, income, and transfer buttons
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = saveActionColor,
                                            shadowElevation = 3.dp,
                                            modifier = Modifier
                                                .weight(1.35f)
                                                .height(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { executeSave() }
                                                .testTag("save_transaction_btn")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Save,
                                                    contentDescription = "Save",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = LanguageHelper.getString("save", languageMode).ifEmpty { "Save" },
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }

    // Modal Pickers & Dialogs
    if (showCalculator) {
        PopupCalculatorDialog(
            initialValue = amount,
            languageMode = languageMode,
            onDismiss = { showCalculator = false },
            onValueConfirmed = { calculatedAmount ->
                val absAmt = Math.abs(calculatedAmount)
                amount = absAmt
                amountText = formatAmountInput(absAmt)
                amountTextFieldValue = TextFieldValue(amountText, selection = TextRange(0, amountText.length))
                if (calculatedAmount < 0.0) {
                    selectedSign = if (txType == TransactionType.EXPENSE) "+" else "−"
                }
                showCalculator = false
            }
        )
    }

    if (showTransferFeeCalculator) {
        val transferBaseAmt = liveParsedAmount.takeIf { it > 0.0 } ?: amount.takeIf { it > 0.0 }
        PopupCalculatorDialog(
            initialValue = transferFeeAmount,
            percentageBaseAmount = transferBaseAmt,
            languageMode = languageMode,
            onDismiss = { showTransferFeeCalculator = false },
            onValueConfirmed = { calculatedAmount ->
                val absAmt = Math.abs(calculatedAmount)
                transferFeeAmount = absAmt
                transferFeeAmountText = formatAmountInput(absAmt)
                transferFeeTextFieldValue = TextFieldValue(
                    text = transferFeeAmountText,
                    selection = TextRange(0, transferFeeAmountText.length)
                )
                showTransferFeeCalculator = false
            }
        )
    }

    if (showDatePicker) {
        DatePickerModal(
            selectedDateEpochMs = selectedDateEpochMs,
            languageMode = languageMode,
            quickSelectMode = txConfig.autoSelectDateOnDayClick,
            onDateSelected = { newDateMillis ->
                val oldCal = Calendar.getInstance().apply { timeInMillis = selectedDateEpochMs }
                val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                val twoDaysAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }
                val isYesterdayOrTwoDaysAgo = DateUtils.isSameDay(newDateMillis, yesterdayCal.timeInMillis) ||
                    DateUtils.isSameDay(newDateMillis, twoDaysAgoCal.timeInMillis)
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = newDateMillis
                    if (isYesterdayOrTwoDaysAgo) {
                        set(Calendar.HOUR_OF_DAY, 21)
                        set(Calendar.MINUTE, 30)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    } else {
                        set(Calendar.HOUR_OF_DAY, oldCal.get(Calendar.HOUR_OF_DAY))
                        set(Calendar.MINUTE, oldCal.get(Calendar.MINUTE))
                        set(Calendar.SECOND, oldCal.get(Calendar.SECOND))
                        set(Calendar.MILLISECOND, oldCal.get(Calendar.MILLISECOND))
                    }
                }
                selectedDateEpochMs = newCal.timeInMillis
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePickerModal) {
        TimePickerModal(
            initialTimeEpochMs = selectedDateEpochMs,
            is24Hour = !displayFormatConfig.isTimeFormat12Hour,
            languageMode = languageMode,
            onTimeSelected = { hour, minute ->
                val cal = Calendar.getInstance().apply {
                    timeInMillis = selectedDateEpochMs
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedDateEpochMs = cal.timeInMillis
                showTimePickerModal = false
            },
            onDismiss = { showTimePickerModal = false }
        )
    }

    if (showCategoryPickerModal) {
        CategoryPickerModalDialog(
            categories = categories,
            txType = txType,
            selectedCategoryId = selectedCategoryId,
            selectedSubCategoryId = selectedSubCategoryId,
            languageMode = languageMode,
            onCategorySelected = { catId, subCatId ->
                selectedCategoryId = catId
                selectedSubCategoryId = subCatId
                showCategoryPickerModal = false
            },
            onAddNewCategory = { newCat ->
                onAddNewCategory?.invoke(newCat)
                selectedCategoryId = newCat.parentId ?: newCat.id
                selectedSubCategoryId = if (newCat.parentId != null) newCat.id else null
                showCategoryPickerModal = false
            },
            onDismiss = { showCategoryPickerModal = false }
        )
    }

    if (showTransferFeeCategoryPicker) {
        CategoryPickerModalDialog(
            categories = categories,
            txType = TransactionType.EXPENSE,
            selectedCategoryId = transferFeeCategoryId,
            selectedSubCategoryId = transferFeeSubCategoryId,
            languageMode = languageMode,
            onCategorySelected = { catId, subCatId ->
                transferFeeCategoryId = catId
                transferFeeSubCategoryId = subCatId
                showTransferFeeCategoryPicker = false
            },
            onAddNewCategory = { newCat ->
                onAddNewCategory?.invoke(newCat)
                transferFeeCategoryId = newCat.parentId ?: newCat.id
                transferFeeSubCategoryId = if (newCat.parentId != null) newCat.id else null
                showTransferFeeCategoryPicker = false
            },
            onDismiss = { showTransferFeeCategoryPicker = false }
        )
    }

    if (showAccountPickerModal) {
        AccountPickerModalDialog(
            accounts = usableAccounts,
            allAccounts = accounts,
            txType = txType,
            creditAccountId = if (accountPickerTarget == 2) (transferFeeAccountId ?: creditAccountId) else creditAccountId,
            debitAccountId = debitAccountId,
            initialTarget = accountPickerTarget,
            languageMode = languageMode,
            onAccountSelected = { sourceId, destId ->
                if (txType == TransactionType.TRANSFER) {
                    if (accountPickerTarget == 2) {
                        transferFeeAccountId = sourceId
                    } else {
                        if (sourceId != null) creditAccountId = sourceId
                        if (destId != null) debitAccountId = destId
                    }
                } else {
                    when (accountPickerTarget) {
                        0 -> creditAccountId = sourceId
                        1 -> debitAccountId = destId ?: sourceId
                        2 -> transferFeeAccountId = sourceId
                    }
                }
                showAccountPickerModal = false
            },
            onAddNewAccount = { newAcc ->
                onAddNewAccount?.invoke(newAcc)
                when (accountPickerTarget) {
                    0 -> creditAccountId = newAcc.id
                    1 -> debitAccountId = newAcc.id
                    2 -> transferFeeAccountId = newAcc.id
                }
                showAccountPickerModal = false
            },
            onDismiss = { showAccountPickerModal = false }
        )
    }

    if (showLabelDialog) {
        val existingLabels = remember(allTransactions, labelMap) {
            val fromTxs = allTransactions.flatMap { tx ->
                tx.transaction.referenceNo.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }
            }
            val fromMap = labelMap.values.map { it.name }
            (fromMap + fromTxs).distinct()
        }
        LabelPickerModalDialog(
            currentLabel = labelTag,
            existingLabels = existingLabels,
            languageMode = languageMode,
            labelMap = labelMap,
            onLabelSelected = {
                val chosenKeys = parseTransactionLabels(it).map { s -> s.lowercase() }.toSet()
                dismissedAutoLabelKeys = dismissedAutoLabelKeys - chosenKeys
                autoMatchedLabelKeys = autoMatchedLabelKeys.intersect(chosenKeys)
                labelTag = it
                showLabelDialog = false
            },
            onDismiss = { showLabelDialog = false }
        )
    }

    if (showAutofillSettingsDialog) {
        AutofillSettingsDialog(
            config = autofillConfig,
            languageMode = languageMode,
            onConfigChange = { autofillPrefs.updateConfig(it) },
            onDismiss = { showAutofillSettingsDialog = false }
        )
    }

    if (showDeleteConfirmDialog && existingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text(LanguageHelper.getString("delete", languageMode)) },
            text = { Text("Are you sure you want to delete this transaction?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(existingTransaction)
                        showDeleteConfirmDialog = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(LanguageHelper.getString("delete", languageMode))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(LanguageHelper.getString("cancel", languageMode))
                }
            }
        )
    }

    if (showSplitDialog) {
        val currentEnteredAmt = parseAmountInput(amountText).let { if (it > 0.0) it else amount }
        val splitEffectiveTotal = if (currentEnteredAmt > 0.0) currentEnteredAmt else splitItems.sumOf { it.amount }
        SplitTransactionDialog(
            totalAmount = splitEffectiveTotal,
            initialItems = splitItems.toList(),
            categories = categories,
            accounts = accounts,
            txType = txType,
            defaultDebitAccountId = debitAccountId,
            defaultCreditAccountId = creditAccountId,
            defaultCategoryId = selectedCategoryId,
            defaultSubCategoryId = selectedSubCategoryId,
            languageMode = languageMode,
            onDismiss = { showSplitDialog = false },
            onApplySplit = { updatedItems, updatedTotal ->
                splitItems.clear()
                splitItems.addAll(updatedItems)
                isSplitActive = true
                amount = updatedTotal
                val formatted = formatAmountInput(updatedTotal)
                amountText = formatted
                amountTextFieldValue = TextFieldValue(formatted)
                // Set first split's category and account as primary fallbacks
                updatedItems.firstOrNull()?.let { firstItem ->
                    if (firstItem.categoryId != null) {
                        selectedCategoryId = firstItem.categoryId
                        selectedSubCategoryId = firstItem.subCategoryId
                    }
                    if (txType == TransactionType.EXPENSE) {
                        if (firstItem.creditAccountId != null) {
                            creditAccountId = firstItem.creditAccountId
                        }
                        debitAccountId = null
                    } else if (txType == TransactionType.INCOME) {
                        if (firstItem.debitAccountId != null) {
                            debitAccountId = firstItem.debitAccountId
                        }
                        creditAccountId = null
                    } else {
                        if (firstItem.creditAccountId != null) {
                            creditAccountId = firstItem.creditAccountId
                        }
                        if (firstItem.debitAccountId != null) {
                            debitAccountId = firstItem.debitAccountId
                        }
                    }
                }
                showSplitDialog = false
            },
            onRevertToSingle = {
                isSplitActive = false
                splitItems.clear()
                showSplitDialog = false
            },
            onAddNewCategory = { newCat -> onAddNewCategory?.invoke(newCat) },
            onAddNewAccount = { newAcc -> onAddNewAccount?.invoke(newAcc) }
        )
    }

    if (showAttachmentSourceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentSourceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = if (languageMode == LanguageMode.BANGLA) "সংযুক্তি যোগ করুন" else "Add Attachment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Option 1: Camera
                ListItem(
                    headlineContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "ক্যামেরা (ছবি তুলুন)" else "Camera (Take Photo)",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "রসিদ বা ডকুমেন্টের সরাসরি ছবি তুলুন" else "Take a direct photo of the receipt or document",
                            fontSize = 12.sp
                        )
                    },
                    leadingContent = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showAttachmentSourceSheet = false
                            runWithAttachmentPermission(AppPermissionType.CAMERA) {
                                cameraLauncher.launch(null)
                            }
                        }
                )

                // Option 2: Gallery
                ListItem(
                    headlineContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "গ্যালারি (ছবি বাছুন)" else "Gallery (Choose Photo)",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "ডিভাইস গ্যালারি থেকে রসিদের ছবি বাছুন" else "Select a photo from device gallery",
                            fontSize = 12.sp
                        )
                    },
                    leadingContent = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showAttachmentSourceSheet = false
                            attachmentGalleryLauncher.launch("image/*")
                        }
                )

                // Option 3: File Manager
                ListItem(
                    headlineContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "ফাইল ম্যানেজার (ডকুমেন্ট বাছুন)" else "File Manager (Browse Files)",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    supportingContent = {
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "পিডিএফ বা অন্যান্য ফাইল বাছুন" else "Browse documents or other files",
                            fontSize = 12.sp
                        )
                    },
                    leadingContent = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showAttachmentSourceSheet = false
                            attachmentFileManagerLauncher.launch("*/*")
                        }
                )

                if (attachmentUri.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            attachmentUri = ""
                            showAttachmentSourceSheet = false
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (languageMode == LanguageMode.BANGLA) "সংযুক্তি মুছে ফেলুন" else "Remove Attachment",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    showAttachmentRationaleDialog?.let { permType ->
        PermissionRationaleDialog(
            permissionType = permType,
            languageMode = languageMode,
            onConfirm = {
                attachmentPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onDismiss = {
                showAttachmentRationaleDialog = null
                pendingAttachmentAction = null
            }
        )
    }
    }
}

internal data class AutoLabelMatchResult(
    val updatedLabelTag: String,
    val updatedAutoMatchedKeys: Set<String>,
    val updatedDismissedKeys: Set<String>
)

internal fun parseTransactionLabels(raw: String): List<String> =
    raw.split(",")
        .map { it.trim().removePrefix("#") }
        .filter { it.isNotBlank() }

internal fun findMatchingLabelsInTransactionName(
    name: String,
    availableLabels: List<String>
): List<String> {
    val trimmedName = name.trim()
    if (trimmedName.isEmpty() || availableLabels.isEmpty()) return emptyList()
    return availableLabels
        .asSequence()
        .map { it.trim().removePrefix("#") }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .filter { label ->
            val pattern = Regex("(?i)(?<![\\p{L}\\p{N}\\p{M}])${Regex.escape(label)}(?![\\p{L}\\p{N}\\p{M}])")
            pattern.containsMatchIn(trimmedName)
        }
        .toList()
}

internal fun mergeAutoMatchedLabelsForName(
    name: String,
    currentLabelTag: String,
    availableLabels: List<String>,
    autoMatchedKeys: Set<String>,
    dismissedKeys: Set<String>
): AutoLabelMatchResult {
    if (name.isBlank()) {
        val remaining = parseTransactionLabels(currentLabelTag).filterNot { it.lowercase() in autoMatchedKeys }
        return AutoLabelMatchResult(
            updatedLabelTag = remaining.joinToString(", "),
            updatedAutoMatchedKeys = emptySet(),
            updatedDismissedKeys = emptySet()
        )
    }

    val matched = findMatchingLabelsInTransactionName(name, availableLabels)
    val matchedLower = matched.map { it.lowercase() }.toSet()

    val kept = parseTransactionLabels(currentLabelTag).filter { lbl ->
        val key = lbl.lowercase()
        key !in autoMatchedKeys || key in matchedLower
    }.toMutableList()
    val keptKeys = kept.map { it.lowercase() }.toMutableSet()

    val newAutoKeys = autoMatchedKeys.intersect(matchedLower).toMutableSet()
    for (lbl in matched) {
        val key = lbl.lowercase()
        if (key !in keptKeys && key !in dismissedKeys) {
            kept.add(lbl)
            keptKeys.add(key)
            newAutoKeys.add(key)
        }
    }

    return AutoLabelMatchResult(
        updatedLabelTag = kept.joinToString(", "),
        updatedAutoMatchedKeys = newAutoKeys,
        updatedDismissedKeys = dismissedKeys
    )
}


