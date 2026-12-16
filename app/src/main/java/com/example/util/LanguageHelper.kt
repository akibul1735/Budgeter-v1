package com.example.util

import com.example.data.model.LanguageMode
import java.text.DecimalFormat

object LanguageHelper {

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    @Volatile
    var activeCurrencyConfig: CurrencyConfig = CurrencyConfig()
        private set

    @Volatile
    var activeAmountFormatConfig: AmountFormatConfig = AmountFormatConfig()
        private set

    fun updateCurrencyConfig(config: CurrencyConfig) {
        activeCurrencyConfig = config
    }

    fun updateAmountFormatConfig(config: AmountFormatConfig) {
        activeAmountFormatConfig = config
    }

    fun formatNumber(value: Double, mode: LanguageMode, includeDecimals: Boolean = true): String {
        val config = activeAmountFormatConfig
        return formatAmountNumber(
            value = value,
            mode = mode,
            groupingSeparator = config.effectiveGroupingSeparator,
            decimalSeparator = config.effectiveDecimalSeparator,
            groupingStyle = config.effectiveGroupingStyle,
            decimalPlaces = if (includeDecimals) 2 else 0
        )
    }

    fun formatAmountNumber(
        value: Double,
        mode: LanguageMode,
        groupingSeparator: String,
        decimalSeparator: String,
        groupingStyle: NumberGroupingStyle,
        decimalPlaces: Int
    ): String {
        val safeValue = if (value.isFinite()) value else 0.0
        val isNegative = safeValue < 0
        val absValue = Math.abs(safeValue)
        val pattern = if (decimalPlaces > 0) "%.${decimalPlaces}f" else "%.0f"
        val rawStr = String.format(java.util.Locale.US, pattern, absValue)
        val dotIdx = rawStr.indexOf('.')
        val intPart = if (dotIdx != -1) rawStr.substring(0, dotIdx) else rawStr
        val decPart = if (dotIdx != -1 && dotIdx < rawStr.length - 1) rawStr.substring(dotIdx + 1) else ""

        val groupedInt = when (groupingStyle) {
            NumberGroupingStyle.SOUTH_ASIAN -> formatSouthAsian(intPart, groupingSeparator)
            NumberGroupingStyle.STANDARD_3 -> formatStandard3(intPart, groupingSeparator)
            NumberGroupingStyle.MYRIAD_4 -> formatMyriad4(intPart, groupingSeparator)
            NumberGroupingStyle.NONE -> intPart
        }

        val combined = if (decPart.isNotEmpty() && decimalPlaces > 0) {
            "$groupedInt$decimalSeparator$decPart"
        } else {
            groupedInt
        }

        val sign = if (isNegative) "-" else ""
        val result = "$sign$combined"
        return if (mode == LanguageMode.BANGLA) toBanglaDigits(result) else result
    }

