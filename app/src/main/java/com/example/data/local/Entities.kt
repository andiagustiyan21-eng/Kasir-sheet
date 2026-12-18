package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "products",
    indices = [Index(value = ["sku"], unique = true)]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sku: String,
    val name: String,
    val category: String,
    val unit: String = "pcs",
    val buyPrice: Long = 0L,
    val sellPrice: Long = 0L,
    val stock: Int = 0,
    val minStock: Int = 5,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val profitPerUnit: Long get() = (sellPrice - buyPrice).coerceAtLeast(0L)
    val marginPercent: Int
        get() = if (sellPrice > 0L) (((sellPrice - buyPrice) * 100.0) / sellPrice).toInt() else 0
    val stockAssetValue: Long get() = buyPrice * stock.coerceAtLeast(0)
    val stockRetailValue: Long get() = sellPrice * stock.coerceAtLeast(0)
    val isLowStock: Boolean get() = stock <= minStock
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val receiptNo: String,
    val customerName: String = "Umum",
    val paymentMethod: String = "Tunai",
    val totalItems: Int = 0,
    val subtotal: Long = 0L,
    val discount: Long = 0L,
    val totalAmount: Long = 0L,
    val paidAmount: Long = 0L,
    val changeAmount: Long = 0L,
    val profitAmount: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["transactionId"])]
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val transactionId: Long,
    val productId: Long,
    val sku: String,
    val productName: String,
    val unitPrice: Long,
    val buyPrice: Long,
    val quantity: Int,
    val lineTotal: Long
)

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val items: List<TransactionItemEntity>
)

@Entity(tableName = "sync_logs")
data class SyncLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val syncType: String,
    val sourceName: String,
    val rowCount: Int,
    val summary: String,
    val createdAt: Long = System.currentTimeMillis()
)
