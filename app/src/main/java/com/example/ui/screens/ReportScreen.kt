package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionWithItems
import com.example.data.preferences.AppDarkMode
import com.example.data.preferences.AppThemePreset
import com.example.ui.KasirUiState
import com.example.ui.theme.MonoCellStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.utils.formatDateKey
import com.example.utils.formatDateTime
import com.example.utils.formatRupiah

@Composable
fun ReportScreen(
    uiState: KasirUiState,
    onUpdateStoreProfile: (name: String, subtitle: String) -> Unit,
    onSelectThemePreset: (AppThemePreset) -> Unit,
    onSelectDarkMode: (AppDarkMode) -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onViewReceipt: (TransactionWithItems) -> Unit,
    onGoToInventory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditStoreDialog by remember { mutableStateOf(false) }

    val todayKey = remember { formatDateKey(System.currentTimeMillis()) }
    val todaySummary = uiState.dailySummaries.find { it.dateKey == todayKey }
    val totalRevenue = uiState.transactions.sumOf { it.transaction.totalAmount }
    val totalProfit = uiState.transactions.sumOf { it.transaction.profitAmount }

    val chartPoints = remember(uiState.dailySummaries) {
        uiState.dailySummaries.take(7).reversed()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = uiState.settings.storeName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = uiState.settings.storeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(onClick = { showEditStoreDialog = true }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tampilan 2 Tema & Offline", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = uiState.settings.themePreset == preset,
                                onClick = { onSelectThemePreset(preset) },
                                label = { Text(preset.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.settings.darkMode == AppDarkMode.LIGHT,
                            onClick = { onSelectDarkMode(AppDarkMode.LIGHT) },
                            leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Terang") }
                        )
                        FilterChip(
                            selected = uiState.settings.darkMode == AppDarkMode.DARK,
                            onClick = { onSelectDarkMode(AppDarkMode.DARK) },
                            leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Gelap") }
                        )
                        FilterChip(
                            selected = uiState.settings.darkMode == AppDarkMode.SYSTEM,
                            onClick = { onSelectDarkMode(AppDarkMode.SYSTEM) },
                            label = { Text("Sistem") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (uiState.isEffectiveOffline) Icons.Rounded.CloudOff else Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Mode Offline Penuh", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (uiState.isEffectiveOffline) "Berjalan 100% lokal di HP (tanpa internet)" else "Online • Siap sinkronisasi Google Sheets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.settings.offlineOnly,
                            onCheckedChange = onToggleOfflineOnly
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportMetricCard(
                    title = "Omzet Hari Ini",
                    value = formatRupiah(todaySummary?.revenue ?: 0L),
                    subtitle = "${todaySummary?.transactionCount ?: 0} transaksi",
                    modifier = Modifier.weight(1f)
                )
                ReportMetricCard(
                    title = "Laba Hari Ini",
                    value = formatRupiah(todaySummary?.profit ?: 0L),
                    subtitle = "${todaySummary?.itemsSold ?: 0} item terjual",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportMetricCard(
                    title = "Total Omzet",
                    value = formatRupiah(totalRevenue),
                    subtitle = "${uiState.transactions.size} total struk",
                    modifier = Modifier.weight(1f)
                )
                ReportMetricCard(
                    title = "Total Laba Bersih",
                    value = formatRupiah(totalProfit),
                    subtitle = "${uiState.products.size} jenis barang",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (uiState.lowStockProducts.isNotEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onGoToInventory() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.lowStockProducts.size} Barang Stok Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = uiState.lowStockProducts.take(3).joinToString(", ") { "${it.name} (${it.stock})" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Lihat",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        if (chartPoints.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Grafik Omzet & Laba Harian", style = MaterialTheme.typography.titleMedium)
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val tertiaryColor = MaterialTheme.colorScheme.tertiary
                        val gridColor = MaterialTheme.colorScheme.outlineVariant

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val maxVal = chartPoints.maxOf { it.revenue }.coerceAtLeast(1L).toFloat()
                            val count = chartPoints.size
                            val slotWidth = size.width / count.coerceAtLeast(1)
                            val barWidth = (slotWidth * 0.28f).coerceAtMost(28.dp.toPx())

                            // Baseline & midline
                            drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                            drawLine(gridColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 0.5.dp.toPx())

                            chartPoints.forEachIndexed { idx, pt ->
                                val centerX = slotWidth * idx + slotWidth / 2f
                                val revHeight = (pt.revenue / maxVal) * (size.height * 0.9f)
                                val profHeight = (pt.profit.coerceAtLeast(0L) / maxVal) * (size.height * 0.9f)

                                drawRoundRect(
                                    color = primaryColor,
                                    topLeft = Offset(centerX - barWidth - 2.dp.toPx(), size.height - revHeight),
                                    size = Size(barWidth, revHeight),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                                drawRoundRect(
                                    color = tertiaryColor,
                                    topLeft = Offset(centerX + 2.dp.toPx(), size.height - profHeight),
                                    size = Size(barWidth, profHeight),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            chartPoints.forEach { pt ->
                                Text(
                                    text = pt.dateLabel.take(6),
                                    style = MonoCellStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Riwayat Transaksi Terbaru", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (uiState.transactions.isEmpty()) {
            item {
                Text(
                    text = "Belum ada transaksi penjualan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(uiState.transactions.take(15), key = { it.transaction.id }) { tw ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewReceipt(tw) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(tw.transaction.receiptNo, style = MonoCellStyle.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = "${formatDateTime(tw.transaction.createdAt)} • ${tw.transaction.paymentMethod}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = formatRupiah(tw.transaction.totalAmount),
                            style = MonoPriceStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (uiState.syncLogs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Ekspor & Sinkronisasi Sheet", style = MaterialTheme.typography.titleMedium)
                }
            }

            items(uiState.syncLogs.take(8), key = { it.id }) { log ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.summary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text(
                                "${log.sourceName} • ${formatDateTime(log.createdAt)}",
                                style = MonoCellStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${log.rowCount} brs",
                            style = MonoCellStyle.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showEditStoreDialog) {
        var name by remember { mutableStateOf(uiState.settings.storeName) }
        var subtitle by remember { mutableStateOf(uiState.settings.storeSubtitle) }
        AlertDialog(
            onDismissRequest = { showEditStoreDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Profil Toko") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Toko") },
                        singleLine = true,
                        modifier = Modifier.testTag("store_name_input")
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Keterangan / Alamat Singkat") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateStoreProfile(name, subtitle)
                    showEditStoreDialog = false
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditStoreDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ReportMetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
