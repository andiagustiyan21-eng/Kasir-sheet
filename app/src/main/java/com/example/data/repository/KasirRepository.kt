package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.ProductEntity
import com.example.data.local.SyncLogEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionItemEntity
import com.example.data.local.TransactionWithItems
import com.example.data.preferences.StorePreferences
import com.example.data.preferences.StoreSettings
import com.example.data.spreadsheet.ImportedProductCandidate
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CartLine(
    val product: ProductEntity,
    val quantity: Int
) {
    val lineTotal: Long get() = product.sellPrice * quantity
    val lineProfit: Long get() = (product.sellPrice - product.buyPrice) * quantity
}

class KasirRepository(
    private val db: AppDatabase,
    private val preferences: StorePreferences
) {
    private val productDao = db.productDao()
    private val transactionDao = db.transactionDao()
    private val syncLogDao = db.syncLogDao()

    val productsFlow: Flow<List<ProductEntity>> = productDao.observeAllProducts()
    val transactionsFlow: Flow<List<TransactionWithItems>> = transactionDao.observeAllTransactions()
    val syncLogsFlow: Flow<List<SyncLogEntity>> = syncLogDao.observeSyncLogs()
    val settingsFlow: Flow<StoreSettings> = preferences.settingsFlow

    suspend fun getProductsSnapshot(): List<ProductEntity> = productDao.getAllProductsOnce()
    suspend fun getTransactionsSnapshot(): List<TransactionWithItems> = transactionDao.getAllTransactionsOnce()

    suspend fun upsertProduct(product: ProductEntity): Result<Unit> {
        return try {
            val cleanSku = product.sku.trim().uppercase(Locale.ROOT)
            require(cleanSku.isNotBlank()) { "Kode/SKU barang wajib diisi." }
            require(product.name.isNotBlank()) { "Nama barang wajib diisi." }
            val existingBySku = productDao.findBySku(cleanSku)
            if (existingBySku != null && existingBySku.id != product.id) {
                return Result.failure(IllegalArgumentException("Kode SKU '$cleanSku' sudah digunakan oleh ${existingBySku.name}."))
            }
            val finalProduct = product.copy(
                sku = cleanSku,
                name = product.name.trim(),
                category = product.category.trim().ifBlank { "Umum" },
                unit = product.unit.trim().ifBlank { "pcs" },
                notes = product.notes.trim(),
                updatedAt = System.currentTimeMillis()
            )
            productDao.insertProduct(finalProduct)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adjustStock(productId: Long, delta: Int) {
        productDao.adjustStock(productId, delta, System.currentTimeMillis())
    }

    suspend fun deleteProduct(productId: Long) {
        productDao.deleteProductById(productId)
    }

    suspend fun completeSale(
        cartLines: List<CartLine>,
        customerName: String,
        paymentMethod: String,
        discount: Long,
        paidAmount: Long
    ): Result<TransactionWithItems> {
        if (cartLines.isEmpty()) {
            return Result.failure(IllegalArgumentException("Keranjang masih kosong."))
        }
        return try {
            val createdTx = db.withTransaction {
                val now = System.currentTimeMillis()
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val countToday = transactionDao.getTransactionCountSince(startOfDay) + 1
                val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date(now))
                val receiptNo = "TRX-$datePart-${String.format(Locale.US, "%03d", countToday)}"

                val subtotal = cartLines.sumOf { it.lineTotal }
                val safeDiscount = discount.coerceIn(0L, subtotal)
                val totalAmount = (subtotal - safeDiscount).coerceAtLeast(0L)
                val rawProfit = cartLines.sumOf { it.lineProfit } - safeDiscount
                val effectivePaid = if (paymentMethod == "Tunai") paidAmount.coerceAtLeast(totalAmount) else totalAmount
                val change = (effectivePaid - totalAmount).coerceAtLeast(0L)

                val txEntity = TransactionEntity(
                    receiptNo = receiptNo,
                    customerName = customerName.trim().ifBlank { "Umum" },
                    paymentMethod = paymentMethod,
                    totalItems = cartLines.sumOf { it.quantity },
                    subtotal = subtotal,
                    discount = safeDiscount,
                    totalAmount = totalAmount,
                    paidAmount = effectivePaid,
                    changeAmount = change,
                    profitAmount = rawProfit,
                    createdAt = now
                )
                val txId = transactionDao.insertTransaction(txEntity)

                val itemEntities = cartLines.map { line ->
                    productDao.deductStock(line.product.id, line.quantity, now)
                    TransactionItemEntity(
                        transactionId = txId,
                        productId = line.product.id,
                        sku = line.product.sku,
                        productName = line.product.name,
                        unitPrice = line.product.sellPrice,
                        buyPrice = line.product.buyPrice,
                        quantity = line.quantity,
                        lineTotal = line.lineTotal
                    )
                }
                transactionDao.insertTransactionItems(itemEntities)

                TransactionWithItems(
                    transaction = txEntity.copy(id = txId),
                    items = itemEntities
                )
            }
            Result.success(createdTx)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importProducts(
        candidates: List<ImportedProductCandidate>,
        replaceAll: Boolean,
        syncType: String,
        sourceName: String
    ): Result<Int> {
        return try {
            val now = System.currentTimeMillis()
            db.withTransaction {
                if (replaceAll) {
                    productDao.deleteAllProducts()
                }
                candidates.forEach { cand ->
                    val cleanSku = cand.sku.trim().uppercase(Locale.ROOT)
                    val existing = if (replaceAll) null else productDao.findBySku(cleanSku)
                    val entity = ProductEntity(
                        id = existing?.id ?: 0L,
                        sku = cleanSku,
                        name = cand.name.trim(),
                        category = cand.category.trim().ifBlank { "Umum" },
                        unit = cand.unit.trim().ifBlank { "pcs" },
                        buyPrice = cand.buyPrice,
                        sellPrice = cand.sellPrice,
                        stock = cand.stock,
                        minStock = cand.minStock,
                        notes = cand.notes,
                        updatedAt = now
                    )
                    productDao.insertProduct(entity)
                }
                syncLogDao.insertLog(
                    SyncLogEntity(
                        syncType = syncType,
                        sourceName = sourceName,
                        rowCount = candidates.size,
                        summary = if (replaceAll) "Ganti katalog (${candidates.size} barang)" else "Sinkronisasi (${candidates.size} barang)",
                        createdAt = now
                    )
                )
            }
            Result.success(candidates.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordExportLog(syncType: String, fileName: String, rowCount: Int, summary: String) {
        syncLogDao.insertLog(
            SyncLogEntity(
                syncType = syncType,
                sourceName = fileName,
                rowCount = rowCount,
                summary = summary,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateStoreProfile(name: String, subtitle: String) {
        preferences.updateStoreProfile(name, subtitle)
    }

    suspend fun saveGoogleSheetUrl(url: String) {
        preferences.updateGoogleSheetSync(url, System.currentTimeMillis())
    }

    suspend fun updateThemePreset(preset: com.example.data.preferences.AppThemePreset) {
        preferences.updateThemePreset(preset)
    }

    suspend fun updateDarkMode(mode: com.example.data.preferences.AppDarkMode) {
        preferences.updateDarkMode(mode)
    }

    suspend fun updateOfflineOnly(offlineOnly: Boolean) {
        preferences.updateOfflineOnly(offlineOnly)
    }

    suspend fun seedStarterCatalog(): Int {
        val now = System.currentTimeMillis()
        val starter = listOf(
            ProductEntity(sku = "BRG-001", name = "Kopi Susu Gula Aren", category = "Minuman", unit = "cup", buyPrice = 7000, sellPrice = 15000, stock = 32, minStock = 8, notes = "Best seller harian", updatedAt = now),
            ProductEntity(sku = "BRG-002", name = "Roti Bakar Cokelat Keju", category = "Makanan", unit = "porsi", buyPrice = 8500, sellPrice = 16000, stock = 18, minStock = 5, notes = "Topping keju parut", updatedAt = now),
            ProductEntity(sku = "BRG-003", name = "Air Mineral 600ml", category = "Minuman", unit = "btl", buyPrice = 2200, sellPrice = 4000, stock = 48, minStock = 12, notes = "Rak pendingin", updatedAt = now),
            ProductEntity(sku = "BRG-004", name = "Teh Tarik Dingin", category = "Minuman", unit = "cup", buyPrice = 5500, sellPrice = 12000, stock = 4, minStock = 6, notes = "Stok perlu restock", updatedAt = now),
            ProductEntity(sku = "BRG-005", name = "Keripik Singkong Pedas", category = "Snack", unit = "bks", buyPrice = 6000, sellPrice = 10000, stock = 24, minStock = 6, notes = "Kemasan 150gr", updatedAt = now),
            ProductEntity(sku = "BRG-006", name = "Pulpen Gel Hitam 0.5", category = "ATK", unit = "pcs", buyPrice = 2500, sellPrice = 5000, stock = 40, minStock = 10, notes = "Etalase depan", updatedAt = now)
        )
        return importProducts(
            candidates = starter.map {
                ImportedProductCandidate(it.sku, it.name, it.category, it.unit, it.buyPrice, it.sellPrice, it.stock, it.minStock, it.notes)
            },
            replaceAll = false,
            syncType = "TEMPLATE",
            sourceName = "Template Katalog Toko"
        ).getOrDefault(0)
    }
}
