package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.local.TransactionWithItems
import com.example.data.spreadsheet.SheetTab
import com.example.ui.KasirUiState
import com.example.ui.SortDirection
import com.example.ui.theme.MonoCellStyle
import com.example.utils.formatDateTime
import com.example.utils.formatNumber
import com.example.utils.formatRupiah

@Composable
fun SpreadsheetScreen(
    uiState: KasirUiState,
    onExportXlsx: () -> Unit,
    onExportCsv: (SheetTab) -> Unit,
    onShareXlsx: () -> Unit,
    onImportFile: () -> Unit,
    onSyncGoogleSheet: (String) -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onViewReceipt: (TransactionWithItems) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(SheetTab.PRODUCTS) }
    var searchQuery by remember { mutableStateOf("") }
    var sortColIndex by remember { mutableIntStateOf(-1) }
    var sortDirection by remember { mutableStateOf(SortDirection.ASC) }
    var selectedRowIndex by remember { mutableIntStateOf(-1) }
    var showGoogleSheetDialog by remember { mutableStateOf(false) }

    val horizontalScrollState = rememberScrollState()

    val sortedProducts = remember(uiState.products, searchQuery, sortColIndex, sortDirection) {
        val q = searchQuery.trim()
        val filtered = if (q.isBlank()) uiState.products else uiState.products.filter {
            it.sku.contains(q, true) || it.name.contains(q, true) || it.category.contains(q, true)
        }
        when (sortColIndex) {
            1 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.sku } else filtered.sortedByDescending { it.sku }
            2 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.name.lowercase() } else filtered.sortedByDescending { it.name.lowercase() }
            3 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.category.lowercase() } else filtered.sortedByDescending { it.category.lowercase() }
            5 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.buyPrice } else filtered.sortedByDescending { it.buyPrice }
            6 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.sellPrice } else filtered.sortedByDescending { it.sellPrice }
            7 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.marginPercent } else filtered.sortedByDescending { it.marginPercent }
            8 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.stock } else filtered.sortedByDescending { it.stock }
            9 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.stockAssetValue } else filtered.sortedByDescending { it.stockAssetValue }
            else -> filtered
        }
    }

    val sortedTransactions = remember(uiState.transactions, searchQuery, sortColIndex, sortDirection) {
        val q = searchQuery.trim()
        val filtered = if (q.isBlank()) uiState.transactions else uiState.transactions.filter { tw ->
            tw.transaction.receiptNo.contains(q, true) ||
                tw.transaction.customerName.contains(q, true) ||
                tw.transaction.paymentMethod.contains(q, true) ||
                tw.items.any { it.productName.contains(q, true) }
        }
        when (sortColIndex) {
            1 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.transaction.receiptNo } else filtered.sortedByDescending { it.transaction.receiptNo }
            2 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.transaction.createdAt } else filtered.sortedByDescending { it.transaction.createdAt }
            6 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.transaction.totalAmount } else filtered.sortedByDescending { it.transaction.totalAmount }
            7 -> if (sortDirection == SortDirection.ASC) filtered.sortedBy { it.transaction.profitAmount } else filtered.sortedByDescending { it.transaction.profitAmount }
            else -> filtered
        }
    }

    val filteredSummaries = remember(uiState.dailySummaries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) uiState.dailySummaries else uiState.dailySummaries.filter {
            it.dateLabel.contains(q, true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Excel & Google Sheets Connection Hub
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sheet_banner),
                        contentDescription = stringResource(R.string.cd_sheet_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(92.dp)
                            .height(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Spreadsheet & Excel Hub",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (uiState.isEffectiveOffline) "Offline Aman" else "Excel Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val syncText = when {
                            uiState.isEffectiveOffline -> "Ekspor/Impor Excel (.xlsx & .csv) aktif penuh tanpa internet"
                            uiState.settings.lastSyncMillis > 0L -> "Sync G-Sheet: ${formatDateTime(uiState.settings.lastSyncMillis)}"
                            else -> "Siap ekspor .xlsx / .csv offline & hubungkan Google Sheets"
                        }
                        Text(
                            text = syncText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportXlsx,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_xlsx_button")
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = stringResource(R.string.cd_export_excel), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excel", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onShareXlsx,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_xlsx_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cd_share_file), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kirim", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onImportFile,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_sheet_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = stringResource(R.string.cd_import_sheet), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Impor", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showGoogleSheetDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("google_sheet_sync_button")
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = stringResource(R.string.cd_sync_google_sheet), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("G-Sheet", maxLines = 1)
                    }
                }
            }
        }

        // Workbook Sheet Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            SheetTab.entries.forEach { tab ->
                val countLabel = when (tab) {
                    SheetTab.PRODUCTS -> uiState.products.size
                    SheetTab.TRANSACTIONS -> uiState.transactions.size
                    SheetTab.DAILY_SUMMARY -> uiState.dailySummaries.size
                }
                Tab(
                    selected = selectedTab == tab,
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = {
                        selectedTab = tab
                        sortColIndex = -1
                        selectedRowIndex = -1
                    },
                    text = {
                        Text(
                            text = "${tab.title} ($countLabel)",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("sheet_tab_${tab.name.lowercase()}")
                )
            }
        }

        // Sheet Search & CSV Quick Export Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter baris di sheet ini...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.cd_search_clear), modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sheet_search_input")
            )
            OutlinedButton(
                onClick = { onExportCsv(selectedTab) },
                modifier = Modifier
                    .height(52.dp)
                    .testTag("export_csv_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CSV")
            }
        }

        // Formula / Row Inspector Bar
        val selectedProduct = if (selectedTab == SheetTab.PRODUCTS) sortedProducts.getOrNull(selectedRowIndex) else null
        val selectedTx = if (selectedTab == SheetTab.TRANSACTIONS) sortedTransactions.getOrNull(selectedRowIndex) else null

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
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
                    Text(
                        text = "fx",
                        style = MonoCellStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val formulaText = when {
                        selectedProduct != null ->
                            "${selectedProduct.sku} • ${selectedProduct.name} • Laba ${formatRupiah(selectedProduct.profitPerUnit)} (${selectedProduct.marginPercent}%)"
                        selectedTx != null ->
                            "${selectedTx.transaction.receiptNo} • ${selectedTx.items.size} jenis • Laba ${formatRupiah(selectedTx.transaction.profitAmount)}"
                        else -> "Ketuk header kolom untuk urutkan, atau ketuk baris untuk inspeksi/edit"
                    }
                    Text(
                        text = formulaText,
                        style = MonoCellStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedProduct != null) {
                    TextButton(onClick = { onEditProduct(selectedProduct) }) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                } else if (selectedTx != null) {
                    TextButton(onClick = { onViewReceipt(selectedTx) }) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Struk")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Spreadsheet Data Grid
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 10.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            when (selectedTab) {
                SheetTab.PRODUCTS -> {
                    if (sortedProducts.isEmpty()) {
                        EmptySheetNotice("Belum ada baris Data Barang.")
                    } else {
                        val columns = listOf(
                            SheetColumn("No", 48.dp, false),
                            SheetColumn("SKU", 92.dp, true),
                            SheetColumn("Nama Barang", 180.dp, true),
                            SheetColumn("Kategori", 104.dp, true),
                            SheetColumn("Sat", 60.dp, false),
                            SheetColumn("Modal", 106.dp, true),
                            SheetColumn("Harga Jual", 112.dp, true),
                            SheetColumn("Margin", 74.dp, true),
                            SheetColumn("Stok", 68.dp, true),
                            SheetColumn("Nilai Aset", 120.dp, true),
                            SheetColumn("Status", 88.dp, false)
                        )
                        Box(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                            LazyColumn {
                                stickyHeader {
                                    SheetHeaderRow(
                                        columns = columns,
                                        sortColIndex = sortColIndex,
                                        sortDirection = sortDirection,
                                        onToggleSort = { idx ->
                                            if (sortColIndex == idx) {
                                                sortDirection = if (sortDirection == SortDirection.ASC) SortDirection.DESC else SortDirection.ASC
                                            } else {
                                                sortColIndex = idx
                                                sortDirection = SortDirection.ASC
                                            }
                                        }
                                    )
                                }
                                itemsIndexed(sortedProducts, key = { _, p -> p.id }) { idx, p ->
                                    val isSelected = selectedRowIndex == idx
                                    val rowBg = when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        idx % 2 == 0 -> MaterialTheme.colorScheme.surface
                                        else -> MaterialTheme.colorScheme.background
                                    }
                                    Row(
                                        modifier = Modifier
                                            .background(rowBg)
                                            .clickable { selectedRowIndex = idx }
                                            .testTag("sheet_product_row_${p.sku}")
                                    ) {
                                        SheetCell((idx + 1).toString(), 48.dp)
                                        SheetCell(p.sku, 92.dp, bold = true)
                                        SheetCell(p.name, 180.dp)
                                        SheetCell(p.category, 104.dp)
                                        SheetCell(p.unit, 60.dp)
                                        SheetCell(formatNumber(p.buyPrice), 106.dp)
                                        SheetCell(formatNumber(p.sellPrice), 112.dp, bold = true)
                                        SheetCell("${p.marginPercent}%", 74.dp)
                                        SheetCell(p.stock.toString(), 68.dp, bold = p.isLowStock)
                                        SheetCell(formatNumber(p.stockAssetValue), 120.dp)
                                        SheetCell(
                                            text = if (p.stock <= 0) "Habis" else if (p.isLowStock) "Menipis" else "Aman",
                                            width = 88.dp
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }

                SheetTab.TRANSACTIONS -> {
                    if (sortedTransactions.isEmpty()) {
                        EmptySheetNotice("Belum ada transaksi kasir tercatat.")
                    } else {
                        val columns = listOf(
                            SheetColumn("No", 48.dp, false),
                            SheetColumn("No Struk", 148.dp, true),
                            SheetColumn("Waktu", 144.dp, true),
                            SheetColumn("Pelanggan", 110.dp, false),
                            SheetColumn("Metode", 86.dp, false),
                            SheetColumn("Item", 60.dp, false),
                            SheetColumn("Total", 116.dp, true),
                            SheetColumn("Laba", 112.dp, true),
                            SheetColumn("Rincian Barang", 220.dp, false)
                        )
                        Box(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                            LazyColumn {
                                stickyHeader {
                                    SheetHeaderRow(
                                        columns = columns,
                                        sortColIndex = sortColIndex,
                                        sortDirection = sortDirection,
                                        onToggleSort = { idx ->
                                            if (sortColIndex == idx) {
                                                sortDirection = if (sortDirection == SortDirection.ASC) SortDirection.DESC else SortDirection.ASC
                                            } else {
                                                sortColIndex = idx
                                                sortDirection = SortDirection.ASC
                                            }
                                        }
                                    )
                                }
                                itemsIndexed(sortedTransactions, key = { _, tw -> tw.transaction.id }) { idx, tw ->
                                    val tx = tw.transaction
                                    val isSelected = selectedRowIndex == idx
                                    val rowBg = when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        idx % 2 == 0 -> MaterialTheme.colorScheme.surface
                                        else -> MaterialTheme.colorScheme.background
                                    }
                                    Row(
                                        modifier = Modifier
                                            .background(rowBg)
                                            .clickable { selectedRowIndex = idx }
                                    ) {
                                        SheetCell((idx + 1).toString(), 48.dp)
                                        SheetCell(tx.receiptNo, 148.dp, bold = true)
                                        SheetCell(formatDateTime(tx.createdAt), 144.dp)
                                        SheetCell(tx.customerName, 110.dp)
                                        SheetCell(tx.paymentMethod, 86.dp)
                                        SheetCell(tx.totalItems.toString(), 60.dp)
                                        SheetCell(formatNumber(tx.totalAmount), 116.dp, bold = true)
                                        SheetCell(formatNumber(tx.profitAmount), 112.dp)
                                        SheetCell(tw.items.joinToString(", ") { "${it.productName} x${it.quantity}" }, 220.dp)
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }

                SheetTab.DAILY_SUMMARY -> {
                    if (filteredSummaries.isEmpty()) {
                        EmptySheetNotice("Belum ada ringkasan penjualan harian.")
                    } else {
                        val columns = listOf(
                            SheetColumn("Tanggal", 136.dp, false),
                            SheetColumn("Transaksi", 92.dp, false),
                            SheetColumn("Terjual", 84.dp, false),
                            SheetColumn("Omzet (Rp)", 128.dp, false),
                            SheetColumn("Modal (Rp)", 128.dp, false),
                            SheetColumn("Laba (Rp)", 128.dp, false)
                        )
                        Box(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                            LazyColumn {
                                stickyHeader {
                                    SheetHeaderRow(
                                        columns = columns,
                                        sortColIndex = -1,
                                        sortDirection = SortDirection.ASC,
                                        onToggleSort = {}
                                    )
                                }
                                itemsIndexed(filteredSummaries) { idx, row ->
                                    val rowBg = if (idx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background
                                    Row(modifier = Modifier.background(rowBg)) {
                                        SheetCell(row.dateLabel, 136.dp, bold = true)
                                        SheetCell(row.transactionCount.toString(), 92.dp)
                                        SheetCell(row.itemsSold.toString(), 84.dp)
                                        SheetCell(formatNumber(row.revenue), 128.dp, bold = true)
                                        SheetCell(formatNumber(row.costOfGoods), 128.dp)
                                        SheetCell(formatNumber(row.profit), 128.dp, bold = true)
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGoogleSheetDialog) {
        GoogleSheetLinkDialog(
            initialUrl = uiState.settings.googleSheetUrl,
            onSync = { url ->
                showGoogleSheetDialog = false
                onSyncGoogleSheet(url)
            },
            onDismiss = { showGoogleSheetDialog = false }
        )
    }
}

private data class SheetColumn(
    val title: String,
    val width: Dp,
    val sortable: Boolean
)

@Composable
private fun SheetHeaderRow(
    columns: List<SheetColumn>,
    sortColIndex: Int,
    sortDirection: SortDirection,
    onToggleSort: (Int) -> Unit
) {
    Row(
        modifier = Modifier.background(MaterialTheme.colorScheme.primary)
    ) {
        columns.forEachIndexed { idx, col ->
            Row(
                modifier = Modifier
                    .width(col.width)
                    .then(if (col.sortable) Modifier.clickable { onToggleSort(idx) } else Modifier)
                    .border(0.5.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = col.title,
                    style = MonoCellStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (col.sortable && sortColIndex == idx) {
                    Icon(
                        imageVector = if (sortDirection == SortDirection.ASC) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetCell(
    text: String,
    width: Dp,
    bold: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(horizontal = 8.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            style = if (bold) MonoCellStyle.copy(fontWeight = FontWeight.Bold) else MonoCellStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptySheetNotice(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.TableView,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GoogleSheetLinkDialog(
    initialUrl: String,
    onSync: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var urlText by remember(initialUrl) { mutableStateOf(initialUrl) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text("Hubungkan Google Sheets") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Tempel link Google Sheets Anda (setel akses Bagikan ke 'Siapa saja yang memiliki link dapat melihat'). Aplikasi akan mengimpor & memperbarui data barang otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("URL Google Sheets / CSV") },
                    placeholder = { Text("https://docs.google.com/spreadsheets/d/...") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_sheet_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSync(urlText) },
                enabled = urlText.isNotBlank(),
                modifier = Modifier.testTag("confirm_google_sheet_sync")
            ) {
                Text("Ambil & Pratinjau")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
