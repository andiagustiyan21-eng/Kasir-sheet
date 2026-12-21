package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.repository.CartLine
import com.example.ui.KasirUiState
import com.example.ui.components.CategoryAvatar
import com.example.ui.components.EmptyCatalogPrompt
import com.example.ui.theme.MonoCellStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.utils.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    uiState: KasirUiState,
    onAddToCart: (ProductEntity) -> Unit,
    onUpdateCartQty: (Long, Int) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: (customerName: String, paymentMethod: String, discount: Long, paidAmount: Long) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenImportSheet: () -> Unit,
    onLoadTemplate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showCartSheet by remember { mutableStateOf(false) }

    val filteredProducts = remember(uiState.products, searchQuery, selectedCategory) {
        uiState.products.filter { product ->
            val matchCat = selectedCategory == "Semua" || product.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchQuery = q.isBlank() ||
                product.name.contains(q, ignoreCase = true) ||
                product.sku.contains(q, ignoreCase = true) ||
                product.category.contains(q, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    val cartQtyMap = remember(uiState.cart) {
        uiState.cart.associate { it.product.id to it.quantity }
    }

    if (uiState.products.isEmpty()) {
        EmptyCatalogPrompt(
            title = "Belum Ada Barang di Kasir",
            subtitle = "Catat barang dagangan Anda atau impor langsung dari Excel / Google Sheets untuk mulai berjualan.",
            onAddProduct = onOpenAddProduct,
            onImportSheet = onOpenImportSheet,
            onLoadTemplate = onLoadTemplate,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 760.dp

        if (isTwoPane) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                ) {
                    CashierFilterHeader(
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        categories = uiState.categories,
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it }
                    )
                    ProductPosGrid(
                        products = filteredProducts,
                        cartQtyMap = cartQtyMap,
                        onAddToCart = onAddToCart,
                        onUpdateCartQty = onUpdateCartQty,
                        bottomPadding = 16.dp
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    CheckoutPanel(
                        cart = uiState.cart,
                        subtotal = uiState.cartSubtotal,
                        onUpdateCartQty = onUpdateCartQty,
                        onClearCart = onClearCart,
                        onCheckout = { cust, method, disc, paid ->
                            onCheckout(cust, method, disc, paid)
                        }
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    CashierFilterHeader(
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        categories = uiState.categories,
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it }
                    )
                    ProductPosGrid(
                        products = filteredProducts,
                        cartQtyMap = cartQtyMap,
                        onAddToCart = onAddToCart,
                        onUpdateCartQty = onUpdateCartQty,
                        bottomPadding = if (uiState.cart.isNotEmpty()) 96.dp else 16.dp
                    )
                }

                if (uiState.cart.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clickable { showCartSheet = true }
                            .testTag("open_cart_bar"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = stringResource(R.string.cd_cart_button),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${uiState.cartTotalItems} Item di Keranjang",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(
                                        text = "Ketuk untuk bayar & cetak struk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Text(
                                text = formatRupiah(uiState.cartSubtotal),
                                style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            if (showCartSheet) {
                BackHandler { showCartSheet = false }
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showCartSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    CheckoutPanel(
                        cart = uiState.cart,
                        subtotal = uiState.cartSubtotal,
                        onUpdateCartQty = onUpdateCartQty,
                        onClearCart = onClearCart,
                        onCheckout = { cust, method, disc, paid ->
                            showCartSheet = false
                            onCheckout(cust, method, disc, paid)
                        },
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CashierFilterHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Cari nama barang atau kode SKU...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.cd_search_clear))
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pos_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == "Semua",
                    onClick = { onSelectCategory("Semua") },
                    label = { Text("Semua") }
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory.equals(category, ignoreCase = true),
                    onClick = { onSelectCategory(category) },
                    label = { Text(category) }
                )
            }
        }
    }
}

@Composable
private fun ProductPosGrid(
    products: List<ProductEntity>,
    cartQtyMap: Map<Long, Int>,
    onAddToCart: (ProductEntity) -> Unit,
    onUpdateCartQty: (Long, Int) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp
) {
    if (products.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tidak ada barang yang cocok dengan pencarian.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 164.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(products, key = { it.id }) { product ->
            val inCartQty = cartQtyMap[product.id] ?: 0
            val outOfStock = product.stock <= 0
            val border = if (inCartQty > 0) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }

            Card(
                onClick = { onAddToCart(product) },
                enabled = !outOfStock,
                shape = MaterialTheme.shapes.medium,
                border = border,
                colors = CardDefaults.cardColors(
                    containerColor = if (inCartQty > 0) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("pos_product_card_${product.sku}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryAvatar(category = product.category, size = 32.dp)
                            Text(
                                text = product.sku,
                                style = MonoCellStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = when {
                                outOfStock -> MaterialTheme.colorScheme.errorContainer
                                product.isLowStock -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (outOfStock) "Habis" else "Stok ${product.stock}",
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    outOfStock -> MaterialTheme.colorScheme.onErrorContainer
                                    product.isLowStock -> MaterialTheme.colorScheme.onTertiaryContainer
                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.height(40.dp)
                    )

                    Text(
                        text = "${product.category} • /${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatRupiah(product.sellPrice),
                            style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize),
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (inCartQty > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateCartQty(product.id, inCartQty - 1) },
                                    modifier = Modifier.testTag("pos_minus_${product.sku}")
                                ) {
                                    Icon(
                                        Icons.Default.Remove,
                                        contentDescription = stringResource(R.string.cd_decrease_qty),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = inCartQty.toString(),
                                    style = MonoPriceStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                IconButton(
                                    onClick = { onUpdateCartQty(product.id, inCartQty + 1) },
                                    modifier = Modifier.testTag("pos_plus_${product.sku}")
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = stringResource(R.string.cd_increase_qty),
                                        modifier = Modifier.size(18.dp)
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

@Composable
private fun CheckoutPanel(
    cart: List<CartLine>,
    subtotal: Long,
    onUpdateCartQty: (Long, Int) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: (customerName: String, paymentMethod: String, discount: Long, paidAmount: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var customerName by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Tunai") }
    var discountText by remember { mutableStateOf("") }
    var paidText by remember { mutableStateOf("") }

    val discount = (discountText.filter { it.isDigit() }.toLongOrNull() ?: 0L).coerceIn(0L, subtotal)
    val total = (subtotal - discount).coerceAtLeast(0L)
    val paidAmount = if (paymentMethod == "Tunai") {
        paidText.filter { it.isDigit() }.toLongOrNull() ?: total
    } else {
        total
    }
    val change = (paidAmount - total).coerceAtLeast(0L)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PointOfSale, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pembayaran Kasir", style = MaterialTheme.typography.titleLarge)
            }
            if (cart.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kosongkan")
                }
            }
        }

        if (cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Pilih barang dari katalog untuk membuat transaksi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cart.forEach { line ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = line.product.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatRupiah(line.product.sellPrice)} x ${line.quantity}",
                                style = MonoCellStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onUpdateCartQty(line.product.id, line.quantity - 1) }) {
                            Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_qty), modifier = Modifier.size(18.dp))
                        }
                        Text(line.quantity.toString(), style = MonoPriceStyle)
                        IconButton(onClick = { onUpdateCartQty(line.product.id, line.quantity + 1) }) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_qty), modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = formatRupiah(line.lineTotal),
                            style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Pelanggan") },
                placeholder = { Text("Umum") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = discountText,
                onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Diskon (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Text("Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Tunai", "QRIS", "Transfer").forEach { method ->
                FilterChip(
                    selected = paymentMethod == method,
                    onClick = { paymentMethod = method },
                    label = { Text(method) }
                )
            }
        }

        if (paymentMethod == "Tunai") {
            OutlinedTextField(
                value = paidText,
                onValueChange = { paidText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Uang Diterima (Kosongkan = Uang Pas)") },
                placeholder = { Text(total.toString()) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_paid_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = paidText.isEmpty() || paidText.toLongOrNull() == total,
                        onClick = { paidText = total.toString() },
                        label = { Text("Uang Pas") }
                    )
                }
                items(listOf(20000L, 50000L, 100000L)) { preset ->
                    FilterChip(
                        selected = paidText.toLongOrNull() == preset,
                        onClick = { paidText = preset.toString() },
                        label = { Text(formatRupiah(preset)) }
                    )
                }
            }
        }

        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Total Tagihan", style = MaterialTheme.typography.titleMedium)
            Text(
                text = formatRupiah(total),
                style = MonoPriceStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (paymentMethod == "Tunai" && paidText.isNotBlank()) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Kembalian", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = formatRupiah(change),
                    style = MonoPriceStyle,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Button(
            onClick = {
                onCheckout(customerName, paymentMethod, discount, paidAmount)
            },
            enabled = paymentMethod != "Tunai" || paidAmount >= total,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("checkout_confirm_button")
        ) {
            Text("Selesaikan & Catat Struk")
        }
    }
}
