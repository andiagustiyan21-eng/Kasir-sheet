package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ProductEntity
import com.example.data.local.SyncLogEntity
import com.example.data.local.TransactionWithItems
import com.example.data.preferences.AppDarkMode
import com.example.data.preferences.AppThemePreset
import com.example.data.preferences.StorePreferences
import com.example.data.preferences.StoreSettings
import com.example.data.repository.CartLine
import com.example.data.repository.KasirRepository
import com.example.data.spreadsheet.DailySummaryRow
import com.example.data.spreadsheet.SheetTab
import com.example.data.spreadsheet.SpreadsheetEngine
import com.example.data.spreadsheet.SpreadsheetParseResult
import com.example.utils.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppDestination(val route: String) {
    POS("pos"),
    INVENTORY("inventory"),
    SHEET("sheet"),
    REPORT("report")
}

enum class SortDirection { ASC, DESC }

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class ShareFile(val uri: Uri, val mimeType: String, val title: String) : UiEvent
    data class ShareReceiptText(val text: String) : UiEvent
}

data class KasirUiState(
    val products: List<ProductEntity> = emptyList(),
    val transactions: List<TransactionWithItems> = emptyList(),
    val dailySummaries: List<DailySummaryRow> = emptyList(),
    val syncLogs: List<SyncLogEntity> = emptyList(),
    val settings: StoreSettings = StoreSettings(),
    val cart: List<CartLine> = emptyList(),
    val categories: List<String> = emptyList(),
    val latestReceipt: TransactionWithItems? = null,
    val importPreview: SpreadsheetParseResult? = null,
    val isBusy: Boolean = false,
    val isDeviceOnline: Boolean = true
) {
    val cartTotalItems: Int get() = cart.sumOf { it.quantity }
    val cartSubtotal: Long get() = cart.sumOf { it.lineTotal }
    val lowStockProducts: List<ProductEntity> get() = products.filter { it.isLowStock }
    val totalAssetValue: Long get() = products.sumOf { it.stockAssetValue }
    val totalStockUnits: Int get() = products.sumOf { it.stock.coerceAtLeast(0) }
    val isEffectiveOffline: Boolean get() = settings.offlineOnly || !isDeviceOnline
}

