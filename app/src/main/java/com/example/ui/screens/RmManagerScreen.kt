package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.delay
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Account
import com.example.data.model.LanguageMode
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.TransactionWithDetails
import com.example.ui.components.RmMoreFilterSheet
import com.example.ui.components.RmSortFilterSheet
import com.example.ui.components.filter.FilterState
import com.example.ui.components.filter.FilterValue
import com.example.ui.components.filter.UnifiedActiveFilterBar
import com.example.ui.components.filter.activeFilterCount
import com.example.ui.components.filter.isActive
import com.example.ui.components.filter.specs.RmManagerFilterSpec
import com.example.ui.components.filter.withSearchQuery
import com.example.ui.theme.SolidExpense
import com.example.ui.theme.SolidIncome
import com.example.ui.theme.SolidPrimary
import com.example.ui.theme.SolidTransfer
import com.example.util.FilterStore
import com.example.util.LanguageHelper
import com.example.util.RmManagerHelper
import com.example.util.RmManagerHelper.RmEntityBreakdown
import com.example.util.RmManagerHelper.RmFilterCategory
import com.example.util.RmManagerHelper.RmKhatianRow
import com.example.util.RmManagerHelper.RmPeriodFilter
import com.example.util.RmManagerHelper.RmRepaymentStatus
import com.example.util.RmManagerHelper.RmSortOption
import com.example.util.RmManagerHelper.RmSourceFilter
import com.example.util.RmManagerHelper.RmStatusFilter
import com.example.util.RmManagerHelper.RmTermFilter
import com.example.util.RmManagerHelper.RmTermSummary
import com.example.util.RmManagerHelper.RmTermType
import com.example.util.RmManagerHelper.RmTransactionItem
import com.example.util.RmManagerPreferences
import com.example.util.TabFilterPreferences
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

