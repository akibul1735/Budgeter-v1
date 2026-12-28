package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.local.AppDatabase
import com.example.data.model.Account
import com.example.data.model.AccountType
import com.example.data.model.BudgetAdjustment
import com.example.data.model.Category
import com.example.data.model.CategoryType
import com.example.data.model.ImageCacheSource
import com.example.data.model.ItemImageCache
import com.example.data.model.LanguageMode
import com.example.data.model.MonthlyBudget
import com.example.data.model.RecurringBill
import com.example.data.model.RecurringBillWithDetails
import com.example.data.model.SavingsGoal
import com.example.data.model.GoalAllocation
import com.example.data.model.SavingsGoalWithDetails
import com.example.data.model.SavingsSummary
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import com.example.data.model.TransactionWithDetails
import com.example.data.model.TransactionLabel
import com.example.data.model.WishlistItem
import com.example.data.model.WishlistItemWithCategory
import com.example.data.model.WishlistPriority
import com.example.data.model.WishlistTargetType
import com.example.data.repository.AccountWithBalance
import com.example.data.repository.BudgetRepository
import com.example.data.repository.FinancialOverview
import com.example.sync.SyncManager
import com.example.ui.theme.AppCornerRadius
import com.example.ui.theme.AppFontScale
import com.example.ui.theme.AppThemeConfig
import com.example.ui.theme.ColorIntensity
import com.example.ui.theme.CustomTheme
import com.example.ui.theme.DarkSurfaceTone
import com.example.ui.theme.FinancialSemanticPalette
import com.example.ui.theme.FontPreset
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.ThemePreferences
import com.example.util.AmountFormatConfig
import com.example.util.AmountFormatPreferences
import com.example.util.AmountSeparatorPreset
import com.example.util.NumberGroupingStyle
import com.example.util.AutofillConfig
import com.example.util.AutofillPreferences
import com.example.util.BackupManager
import com.example.util.BudgetBackupData
import com.example.util.BackupPreferences
import com.example.util.BackupSettingsConfig
import com.example.util.CsvExportConfig
import com.example.util.CsvImportPreview
import com.example.util.CsvImportResult
import com.example.util.DecimalPrecision
import com.example.util.CsvManager
import com.example.util.ParsedCsvRow
import com.example.util.CurrencyConfig
import com.example.util.CurrencyDisplayMode
import com.example.util.CurrencyItem
import com.example.util.CurrencyPreferences
import com.example.util.DataImportHelper
import com.example.util.DriveBackupResult
import com.example.util.GoogleDriveBackupFile
import com.example.util.GoogleDriveService
import com.example.util.DropboxService
import com.example.util.AccountCalcConfig
import com.example.util.AccountCalculationPreferences
import com.example.util.AppTab
import com.example.util.DropboxAuthBridge
import com.example.util.BudgetChartShape
import com.example.util.BudgetSummaryType
import com.example.util.CalendarDisplayMode
import com.example.util.DailyChartType
import com.example.util.DailySummaryMode
import com.example.util.DailySummaryPeriod
import com.example.util.DashboardCardType
import com.example.util.DashboardConfig
import com.example.util.DashboardPreferences
import com.example.util.DisplayFormatConfig
import com.example.util.DisplayFormatPreferences
import com.example.util.ItemDisplayFormat
import com.example.util.NavigationTabConfig
import com.example.util.SecurityConfig
import com.example.util.SecurityPreferences
import com.example.util.TabPosition
import com.example.util.TabPreferences
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import android.content.Context

sealed interface BackupUiState {
    object Idle : BackupUiState
    object Loading : BackupUiState
    data class Success(val message: String) : BackupUiState
    data class Error(val message: String) : BackupUiState
}

data class DetectedBackupInfo(
    val fileId: String,
    val fileName: String,
    val sourceProvider: String, // "Google Drive", "Dropbox", "Local Storage"
    val timestamp: Long,
    val deviceName: String? = null,
    val installationId: String? = null,
    val accountsCount: Int? = null,
    val transactionsCount: Int? = null,
    val driveIndex: Int = 1,
    val rawBackupFile: GoogleDriveBackupFile? = null,
    val localFile: java.io.File? = null
)