class KasirViewModel(
    private val repository: KasirRepository,
    private val appContext: Context
) : ViewModel() {

    private val _cartQuantities = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val _latestReceipt = MutableStateFlow<TransactionWithItems?>(null)
    private val _importPreview = MutableStateFlow<SpreadsheetParseResult?>(null)
    private val _isBusy = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<KasirUiState> = combine(
        repository.productsFlow,
        repository.transactionsFlow,
        repository.syncLogsFlow,
        repository.settingsFlow,
        _cartQuantities,
        _latestReceipt,
        _importPreview,
        _isBusy,
        NetworkMonitor.observeOnlineStatus(appContext)
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val products = values[0] as List<ProductEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[1] as List<TransactionWithItems>
        @Suppress("UNCHECKED_CAST")
        val syncLogs = values[2] as List<SyncLogEntity>
        val settings = values[3] as StoreSettings
        @Suppress("UNCHECKED_CAST")
        val cartMap = values[4] as Map<Long, Int>
        val receipt = values[5] as TransactionWithItems?
        val preview = values[6] as SpreadsheetParseResult?
        val busy = values[7] as Boolean
        val deviceOnline = values[8] as Boolean

        val productById = products.associateBy { it.id }
        val cartLines = cartMap.mapNotNull { (pid, qty) ->
            val prod = productById[pid]
            if (prod != null && qty > 0) CartLine(prod, qty.coerceAtMost(prod.stock.coerceAtLeast(1))) else null
        }

        val categories = products.map { it.category }.distinct().sorted()
        val summaries = SpreadsheetEngine.buildDailySummaries(transactions)

        KasirUiState(
            products = products,
            transactions = transactions,
            dailySummaries = summaries,
            syncLogs = syncLogs,
            settings = settings,
            cart = cartLines,
            categories = categories,
            latestReceipt = receipt,
            importPreview = preview,
            isBusy = busy,
            isDeviceOnline = deviceOnline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = KasirUiState()
    )

    // --- Cart Operations ---

    fun addToCart(product: ProductEntity) {
        if (product.stock <= 0) {
            emitMessage("Stok '${product.name}' habis. Tambah stok di tab Barang.")
            return
        }
        val current = _cartQuantities.value[product.id] ?: 0
        if (current >= product.stock) {
            emitMessage("Stok maksimal '${product.name}' (${product.stock} ${product.unit}) tercapai.")
            return
        }
        _cartQuantities.value = _cartQuantities.value.toMutableMap().apply {
            put(product.id, current + 1)
        }
    }

    fun updateCartQuantity(productId: Long, newQty: Int) {
        val product = uiState.value.products.find { it.id == productId } ?: return
        _cartQuantities.value = _cartQuantities.value.toMutableMap().apply {
            if (newQty <= 0) {
                remove(productId)
            } else {
                put(productId, newQty.coerceAtMost(product.stock.coerceAtLeast(1)))
            }
        }
    }

    fun clearCart() {
        _cartQuantities.value = emptyMap()
    }

    fun checkout(
        customerName: String,
        paymentMethod: String,
        discount: Long,
        paidAmount: Long
    ) {
        val currentCart = uiState.value.cart
        if (currentCart.isEmpty()) {
            emitMessage("Keranjang masih kosong.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.completeSale(
                cartLines = currentCart,
                customerName = customerName,
                paymentMethod = paymentMethod,
                discount = discount,
                paidAmount = paidAmount
            )
            _isBusy.value = false
            result.onSuccess { tx ->
                clearCart()
                _latestReceipt.value = tx
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Gagal menyimpan transaksi.")
            }
        }
    }

    fun dismissLatestReceipt() {
        _latestReceipt.value = null
    }

    fun shareReceiptText(tx: TransactionWithItems) {
        val storeName = uiState.value.settings.storeName
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("in", "ID"))
        val sb = StringBuilder()
        sb.appendLine("=== $storeName ===")
        sb.appendLine("No: ${tx.transaction.receiptNo}")
        sb.appendLine("Tgl: ${sdf.format(Date(tx.transaction.createdAt))}")
        sb.appendLine("Pelanggan: ${tx.transaction.customerName}")
        sb.appendLine("Metode: ${tx.transaction.paymentMethod}")
        sb.appendLine("------------------------")
        tx.items.forEach { item ->
            sb.appendLine("${item.productName}")
            sb.appendLine("  ${item.quantity} x Rp ${item.unitPrice} = Rp ${item.lineTotal}")
        }
        sb.appendLine("------------------------")
        if (tx.transaction.discount > 0L) {
            sb.appendLine("Subtotal: Rp ${tx.transaction.subtotal}")
            sb.appendLine("Diskon: -Rp ${tx.transaction.discount}")
        }
        sb.appendLine("TOTAL: Rp ${tx.transaction.totalAmount}")
        sb.appendLine("Bayar: Rp ${tx.transaction.paidAmount}")
        sb.appendLine("Kembali: Rp ${tx.transaction.changeAmount}")
        sb.appendLine("Terima kasih telah berbelanja!")
        viewModelScope.launch {
            _events.emit(UiEvent.ShareReceiptText(sb.toString()))
        }
    }

    // --- Product / Inventory Operations ---

    fun saveProduct(product: ProductEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.upsertProduct(product)
            res.onSuccess {
                emitMessage("Barang '${product.name}' tersimpan.")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Gagal menyimpan barang.")
            }
        }
    }

    fun adjustStock(productId: Long, delta: Int) {
        viewModelScope.launch {
            repository.adjustStock(productId, delta)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            emitMessage("'${product.name}' dihapus.")
        }
    }

    fun generateNextSku(): String {
        val products = uiState.value.products
        val maxNum = products.mapNotNull { p ->
            Regex("""(\d+)$""").find(p.sku)?.groupValues?.get(1)?.toIntOrNull()
        }.maxOrNull() ?: products.size
        return "BRG-${String.format(Locale.US, "%03d", maxNum + 1)}"
    }

    fun loadStarterTemplate() {
        viewModelScope.launch {
            _isBusy.value = true
            val count = repository.seedStarterCatalog()
            _isBusy.value = false
            emitMessage("$count contoh barang berhasil ditambahkan ke katalog & sheet.")
        }
    }

    // --- Spreadsheet Export / Import / Google Sheets ---

    fun exportXlsxToUri(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val products = repository.getProductsSnapshot()
                val transactions = repository.getTransactionsSnapshot()
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        SpreadsheetEngine.exportWorkbookXlsx(out, products, transactions)
                    } ?: error("Tidak dapat membuka lokasi file.")
                }
                repository.recordExportLog(
                    syncType = "EXPORT_XLSX",
                    fileName = "KasirSheet_Workbook.xlsx",
                    rowCount = products.size + transactions.size,
                    summary = "Ekspor Excel (.xlsx) 3 sheet"
                )
                emitMessage("Workbook Excel (.xlsx) berhasil disimpan!")
            } catch (e: Exception) {
                emitMessage("Gagal ekspor Excel: ${e.localizedMessage ?: "Kesalahan file"}")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun exportCsvToUri(uri: Uri, sheetTab: SheetTab) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val products = repository.getProductsSnapshot()
                val transactions = repository.getTransactionsSnapshot()
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        SpreadsheetEngine.exportCsv(out, sheetTab, products, transactions)
                    } ?: error("Tidak dapat membuka lokasi file.")
                }
                repository.recordExportLog(
                    syncType = "EXPORT_CSV",
                    fileName = "KasirSheet_${sheetTab.name.lowercase(Locale.US)}.csv",
                    rowCount = if (sheetTab == SheetTab.PRODUCTS) products.size else transactions.size,
                    summary = "Ekspor CSV (${sheetTab.title})"
                )
                emitMessage("File CSV (${sheetTab.title}) berhasil disimpan!")
            } catch (e: Exception) {
                emitMessage("Gagal ekspor CSV: ${e.localizedMessage ?: "Kesalahan file"}")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun shareWorkbookXlsx() {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val products = repository.getProductsSnapshot()
                val transactions = repository.getTransactionsSnapshot()
                val file = withContext(Dispatchers.IO) {
                    val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                    val outFile = File(dir, "KasirSheet_$stamp.xlsx")
                    FileOutputStream(outFile).use { fos ->
                        SpreadsheetEngine.exportWorkbookXlsx(fos, products, transactions)
                    }
                    outFile
                }
                val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                repository.recordExportLog(
                    syncType = "EXPORT_XLSX",
                    fileName = file.name,
                    rowCount = products.size + transactions.size,
                    summary = "Bagikan Excel (.xlsx)"
                )
                _events.emit(
                    UiEvent.ShareFile(
                        uri = uri,
                        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        title = "Bagikan Excel KasirSheet"
                    )
                )
            } catch (e: Exception) {
                emitMessage("Gagal menyiapkan file bagikan: ${e.localizedMessage ?: "Kesalahan"}")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun inspectImportUri(uri: Uri, displayName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = withContext(Dispatchers.IO) {
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    SpreadsheetEngine.parseSpreadsheetStream(stream, displayName)
                } ?: Result.failure(IllegalArgumentException("Tidak dapat membuka file yang dipilih."))
            }
            _isBusy.value = false
            result.onSuccess { parsed ->
                _importPreview.value = parsed
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Gagal membaca file.")
            }
        }
    }

    fun syncGoogleSheetUrl(rawUrl: String) {
        val state = uiState.value
        if (state.settings.offlineOnly) {
            emitMessage("Mode Offline Penuh sedang aktif. Matikan di Pengaturan untuk sinkronisasi Google Sheets.")
            return
        }
        if (!state.isDeviceOnline && !NetworkMonitor.isCurrentlyOnline(appContext)) {
            emitMessage("Perangkat sedang offline. Gunakan Ekspor/Impor Excel (.xlsx/.csv) yang berjalan penuh tanpa internet.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = SpreadsheetEngine.fetchGoogleSheetCsv(rawUrl)
            _isBusy.value = false
            result.onSuccess { parsed ->
                repository.saveGoogleSheetUrl(rawUrl)
                _importPreview.value = parsed
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Gagal terhubung ke Google Sheets.")
            }
        }
    }

    fun confirmImport(replaceAll: Boolean) {
        val preview = _importPreview.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val syncType = if (preview.sourceLabel == "Google Sheets") "GOOGLE_SHEET" else "IMPORT_FILE"
            val res = repository.importProducts(
                candidates = preview.products,
                replaceAll = replaceAll,
                syncType = syncType,
                sourceName = preview.sourceLabel
            )
            _isBusy.value = false
            _importPreview.value = null
            res.onSuccess { count ->
                emitMessage("$count barang berhasil disinkronkan dari ${preview.sourceLabel}!")
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Gagal menyimpan hasil impor.")
            }
        }
    }

    fun dismissImportPreview() {
        _importPreview.value = null
    }

    fun updateStoreProfile(name: String, subtitle: String) {
        viewModelScope.launch {
            repository.updateStoreProfile(name, subtitle)
            emitMessage("Profil toko diperbarui.")
        }
    }

    fun setThemePreset(preset: AppThemePreset) {
        viewModelScope.launch {
            repository.updateThemePreset(preset)
        }
    }

    fun setDarkMode(mode: AppDarkMode) {
        viewModelScope.launch {
            repository.updateDarkMode(mode)
        }
    }

    fun toggleLightDark(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) AppDarkMode.LIGHT else AppDarkMode.DARK
        setDarkMode(next)
    }

    fun setOfflineOnly(offlineOnly: Boolean) {
        viewModelScope.launch {
            repository.updateOfflineOnly(offlineOnly)
            emitMessage(
                if (offlineOnly) "Mode Offline Penuh aktif — semua data & Excel berjalan lokal di perangkat."
                else "Sinkronisasi online diizinkan saat internet tersedia."
            )
        }
    }

    private fun emitMessage(msg: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appCtx = context.applicationContext
                    val db = AppDatabase.getInstance(appCtx)
                    val prefs = StorePreferences(appCtx)
                    val repo = KasirRepository(db, prefs)
                    return KasirViewModel(repo, appCtx) as T
                }
            }
        }
    }
}