    private fun formatSouthAsian(intStr: String, separator: String): String {
        if (separator.isEmpty() || intStr.length <= 3) return intStr
        val last3 = intStr.substring(intStr.length - 3)
        val remaining = intStr.substring(0, intStr.length - 3)
        val sb = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            sb.append(remaining[i])
            count++
            if (count == 2 && i != 0) {
                sb.append(separator.reversed())
                count = 0
            }
        }
        val formattedRemaining = sb.reverse().toString()
        return "$formattedRemaining$separator$last3"
    }

    private fun formatStandard3(intStr: String, separator: String): String {
        if (separator.isEmpty() || intStr.length <= 3) return intStr
        val sb = StringBuilder()
        var count = 0
        for (i in intStr.length - 1 downTo 0) {
            sb.append(intStr[i])
            count++
            if (count == 3 && i != 0) {
                sb.append(separator.reversed())
                count = 0
            }
        }
        return sb.reverse().toString()
    }

    private fun formatMyriad4(intStr: String, separator: String): String {
        if (separator.isEmpty() || intStr.length <= 4) return intStr
        val sb = StringBuilder()
        var count = 0
        for (i in intStr.length - 1 downTo 0) {
            sb.append(intStr[i])
            count++
            if (count == 4 && i != 0) {
                sb.append(separator.reversed())
                count = 0
            }
        }
        return sb.reverse().toString()
    }

    fun formatCurrency(
        amount: Double,
        mode: LanguageMode,
        overrideSymbol: String? = null,
        overrideDisplayMode: CurrencyDisplayMode? = null,
        overrideCode: String? = null
    ): String {
        val config = activeCurrencyConfig
        val symbol = overrideSymbol ?: config.activeSymbol
        val code = overrideCode ?: config.activeCode
        val displayMode = overrideDisplayMode ?: config.displayMode

        val safeAmount = if (amount.isFinite()) amount else 0.0
        val formattedNum = formatNumber(Math.abs(safeAmount), mode)
        val isNegative = safeAmount < 0
        val sign = if (isNegative) "-" else ""

        val prefix = when (displayMode) {
            CurrencyDisplayMode.SYMBOL_ONLY -> symbol
            CurrencyDisplayMode.CODE_ONLY -> "$code "
            CurrencyDisplayMode.CODE_AND_SYMBOL -> "$code $symbol"
            CurrencyDisplayMode.NONE -> ""
        }
        return "$sign$prefix$formattedNum"
    }

    fun formatWithPrecision(
        amount: Double,
        mode: LanguageMode,
        decimalPrecision: DecimalPrecision = DecimalPrecision.TWO_DIGITS,
        showCurrency: Boolean = true,
        showCurrencySymbol: Boolean = true
    ): String {
        val decimalPlaces = when (decimalPrecision) {
            DecimalPrecision.OFF -> 0
            DecimalPrecision.ONE_DIGIT -> 1
            DecimalPrecision.TWO_DIGITS -> 2
        }
        val safeAmount = if (amount.isFinite()) amount else 0.0
        val formatConfig = activeAmountFormatConfig
        val formattedNum = formatAmountNumber(
            value = Math.abs(safeAmount),
            mode = mode,
            groupingSeparator = formatConfig.effectiveGroupingSeparator,
            decimalSeparator = formatConfig.effectiveDecimalSeparator,
            groupingStyle = formatConfig.effectiveGroupingStyle,
            decimalPlaces = decimalPlaces
        )
        val isNegative = safeAmount < 0
        val sign = if (isNegative) "-" else ""

        if (!showCurrency) {
            return "$sign$formattedNum"
        }

        val currConfig = activeCurrencyConfig
        val symbol = if (showCurrencySymbol) currConfig.activeSymbol else ""
        val code = if (currConfig.displayMode == CurrencyDisplayMode.CODE_ONLY || currConfig.displayMode == CurrencyDisplayMode.CODE_AND_SYMBOL) {
            "${currConfig.activeCode} "
        } else ""

        val prefix = if (showCurrencySymbol) {
            if (code.isNotEmpty()) "$code$symbol" else symbol
        } else {
            if (code.isNotEmpty()) "${code.trim()} " else ""
        }

        return "$sign$prefix$formattedNum"
    }

    /**
     * Splits or formats long account/category/label titles across up to 2 lines cleanly
     * if the text exceeds the threshold.
     */
    fun splitTwoLines(text: String, maxFirstLineChars: Int = 18): String {
        if (text.length <= maxFirstLineChars || !text.contains(" ")) return text
        val words = text.split(" ")
        val line1 = StringBuilder()
        val line2 = StringBuilder()
        var currentLen = 0

        for ((index, word) in words.withIndex()) {
            if (currentLen + word.length <= maxFirstLineChars || index == 0) {
                if (line1.isNotEmpty()) line1.append(" ")
                line1.append(word)
                currentLen += word.length + 1
            } else {
                if (line2.isNotEmpty()) line2.append(" ")
                line2.append(word)
            }
        }
        return if (line2.isEmpty()) line1.toString() else "${line1.toString()}\n${line2.toString()}"
    }

    fun toBanglaDigits(input: String): String {
        val sb = StringBuilder()
        for (c in input) {
            if (c in '0'..'9') {
                sb.append(bnDigits[c - '0'])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder()
        for (c in input) {
            val idx = bnDigits.indexOf(c)
            if (idx != -1) {
                sb.append(idx)
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    // Core String Resource Dictionary
    fun getString(key: String, mode: LanguageMode): String {
        val entry = stringMap[key] ?: return key
        return when (mode) {
            LanguageMode.ENGLISH -> entry.en
            LanguageMode.BANGLA -> entry.bn
        }
    }

    fun getLocalizedName(nameEn: String, nameBn: String, mode: LanguageMode): String {
        return when (mode) {
            LanguageMode.ENGLISH -> nameEn
            LanguageMode.BANGLA -> nameBn.ifEmpty { nameEn }
        }
    }

    data class Trans(val en: String, val bn: String)

    private val stringMap = mapOf(
        "app_name" to Trans("Budgeter", "বাজেটার"),
        "double_entry_bookkeeping" to Trans("Double-Entry Bookkeeping", "দ্বৈত দাখিলা হিসাব"),
        "dashboard" to Trans("Dashboard", "ড্যাশবোর্ড"),
        "wishlist" to Trans("Wishlist", "উইশলিস্ট"),
        "wishlist_items" to Trans("Wishlist Items", "উইশলিস্ট আইটেমসমূহ"),
        "add_to_wishlist" to Trans("Add to Wishlist", "উইশলিস্টে যোগ করুন"),
        "edit_wishlist_item" to Trans("Edit Wishlist Item", "উইশলিস্ট সম্পাদনা"),
        "item_name" to Trans("Item Name", "আইটেমের নাম"),
        "estimated_cost" to Trans("Estimated Cost", "আনুমানিক মূল্য"),
        "planned_timeline" to Trans("Planning Timeline", "পরিকল্পনার সময়কাল"),
        "next_month" to Trans("Next Month", "পরবর্তী মাস"),
        "specific_month" to Trans("Specific Month", "নির্দিষ্ট মাস"),
        "save_up_goal" to Trans("Save Up (Savings Goal)", "সঞ্চয় লক্ষ্য হিসেবে জমা"),
        "someday_maybe" to Trans("Someday / Unscheduled", "ভবিষ্যতে / অনির্ধারিত"),
        "priority" to Trans("Priority", "অগ্রাধিকার"),
        "priority_high" to Trans("High Priority", "উচ্চ অগ্রাধিকার"),
        "priority_medium" to Trans("Medium Priority", "মাঝারি অগ্রাধিকার"),
        "priority_low" to Trans("Low / Someday", "সাধারণ / কম অগ্রাধিকার"),
        "add_to_budget" to Trans("Add to Budget", "বাজেটে যুক্ত করুন"),
        "add_to_month_budget" to Trans("Include in Month Budget", "মাসিক বাজেটে যুক্ত করুন"),
        "added_to_budget" to Trans("Added to Budget", "বাজেটে যুক্ত"),
        "convert_to_goal" to Trans("Convert to Savings Goal", "সঞ্চয় লক্ষ্যে রূপান্তর"),
        "mark_purchased" to Trans("Mark Purchased", "ক্রয় সম্পন্ন"),
        "record_purchase" to Trans("Record Purchase", "ক্রয় রেকর্ড করুন"),
        "wishlist_reminder" to Trans("Wishlist items planned for this month", "এই মাসে কেনার পরিকল্পনার উইশলিস্ট"),
        "no_wishlist_items" to Trans("No items in wishlist yet. Tap + to add items you plan to buy!", "উইশলিস্টে কোনো আইটেম নেই। কিনতে চান এমন আইটেম যুক্ত করতে + চাপুন!"),
        "wishlist_total_value" to Trans("Total Wishlist", "মোট উইশলিস্ট"),
        "planned_next_month_val" to Trans("Next Month", "পরবর্তী মাস"),
        "in_goals_val" to Trans("In Savings Goals", "সঞ্চয় লক্ষ্যে"),
        "product_link" to Trans("Product Link / Store URL", "পণ্যের লিংক / URL"),
        "accounts" to Trans("Accounts", "হিসাবসমূহ"),
        "categories" to Trans("Categories", "ক্যাটাগরি"),
        "ledger" to Trans("Ledger", "খতিয়ান"),
        "reports" to Trans("Reports", "প্রতিবেদন"),
        "net_worth" to Trans("Net Worth", "মোট সম্পদ"),
        "total_assets" to Trans("Total Assets", "মোট পরিসম্পদ"),
        "total_liabilities" to Trans("Total Liabilities", "মোট দায়"),
        "income" to Trans("Income", "আয়"),
        "expense" to Trans("Expense", "ব্যয়"),
        "transfer" to Trans("Transfer", "স্থানান্তর"),
        "expenses" to Trans("Expenses", "ব্যয়সমূহ"),
        "incomes" to Trans("Incomes", "আয়সমূহ"),
        "assets" to Trans("Assets", "সম্পদ"),
        "liabilities" to Trans("Liabilities", "দায় ও ঋণ"),
        "equity" to Trans("Equity", "মূলধন / ইকুইটি"),
        "sub_accounts" to Trans("Sub-Accounts", "উপ-হিসাবসমূহ"),
        "sub_categories" to Trans("Sub-Categories", "উপ-ক্যাটাগরি"),
        "add_transaction" to Trans("Add Transaction", "লেনদেন যোগ করুন"),
        "edit_transaction" to Trans("Edit Transaction", "লেনদেন সম্পাদনা"),
        "add_account" to Trans("Add Account", "হিসাব যোগ করুন"),
        "add_category" to Trans("Add Category", "ক্যাটাগরি যোগ করুন"),
        "add_sub_account" to Trans("Add Sub-Account", "উপ-হিসাব যোগ করুন"),
        "add_sub_category" to Trans("Add Sub-Category", "উপ-ক্যাটাগরি যোগ করুন"),
        "debit_account" to Trans("Debit Account (Inflow/Asset)", "ডেবিট হিসাব (বৃদ্ধি/সম্পদ)"),
        "credit_account" to Trans("Credit Account (Outflow/Payment)", "ক্রেডিট হিসাব (হ্রাস/পরিশোধ)"),
        "source_account" to Trans("From Account (Source)", "উৎস হিসাব (হতে)"),
        "destination_account" to Trans("To Account (Destination)", "গন্তব্য হিসাব (এ)"),
        "amount" to Trans("Amount", "পরিমাণ"),
        "date" to Trans("Date", "তারিখ"),
        "notes" to Trans("Notes / Memo", "নোট / বিবরণ"),
        "payee_payer" to Trans("Payee / Payer", "প্রাপক / প্রদানকারী"),
        "calculator" to Trans("Calculator", "ক্যালকুলেটর"),
        "quick_calc" to Trans("Quick Calculator", "দ্রুত ক্যালকুলেটর"),
        "done" to Trans("Done", "সম্পন্ন"),
        "cancel" to Trans("Cancel", "বাতিল"),
        "save" to Trans("Save", "সংরক্ষণ"),
        "delete" to Trans("Delete", "মুছুন"),
        "edit" to Trans("Edit", "সম্পাদনা"),
        "filter" to Trans("Filter", "ফিল্টার"),
        "search" to Trans("Search", "অনুসন্ধান"),
        "recent_transactions" to Trans("Recent Transactions", "সাম্প্রতিক লেনদেন"),
        "all_transactions" to Trans("All Transactions", "সকল লেনদেন"),
        "trial_balance" to Trans("Trial Balance", "রেওয়ামিল (Trial Balance)"),
        "balance_sheet" to Trans("Balance Sheet", "উদ্বৃত্ত পত্র (Balance Sheet)"),
        "income_statement" to Trans("Income & Expense Statement", "আয়-ব্যয় বিবরণী"),
        "debit" to Trans("Debit (Dr)", "ডেবিট (Dr)"),
        "credit" to Trans("Credit (Cr)", "ক্রেডিট (Cr)"),
        "balance" to Trans("Balance", "জের / ব্যালেন্স"),
        "balanced_ledger" to Trans("Double-Entry Balanced", "দ্বৈত দাখিলা সমন্বিত"),
        "unbalanced" to Trans("Unbalanced", "অসমন্বিত"),
        "today" to Trans("Today", "আজ"),
        "yesterday" to Trans("Yesterday", "গতকাল"),
        "this_month" to Trans("This Month", "চলতি মাস"),
        "all_time" to Trans("All Time", "সর্বকাল"),
        "select_category" to Trans("Select Category", "ক্যাটাগরি নির্বাচন করুন"),
        "select_account" to Trans("Select Account", "হিসাব নির্বাচন করুন"),
        "select_sub_category" to Trans("Select Sub-Category", "উপ-ক্যাটাগরি নির্বাচন"),
        "parent_account" to Trans("Parent Account", "মূল হিসাব"),
        "parent_category" to Trans("Parent Category", "মূল ক্যাটাগরি"),
        "name_en" to Trans("Name (English)", "নাম (ইংরেজি)"),
        "name_bn" to Trans("Name (Bangla)", "নাম (বাংলা)"),
        "initial_balance" to Trans("Opening Balance", "প্রারম্ভিক ব্যালেন্স"),
        "budget_limit" to Trans("Monthly Budget Limit", "মাসিক বাজেট সীমা"),
        "cashflow" to Trans("Cash Flow", "নগদ প্রবাহ"),
        "financial_summary" to Trans("Financial Summary", "আর্থিক সারসংক্ষেপ"),
        "no_transactions" to Trans("No transactions recorded yet.", "এখনো কোনো লেনদেন যুক্ত করা হয়নি।"),
        "no_accounts" to Trans("No accounts found.", "কোনো হিসাব পাওয়া যায়নি।"),
        "no_categories" to Trans("No categories found.", "কোনো ক্যাটাগরি পাওয়া যায়নি।"),
        "transactions" to Trans("Transactions", "লেনদেনসমূহ"),
        "main" to Trans("Main", "প্রধান"),
        "settings" to Trans("Settings", "সেটিংস"),
        "savings_goals" to Trans("Savings Goals", "সঞ্চয় লক্ষ্য"),
        "savings_goal" to Trans("Savings Goal", "সঞ্চয় লক্ষ্য"),
        "add_goal" to Trans("Add Goal", "লক্ষ্য যোগ"),
        "add_savings_goal" to Trans("Add Goal", "লক্ষ্য যোগ"),
        "dialog_add_goal_title" to Trans("Add Goal", "নতুন লক্ষ্য যুক্ত করুন"),
        "edit_savings_goal" to Trans("Edit Goal", "লক্ষ্য সম্পাদনা"),
        "target_amount" to Trans("Target Amount", "লক্ষ্যমাত্রা"),
        "saved_amount" to Trans("Saved Amount", "সঞ্চিত পরিমাণ"),
        "remaining_amount" to Trans("Remaining", "অবশিষ্ট"),
        "target_date" to Trans("Target Date", "অর্জনের তারিখ"),
        "goal_progress" to Trans("Goal Progress", "লক্ষ্যের অগ্রগতি"),
        "linked_accounts" to Trans("Linked Accounts", "সংযুক্ত হিসাবসমূহ"),
        "allocated_from" to Trans("Allocated From", "বরাদ্দকৃত হিসাব"),
        "free_balance" to Trans("Available Balance", "ব্যবহারযোগ্য স্থিতি"),
        "allocated_balance" to Trans("Allocated to Goals", "লক্ষ্যে বরাদ্দকৃত"),
        "goal_deficit_alert" to Trans("Deficit / Shortfall", "ঘাটতি / ঘাটতি সতর্কতা"),
        "quick_allocate" to Trans("Allocate Funds", "অর্থ বরাদ্দ করুন"),
        "rebalance_funds" to Trans("Rebalance", "পুনর্বণ্টন"),
        "budget" to Trans("Budget", "বাজেট"),
        "budget_maker" to Trans("Budget Maker", "বাজেট মেকার"),
        "categories_and_budget" to Trans("Categories & Budget", "ক্যাটাগরি ও বাজেট"),
        "timeline" to Trans("Timeline", "টাইমলাইন"),
        "over" to Trans("over", "অতিরিক্ত"),
        "left_from" to Trans("left from", "অবশিষ্ট"),
        "frequency_weekly" to Trans("Weekly", "সাপ্তাহিক"),
        "frequency_bi_weekly" to Trans("Bi-weekly", "দ্বি-সাপ্তাহিক"),
        "frequency_monthly" to Trans("Monthly", "মাসিক"),
        "frequency_quarterly" to Trans("Quarterly", "ত্রৈমাসিক"),
        "frequency_yearly" to Trans("Yearly", "বাৎসরিক"),
        "prev_month" to Trans("Prev Month", "গত মাস"),
        "frequent" to Trans("Frequent", "প্রচলিত"),
        "average_3m" to Trans("3-Mo Avg", "৩ মাসের গড়"),
        "split" to Trans("Split", "বিভাজন"),
        "status" to Trans("Status", "অবস্থা"),
        "none" to Trans("None", "কোনটি নয়"),
        "label" to Trans("Label", "লেবেল"),
        "schedule" to Trans("Schedule", "সময়সূচি"),
        "cleared" to Trans("Cleared", "সম্পন্ন"),
        "void" to Trans("Void", "বাতিল"),
        "uncleared" to Trans("Uncleared", "অসম্পন্ন"),
        "reconciled" to Trans("Reconciled", "মিলকরণ"),
        "quick_add_consecutive" to Trans("Keep form open (+1)", "পরপর যুক্ত করুন (+১)"),
        "select_category_dialog" to Trans("Select Category", "ক্যাটাগরি নির্বাচন"),
        "select_account_dialog" to Trans("Select Account", "হিসাব নির্বাচন"),
        "export_csv" to Trans("Export CSV", "CSV এক্সপোর্ট"),
        "filter_transactions" to Trans("Filter Transactions", "লেনদেন ফিল্টার"),
        "all" to Trans("All", "সকল"),
        "autofill_settings" to Trans("Autofill Settings", "অটোফিল সেটিংস"),
        "autofill_desc" to Trans("Choose which fields auto-populate when selecting past transaction suggestions", "পূর্ববর্তী এন্ট্রির সাজেশন নির্বাচন করলে যা যা স্বয়ংক্রিয় পূরণ হবে"),
        "autofill_category" to Trans("Autofill Category & Sub-Category", "ক্যাটাগরি ও সাব-ক্যাটাগরি অটোফিল"),
        "autofill_account" to Trans("Autofill Account", "একাউন্ট / হিসাব অটোফিল"),
        "autofill_amount" to Trans("Autofill Amount", "টাকার পরিমাণ অটোফিল"),
        "autofill_notes" to Trans("Autofill Notes", "নোটস অটোফিল"),
        "autofill_labels" to Trans("Autofill Label / Tag", "লেবেল বা ট্যাগ অটোফিল"),
        "attachment" to Trans("Attachment", "সংযুক্তি"),
        "add_attachment" to Trans("Add Attachment", "সংযুক্তি যোগ করুন"),
        "remove_attachment" to Trans("Remove Attachment", "সংযুক্তি মুছুন"),
        "add_new_category" to Trans("+ Add Category", "+ নতুন ক্যাটাগরি"),
        "add_new_account" to Trans("+ Add Account", "+ নতুন একাউন্ট"),
        "add_new_label" to Trans("Add New Label", "নতুন লেবেল যুক্ত করুন"),
        "suggestions" to Trans("Suggestions", "পরামর্শসমূহ"),
        "language" to Trans("Language", "ভাষা"),
        "english" to Trans("English", "ইংরেজি"),
        "bangla" to Trans("বাংলা", "বাংলা"),
        "bilingual" to Trans("Bilingual (Both)", "উভয় ভাষা (Bilingual)"),
        "rm_manager" to Trans("RM Manager", "আরএম ম্যানেজার"),
        "rm_accounts" to Trans("RM Accounts", "আরএম অ্যাকাউন্টসমূহ"),
        "rm_others" to Trans("RM Others", "অন্যান্য আরএম (লেবেল)"),
        "rm_settings" to Trans("RM Settings", "আরএম সেটিংস"),
        "rm_filter_settings" to Trans("RM Filter Settings", "আরএম ফিল্টার সেটিংস"),
        "rm_include_keyword" to Trans("Account Filter Keyword", "অ্যাকাউন্ট ফিল্টার কিওয়ার্ড"),
        "rm_include_keyword_desc" to Trans("Accounts matching this keyword are tracked as RM Accounts (Default: RM)", "যেসব অ্যাকাউন্টের নামে এই লেখা থাকবে তা আরএম অ্যাকাউন্ট হিসেবে গণ্য হবে (ডিফল্ট: RM)"),
        "rm_exclude_keyword" to Trans("Exclude Account Keyword", "বাদ দেওয়ার কিওয়ার্ড"),
        "rm_exclude_keyword_desc" to Trans("Accounts matching this keyword (e.g. RM Others) are excluded and separated by labels (Sakib, etc.)", "এই কিওয়ার্ড যুক্ত অ্যাকাউন্ট (যেমন RM Others) মূল তালিকা থেকে বাদ পড়ে লেবেল অনুযায়ী (যেমন সাকিব) আলাদা কার্ড হবে"),
        "resting_money" to Trans("Resting Money", "রেস্টিং মানি"),
        "total_resting_liability" to Trans("Total Outstanding Liability", "মোট বকেয়া রেস্টিং দায়"),
        "total_borrowed_received" to Trans("Total Received / Liability", "মোট গৃহীত / দায়"),
        "total_repaid_settled" to Trans("Total Repaid / Settled", "মোট পরিশোধিত"),
        "repayment_progress" to Trans("Repayment Progress", "পরিশোধের অগ্রগতি"),
        "repay_liability" to Trans("Repay", "পরিশোধ"),
        "record_repayment" to Trans("+ Repay Liability", "+ টাকা পরিশোধ"),
        "record_borrowing" to Trans("+ Add Liability", "+ দেনা গ্রহণ"),
        "share_statement" to Trans("Share Statement", "বিবরণী পাঠান"),
        "statement_copied" to Trans("Statement copied to clipboard!", "বিবরণী ক্লিপবোর্ডে কপি হয়েছে!"),
        "pending_repayment" to Trans("Pending Due", "বকেয়া রয়েছে"),
        "partially_repaid" to Trans("Partially Repaid", "আংশিক পরিশোধ"),
        "fully_settled" to Trans("Fully Settled", "সম্পূর্ণ পরিশোধিত"),
        "sort_highest_due" to Trans("Highest Due First", "সর্বোচ্চ বকেয়া আগে"),
        "sort_lowest_due" to Trans("Lowest Due First", "সর্বনিম্ন বকেয়া আগে"),
        "sort_most_repaid" to Trans("Most Repaid", "সর্বোচ্চ পরিশোধ"),
        "sort_name_az" to Trans("Name (A to Z)", "নাম অনুযায়ী"),
        "sort_recent_activity" to Trans("Recent Activity", "সাম্প্রতিক কার্যক্রম"),
        "all_entities" to Trans("All", "সকল"),
        "rm_accounts_tab" to Trans("RM Accounts", "আরএম একাউন্ট"),
        "rm_others_tab" to Trans("RM Others (Labels)", "লেবেল / অন্যান্য"),
        "no_rm_found" to Trans("No Resting Money records found", "কোনো রেস্টিং মানি রেকর্ড পাওয়া যায়নি"),
        "khatian_view" to Trans("Khatian (Ledger)", "খতিয়ান (জের)"),
        "timeline_view" to Trans("Timeline", "টাইমলাইন"),
        "date_col" to Trans("Date", "তারিখ"),
        "particulars_col" to Trans("Particulars", "বিবরণ"),
        "debit_col" to Trans("Debit (Dr)", "ডেবিট (দেনা)"),
        "credit_col" to Trans("Credit (Cr)", "ক্রেডিট (পরিশোধ)"),
        "balance_col" to Trans("Balance (Jer)", "জের (ব্যালেন্স)"),
        "reconcile_account" to Trans("Reconcile Account", "অ্যাকাউন্ট মিলকরণ"),
        "reconcile_success" to Trans("Reconciled successfully", "সফলভাবে মিলকরণ করা হয়েছে"),
        "mark_as_reconciled" to Trans("Mark Reconciled", "মিলকরণ করুন"),
        "mark_as_unreconciled" to Trans("Unmark Reconciled", "মিলকরণ বাতিল"),
        "initial_balance_carried" to Trans("Initial Balance (Opening)", "প্রারম্ভিক জের (Opening)"),
        "total_jer" to Trans("Net Balance (Jer)", "মোট জের (Balance)"),
        "repay_in_transfer_mode" to Trans("Transfer to Repay", "ট্রান্সফার করে পরিশোধ"),
        "net_earnings" to Trans("Net Earnings", "নেট আয় ও লাভ"),
        "labels" to Trans("Labels", "লেবেলসমূহ"),
        "items_summary" to Trans("Items Summary", "আইটেম সামারি"),
        "reminders" to Trans("Reminders", "রিমাইন্ডার ও বিল"),
        "tab_customization" to Trans("Navigation Tabs", "ট্যাব কাস্টমাইজেশন"),
        "tab_position" to Trans("Tab Position", "ট্যাব অবস্থান"),
        "tab_position_top" to Trans("Top Bar", "উপরে"),
        "tab_position_bottom" to Trans("Bottom Bar", "নিচে"),
        "account_calculation" to Trans("Account Calculation", "অ্যাকাউন্ট হিসাব গণনা"),
        "include_in_calculation" to Trans("Include in Calculation", "হিসাবে অন্তর্ভুক্ত করুন"),
        "exclude_from_calculation" to Trans("Exclude from Calculation", "হিসাব থেকে বাদ দিন"),
        "exclude_zero_balance" to Trans("Exclude with 0 balance", "০ ব্যালেন্স বাদ দিন"),
        "inactive_only" to Trans("Inactive only", "শুধুমাত্র নিষ্ক্রিয়"),
        "active_only" to Trans("Active only", "শুধুমাত্র সক্রিয়"),
        "clear_filters" to Trans("Clear Filters", "ফিল্টার রিসেট"),
        "all_status" to Trans("All Accounts", "সকল অ্যাকাউন্ট"),
        "included" to Trans("Included", "যুক্ত"),
        "excluded" to Trans("Excluded", "বাদ"),
        "adjust_calculation" to Trans("Adjust Amount", "অ্যামাউন্ট অ্যাডজাস্ট"),
        "effective_amount" to Trans("Effective Amount", "কার্যকর অ্যামাউন্ট"),
        "actual_balance" to Trans("Original Balance", "মূল ব্যালেন্স"),
        "adjustment_amount" to Trans("Adjustment", "অ্যাডজাস্টমেন্ট"),
        "calculated_net_worth" to Trans("Calculated Net Worth", "কার্যকর মোট হিসাব (Net Worth)"),
        "actual_net_worth" to Trans("Original Net Worth", "মূল মোট হিসাব"),
        "calculated_assets" to Trans("Calculated Assets", "কার্যকর সম্পদ"),
        "calculated_liabilities" to Trans("Calculated Liabilities", "কার্যকর দায়"),
        "calc_adjust_note" to Trans("Adjusted amount only applies to calculation; original account balance will not change.", "অ্যাডজাস্টকৃত অ্যামাউন্ট শুধু মোট হিসাবের জন্য প্রযোজ্য হবে; মূল অ্যাকাউন্ট ব্যালেন্স পরিবর্তন হবে না।"),
        "reset_calculation" to Trans("Reset All", "সব রিসেট"),
        "target_calc_balance" to Trans("Target Calculation Amount", "কাঙ্ক্ষিত কার্যকর পরিমাণ"),
        "quick_adjust" to Trans("Quick Adjustment", "দ্রুত অ্যাডজাস্ট"),
        "calculation_adjusted" to Trans("Adjusted for Calc", "হিসাবে অ্যাডজাস্টকৃত"),
        "expendable" to Trans("Expendable", "ব্যয়যোগ্য অর্থ"),
        "expected_expendable" to Trans("Expected Expendable", "প্রত্যাশিত ব্যয়যোগ্য অর্থ"),
        "budget_adjustment" to Trans("Budget Adjustment", "বাজেট সমন্বয়"),
        "previous_budget" to Trans("Previous Budget", "পূর্ববর্তী বাজেট"),
        "adjusted_budget" to Trans("Adjusted Budget", "সমন্বয়কৃত বাজেট"),
        "adjustment_history" to Trans("Adjustment History", "সমন্বয় ইতিহাস"),
        "remaining_expenses" to Trans("Remaining Expenses", "অবশিষ্ট ব্যয়"),
        "additional_cost" to Trans("Additional / Over Budget", "অতিরিক্ত খরচ"),
        "potential_income" to Trans("Potential Income", "সম্ভাব্য আয়"),
        "liabilities_change" to Trans("Liabilities Change", "দায় পরিবর্তন"),
        "increase" to Trans("Increase", "বৃদ্ধি"),
        "decrease" to Trans("Decrease", "হ্রাস"),
        "reset_to_previous" to Trans("Reset", "রিসেট"),
        "expendable_breakdown" to Trans("Expendable Breakdown", "ব্যয়যোগ্য অর্থের বিশ্লেষণ"),
        "financial_overview" to Trans("Financial Overview", "আর্থিক পর্যালোচনা"),
        "current_assets" to Trans("Current Assets", "বর্তমান সম্পদ"),
        "committed_expenses" to Trans("Committed Expenses", "নির্ধারিত ব্যয়"),
        "adjust_budget" to Trans("Adjust Budget", "বাজেট সমন্বয় করুন"),
        "daily_summary" to Trans("Daily Summary", "দৈনিক সারসংক্ষেপ"),
        "budget_summary" to Trans("Budget Summary", "বাজেট সারসংক্ষেপ"),
        "favorite_accounts" to Trans("Favorite Accounts", "পছন্দের হিসাবসমূহ"),
        "calendar_view" to Trans("Calendar View", "ক্যালেন্ডার ভিউ"),
        "calendar_summary" to Trans("Calendar Summary", "ক্যালেন্ডার সারসংক্ষেপ"),
        "customize_cards" to Trans("Customize Dashboard", "ড্যাশবোর্ড কাস্টমাইজ"),
        "customize_cards_subtitle" to Trans("Toggle cards visibility and change order", "কার্ড চালু/বন্ধ করুন ও ক্রম সাজান"),
        "daily_summary_settings" to Trans("Daily Summary Settings", "দৈনিক সারসংক্ষেপ সেটিংস"),
        "budget_chart_settings" to Trans("Budget Chart Settings", "বাজেট চার্ট সেটিংস"),
        "calendar_settings" to Trans("Calendar Settings", "ক্যালেন্ডার সেটিংস"),
        "display_mode" to Trans("Display Mode", "প্রদর্শন মোড"),
        "time_period" to Trans("Time Period", "সময়কাল"),
        "show_values_on_bars" to Trans("Show Values on Bars", "বারের উপর মান প্রদর্শন"),
        "show_period_averages" to Trans("Show Period Averages", "গড় পরিমাণ প্রদর্শন"),
        "chart_type" to Trans("Chart Type", "চার্টের ধরন"),
        "categories_filter" to Trans("Categories Filter", "ক্যাটাগরি ফিল্টার"),
        "show_slice_percentages" to Trans("Show Percentages on Chart", "চার্টে শতকরা হার দেখান"),
        "show_today_pace" to Trans("Show Today Pace Marker", "আজকের দিন নির্দেশক দেখান"),
        "display_style" to Trans("Display Style", "প্রদর্শনের ধরণ"),
        "show_income_badges" to Trans("Show Income", "আয় প্রদর্শন করুন"),
        "show_expense_badges" to Trans("Show Expense", "ব্যয় প্রদর্শন করুন"),
        "select_favorite_accounts" to Trans("Favorite Account Card Settings", "পছন্দের অ্যাকাউন্ট কার্ড সেটিংস"),
        "favorite_accounts_settings" to Trans("Favorite Account Card Settings", "পছন্দের অ্যাকাউন্ট কার্ড সেটিংস"),
        "favorite_account_card_settings" to Trans("Favorite Account Card Settings", "পছন্দের অ্যাকাউন্ট কার্ড সেটিংস"),
        "selected" to Trans("Selected", "নির্বাচিত"),
        "search_accounts" to Trans("Search accounts...", "হিসাব অনুসন্ধান..."),
        "select_all" to Trans("Select All", "সব নির্বাচন"),
        "clear_all" to Trans("Clear All", "সব মুছুন"),
        "select_accounts" to Trans("Select Accounts", "হিসাব নির্বাচন করুন"),
        "no_favorite_accounts" to Trans("No favorite accounts selected yet", "কোনো পছন্দের হিসাব নির্বাচিত নেই"),
        "manually_added" to Trans("Manually Added", "ম্যানুয়ালি যুক্ত"),
        "manually_added_desc" to Trans("Accounts you select yourself to display on the card.", "যেসব অ্যাকাউন্ট আপনি নিজে নির্বাচন করবেন।"),
        "auto_added" to Trans("Auto Added", "স্বয়ংক্রিয় যুক্ত"),
        "auto_added_desc" to Trans("Automatically selected accounts based on recent activity and non-zero balance.", "সাম্প্রতিক লেনদেন ও অবশিষ্ট ব্যালেন্সের ভিত্তিতে স্বয়ংক্রিয়ভাবে নির্বাচিত হিসাব।"),
        "auto_added_recent" to Trans("Auto Added (Recent Activity)", "স্বয়ংক্রিয় (সাম্প্রতিক লেনদেন)"),
        "auto_add_rules_title" to Trans("Auto Add Rules", "স্বয়ংক্রিয় যুক্ত করার নিয়মাবলী"),
        "auto_add_rule_activity" to Trans("Automatically added when an account has recent activity.", "সাম্প্রতিক লেনদেন সম্পন্ন হলে অ্যাকাউন্ট স্বয়ংক্রিয়ভাবে যুক্ত হয়।"),
        "auto_add_rule_balance" to Trans("Kept in the card while it has a non-zero balance (positive or negative).", "ব্যালেন্স ০ না হওয়া পর্যন্ত (ধনাত্মক বা ঋণাত্মক) কার্ডে প্রদর্শিত থাকে।"),
        "auto_add_rule_zero" to Trans("Automatically removed when its balance becomes 0.", "ব্যালেন্স ০ হলে স্বয়ংক্রিয়ভাবে কার্ড থেকে বাদ দেওয়া হয়।"),
        "auto_add_rule_excluded" to Trans("Accounts excluded from Accounts tab or calculated as 0 balance are never shown.", "হিসাব ট্যাব থেকে বাদ দেওয়া বা কার্যকর ব্যালেন্স ০ থাকা অ্যাকাউন্ট প্রদর্শিত হবে না।"),
        "auto_add_rule_independent" to Trans("Manual selection remains completely independent from the auto-added list.", "ম্যানুয়াল নির্বাচন সম্পূর্ণ স্বাধীনভাবে কাজ করে।"),
        "no_auto_accounts_hint" to Trans("No accounts are automatically added right now. Accounts with recent activity and a non-zero balance will appear here automatically.", "বর্তমানে কোনো স্বয়ংক্রিয় হিসাব যুক্ত নেই। সাম্প্রতিক লেনদেন ও ব্যালেন্স থাকলে স্বয়ংক্রিয়ভাবে এখানে যুক্ত হবে।"),
        "add_to_manual" to Trans("Add to Manual", "ম্যানুয়ালে যোগ করুন"),
        "added_to_manual" to Trans("Added to Manual", "ম্যানুয়ালে যুক্ত"),
        "manual_favorite" to Trans("Manual Favorite", "ম্যানুয়াল পছন্দ"),
        "drag_to_reorder" to Trans("Drag & Reorder", "টেনে সাজান"),
        "drag_reorder_hint" to Trans("Drag ☰ or use ▲/▼ to order accounts", "টেনে অথবা ▲/▼ চেপে ক্রমানুসারে সাজান"),
        "sort_alphabetically" to Trans("Sort A-Z", "বর্ণানুক্রমে"),
        "browse_select" to Trans("Select Accounts", "হিসাব নির্বাচন"),
        "move_up" to Trans("Move Up", "উপরে নিন"),
        "move_down" to Trans("Move Down", "নিচে নিন"),
        "remove" to Trans("Remove", "বাদ দিন"),
        "no_manual_favorites_hint" to Trans("No favorite accounts selected yet. Tap 'Select Accounts' to choose.", "কোনো পছন্দের হিসাব নির্বাচিত নেই। 'হিসাব নির্বাচন' চেপে যোগ করুন।"),
        "reset_defaults" to Trans("Reset to Defaults", "পূর্বাবস্থায় ফেরান"),
        "apply" to Trans("Apply", "প্রয়োগ করুন"),
        "payment_source" to Trans("Payment Source", "পেমেন্ট সোর্স"),
        "payment_sources" to Trans("Payment Source", "পেমেন্ট সোর্স"),
        "payment_source_analysis" to Trans("Payment Source", "পেমেন্ট সোর্স"),
        "payment_source_subtitle" to Trans("Account-based fund requirement & transfer insights", "অ্যাকাউন্টভিত্তিক তহবিল প্রয়োজনীয়তা ও স্থানান্তর বিশ্লেষণ"),
        "budgeted_amount" to Trans("Budgeted Amount", "বাজেটকৃত পরিমাণ"),
        "remaining_amount" to Trans("Remaining Amount", "অবশিষ্ট পরিমাণ"),
        "calculation_basis" to Trans("Calculation Basis", "গণনার ভিত্তি"),
        "budget_amount_basis" to Trans("Budget Amount", "পূর্ণ বাজেট ভিত্তিক"),
        "remaining_amount_basis" to Trans("Remaining Amount", "অবশিষ্ট বাজেট ভিত্তিক"),
        "required_amount" to Trans("Required Amount", "প্রয়োজনীয় অর্থ"),
        "available_amount" to Trans("Available Amount", "উপলব্ধ অর্থ"),
        "shortfall" to Trans("Shortfall", "ঘাটতি"),
        "surplus" to Trans("Surplus", "উদ্বৃত্ত"),
        "fund_allocation_insight" to Trans("Fund Allocation Insight", "তহবিল বণ্টন ও স্থানান্তর পরামর্শ"),
        "fund_allocation_subtitle" to Trans("Smart transfer suggestions to cover account shortages", "অ্যাকাউন্টের ঘাটতি মেটাতে স্মার্ট স্থানান্তর পরামর্শ"),
        "execute_transfer" to Trans("Execute Transfer", "স্থানান্তর করুন"),
        "move_funds" to Trans("Move Funds", "তহবিল স্থানান্তর"),
        "monthly_fund_summary" to Trans("Monthly Fund Summary", "মাসিক তহবিল সারসংক্ষেপ"),
        "accounts_need_funding" to Trans("Accounts Need Funding", "তহবিল প্রয়োজন এমন হিসাব"),
        "accounts_with_surplus" to Trans("Accounts with Surplus", "উদ্বৃত্ত হিসাব"),
        "all_funded" to Trans("All Accounts Fully Funded", "সকল হিসাবে পর্যাপ্ত তহবিল আছে"),
        "expand_breakdown" to Trans("View Itemized Breakdown", "বিস্তারিত বিবরণ দেখুন"),
        "hide_breakdown" to Trans("Hide Breakdown", "বিবরণ লুকান"),
        "itemized_expenses" to Trans("Assigned Expenses", "নির্ধারিত ব্যয়সমূহ"),
        "itemized_incomes" to Trans("Expected Incomes", "প্রত্যাশিত আয়সমূহ"),
        "current_balance" to Trans("Current Balance", "বর্তমান ব্যালেন্স"),
        "filter_all" to Trans("All", "সকল"),
        "filter_shortfall" to Trans("Shortfall Only", "শুধু ঘাটতি"),
        "filter_surplus" to Trans("Surplus Only", "শুধু উদ্বৃত্ত"),
        "filter_balanced" to Trans("Balanced", "ভারসাম্যপূর্ণ"),
        "no_accounts_match" to Trans("No accounts match the selected filter", "ফিল্টারের সাথে কোনো হিসাব মেলেনি"),
        "transfer_money" to Trans("Transfer Money", "টাকা স্থানান্তর"),
        "move" to Trans("Move", "স্থানান্তর"),
        "revert_expense_hint" to Trans("Revert / Decrease Expense (Refund)", "খরচ হ্রাস / রিভার্ট (রিফান্ড)"),
        "revert_income_hint" to Trans("Revert / Decrease Income (Deduction)", "আয় হ্রাস / রিভার্ট (কর্তন)"),
        "normal_expense_hint" to Trans("Normal Expense (−)", "স্বাভাবিক খরচ (−)"),
        "normal_income_hint" to Trans("Normal Income (+)", "স্বাভাবিক আয় (+)"),
        "by_account" to Trans("By Account", "হিসাব ভিত্তিক"),
        "by_category_split" to Trans("By Category & Splits", "ক্যাটাগরি ও বরাদ্দ"),
        "assign_category" to Trans("Assign / Split", "বরাদ্দ ও বিভাজন"),
        "assign_to_account" to Trans("+ Assign to Account", "+ এই হিসাবে বরাদ্দ"),
        "split_expense_across_accounts" to Trans("Split Budget Across Accounts", "একাধিক হিসাবে বাজেট বণ্টন"),
        "allocated_accounts" to Trans("Assigned Accounts", "বরাদ্দকৃত হিসাব"),
        "unallocated" to Trans("Unallocated", "অবরাদ্দকৃত"),
        "multi_account_split" to Trans("Split Across Accounts", "একাধিক হিসাবে বিভক্ত"),
        "save_allocations" to Trans("Save Allocations", "বরাদ্দ সংরক্ষণ করুন"),
        "add_account_split" to Trans("+ Add Account", "+ হিসাব যোগ করুন"),
        "total_category_budget" to Trans("Total Category Budget", "ক্যাটাগরির মোট বাজেট"),
        "edit_allocation" to Trans("Edit Allocation", "বরাদ্দ পরিবর্তন"),
        "allocation_summary" to Trans("Allocation Summary", "বরাদ্দ সারসংক্ষেপ"),
        "no_categories_match" to Trans("No categories found", "কোনো ক্যাটাগরি পাওয়া যায়নি"),
        "search_categories" to Trans("Search categories...", "ক্যাটাগরি অনুসন্ধান..."),
        "fill_remaining" to Trans("Fill Remaining", "অবশিষ্ট পূরণ"),
        "clear" to Trans("Clear", "মুছুন"),
        "spent" to Trans("Spent", "ব্যয়"),
        "spent_amount" to Trans("Spent Amount", "ব্যয়কৃত পরিমাণ"),
        "remaining" to Trans("Remaining", "অবশিষ্ট"),
        "bm_dashboard" to Trans("BM Dashboard", "বিএম ড্যাশবোর্ড"),
        "frequently_budgeted" to Trans("Frequently Budgeted", "প্রায়শই বাজেটকৃত"),
        "frequently_expensed" to Trans("Frequently Expensed", "প্রায়শই ব্যয়কৃত"),
        "frequent_transactions" to Trans("Frequent Transactions", "ঘন ঘন লেনদেন"),
        "budgeted_only" to Trans("Budgeted Only", "শুধুমাত্র বাজেটকৃত"),
        "expensed_only" to Trans("Expensed Only", "শুধুমাত্র ব্যয়কৃত"),
        "unbudgeted" to Trans("Unbudgeted", "বাজেটবিহীন"),
        "sort_default" to Trans("Default Order", "ডিফল্ট ক্রম"),
        "sort_budget_desc" to Trans("Budget (High → Low)", "বাজেট (বেশি → কম)"),
        "sort_budget_asc" to Trans("Budget (Low → High)", "বাজেট (কম → বেশি)"),
        "sort_actual_desc" to Trans("Actual Spent (High → Low)", "প্রকৃত ব্যয় (বেশি → কম)"),
        "sort_frequency" to Trans("Frequency (Most Used)", "ব্যবহারের হার (সর্বাধিক)"),
        "sort_name" to Trans("Alphabetical (A → Z)", "বর্ণানুক্রমিক (A → Z)"),
        "filter" to Trans("Filter", "ফিল্টার"),
        "sort" to Trans("Sort", "সাজান"),
        "chart_donut" to Trans("Donut Chart", "ডোনাট চার্ট"),
        "chart_pie" to Trans("Pie Chart", "পাই চার্ট"),
        "chart_bar" to Trans("Vertical Bar", "উল্লম্ব বার"),
        "chart_horizontal_bar" to Trans("Horizontal Bar", "অনুভূমিক বার"),
        "chart_stacked_bar" to Trans("Stacked Bar", "স্ট্যাকড বার"),
        "chart_line" to Trans("Line Chart", "লাইন চার্ট"),
        "chart_area" to Trans("Area Chart", "এরিয়া চার্ট"),
        "chart_stepped" to Trans("Stepped Chart", "স্টেপড চার্ট"),
        "chart_spline" to Trans("Smooth Curve", "স্মুথ কার্ভ"),
        "chart_budget_vs_actual" to Trans("Budget vs Actual", "বাজেট বনাম ব্যয়"),
        "chart_candlestick" to Trans("High-Low Range", "উচ্চ-নিম্ন রেঞ্জ"),
        "chart_group_dimension" to Trans("Dimension / Grouping", "গ্রুপিং মাত্রা"),
        "dimension_overall" to Trans("Overall Flow", "সামগ্রিক প্রবাহ"),
        "dimension_group" to Trans("By Category Group", "ক্যাটাগরি গ্রুপ অনুযায়ী"),
        "dimension_category" to Trans("By Category", "ক্যাটাগরি অনুযায়ী"),
        "dimension_account" to Trans("By Account", "হিসাব অনুযায়ী"),
        "show_values" to Trans("Values on Bars", "বারের মান"),
        "account_distribution" to Trans("Account Distribution", "হিসাবের বণ্টন"),
        "assets_vs_liabilities" to Trans("Assets & Liabilities", "সম্পদ ও দায়"),
        "cash_flow" to Trans("Cash Flow", "নগদ প্রবাহ"),
        "cash_inflow" to Trans("Cash Inflow", "নগদ আগমন"),
        "cash_outflow" to Trans("Cash Outflow", "নগদ নির্গমন"),
        "net_cash_flow" to Trans("Net Cash Flow", "নিট নগদ প্রবাহ"),
        "opening_balance" to Trans("Opening Balance", "প্রারম্ভিক জের"),
        "closing_balance" to Trans("Closing Balance", "সমাপনী জের"),
        "operating_flow" to Trans("Operating Flow", "পরিচালন প্রবাহ"),
        "financing_flow" to Trans("Financing / RM Flow", "অর্থায়ন ও আরএম প্রবাহ"),
        "liquidity_trajectory" to Trans("Liquidity Trajectory", "নগদ তহবিলের গতিপথ"),
        "cash_runway" to Trans("Cash Runway", "নগদ রানওয়ে"),
        "daily_burn_rate" to Trans("Daily Burn Rate", "দৈনিক গড় ব্যয় হার"),
        "liquid_accounts" to Trans("Liquid Accounts", "নগদ ও ব্যাংক হিসাব"),
        "inflow_vs_outflow" to Trans("Inflow vs Outflow", "আগমন বনাম নির্গমন"),
        "cash_flow_statement" to Trans("Cash Flow Statement", "নগদ প্রবাহ বিবরণী"),
        "wishlist" to Trans("Wishlist", "ইচ্ছেতালিকা"),
        "add_wishlist_item" to Trans("Add Wishlist Item", "ইচ্ছেতালিকায় যোগ করুন"),
        "edit_wishlist_item" to Trans("Edit Wishlist Item", "ইচ্ছেতালিকা সম্পাদনা"),
        "wishlist_empty" to Trans("No wishlist items yet", "কোনো ইচ্ছেতালিকা আইটেম নেই"),
        "wishlist_empty_hint" to Trans("Plan future purchases, next month wishes, or link them to savings goals.", "ভবিষ্যতের কেনাকাটা, আগামী মাসের ইচ্ছা পরিকল্পনা করুন বা সঞ্চয় লক্ষ্যের সাথে যুক্ত করুন।"),
        "wishlist_summary" to Trans("Wishlist Summary", "ইচ্ছেতালিকা সারসংক্ষেপ"),
        "target_next_month" to Trans("Next Month Budget", "আগামী মাসের বাজেট"),
        "target_specific_month" to Trans("Specific Month", "নির্দিষ্ট মাস"),
        "target_savings_goal" to Trans("Savings Goal", "সঞ্চয় লক্ষ্য"),
        "target_someday" to Trans("Someday / Idea", "ভবিষ্যতে কোনো এক সময়"),
        "priority_high" to Trans("High Priority", "উচ্চ অগ্রাধিকার"),
        "priority_medium" to Trans("Medium Priority", "মাঝারি অগ্রাধিকার"),
        "priority_low" to Trans("Low Priority", "স্বাভাবিক / কম অগ্রাধিকার"),
        "mark_purchased" to Trans("Mark as Purchased", "ক্রয় সম্পন্ন চিহ্নিত করুন"),
        "mark_unpurchased" to Trans("Mark as Pending", "অসম্পন্ন চিহ্নিত করুন"),
        "record_as_expense" to Trans("Record as Expense", "ব্যয় হিসেবে লিপিবদ্ধ করুন"),
        "convert_to_goal" to Trans("Convert to Savings Goal", "সঞ্চয় লক্ষ্যে রূপান্তর"),
        "add_to_next_month_budget" to Trans("Add to Next Month Budget", "আগামী মাসের বাজেটে যোগ করুন"),
        "added_to_budget" to Trans("Added to Budget", "বাজেটে অন্তর্ভুক্ত"),
        "estimated_price" to Trans("Estimated Price", "আনুমানিক মূল্য"),
        "item_name" to Trans("Item / Wish Name", "আইটেম / ইচ্ছার নাম"),
        "wishlist_tab_active" to Trans("Active", "সক্রিয়"),
        "wishlist_tab_next_month" to Trans("Next Month", "আগামী মাস"),
        "wishlist_tab_planned" to Trans("Planned", "পরিকল্পিত"),
        "wishlist_tab_goals" to Trans("Goals", "লক্ষ্য"),
        "wishlist_tab_purchased" to Trans("Purchased", "ক্রয়কৃত"),
        "wishlist_tab_all" to Trans("All", "সকল"),
        "convert_goal_dialog_title" to Trans("Convert to Savings Goal", "সঞ্চয় লক্ষ্যে রূপান্তর"),
        "convert_goal_dialog_msg" to Trans("Create a savings goal from this wishlist item?", "এই আইটেমটি থেকে একটি নতুন সঞ্চয় লক্ষ্য তৈরি করবেন?"),
        "buy" to Trans("Buy", "কিনুন"),
        "goal" to Trans("Goal", "লক্ষ্য"),
        "confirm_purchase" to Trans("Confirm Purchase", "ক্রয় নিশ্চিতকরণ"),
        "buy_confirmation_msg" to Trans("Open transaction form to record purchase? The item will only be marked as purchased once the transaction is saved.", "ক্রয় রেকর্ড করতে লেনদেন ফর্ম খুলবেন? লেনদেনটি সংরক্ষিত হলে তবেই আইটেমটি ক্রয় হিসেবে চিহ্নিত হবে।"),
        "proceed_to_buy" to Trans("Proceed to Buy", "ক্রয় করতে এগিয়ে যান"),
        "mark_as_purchased_confirm" to Trans("Mark as Purchased?", "ক্রয় সম্পন্ন হিসেবে চিহ্নিত করবেন?"),
        "mark_as_pending_confirm" to Trans("Move back to active wishlist?", "পুনরায় সক্রিয় তালিকায় ফিরিয়ে আনবেন?"),
        "add_budget_confirm_title" to Trans("Add to Monthly Budget", "মাসিক বাজেটে যোগ করুন"),
        "add_budget_confirm_msg" to Trans("Add this amount to your monthly budget limit for the selected category?", "নির্বাচিত ক্যাটাগরির জন্য এই পরিমাণ অর্থ মাসিক বাজেটে যোগ করবেন?"),
        "savings_goal_popup_title" to Trans("Create Savings Goal", "সঞ্চয় লক্ষ্য তৈরি করুন"),
        "savings_goal_name" to Trans("Goal Name", "লক্ষ্যের নাম"),
        "savings_target_amount" to Trans("Target Amount", "লক্ষ্যমাত্রা"),
        "savings_target_timeline" to Trans("Target Timeline", "অর্জনের সময়কাল"),
        "delete_wishlist_confirm" to Trans("Are you sure you want to delete this wishlist item?", "আপনি কি নিশ্চিতভাবে এই উইশলিস্ট আইটেমটি মুছে ফেলতে চান?"),
        "one_month" to Trans("1 Month", "১ মাস"),
        "three_months" to Trans("3 Months", "৩ মাস"),
        "six_months" to Trans("6 Months", "৬ মাস"),
        "one_year" to Trans("1 Year", "১ বছর")
    )
}