data class CloudRestorePromptData(
    val driveIndex: Int,
    val backupFile: GoogleDriveBackupFile,
    val totalBackupsFound: Int
)

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val _pendingCloudRestorePrompt = MutableStateFlow<CloudRestorePromptData?>(null)
    val pendingCloudRestorePrompt: StateFlow<CloudRestorePromptData?> = _pendingCloudRestorePrompt.asStateFlow()

    fun dismissCloudRestorePrompt() {
        backupPrefs.setFirstLaunchCheckDone(true)
        _pendingCloudRestorePrompt.value = null
    }

    private suspend fun checkAndPromptCloudRestore(driveIndex: Int, backups: List<GoogleDriveBackupFile>) {
        if (backups.isEmpty()) return
        if (backupPrefs.isFirstLaunchCheckDone()) return
        val currentLocalTransactions = activeRepo.transactionDao.getAllTransactionsSnapshot()
        if (currentLocalTransactions.isEmpty()) {
            _pendingCloudRestorePrompt.value = CloudRestorePromptData(
                driveIndex = driveIndex,
                backupFile = backups.first(),
                totalBackupsFound = backups.size
            )
        }
    }

    fun onRestoreOrMergeCompleted(fileId: String? = null) {
        backupPrefs.setFirstLaunchCheckDone(true)
        if (!fileId.isNullOrBlank()) {
            backupPrefs.dismissBackup(fileId)
        }
        _showRestoreBanner.value = false
        _firstLaunchCheckDialogVisible.value = false
        _pendingCloudRestorePrompt.value = null
        _detectedBackups.value = emptyList()
    }

    private val themePrefs: ThemePreferences = ThemePreferences.getInstance(application)
    private val appPrefs = application.getSharedPreferences("budgeter_app_prefs", Context.MODE_PRIVATE)
    private val backupPrefs: BackupPreferences = BackupPreferences.getInstance(application)
    private val tabPrefs: TabPreferences = TabPreferences.getInstance(application)
    private val accountCalcPrefs: AccountCalculationPreferences = AccountCalculationPreferences.getInstance(application)
    private val dashboardPrefs: DashboardPreferences = DashboardPreferences.getInstance(application)
    private val currencyPrefs: CurrencyPreferences = CurrencyPreferences.getInstance(application)
    private val displayFormatPrefs: DisplayFormatPreferences = DisplayFormatPreferences.getInstance(application)
    private val trashManager: com.example.util.TrashManager = com.example.util.TrashManager.getInstance(application)
    private val securityPrefs: SecurityPreferences = SecurityPreferences(application)
    private val autofillPrefs: com.example.util.AutofillPreferences = com.example.util.AutofillPreferences.getInstance(application)
    private val transferFeePrefs: com.example.util.TransferFeePreferences = com.example.util.TransferFeePreferences.getInstance(application)
    private val paymentSourcePrefs: com.example.util.PaymentSourcePreferences = com.example.util.PaymentSourcePreferences.getInstance(application)
    private val amountFormatPrefs: AmountFormatPreferences = AmountFormatPreferences.getInstance(application)

    val tabConfig: StateFlow<NavigationTabConfig> = tabPrefs.config
    val budgetMakerTabPosition: StateFlow<TabPosition> = tabPrefs.budgetMakerTabPosition
    val showBudgetTier2Insights: StateFlow<Boolean> = tabPrefs.showBudgetTier2Insights
    val showBudgetTier3Suggestions: StateFlow<Boolean> = tabPrefs.showBudgetTier3Suggestions
    val accountCalcConfig: StateFlow<AccountCalcConfig> = accountCalcPrefs.config
    val dashboardConfig: StateFlow<DashboardConfig> = dashboardPrefs.config
    val currencyConfig: StateFlow<CurrencyConfig> = currencyPrefs.config
    val amountFormatConfig: StateFlow<AmountFormatConfig> = amountFormatPrefs.config
    val displayFormatConfig: StateFlow<DisplayFormatConfig> = displayFormatPrefs.config
    val trashedItems: StateFlow<List<com.example.util.TrashedItem>> = trashManager.trashedItems
    val securityConfig: StateFlow<SecurityConfig> = securityPrefs.config
    val autofillConfig: StateFlow<AutofillConfig> = autofillPrefs.config
    val paymentSourceConfig: StateFlow<com.example.util.PaymentSourceConfig> = paymentSourcePrefs.config

    fun setAmountFormatPreset(preset: AmountSeparatorPreset) {
        amountFormatPrefs.setPreset(preset)
    }

    fun setCustomAmountFormat(
        groupingSeparator: String,
        decimalSeparator: String,
        groupingStyle: NumberGroupingStyle
    ) {
        amountFormatPrefs.setCustomConfig(groupingSeparator, decimalSeparator, groupingStyle)
    }

    fun updateAmountFormatConfig(config: AmountFormatConfig) {
        amountFormatPrefs.updateConfig(config)
    }

    fun resetAmountFormatToDefaults() {
        amountFormatPrefs.resetToDefaults()
    }

    fun setPaymentSourceAccountIds(ids: Set<Long>) {
        paymentSourcePrefs.setSelectedSourceAccountIds(ids)
    }

    fun togglePaymentSourceAccount(accountId: Long, isSource: Boolean, allCurrent: Set<Long>) {
        paymentSourcePrefs.toggleSourceAccount(accountId, isSource, allCurrent)
    }

    fun toggleCategoryActiveInPaymentSource(categoryId: Long, isActive: Boolean) {
        paymentSourcePrefs.toggleCategoryActive(categoryId, isActive)
    }

    fun toggleOtherAccountActiveInPaymentSource(otherAccountId: Long, isActive: Boolean) {
        paymentSourcePrefs.toggleOtherAccountActive(otherAccountId, isActive)
    }

    fun toggleMultipleCategoriesActiveInPaymentSource(categoryIds: Collection<Long>, isActive: Boolean) {
        paymentSourcePrefs.toggleMultipleCategoriesActive(categoryIds, isActive)
    }

    fun toggleMultipleOtherAccountsActiveInPaymentSource(otherAccountIds: Collection<Long>, isActive: Boolean) {
        paymentSourcePrefs.toggleMultipleOtherAccountsActive(otherAccountIds, isActive)
    }

    fun toggleAccountObligationActive(obligationId: String, isActive: Boolean) {
        paymentSourcePrefs.toggleAccountObligationActive(obligationId, isActive)
    }

    fun saveAccountObligation(obligation: com.example.util.AccountObligation) {
        paymentSourcePrefs.saveAccountObligation(obligation)
    }

    fun deleteAccountObligation(obligationId: String) {
        paymentSourcePrefs.deleteAccountObligation(obligationId)
    }

    fun saveAccountLink(link: com.example.util.AccountLink) {
        paymentSourcePrefs.saveAccountLink(link)
    }

    fun deleteAccountLink(linkId: String) {
        paymentSourcePrefs.deleteAccountLink(linkId)
    }

    fun saveLinksForOtherAccount(otherAccountId: Long, sourceAccountIds: List<Long>, note: String = "") {
        paymentSourcePrefs.saveLinksForOtherAccount(otherAccountId, sourceAccountIds, note)
    }

    fun updateAutofillConfig(config: AutofillConfig) {
        autofillPrefs.updateConfig(config)
    }

    private val _isAppLocked = MutableStateFlow(securityPrefs.config.value.isAppLockEnabled && securityPrefs.config.value.hasPin)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()
    private var lastBackgroundEpochMs: Long = 0L

    // Scroll state preservation for SettingsScreen
    var settingsScrollIndex: Int = 0
    var settingsScrollOffset: Int = 0
    val targetSettingsSubPage = MutableStateFlow<com.example.ui.screens.SettingsSubPage?>(null)
    val targetSettingsTab = MutableStateFlow<Int?>(null)
    val targetSettingsHighlight = MutableStateFlow<String?>(null)

    fun navigateToSettingsSubPage(
        subPage: com.example.ui.screens.SettingsSubPage,
        tabIndex: Int? = null,
        highlightKey: String? = null
    ) {
        targetSettingsSubPage.value = subPage
        targetSettingsTab.value = tabIndex
        targetSettingsHighlight.value = highlightKey
    }

    fun clearTargetSettingsSubPage() {
        targetSettingsSubPage.value = null
        targetSettingsTab.value = null
        targetSettingsHighlight.value = null
    }

    fun setItemDisplayFormat(format: ItemDisplayFormat) {
        displayFormatPrefs.setItemDisplayFormat(format)
    }

    fun setDateFormatPattern(pattern: String) {
        displayFormatPrefs.setDateFormatPattern(pattern)
    }

    fun setCustomDateFormat(customPattern: String) {
        displayFormatPrefs.setCustomDateFormat(customPattern)
    }

    fun setFirstDayOfWeek(day: Int) {
        displayFormatPrefs.setFirstDayOfWeek(day)
    }

    fun setTimeZoneId(zoneId: String) {
        displayFormatPrefs.setTimeZoneId(zoneId)
    }

    fun setTimeFormat12Hour(is12Hour: Boolean) {
        displayFormatPrefs.setTimeFormat12Hour(is12Hour)
    }

    fun setCurrency(currency: CurrencyItem) {
        currencyPrefs.setCurrency(currency)
    }

    fun setCurrencyDisplayMode(mode: CurrencyDisplayMode) {
        currencyPrefs.setDisplayMode(mode)
    }

    fun setCustomCurrency(code: String, symbol: String) {
        currencyPrefs.setCustomCurrency(code, symbol)
    }

    fun toggleDashboardCard(card: DashboardCardType, visible: Boolean) {
        dashboardPrefs.toggleCardVisibility(card, visible)
    }

    fun reorderDashboardCards(newOrder: List<DashboardCardType>) {
        dashboardPrefs.reorderCards(newOrder)
    }

    fun moveDashboardCard(fromIndex: Int, toIndex: Int) {
        dashboardPrefs.moveCard(fromIndex, toIndex)
    }

    fun setDailySummarySettings(
        mode: DailySummaryMode,
        period: DailySummaryPeriod,
        chartType: DailyChartType = DailyChartType.BAR,
        showValues: Boolean,
        showAverages: Boolean,
        decimalPrecision: DecimalPrecision = DecimalPrecision.TWO_DIGITS,
        showCurrency: Boolean = true,
        showCurrencySymbol: Boolean = true,
        customStartEpoch: Long? = null,
        customEndEpoch: Long? = null
    ) {
        dashboardPrefs.setDailySummarySettings(
            mode = mode,
            period = period,
            customStartEpoch = customStartEpoch,
            customEndEpoch = customEndEpoch,
            chartType = chartType,
            showValues = showValues,
            showAverages = showAverages,
            decimalPrecision = decimalPrecision,
            showCurrency = showCurrency,
            showCurrencySymbol = showCurrencySymbol
        )
    }

    fun setBudgetSummarySettings(
        shape: BudgetChartShape,
        categoryType: BudgetSummaryType,
        maxCategories: Int = 6,
        showPercentages: Boolean = true,
        showTodayPace: Boolean = true,
        period: com.example.util.BudgetSummaryPeriod = com.example.util.BudgetSummaryPeriod.LAST_1_MONTH,
        customStartEpoch: Long? = null,
        customEndEpoch: Long? = null
    ) {
        dashboardPrefs.setBudgetSummarySettings(
            shape = shape,
            categoryType = categoryType,
            period = period,
            customStartEpoch = customStartEpoch,
            customEndEpoch = customEndEpoch,
            maxCategories = maxCategories,
            showPercentages = showPercentages,
            showTodayPace = showTodayPace
        )
    }

    fun setFavoriteAccounts(accountIds: Collection<Long>) {
        dashboardPrefs.setFavoriteAccounts(accountIds)
    }

    fun toggleFavoriteAccount(accountId: Long) {
        dashboardPrefs.toggleFavoriteAccount(accountId)
    }

    fun setCalendarSettings(
        mode: CalendarDisplayMode,
        showIncome: Boolean,
        showExpense: Boolean
    ) {
        dashboardPrefs.setCalendarSettings(mode, showIncome, showExpense)
    }

    fun resetDashboardDefaults() {
        dashboardPrefs.resetToDefaults()
    }

    fun setAccountIncludeStatus(accountId: Long, isIncluded: Boolean) {
        accountCalcPrefs.setIncludeStatus(accountId, isIncluded)
    }

    fun setAccountAdjustment(accountId: Long, adjustment: Double) {
        accountCalcPrefs.setAdjustment(accountId, adjustment)
    }

    fun setAccountCalcSetting(accountId: Long, isIncluded: Boolean, adjustment: Double) {
        accountCalcPrefs.setSetting(accountId, isIncluded, adjustment)
    }

    fun resetAccountCalculation(accountId: Long) {
        accountCalcPrefs.resetAccount(accountId)
    }

    fun resetAllAccountCalculations() {
        accountCalcPrefs.resetAll()
    }

    fun setTabPosition(position: TabPosition) {
        tabPrefs.setPosition(position)
    }

    fun setBudgetMakerTabPosition(position: TabPosition) {
        tabPrefs.setBudgetMakerTabPosition(position)
    }

    fun setShowBudgetTier2Insights(show: Boolean) {
        tabPrefs.setShowBudgetTier2Insights(show)
    }

    fun setShowBudgetTier3Suggestions(show: Boolean) {
        tabPrefs.setShowBudgetTier3Suggestions(show)
    }

    fun toggleTab(tab: AppTab, enabled: Boolean): Boolean {
        return tabPrefs.toggleTab(tab, enabled)
    }

    fun reorderTab(fromIndex: Int, toIndex: Int) {
        tabPrefs.reorderTab(fromIndex, toIndex)
    }

    fun resetTabDefaults() {
        tabPrefs.resetToDefaults()
    }

    // Demo Mode: Default is false for fresh installs
    private val _isDemoMode = MutableStateFlow(appPrefs.getBoolean("app_is_demo_mode", false))
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private fun createRepository(isDemo: Boolean): BudgetRepository {
        val db = AppDatabase.getDatabase(getApplication(), viewModelScope, isDemoMode = isDemo)
        return BudgetRepository(
            accountDao = db.accountDao(),
            categoryDao = db.categoryDao(),
            transactionDao = db.transactionDao(),
            recurringBillDao = db.recurringBillDao(),
            monthlyBudgetDao = db.monthlyBudgetDao(),
            budgetAdjustmentDao = db.budgetAdjustmentDao(),
            savingsGoalDao = db.savingsGoalDao(),
            wishlistDao = db.wishlistDao(),
            itemImageCacheDao = db.itemImageCacheDao(),
            transactionLabelDao = db.transactionLabelDao()
        )
    }

    private val _activeRepository = MutableStateFlow(createRepository(_isDemoMode.value))
    val activeRepo: BudgetRepository get() = _activeRepository.value

    init {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.seedDefaultsIfEmpty()
            activeRepo.syncLabelsFromTransactions()
        }
        viewModelScope.launch {
            DropboxAuthBridge.authCodes.collect { code ->
                handleDropboxAuthCode(code)
            }
        }
        viewModelScope.launch {
            DropboxAuthBridge.authErrors.collect { error ->
                handleDropboxAuthError(error)
            }
        }
    }

    fun setDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
        appPrefs.edit().putBoolean("app_is_demo_mode", enabled).apply()
        val newRepo = createRepository(enabled)
        _activeRepository.value = newRepo
        viewModelScope.launch {
            newRepo.ensureOthersGroupIntegrity()
            newRepo.syncCategoryIcons()
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            try {
                AppDatabase.resetDemoDatabase(getApplication(), viewModelScope)
                val newRepo = createRepository(isDemo = true)
                _activeRepository.value = newRepo
                _backupUiState.value = BackupUiState.Success("Demo data reset to fresh sample defaults!")
            } catch (e: Exception) {
                _backupUiState.value = BackupUiState.Error("Reset failed: ${e.localizedMessage}")
            }
        }
    }

    val themeConfig: StateFlow<AppThemeConfig> = themePrefs.themeConfig
    val backupSettingsConfig: StateFlow<BackupSettingsConfig> = backupPrefs.config

    fun setThemePalette(palette: ThemePalette) = themePrefs.setPalette(palette)
    fun setDayPalette(palette: ThemePalette) = themePrefs.setDayPalette(palette)
    fun setNightPalette(palette: ThemePalette) = themePrefs.setNightPalette(palette)
    fun selectCustomTheme(themeId: String) = themePrefs.selectCustomTheme(themeId)
    fun addCustomTheme(
        name: String,
        primaryColorHex: Long,
        secondaryColorHex: Long? = null,
        surfaceColorHex: Long? = null,
        headerColorHex: Long? = null,
        incomeColorHex: Long? = null,
        expenseColorHex: Long? = null,
        transferColorHex: Long? = null,
        shadeIntensity: Int = 100
    ) = themePrefs.addCustomTheme(
        name,
        primaryColorHex,
        secondaryColorHex,
        surfaceColorHex,
        headerColorHex,
        incomeColorHex,
        expenseColorHex,
        transferColorHex,
        shadeIntensity
    )
    fun updateCustomTheme(theme: CustomTheme) = themePrefs.updateCustomTheme(theme)
    fun deleteCustomTheme(themeId: String) = themePrefs.deleteCustomTheme(themeId)
    fun setThemeMode(mode: ThemeMode) = themePrefs.setMode(mode)
    fun setColorIntensity(intensity: ColorIntensity) = themePrefs.setColorIntensity(intensity)
    fun setDynamicColor(enabled: Boolean) = themePrefs.setDynamicColor(enabled)
    fun setFontPreset(fontPreset: FontPreset) = themePrefs.setFontPreset(fontPreset)
    fun setThemeCornerRadius(radius: AppCornerRadius) = themePrefs.setCornerRadius(radius)
    fun setThemeFontScale(scale: AppFontScale) = themePrefs.setFontScale(scale)
    fun setFinancialSemanticPalette(palette: FinancialSemanticPalette) = themePrefs.setSemanticPalette(palette)
    fun setDarkSurfaceTone(tone: DarkSurfaceTone) = themePrefs.setDarkSurfaceTone(tone)
    fun resetThemePreferences() = themePrefs.resetToDefaults()

    private val _detectedBackups = MutableStateFlow<List<DetectedBackupInfo>>(emptyList())
    val detectedBackups: StateFlow<List<DetectedBackupInfo>> = _detectedBackups.asStateFlow()

    private val _showRestoreBanner = MutableStateFlow(false)
    val showRestoreBanner: StateFlow<Boolean> = _showRestoreBanner.asStateFlow()

    private val _firstLaunchCheckDialogVisible = MutableStateFlow(false)
    val firstLaunchCheckDialogVisible: StateFlow<Boolean> = _firstLaunchCheckDialogVisible.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.ensureOthersGroupIntegrity()
            checkForPreviousBackupsOnLaunch()
            com.example.widget.WidgetUpdateHelper.updateAllWidgets(getApplication<android.app.Application>())
        }
    }

    private val initialCalendar = Calendar.getInstance()
    private val _selectedBudgetYear = MutableStateFlow(initialCalendar.get(Calendar.YEAR))
    val selectedBudgetYear: StateFlow<Int> = _selectedBudgetYear.asStateFlow()

    private val _selectedBudgetMonth = MutableStateFlow(initialCalendar.get(Calendar.MONTH) + 1)
    val selectedBudgetMonth: StateFlow<Int> = _selectedBudgetMonth.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyBudgets: StateFlow<List<MonthlyBudget>> = combine(
        _selectedBudgetYear,
        _selectedBudgetMonth,
        _activeRepository
    ) { year, month, repo ->
        Triple(year, month, repo)
    }.flatMapLatest { (year, month, repo) ->
        repo.getMonthlyBudgets(year, month)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allMonthlyBudgets: StateFlow<List<MonthlyBudget>> = _activeRepository
        .flatMapLatest { repo -> repo.allMonthlyBudgets }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val budgetAdjustments: StateFlow<List<BudgetAdjustment>> = combine(
        _selectedBudgetYear,
        _selectedBudgetMonth,
        _activeRepository
    ) { year, month, repo ->
        Triple(year, month, repo)
    }.flatMapLatest { (year, month, repo) ->
        repo.getBudgetAdjustments(year, month)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setBudgetYearMonth(year: Int, month: Int) {
        _selectedBudgetYear.value = year
        _selectedBudgetMonth.value = month.coerceIn(1, 12)
    }

    fun nextBudgetMonth() {
        var y = _selectedBudgetYear.value
        var m = _selectedBudgetMonth.value + 1
        if (m > 12) {
            m = 1
            y += 1
        }
        _selectedBudgetYear.value = y
        _selectedBudgetMonth.value = m
    }

    fun prevBudgetMonth() {
        var y = _selectedBudgetYear.value
        var m = _selectedBudgetMonth.value - 1
        if (m < 1) {
            m = 12
            y -= 1
        }
        _selectedBudgetYear.value = y
        _selectedBudgetMonth.value = m
    }

    fun saveMonthlyBudget(itemType: String, itemId: Long, amount: Double, isEnabled: Boolean = true) {
        val safeAmount = if (itemType == "LIABILITY") kotlin.math.abs(amount) else amount
        viewModelScope.launch {
            val budget = MonthlyBudget(
                year = _selectedBudgetYear.value,
                month = _selectedBudgetMonth.value,
                itemType = itemType,
                itemId = itemId,
                budgetedAmount = safeAmount,
                isEnabled = isEnabled,
                updatedAt = System.currentTimeMillis()
            )
            activeRepo.saveMonthlyBudget(budget)
        }
    }

    fun saveBudgetAdjustment(
        itemType: String,
        itemId: Long,
        newAmount: Double,
        isEnabled: Boolean = true,
        note: String = "",
        initialOriginalBudget: Double = 0.0
    ) {
        val safeAmount = if (itemType == "LIABILITY") kotlin.math.abs(newAmount) else newAmount
        viewModelScope.launch {
            activeRepo.saveBudgetAdjustment(
                year = _selectedBudgetYear.value,
                month = _selectedBudgetMonth.value,
                itemType = itemType,
                itemId = itemId,
                newAmount = safeAmount,
                isEnabled = isEnabled,
                note = note,
                initialOriginalBudget = initialOriginalBudget
            )
        }
    }

    fun resetBudgetToPrevious(itemType: String, itemId: Long) {
        viewModelScope.launch {
            activeRepo.resetBudgetToPrevious(
                year = _selectedBudgetYear.value,
                month = _selectedBudgetMonth.value,
                itemType = itemType,
                itemId = itemId
            )
        }
    }

    fun saveMultipleMonthlyBudgets(budgets: List<MonthlyBudget>) {
        viewModelScope.launch {
            budgets.forEach { b ->
                val safe = if (b.itemType == "LIABILITY") b.copy(budgetedAmount = kotlin.math.abs(b.budgetedAmount)) else b
                activeRepo.saveMonthlyBudget(safe)
            }
        }
    }

    fun saveCategoryAccountAllocations(
        categoryId: Long,
        allocations: Map<Long, Double>,
        year: Int = _selectedBudgetYear.value,
        month: Int = _selectedBudgetMonth.value
    ) {
        viewModelScope.launch {
            activeRepo.saveCategoryAccountAllocations(year, month, categoryId, allocations)
        }
    }

    fun deleteCategoryAccountAllocation(
        categoryId: Long,
        accountId: Long,
        year: Int = _selectedBudgetYear.value,
        month: Int = _selectedBudgetMonth.value
    ) {
        viewModelScope.launch {
            activeRepo.deleteCategoryAccountAllocation(year, month, categoryId, accountId)
        }
    }

    fun saveOtherAccountAllocations(
        otherAccountId: Long,
        allocations: Map<Long, Double>,
        year: Int = _selectedBudgetYear.value,
        month: Int = _selectedBudgetMonth.value
    ) {
        viewModelScope.launch {
            activeRepo.saveOtherAccountAllocations(year, month, otherAccountId, allocations)
        }
    }

    fun deleteOtherAccountAllocation(
        otherAccountId: Long,
        accountId: Long,
        year: Int = _selectedBudgetYear.value,
        month: Int = _selectedBudgetMonth.value
    ) {
        viewModelScope.launch {
            activeRepo.deleteOtherAccountAllocation(year, month, otherAccountId, accountId)
        }
    }

    fun copyBudgetsFromPreviousMonth() {
        viewModelScope.launch {
            var prevY = _selectedBudgetYear.value
            var prevM = _selectedBudgetMonth.value - 1
            if (prevM < 1) {
                prevM = 12
                prevY -= 1
            }
            activeRepo.copyBudgets(
                fromYear = prevY,
                fromMonth = prevM,
                toYear = _selectedBudgetYear.value,
                toMonth = _selectedBudgetMonth.value
            )
        }
    }

    fun copyBudgets(fromYear: Int, fromMonth: Int, toYear: Int, toMonth: Int) {
        viewModelScope.launch {
            activeRepo.copyBudgets(
                fromYear = fromYear,
                fromMonth = fromMonth,
                toYear = toYear,
                toMonth = toMonth
            )
        }
    }

    private val _languageMode = MutableStateFlow(loadLanguageMode())
    val languageMode: StateFlow<LanguageMode> = _languageMode.asStateFlow()

    private fun loadLanguageMode(): LanguageMode {
        val saved = appPrefs.getString("app_language_mode", LanguageMode.ENGLISH.name) ?: LanguageMode.ENGLISH.name
        return try {
            LanguageMode.valueOf(saved)
        } catch (_: Exception) {
            LanguageMode.ENGLISH
        }
    }

    fun setLanguageMode(mode: LanguageMode) {
        _languageMode.value = mode
        appPrefs.edit().putString("app_language_mode", mode.name).apply()
    }

    private val _backupUiState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupUiState: StateFlow<BackupUiState> = _backupUiState.asStateFlow()

    fun clearBackupState() {
        _backupUiState.value = BackupUiState.Idle
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val financialOverview: StateFlow<FinancialOverview> = _activeRepository
        .flatMapLatest { it.getFinancialOverviewFlow(accountCalcConfig) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = FinancialOverview(
                totalAssets = 0.0,
                totalLiabilities = 0.0,
                netWorth = 0.0,
                monthlyIncome = 0.0,
                monthlyExpense = 0.0,
                monthlyNetSavings = 0.0,
                totalDebits = 0.0,
                totalCredits = 0.0,
                isLedgerBalanced = true
            )
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val accountsWithBalances: StateFlow<List<AccountWithBalance>> = _activeRepository
        .flatMapLatest { it.accountsWithBalances }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allAccounts: StateFlow<List<Account>> = _activeRepository
        .flatMapLatest { it.allAccounts }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allCategories: StateFlow<List<Category>> = _activeRepository
        .flatMapLatest { it.allCategories }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactionsWithDetails: StateFlow<List<TransactionWithDetails>> = _activeRepository
        .flatMapLatest { it.transactionsWithDetails }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val recurringBillsWithDetails: StateFlow<List<RecurringBillWithDetails>> = _activeRepository
        .flatMapLatest { it.recurringBillsWithDetails }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val savingsGoalsWithDetails: StateFlow<List<SavingsGoalWithDetails>> = _activeRepository
        .flatMapLatest { it.allSavingsGoalsWithDetails }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val savingsSummary: StateFlow<SavingsSummary> = _activeRepository
        .flatMapLatest { it.savingsSummary }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SavingsSummary(0.0, 0.0, 0.0, 0.0, 0, 0, 0f)
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val wishlistWithDetails: StateFlow<List<WishlistItemWithCategory>> = _activeRepository
        .flatMapLatest { it.wishlistWithDetails }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeWishlistCount: StateFlow<Int> = _activeRepository
        .flatMapLatest { it.activeWishlistItems }
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allItemImageCaches: StateFlow<List<ItemImageCache>> = _activeRepository
        .flatMapLatest { it.allItemImageCaches }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val itemImageCacheMap: StateFlow<Map<String, ItemImageCache>> = allItemImageCaches
        .map { list ->
            val map = HashMap<String, ItemImageCache>()
            for (item in list) {
                map[item.normalizedItemName] = item
                map[item.itemName.lowercase(java.util.Locale.ROOT)] = item
            }
            map
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allLabels: StateFlow<List<TransactionLabel>> = _activeRepository
        .flatMapLatest { it.allLabels }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val labelMap: StateFlow<Map<String, TransactionLabel>> = allLabels
        .map { list ->
            val map = HashMap<String, TransactionLabel>()
            for (item in list) {
                map[item.normalizedName] = item
                map[item.name.lowercase(java.util.Locale.ROOT)] = item
            }
            map
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun saveLabel(label: TransactionLabel) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.saveLabel(label)
        }
    }

    fun updateLabel(oldName: String, newName: String, iconName: String, colorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.updateLabel(oldName, newName, iconName, colorHex)
        }
    }

    fun deleteLabel(label: TransactionLabel) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.deleteLabel(label)
        }
    }

    fun deleteLabelById(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.deleteLabelById(id)
        }
    }

    fun saveWishlistItem(item: WishlistItem) {
        viewModelScope.launch {
            activeRepo.saveWishlistItem(item)
        }
    }

    fun deleteWishlistItem(id: Long) {
        viewModelScope.launch {
            activeRepo.deleteWishlistItem(id)
        }
    }

    fun toggleWishlistPurchased(id: Long, isPurchased: Boolean) {
        viewModelScope.launch {
            activeRepo.toggleWishlistPurchased(id, isPurchased)
        }
    }

    fun addWishlistToMonthBudget(item: WishlistItem, year: Int, month: Int, amount: Double = item.estimatedAmount) {
        viewModelScope.launch {
            val targetCategory = item.subCategoryId ?: item.categoryId
            if (targetCategory != null && targetCategory > 0L) {
                val existingBudgets = activeRepo.getMonthlyBudgets(year, month).firstOrNull() ?: emptyList()
                val currentCategoryBudget = existingBudgets.firstOrNull { it.itemType == "CATEGORY" && it.itemId == targetCategory }
                val currentBudgetedAmount = currentCategoryBudget?.budgetedAmount ?: 0.0
                val addAmt = if (amount > 0.0) amount else item.estimatedAmount
                val newAmount = currentBudgetedAmount + addAmt
                
                activeRepo.saveMonthlyBudget(
                    MonthlyBudget(
                        year = year,
                        month = month,
                        itemType = "CATEGORY",
                        itemId = targetCategory,
                        budgetedAmount = newAmount,
                        isEnabled = true,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                activeRepo.setWishlistAddedToBudget(item.id, true)
            }
        }
    }

    fun convertWishlistToSavingsGoal(
        item: WishlistItem,
        targetDateMs: Long,
        goalName: String = item.title,
        targetAmount: Double = item.estimatedAmount,
        notes: String = item.notes
    ) {
        viewModelScope.launch {
            val goal = SavingsGoal(
                name = goalName.ifBlank { item.title },
                targetAmount = if (targetAmount > 0.0) targetAmount else item.estimatedAmount,
                targetDate = targetDateMs,
                notes = if (notes.isNotBlank()) notes else if (item.notes.isNotBlank()) "Wishlist item: ${item.notes}" else "Converted from Wishlist",
                colorHex = "#10B981",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val goalId = activeRepo.saveSavingsGoal(goal, emptyList())
            activeRepo.linkWishlistToSavingsGoal(item.id, goalId)
            activeRepo.saveWishlistItem(item.copy(targetType = WishlistTargetType.SAVINGS_GOAL, linkedGoalId = goalId))
        }
    }

    fun getWishlistItemsForMonth(year: Int, month: Int) = activeRepo.getWishlistItemsForMonth(year, month)

    fun saveSavingsGoal(goal: SavingsGoal, allocations: List<Pair<Long, Double>>) {
        viewModelScope.launch {
            activeRepo.saveSavingsGoal(goal, allocations)
        }
    }

    fun deleteSavingsGoal(goalId: Long) {
        viewModelScope.launch {
            activeRepo.deleteSavingsGoal(goalId)
        }
    }

    fun toggleSavingsGoalCompleted(goalId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            activeRepo.setSavingsGoalCompleted(goalId, isCompleted)
        }
    }

    fun updateGoalAllocation(goalId: Long, accountId: Long, amount: Double) {
        viewModelScope.launch {
            activeRepo.updateGoalAllocation(goalId, accountId, amount)
        }
    }

    fun saveTransaction(transaction: Transaction) {
        viewModelScope.launch {
            if (transaction.id == 0L) {
                activeRepo.insertTransaction(transaction)
            } else {
                activeRepo.updateTransaction(transaction)
            }
            transaction.debitAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, transaction.dateEpochMs) }
            transaction.creditAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, transaction.dateEpochMs) }
            com.example.widget.WidgetUpdateHelper.updateAllWidgets(getApplication<android.app.Application>())
        }
    }

    fun saveTransferWithFee(transferTx: Transaction, feeTx: Transaction?, previousFeeTxId: Long? = null) {
        viewModelScope.launch {
            val transferId = if (transferTx.id == 0L) {
                activeRepo.insertTransaction(transferTx)
            } else {
                activeRepo.updateTransaction(transferTx)
                transferTx.id
            }

            transferTx.debitAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, transferTx.dateEpochMs) }
            transferTx.creditAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, transferTx.dateEpochMs) }

            if (feeTx != null && feeTx.amount > 0) {
                val tagPattern = "[TransferTx:$transferId]"
                val feeNote = if (feeTx.note.contains("[TransferTx:")) feeTx.note else "${feeTx.note} $tagPattern".trim()
                val feeToSave = feeTx.copy(note = feeNote)

                if (previousFeeTxId != null && previousFeeTxId > 0L) {
                    activeRepo.updateTransaction(feeToSave.copy(id = previousFeeTxId))
                } else if (feeToSave.id != 0L) {
                    activeRepo.updateTransaction(feeToSave)
                } else {
                    activeRepo.insertTransaction(feeToSave)
                }
                feeToSave.creditAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, feeToSave.dateEpochMs) }
            } else if (previousFeeTxId != null && previousFeeTxId > 0L) {
                activeRepo.deleteTransactionById(previousFeeTxId)
            }
            com.example.widget.WidgetUpdateHelper.updateAllWidgets(getApplication<android.app.Application>())
        }
    }

    fun updateTransactions(transactions: List<Transaction>) {
        viewModelScope.launch {
            activeRepo.updateTransactions(transactions)
            transactions.forEach { tx ->
                tx.debitAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, tx.dateEpochMs) }
                tx.creditAccountId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, tx.dateEpochMs) }
            }
            com.example.widget.WidgetUpdateHelper.updateAllWidgets(getApplication<android.app.Application>())
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            trashManager.addTransaction(transaction)
            activeRepo.deleteTransaction(transaction)

            // If deleting a transfer, also delete any linked fee transaction
            if (transaction.type == TransactionType.TRANSFER) {
                val currentTxs = transactionsWithDetails.value
                val linkedFee = com.example.util.TransactionLinkHelper.findLinkedFeeTransaction(transaction, currentTxs)
                if (linkedFee != null) {
                    trashManager.addTransaction(linkedFee.transaction)
                    activeRepo.deleteTransaction(linkedFee.transaction)
                }
            }

            // If deleting a split transaction, also delete sibling split transactions in the same group
            if (com.example.util.TransactionLinkHelper.isSplitTransaction(transaction)) {
                val currentTxs = transactionsWithDetails.value
                val linkedSplits = com.example.util.TransactionLinkHelper.findLinkedSplitTransactions(transaction, currentTxs)
                linkedSplits.forEach { split ->
                    if (split.transaction.id != transaction.id) {
                        trashManager.addTransaction(split.transaction)
                        activeRepo.deleteTransaction(split.transaction)
                    }
                }
            }
            com.example.widget.WidgetUpdateHelper.updateAllWidgets(getApplication<android.app.Application>())
        }
    }

    fun deleteTransactions(transactions: List<Transaction>) {
        viewModelScope.launch {
            val currentTxs = transactionsWithDetails.value
            val allToDelete = mutableListOf<Transaction>()
            transactions.forEach { tx ->
                allToDelete.add(tx)
                if (tx.type == TransactionType.TRANSFER) {
                    val linkedFee = com.example.util.TransactionLinkHelper.findLinkedFeeTransaction(tx, currentTxs)
                    if (linkedFee != null && !allToDelete.any { it.id == linkedFee.transaction.id }) {
                        allToDelete.add(linkedFee.transaction)
                    }
                }
                if (com.example.util.TransactionLinkHelper.isSplitTransaction(tx)) {
                    val linkedSplits = com.example.util.TransactionLinkHelper.findLinkedSplitTransactions(tx, currentTxs)
                    linkedSplits.forEach { split ->
                        if (!allToDelete.any { it.id == split.transaction.id }) {
                            allToDelete.add(split.transaction)
                        }
                    }
                }
            }
            allToDelete.forEach { trashManager.addTransaction(it) }
            activeRepo.deleteTransactions(allToDelete)
        }
    }

    /**
     * Saves a split transaction group by inserting multiple linked transactions sharing a splitGroupId.
     * Replaces any existing split transactions from the group being edited.
     * Supports multi-account, multi-category, mixed expense/income/receivable splits.
     */
    fun saveSplitTransaction(
        splitGroupId: String,
        baseTx: Transaction,
        splitItems: List<com.example.data.model.TransactionSplitItem>,
        existingSplitTxs: List<Transaction> = emptyList()
    ) {
        viewModelScope.launch {
            // Delete old split transactions being replaced
            if (existingSplitTxs.isNotEmpty()) {
                activeRepo.deleteTransactions(existingSplitTxs)
            }

            val splitTag = "[SplitGroup:$splitGroupId]"
            splitItems.forEachIndexed { index, item ->
                val cleanNote = com.example.util.TransactionLinkHelper.getCleanNote(item.note.ifBlank { baseTx.note })
                val finalNote = if (cleanNote.isNotBlank()) "$splitTag $cleanNote" else splitTag

                val lineType = item.type
                val (debitAccId, creditAccId) = when (lineType) {
                    com.example.data.model.TransactionType.EXPENSE -> {
                        val payingAcc = item.creditAccountId ?: item.debitAccountId ?: baseTx.creditAccountId ?: baseTx.debitAccountId
                        Pair(null, payingAcc)
                    }
                    com.example.data.model.TransactionType.INCOME -> {
                        val receivingAcc = item.debitAccountId ?: item.creditAccountId ?: baseTx.debitAccountId ?: baseTx.creditAccountId
                        Pair(receivingAcc, null)
                    }
                    com.example.data.model.TransactionType.TRANSFER -> {
                        val destAcc = item.debitAccountId ?: if (baseTx.type == com.example.data.model.TransactionType.TRANSFER) baseTx.debitAccountId else null
                        val srcAcc = item.creditAccountId ?: baseTx.creditAccountId ?: baseTx.debitAccountId
                        Pair(destAcc, srcAcc)
                    }
                }

                val txToSave = baseTx.copy(
                    id = 0L,
                    type = lineType,
                    amount = item.amount,
                    categoryId = item.categoryId,
                    subCategoryId = item.subCategoryId,
                    debitAccountId = debitAccId,
                    creditAccountId = creditAccId,
                    payeeOrPayer = item.payeeOrPayer.ifBlank { baseTx.payeeOrPayer },
                    note = finalNote,
                    createdAt = System.currentTimeMillis() + index
                )
                activeRepo.insertTransaction(txToSave)

                debitAccId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, baseTx.dateEpochMs) }
                creditAccId?.let { id -> if (id > 0L) dashboardPrefs.onAccountActivity(id, baseTx.dateEpochMs) }
            }
        }
    }

    fun saveAccount(account: Account) {
        viewModelScope.launch {
            if (account.id == 0L) {
                activeRepo.insertAccount(account)
            } else {
                activeRepo.updateAccount(account)
            }
        }
    }

    fun saveAccounts(accounts: List<Account>) {
        viewModelScope.launch {
            activeRepo.updateAccounts(accounts)
        }
    }

    fun updateAccounts(accounts: List<Account>) = saveAccounts(accounts)

    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            trashManager.addAccount(account)
            activeRepo.deleteAccount(account)
        }
    }

    fun deleteAccountWithStrategy(
        account: Account,
        deleteTransactions: Boolean,
        targetAccountId: Long?,
        transactionTargetMap: Map<Long, Long>? = null
    ) {
        viewModelScope.launch {
            trashManager.addAccount(account)
            activeRepo.deleteAccountWithStrategy(account, deleteTransactions, targetAccountId, transactionTargetMap)
        }
    }

    fun deleteAccounts(accounts: List<Account>) {
        viewModelScope.launch {
            accounts.forEach { trashManager.addAccount(it) }
            activeRepo.deleteAccounts(accounts)
        }
    }

    fun saveCategory(category: Category) {
        viewModelScope.launch {
            if (category.id == 0L) {
                activeRepo.insertCategory(category)
            } else {
                activeRepo.updateCategory(category)
            }
        }
    }

    fun updateCategory(category: Category) = saveCategory(category)

    fun saveCategories(categories: List<Category>) {
        viewModelScope.launch {
            activeRepo.updateCategories(categories)
        }
    }

    fun updateCategories(categories: List<Category>) = saveCategories(categories)

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            trashManager.addCategory(category)
            activeRepo.deleteCategory(category)
        }
    }

    fun deleteCategoryWithStrategy(
        category: Category,
        deleteTransactions: Boolean,
        targetCategoryId: Long?,
        transactionTargetMap: Map<Long, Long>? = null
    ) {
        viewModelScope.launch {
            trashManager.addCategory(category)
            activeRepo.deleteCategoryWithStrategy(category, deleteTransactions, targetCategoryId, transactionTargetMap)
        }
    }

    fun deleteCategories(categories: List<Category>) {
        viewModelScope.launch {
            categories.forEach { trashManager.addCategory(it) }
            activeRepo.deleteCategories(categories)
        }
    }

    fun restoreTrashedItem(item: com.example.util.TrashedItem) {
        viewModelScope.launch {
            try {
                when (item.type) {
                    com.example.util.TrashItemType.TRANSACTION -> {
                        val json = org.json.JSONObject(item.rawJsonData)
                        val tx = Transaction(
                            id = 0L,
                            type = TransactionType.valueOf(json.optString("type", TransactionType.EXPENSE.name)),
                            amount = json.optDouble("amount", 0.0),
                            dateEpochMs = json.optLong("dateEpochMs", System.currentTimeMillis()),
                            note = json.optString("note", ""),
                            payeeOrPayer = json.optString("payeeOrPayer", ""),
                            debitAccountId = if (json.has("debitAccountId") && !json.isNull("debitAccountId")) json.getLong("debitAccountId") else null,
                            creditAccountId = if (json.has("creditAccountId") && !json.isNull("creditAccountId")) json.getLong("creditAccountId") else null,
                            categoryId = if (json.has("categoryId") && !json.isNull("categoryId")) json.getLong("categoryId") else null
                        )
                        activeRepo.insertTransaction(tx)
                    }
                    com.example.util.TrashItemType.ACCOUNT -> {
                        val json = org.json.JSONObject(item.rawJsonData)
                        val acc = Account(
                            id = 0L,
                            nameEn = json.optString("nameEn", item.title),
                            nameBn = json.optString("nameBn", ""),
                            type = AccountType.valueOf(json.optString("type", AccountType.ASSET.name)),
                            parentId = if (json.has("parentId") && !json.isNull("parentId")) json.getLong("parentId") else null
                        )
                        activeRepo.insertAccount(acc)
                    }
                    com.example.util.TrashItemType.CATEGORY -> {
                        val json = org.json.JSONObject(item.rawJsonData)
                        val cat = Category(
                            id = 0L,
                            nameEn = json.optString("nameEn", item.title),
                            nameBn = json.optString("nameBn", ""),
                            type = CategoryType.valueOf(json.optString("type", CategoryType.EXPENSE.name)),
                            parentId = if (json.has("parentId") && !json.isNull("parentId")) json.getLong("parentId") else null
                        )
                        activeRepo.insertCategory(cat)
                    }
                }
                trashManager.removeItem(item.id)
            } catch (e: Exception) {
                // If restore fails silently log
            }
        }
    }

    fun deleteTrashedItemPermanently(item: com.example.util.TrashedItem) {
        trashManager.removeItem(item.id)
    }

    fun emptyTrash() {
        trashManager.clearAll()
    }

    fun saveRecurringBill(bill: RecurringBill) {
        viewModelScope.launch {
            if (bill.id == 0L) {
                activeRepo.insertRecurringBill(bill)
            } else {
                activeRepo.updateRecurringBill(bill)
            }
        }
    }

    fun deleteRecurringBill(bill: RecurringBill) {
        viewModelScope.launch {
            activeRepo.deleteRecurringBill(bill)
        }
    }

    fun payRecurringBill(bill: RecurringBill) {
        viewModelScope.launch {
            activeRepo.payRecurringBill(bill)
        }
    }

    fun triggerInstantSync() {
        if (!_isDemoMode.value) {
            SyncManager.triggerInstantJsonSync(getApplication())
        }
    }

    fun trigger24hDatabaseBackup() {
        if (!_isDemoMode.value) {
            SyncManager.forceImmediateDatabaseBackup(getApplication())
        }
    }

    fun createLocalBackup(onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            try {
                val targetDir = backupSettingsConfig.value.localBackupDirectory
                val file = BackupManager.createLocalBackupFile(
                    context = getApplication(),
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    itemImageCacheDao = activeRepo.itemImageCacheDao,
                    targetDirectory = targetDir,
                    includeSettings = true
                )
                _backupUiState.value = BackupUiState.Success("Backup created successfully: ${file.name}\nSaved to: ${file.parent ?: "Storage"}")
                onFileReady(file)
            } catch (e: Exception) {
                _backupUiState.value = BackupUiState.Error("Backup failed: ${e.localizedMessage}")
            }
        }
    }

    fun exportBackupToUri(uri: Uri, includeSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val success = BackupManager.exportBackupToUri(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                includeSettings = includeSettings
            )
            if (success) {
                _backupUiState.value = BackupUiState.Success("Backup exported successfully to storage")
            } else {
                _backupUiState.value = BackupUiState.Error("Export failed")
            }
        }
    }

    fun restoreBackupFromUri(uri: Uri, restoreData: Boolean = true, restoreSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = BackupManager.restoreBackupFromUri(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                restoreData = restoreData,
                restoreSettings = restoreSettings
            )
            result.onSuccess { count ->
                _backupUiState.value = BackupUiState.Success("Restored $count records successfully!")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Restore failed: ${err.localizedMessage}")
            }
        }
    }

    fun mergeBackupFromUri(uri: Uri, restoreSettings: Boolean = false) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            try {
                val json = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use {
                        it.bufferedReader().readText()
                    }
                } ?: return@launch run {
                    _backupUiState.value = BackupUiState.Error("Cannot open backup file")
                }
                val result = BackupManager.mergeFromJson(
                    context = getApplication(),
                    json = json,
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    restoreSettings = restoreSettings
                )
                result.onSuccess { count ->
                    _backupUiState.value = BackupUiState.Success("Merged $count records successfully!")
                }.onFailure { err ->
                    _backupUiState.value = BackupUiState.Error("Merge failed: ${err.localizedMessage}")
                }
            } catch (e: Exception) {
                _backupUiState.value = BackupUiState.Error("Merge failed: ${e.localizedMessage}")
            }
        }
    }

    fun restoreLocalBackup(file: java.io.File, restoreData: Boolean = true, restoreSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            try {
                val json = withContext(Dispatchers.IO) { file.readText() }
                val result = BackupManager.restoreFromJson(
                    context = getApplication(),
                    json = json,
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    restoreData = restoreData,
                    restoreSettings = restoreSettings
                )
                result.onSuccess { count ->
                    _backupUiState.value = BackupUiState.Success("Restored $count records from ${file.name}!")
                }.onFailure { err ->
                    _backupUiState.value = BackupUiState.Error("Restore failed: ${err.localizedMessage}")
                }
            } catch (e: Exception) {
                _backupUiState.value = BackupUiState.Error("Restore failed: ${e.localizedMessage}")
            }
        }
    }

    fun mergeLocalBackup(file: java.io.File, restoreSettings: Boolean = false) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            try {
                val json = withContext(Dispatchers.IO) { file.readText() }
                val result = BackupManager.mergeFromJson(
                    context = getApplication(),
                    json = json,
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    restoreSettings = restoreSettings
                )
                result.onSuccess { count ->
                    _backupUiState.value = BackupUiState.Success("Merged $count records from ${file.name}!")
                }.onFailure { err ->
                    _backupUiState.value = BackupUiState.Error("Merge failed: ${err.localizedMessage}")
                }
            } catch (e: Exception) {
                _backupUiState.value = BackupUiState.Error("Merge failed: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getBackupPreviewFromUri(uri: Uri): BudgetBackupData? = withContext(Dispatchers.IO) {
        BackupManager.parseBackupData(getApplication(), uri)
    }

    suspend fun getBackupPreviewFromDrive(account: GoogleSignInAccount, fileId: String): BudgetBackupData? = withContext(Dispatchers.IO) {
        val json = GoogleDriveService.fetchDriveBackupJson(getApplication(), account, fileId)
        if (json != null) BackupManager.parseBackupDataFromJson(json) else null
    }

    private val _driveBackups = MutableStateFlow<List<GoogleDriveBackupFile>>(emptyList())
    val driveBackups: StateFlow<List<GoogleDriveBackupFile>> = _driveBackups.asStateFlow()

    private val _secondaryDriveBackups = MutableStateFlow<List<GoogleDriveBackupFile>>(emptyList())
    val secondaryDriveBackups: StateFlow<List<GoogleDriveBackupFile>> = _secondaryDriveBackups.asStateFlow()

    private val _signedInGoogleAccount = MutableStateFlow<GoogleSignInAccount?>(null)
    val signedInGoogleAccount: StateFlow<GoogleSignInAccount?> = _signedInGoogleAccount.asStateFlow()

    private val _secondarySignedInGoogleAccount = MutableStateFlow<GoogleSignInAccount?>(null)
    val secondarySignedInGoogleAccount: StateFlow<GoogleSignInAccount?> = _secondarySignedInGoogleAccount.asStateFlow()

    fun updateSignedInAccount(account: GoogleSignInAccount?) {
        updatePrimarySignedInAccount(account)
    }

    fun updatePrimarySignedInAccount(account: GoogleSignInAccount?) {
        _signedInGoogleAccount.value = account
        if (account != null) {
            backupPrefs.setPrimaryAccount(
                email = account.email ?: "",
                displayName = account.displayName ?: "",
                isLinked = true,
                photoUrl = account.photoUrl?.toString() ?: ""
            )
            fetchDriveBackups(account)
        } else {
            backupPrefs.setPrimaryAccount("", "", false)
            _driveBackups.value = emptyList()
        }
    }

    fun updateSecondarySignedInAccount(account: GoogleSignInAccount?) {
        _secondarySignedInGoogleAccount.value = account
        if (account != null) {
            backupPrefs.setSecondaryAccount(
                email = account.email ?: "",
                displayName = account.displayName ?: "",
                isLinked = true,
                photoUrl = account.photoUrl?.toString() ?: ""
            )
            fetchSecondaryDriveBackups(account)
        } else {
            backupPrefs.setSecondaryAccount("", "", false)
            _secondaryDriveBackups.value = emptyList()
        }
    }

    fun fetchDriveBackups(account: GoogleSignInAccount) {
        viewModelScope.launch {
            val result = GoogleDriveService.listDriveBackups(getApplication(), account)
            result.onSuccess { list ->
                _driveBackups.value = list
                checkAndPromptCloudRestore(1, list)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Could not list Drive backups: ${err.localizedMessage}")
            }
        }
    }

    fun fetchSecondaryDriveBackups(account: GoogleSignInAccount) {
        viewModelScope.launch {
            val result = GoogleDriveService.listDriveBackups(getApplication(), account)
            result.onSuccess { list ->
                _secondaryDriveBackups.value = list
                checkAndPromptCloudRestore(2, list)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Could not list Secondary Drive backups: ${err.localizedMessage}")
            }
        }
    }

    fun backupToGoogleDrive(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val folderType = backupSettingsConfig.value.primaryAccount.driveFolderType
            val result = GoogleDriveService.uploadBackupToDrive(
                context = getApplication(),
                account = account,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                folderType = folderType,
                includeSettings = true
            )
            result.onSuccess { driveRes ->
                backupPrefs.recordPrimarySync()
                _backupUiState.value = BackupUiState.Success("Database backed up to Google Drive ($folderType)")
                fetchDriveBackups(account)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Google Drive backup failed: ${err.localizedMessage}")
            }
        }
    }

    fun backupToSecondaryGoogleDrive(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val folderType = backupSettingsConfig.value.secondaryAccount.driveFolderType
            val result = GoogleDriveService.uploadBackupToDrive(
                context = getApplication(),
                account = account,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                folderType = folderType,
                includeSettings = true
            )
            result.onSuccess { driveRes ->
                backupPrefs.recordSecondarySync()
                _backupUiState.value = BackupUiState.Success("Database backed up to Secondary Google Drive ($folderType)")
                fetchSecondaryDriveBackups(account)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Secondary Google Drive backup failed: ${err.localizedMessage}")
            }
        }
    }

    fun backupToBothDrives(primary: GoogleSignInAccount?, secondary: GoogleSignInAccount?) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            var primarySuccess = false
            var secondarySuccess = false
            var errorMsg = ""

            if (primary != null) {
                val pFolder = backupSettingsConfig.value.primaryAccount.driveFolderType
                val res1 = GoogleDriveService.uploadBackupToDrive(
                    context = getApplication(),
                    account = primary,
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    itemImageCacheDao = activeRepo.itemImageCacheDao,
                    folderType = pFolder,
                    includeSettings = true
                )
                if (res1.isSuccess) {
                    primarySuccess = true
                    backupPrefs.recordPrimarySync()
                    fetchDriveBackups(primary)
                } else {
                    errorMsg += "Primary: ${res1.exceptionOrNull()?.localizedMessage}. "
                }
            }

            if (secondary != null) {
                val sFolder = backupSettingsConfig.value.secondaryAccount.driveFolderType
                val res2 = GoogleDriveService.uploadBackupToDrive(
                    context = getApplication(),
                    account = secondary,
                    accountDao = activeRepo.accountDao,
                    categoryDao = activeRepo.categoryDao,
                    transactionDao = activeRepo.transactionDao,
                    recurringBillDao = activeRepo.recurringBillDao,
                    monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                    budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                    savingsGoalDao = activeRepo.savingsGoalDao,
                    wishlistDao = activeRepo.wishlistDao,
                    itemImageCacheDao = activeRepo.itemImageCacheDao,
                    folderType = sFolder,
                    includeSettings = true
                )
                if (res2.isSuccess) {
                    secondarySuccess = true
                    backupPrefs.recordSecondarySync()
                    fetchSecondaryDriveBackups(secondary)
                } else {
                    errorMsg += "Secondary: ${res2.exceptionOrNull()?.localizedMessage}. "
                }
            }

            if (primarySuccess && secondarySuccess) {
                _backupUiState.value = BackupUiState.Success("Dual Online Sync completed! Backed up to both Google Drive accounts.")
            } else if (primarySuccess || secondarySuccess) {
                _backupUiState.value = BackupUiState.Success("Synced to available account. $errorMsg")
            } else {
                _backupUiState.value = BackupUiState.Error("Dual sync failed: $errorMsg")
            }
        }
    }

    fun restoreFromGoogleDrive(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile, restoreData: Boolean = true, restoreSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = GoogleDriveService.restoreFromDriveFile(
                context = getApplication(),
                account = account,
                fileId = backupFile.id,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                restoreData = restoreData,
                restoreSettings = restoreSettings
            )
            result.onSuccess { count ->
                onRestoreOrMergeCompleted(backupFile.id)
                _backupUiState.value = BackupUiState.Success("Successfully restored $count records from Google Drive!")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Restore from Drive failed: ${err.localizedMessage}")
            }
        }
    }

    fun restoreFromSecondaryGoogleDrive(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile, restoreData: Boolean = true, restoreSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = GoogleDriveService.restoreFromDriveFile(
                context = getApplication(),
                account = account,
                fileId = backupFile.id,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                restoreData = restoreData,
                restoreSettings = restoreSettings
            )
            result.onSuccess { count ->
                onRestoreOrMergeCompleted(backupFile.id)
                _backupUiState.value = BackupUiState.Success("Successfully restored $count records from Secondary Google Drive!")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Restore from Secondary Drive failed: ${err.localizedMessage}")
            }
        }
    }

    fun deleteDriveBackup(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val success = GoogleDriveService.deleteDriveBackup(getApplication(), account, backupFile.id)
            if (success) {
                _backupUiState.value = BackupUiState.Success("Drive backup deleted")
                fetchDriveBackups(account)
            } else {
                _backupUiState.value = BackupUiState.Error("Failed to delete Drive backup")
            }
        }
    }

    fun deleteSecondaryDriveBackup(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val success = GoogleDriveService.deleteDriveBackup(getApplication(), account, backupFile.id)
            if (success) {
                _backupUiState.value = BackupUiState.Success("Secondary Drive backup deleted")
                fetchSecondaryDriveBackups(account)
            } else {
                _backupUiState.value = BackupUiState.Error("Failed to delete Secondary Drive backup")
            }
        }
    }

    // Quick Sync
    fun triggerQuickSync() {
        viewModelScope.launch {
            if (_isDemoMode.value) {
                _backupUiState.value = BackupUiState.Success("Sync disabled in Demo mode (demo data is never backed up)")
                return@launch
            }
            _backupUiState.value = BackupUiState.Loading
            SyncManager.triggerInstantJsonSync(getApplication())
            val config = backupSettingsConfig.value
            val isAnyCloudLinked = config.primaryAccount.isLinked || config.secondaryAccount.isLinked
            if (isAnyCloudLinked) {
                val now = System.currentTimeMillis()
                backupPrefs.recordSyncTimestamp(now)
                _backupUiState.value = BackupUiState.Success("QuickSync completed successfully")
            } else {
                _backupUiState.value = BackupUiState.Success("Local data snapshot saved. Connect cloud account in Backup & Sync for cloud backup.")
            }
        }
    }

    // Backup Settings Configuration
    fun setCloudProvider(provider: String) = backupPrefs.setCloudProvider(provider)
    fun setPrimaryProvider(provider: String) = backupPrefs.setPrimaryProvider(provider)
    fun setSecondaryProvider(provider: String) = backupPrefs.setSecondaryProvider(provider)
    fun setAccountLinked(linked: Boolean) = backupPrefs.setAccountLinked(linked)
    fun setDualSyncEnabled(enabled: Boolean) = backupPrefs.setDualSyncEnabled(enabled)
    fun setPrimaryAccount(email: String, displayName: String, isLinked: Boolean, serverUrl: String = "", accessToken: String = "", photoUrl: String = "") = backupPrefs.setPrimaryAccount(email, displayName, isLinked, serverUrl, accessToken, photoUrl)
    fun setSecondaryAccount(email: String, displayName: String, isLinked: Boolean, serverUrl: String = "", accessToken: String = "", photoUrl: String = "") = backupPrefs.setSecondaryAccount(email, displayName, isLinked, serverUrl, accessToken, photoUrl)

    fun fetchCloudBackups(driveIndex: Int) {
        viewModelScope.launch {
            val accountInfo = if (driveIndex == 1) backupSettingsConfig.value.primaryAccount else backupSettingsConfig.value.secondaryAccount
            when {
                accountInfo.provider.contains("Google", ignoreCase = true) -> {
                    val googleAcc = if (driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    if (googleAcc != null) {
                        if (driveIndex == 1) fetchDriveBackups(googleAcc) else fetchSecondaryDriveBackups(googleAcc)
                    } else if (accountInfo.email.isNotBlank()) {
                        val res = GoogleDriveService.listDriveBackupsForEmail(getApplication(), accountInfo.email)
                        res.onSuccess { list ->
                            if (driveIndex == 1) _driveBackups.value = list else _secondaryDriveBackups.value = list
                            checkAndPromptCloudRestore(driveIndex, list)
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Could not list Drive backups: ${err.localizedMessage}")
                        }
                    }
                }
                accountInfo.provider.contains("Dropbox", ignoreCase = true) -> {
                    val validToken = DropboxService.getValidAccessToken(getApplication(), driveIndex)
                    if (validToken.isNotBlank()) {
                        val res = DropboxService.listBackups(validToken)
                        res.onSuccess { list ->
                            if (driveIndex == 1) _driveBackups.value = list else _secondaryDriveBackups.value = list
                            checkAndPromptCloudRestore(driveIndex, list)
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Dropbox list failed: ${err.localizedMessage}")
                        }
                    } else {
                        if (driveIndex == 1) _driveBackups.value = emptyList() else _secondaryDriveBackups.value = emptyList()
                    }
                }
            }
        }
    }

    fun backupToCloudProvider(driveIndex: Int) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val accountInfo = if (driveIndex == 1) backupSettingsConfig.value.primaryAccount else backupSettingsConfig.value.secondaryAccount
            when {
                accountInfo.provider.contains("Google", ignoreCase = true) -> {
                    val googleAcc = if (driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    val email = accountInfo.email
                    if (googleAcc != null) {
                        if (driveIndex == 1) backupToGoogleDrive(googleAcc) else backupToSecondaryGoogleDrive(googleAcc)
                    } else if (email.isNotBlank()) {
                        val folderType = accountInfo.driveFolderType
                        val result = GoogleDriveService.uploadBackupToDriveForEmail(
                            context = getApplication(),
                            email = email,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao,
                            folderType = folderType,
                            includeSettings = true
                        )
                        result.onSuccess {
                            if (driveIndex == 1) backupPrefs.recordPrimarySync() else backupPrefs.recordSecondarySync()
                            _backupUiState.value = BackupUiState.Success("Database backed up to Google Drive ($folderType)")
                            fetchCloudBackups(driveIndex)
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Google Drive backup failed: ${err.localizedMessage}")
                        }
                    } else {
                        _backupUiState.value = BackupUiState.Error("Please sign in with Google first")
                    }
                }
                accountInfo.provider.contains("Dropbox", ignoreCase = true) -> {
                    val validToken = DropboxService.getValidAccessToken(getApplication(), driveIndex)
                    if (validToken.isBlank()) {
                        _backupUiState.value = BackupUiState.Error("Please connect your Dropbox account first")
                        return@launch
                    }
                    val res = DropboxService.uploadBackup(
                        context = getApplication(),
                        accessToken = validToken,
                        accountDao = activeRepo.accountDao,
                        categoryDao = activeRepo.categoryDao,
                        transactionDao = activeRepo.transactionDao,
                        recurringBillDao = activeRepo.recurringBillDao,
                        monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                        budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                        savingsGoalDao = activeRepo.savingsGoalDao,
                        wishlistDao = activeRepo.wishlistDao,
                        itemImageCacheDao = activeRepo.itemImageCacheDao,
                        folderPath = "/Budgeter",
                        includeSettings = true
                    )
                    res.onSuccess {
                        if (driveIndex == 1) backupPrefs.recordPrimarySync() else backupPrefs.recordSecondarySync()
                        _backupUiState.value = BackupUiState.Success("Database backed up to Dropbox (/Budgeter)")
                        fetchCloudBackups(driveIndex)
                    }.onFailure { err ->
                        _backupUiState.value = BackupUiState.Error("Dropbox backup failed: ${err.localizedMessage}")
                    }
                }
                else -> {
                    triggerQuickSync()
                }
            }
        }
    }

    fun restoreFromCloudProvider(driveIndex: Int, backupFile: GoogleDriveBackupFile, restoreData: Boolean = true, restoreSettings: Boolean = true) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val accountInfo = if (driveIndex == 1) backupSettingsConfig.value.primaryAccount else backupSettingsConfig.value.secondaryAccount
            when {
                accountInfo.provider.contains("Google", ignoreCase = true) -> {
                    val googleAcc = if (driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    val email = accountInfo.email
                    if (googleAcc != null) {
                        if (driveIndex == 1) {
                            restoreFromGoogleDrive(googleAcc, backupFile, restoreData, restoreSettings)
                        } else {
                            restoreFromSecondaryGoogleDrive(googleAcc, backupFile, restoreData, restoreSettings)
                        }
                    } else if (email.isNotBlank()) {
                        val result = GoogleDriveService.restoreFromDriveFileForEmail(
                            context = getApplication(),
                            email = email,
                            fileId = backupFile.id,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao,
                            restoreData = restoreData,
                            restoreSettings = restoreSettings
                        )
                        result.onSuccess { count ->
                            onRestoreOrMergeCompleted(backupFile.id)
                            _backupUiState.value = BackupUiState.Success("Successfully restored $count records from Google Drive!")
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Restore failed: ${err.localizedMessage}")
                        }
                    }
                }
                accountInfo.provider.contains("Dropbox", ignoreCase = true) -> {
                    val validToken = DropboxService.getValidAccessToken(getApplication(), driveIndex)
                    if (validToken.isBlank()) {
                        _backupUiState.value = BackupUiState.Error("Please connect your Dropbox account first")
                        return@launch
                    }
                    val res = DropboxService.downloadBackup(validToken, backupFile.id)
                    res.onSuccess { jsonString ->
                        val importRes = BackupManager.restoreFromJson(
                            context = getApplication(),
                            json = jsonString,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao,
                            restoreData = restoreData,
                            restoreSettings = restoreSettings
                        )
                        importRes.onSuccess { count ->
                            onRestoreOrMergeCompleted(backupFile.id)
                            _backupUiState.value = BackupUiState.Success("Successfully restored $count records from Dropbox!")
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Failed to parse Dropbox backup: ${err.localizedMessage}")
                        }
                    }.onFailure { err ->
                        _backupUiState.value = BackupUiState.Error("Dropbox download failed: ${err.localizedMessage}")
                    }
                }
            }
        }
    }

    fun mergeFromCloudProvider(driveIndex: Int, backupFile: GoogleDriveBackupFile, restoreSettings: Boolean = false) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val accountInfo = if (driveIndex == 1) backupSettingsConfig.value.primaryAccount else backupSettingsConfig.value.secondaryAccount
            when {
                accountInfo.provider.contains("Google", ignoreCase = true) -> {
                    val googleAcc = if (driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    val email = accountInfo.email
                    if (googleAcc != null) {
                        if (driveIndex == 1) {
                            mergeFromGoogleDrive(googleAcc, backupFile, restoreSettings)
                        } else {
                            mergeFromSecondaryGoogleDrive(googleAcc, backupFile, restoreSettings)
                        }
                    } else if (email.isNotBlank()) {
                        val result = GoogleDriveService.mergeFromDriveFileForEmail(
                            context = getApplication(),
                            email = email,
                            fileId = backupFile.id,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao,
                            restoreSettings = restoreSettings
                        )
                        result.onSuccess { count ->
                            _backupUiState.value = BackupUiState.Success("Successfully merged $count records from Google Drive!")
                        }.onFailure { err ->
                            _backupUiState.value = BackupUiState.Error("Merge failed: ${err.localizedMessage}")
                        }
                    }
                }
                accountInfo.provider.contains("Dropbox", ignoreCase = true) -> {
                    val validToken = DropboxService.getValidAccessToken(getApplication(), driveIndex)
                    if (validToken.isBlank()) {
                        _backupUiState.value = BackupUiState.Error("Please connect your Dropbox account first")
                        return@launch
                    }
                    val result = DropboxService.mergeFromDropbox(
                        context = getApplication(),
                        accessToken = validToken,
                        pathOrId = backupFile.id,
                        accountDao = activeRepo.accountDao,
                        categoryDao = activeRepo.categoryDao,
                        transactionDao = activeRepo.transactionDao,
                        recurringBillDao = activeRepo.recurringBillDao,
                        monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                        budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                        savingsGoalDao = activeRepo.savingsGoalDao,
                        wishlistDao = activeRepo.wishlistDao,
                        itemImageCacheDao = activeRepo.itemImageCacheDao,
                        restoreSettings = restoreSettings
                    )
                    result.onSuccess { count ->
                        onRestoreOrMergeCompleted(backupFile.id)
                        _backupUiState.value = BackupUiState.Success("Successfully merged $count records from Dropbox!")
                    }.onFailure { err ->
                        _backupUiState.value = BackupUiState.Error("Failed to merge Dropbox backup: ${err.localizedMessage}")
                    }
                }
            }
        }
    }

    fun mergeFromGoogleDrive(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile, restoreSettings: Boolean = false) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = GoogleDriveService.mergeFromDriveFile(
                context = getApplication(),
                account = account,
                fileId = backupFile.id,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                restoreSettings = restoreSettings
            )
            result.onSuccess { count ->
                onRestoreOrMergeCompleted(backupFile.id)
                _backupUiState.value = BackupUiState.Success("Successfully merged $count records from Google Drive!")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Merge from Drive failed: ${err.localizedMessage}")
            }
        }
    }

    fun mergeFromSecondaryGoogleDrive(account: GoogleSignInAccount, backupFile: GoogleDriveBackupFile, restoreSettings: Boolean = false) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = GoogleDriveService.mergeFromDriveFile(
                context = getApplication(),
                account = account,
                fileId = backupFile.id,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                recurringBillDao = activeRepo.recurringBillDao,
                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                savingsGoalDao = activeRepo.savingsGoalDao,
                wishlistDao = activeRepo.wishlistDao,
                itemImageCacheDao = activeRepo.itemImageCacheDao,
                restoreSettings = restoreSettings
            )
            result.onSuccess { count ->
                onRestoreOrMergeCompleted(backupFile.id)
                _backupUiState.value = BackupUiState.Success("Successfully merged $count records from Secondary Google Drive!")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Merge from Secondary Drive failed: ${err.localizedMessage}")
            }
        }
    }

    fun checkForPreviousBackupsOnLaunch(forcePrompt: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = mutableListOf<DetectedBackupInfo>()
            val context = getApplication<Application>()
            val bPrefs = backupPrefs

            // 1. Scan Local Storage backups
            try {
                val localFiles = BackupManager.listLocalBackups(context, bPrefs.getLocalBackupDirectory())
                for (file in localFiles.take(5)) {
                    if (bPrefs.isBackupDismissed(file.name)) continue
                    try {
                        val json = file.readText()
                        val parsed = BackupManager.parseBackupDataFromJson(json)
                        list.add(
                            DetectedBackupInfo(
                                fileId = file.name,
                                fileName = file.name,
                                sourceProvider = "Local Storage",
                                timestamp = parsed?.exportedAt ?: file.lastModified(),
                                deviceName = parsed?.deviceName,
                                installationId = parsed?.installationId,
                                accountsCount = parsed?.accounts?.size,
                                transactionsCount = parsed?.transactions?.size,
                                localFile = file
                            )
                        )
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}

            // 2. Scan Google Drive if logged in or configured
            try {
                val googleAcc = _signedInGoogleAccount.value
                val email = bPrefs.getPrimaryEmail()
                if (googleAcc != null) {
                    val driveRes = GoogleDriveService.listDriveBackups(context, googleAcc)
                    driveRes.getOrNull()?.take(5)?.forEach { f ->
                        if (!bPrefs.isBackupDismissed(f.id)) {
                            list.add(
                                DetectedBackupInfo(
                                    fileId = f.id,
                                    fileName = f.name,
                                    sourceProvider = "Google Drive (Primary)",
                                    timestamp = com.example.util.DateUtils.parseIsoTimestamp(f.modifiedTime),
                                    deviceName = f.deviceName,
                                    installationId = f.installationId,
                                    accountsCount = f.accountsCount,
                                    transactionsCount = f.transactionsCount,
                                    driveIndex = 1,
                                    rawBackupFile = f
                                )
                            )
                        }
                    }
                } else if (email.isNotBlank() && bPrefs.getPrimaryProvider().contains("Google", ignoreCase = true)) {
                    val driveRes = GoogleDriveService.listDriveBackupsForEmail(context, email)
                    driveRes.getOrNull()?.take(5)?.forEach { f ->
                        if (!bPrefs.isBackupDismissed(f.id)) {
                            list.add(
                                DetectedBackupInfo(
                                    fileId = f.id,
                                    fileName = f.name,
                                    sourceProvider = "Google Drive (Primary)",
                                    timestamp = com.example.util.DateUtils.parseIsoTimestamp(f.modifiedTime),
                                    deviceName = f.deviceName,
                                    installationId = f.installationId,
                                    accountsCount = f.accountsCount,
                                    transactionsCount = f.transactionsCount,
                                    driveIndex = 1,
                                    rawBackupFile = f
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {}

            // 3. Scan Dropbox if token available
            try {
                val validToken = DropboxService.getValidAccessToken(context, 1)
                if (validToken.isNotBlank()) {
                    val dRes = DropboxService.listBackups(validToken, "/Budgeter")
                    dRes.getOrNull()?.take(5)?.forEach { f ->
                        if (!bPrefs.isBackupDismissed(f.id)) {
                            list.add(
                                DetectedBackupInfo(
                                    fileId = f.id,
                                    fileName = f.name,
                                    sourceProvider = "Dropbox (Primary)",
                                    timestamp = com.example.util.DateUtils.parseIsoTimestamp(f.modifiedTime),
                                    deviceName = f.deviceName,
                                    installationId = f.installationId,
                                    driveIndex = 1,
                                    rawBackupFile = f
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {}

            val sorted = list.sortedByDescending { it.timestamp }
            _detectedBackups.value = sorted
            if (sorted.isNotEmpty()) {
                if (!bPrefs.isFirstLaunchCheckDone() || forcePrompt) {
                    _showRestoreBanner.value = true
                    _firstLaunchCheckDialogVisible.value = true
                }
            }
        }
    }

    fun scanForPreviousBackups(forcePrompt: Boolean = false) {
        checkForPreviousBackupsOnLaunch(forcePrompt)
    }

    fun dismissRestoreBanner(fileId: String? = null) {
        if (!fileId.isNullOrBlank()) {
            backupPrefs.dismissBackup(fileId)
        }
        _showRestoreBanner.value = false
    }

    fun dismissFirstLaunchDialog() {
        backupPrefs.setFirstLaunchCheckDone(true)
        _firstLaunchCheckDialogVisible.value = false
    }

    fun restoreDetectedBackup(backupInfo: DetectedBackupInfo, merge: Boolean, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            var success = false
            var msg = ""

            val localFile = backupInfo.localFile
            val rawCloud = backupInfo.rawBackupFile
            val context = getApplication<Application>()

            if (localFile != null) {
                try {
                    val json = withContext(Dispatchers.IO) { localFile.readText() }
                    val result = if (merge) {
                        BackupManager.mergeFromJson(
                            context = context,
                            json = json,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao
                        )
                    } else {
                        BackupManager.restoreFromJson(
                            context = context,
                            json = json,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao
                        )
                    }
                    result.onSuccess { count ->
                        success = true
                        msg = if (merge) "Merged $count records from backup successfully!" else "Restored $count records successfully!"
                    }.onFailure { err ->
                        msg = "Restore failed: ${err.localizedMessage}"
                    }
                } catch (e: Exception) {
                    msg = "Error reading backup: ${e.localizedMessage}"
                }
            } else if (rawCloud != null) {
                if (backupInfo.sourceProvider.contains("Google", ignoreCase = true)) {
                    val googleAcc = if (backupInfo.driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    val email = if (backupInfo.driveIndex == 1) backupPrefs.getPrimaryEmail() else backupPrefs.getSecondaryEmail()
                    val result = if (googleAcc != null) {
                        if (merge) {
                            GoogleDriveService.mergeFromDriveFile(
                                context = context,
                                account = googleAcc,
                                fileId = rawCloud.id,
                                accountDao = activeRepo.accountDao,
                                categoryDao = activeRepo.categoryDao,
                                transactionDao = activeRepo.transactionDao,
                                recurringBillDao = activeRepo.recurringBillDao,
                                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                                savingsGoalDao = activeRepo.savingsGoalDao,
                                wishlistDao = activeRepo.wishlistDao,
                                itemImageCacheDao = activeRepo.itemImageCacheDao
                            )
                        } else {
                            GoogleDriveService.restoreFromDriveFile(
                                context = context,
                                account = googleAcc,
                                fileId = rawCloud.id,
                                accountDao = activeRepo.accountDao,
                                categoryDao = activeRepo.categoryDao,
                                transactionDao = activeRepo.transactionDao,
                                recurringBillDao = activeRepo.recurringBillDao,
                                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                                savingsGoalDao = activeRepo.savingsGoalDao,
                                wishlistDao = activeRepo.wishlistDao,
                                itemImageCacheDao = activeRepo.itemImageCacheDao
                            )
                        }
                    } else {
                        if (merge) {
                            GoogleDriveService.mergeFromDriveFileForEmail(
                                context = context,
                                email = email,
                                fileId = rawCloud.id,
                                accountDao = activeRepo.accountDao,
                                categoryDao = activeRepo.categoryDao,
                                transactionDao = activeRepo.transactionDao,
                                recurringBillDao = activeRepo.recurringBillDao,
                                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                                savingsGoalDao = activeRepo.savingsGoalDao,
                                wishlistDao = activeRepo.wishlistDao,
                                itemImageCacheDao = activeRepo.itemImageCacheDao
                            )
                        } else {
                            GoogleDriveService.restoreFromDriveFileForEmail(
                                context = context,
                                email = email,
                                fileId = rawCloud.id,
                                accountDao = activeRepo.accountDao,
                                categoryDao = activeRepo.categoryDao,
                                transactionDao = activeRepo.transactionDao,
                                recurringBillDao = activeRepo.recurringBillDao,
                                monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                                budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                                savingsGoalDao = activeRepo.savingsGoalDao,
                                wishlistDao = activeRepo.wishlistDao,
                                itemImageCacheDao = activeRepo.itemImageCacheDao
                            )
                        }
                    }
                    result.onSuccess { count ->
                        success = true
                        msg = if (merge) "Merged $count records from Google Drive!" else "Restored $count records from Google Drive!"
                    }.onFailure { err ->
                        msg = "Restore failed: ${err.localizedMessage}"
                    }
                } else if (backupInfo.sourceProvider.contains("Dropbox", ignoreCase = true)) {
                    val validToken = DropboxService.getValidAccessToken(context, backupInfo.driveIndex)
                    val result = if (merge) {
                        DropboxService.mergeFromDropbox(
                            context = context,
                            accessToken = validToken,
                            pathOrId = rawCloud.id,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao
                        )
                    } else {
                        DropboxService.restoreFromDropbox(
                            context = context,
                            accessToken = validToken,
                            pathOrId = rawCloud.id,
                            accountDao = activeRepo.accountDao,
                            categoryDao = activeRepo.categoryDao,
                            transactionDao = activeRepo.transactionDao,
                            recurringBillDao = activeRepo.recurringBillDao,
                            monthlyBudgetDao = activeRepo.monthlyBudgetDao,
                            budgetAdjustmentDao = activeRepo.budgetAdjustmentDao,
                            savingsGoalDao = activeRepo.savingsGoalDao,
                            wishlistDao = activeRepo.wishlistDao,
                            itemImageCacheDao = activeRepo.itemImageCacheDao
                        )
                    }
                    result.onSuccess { count ->
                        success = true
                        msg = if (merge) "Merged $count records from Dropbox!" else "Restored $count records from Dropbox!"
                    }.onFailure { err ->
                        msg = "Restore failed: ${err.localizedMessage}"
                    }
                }
            }

            if (success) {
                onRestoreOrMergeCompleted(backupInfo.fileId)
                _backupUiState.value = BackupUiState.Success(msg)
                onComplete(true)
            } else {
                _backupUiState.value = BackupUiState.Error(msg)
                onComplete(false)
            }
        }
    }

    fun deleteFromCloudProvider(driveIndex: Int, backupFile: GoogleDriveBackupFile) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val accountInfo = if (driveIndex == 1) backupSettingsConfig.value.primaryAccount else backupSettingsConfig.value.secondaryAccount
            when {
                accountInfo.provider.contains("Google", ignoreCase = true) -> {
                    val googleAcc = if (driveIndex == 1) _signedInGoogleAccount.value else _secondarySignedInGoogleAccount.value
                    val email = accountInfo.email
                    if (googleAcc != null) {
                        if (driveIndex == 1) deleteDriveBackup(googleAcc, backupFile) else deleteSecondaryDriveBackup(googleAcc, backupFile)
                    } else if (email.isNotBlank()) {
                        val success = GoogleDriveService.deleteDriveBackupForEmail(getApplication(), email, backupFile.id)
                        if (success) {
                            _backupUiState.value = BackupUiState.Success("Drive backup deleted")
                            fetchCloudBackups(driveIndex)
                        } else {
                            _backupUiState.value = BackupUiState.Error("Failed to delete Drive backup")
                        }
                    }
                }
                accountInfo.provider.contains("Dropbox", ignoreCase = true) -> {
                    val validToken = DropboxService.getValidAccessToken(getApplication(), driveIndex)
                    if (validToken.isBlank()) {
                        _backupUiState.value = BackupUiState.Error("Please connect your Dropbox account first")
                        return@launch
                    }
                    val res = DropboxService.deleteBackup(validToken, backupFile.id)
                    res.onSuccess {
                        _backupUiState.value = BackupUiState.Success("Dropbox snapshot deleted")
                        fetchCloudBackups(driveIndex)
                    }.onFailure { err ->
                        _backupUiState.value = BackupUiState.Error("Failed to delete Dropbox snapshot: ${err.localizedMessage}")
                    }
                }
            }
        }
    }

    fun startDropboxAuth(context: android.content.Context, appKey: String = DropboxService.DEFAULT_APP_KEY, driveIndex: Int) {
        val effectiveKey = appKey.trim().ifEmpty { DropboxService.DEFAULT_APP_KEY }
        val url = DropboxService.generateAuthUrl(context, effectiveKey, driveIndex)
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            _backupUiState.value = BackupUiState.Error("Could not open browser: ${e.localizedMessage}")
        }
    }

    fun handleDropboxAuthCode(code: String) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val res = DropboxService.exchangeAuthCode(getApplication(), code)
            res.onSuccess { result ->
                backupPrefs.setDropboxOAuthTokens(
                    driveIndex = result.driveIndex,
                    appKey = result.appKey,
                    accessToken = result.accessToken,
                    refreshToken = result.refreshToken,
                    expiresInSeconds = result.expiresInSeconds,
                    email = result.email,
                    displayName = result.displayName
                )
                _backupUiState.value = BackupUiState.Success("Connected to Dropbox as ${result.displayName}")
                fetchCloudBackups(result.driveIndex)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("Dropbox authentication failed: ${err.localizedMessage}")
            }
        }
    }

    fun handleDropboxAuthError(error: String) {
        _backupUiState.value = BackupUiState.Error("Dropbox authorization canceled or failed: $error")
    }

    fun disconnectDropbox(driveIndex: Int) {
        if (driveIndex == 1) {
            backupPrefs.setPrimaryAccount(
                email = "",
                displayName = "",
                isLinked = false,
                serverUrl = "",
                accessToken = ""
            )
            _driveBackups.value = emptyList()
        } else {
            backupPrefs.setSecondaryAccount(
                email = "",
                displayName = "",
                isLinked = false,
                serverUrl = "",
                accessToken = ""
            )
            _secondaryDriveBackups.value = emptyList()
        }
        _backupUiState.value = BackupUiState.Success("Disconnected Dropbox (Drive $driveIndex)")
    }

    fun connectDropbox(driveIndex: Int, token: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = DropboxService.testConnection(token)
            res.onSuccess { info ->
                if (driveIndex == 1) {
                    backupPrefs.setPrimaryAccount(
                        email = info.email,
                        displayName = info.displayName,
                        isLinked = true,
                        accessToken = token.trim()
                    )
                } else {
                    backupPrefs.setSecondaryAccount(
                        email = info.email,
                        displayName = info.displayName,
                        isLinked = true,
                        accessToken = token.trim()
                    )
                }
                _backupUiState.value = BackupUiState.Success("Connected to Dropbox as ${info.displayName}")
                fetchCloudBackups(driveIndex)
                onComplete(true, "Connected as ${info.displayName} (${info.email})")
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Connection error"
                _backupUiState.value = BackupUiState.Error("Dropbox connection failed: $msg")
                onComplete(false, msg)
            }
        }
    }

    // Cloud account setters are defined above at lines 1443-1444

    val syncLiveState: StateFlow<com.example.sync.SyncLiveStatus> = SyncManager.syncLiveState

    fun clearBackupUiState() {
        _backupUiState.value = BackupUiState.Idle
    }

    fun setLocalBackupDirectory(dir: String) {
        backupPrefs.setLocalBackupDirectory(dir)
        SyncManager.scheduleDailyAutoBackup(getApplication())
    }

    fun setAutoPhoneBackupEnabled(enabled: Boolean) {
        backupPrefs.setAutoPhoneBackupEnabled(enabled)
        SyncManager.scheduleDailyAutoBackup(getApplication())
    }

    fun setScheduledTime(hour: Int, minute: Int) {
        backupPrefs.setScheduledTime(hour, minute)
        SyncManager.scheduleDailyAutoBackup(getApplication())
    }

    fun setUploadAttachments(enabled: Boolean) = backupPrefs.setUploadAttachments(enabled)
    fun setAutoSyncData(enabled: Boolean) = backupPrefs.setAutoSyncData(enabled)
    fun setAutoSyncOnAppStart(enabled: Boolean) = backupPrefs.setAutoSyncOnAppStart(enabled)
    fun setAutoSyncOnAppClose(enabled: Boolean) = backupPrefs.setAutoSyncOnAppClose(enabled)
    fun setWifiOnly(enabled: Boolean) = backupPrefs.setWifiOnly(enabled)
    fun setPrimaryAutoSync(enabled: Boolean) = backupPrefs.setPrimaryAutoSync(enabled)
    fun setPrimaryWifiOnly(enabled: Boolean) = backupPrefs.setPrimaryWifiOnly(enabled)
    fun setPrimaryUploadAttachments(enabled: Boolean) = backupPrefs.setPrimaryUploadAttachments(enabled)
    fun setPrimaryFolderType(type: String) = backupPrefs.setPrimaryFolderType(type)
    fun setSecondaryAutoSync(enabled: Boolean) = backupPrefs.setSecondaryAutoSync(enabled)
    fun setSecondaryWifiOnly(enabled: Boolean) = backupPrefs.setSecondaryWifiOnly(enabled)
    fun setSecondaryUploadAttachments(enabled: Boolean) = backupPrefs.setSecondaryUploadAttachments(enabled)
    fun setSecondaryFolderType(type: String) = backupPrefs.setSecondaryFolderType(type)

    // Data Import: CSV (Excel) & QIF
    private val _csvImportPreview = MutableStateFlow<CsvImportPreview?>(null)
    val csvImportPreview: StateFlow<CsvImportPreview?> = _csvImportPreview.asStateFlow()

    private val _isImportingCsv = MutableStateFlow(false)
    val isImportingCsv: StateFlow<Boolean> = _isImportingCsv.asStateFlow()

    private val _pendingCsvUri = MutableStateFlow<Uri?>(null)
    val pendingCsvUri: StateFlow<Uri?> = _pendingCsvUri.asStateFlow()

    fun prepareCsvImport(uri: Uri) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            _pendingCsvUri.value = uri
            val result = CsvManager.parseCsvForPreview(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao
            )
            result.onSuccess { preview ->
                _backupUiState.value = BackupUiState.Idle
                _csvImportPreview.value = preview
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("CSV Parsing failed: ${err.localizedMessage}")
                _pendingCsvUri.value = null
            }
        }
    }

    fun updateCsvCustomMapping(customHeaderMap: Map<String, Int>) {
        val uri = _pendingCsvUri.value ?: return
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = CsvManager.parseCsvForPreview(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                customHeaderMap = customHeaderMap
            )
            result.onSuccess { preview ->
                _backupUiState.value = BackupUiState.Idle
                _csvImportPreview.value = preview
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("CSV Parsing failed: ${err.localizedMessage}")
            }
        }
    }

    fun confirmCsvImport(
        skipDuplicates: Boolean,
        autoCreateEntities: Boolean,
        customHeaderMap: Map<String, Int>? = null,
        repairedRows: List<ParsedCsvRow> = emptyList(),
        autoRepairUnsupported: Boolean = false
    ) {
        val uri = _pendingCsvUri.value ?: return
        viewModelScope.launch {
            _isImportingCsv.value = true
            _backupUiState.value = BackupUiState.Loading
            val result = CsvManager.executeImport(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao,
                skipDuplicates = skipDuplicates,
                autoCreateEntities = autoCreateEntities,
                customHeaderMap = customHeaderMap,
                repairedRows = repairedRows,
                autoRepairUnsupported = autoRepairUnsupported
            )
            _isImportingCsv.value = false
            _csvImportPreview.value = null
            _pendingCsvUri.value = null

            result.onSuccess { res ->
                val msg = buildString {
                    append("Successfully imported ${res.importedCount} transactions")
                    if (res.createdCategoriesCount > 0) append(", created ${res.createdCategoriesCount} categories")
                    if (res.createdAccountsCount > 0) append(", created ${res.createdAccountsCount} accounts")
                    if (res.skippedDuplicatesCount > 0) append(" (${res.skippedDuplicatesCount} duplicates skipped)")
                    if (res.unsupportedCount > 0) append(", ${res.unsupportedCount} unsupported rows skipped")
                }
                _backupUiState.value = BackupUiState.Success(msg)
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("CSV Import failed: ${err.localizedMessage}")
            }
        }
    }

    fun clearCsvImportPreview() {
        _csvImportPreview.value = null
        _pendingCsvUri.value = null
    }

    fun exportCsvToUri(uri: Uri, config: CsvExportConfig) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val allTxs = activeRepo.getAllTransactionsWithDetailsSnapshot()
            val success = CsvManager.exportCsvToUri(
                context = getApplication(),
                uri = uri,
                transactions = allTxs,
                config = config,
                currencyCode = currencyConfig.value.activeCode
            )
            if (success) {
                _backupUiState.value = BackupUiState.Success("CSV file exported successfully to storage")
            } else {
                _backupUiState.value = BackupUiState.Error("CSV Export failed")
            }
        }
    }

    fun exportAndShareCsv(config: CsvExportConfig, onShareReady: (Uri) -> Unit) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val allTxs = activeRepo.getAllTransactionsWithDetailsSnapshot()
            val shareUri = CsvManager.exportCsvToCacheAndGetShareUri(
                context = getApplication(),
                transactions = allTxs,
                config = config,
                currencyCode = currencyConfig.value.activeCode
            )
            if (shareUri != null) {
                _backupUiState.value = BackupUiState.Idle
                onShareReady(shareUri)
            } else {
                _backupUiState.value = BackupUiState.Error("Failed to prepare CSV for sharing")
            }
        }
    }

    fun importFromCsv(uri: Uri) = prepareCsvImport(uri)

    // Data Import: QIF
    fun importFromQif(uri: Uri) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            val result = DataImportHelper.importQif(
                context = getApplication(),
                uri = uri,
                accountDao = activeRepo.accountDao,
                categoryDao = activeRepo.categoryDao,
                transactionDao = activeRepo.transactionDao
            )
            result.onSuccess { count ->
                _backupUiState.value = BackupUiState.Success("Successfully imported $count records from QIF file")
            }.onFailure { err ->
                _backupUiState.value = BackupUiState.Error("QIF Import failed: ${err.localizedMessage}")
            }
        }
    }

    // Security & App Lock
    fun setAppLockEnabled(enabled: Boolean) {
        securityPrefs.setAppLockEnabled(enabled)
        if (!enabled) {
            _isAppLocked.value = false
        }
    }

    fun setSecurityPin(pin: String) {
        securityPrefs.setPin(pin)
    }

    fun verifySecurityPin(pin: String): Boolean {
        return securityPrefs.verifyPin(pin)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        securityPrefs.setBiometricEnabled(enabled)
    }

    fun setRequireAuthForGroupDeletion(enabled: Boolean) {
        securityPrefs.setRequireAuthForGroupDeletion(enabled)
    }

    fun setRequireAuthForMultiSelect(enabled: Boolean) {
        securityPrefs.setRequireAuthForMultiSelect(enabled)
    }

    fun setRequireAuthForTrashClear(enabled: Boolean) {
        securityPrefs.setRequireAuthForTrashClear(enabled)
    }

    fun setRequireAuthForBackupRestore(enabled: Boolean) {
        securityPrefs.setRequireAuthForBackupRestore(enabled)
    }

    fun setRequireAuthForBackupDeletion(enabled: Boolean) {
        securityPrefs.setRequireAuthForBackupDeletion(enabled)
    }

    fun setRequireAuthForCloudDisconnect(enabled: Boolean) {
        securityPrefs.setRequireAuthForCloudDisconnect(enabled)
    }

    fun setLockTimeoutSeconds(seconds: Int) {
        securityPrefs.setLockTimeoutSeconds(seconds)
    }

    fun setSecurityRecovery(question: String, answer: String) {
        securityPrefs.setSecurityRecovery(question, answer)
    }

    fun verifySecurityAnswer(answer: String): Boolean {
        return securityPrefs.verifySecurityAnswer(answer)
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun lockApp() {
        if (securityConfig.value.isAppLockEnabled && securityConfig.value.hasPin) {
            _isAppLocked.value = true
        }
    }

    fun onAppForegrounded() {
        val config = securityConfig.value
        if (config.isAppLockEnabled && config.hasPin) {
            if (lastBackgroundEpochMs > 0L) {
                val elapsedSeconds = (System.currentTimeMillis() - lastBackgroundEpochMs) / 1000
                if (elapsedSeconds >= config.lockTimeoutSeconds) {
                    _isAppLocked.value = true
                }
            } else {
                _isAppLocked.value = true
            }
        }
    }

    fun onAppBackgrounded() {
        lastBackgroundEpochMs = System.currentTimeMillis()
    }

    // Reset All Data to Initial Defaults
    fun resetAllData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.resetDatabaseToDefaults()
            trashManager.clearAll()
            _backupUiState.value = BackupUiState.Success("All data reset to initial defaults successfully")
            onComplete()
        }
    }

    // 1. Reset Data: Clears transactions, budgets, bills, adjustments, trash
    fun resetData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.resetData()
            trashManager.clearAll()
            _backupUiState.value = BackupUiState.Success("All transactions, budgets and bills reset successfully")
            onComplete()
        }
    }

    // 2. Reset Settings: Resets all preferences back to factory defaults
    fun resetSettings(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            themePrefs.resetToDefaults()
            currencyPrefs.resetToDefaults()
            displayFormatPrefs.resetToDefaults()
            dashboardPrefs.resetToDefaults()
            tabPrefs.resetToDefaults()
            autofillPrefs.resetToDefaults()
            accountCalcPrefs.resetAll()
            transferFeePrefs.resetToDefaults()
            backupPrefs.resetToDefaults()
            onComplete()
        }
    }

    // 3. Reset Data and Settings
    fun resetDataAndSettings(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.resetData()
            trashManager.clearAll()
            themePrefs.resetToDefaults()
            currencyPrefs.resetToDefaults()
            displayFormatPrefs.resetToDefaults()
            dashboardPrefs.resetToDefaults()
            tabPrefs.resetToDefaults()
            autofillPrefs.resetToDefaults()
            accountCalcPrefs.resetAll()
            transferFeePrefs.resetToDefaults()
            backupPrefs.resetToDefaults()
            _backupUiState.value = BackupUiState.Success("Data and settings reset successfully")
            onComplete()
        }
    }

    // 4. Reset to Default Structure (editable & deletable)
    fun resetToDefaultStructure(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.resetToDefaultStructure()
            trashManager.clearAll()
            _backupUiState.value = BackupUiState.Success("Default editable structure restored successfully")
            onComplete()
        }
    }

    // 5. Delete All Accounts
    fun deleteAllAccounts(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.deleteAllAccounts()
            trashManager.clearAll()
            _backupUiState.value = BackupUiState.Success("All accounts deleted successfully")
            onComplete()
        }
    }

    // 6. Delete All Categories
    fun deleteAllCategories(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.deleteAllCategories()
            trashManager.clearAll()
            _backupUiState.value = BackupUiState.Success("All categories deleted successfully")
            onComplete()
        }
    }

    // Icon Cache & Storage Management
    suspend fun getIconCacheStats(): com.example.util.IconHelper.IconCacheStats = withContext(Dispatchers.IO) {
        activeRepo.getUnusedIconCacheStats(getApplication())
    }

    suspend fun clearUnusedIconCache(): Pair<Int, Long> = withContext(Dispatchers.IO) {
        activeRepo.clearUnusedIconCache(getApplication())
    }

    fun saveItemImageCache(
        itemName: String,
        iconKey: String,
        source: ImageCacheSource = ImageCacheSource.USER_SELECTED,
        sourceTitle: String = "User Selected",
        originalQuery: String = ""
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val normalized = com.example.util.ItemCacheHelper.normalizeItemName(itemName)
            if (normalized.isBlank() || iconKey.isBlank()) return@launch
            val entry = ItemImageCache(
                itemName = itemName.trim(),
                normalizedItemName = normalized,
                iconKey = iconKey,
                source = source,
                sourceTitle = sourceTitle,
                originalQuery = originalQuery.ifBlank { itemName.trim() },
                lastUpdated = System.currentTimeMillis()
            )
            activeRepo.saveItemImageCache(entry)
        }
    }

    fun deleteItemImageCache(item: ItemImageCache) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.deleteItemImageCache(item)
        }
    }

    fun deleteItemImageCacheById(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.deleteItemImageCacheById(id)
        }
    }

    fun clearAllItemImageCache() {
        viewModelScope.launch(Dispatchers.IO) {
            activeRepo.clearAllItemImageCache()
        }
    }

    fun autoDiscoverAndCacheItemIcon(itemName: String, categoryId: Long? = null, subCategoryId: Long? = null) {
        if (itemName.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val normalized = com.example.util.ItemCacheHelper.normalizeItemName(itemName)
            if (normalized.isBlank()) return@launch
            val existing = activeRepo.getItemImageCacheByNormalizedName(normalized)
            if (existing == null) {
                com.example.util.ItemCacheHelper.discoverAndCacheItemIcon(
                    context = getApplication(),
                    itemName = itemName,
                    dao = activeRepo.itemImageCacheDao
                )
            }
        }
    }

    fun researchAndReplaceItemImage(
        itemName: String,
        newIconKey: String,
        sourceTitle: String = "User Selected"
    ) {
        saveItemImageCache(
            itemName = itemName,
            iconKey = newIconKey,
            source = ImageCacheSource.USER_SELECTED,
            sourceTitle = sourceTitle
        )
    }

    // 8. Fiscal Year Archiving & Pruning
    private val _archiveUiState = MutableStateFlow<ArchiveUiState>(ArchiveUiState.Idle)
    val archiveUiState: StateFlow<ArchiveUiState> = _archiveUiState.asStateFlow()

    private val _archiveImpactSummary = MutableStateFlow<com.example.util.ArchiveImpactSummary?>(null)
    val archiveImpactSummary: StateFlow<com.example.util.ArchiveImpactSummary?> = _archiveImpactSummary.asStateFlow()

    private val _localArchives = MutableStateFlow<List<java.io.File>>(emptyList())
    val localArchives: StateFlow<List<java.io.File>> = _localArchives.asStateFlow()

    private val _importArchivePreview = MutableStateFlow<com.example.util.ImportArchivePreview?>(null)
    val importArchivePreview: StateFlow<com.example.util.ImportArchivePreview?> = _importArchivePreview.asStateFlow()

    fun resetArchiveState() {
        _archiveUiState.value = ArchiveUiState.Idle
    }

    fun loadLocalArchives() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = activeRepo.listLocalArchives(getApplication())
            _localArchives.value = list
        }
    }

    fun analyzeArchiveImpact(
        startDateEpochMs: Long,
        endDateEpochMs: Long,
        dateRangeLabel: String
    ) {
        viewModelScope.launch {
            _archiveUiState.value = ArchiveUiState.Loading("Analyzing financial impact & calculating opening balances...")
            try {
                val summary = activeRepo.calculateArchiveImpact(startDateEpochMs, endDateEpochMs, dateRangeLabel)
                _archiveImpactSummary.value = summary
                _archiveUiState.value = ArchiveUiState.Idle
            } catch (e: Exception) {
                _archiveUiState.value = ArchiveUiState.Error("Failed to calculate impact: ${e.localizedMessage}")
            }
        }
    }

    fun clearArchiveImpact() {
        _archiveImpactSummary.value = null
    }

    fun executeArchiveAndPrune(
        impactSummary: com.example.util.ArchiveImpactSummary,
        userPassword: String?,
        targetDirectory: String? = null,
        saveToDrive: Boolean = false,
        saveToDropbox: Boolean = false,
        onComplete: (com.example.util.ArchiveVerificationResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            _archiveUiState.value = ArchiveUiState.Loading("Creating and encrypting fiscal archive...")
            val archiveResult = activeRepo.createAndVerifyArchive(
                context = getApplication(),
                impactSummary = impactSummary,
                userPassword = userPassword,
                targetDirectory = targetDirectory,
                saveToDrive = saveToDrive,
                saveToDropbox = saveToDropbox
            )

            archiveResult.fold(
                onSuccess = { verifyResult ->
                    _archiveUiState.value = ArchiveUiState.Loading("Archive verified 100%. Adjusting opening balances and pruning database...")
                    val pruneResult = activeRepo.executePrune(impactSummary)
                    pruneResult.fold(
                        onSuccess = { deletedCount ->
                            _archiveImpactSummary.value = null
                            loadLocalArchives()
                            _archiveUiState.value = ArchiveUiState.Success(
                                message = "Successfully archived and pruned $deletedCount transactions. Balances match 100%!",
                                verificationResult = verifyResult
                            )
                            onComplete(verifyResult)
                        },
                        onFailure = { pruneErr ->
                            _archiveUiState.value = ArchiveUiState.Error("Pruning failed: ${pruneErr.localizedMessage}. No transactions were deleted.")
                        }
                    )
                },
                onFailure = { archiveErr ->
                    _archiveUiState.value = ArchiveUiState.Error("Archive creation/verification failed: ${archiveErr.localizedMessage}. Aborted pruning.")
                }
            )
        }
    }

    fun previewImportArchiveFile(uri: Uri, password: String? = null) {
        viewModelScope.launch {
            _archiveUiState.value = ArchiveUiState.Loading("Reading and validating archive file...")
            val result = activeRepo.previewImportArchive(getApplication(), uri, password)
            result.fold(
                onSuccess = { preview ->
                    _importArchivePreview.value = preview
                    _archiveUiState.value = ArchiveUiState.Idle
                },
                onFailure = { err ->
                    _archiveUiState.value = ArchiveUiState.Error("Failed to open archive: ${err.localizedMessage}")
                }
            )
        }
    }

    fun clearImportPreview() {
        _importArchivePreview.value = null
    }

    fun executeImportArchiveFile(
        uri: Uri,
        password: String? = null,
        onSuccess: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            _archiveUiState.value = ArchiveUiState.Loading("Restoring archived transactions and reverting opening balances...")
            val result = activeRepo.executeImportArchive(getApplication(), uri, password)
            result.fold(
                onSuccess = { restoredCount ->
                    _importArchivePreview.value = null
                    loadLocalArchives()
                    _archiveUiState.value = ArchiveUiState.Success("Successfully restored $restoredCount archived transactions!")
                    onSuccess(restoredCount)
                },
                onFailure = { err ->
                    _archiveUiState.value = ArchiveUiState.Error("Failed to restore archive: ${err.localizedMessage}")
                }
            )
        }
    }

    // 7. Reset Everything from App (Factory Clean State)
    fun resetEverything(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Loading
            activeRepo.resetEverything()
            trashManager.clearAll()
            themePrefs.resetToDefaults()
            currencyPrefs.resetToDefaults()
            displayFormatPrefs.resetToDefaults()
            dashboardPrefs.resetToDefaults()
            tabPrefs.resetToDefaults()
            autofillPrefs.resetToDefaults()
            accountCalcPrefs.resetAll()
            transferFeePrefs.resetToDefaults()
            backupPrefs.resetToDefaults()
            _backupUiState.value = BackupUiState.Success("App completely reset to fresh factory state")
            onComplete()
        }
    }
}

sealed interface ArchiveUiState {
    data object Idle : ArchiveUiState
    data class Loading(val message: String) : ArchiveUiState
    data class Success(
        val message: String,
        val verificationResult: com.example.util.ArchiveVerificationResult? = null
    ) : ArchiveUiState
    data class Error(val message: String) : ArchiveUiState
}