enum class RmDetailViewMode {
    KHATIAN_LEDGER, // Side-by-side Khatian table with Date, Particulars/Type, Debit (Dr), Credit (Cr), Balance (Jer)
    TIMELINE        // Visual modern cards timeline
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RmManagerScreen(
    allAccounts: List<Account>,
    allTransactions: List<TransactionWithDetails>,
    languageMode: LanguageMode,
    onOpenDrawer: () -> Unit = {},
    onTransactionClick: (Transaction) -> Unit = {},
    onAddTransactionClick: (TransactionType) -> Unit = {},
    onExecuteRepayTransfer: (account: Account?, label: String?, defaultAmount: Double, termType: String) -> Unit = { _, _, _, _ -> },
    onSaveTransaction: (Transaction) -> Unit = {},
    onUpdateTransactions: (List<Transaction>) -> Unit = {},
    onAddAccountClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    val rmPrefs = remember { RmManagerPreferences.getInstance(context) }
    val filterConfig by rmPrefs.config.collectAsState()
    val shortLongEnabled = filterConfig.enableShortLongPeriod
    val filterStore = remember { FilterStore.getInstance(context) }
    var filterState by remember {
        mutableStateOf<FilterState>(filterStore.loadFilterState(RmManagerFilterSpec.SPEC_KEY))
    }

    val listState = rememberLazyListState()
    var selectedEntityId by remember { mutableStateOf<String?>(null) }

    val updateFilterState: (FilterState) -> Unit = { newState ->
        val changed = newState != filterState
        filterState = newState
        filterStore.saveFilterState(RmManagerFilterSpec.SPEC_KEY, newState)
        if (changed && selectedEntityId == null) {
            coroutineScope.launch {
                listState.animateScrollToItem(0)
            }
        }
    }

    val selectedSourceFilter = remember(filterState) { RmManagerFilterSpec.getSourceFilter(filterState) }
    val selectedStatusFilter = remember(filterState) { RmManagerFilterSpec.getStatusFilter(filterState) }
    val selectedPeriodFilter = remember(filterState) { RmManagerFilterSpec.getPeriodFilter(filterState) }
    val selectedTermFilter = remember(filterState, shortLongEnabled) {
        if (shortLongEnabled) RmManagerFilterSpec.getTermFilter(filterState) else RmTermFilter.ALL
    }
    val hideZeroBalance = remember(filterState) { RmManagerFilterSpec.getHideZero(filterState) }
    val selectedFilterCategory = remember(filterState) { RmManagerFilterSpec.getCategory(filterState) }
    val selectedSortOption = remember(filterState) { RmManagerFilterSpec.getSort(filterState) }
    val searchQuery = remember(filterState) { RmManagerFilterSpec.getSearchQuery(filterState) }
    var isSearchExpanded by remember { mutableStateOf(searchQuery.isNotEmpty()) }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(100)
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        }
    }
    var showSortFilterSheet by remember { mutableStateOf(false) }
    var showMoreFilterSheet by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableStateOf(0) }

    // Reconcile Sheet State
    var entityToReconcile by remember { mutableStateOf<RmManagerHelper.RmEntityBreakdown?>(null) }
    var transactionForQuickReconcile by remember { mutableStateOf<Transaction?>(null) }

    // Recompute RM Data
    val rmData = remember(
        allAccounts,
        allTransactions,
        searchQuery,
        selectedSourceFilter,
        selectedStatusFilter,
        selectedPeriodFilter,
        selectedTermFilter,
        hideZeroBalance,
        selectedFilterCategory,
        selectedSortOption,
        languageMode,
        filterConfig,
        refreshTrigger
    ) {
        RmManagerHelper.computeRmManagerData(
            allAccounts = allAccounts,
            allTransactions = allTransactions,
            searchQuery = searchQuery,
            filterCategory = selectedFilterCategory,
            sortOption = selectedSortOption,
            languageMode = languageMode,
            includeKeyword = filterConfig.includeKeyword,
            excludeKeyword = filterConfig.excludeKeyword,
            sourceFilter = selectedSourceFilter,
            statusFilter = selectedStatusFilter,
            periodFilter = selectedPeriodFilter,
            hideZeroBalance = hideZeroBalance,
            termFilter = selectedTermFilter
        )
    }

    val selectedEntity = remember(selectedEntityId, rmData) {
        if (selectedEntityId == null) null
        else rmData.allEntities.firstOrNull { it.id == selectedEntityId }
    }

    // Handle back button when viewing detail
    BackHandler(enabled = selectedEntity != null) {
        selectedEntityId = null
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = {
                    Column {
                        Text(
                            text = if (selectedEntity != null) {
                                selectedEntity.name
                            } else {
                                LanguageHelper.getString("rm_manager", languageMode).ifEmpty { "RM Manager" }
                            },
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (selectedEntity != null) {
                            Text(
                                text = "${if (selectedEntity.isAccount) "RM Account" else "RM Label"} • ${LanguageHelper.getString("total_jer", languageMode)}: ${RmManagerHelper.formatSignedLiabilityAmount(selectedEntity.netBalance)}",
                                fontSize = 12.sp,
                                color = if (selectedEntity.netBalance < 0) MaterialTheme.colorScheme.error else SolidIncome,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            val subText = when {
                                rmData.totalOutstandingLiability > 0.001 && rmData.totalReceivable > 0.001 ->
                                    if (languageMode == LanguageMode.BANGLA)
                                        "দেনা: -৳ ${RmManagerHelper.formatAmount(rmData.totalOutstandingLiability)} • পাওনা: +৳ ${RmManagerHelper.formatAmount(rmData.totalReceivable)}"
                                    else
                                        "Due: -৳ ${RmManagerHelper.formatAmount(rmData.totalOutstandingLiability)} • Rec: +৳ ${RmManagerHelper.formatAmount(rmData.totalReceivable)}"
                                rmData.totalReceivable > 0.001 ->
                                    if (languageMode == LanguageMode.BANGLA)
                                        "মোট পাওনা: +৳ ${RmManagerHelper.formatAmount(rmData.totalReceivable)}"
                                    else
                                        "Total Receivable: +৳ ${RmManagerHelper.formatAmount(rmData.totalReceivable)}"
                                else ->
                                    "${LanguageHelper.getString("total_resting_liability", languageMode)}: ${if (rmData.totalOutstandingLiability > 0.001) "-৳ " else "৳ "}${RmManagerHelper.formatAmount(rmData.totalOutstandingLiability)}"
                            }
                            Text(
                                text = subText,
                                fontSize = 12.sp,
                                color = when {
                                    rmData.totalOutstandingLiability > 0.001 -> MaterialTheme.colorScheme.error
                                    rmData.totalReceivable > 0.001 -> SolidIncome
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (selectedEntity != null) {
                        IconButton(onClick = { selectedEntityId = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Drawer",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    if (selectedEntity != null) {
                        // Reconcile Button (Account or RM Others Label)
                        IconButton(onClick = { entityToReconcile = selectedEntity }) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = LanguageHelper.getString("reconcile_account", languageMode),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Share statement button
                        IconButton(onClick = {
                            val text = RmManagerHelper.generateStatementText(selectedEntity, languageMode)
                            copyToClipboard(context, text)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    LanguageHelper.getString("statement_copied", languageMode)
                                )
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = LanguageHelper.getString("share_statement", languageMode),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        // Search Button
                        IconButton(
                            onClick = {
                                isSearchExpanded = !isSearchExpanded
                                if (!isSearchExpanded) {
                                    val newMap = filterState.toMutableMap()
                                    newMap.remove(RmManagerFilterSpec.FIELD_SEARCH)
                                    updateFilterState(newMap)
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (isSearchExpanded || searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        // Sort Menu Button (dynamically populated from RmManagerFilterSpec.SORT_OPTIONS)
                        Box {
                            IconButton(onClick = { isSortMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.Sort,
                                    contentDescription = "Sort Options",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            val currentSortId = (filterState[RmManagerFilterSpec.FIELD_SORT] as? FilterValue.Sort)?.sortId ?: RmManagerFilterSpec.SORT_HIGHEST_DUE
                            DropdownMenu(
                                expanded = isSortMenuExpanded,
                                onDismissRequest = { isSortMenuExpanded = false }
                            ) {
                                RmManagerFilterSpec.SORT_OPTIONS.forEach { option ->
                                    val isSelected = option.id == currentSortId
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Spacer(modifier = Modifier.size(16.dp))
                                                }
                                                Text(
                                                    text = if (languageMode == LanguageMode.BANGLA) option.titleBn else option.titleEn,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        },
                                        onClick = {
                                            val newMap = filterState.toMutableMap()
                                            newMap[RmManagerFilterSpec.FIELD_SORT] = FilterValue.Sort(option.id)
                                            updateFilterState(newMap)
                                            isSortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // United Single Filter & Settings Button with Active Badge
                        val rmSpec = remember { RmManagerFilterSpec.createSpec() }
                        val effectiveCountState = remember(filterState, shortLongEnabled) {
                            if (shortLongEnabled) filterState else filterState.minus(RmManagerFilterSpec.FIELD_TERM)
                        }
                        val activeFilterCnt = rmSpec.activeFilterCount(effectiveCountState)
                        IconButton(onClick = { showSortFilterSheet = true }) {
                            if (activeFilterCnt > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge {
                                            Text(activeFilterCnt.toString())
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = if (languageMode == LanguageMode.BANGLA) "ফিল্টার ও সেটিংস" else "Filter & Settings",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = if (languageMode == LanguageMode.BANGLA) "ফিল্টার ও সেটিংস" else "Filter & Settings",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedEntity != null) {
                        val defaultTerm = if (selectedTermFilter == RmTermFilter.LONG) "LONG" else "SHORT"
                        onExecuteRepayTransfer(selectedEntity.account, if (!selectedEntity.isAccount) selectedEntity.name else null, selectedEntity.remainingLiability, defaultTerm)
                    } else {
                        onAddTransactionClick(TransactionType.TRANSFER)
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("rm_manager_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "Transfer Repay")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LanguageHelper.getString("repay_liability", languageMode),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Expandable Search Bar
            AnimatedVisibility(
                visible = isSearchExpanded,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (languageMode == LanguageMode.BANGLA) "আরএম অ্যাকাউন্ট বা লেবেল খুঁজুন..." else "Search RM accounts, labels, notes...",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { q ->
                                    val newMap = filterState.toMutableMap()
                                    if (q.isBlank()) {
                                        newMap.remove(RmManagerFilterSpec.FIELD_SEARCH)
                                    } else {
                                        newMap[RmManagerFilterSpec.FIELD_SEARCH] = FilterValue.Search(q)
                                    }
                                    updateFilterState(newMap)
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchFocusRequester)
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    val newMap = filterState.toMutableMap()
                                    newMap.remove(RmManagerFilterSpec.FIELD_SEARCH)
                                    updateFilterState(newMap)
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Unified Active Filter Bar (only displays extra qualifiers & search, keeping inline cycling pills uncluttered)
            val rmActiveBarSpec = remember { RmManagerFilterSpec.createSpec() }
            val extraBarState = remember(filterState) {
                filterState
                    .minus(RmManagerFilterSpec.FIELD_SOURCE)
                    .minus(RmManagerFilterSpec.FIELD_STATUS)
                    .minus(RmManagerFilterSpec.FIELD_PERIOD)
                    .minus(RmManagerFilterSpec.FIELD_TERM)
                    .minus(RmManagerFilterSpec.FIELD_SORT)
                    .minus(RmManagerFilterSpec.FIELD_HIDE_ZERO)
            }
            UnifiedActiveFilterBar(
                spec = rmActiveBarSpec,
                state = extraBarState,
                onFilterChange = { updatedExtra ->
                    val merged = filterState.toMutableMap()
                    val removedKeys = extraBarState.keys - updatedExtra.keys
                    for (k in removedKeys) merged.remove(k)
                    for ((k, v) in updatedExtra) merged[k] = v
                    updateFilterState(merged)
                },
                onOpenFilterDialog = { showMoreFilterSheet = true },
                languageMode = languageMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (selectedEntity != null) {
                // Drill-down Detail: Khatian Ledger (Side-by-Side Dr/Cr/Jer) & Timeline
                RmModernDetailView(
                    entity = selectedEntity,
                    languageMode = languageMode,
                    shortLongEnabled = shortLongEnabled,
                    onTransactionClick = onTransactionClick,
                    onRepayClick = {
                        val defaultTerm = if (selectedTermFilter == RmTermFilter.LONG) "LONG" else "SHORT"
                        onExecuteRepayTransfer(selectedEntity.account, if (!selectedEntity.isAccount) selectedEntity.name else null, selectedEntity.remainingLiability, defaultTerm)
                    },
                    onRepayWithTermClick = { amount, termStr ->
                        onExecuteRepayTransfer(selectedEntity.account, if (!selectedEntity.isAccount) selectedEntity.name else null, amount, termStr)
                    },
                    onToggleItemTerm = { tx ->
                        val nextTerm = when {
                            tx.termType.equals("LONG", ignoreCase = true) -> "NONE"
                            tx.termType.equals("NONE", ignoreCase = true) -> "SHORT"
                            else -> "LONG"
                        }
                        onSaveTransaction(tx.copy(termType = nextTerm))
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                if (languageMode == LanguageMode.BANGLA) {
                                    when (nextTerm) {
                                        "LONG" -> "দীর্ঘমেয়াদি (Long) হিসেবে চিহ্নিত হয়েছে"
                                        "NONE" -> "মেয়াদ সরানো হয়েছে (None)"
                                        else -> "স্বল্পমেয়াদি (Short) হিসেবে চিহ্নিত হয়েছে"
                                    }
                                } else {
                                    when (nextTerm) {
                                        "LONG" -> "Marked as Long Period"
                                        "NONE" -> "Period cleared (None)"
                                        else -> "Marked as Short Period"
                                    }
                                }
                            )
                        }
                    },
                    onRecordBorrowClick = {
                        onAddTransactionClick(TransactionType.INCOME)
                    },
                    onReconcileEntityClick = {
                        entityToReconcile = selectedEntity
                    },
                    onQuickReconcileTransaction = { tx ->
                        transactionForQuickReconcile = tx
                    },
                    onShareStatement = {
                        val text = RmManagerHelper.generateStatementText(selectedEntity, languageMode)
                        copyToClipboard(context, text)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                LanguageHelper.getString("statement_copied", languageMode)
                            )
                        }
                    }
                )
            } else {
                // Main Executive Dashboard & Cards
                RmModernMainView(
                    rmData = rmData,
                    listState = listState,
                    languageMode = languageMode,
                    selectedSourceFilter = selectedSourceFilter,
                    selectedStatusFilter = selectedStatusFilter,
                    selectedPeriodFilter = selectedPeriodFilter,
                    selectedTermFilter = selectedTermFilter,
                    shortLongEnabled = shortLongEnabled,
                    selectedSortOption = selectedSortOption,
                    hideZeroBalance = hideZeroBalance,
                    onCycleSource = {
                        val nextSource = when (selectedSourceFilter) {
                            RmSourceFilter.ALL -> RmSourceFilter.RM_ACCOUNTS
                            RmSourceFilter.RM_ACCOUNTS -> RmSourceFilter.RM_OTHERS
                            RmSourceFilter.RM_OTHERS -> RmSourceFilter.ALL
                        }
                        updateFilterState(RmManagerFilterSpec.withSourceFilter(filterState, nextSource))
                    },
                    onCycleStatus = {
                        val nextStatus = when (selectedStatusFilter) {
                            RmStatusFilter.ALL -> RmStatusFilter.PENDING
                            RmStatusFilter.PENDING -> RmStatusFilter.RECEIVABLE
                            RmStatusFilter.RECEIVABLE -> RmStatusFilter.SETTLED
                            RmStatusFilter.SETTLED -> RmStatusFilter.ALL
                        }
                        updateFilterState(RmManagerFilterSpec.withStatusFilter(filterState, nextStatus))
                    },
                    onCyclePeriod = {
                        val nextPeriod = when (selectedPeriodFilter) {
                            RmPeriodFilter.ALL_TIME -> RmPeriodFilter.THIS_MONTH
                            RmPeriodFilter.THIS_MONTH -> RmPeriodFilter.PREVIOUS_MONTH
                            RmPeriodFilter.PREVIOUS_MONTH -> RmPeriodFilter.LAST_3_MONTHS
                            RmPeriodFilter.LAST_3_MONTHS -> RmPeriodFilter.THIS_YEAR
                            RmPeriodFilter.THIS_YEAR -> RmPeriodFilter.ALL_TIME
                        }
                        updateFilterState(RmManagerFilterSpec.withPeriodFilter(filterState, nextPeriod))
                    },
                    onCycleTerm = {
                        val nextTerm = when (selectedTermFilter) {
                            RmTermFilter.ALL -> RmTermFilter.SHORT
                            RmTermFilter.SHORT -> RmTermFilter.LONG
                            RmTermFilter.LONG -> RmTermFilter.ALL
                        }
                        updateFilterState(RmManagerFilterSpec.withTermFilter(filterState, nextTerm))
                    },
                    onCycleSort = {
                        val nextSort = when (selectedSortOption) {
                            RmSortOption.HIGHEST_DUE -> RmSortOption.LOWEST_DUE
                            RmSortOption.LOWEST_DUE -> RmSortOption.MOST_REPAID
                            RmSortOption.MOST_REPAID -> RmSortOption.RECENT_ACTIVITY
                            RmSortOption.RECENT_ACTIVITY -> RmSortOption.NAME_AZ
                            RmSortOption.NAME_AZ -> RmSortOption.NAME_ZA
                            RmSortOption.NAME_ZA -> RmSortOption.HIGHEST_DUE
                        }
                        updateFilterState(RmManagerFilterSpec.withSort(filterState, nextSort))
                    },
                    onToggleHideZero = {
                        updateFilterState(RmManagerFilterSpec.withHideZero(filterState, !hideZeroBalance))
                    },
                    onSelectEntity = { selectedEntityId = it.id },
                    onRepayEntity = { entity ->
                        val defaultTerm = if (selectedTermFilter == RmTermFilter.LONG) "LONG" else "SHORT"
                        onExecuteRepayTransfer(entity.account, if (!entity.isAccount) entity.name else null, entity.remainingLiability, defaultTerm)
                    },
                    onReconcileEntity = { entity ->
                        entityToReconcile = entity
                    }
                )
            }
        }
    }

    // Quick Reconcile Confirmation Dialog for single transaction
    if (transactionForQuickReconcile != null) {
        val tx = transactionForQuickReconcile!!
        val isCurrentlyReconciled = tx.status == TransactionStatus.RECONCILED
        AlertDialog(
            onDismissRequest = { transactionForQuickReconcile = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = if (isCurrentlyReconciled) MaterialTheme.colorScheme.outline else SolidIncome,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = if (isCurrentlyReconciled)
                        LanguageHelper.getString("mark_as_unreconciled", languageMode)
                    else
                        LanguageHelper.getString("mark_as_reconciled", languageMode),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = if (languageMode == LanguageMode.BANGLA) {
                        "এই লেনদেনটি (৳ ${RmManagerHelper.formatAmount(tx.amount)}) মিলকরণ অবস্থা পরিবর্তন করবেন?"
                    } else {
                        "Toggle reconciled status for transaction (৳ ${RmManagerHelper.formatAmount(tx.amount)})?"
                    },
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newStatus = if (isCurrentlyReconciled) TransactionStatus.NONE else TransactionStatus.RECONCILED
                        onUpdateTransactions(listOf(tx.copy(status = newStatus)))
                        transactionForQuickReconcile = null
                        refreshTrigger++
                        Toast.makeText(
                            context,
                            LanguageHelper.getString("reconcile_success", languageMode),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isCurrentlyReconciled) MaterialTheme.colorScheme.error else SolidIncome)
                ) {
                    Text(
                        text = if (isCurrentlyReconciled)
                            LanguageHelper.getString("mark_as_unreconciled", languageMode)
                        else
                            LanguageHelper.getString("mark_as_reconciled", languageMode),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionForQuickReconcile = null }) {
                    Text(LanguageHelper.getString("cancel", languageMode).ifEmpty { "Cancel" })
                }
            }
        )
    }

    // Entity Balance Reconciliation BottomSheet (Accounts & RM Others Labels)
    if (entityToReconcile != null) {
        val targetEntity = entityToReconcile!!
        val currentNetBalance = targetEntity.netBalance

        RmEntityReconcileBottomSheet(
            entity = targetEntity,
            currentNetBalance = currentNetBalance,
            languageMode = languageMode,
            onDismiss = { entityToReconcile = null },
            onConfirm = { targetNetBalance ->
                // diff = targetNet - currentNet
                // diff < 0 => balance goes more negative (due increases / receivable decreases) => EXPENSE credited out of RM account (Dr in RM Manager)
                // diff > 0 => balance goes more positive (due repaid / receivable increases) => INCOME debited into RM account (Cr in RM Manager)
                val diff = targetNetBalance - currentNetBalance
                val matchedLabelRef = RmManagerHelper.resolveReconcileReferenceNo(targetEntity)
                if (abs(diff) >= 0.01) {
                    if (targetEntity.isAccount && targetEntity.account != null) {
                        val targetAcc = targetEntity.account
                        val labelNotePrefix = if (matchedLabelRef.isNotBlank()) "#${matchedLabelRef.split(",").first().trim()} " else ""
                        val adjustmentTx = if (diff < 0) {
                            Transaction(
                                type = TransactionType.EXPENSE,
                                amount = abs(diff),
                                debitAccountId = null,
                                creditAccountId = targetAcc.id,
                                referenceNo = matchedLabelRef,
                                note = "${labelNotePrefix}RM Liability Adjustment (Reconciliation)",
                                payeeOrPayer = "${targetAcc.localizedName(languageMode)} Debit",
                                status = TransactionStatus.RECONCILED,
                                dateEpochMs = System.currentTimeMillis()
                            )
                        } else {
                            Transaction(
                                type = TransactionType.INCOME,
                                amount = abs(diff),
                                debitAccountId = targetAcc.id,
                                creditAccountId = null,
                                referenceNo = matchedLabelRef,
                                note = "${labelNotePrefix}RM Repayment Adjustment (Reconciliation)",
                                payeeOrPayer = "${targetAcc.localizedName(languageMode)} Credit",
                                status = TransactionStatus.RECONCILED,
                                dateEpochMs = System.currentTimeMillis()
                            )
                        }
                        onSaveTransaction(adjustmentTx)
                    } else {
                        // Label Reconciliation in RM Others:
                        // Uses exact matched label from previous entry and ONLY marks this reconciliation entry as RECONCILED
                        val rmOthersAcc = targetEntity.account
                            ?: allAccounts.firstOrNull { RmManagerHelper.isExcludedAccount(it) }
                            ?: allAccounts.firstOrNull { it.nameEn.contains("RM Others", ignoreCase = true) || it.nameBn.contains("আরএম অন্যান্য", ignoreCase = true) }
                            ?: allAccounts.firstOrNull()

                        val rmAccId = rmOthersAcc?.id
                        val effectiveLabel = matchedLabelRef.ifBlank { targetEntity.name }
                        val adjustmentTx = if (diff < 0) {
                            Transaction(
                                type = TransactionType.EXPENSE,
                                amount = abs(diff),
                                debitAccountId = null,
                                creditAccountId = rmAccId,
                                referenceNo = effectiveLabel,
                                note = "#$effectiveLabel Reconcile Adjustment",
                                payeeOrPayer = "$effectiveLabel Debit",
                                status = TransactionStatus.RECONCILED,
                                dateEpochMs = System.currentTimeMillis()
                            )
                        } else {
                            Transaction(
                                type = TransactionType.INCOME,
                                amount = abs(diff),
                                debitAccountId = rmAccId,
                                creditAccountId = null,
                                referenceNo = effectiveLabel,
                                note = "#$effectiveLabel Repay Adjustment",
                                payeeOrPayer = "$effectiveLabel Credit",
                                status = TransactionStatus.RECONCILED,
                                dateEpochMs = System.currentTimeMillis()
                            )
                        }
                        onSaveTransaction(adjustmentTx)
                    }
                    refreshTrigger++
                    Toast.makeText(
                        context,
                        LanguageHelper.getString("reconcile_success", languageMode),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        if (languageMode == LanguageMode.BANGLA) "জের ইতিমধ্যেই মিলে আছে" else "Balance already matches",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                entityToReconcile = null
            }
        )
    }

    val rmSpec = remember { RmManagerFilterSpec.createSpec() }

    if (showSortFilterSheet) {
        val effectiveActiveState = if (shortLongEnabled) filterState else filterState.minus(RmManagerFilterSpec.FIELD_TERM)
        RmSortFilterSheet(
            sortOption = selectedSortOption,
            statusFilter = selectedStatusFilter,
            periodFilter = selectedPeriodFilter,
            termFilter = selectedTermFilter,
            shortLongEnabled = shortLongEnabled,
            hideZeroBalance = hideZeroBalance,
            hasActiveFilters = rmSpec.isActive(effectiveActiveState),
            languageMode = languageMode,
            onSortChange = { updateFilterState(RmManagerFilterSpec.withSort(filterState, it)) },
            onStatusChange = { updateFilterState(RmManagerFilterSpec.withStatusFilter(filterState, it)) },
            onPeriodChange = { updateFilterState(RmManagerFilterSpec.withPeriodFilter(filterState, it)) },
            onTermChange = { updateFilterState(RmManagerFilterSpec.withTermFilter(filterState, it)) },
            onShortLongEnabledChange = { enabled -> rmPrefs.setEnableShortLongPeriod(enabled) },
            onHideZeroChange = { updateFilterState(RmManagerFilterSpec.withHideZero(filterState, it)) },
            onMoreFilters = {
                showSortFilterSheet = false
                showMoreFilterSheet = true
            },
            onClearFilters = {
                updateFilterState(emptyMap())
                showSortFilterSheet = false
            },
            onDismiss = { showSortFilterSheet = false }
        )
    }

    if (showMoreFilterSheet) {
        RmMoreFilterSheet(
            filterState = filterState,
            languageMode = languageMode,
            shortLongEnabled = shortLongEnabled,
            resultCountProvider = { candidateState ->
                val q = RmManagerFilterSpec.getSearchQuery(candidateState)
                val cat = RmManagerFilterSpec.getCategory(candidateState)
                val src = RmManagerFilterSpec.getSourceFilter(candidateState)
                val st = RmManagerFilterSpec.getStatusFilter(candidateState)
                val per = RmManagerFilterSpec.getPeriodFilter(candidateState)
                val trm = if (shortLongEnabled) RmManagerFilterSpec.getTermFilter(candidateState) else RmTermFilter.ALL
                val hz = RmManagerFilterSpec.getHideZero(candidateState)
                val s = RmManagerFilterSpec.getSort(candidateState)
                RmManagerHelper.computeRmManagerData(
                    allAccounts = allAccounts,
                    allTransactions = allTransactions,
                    searchQuery = q,
                    filterCategory = cat,
                    sortOption = s,
                    languageMode = languageMode,
                    includeKeyword = filterConfig.includeKeyword,
                    excludeKeyword = filterConfig.excludeKeyword,
                    sourceFilter = src,
                    statusFilter = st,
                    periodFilter = per,
                    hideZeroBalance = hz,
                    termFilter = trm
                ).allEntities.size
            },
            onApply = { newState ->
                updateFilterState(newState)
                showMoreFilterSheet = false
            },
            onDismiss = { showMoreFilterSheet = false }
        )
    }
}

/**
 * Main RM Dashboard with Negative Liability Summary and Quick Action Entity Cards.
 */
@Composable
private fun RmModernMainView(
    rmData: RmManagerHelper.RmManagerScreenData,
    listState: LazyListState,
    languageMode: LanguageMode,
    selectedSourceFilter: RmSourceFilter,
    selectedStatusFilter: RmStatusFilter,
    selectedPeriodFilter: RmPeriodFilter,
    selectedTermFilter: RmTermFilter,
    shortLongEnabled: Boolean,
    selectedSortOption: RmSortOption,
    hideZeroBalance: Boolean,
    onCycleSource: () -> Unit,
    onCycleStatus: () -> Unit,
    onCyclePeriod: () -> Unit,
    onCycleTerm: () -> Unit,
    onCycleSort: () -> Unit,
    onToggleHideZero: () -> Unit,
    onSelectEntity: (RmEntityBreakdown) -> Unit,
    onRepayEntity: (RmEntityBreakdown) -> Unit,
    onReconcileEntity: (RmEntityBreakdown) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // --- 1. Executive Hero Dashboard Card ---
        item {
            RmExecutiveHeroCard(
                rmData = rmData,
                languageMode = languageMode
            )
        }

        // --- 2. Compact Cycling Filter & Sort Bar: Source -> Status -> Period -> Term -> Sort -> Hide 0 ---
        item {
            RmQuickFilterBar(
                sourceFilter = selectedSourceFilter,
                statusFilter = selectedStatusFilter,
                periodFilter = selectedPeriodFilter,
                termFilter = selectedTermFilter,
                shortLongEnabled = shortLongEnabled,
                sortOption = selectedSortOption,
                hideZeroBalance = hideZeroBalance,
                languageMode = languageMode,
                onCycleSource = onCycleSource,
                onCycleStatus = onCycleStatus,
                onCyclePeriod = onCyclePeriod,
                onCycleTerm = onCycleTerm,
                onCycleSort = onCycleSort,
                onToggleHideZero = onToggleHideZero,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // --- 3. Entities List Header ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (languageMode == LanguageMode.BANGLA) "খতিয়ান" else "Ledger",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${rmData.allEntities.size} ${if (languageMode == LanguageMode.BANGLA) "টি" else "entities"}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // --- 4. Entity Cards (grouped by Month when sorted by Recent Activity) ---
        if (rmData.allEntities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = LanguageHelper.getString("no_rm_found", languageMode),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (languageMode == LanguageMode.BANGLA)
                                "একাউন্টের নামের সাথে আলাদা 'RM' রাখুন অথবা লেনদেনে হ্যাশট্যাগ (#ট্যাগ) ব্যবহার করুন"
                            else
                                "Add accounts with 'RM' in name or add transactions with labels/payees",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (selectedSortOption == RmSortOption.RECENT_ACTIVITY) {
            val groupedByMonth = rmData.allEntities.groupBy {
                RmManagerHelper.getMonthSectionKey(it.lastActivityEpochMs)
            }.toSortedMap(compareByDescending { it })

            groupedByMonth.forEach { (monthKey, entitiesInMonth) ->
                val sampleTs = entitiesInMonth.firstOrNull()?.lastActivityEpochMs ?: 0L
                val monthLabel = RmManagerHelper.getMonthSectionLabel(sampleTs, languageMode)
                item(key = "month_header_$monthKey") {
                    RmMonthSectionHeader(
                        title = monthLabel,
                        count = entitiesInMonth.size,
                        languageMode = languageMode
                    )
                }
                items(entitiesInMonth, key = { it.id }) { entity ->
                    RmModernEntityCard(
                        entity = entity,
                        languageMode = languageMode,
                        shortLongEnabled = shortLongEnabled,
                        onClick = { onSelectEntity(entity) },
                        onRepayClick = { onRepayEntity(entity) },
                        onReconcileClick = { onReconcileEntity(entity) }
                    )
                }
            }
        } else {
            items(rmData.allEntities, key = { it.id }) { entity ->
                RmModernEntityCard(
                    entity = entity,
                    languageMode = languageMode,
                    shortLongEnabled = shortLongEnabled,
                    onClick = { onSelectEntity(entity) },
                    onRepayClick = { onRepayEntity(entity) },
                    onReconcileClick = { onReconcileEntity(entity) }
                )
            }
        }
    }
}

@Composable
private fun RmMonthSectionHeader(
    title: String,
    count: Int,
    languageMode: LanguageMode
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ) {
            Text(
                text = if (languageMode == LanguageMode.BANGLA) "$count টি" else "$count",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun RmQuickFilterBar(
    sourceFilter: RmSourceFilter,
    statusFilter: RmStatusFilter,
    periodFilter: RmPeriodFilter,
    termFilter: RmTermFilter,
    shortLongEnabled: Boolean,
    sortOption: RmSortOption,
    hideZeroBalance: Boolean,
    languageMode: LanguageMode,
    onCycleSource: () -> Unit,
    onCycleStatus: () -> Unit,
    onCyclePeriod: () -> Unit,
    onCycleTerm: () -> Unit,
    onCycleSort: () -> Unit,
    onToggleHideZero: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = languageMode == LanguageMode.BANGLA

    val consumeHorizontalScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                return Offset(available.x, 0f)
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                return Velocity(available.x, 0f)
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .nestedScroll(consumeHorizontalScroll)
            .horizontalScroll(rememberScrollState())
            .testTag("rm_quick_filter_bar"),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Source Cycle: All -> RM Accounts -> RM Others -> All
        val sourceIcon = when (sourceFilter) {
            RmSourceFilter.RM_ACCOUNTS -> Icons.Default.AccountBalance
            RmSourceFilter.RM_OTHERS -> Icons.AutoMirrored.Filled.ReceiptLong
            RmSourceFilter.ALL -> Icons.Default.Layers
        }
        val sourceLabel = when (sourceFilter) {
            RmSourceFilter.RM_ACCOUNTS -> if (isBn) "আরএম অ্যাকাউন্ট" else "RM Accounts"
            RmSourceFilter.RM_OTHERS -> if (isBn) "আরএম অন্যান্য" else "RM Others"
            RmSourceFilter.ALL -> if (isBn) "সব" else "All"
        }
        RmCompactPill(
            icon = sourceIcon,
            label = sourceLabel,
            isActive = sourceFilter != RmSourceFilter.ALL,
            activeColor = SolidPrimary,
            modifier = Modifier.testTag("rm_source_cycle_button"),
            onClick = onCycleSource
        )

        // 2. Status Cycle: All -> Due -> Receivable -> Settled -> All
        val statusIcon = when (statusFilter) {
            RmStatusFilter.PENDING -> Icons.AutoMirrored.Filled.TrendingDown
            RmStatusFilter.RECEIVABLE -> Icons.AutoMirrored.Filled.TrendingUp
            RmStatusFilter.SETTLED -> Icons.Default.CheckCircle
            RmStatusFilter.ALL -> Icons.Default.DoneAll
        }
        val statusLabel = when (statusFilter) {
            RmStatusFilter.PENDING -> if (isBn) "বকেয়া" else "Due"
            RmStatusFilter.RECEIVABLE -> if (isBn) "পাওনা" else "Receivable"
            RmStatusFilter.SETTLED -> if (isBn) "পরিশোধিত" else "Settled"
            RmStatusFilter.ALL -> if (isBn) "সব" else "All"
        }
        val statusActiveColor = when (statusFilter) {
            RmStatusFilter.PENDING -> MaterialTheme.colorScheme.error
            RmStatusFilter.RECEIVABLE -> SolidIncome
            else -> SolidPrimary
        }
        RmCompactPill(
            icon = statusIcon,
            label = statusLabel,
            isActive = statusFilter != RmStatusFilter.ALL,
            activeColor = statusActiveColor,
            modifier = Modifier.testTag("rm_status_cycle_button"),
            onClick = onCycleStatus
        )

        // 3. Period Cycle: All Time -> This Month -> Previous Month -> Last 3 Months -> This Year -> All Time
        val periodLabel = when (periodFilter) {
            RmPeriodFilter.ALL_TIME -> if (isBn) "সব সময়" else "All Time"
            RmPeriodFilter.THIS_MONTH -> if (isBn) "এই মাস" else "This Month"
            RmPeriodFilter.PREVIOUS_MONTH -> if (isBn) "গত মাস" else "Prev Month"
            RmPeriodFilter.LAST_3_MONTHS -> if (isBn) "গত ৩ মাস" else "3 Months"
            RmPeriodFilter.THIS_YEAR -> if (isBn) "এই বছর" else "This Year"
        }
        RmCompactPill(
            icon = Icons.Default.DateRange,
            label = periodLabel,
            isActive = periodFilter != RmPeriodFilter.ALL_TIME,
            activeColor = SolidPrimary,
            modifier = Modifier.testTag("rm_period_cycle_button"),
            onClick = onCyclePeriod
        )

        // 3.5. Term Cycle: All -> Short -> Long -> All (only when enabled in Settings)
        if (shortLongEnabled) {
            val termLabel = when (termFilter) {
                RmTermFilter.ALL -> if (isBn) "সব মেয়াদ" else "All Term"
                RmTermFilter.SHORT -> if (isBn) "স্বল্প (Short)" else "Short"
                RmTermFilter.LONG -> if (isBn) "দীর্ঘ (Long)" else "Long"
            }
            val termActiveColor = when (termFilter) {
                RmTermFilter.LONG -> MaterialTheme.colorScheme.tertiary
                else -> SolidPrimary
            }
            RmCompactPill(
                icon = if (termFilter == RmTermFilter.LONG) Icons.Default.History else Icons.Default.Timeline,
                label = termLabel,
                isActive = termFilter != RmTermFilter.ALL,
                activeColor = termActiveColor,
                modifier = Modifier.testTag("rm_term_cycle_button"),
                onClick = onCycleTerm
            )
        }

        // 4. Sort Cycle
        val sortIcon = when (sortOption) {
            RmSortOption.HIGHEST_DUE -> Icons.Default.ArrowDownward
            RmSortOption.LOWEST_DUE -> Icons.Default.ArrowUpward
            RmSortOption.MOST_REPAID -> Icons.Default.Payment
            RmSortOption.RECENT_ACTIVITY -> Icons.Default.History
            RmSortOption.NAME_AZ, RmSortOption.NAME_ZA -> Icons.Default.Sort
        }
        val sortLabel = when (sortOption) {
            RmSortOption.HIGHEST_DUE -> if (isBn) "বেশি → কম" else "High → Low"
            RmSortOption.LOWEST_DUE -> if (isBn) "কম → বেশি" else "Low → High"
            RmSortOption.MOST_REPAID -> if (isBn) "সর্বাধিক পরিশোধ" else "Most Repaid"
            RmSortOption.RECENT_ACTIVITY -> if (isBn) "সাম্প্রতিক" else "Recent"
            RmSortOption.NAME_AZ -> "A → Z"
            RmSortOption.NAME_ZA -> "Z → A"
        }
        RmCompactPill(
            icon = sortIcon,
            label = sortLabel,
            isActive = sortOption != RmSortOption.HIGHEST_DUE,
            activeColor = SolidPrimary,
            modifier = Modifier.testTag("rm_sort_cycle_button"),
            onClick = onCycleSort
        )

        // 5. Hide 0 Toggle
        RmCompactPill(
            icon = if (hideZeroBalance) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            label = if (isBn) "০ লুকান" else "Hide 0",
            isActive = hideZeroBalance,
            activeColor = SolidPrimary,
            modifier = Modifier.testTag("rm_hide_zero_button"),
            onClick = onToggleHideZero
        )
    }
}

@Composable
private fun RmCompactPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean = false,
    activeColor: Color = SolidPrimary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (isActive) activeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val borderColor = if (isActive) activeColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val contentColor = if (isActive) activeColor else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(0.85.dp, borderColor),
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(12.5.dp)
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Executive Hero Dashboard Card with negative liability representation.
 */
@Composable
private fun RmExecutiveHeroCard(
    rmData: RmManagerHelper.RmManagerScreenData,
    languageMode: LanguageMode
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (rmData.totalOutstandingLiability > 0)
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            else
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(12.dp)
        ) {
            // Header row with Icon & Pending Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (rmData.totalOutstandingLiability > 0)
                            MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        else
                            SolidIncome.copy(alpha = 0.15f),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = if (rmData.totalOutstandingLiability > 0) MaterialTheme.colorScheme.error else SolidIncome,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LanguageHelper.getString("total_resting_liability", languageMode),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        rmData.totalOutstandingLiability > 0.001 -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                        rmData.totalReceivable > 0.001 -> SolidIncome.copy(alpha = 0.18f)
                        else -> SolidIncome.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = when {
                            rmData.totalOutstandingLiability > 0.001 && rmData.totalReceivable > 0.001 ->
                                if (languageMode == LanguageMode.BANGLA)
                                    "${rmData.pendingCount + rmData.partiallyRepaidCount} বকেয়া • ${rmData.receivableCount} পাওনা"
                                else
                                    "${rmData.pendingCount + rmData.partiallyRepaidCount} Due • ${rmData.receivableCount} Rec."
                            rmData.totalOutstandingLiability > 0.001 ->
                                "${rmData.pendingCount + rmData.partiallyRepaidCount} ${if (languageMode == LanguageMode.BANGLA) "টি বকেয়া" else "Pending"}"
                            rmData.totalReceivable > 0.001 ->
                                "${rmData.receivableCount} ${if (languageMode == LanguageMode.BANGLA) "টি পাওনা" else "Receivable"}"
                            else ->
                                if (languageMode == LanguageMode.BANGLA) "সব পরিশোধিত" else "All Settled"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            rmData.totalOutstandingLiability > 0.001 -> MaterialTheme.colorScheme.onErrorContainer
                            else -> SolidIncome
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Primary Balance Row (Due Liability and/or Receivable)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    val showReceivableAsMain = rmData.totalOutstandingLiability <= 0.001 && rmData.totalReceivable > 0.001
                    Text(
                        text = when {
                            rmData.totalOutstandingLiability > 0.001 -> "-৳"
                            showReceivableAsMain -> "+৳"
                            else -> "৳"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rmData.totalOutstandingLiability > 0.001) MaterialTheme.colorScheme.error else SolidIncome,
                        modifier = Modifier.padding(bottom = 2.dp, end = 3.dp)
                    )
                    Text(
                        text = RmManagerHelper.formatAmount(
                            if (showReceivableAsMain) rmData.totalReceivable else rmData.totalOutstandingLiability
                        ),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (rmData.totalOutstandingLiability > 0.001) MaterialTheme.colorScheme.error else SolidIncome
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showReceivableAsMain) {
                            if (languageMode == LanguageMode.BANGLA) "পাওনা আছে" else "receivable"
                        } else {
                            if (languageMode == LanguageMode.BANGLA) "পরিশোধ বাকি (জের)" else "due liability"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                if (rmData.totalOutstandingLiability > 0.001 && rmData.totalReceivable > 0.001) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SolidIncome.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (languageMode == LanguageMode.BANGLA)
                                "পাওনা: +৳${RmManagerHelper.formatAmount(rmData.totalReceivable)}"
                            else
                                "Rec: +৳${RmManagerHelper.formatAmount(rmData.totalReceivable)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SolidIncome,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dual Inflow (Dr) vs Repaid (Cr)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Total Borrowed / Inflow (Dr)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "গৃহীত দেনা (Dr)" else "Total Liability (Dr)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = "৳ ${RmManagerHelper.formatAmount(rmData.totalGrossBorrowed)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Total Repaid / Settled (Cr)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SolidIncome.copy(alpha = 0.15f),
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SolidIncome,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "পরিশোধিত (Cr)" else "Total Repaid (Cr)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = "৳ ${RmManagerHelper.formatAmount(rmData.totalGrossRepaid)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SolidIncome
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Overall Repayment Progress Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LanguageHelper.getString("repayment_progress", languageMode),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(rmData.overallRepaymentProgress * 100).toInt()}% ${if (languageMode == LanguageMode.BANGLA) "পরিশোধিত" else "Repaid"}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rmData.overallRepaymentProgress >= 1f) SolidIncome else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { rmData.overallRepaymentProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (rmData.overallRepaymentProgress >= 1f) SolidIncome else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

/**
 * Modern Entity Card with negative liability balances, side-by-side metric pills, and Quick Actions.
 */
@Composable
private fun RmModernEntityCard(
    entity: RmEntityBreakdown,
    languageMode: LanguageMode,
    shortLongEnabled: Boolean = true,
    onClick: () -> Unit,
    onRepayClick: () -> Unit,
    onReconcileClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Avatar, Name, Type Chip, Reconcile/Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Avatar Circle with Initials
                    Surface(
                        shape = CircleShape,
                        color = if (entity.isAccount)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = entity.name.take(2).uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (entity.isAccount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = entity.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (entity.isAccount)
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                else
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = if (entity.isAccount) {
                                        if (languageMode == LanguageMode.BANGLA) "আরএম একাউন্ট" else "RM Account"
                                    } else {
                                        if (languageMode == LanguageMode.BANGLA) "আরএম অন্যান্য" else "RM Others"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (entity.isAccount) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${entity.khatianLedgerRows.size} ${if (languageMode == LanguageMode.BANGLA) "টি এন্ট্রি" else "entries"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // Status Badge
                when (entity.status) {
                    RmRepaymentStatus.RECEIVABLE -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolidIncome.copy(alpha = 0.16f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = SolidIncome,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (languageMode == LanguageMode.BANGLA) "পাওনা আছে" else "Receivable",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SolidIncome
                                )
                            }
                        }
                    }
                    RmRepaymentStatus.SETTLED -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolidIncome.copy(alpha = 0.15f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SolidIncome,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = LanguageHelper.getString("fully_settled", languageMode),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SolidIncome
                                )
                            }
                        }
                    }
                    RmRepaymentStatus.PARTIALLY_REPAID -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = "${(entity.repaymentProgressPercent * 100).toInt()}% ${if (languageMode == LanguageMode.BANGLA) "পরিশোধ" else "Repaid"}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    RmRepaymentStatus.UNPAID -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = LanguageHelper.getString("pending_repayment", languageMode),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Financial Metrics Row (Side by side): Borrowed vs Repaid vs Running Jer Balance (Negative)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Total Borrowed (Dr)
                    Column {
                        Text(
                            text = if (languageMode == LanguageMode.BANGLA) "গৃহীত দায় (Dr)" else "Borrowed (Dr)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "৳ ${RmManagerHelper.formatAmount(entity.totalBorrowed)}",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Total Repaid (Cr)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (languageMode == LanguageMode.BANGLA) "পরিশোধ (Cr)" else "Repaid (Cr)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "৳ ${RmManagerHelper.formatAmount(entity.totalRepaid)}",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SolidIncome
                        )
                    }

                    // Net Remaining Jer Balance (Negative if due)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = LanguageHelper.getString("total_jer", languageMode),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = RmManagerHelper.formatSignedLiabilityAmount(entity.netBalance),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (entity.netBalance < 0) MaterialTheme.colorScheme.error else SolidIncome
                        )
                    }
                }
            }

            // Short / Long Split Badges (only when enabled in Settings and non-zero buckets exist)
            if (shortLongEnabled) {
                val badges = buildList {
                    entity.shortSummary?.let { s ->
                        if (s.remainingLiability > 0.001) add(Triple(if (languageMode == LanguageMode.BANGLA) "স্বল্প দেনা" else "Short Due", "-৳${RmManagerHelper.formatAmount(s.remainingLiability)}", MaterialTheme.colorScheme.error))
                        if (s.remainingReceivable > 0.001) add(Triple(if (languageMode == LanguageMode.BANGLA) "স্বল্প পাওনা" else "Short Rec", "+৳${RmManagerHelper.formatAmount(s.remainingReceivable)}", SolidIncome))
                    }
                    entity.longSummary?.let { l ->
                        if (l.remainingLiability > 0.001) add(Triple(if (languageMode == LanguageMode.BANGLA) "দীর্ঘ দেনা" else "Long Due", "-৳${RmManagerHelper.formatAmount(l.remainingLiability)}", MaterialTheme.colorScheme.tertiary))
                        if (l.remainingReceivable > 0.001) add(Triple(if (languageMode == LanguageMode.BANGLA) "দীর্ঘ পাওনা" else "Long Rec", "+৳${RmManagerHelper.formatAmount(l.remainingReceivable)}", SolidIncome))
                    }
                }
                if (badges.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        badges.forEach { (title, amountStr, tint) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tint.copy(alpha = 0.12f),
                                border = BorderStroke(0.6.dp, tint.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = tint
                                    )
                                    Text(
                                        text = amountStr,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tint
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { entity.repaymentProgressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (entity.status == RmRepaymentStatus.SETTLED) SolidIncome else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: From left: Ledger, Reconciled, Transfer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Ledger Button (Left)
                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (languageMode == LanguageMode.BANGLA) "খতিয়ান" else "Ledger",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 2. Reconciled Button (Middle)
                OutlinedButton(
                    onClick = onReconcileClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = SolidIncome,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (languageMode == LanguageMode.BANGLA) "মিলকরণ" else "Reconciled",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SolidIncome,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3. Transfer Button (Right)
                Button(
                    onClick = onRepayClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (entity.remainingLiability > 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (entity.remainingLiability > 0)
                            MaterialTheme.colorScheme.onPrimary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (languageMode == LanguageMode.BANGLA) "ট্রান্সফার" else "Transfer",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Drill-down Detail View featuring side-by-side Khatian (খতিয়ান - জের) Ledger and Modern Timeline.
 */
@Composable
private fun RmModernDetailView(
    entity: RmEntityBreakdown,
    languageMode: LanguageMode,
    shortLongEnabled: Boolean = true,
    onTransactionClick: (Transaction) -> Unit,
    onRepayClick: () -> Unit,
    onRepayWithTermClick: (amount: Double, termType: String) -> Unit = { amt, _ -> onRepayClick() },
    onToggleItemTerm: (Transaction) -> Unit = {},
    onRecordBorrowClick: () -> Unit,
    onReconcileEntityClick: () -> Unit,
    onQuickReconcileTransaction: (Transaction) -> Unit,
    onShareStatement: () -> Unit
) {
    val context = LocalContext.current
    val tabFilterPrefs = remember { TabFilterPreferences.getInstance(context) }
    var detailViewMode by remember { mutableStateOf(tabFilterPrefs.rmDetailViewMode) }
    var timelineFilter by remember { mutableStateOf(tabFilterPrefs.rmTimelineFilter) }
    var isSeparateMode by remember { mutableStateOf(false) }

    LaunchedEffect(detailViewMode, timelineFilter) {
        tabFilterPrefs.rmDetailViewMode = detailViewMode
        tabFilterPrefs.rmTimelineFilter = timelineFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // --- 1. Entity Hero Summary Card (Exact compact size & padding matching front card) ---
        item {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    if (entity.netBalance < 0)
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                    else
                                        SolidIncome.copy(alpha = 0.15f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    // Header: Name & Type + Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (entity.isAccount)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = entity.name.take(2).uppercase(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entity.isAccount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = entity.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (entity.isAccount) {
                                        if (languageMode == LanguageMode.BANGLA) "আরএম একাউন্ট" else "RM Account"
                                    } else {
                                        if (languageMode == LanguageMode.BANGLA) "আরএম অন্যান্য" else "RM Others"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Status Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when (entity.status) {
                                RmRepaymentStatus.RECEIVABLE -> SolidIncome.copy(alpha = 0.18f)
                                RmRepaymentStatus.SETTLED -> SolidIncome.copy(alpha = 0.15f)
                                RmRepaymentStatus.PARTIALLY_REPAID -> Color(0xFFFFF3E0)
                                RmRepaymentStatus.UNPAID -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                            }
                        ) {
                            Text(
                                text = when (entity.status) {
                                    RmRepaymentStatus.RECEIVABLE -> if (languageMode == LanguageMode.BANGLA) "পাওনা আছে" else "Receivable"
                                    RmRepaymentStatus.SETTLED -> LanguageHelper.getString("fully_settled", languageMode)
                                    RmRepaymentStatus.PARTIALLY_REPAID -> "${(entity.repaymentProgressPercent * 100).toInt()}% ${if (languageMode == LanguageMode.BANGLA) "পরিশোধ" else "Repaid"}"
                                    RmRepaymentStatus.UNPAID -> if (languageMode == LanguageMode.BANGLA) "বকেয়া" else "Pending"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (entity.status) {
                                    RmRepaymentStatus.RECEIVABLE -> SolidIncome
                                    RmRepaymentStatus.SETTLED -> SolidIncome
                                    RmRepaymentStatus.PARTIALLY_REPAID -> Color(0xFFE65100)
                                    RmRepaymentStatus.UNPAID -> MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Negative / Positive Net Balance (জের)
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (entity.netBalance < 0) "-৳" else if (entity.netBalance > 0.001) "+৳" else "৳",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (entity.netBalance < 0) MaterialTheme.colorScheme.error else SolidIncome,
                            modifier = Modifier.padding(bottom = 2.dp, end = 3.dp)
                        )
                        Text(
                            text = RmManagerHelper.formatAmount(entity.netBalance),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (entity.netBalance < 0) MaterialTheme.colorScheme.error else SolidIncome
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (entity.netBalance > 0.001) {
                                if (languageMode == LanguageMode.BANGLA) "বর্তমান জের (পাওনা)" else "Current Balance (Receivable)"
                            } else if (entity.netBalance < -0.001) {
                                if (languageMode == LanguageMode.BANGLA) "বর্তমান জের (বকেয়া)" else "Current Balance (Due)"
                            } else {
                                if (languageMode == LanguageMode.BANGLA) "বর্তমান জের (পরিশোধিত)" else "Current Balance (Settled)"
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dr vs Cr Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Dr
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = LanguageHelper.getString("debit_col", languageMode),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = "৳ ${RmManagerHelper.formatAmount(entity.totalBorrowed)}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Total Cr
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SolidIncome.copy(alpha = 0.15f),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = SolidIncome,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = LanguageHelper.getString("credit_col", languageMode),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = "৳ ${RmManagerHelper.formatAmount(entity.totalRepaid)}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SolidIncome
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress Bar
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = LanguageHelper.getString("repayment_progress", languageMode),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(entity.repaymentProgressPercent * 100).toInt()}% ${if (languageMode == LanguageMode.BANGLA) "পরিশোধিত" else "Repaid"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (entity.status == RmRepaymentStatus.SETTLED) SolidIncome else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { entity.repaymentProgressPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (entity.status == RmRepaymentStatus.SETTLED) SolidIncome else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Action Buttons: from left Ledger, Reconciled, Transfer, Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Ledger Button (Left)
                        val isLedgerSelected = detailViewMode == RmDetailViewMode.KHATIAN_LEDGER
                        OutlinedButton(
                            onClick = { detailViewMode = RmDetailViewMode.KHATIAN_LEDGER },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isLedgerSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                contentColor = if (isLedgerSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isLedgerSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "খতিয়ান" else "Ledger",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // 2. Reconciled Button (Middle)
                        OutlinedButton(
                            onClick = onReconcileEntityClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SolidIncome.copy(alpha = 0.12f),
                                contentColor = SolidIncome
                            ),
                            border = BorderStroke(1.dp, SolidIncome.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1.05f)
                                .height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = SolidIncome,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "মিলকরণ" else "Reconciled",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                color = SolidIncome
                            )
                        }

                        // 3. Transfer Button (Right)
                        Button(
                            onClick = onRepayClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.05f)
                                .height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (languageMode == LanguageMode.BANGLA) "ট্রান্সফার" else "Transfer",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Share / Statement
                        IconButton(
                            onClick = onShareStatement,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // --- 1.5. Combined / Separate (Short & Long) Bucket Toggle ---
        if (shortLongEnabled && (entity.shortSummary != null || entity.longSummary != null)) {
            item {
                val isBn = languageMode == LanguageMode.BANGLA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (!isSeparateMode) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (!isSeparateMode) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { isSeparateMode = false }
                                    .testTag("rm_detail_combined_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isBn) "একসাথে (Combined)" else "Combined",
                                        fontSize = 12.sp,
                                        fontWeight = if (!isSeparateMode) FontWeight.Bold else FontWeight.Medium,
                                        color = if (!isSeparateMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (isSeparateMode) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (isSeparateMode) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { isSeparateMode = true }
                                    .testTag("rm_detail_separate_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isBn) "আলাদা (Separate)" else "Separate",
                                        fontSize = 12.sp,
                                        fontWeight = if (isSeparateMode) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSeparateMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (isSeparateMode) {
                        val bucketList = buildList {
                            entity.shortSummary?.let { s ->
                                if (s.remainingLiability > 0.001) add(
                                    RmBucketCardData(
                                        title = if (isBn) "দেনা • স্বল্পমেয়াদি" else "Payable • Short",
                                        amount = s.remainingLiability,
                                        isPayable = true,
                                        termKey = "SHORT",
                                        entryCount = s.entryCount
                                    )
                                )
                                if (s.remainingReceivable > 0.001) add(
                                    RmBucketCardData(
                                        title = if (isBn) "পাওনা • স্বল্পমেয়াদি" else "Receivable • Short",
                                        amount = s.remainingReceivable,
                                        isPayable = false,
                                        termKey = "SHORT",
                                        entryCount = s.entryCount
                                    )
                                )
                            }
                            entity.longSummary?.let { l ->
                                if (l.remainingLiability > 0.001) add(
                                    RmBucketCardData(
                                        title = if (isBn) "দেনা • দীর্ঘমেয়াদি" else "Payable • Long",
                                        amount = l.remainingLiability,
                                        isPayable = true,
                                        termKey = "LONG",
                                        entryCount = l.entryCount
                                    )
                                )
                                if (l.remainingReceivable > 0.001) add(
                                    RmBucketCardData(
                                        title = if (isBn) "পাওনা • দীর্ঘমেয়াদি" else "Receivable • Long",
                                        amount = l.remainingReceivable,
                                        isPayable = false,
                                        termKey = "LONG",
                                        entryCount = l.entryCount
                                    )
                                )
                            }
                        }
                        if (bucketList.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SolidIncome.copy(alpha = 0.1f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isBn) "সব স্বল্প ও দীর্ঘমেয়াদি হিসাব পরিশোধিত" else "All Short & Long period buckets are settled",
                                    fontSize = 12.sp,
                                    color = SolidIncome,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            bucketList.forEach { bucket ->
                                val tint = when {
                                    !bucket.isPayable -> SolidIncome
                                    bucket.termKey == "LONG" -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.error
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = tint.copy(alpha = 0.08f),
                                    border = BorderStroke(0.8.dp, tint.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bucket.title,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = tint
                                            )
                                            Text(
                                                text = "${if (bucket.isPayable) "-৳" else "+৳"} ${RmManagerHelper.formatAmount(bucket.amount)}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = tint
                                            )
                                        }
                                        Button(
                                            onClick = { onRepayWithTermClick(bucket.amount, bucket.termKey) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = tint),
                                            modifier = Modifier
                                                .height(38.dp)
                                                .testTag("rm_bucket_action_${bucket.termKey}_${if (bucket.isPayable) "pay" else "col"}")
                                        ) {
                                            Text(
                                                text = if (bucket.isPayable) {
                                                    if (isBn) "পরিশোধ" else "Repay"
                                                } else {
                                                    if (isBn) "আদায়" else "Collect"
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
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

        // --- 2. Tab Switcher: Khatian (Side-by-Side Dr/Cr/Jer) vs Timeline ---
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    // Khatian Ledger Tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER)
                            MaterialTheme.colorScheme.surface
                        else
                            Color.Transparent,
                        shadowElevation = if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { detailViewMode = RmDetailViewMode.KHATIAN_LEDGER }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = LanguageHelper.getString("khatian_view", languageMode),
                                fontSize = 13.5.sp,
                                fontWeight = if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER) FontWeight.Bold else FontWeight.Medium,
                                color = if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Timeline Tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (detailViewMode == RmDetailViewMode.TIMELINE)
                            MaterialTheme.colorScheme.surface
                        else
                            Color.Transparent,
                        shadowElevation = if (detailViewMode == RmDetailViewMode.TIMELINE) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { detailViewMode = RmDetailViewMode.TIMELINE }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = null,
                                tint = if (detailViewMode == RmDetailViewMode.TIMELINE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = LanguageHelper.getString("timeline_view", languageMode),
                                fontSize = 13.5.sp,
                                fontWeight = if (detailViewMode == RmDetailViewMode.TIMELINE) FontWeight.Bold else FontWeight.Medium,
                                color = if (detailViewMode == RmDetailViewMode.TIMELINE) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }

        // --- 3. Content: Khatian Ledger (Side-by-side Table) or Timeline ---
        if (detailViewMode == RmDetailViewMode.KHATIAN_LEDGER) {
            item {
                Text(
                    text = if (languageMode == LanguageMode.BANGLA)
                        "💡 দীর্ঘক্ষণ চেপে ধরে (Long Press) মিলকরণ (Reconcile) টগল করুন"
                    else
                        "💡 Long press any transaction row to toggle Reconciled status",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            item {
                RmKhatianLedgerTable(
                    entity = entity,
                    languageMode = languageMode,
                    onTransactionClick = onTransactionClick,
                    onQuickReconcile = onQuickReconcileTransaction
                )
            }
        } else {
            // Timeline view with filter pills (All / Cr / Dr)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = timelineFilter == 0,
                        onClick = { timelineFilter = 0 },
                        label = { Text("${LanguageHelper.getString("all", languageMode).ifEmpty { "All" }} (${entity.allTransactions.size})") }
                    )
                    FilterChip(
                        selected = timelineFilter == 1,
                        onClick = { timelineFilter = 1 },
                        label = { Text("${LanguageHelper.getString("credit_col", languageMode)} (${entity.creditTransactions.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolidIncome.copy(alpha = 0.15f),
                            selectedLabelColor = SolidIncome
                        )
                    )
                    FilterChip(
                        selected = timelineFilter == 2,
                        onClick = { timelineFilter = 2 },
                        label = { Text("${LanguageHelper.getString("debit_col", languageMode)} (${entity.debitTransactions.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                            selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    )
                }
            }

            val displayedTransactions = when (timelineFilter) {
                1 -> entity.creditTransactions
                2 -> entity.debitTransactions
                else -> entity.allTransactions
            }

            if (displayedTransactions.isEmpty()) {
                item {
                    Text(
                        text = LanguageHelper.getString("no_transactions_found", languageMode).ifEmpty { "No transactions found" },
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val groupedTxs = displayedTransactions.groupBy {
                    RmManagerHelper.getMonthSectionKey(it.dateEpochMs)
                }.toSortedMap(compareByDescending { it })

                groupedTxs.forEach { (monthKey, txsInMonth) ->
                    val sampleTs = txsInMonth.firstOrNull()?.dateEpochMs ?: 0L
                    item(key = "tx_month_${timelineFilter}_$monthKey") {
                        RmMonthSectionHeader(
                            title = RmManagerHelper.getMonthSectionLabel(sampleTs, languageMode),
                            count = txsInMonth.size,
                            languageMode = languageMode
                        )
                    }
                    items(txsInMonth, key = { "tx_${it.transactionWithDetails.transaction.id}_${it.isDebit}" }) { item ->
                        RmTimelineCard(
                            item = item,
                            languageMode = languageMode,
                            shortLongEnabled = shortLongEnabled,
                            onToggleTerm = { onToggleItemTerm(item.transactionWithDetails.transaction) },
                            onClick = { onTransactionClick(item.transactionWithDetails.transaction) },
                            onLongClick = { onQuickReconcileTransaction(item.transactionWithDetails.transaction) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Side-by-Side Khatian Ledger Table (খতিয়ানের জের পদ্ধতি).
 * Compact columns: Date (mini date, oldest first) | Dr/Cr | Debit Amount | Credit Amount | Balance
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RmKhatianLedgerTable(
    entity: RmEntityBreakdown,
    languageMode: LanguageMode,
    onTransactionClick: (Transaction) -> Unit,
    onQuickReconcile: (Transaction) -> Unit
) {
    val horizontalScrollState = rememberScrollState()

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScrollState)
                .padding(vertical = 6.dp)
        ) {
            // Table Header Row: Date | Dr/Cr | Debit | Credit | Balance
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(vertical = 7.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Date Column (mini date, oldest first)
                Text(
                    text = LanguageHelper.getString("date_col", languageMode),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(66.dp)
                )
                // 2. Dr / Cr
                Text(
                    text = "Dr/Cr",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(42.dp)
                )
                // 3. Debit (Dr) Amount
                Text(
                    text = LanguageHelper.getString("debit_col", languageMode),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(74.dp)
                )
                // 4. Credit (Cr) Amount
                Text(
                    text = LanguageHelper.getString("credit_col", languageMode),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SolidIncome,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(74.dp)
                )
                // 5. Balance / জের
                Text(
                    text = LanguageHelper.getString("balance_col", languageMode),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(84.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Table Rows
            if (entity.khatianLedgerRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = LanguageHelper.getString("no_transactions_found", languageMode).ifEmpty { "No entries in ledger" },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                entity.khatianLedgerRows.forEachIndexed { index, row ->
                    val isEven = index % 2 == 0
                    val rowBg = if (isEven) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)

                    Row(
                        modifier = Modifier
                            .background(rowBg)
                            .combinedClickable(
                                onClick = {
                                    row.transactionItem?.let { onTransactionClick(it.transactionWithDetails.transaction) }
                                },
                                onLongClick = {
                                    row.transactionItem?.let { onQuickReconcile(it.transactionWithDetails.transaction) }
                                }
                            )
                            .padding(vertical = 7.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Date (Mini Date, oldest first)
                        Text(
                            text = row.miniDateFormatted.ifEmpty { row.dateFormatted },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(66.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // 2. Dr / Cr Badge with optional reconcile icon
                        Row(
                            modifier = Modifier.width(42.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (row.isDebit)
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                else
                                    SolidIncome.copy(alpha = 0.15f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    if (row.isReconciled && row.id != "opening_balance") {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Reconciled",
                                            tint = SolidIncome,
                                            modifier = Modifier.size(10.dp).padding(end = 1.dp)
                                        )
                                    }
                                    Text(
                                        text = if (row.isDebit) "Dr" else "Cr",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (row.isDebit) MaterialTheme.colorScheme.error else SolidIncome
                                    )
                                }
                            }
                        }

                        // 3. Debit Amount (Dr)
                        Text(
                            text = if (row.debitAmount != null) "৳ ${RmManagerHelper.formatAmount(row.debitAmount)}" else "—",
                            fontSize = 11.5.sp,
                            fontWeight = if (row.debitAmount != null) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (row.debitAmount != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(74.dp),
                            maxLines = 1
                        )

                        // 4. Credit Amount (Cr)
                        Text(
                            text = if (row.creditAmount != null) "৳ ${RmManagerHelper.formatAmount(row.creditAmount)}" else "—",
                            fontSize = 11.5.sp,
                            fontWeight = if (row.creditAmount != null) FontWeight.Bold else FontWeight.Normal,
                            color = if (row.creditAmount != null) SolidIncome else MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(74.dp),
                            maxLines = 1
                        )

                        // 5. Running Balance ("জের")
                        Text(
                            text = RmManagerHelper.formatSignedLiabilityAmount(row.balanceJer),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (row.balanceJer < -0.001) MaterialTheme.colorScheme.error else SolidIncome,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(84.dp),
                            maxLines = 1
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f))
                }

                // Table Footer Total Row
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (languageMode == LanguageMode.BANGLA) "মোট জের (Total)" else "Total / Net",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(108.dp),
                        maxLines = 1
                    )

                    // Total Dr Sum
                    Text(
                        text = "৳ ${RmManagerHelper.formatAmount(entity.totalBorrowed)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(74.dp),
                        maxLines = 1
                    )

                    // Total Cr Sum
                    Text(
                        text = "৳ ${RmManagerHelper.formatAmount(entity.totalRepaid)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SolidIncome,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(74.dp),
                        maxLines = 1
                    )

                    // Net Closing Balance
                    Text(
                        text = RmManagerHelper.formatSignedLiabilityAmount(entity.netBalance),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (entity.netBalance < -0.001) MaterialTheme.colorScheme.error else SolidIncome,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(84.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private data class RmBucketCardData(
    val title: String,
    val amount: Double,
    val isPayable: Boolean,
    val termKey: String,
    val entryCount: Int
)

/**
 * Timeline Card for individual transactions.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RmTimelineCard(
    item: RmTransactionItem,
    languageMode: LanguageMode,
    shortLongEnabled: Boolean = true,
    onToggleTerm: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val termTint = when (item.termType) {
        RmTermType.LONG -> MaterialTheme.colorScheme.tertiary
        RmTermType.SHORT -> SolidPrimary
        RmTermType.NONE -> MaterialTheme.colorScheme.outline
    }
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Dr / Cr Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.isDebit)
                        MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                    else
                        SolidIncome.copy(alpha = 0.15f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (item.isDebit) Icons.Default.ArrowDownward else Icons.Default.Check,
                            contentDescription = null,
                            tint = if (item.isDebit) MaterialTheme.colorScheme.error else SolidIncome,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.displayName,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.isReconciled) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Reconciled",
                                tint = SolidIncome,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (shortLongEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = termTint.copy(alpha = 0.14f),
                                border = BorderStroke(0.6.dp, termTint.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onToggleTerm)
                                    .testTag("rm_timeline_term_badge_${item.transactionWithDetails.transaction.id}")
                            ) {
                                Text(
                                    text = when (item.termType) {
                                        RmTermType.LONG -> if (languageMode == LanguageMode.BANGLA) "দীর্ঘ" else "Long"
                                        RmTermType.SHORT -> if (languageMode == LanguageMode.BANGLA) "স্বল্প" else "Short"
                                        RmTermType.NONE -> if (languageMode == LanguageMode.BANGLA) "নেই" else "None"
                                    },
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = termTint,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.dateFormatted} • ${item.categoryName}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    if (item.note.isNotBlank()) {
                        Text(
                            text = item.note,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Amount (negative if debit liability increased)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (item.isDebit) "-৳ ${RmManagerHelper.formatAmount(item.amount)}" else "+৳ ${RmManagerHelper.formatAmount(item.amount)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (item.isDebit) MaterialTheme.colorScheme.error else SolidIncome
                )
                Text(
                    text = if (item.isDebit)
                        if (languageMode == LanguageMode.BANGLA) "দেনা বৃদ্ধি" else "Liability Inflow"
                    else
                        if (languageMode == LanguageMode.BANGLA) "পরিশোধ" else "Repaid Outflow",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

/**
 * Reconcile Balance BottomSheet for RM Accounts and RM Others Labels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RmEntityReconcileBottomSheet(
    entity: RmEntityBreakdown,
    currentNetBalance: Double,
    languageMode: LanguageMode,
    onDismiss: () -> Unit,
    onConfirm: (targetNetBalance: Double) -> Unit
) {
    val isBn = languageMode == LanguageMode.BANGLA
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // isPayable == true means negative net balance (-৳, I owe them)
    // isPayable == false means positive net balance (+৳, they owe me)
    var isPayable by remember { mutableStateOf(currentNetBalance <= 0.001) }
    var amountInput by remember { mutableStateOf("") }
    val parsedAbsAmount = abs(amountInput.trim().replace(",", "").toDoubleOrNull() ?: 0.0)
    val targetSignedBalance = when {
        amountInput.isBlank() || parsedAbsAmount < 0.001 -> 0.0
        isPayable -> -parsedAbsAmount
        else -> parsedAbsAmount
    }
    val diff = targetSignedBalance - currentNetBalance
    val matchedLabel = remember(entity) { RmManagerHelper.resolveReconcileReferenceNo(entity) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = SolidIncome,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (entity.isAccount) {
                            "${LanguageHelper.getString("reconcile_account", languageMode)} - ${entity.name}"
                        } else {
                            if (isBn) "লেবেল মিলকরণ - #$matchedLabel" else "Reconcile Label - #$matchedLabel"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (matchedLabel.isNotBlank()) {
                            if (isBn)
                                "শুধুমাত্র এই নতুন এন্ট্রিটি মিলকৃত হবে (লেবেল: #$matchedLabel)"
                            else
                                "Only this adjustment entry will be marked Reconciled (Label: #$matchedLabel)"
                        } else {
                            if (isBn)
                                "শুধুমাত্র এই নতুন সমন্বয় এন্ট্রিটি মিলকৃত (Reconciled) হবে"
                            else
                                "Only this new adjustment entry will be marked Reconciled"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current Signed Net Balance
            Text(
                text = when {
                    currentNetBalance < -0.001 -> if (isBn) "বর্তমান বকেয়া জের (দেনা)" else "Current Balance (Due)"
                    currentNetBalance > 0.001 -> if (isBn) "বর্তমান পাওনা জের" else "Current Balance (Receivable)"
                    else -> if (isBn) "বর্তমান জের" else "Current Balance"
                },
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = RmManagerHelper.formatSignedLiabilityAmount(currentNetBalance),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (currentNetBalance < -0.001) MaterialTheme.colorScheme.error else SolidIncome
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Direction toggle (Due / Payable vs Receivable)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = isPayable,
                    onClick = { isPayable = true },
                    label = { Text(if (isBn) "বকেয়া / দেনা (-)" else "Due / Payable (-)") },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )
                FilterChip(
                    selected = !isPayable,
                    onClick = { isPayable = false },
                    label = { Text(if (isBn) "পাওনা (+)" else "Receivable (+)") },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SolidIncome.copy(alpha = 0.18f),
                        selectedLabelColor = SolidIncome
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // New Balance Input
            Text(
                text = if (isBn) "প্রকৃত বর্তমান জের লিখুন (খালি রাখলে 0)" else "Actual Ending Balance (blank = 0)",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                placeholder = { Text("0.00") },
                prefix = { Text(if (isPayable) "-৳ " else "+৳ ", fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (abs(diff) >= 0.01) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (diff < 0) {
                        if (isBn)
                            "৳ ${RmManagerHelper.formatAmount(abs(diff))} পরিমাণের একটি দেনা বৃদ্ধি/পাওনা হ্রাস সমন্বয় তৈরি হবে"
                        else
                            "An adjustment of ৳ ${RmManagerHelper.formatAmount(abs(diff))} (Debit) will be created"
                    } else {
                        if (isBn)
                            "৳ ${RmManagerHelper.formatAmount(abs(diff))} পরিমাণের একটি পরিশোধ/পাওনা বৃদ্ধি সমন্বয় তৈরি হবে"
                        else
                            "An adjustment of ৳ ${RmManagerHelper.formatAmount(abs(diff))} (Credit) will be created"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(LanguageHelper.getString("cancel", languageMode).ifEmpty { "Cancel" })
                }

                Button(
                    onClick = { onConfirm(targetSignedBalance) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SolidIncome),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(
                        text = LanguageHelper.getString("save", languageMode).ifEmpty { "Reconcile" },
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Resting Money Statement", text)
    clipboard.setPrimaryClip(clip)
}
