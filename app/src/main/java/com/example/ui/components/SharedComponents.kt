package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.local.TransactionWithItems
import com.example.data.preferences.AppDarkMode
import com.example.data.preferences.AppThemePreset
import com.example.data.spreadsheet.SpreadsheetParseResult
import com.example.ui.theme.MintBackground
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintTertiary
import com.example.ui.theme.MonoCellStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.WarmBackground
import com.example.ui.theme.WarmPrimary
import com.example.ui.theme.WarmTertiary
import com.example.utils.formatDateTime
import com.example.utils.formatNumber
import com.example.utils.formatRupiah

@Composable
fun EmptyCatalogPrompt(
    title: String,
    subtitle: String,
    onAddProduct: () -> Unit,
    onImportSheet: () -> Unit,
    onLoadTemplate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_inventory),
            contentDescription = stringResource(R.string.cd_empty_inventory),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 190.dp)
                .clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = onAddProduct,
                modifier = Modifier.testTag("empty_add_product_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Barang")
            }
            OutlinedButton(
                onClick = onImportSheet,
                modifier = Modifier.testTag("empty_import_button")
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Impor Excel")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onLoadTemplate,
            modifier = Modifier.testTag("empty_load_template_button")
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Muat 6 Contoh Barang Toko")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductEditorSheet(
    initialProduct: ProductEntity?,
    suggestedSku: String,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var sku by remember(initialProduct) { mutableStateOf(initialProduct?.sku ?: suggestedSku) }
    var name by remember(initialProduct) { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember(initialProduct) { mutableStateOf(initialProduct?.category ?: "Umum") }
    var unit by remember(initialProduct) { mutableStateOf(initialProduct?.unit ?: "pcs") }
    var buyPriceText by remember(initialProduct) {
        mutableStateOf(if (initialProduct != null && initialProduct.buyPrice > 0) initialProduct.buyPrice.toString() else "")
    }
    var sellPriceText by remember(initialProduct) {
        mutableStateOf(if (initialProduct != null && initialProduct.sellPrice > 0) initialProduct.sellPrice.toString() else "")
    }
    var stockText by remember(initialProduct) {
        mutableStateOf(initialProduct?.stock?.toString() ?: "10")
    }
    var minStockText by remember(initialProduct) {
        mutableStateOf(initialProduct?.minStock?.toString() ?: "5")
    }
    var notes by remember(initialProduct) { mutableStateOf(initialProduct?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickCategories = remember(existingCategories) {
        (listOf("Umum", "Minuman", "Makanan", "Snack", "Sembako", "ATK") + existingCategories).distinct()
    }
    val quickUnits = listOf("pcs", "cup", "btl", "bks", "porsi", "kg", "dus")

    val buyPrice = buyPriceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val sellPrice = sellPriceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val profit = (sellPrice - buyPrice).coerceAtLeast(0L)
    val marginPct = if (sellPrice > 0L) ((sellPrice - buyPrice) * 100.0 / sellPrice).toInt() else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialProduct == null) "Catat Barang Baru" else "Edit Data Barang",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_dialog))
                }
            }

            if (errorMsg != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it.uppercase() },
                    label = { Text("Kode / SKU") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_sku_input"),
                    trailingIcon = {
                        IconButton(onClick = { sku = suggestedSku }) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = "Buat SKU otomatis")
                        }
                    }
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Satuan") },
                    singleLine = true,
                    modifier = Modifier
                        .width(110.dp)
                        .testTag("product_unit_input")
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                quickUnits.forEach { u ->
                    FilterChip(
                        selected = unit.equals(u, ignoreCase = true),
                        onClick = { unit = u },
                        label = { Text(u) }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Barang") },
                placeholder = { Text("Contoh: Kopi Susu Gula Aren") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_name_input")
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Kategori") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_category_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                quickCategories.forEach { cat ->
                    FilterChip(
                        selected = category.equals(cat, ignoreCase = true),
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = buyPriceText,
                    onValueChange = { buyPriceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Modal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_buy_price_input")
                )
                OutlinedTextField(
                    value = sellPriceText,
                    onValueChange = { sellPriceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Jual (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_sell_price_input")
                )
            }

            if (sellPrice > 0L) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Estimasi Laba / $unit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${formatRupiah(profit)} ($marginPct%)",
                            style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Stok Saat Ini") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_stock_input")
                )
                OutlinedTextField(
                    value = minStockText,
                    onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Batas Stok Min") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("product_min_stock_input")
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan / Lokasi Rak (Opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val cleanSku = sku.trim()
                    val cleanName = name.trim()
                    if (cleanSku.isBlank()) {
                        errorMsg = "Kode/SKU wajib diisi."
                        return@Button
                    }
                    if (cleanName.isBlank()) {
                        errorMsg = "Nama barang wajib diisi."
                        return@Button
                    }
                    if (sellPrice <= 0L) {
                        errorMsg = "Harga jual harus lebih dari Rp 0."
                        return@Button
                    }
                    onSave(
                        ProductEntity(
                            id = initialProduct?.id ?: 0L,
                            sku = cleanSku,
                            name = cleanName,
                            category = category.trim().ifBlank { "Umum" },
                            unit = unit.trim().ifBlank { "pcs" },
                            buyPrice = buyPrice,
                            sellPrice = sellPrice,
                            stock = stockText.toIntOrNull() ?: 0,
                            minStock = minStockText.toIntOrNull() ?: 5,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_product_button")
            ) {
                Text(if (initialProduct == null) "Simpan Barang" else "Perbarui Barang")
            }
        }
    }
}

@Composable
fun ReceiptDialog(
    transaction: TransactionWithItems,
    storeName: String,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Struk Transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_dialog))
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = storeName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${transaction.transaction.receiptNo} • ${formatDateTime(transaction.transaction.createdAt)}",
                            style = MonoCellStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Pelanggan: ${transaction.transaction.customerName} (${transaction.transaction.paymentMethod})",
                            style = MaterialTheme.typography.bodySmall
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        transaction.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.productName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${item.quantity} x ${formatRupiah(item.unitPrice)}",
                                        style = MonoCellStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    formatRupiah(item.lineTotal),
                                    style = MonoCellStyle.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        if (transaction.transaction.discount > 0L) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Diskon", style = MaterialTheme.typography.bodySmall)
                                Text("-${formatRupiah(transaction.transaction.discount)}", style = MonoCellStyle)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("TOTAL", style = MaterialTheme.typography.titleSmall)
                            Text(
                                formatRupiah(transaction.transaction.totalAmount),
                                style = MonoPriceStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Dibayar", style = MaterialTheme.typography.bodySmall)
                            Text(formatRupiah(transaction.transaction.paidAmount), style = MonoCellStyle)
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Kembalian", style = MaterialTheme.typography.bodySmall)
                            Text(formatRupiah(transaction.transaction.changeAmount), style = MonoCellStyle)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_receipt_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("close_receipt_button")
                    ) {
                        Text("Selesai")
                    }
                }
            }
        }
    }
}

