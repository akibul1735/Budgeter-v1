package com.example.ui.screens.settings

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.model.LanguageMode
import com.example.ui.components.AppTabHeader
import com.example.util.CrashLogEntry
import com.example.util.CrashLogger

@Composable
fun CrashLogsSettingsPage(
    languageMode: LanguageMode,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isBangla = languageMode == LanguageMode.BANGLA

    val logCount by CrashLogger.logCount.collectAsStateWithLifecycle()
    var logs by remember { mutableStateOf(CrashLogger.getLogs(context)) }
    val expandedStates = remember { mutableStateMapOf<String, Boolean>() }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(logCount) {
        logs = CrashLogger.getLogs(context)
        if (logs.isNotEmpty() && expandedStates.isEmpty()) {
            expandedStates[logs.first().id] = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("crash_logs_page")
    ) {
        AppTabHeader(
            title = if (isBangla) "ক্র্যাশ ও এরর লগ" else "Crash & Error Logs",
            tabIcon = Icons.Default.BugReport,
            onBack = onBack,
            autoHideOnScroll = false
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Diagnostic Summary Card
            item(key = "crash_summary_card") {
                val hasLogs = logs.isNotEmpty()
                val statusColor = if (hasLogs) MaterialTheme.colorScheme.error else Color(0xFF22C55E)
                val containerBg = if (hasLogs) {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = containerBg,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = statusColor.copy(alpha = 0.14f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (hasLogs) Icons.Default.Warning else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasLogs) {
                                        if (isBangla) "${logs.size}টি ক্র্যাশ লগ সংরক্ষিত" else "${logs.size} Crash Log(s) Recorded"
                                    } else {
                                        if (isBangla) "কোনো ক্র্যাশ পাওয়া যায়নি" else "No Crashes Recorded"
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isBangla)
                                        "যেকোনো ফোর্স-ক্লোজ এরর স্বয়ংক্রিয়ভাবে সংরক্ষিত হয় (v${BuildConfig.VERSION_NAME} • Code ${BuildConfig.VERSION_CODE})"
                                    else
                                        "Force-close stack traces are captured automatically (v${BuildConfig.VERSION_NAME} • Code ${BuildConfig.VERSION_CODE})",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        if (hasLogs) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val report = CrashLogger.formatFullReport(logs)
                                        clipboardManager.setText(AnnotatedString(report))
                                        Toast.makeText(
                                            context,
                                            if (isBangla) "সব ক্র্যাশ লগ কপি করা হয়েছে" else "All crash logs copied to clipboard",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crash_logs_copy_all_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBangla) "সব কপি" else "Copy All",
                                        fontSize = 12.5.sp,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val report = CrashLogger.formatFullReport(logs)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Budgeter Crash Logs (v${BuildConfig.VERSION_NAME})")
                                            putExtra(Intent.EXTRA_TEXT, report)
                                        }
                                        val chooser = Intent.createChooser(
                                            sendIntent,
                                            if (isBangla) "ক্র্যাশ লগ শেয়ার করুন" else "Share Crash Logs"
                                        )
                                        try {
                                            context.startActivity(chooser)
                                        } catch (_: Exception) {
                                            clipboardManager.setText(AnnotatedString(report))
                                            Toast.makeText(
                                                context,
                                                if (isBangla) "ক্লিপবোর্ডে কপি করা হয়েছে" else "Copied report to clipboard",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crash_logs_share_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBangla) "শেয়ার" else "Share",
                                        fontSize = 12.5.sp,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showClearConfirmDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("crash_logs_clear_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = if (isBangla) "সব লগ মুছুন" else "Clear all logs",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (logs.isEmpty()) {
                item(key = "crash_logs_empty_state") {
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crash_logs_empty_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (isBangla) "সবকিছু ঠিকঠাক চলছে" else "Everything Looks Clean",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBangla)
                                    "যদি অ্যাপ কখনো ফোর্স-ক্লোজ হয়, পুনরায় চালু করে এখান থেকে সম্পূর্ণ এরর স্ট্যাকট্রেস কপি বা শেয়ার করতে পারবেন।"
                                else
                                    "If the app ever force-closes, reopen Settings to inspect, copy, or share the exact stack trace captured during the crash.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = logs,
                    key = { index, entry -> "crash_${index}_${entry.id}" }
                ) { index, entry ->
                    val isExpanded = expandedStates[entry.id] ?: (index == 0)
                    CrashLogEntryCard(
                        entry = entry,
                        index = index,
                        isExpanded = isExpanded,
                        isBangla = isBangla,
                        onToggleExpand = {
                            expandedStates[entry.id] = !isExpanded
                        },
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(CrashLogger.formatEntryReport(entry)))
                            Toast.makeText(
                                context,
                                if (isBangla) "ক্র্যাশ রিপোর্ট কপি হয়েছে" else "Crash report copied",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onDelete = {
                            CrashLogger.deleteLog(entry.id, context)
                            logs = CrashLogger.getLogs(context)
                        }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = if (isBangla) "সব ক্র্যাশ লগ মুছবেন?" else "Clear All Crash Logs?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isBangla)
                        "সংরক্ষিত সব এরর ও ক্র্যাশ রিপোর্ট স্থায়ীভাবে মুছে ফেলা হবে।"
                    else
                        "This will permanently remove all recorded crash and error reports from this device."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        CrashLogger.clearLogs(context)
                        logs = emptyList()
                        expandedStates.clear()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("crash_logs_confirm_clear_btn")
                ) {
                    Text(if (isBangla) "মুছে ফেলুন" else "Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(if (isBangla) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun CrashLogEntryCard(
    entry: CrashLogEntry,
    index: Int,
    isExpanded: Boolean,
    isBangla: Boolean,
    onToggleExpand: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val isFatal = entry.type.equals("FATAL", ignoreCase = true)
    val badgeColor = if (isFatal) MaterialTheme.colorScheme.error else Color(0xFFF59E0B)
    val simpleExceptionName = entry.exceptionClass.substringAfterLast('.')

    OutlinedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crash_log_card_$index")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = entry.type,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = entry.activeScreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = CrashLogger.formatTimestamp(entry.timestampMs),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = simpleExceptionName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (entry.message.isNotBlank()) {
                        Text(
                            text = entry.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (isExpanded) 4 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("crash_log_copy_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = if (isBangla) "লগ কপি করুন" else "Copy crash report",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("crash_log_delete_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = if (isBangla) "লগ মুছুন" else "Delete crash report",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = "${entry.deviceModel} • Android ${entry.androidVersion} • v${entry.appVersionName} (${entry.appVersionCode}) • Thread: ${entry.threadName}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .horizontalScroll(rememberScrollState())
                            .padding(10.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = entry.stackTrace,
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
