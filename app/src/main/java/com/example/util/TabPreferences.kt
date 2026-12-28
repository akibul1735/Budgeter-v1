package com.example.util

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tag
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.LanguageMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppTab(
    val id: String,
    val defaultTitleEn: String,
    val defaultTitleBn: String
) {
    MAIN("main", "Main", "মূল ড্যাশবোর্ড"),
    TRANSACTIONS("transactions", "Transactions", "লেনদেন"),
    CASH_FLOW("cash_flow", "Cash Flow", "নগদ প্রবাহ"),
    PAYMENT_SOURCE("payment_source", "Payment Source", "পেমেন্ট সোর্স"),
    BALANCE_SHEET("balance_sheet", "Balance Sheet", "ব্যালেন্স শীট"),
    BUDGET("budget", "Budget", "বাজেট"),
    SAVINGS_GOALS("savings_goals", "Savings Goals", "সঞ্চয় লক্ষ্য"),
    NET_EARNINGS("net_earnings", "Net Earnings", "নেট আয় ও রিপোর্ট"),
    LABELS("labels", "Labels", "লেবেল"),
    ITEMS_SUMMARY("items_summary", "Items Summary", "আইটেম সামারি"),
    REMINDERS("reminders", "Reminders", "রিমাইন্ডার ও বিল"),
    WISHLIST("wishlist", "Wishlist", "ইচ্ছেতালিকা");

    val icon: ImageVector
        get() = when (this) {
            MAIN -> Icons.Default.Dashboard
            TRANSACTIONS -> Icons.AutoMirrored.Filled.ReceiptLong
            CASH_FLOW -> Icons.AutoMirrored.Filled.TrendingUp
            PAYMENT_SOURCE -> Icons.Default.Payments
            BALANCE_SHEET -> Icons.Default.AccountBalance
            BUDGET -> Icons.Default.ShoppingBag
            SAVINGS_GOALS -> Icons.Default.Savings
            NET_EARNINGS -> Icons.Default.Assignment
            LABELS -> Icons.Default.Tag
            ITEMS_SUMMARY -> Icons.Default.Bookmark
            REMINDERS -> Icons.Default.Alarm
            WISHLIST -> Icons.Default.CardGiftcard
        }

    fun getTitle(languageMode: LanguageMode): String {
        return when (languageMode) {
            LanguageMode.ENGLISH -> defaultTitleEn
            LanguageMode.BANGLA -> defaultTitleBn
        }
    }
}

enum class TabPosition {
    TOP,
    BOTTOM
}

data class NavigationTabConfig(
    val position: TabPosition = TabPosition.BOTTOM,
    val allTabsOrder: List<AppTab> = AppTab.values().toList(),
    val enabledTabs: Set<AppTab> = AppTab.values().filter { it != AppTab.PAYMENT_SOURCE }.toSet()
) {
    val visibleTabs: List<AppTab>
        get() = allTabsOrder.filter { enabledTabs.contains(it) }.distinct()

    fun isTabEnabled(tab: AppTab): Boolean = enabledTabs.contains(tab)
}

class TabPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("budgeter_tab_prefs", Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<NavigationTabConfig> = _config.asStateFlow()

    private val _budgetMakerTabPosition = MutableStateFlow(loadBudgetMakerTabPosition())
    val budgetMakerTabPosition: StateFlow<TabPosition> = _budgetMakerTabPosition.asStateFlow()

    private val _showBudgetTier2Insights = MutableStateFlow(prefs.getBoolean(KEY_SHOW_BUDGET_TIER2_INSIGHTS, true))
    val showBudgetTier2Insights: StateFlow<Boolean> = _showBudgetTier2Insights.asStateFlow()

    private val _showBudgetTier3Suggestions = MutableStateFlow(prefs.getBoolean(KEY_SHOW_BUDGET_TIER3_SUGGESTIONS, true))
    val showBudgetTier3Suggestions: StateFlow<Boolean> = _showBudgetTier3Suggestions.asStateFlow()

    private fun loadBudgetMakerTabPosition(): TabPosition {
        val positionStr = prefs.getString(KEY_BUDGET_MAKER_TAB_POSITION, TabPosition.TOP.name) ?: TabPosition.TOP.name
        return try {
            TabPosition.valueOf(positionStr)
        } catch (_: Exception) {
            TabPosition.TOP
        }
    }

    fun setBudgetMakerTabPosition(position: TabPosition) {
        prefs.edit().putString(KEY_BUDGET_MAKER_TAB_POSITION, position.name).apply()
        _budgetMakerTabPosition.value = position
    }

    fun setShowBudgetTier2Insights(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_BUDGET_TIER2_INSIGHTS, show).apply()
        _showBudgetTier2Insights.value = show
    }

    fun setShowBudgetTier3Suggestions(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_BUDGET_TIER3_SUGGESTIONS, show).apply()
        _showBudgetTier3Suggestions.value = show
    }

    private fun loadConfig(): NavigationTabConfig {
        val positionStr = prefs.getString(KEY_POSITION, TabPosition.BOTTOM.name) ?: TabPosition.BOTTOM.name
        val position = try {
            TabPosition.valueOf(positionStr)
        } catch (_: Exception) {
            TabPosition.BOTTOM
        }

        val orderStr = prefs.getString(KEY_TABS_ORDER, null)
        val allTabsOrder = if (!orderStr.isNullOrBlank()) {
            val loaded = orderStr.split(",")
                .mapNotNull { name -> try { AppTab.valueOf(name.trim()) } catch (_: Exception) { null } }
                .distinct()
            val missing = AppTab.values().filter { !loaded.contains(it) }
            loaded + missing
        } else {
            AppTab.values().toList()
        }

        val enabledStr = prefs.getString(KEY_ENABLED_TABS, null)
        val enabledTabs = if (!enabledStr.isNullOrBlank()) {
            val loaded = enabledStr.split(",")
                .mapNotNull { name -> try { AppTab.valueOf(name.trim()) } catch (_: Exception) { null } }
                .toSet()
            if (loaded.isNotEmpty()) loaded else setOf(AppTab.MAIN)
        } else {
            AppTab.values().filter { it != AppTab.PAYMENT_SOURCE }.toSet()
        }

        return NavigationTabConfig(
            position = position,
            allTabsOrder = allTabsOrder,
            enabledTabs = enabledTabs
        )
    }

    fun updateConfig(newConfig: NavigationTabConfig) {
        // Enforce at least one tab enabled
        val safeEnabled = if (newConfig.enabledTabs.isEmpty()) setOf(AppTab.MAIN) else newConfig.enabledTabs
        val finalConfig = newConfig.copy(enabledTabs = safeEnabled)

        prefs.edit()
            .putString(KEY_POSITION, finalConfig.position.name)
            .putString(KEY_TABS_ORDER, finalConfig.allTabsOrder.joinToString(",") { it.name })
            .putString(KEY_ENABLED_TABS, finalConfig.enabledTabs.joinToString(",") { it.name })
            .apply()

        _config.value = finalConfig
    }

    fun setPosition(position: TabPosition) {
        updateConfig(_config.value.copy(position = position))
    }

    fun toggleTab(tab: AppTab, enabled: Boolean): Boolean {
        val current = _config.value
        val currentEnabled = current.enabledTabs.toMutableSet()
        if (enabled) {
            currentEnabled.add(tab)
        } else {
            if (currentEnabled.size <= 1 && currentEnabled.contains(tab)) {
                // Cannot disable the last remaining tab
                return false
            }
            currentEnabled.remove(tab)
        }
        updateConfig(current.copy(enabledTabs = currentEnabled))
        return true
    }

    fun reorderTab(fromIndex: Int, toIndex: Int) {
        val current = _config.value
        val list = current.allTabsOrder.toMutableList()
        if (fromIndex in list.indices && toIndex in list.indices && fromIndex != toIndex) {
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            updateConfig(current.copy(allTabsOrder = list))
        }
    }

    fun resetToDefaults() {
        val defaults = NavigationTabConfig(
            position = TabPosition.BOTTOM,
            allTabsOrder = AppTab.values().toList(),
            enabledTabs = AppTab.values().filter { it != AppTab.PAYMENT_SOURCE }.toSet()
        )
        updateConfig(defaults)
    }

    fun reload() {
        _config.value = loadConfig()
    }

    companion object {
        private const val KEY_POSITION = "tab_nav_position"
        private const val KEY_TABS_ORDER = "tab_nav_order"
        private const val KEY_ENABLED_TABS = "tab_nav_enabled"
        private const val KEY_BUDGET_MAKER_TAB_POSITION = "budget_maker_tab_position"
        private const val KEY_SHOW_BUDGET_TIER2_INSIGHTS = "budget_show_tier2_insights"
        private const val KEY_SHOW_BUDGET_TIER3_SUGGESTIONS = "budget_show_tier3_suggestions"

        @Volatile
        private var instance: TabPreferences? = null

        fun getInstance(context: Context): TabPreferences {
            return instance ?: synchronized(this) {
                instance ?: TabPreferences(context.applicationContext).also { instance = it }
            }
        }

        fun resetInstanceForTesting() {
            instance = null
        }
    }
}