@Composable
fun ImportPreviewDialog(
    preview: SpreadsheetParseResult,
    onConfirm: (replaceAll: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column {
                Text(
                    "Pratinjau Impor Sheet",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${preview.products.size} barang terbaca dari ${preview.sourceLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Pilih 'Gabung / Update' untuk memperbarui barang dengan SKU yang sama dan menambah barang baru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                        .horizontalScroll(rememberScrollState())
                ) {
                    LazyColumn {
                        item {
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(vertical = 8.dp, horizontal = 8.dp)
                            ) {
                                Text("SKU", style = MonoCellStyle, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.width(86.dp))
                                Text("Nama Barang", style = MonoCellStyle, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.width(150.dp))
                                Text("Jual", style = MonoCellStyle, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.width(90.dp))
                                Text("Stok", style = MonoCellStyle, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.width(56.dp))
                            }
                        }
                        itemsIndexed(preview.products.take(40)) { index, item ->
                            val bg = if (index % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background
                            val cellFg = if (index % 2 == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onBackground
                            Row(
                                modifier = Modifier
                                    .background(bg)
                                    .padding(vertical = 7.dp, horizontal = 8.dp)
                            ) {
                                Text(item.sku, style = MonoCellStyle, color = cellFg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(86.dp))
                                Text(item.name, style = MaterialTheme.typography.bodySmall, color = cellFg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(150.dp))
                                Text(formatNumber(item.sellPrice), style = MonoCellStyle, color = cellFg, modifier = Modifier.width(90.dp))
                                Text(item.stock.toString(), style = MonoCellStyle, color = cellFg, modifier = Modifier.width(56.dp))
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(false) },
                modifier = Modifier.testTag("confirm_import_merge_button")
            ) {
                Text("Gabung / Update")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = { onConfirm(true) },
                    modifier = Modifier.testTag("confirm_import_replace_button")
                ) {
                    Text("Ganti Semua")
                }
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        }
    )
}

@Composable
fun CategoryAvatar(
    category: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val lower = category.lowercase()
    val icon = when {
        lower.contains("minum") || lower.contains("kopi") || lower.contains("teh") -> Icons.Rounded.LocalCafe
        lower.contains("makan") || lower.contains("roti") || lower.contains("nasi") -> Icons.Rounded.Fastfood
        lower.contains("snack") || lower.contains("kue") || lower.contains("cemil") -> Icons.Rounded.Cookie
        lower.contains("atk") || lower.contains("tulis") || lower.contains("kantor") -> Icons.Rounded.EditNote
        lower.contains("sembako") || lower.contains("bahan") -> Icons.Rounded.ShoppingBasket
        else -> Icons.Rounded.Inventory2
    }
    val (bg, fg) = when {
        lower.contains("minum") || lower.contains("kopi") -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        lower.contains("makan") || lower.contains("snack") -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAndOfflineDialog(
    currentPreset: AppThemePreset,
    currentDarkMode: AppDarkMode,
    offlineOnly: Boolean,
    isDeviceOnline: Boolean,
    onSelectPreset: (AppThemePreset) -> Unit,
    onSelectDarkMode: (AppDarkMode) -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tema & Mode Offline", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_dialog))
                    }
                }

                Text("Pilih Tema Tampilan (2 Tema)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemePresetCard(
                        preset = AppThemePreset.MINT_SEGAR,
                        selected = currentPreset == AppThemePreset.MINT_SEGAR,
                        primaryDot = MintPrimary,
                        accentDot = MintTertiary,
                        canvasDot = MintBackground,
                        onClick = { onSelectPreset(AppThemePreset.MINT_SEGAR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_preset_mint")
                    )
                    ThemePresetCard(
                        preset = AppThemePreset.SENJA_HANGAT,
                        selected = currentPreset == AppThemePreset.SENJA_HANGAT,
                        primaryDot = WarmPrimary,
                        accentDot = WarmTertiary,
                        canvasDot = WarmBackground,
                        onClick = { onSelectPreset(AppThemePreset.SENJA_HANGAT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_preset_warm")
                    )
                }

                Text("Kecerahan Layar", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currentDarkMode == AppDarkMode.LIGHT,
                        onClick = { onSelectDarkMode(AppDarkMode.LIGHT) },
                        leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Terang") },
                        modifier = Modifier.testTag("dark_mode_light")
                    )
                    FilterChip(
                        selected = currentDarkMode == AppDarkMode.DARK,
                        onClick = { onSelectDarkMode(AppDarkMode.DARK) },
                        leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Gelap") },
                        modifier = Modifier.testTag("dark_mode_dark")
                    )
                    FilterChip(
                        selected = currentDarkMode == AppDarkMode.SYSTEM,
                        onClick = { onSelectDarkMode(AppDarkMode.SYSTEM) },
                        leadingIcon = { Icon(Icons.Rounded.SettingsSuggest, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Sistem") },
                        modifier = Modifier.testTag("dark_mode_system")
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (offlineOnly || !isDeviceOnline) Icons.Rounded.CloudOff else Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Mode Offline Penuh", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Kasir, stok & Excel (.xlsx/.csv) berjalan 100% lokal tanpa internet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = offlineOnly,
                            onCheckedChange = onToggleOfflineOnly,
                            modifier = Modifier.testTag("offline_mode_switch")
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tutup")
                }
            }
        }
    }
}

@Composable
private fun ThemePresetCard(
    preset: AppThemePreset,
    selected: Boolean,
    primaryDot: Color,
    accentDot: Color,
    canvasDot: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(primaryDot))
                    Box(Modifier.size(16.dp).clip(CircleShape).background(accentDot))
                    Box(Modifier.size(16.dp).clip(CircleShape).background(canvasDot).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                }
                if (selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = preset.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = preset.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

