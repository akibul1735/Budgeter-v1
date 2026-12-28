package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LanguageMode
import com.example.ui.components.filter.FilterState
import com.example.ui.components.filter.specs.RmManagerFilterSpec
import com.example.ui.theme.SolidPrimary
import com.example.util.LanguageHelper
import com.example.util.RmManagerHelper.RmFilterCategory
import com.example.util.RmManagerHelper.RmPeriodFilter
import com.example.util.RmManagerHelper.RmSortOption
import com.example.util.RmManagerHelper.RmSourceFilter
import com.example.util.RmManagerHelper.RmStatusFilter
import com.example.util.RmManagerHelper.RmTermFilter

/**
 * Bottom "Sort & filter" sheet for RM Manager matching AccountsSortFilterSheet style:
 *  - Sort: 4 chips (Due / Most repaid / Recent / Name). Tapping Due or Name flips direction.
 *  - Show: All / Pending / Settled segmented pill bar + "Hide 0 balance" switch.
 *  - Footer: More filters + Clear filters.
 * Changes apply immediately; the sheet stays open until dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RmSortFilterSheet(
    sortOption: RmSortOption,
    statusFilter: RmStatusFilter,
    periodFilter: RmPeriodFilter = RmPeriodFilter.ALL_TIME,
    termFilter: RmTermFilter = RmTermFilter.ALL,
    shortLongEnabled: Boolean = true,
    hideZeroBalance: Boolean,
    hasActiveFilters: Boolean,
    languageMode: LanguageMode,
    onSortChange: (RmSortOption) -> Unit,
    onStatusChange: (RmStatusFilter) -> Unit,
    onPeriodChange: (RmPeriodFilter) -> Unit = {},
    onTermChange: (RmTermFilter) -> Unit = {},
    onShortLongEnabledChange: (Boolean) -> Unit = {},
    onHideZeroChange: (Boolean) -> Unit,
    onMoreFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = languageMode == LanguageMode.BANGLA
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .testTag("rm_sort_filter_sheet")
        ) {
            Text(
                text = if (isBn) "সাজানো ও ফিল্টার" else "Sort & filter",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // ---------- Sort ----------
            RmSheetSectionLabel(if (isBn) "সাজান" else "Sort by")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RmSortChip(
                    selected = sortOption == RmSortOption.HIGHEST_DUE ||
                        sortOption == RmSortOption.LOWEST_DUE,
                    label = (if (isBn) "বকেয়া" else "Due") + when (sortOption) {
                        RmSortOption.HIGHEST_DUE -> " ↓"
                        RmSortOption.LOWEST_DUE -> " ↑"
                        else -> ""
                    },
                    tag = "rm_sort_chip_due",
                    onClick = {
                        onSortChange(
                            if (sortOption == RmSortOption.HIGHEST_DUE)
                                RmSortOption.LOWEST_DUE
                            else RmSortOption.HIGHEST_DUE
                        )
                    }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.MOST_REPAID,
                    label = if (isBn) "পরিশোধিত ↓" else "Repaid ↓",
                    tag = "rm_sort_chip_repaid",
                    onClick = { onSortChange(RmSortOption.MOST_REPAID) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.RECENT_ACTIVITY,
                    label = if (isBn) "সাম্প্রতিক" else "Recent",
                    tag = "rm_sort_chip_recent",
                    onClick = { onSortChange(RmSortOption.RECENT_ACTIVITY) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.NAME_AZ ||
                        sortOption == RmSortOption.NAME_ZA,
                    label = (if (isBn) "নাম" else "Name") + when (sortOption) {
                        RmSortOption.NAME_AZ -> " A–Z"
                        RmSortOption.NAME_ZA -> " Z–A"
                        else -> ""
                    },
                    tag = "rm_sort_chip_name",
                    onClick = {
                        onSortChange(
                            if (sortOption == RmSortOption.NAME_AZ)
                                RmSortOption.NAME_ZA
                            else RmSortOption.NAME_AZ
                        )
                    }
                )
            }

            // ---------- Show ----------
            RmSheetSectionLabel(if (isBn) "দেখান" else "Show")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                RmStatusSegment(
                    modifier = Modifier.weight(0.85f),
                    selected = statusFilter == RmStatusFilter.ALL,
                    label = if (isBn) "সব" else "All",
                    tag = "rm_status_all",
                    onClick = { onStatusChange(RmStatusFilter.ALL) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1f),
                    selected = statusFilter == RmStatusFilter.PENDING,
                    label = if (isBn) "বকেয়া" else "Due",
                    tag = "rm_status_pending",
                    onClick = { onStatusChange(RmStatusFilter.PENDING) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1.25f),
                    selected = statusFilter == RmStatusFilter.RECEIVABLE,
                    label = if (isBn) "পাওনা" else "Receivable",
                    tag = "rm_status_receivable",
                    onClick = { onStatusChange(RmStatusFilter.RECEIVABLE) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1.05f),
                    selected = statusFilter == RmStatusFilter.SETTLED,
                    label = if (isBn) "পরিশোধ" else "Settled",
                    tag = "rm_status_settled",
                    onClick = { onStatusChange(RmStatusFilter.SETTLED) }
                )
            }

            // ---------- Period ----------
            RmSheetSectionLabel(if (isBn) "সময়কাল" else "Period")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.ALL_TIME,
                    label = if (isBn) "সব সময়" else "All Time",
                    tag = "rm_period_all_time",
                    onClick = { onPeriodChange(RmPeriodFilter.ALL_TIME) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.THIS_MONTH,
                    label = if (isBn) "এই মাস" else "This Month",
                    tag = "rm_period_this_month",
                    onClick = { onPeriodChange(RmPeriodFilter.THIS_MONTH) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.PREVIOUS_MONTH,
                    label = if (isBn) "গত মাস" else "Prev Month",
                    tag = "rm_period_previous_month",
                    onClick = { onPeriodChange(RmPeriodFilter.PREVIOUS_MONTH) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.LAST_3_MONTHS,
                    label = if (isBn) "গত ৩ মাস" else "Last 3 Months",
                    tag = "rm_period_last_3_months",
                    onClick = { onPeriodChange(RmPeriodFilter.LAST_3_MONTHS) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.THIS_YEAR,
                    label = if (isBn) "এই বছর" else "This Year",
                    tag = "rm_period_this_year",
                    onClick = { onPeriodChange(RmPeriodFilter.THIS_YEAR) }
                )
            }

            if (shortLongEnabled) {
                // ---------- Term (Short / Long) ----------
                RmSheetSectionLabel(if (isBn) "মেয়াদ (স্বল্প / দীর্ঘ)" else "Period Term")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.ALL,
                        label = if (isBn) "সব" else "All",
                        tag = "rm_term_all",
                        onClick = { onTermChange(RmTermFilter.ALL) }
                    )
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.SHORT,
                        label = if (isBn) "স্বল্প (Short)" else "Short",
                        tag = "rm_term_short",
                        onClick = { onTermChange(RmTermFilter.SHORT) }
                    )
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.LONG,
                        label = if (isBn) "দীর্ঘ (Long)" else "Long",
                        tag = "rm_term_long",
                        onClick = { onTermChange(RmTermFilter.LONG) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("rm_filter_short_long_toggle"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "স্বল্প/দীর্ঘ মেয়াদ সিস্টেম" else "Short / Long Period Split",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = shortLongEnabled,
                    onCheckedChange = onShortLongEnabledChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = SolidPrimary)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("rm_filter_hide_zero"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageHelper.getString("exclude_zero_balance", languageMode),
                    modifier = Modifier.weight(1f),
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = hideZeroBalance,
                    onCheckedChange = onHideZeroChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = SolidPrimary)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // ---------- Footer ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onMoreFilters,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rm_more_filters_btn"),
                    border = BorderStroke(1.dp, SolidPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = SolidPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isBn) "আরও ফিল্টার" else "More filters",
                        fontWeight = FontWeight.SemiBold,
                        color = SolidPrimary
                    )
                }

                TextButton(
                    onClick = onClearFilters,
                    enabled = hasActiveFilters,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("rm_filter_clear_all")
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = LanguageHelper.getString("clear_filters", languageMode),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * "More filters" bottom sheet for RM Manager matching AccountsMoreFilterSheet style.
 * Supports Source scope, Repayment status, Additional qualifiers, Sort order, and Hide 0 balance.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RmMoreFilterSheet(
    filterState: FilterState,
    languageMode: LanguageMode,
    shortLongEnabled: Boolean = true,
    resultCountProvider: (FilterState) -> Int,
    onApply: (FilterState) -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = languageMode == LanguageMode.BANGLA
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftState by remember { mutableStateOf(filterState) }

    val sourceFilter = RmManagerFilterSpec.getSourceFilter(draftState)
    val statusFilter = RmManagerFilterSpec.getStatusFilter(draftState)
    val periodFilter = RmManagerFilterSpec.getPeriodFilter(draftState)
    val termFilter = RmManagerFilterSpec.getTermFilter(draftState)
    val categoryFilter = RmManagerFilterSpec.getCategory(draftState)
    val sortOption = RmManagerFilterSpec.getSort(draftState)
    val hideZeroBalance = RmManagerFilterSpec.getHideZero(draftState)
    val resultCount = remember(draftState) { resultCountProvider(draftState) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .testTag("rm_more_filter_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "সকল ফিল্টার ও সাজানো" else "All filters & sort",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (draftState.isNotEmpty()) {
                    TextButton(
                        onClick = { draftState = emptyMap() },
                        modifier = Modifier.testTag("rm_more_filter_reset_btn")
                    ) {
                        Text(
                            text = if (isBn) "রিসেট" else "Reset",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // ---------- 1. Source Scope ----------
            RmSheetSectionLabel(if (isBn) "উৎসের পরিধি" else "Source scope")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RmStatusSegment(
                    modifier = Modifier.weight(1f),
                    selected = sourceFilter == RmSourceFilter.ALL,
                    label = if (isBn) "সব" else "All",
                    tag = "rm_source_all",
                    onClick = { draftState = RmManagerFilterSpec.withSourceFilter(draftState, RmSourceFilter.ALL) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1f),
                    selected = sourceFilter == RmSourceFilter.RM_ACCOUNTS,
                    label = if (isBn) "অ্যাকাউন্ট" else "Accounts",
                    tag = "rm_source_accounts",
                    onClick = { draftState = RmManagerFilterSpec.withSourceFilter(draftState, RmSourceFilter.RM_ACCOUNTS) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1f),
                    selected = sourceFilter == RmSourceFilter.RM_OTHERS,
                    label = if (isBn) "অন্যান্য" else "Others",
                    tag = "rm_source_others",
                    onClick = { draftState = RmManagerFilterSpec.withSourceFilter(draftState, RmSourceFilter.RM_OTHERS) }
                )
            }

            // ---------- 2. Repayment Status ----------
            RmSheetSectionLabel(if (isBn) "পরিশোধের অবস্থা" else "Repayment status")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                RmStatusSegment(
                    modifier = Modifier.weight(0.85f),
                    selected = statusFilter == RmStatusFilter.ALL,
                    label = if (isBn) "সব" else "All",
                    tag = "rm_more_status_all",
                    onClick = { draftState = RmManagerFilterSpec.withStatusFilter(draftState, RmStatusFilter.ALL) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1f),
                    selected = statusFilter == RmStatusFilter.PENDING,
                    label = if (isBn) "বকেয়া" else "Due",
                    tag = "rm_more_status_pending",
                    onClick = { draftState = RmManagerFilterSpec.withStatusFilter(draftState, RmStatusFilter.PENDING) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1.25f),
                    selected = statusFilter == RmStatusFilter.RECEIVABLE,
                    label = if (isBn) "পাওনা" else "Receivable",
                    tag = "rm_more_status_receivable",
                    onClick = { draftState = RmManagerFilterSpec.withStatusFilter(draftState, RmStatusFilter.RECEIVABLE) }
                )
                RmStatusSegment(
                    modifier = Modifier.weight(1.05f),
                    selected = statusFilter == RmStatusFilter.SETTLED,
                    label = if (isBn) "পরিশোধ" else "Settled",
                    tag = "rm_more_status_settled",
                    onClick = { draftState = RmManagerFilterSpec.withStatusFilter(draftState, RmStatusFilter.SETTLED) }
                )
            }

            // ---------- 2.5. Period ----------
            RmSheetSectionLabel(if (isBn) "সময়কাল" else "Period")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.ALL_TIME,
                    label = if (isBn) "সব সময়" else "All Time",
                    tag = "rm_more_period_all_time",
                    onClick = { draftState = RmManagerFilterSpec.withPeriodFilter(draftState, RmPeriodFilter.ALL_TIME) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.THIS_MONTH,
                    label = if (isBn) "এই মাস" else "This Month",
                    tag = "rm_more_period_this_month",
                    onClick = { draftState = RmManagerFilterSpec.withPeriodFilter(draftState, RmPeriodFilter.THIS_MONTH) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.PREVIOUS_MONTH,
                    label = if (isBn) "গত মাস" else "Previous Month",
                    tag = "rm_more_period_previous_month",
                    onClick = { draftState = RmManagerFilterSpec.withPeriodFilter(draftState, RmPeriodFilter.PREVIOUS_MONTH) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.LAST_3_MONTHS,
                    label = if (isBn) "গত ৩ মাস" else "Last 3 Months",
                    tag = "rm_more_period_last_3_months",
                    onClick = { draftState = RmManagerFilterSpec.withPeriodFilter(draftState, RmPeriodFilter.LAST_3_MONTHS) }
                )
                RmSortChip(
                    selected = periodFilter == RmPeriodFilter.THIS_YEAR,
                    label = if (isBn) "এই বছর" else "This Year",
                    tag = "rm_more_period_this_year",
                    onClick = { draftState = RmManagerFilterSpec.withPeriodFilter(draftState, RmPeriodFilter.THIS_YEAR) }
                )
            }

            if (shortLongEnabled) {
                // ---------- 2.7. Term (Short / Long) ----------
                RmSheetSectionLabel(if (isBn) "মেয়াদ (স্বল্প / দীর্ঘ)" else "Period term")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.ALL,
                        label = if (isBn) "সব" else "All",
                        tag = "rm_more_term_all",
                        onClick = { draftState = RmManagerFilterSpec.withTermFilter(draftState, RmTermFilter.ALL) }
                    )
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.SHORT,
                        label = if (isBn) "স্বল্প (Short)" else "Short",
                        tag = "rm_more_term_short",
                        onClick = { draftState = RmManagerFilterSpec.withTermFilter(draftState, RmTermFilter.SHORT) }
                    )
                    RmStatusSegment(
                        modifier = Modifier.weight(1f),
                        selected = termFilter == RmTermFilter.LONG,
                        label = if (isBn) "দীর্ঘ (Long)" else "Long",
                        tag = "rm_more_term_long",
                        onClick = { draftState = RmManagerFilterSpec.withTermFilter(draftState, RmTermFilter.LONG) }
                    )
                }
            }

            // ---------- 3. Additional Qualifiers ----------
            RmSheetSectionLabel(if (isBn) "অতিরিক্ত শর্তাবলী" else "Additional qualifiers")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RmSortChip(
                    selected = categoryFilter == RmFilterCategory.ALL,
                    label = if (isBn) "কোনটিই নয়" else "None",
                    tag = "rm_cat_all",
                    onClick = { draftState = RmManagerFilterSpec.withCategory(draftState, RmFilterCategory.ALL) }
                )
                RmSortChip(
                    selected = categoryFilter == RmFilterCategory.UNRECONCILED,
                    label = if (isBn) "আমিলকৃত" else "Unreconciled",
                    tag = "rm_cat_unreconciled",
                    onClick = { draftState = RmManagerFilterSpec.withCategory(draftState, RmFilterCategory.UNRECONCILED) }
                )
                RmSortChip(
                    selected = categoryFilter == RmFilterCategory.RECONCILED,
                    label = if (isBn) "মিলকৃত" else "Reconciled",
                    tag = "rm_cat_reconciled",
                    onClick = { draftState = RmManagerFilterSpec.withCategory(draftState, RmFilterCategory.RECONCILED) }
                )
                RmSortChip(
                    selected = categoryFilter == RmFilterCategory.HIGH_LIABILITY,
                    label = if (isBn) "বড় দেনা (> ৳১০k)" else "High due (> ৳10k)",
                    tag = "rm_cat_high_liability",
                    onClick = { draftState = RmManagerFilterSpec.withCategory(draftState, RmFilterCategory.HIGH_LIABILITY) }
                )
                RmSortChip(
                    selected = categoryFilter == RmFilterCategory.RECENT_WEEK,
                    label = if (isBn) "গত ৭ দিন" else "Last 7 days",
                    tag = "rm_cat_recent_week",
                    onClick = { draftState = RmManagerFilterSpec.withCategory(draftState, RmFilterCategory.RECENT_WEEK) }
                )
            }

            // ---------- 4. Sort By ----------
            RmSheetSectionLabel(if (isBn) "সাজান" else "Sort by")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RmSortChip(
                    selected = sortOption == RmSortOption.HIGHEST_DUE,
                    label = if (isBn) "সর্বোচ্চ বকেয়া আগে" else "Highest due first",
                    tag = "rm_more_sort_highest",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.HIGHEST_DUE) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.LOWEST_DUE,
                    label = if (isBn) "সর্বনিম্ন বকেয়া আগে" else "Lowest due first",
                    tag = "rm_more_sort_lowest",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.LOWEST_DUE) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.MOST_REPAID,
                    label = if (isBn) "সর্বাধিক পরিশোধিত" else "Most repaid first",
                    tag = "rm_more_sort_repaid",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.MOST_REPAID) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.RECENT_ACTIVITY,
                    label = if (isBn) "সাম্প্রতিক কার্যক্রম" else "Recent activity",
                    tag = "rm_more_sort_recent",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.RECENT_ACTIVITY) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.NAME_AZ,
                    label = if (isBn) "নাম: A → Z" else "Name: A → Z",
                    tag = "rm_more_sort_az",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.NAME_AZ) }
                )
                RmSortChip(
                    selected = sortOption == RmSortOption.NAME_ZA,
                    label = if (isBn) "নাম: Z → A" else "Name: Z → A",
                    tag = "rm_more_sort_za",
                    onClick = { draftState = RmManagerFilterSpec.withSort(draftState, RmSortOption.NAME_ZA) }
                )
            }

            // ---------- 5. Zero Balance Switch ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("rm_more_filter_hide_zero"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageHelper.getString("exclude_zero_balance", languageMode),
                    modifier = Modifier.weight(1f),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = hideZeroBalance,
                    onCheckedChange = { checked ->
                        draftState = RmManagerFilterSpec.withHideZero(draftState, checked)
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // ---------- 6. Footer Buttons ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = LanguageHelper.getString("cancel", languageMode),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Button(
                    onClick = { onApply(draftState) },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("rm_more_filter_apply_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = if (isBn) "প্রয়োগ করুন ($resultCount)" else "Apply ($resultCount)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun RmSheetSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RmSortChip(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 14.sp) },
        modifier = Modifier
            .height(40.dp)
            .testTag(tag),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SolidPrimary,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun RmStatusSegment(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            )
        }
    }
}
