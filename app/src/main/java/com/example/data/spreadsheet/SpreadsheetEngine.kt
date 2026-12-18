package com.example.data.spreadsheet

import android.util.Xml
import com.example.data.local.ProductEntity
import com.example.data.local.TransactionWithItems
import com.example.utils.formatDateTime
import com.example.utils.formatShortDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

enum class SheetTab(val title: String) {
    PRODUCTS("Data Barang"),
    TRANSACTIONS("Transaksi Kasir"),
    DAILY_SUMMARY("Ringkasan Harian")
}

data class ImportedProductCandidate(
    val sku: String,
    val name: String,
    val category: String,
    val unit: String,
    val buyPrice: Long,
    val sellPrice: Long,
    val stock: Int,
    val minStock: Int,
    val notes: String
)

data class SpreadsheetParseResult(
    val headers: List<String>,
    val rawRows: List<List<String>>,
    val products: List<ImportedProductCandidate>,
    val sourceLabel: String
)

data class DailySummaryRow(
    val dateKey: String,
    val dateLabel: String,
    val transactionCount: Int,
    val itemsSold: Int,
    val revenue: Long,
    val costOfGoods: Long,
    val profit: Long
)

object SpreadsheetEngine {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun buildDailySummaries(transactions: List<TransactionWithItems>): List<DailySummaryRow> {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))
        return transactions
            .groupBy { dayFmt.format(Date(it.transaction.createdAt)) }
            .entries
            .sortedByDescending { it.key }
            .map { (key, list) ->
                val sampleMillis = list.first().transaction.createdAt
                val totalRev = list.sumOf { it.transaction.totalAmount }
                val totalProfit = list.sumOf { it.transaction.profitAmount }
                val totalItems = list.sumOf { it.transaction.totalItems }
                val totalCost = (totalRev - totalProfit).coerceAtLeast(0L)
                DailySummaryRow(
                    dateKey = key,
                    dateLabel = labelFmt.format(Date(sampleMillis)),
                    transactionCount = list.size,
                    itemsSold = totalItems,
                    revenue = totalRev,
                    costOfGoods = totalCost,
                    profit = totalProfit
                )
            }
    }

    suspend fun exportWorkbookXlsx(
        outputStream: OutputStream,
        products: List<ProductEntity>,
        transactions: List<TransactionWithItems>
    ) = withContext(Dispatchers.IO) {
        val summaries = buildDailySummaries(transactions)

        val productRows = buildList<List<CellValue>> {
            add(
                listOf(
                    CellValue.Text("No"),
                    CellValue.Text("SKU / Kode"),
                    CellValue.Text("Nama Barang"),
                    CellValue.Text("Kategori"),
                    CellValue.Text("Satuan"),
                    CellValue.Text("Harga Modal"),
                    CellValue.Text("Harga Jual"),
                    CellValue.Text("Laba / Unit"),
                    CellValue.Text("Margin (%)"),
                    CellValue.Text("Stok"),
                    CellValue.Text("Stok Min"),
                    CellValue.Text("Nilai Aset Modal"),
                    CellValue.Text("Status Stok"),
                    CellValue.Text("Catatan")
                )
            )
            products.forEachIndexed { idx, p ->
                add(
                    listOf(
                        CellValue.Num((idx + 1).toLong()),
                        CellValue.Text(p.sku),
                        CellValue.Text(p.name),
                        CellValue.Text(p.category),
                        CellValue.Text(p.unit),
                        CellValue.Num(p.buyPrice),
                        CellValue.Num(p.sellPrice),
                        CellValue.Num(p.profitPerUnit),
                        CellValue.Num(p.marginPercent.toLong()),
                        CellValue.Num(p.stock.toLong()),
                        CellValue.Num(p.minStock.toLong()),
                        CellValue.Num(p.stockAssetValue),
                        CellValue.Text(if (p.stock <= 0) "Habis" else if (p.isLowStock) "Menipis" else "Aman"),
                        CellValue.Text(p.notes)
                    )
                )
            }
        }

        val txRows = buildList<List<CellValue>> {
            add(
                listOf(
                    CellValue.Text("No"),
                    CellValue.Text("No Struk"),
                    CellValue.Text("Tanggal & Jam"),
                    CellValue.Text("Pelanggan"),
                    CellValue.Text("Metode Bayar"),
                    CellValue.Text("Jumlah Item"),
                    CellValue.Text("Subtotal"),
                    CellValue.Text("Diskon"),
                    CellValue.Text("Total Bayar"),
                    CellValue.Text("Dibayar"),
                    CellValue.Text("Kembalian"),
                    CellValue.Text("Laba"),
                    CellValue.Text("Rincian Barang")
                )
            )
            transactions.forEachIndexed { idx, tw ->
                val tx = tw.transaction
                val itemSummary = tw.items.joinToString("; ") { "${it.productName} x${it.quantity}" }
                add(
                    listOf(
                        CellValue.Num((idx + 1).toLong()),
                        CellValue.Text(tx.receiptNo),
                        CellValue.Text(formatDateTime(tx.createdAt)),
                        CellValue.Text(tx.customerName),
                        CellValue.Text(tx.paymentMethod),
                        CellValue.Num(tx.totalItems.toLong()),
                        CellValue.Num(tx.subtotal),
                        CellValue.Num(tx.discount),
                        CellValue.Num(tx.totalAmount),
                        CellValue.Num(tx.paidAmount),
                        CellValue.Num(tx.changeAmount),
                        CellValue.Num(tx.profitAmount),
                        CellValue.Text(itemSummary)
                    )
                )
            }
        }

        val summaryRows = buildList<List<CellValue>> {
            add(
                listOf(
                    CellValue.Text("Tanggal"),
                    CellValue.Text("Jumlah Transaksi"),
                    CellValue.Text("Total Item Terjual"),
                    CellValue.Text("Total Omzet"),
                    CellValue.Text("Estimasi Modal"),
                    CellValue.Text("Laba Bersih")
                )
            )
            summaries.forEach { row ->
                add(
                    listOf(
                        CellValue.Text(row.dateLabel),
                        CellValue.Num(row.transactionCount.toLong()),
                        CellValue.Num(row.itemsSold.toLong()),
                        CellValue.Num(row.revenue),
                        CellValue.Num(row.costOfGoods),
                        CellValue.Num(row.profit)
                    )
                )
            }
        }

        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", buildWorksheetXml(productRows, listOf(6, 14, 28, 16, 10, 15, 15, 15, 12, 10, 10, 18, 14, 24)))
            writeZipEntry(zip, "xl/worksheets/sheet2.xml", buildWorksheetXml(txRows, listOf(6, 20, 20, 16, 14, 12, 15, 13, 15, 15, 15, 15, 36)))
            writeZipEntry(zip, "xl/worksheets/sheet3.xml", buildWorksheetXml(summaryRows, listOf(18, 18, 18, 18, 18, 18)))
        }
    }

    suspend fun exportCsv(
        outputStream: OutputStream,
        sheetTab: SheetTab,
        products: List<ProductEntity>,
        transactions: List<TransactionWithItems>
    ) = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel reads Indonesian formatting cleanly
        sb.append('\uFEFF')

        when (sheetTab) {
            SheetTab.PRODUCTS -> {
                sb.appendLine(csvRow("SKU", "Nama Barang", "Kategori", "Satuan", "Harga Modal", "Harga Jual", "Stok", "Stok Minimum", "Catatan", "Diperbarui"))
                products.forEach { p ->
                    sb.appendLine(
                        csvRow(
                            p.sku,
                            p.name,
                            p.category,
                            p.unit,
                            p.buyPrice.toString(),
                            p.sellPrice.toString(),
                            p.stock.toString(),
                            p.minStock.toString(),
                            p.notes,
                            formatShortDate(p.updatedAt)
                        )
                    )
                }
            }

            SheetTab.TRANSACTIONS -> {
                sb.appendLine(csvRow("No Struk", "Tanggal", "Pelanggan", "Metode", "Item", "Subtotal", "Diskon", "Total", "Dibayar", "Kembali", "Laba", "Rincian"))
                transactions.forEach { tw ->
                    val tx = tw.transaction
                    val itemsStr = tw.items.joinToString("; ") { "${it.productName} x${it.quantity}" }
                    sb.appendLine(
                        csvRow(
                            tx.receiptNo,
                            formatDateTime(tx.createdAt),
                            tx.customerName,
                            tx.paymentMethod,
                            tx.totalItems.toString(),
                            tx.subtotal.toString(),
                            tx.discount.toString(),
                            tx.totalAmount.toString(),
                            tx.paidAmount.toString(),
                            tx.changeAmount.toString(),
                            tx.profitAmount.toString(),
                            itemsStr
                        )
                    )
                }
            }

            SheetTab.DAILY_SUMMARY -> {
                val summaries = buildDailySummaries(transactions)
                sb.appendLine(csvRow("Tanggal", "Transaksi", "Item Terjual", "Omzet", "Modal", "Laba"))
                summaries.forEach { s ->
                    sb.appendLine(
                        csvRow(
                            s.dateLabel,
                            s.transactionCount.toString(),
                            s.itemsSold.toString(),
                            s.revenue.toString(),
                            s.costOfGoods.toString(),
                            s.profit.toString()
                        )
                    )
                }
            }
        }

        outputStream.write(sb.toString().toByteArray(Charsets.UTF_8))
        outputStream.flush()
    }

    suspend fun parseSpreadsheetStream(
        inputStream: InputStream,
        fileName: String
    ): Result<SpreadsheetParseResult> = withContext(Dispatchers.IO) {
        try {
            val bytes = inputStream.readBytes()
            if (bytes.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("File spreadsheet kosong."))
            }

            val isZipXlsx = bytes.size >= 4 &&
                bytes[0] == 0x50.toByte() &&
                bytes[1] == 0x4B.toByte()

            val grid = if (isZipXlsx) {
                parseXlsxBytes(bytes)
            } else {
                parseDelimitedText(String(bytes, Charsets.UTF_8))
            }

            if (grid.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Tidak ditemukan baris data pada file."))
            }

            val result = mapGridToProducts(grid, fileName)
            if (result.products.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Kolom nama barang tidak terbaca. Pastikan baris pertama berisi header seperti: SKU, Nama Barang, Kategori, Harga Modal, Harga Jual, Stok.")
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Gagal membaca file spreadsheet: ${e.localizedMessage ?: "Format tidak didukung"}"))
        }
    }

    suspend fun fetchGoogleSheetCsv(rawUrl: String): Result<SpreadsheetParseResult> = withContext(Dispatchers.IO) {
        try {
            val exportUrl = normalizeGoogleSheetUrl(rawUrl)
                ?: return@withContext Result.failure(IllegalArgumentException("Link Google Sheet tidak valid. Gunakan URL Google Sheets atau file CSV."))

            val request = Request.Builder()
                .url(exportUrl)
                .header("User-Agent", "KasirSheet-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Gagal mengunduh Google Sheet (HTTP ${response.code}). Pastikan akses link disetel ke 'Siapa saja yang memiliki link dapat melihat'.")
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank() || body.trimStart().startsWith("<!DOCTYPE html", ignoreCase = true) || body.trimStart().startsWith("<html", ignoreCase = true)) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Google Sheet meminta login. Ubah setelan Bagikan menjadi 'Siapa saja yang memiliki link dapat melihat' atau Publikasikan sebagai CSV.")
                    )
                }

                val grid = parseDelimitedText(body)
                if (grid.isEmpty()) {
                    return@withContext Result.failure(IllegalArgumentException("Spreadsheet Google Sheets kosong."))
                }
                val result = mapGridToProducts(grid, "Google Sheets")
                if (result.products.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Data barang tidak ditemukan. Pastikan sheet memiliki header kolom seperti Nama Barang, Harga Jual, Stok.")
                    )
                }
                Result.success(result)
            }
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Koneksi gagal: ${e.localizedMessage ?: "Periksa internet dan URL Google Sheet"}"))
        }
    }

    fun normalizeGoogleSheetUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return null
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return null

        val sheetIdRegex = Regex("""/spreadsheets/d/([a-zA-Z0-9_-]+)""")
        val match = sheetIdRegex.find(trimmed)
        if (match != null) {
            val id = match.groupValues[1]
            val gidMatch = Regex("""gid=(\d+)""").find(trimmed)
            val gid = gidMatch?.groupValues?.get(1) ?: "0"
            return if (trimmed.contains("/pub")) {
                if (trimmed.contains("output=csv")) trimmed
                else "https://docs.google.com/spreadsheets/d/$id/pub?output=csv&gid=$gid"
            } else {
                "https://docs.google.com/spreadsheets/d/$id/export?format=csv&gid=$gid"
            }
        }
        return trimmed
    }

    private fun mapGridToProducts(grid: List<List<String>>, sourceLabel: String): SpreadsheetParseResult {
        val nonEmptyGrid = grid.filter { row -> row.any { it.isNotBlank() } }
        if (nonEmptyGrid.isEmpty()) {
            return SpreadsheetParseResult(emptyList(), emptyList(), emptyList(), sourceLabel)
        }

        val headers = nonEmptyGrid.first().map { it.trim() }
        val normalizedHeaders = headers.map { it.lowercase(Locale.ROOT).replace("_", " ").trim() }

        fun findCol(vararg keywords: String): Int {
            for (kw in keywords) {
                val idx = normalizedHeaders.indexOfFirst { it == kw || it.contains(kw) }
                if (idx >= 0) return idx
            }
            return -1
        }

        val skuIdx = findCol("sku", "kode barang", "kode", "code", "barcode")
        val nameIdx = findCol("nama barang", "nama produk", "nama", "barang", "produk", "name", "item", "product")
        val catIdx = findCol("kategori", "category", "jenis", "grup")
        val unitIdx = findCol("satuan", "unit", "uom")
        val buyIdx = findCol("harga modal", "harga beli", "modal", "hpp", "beli", "buy", "cost")
        val sellIdx = findCol("harga jual", "harga", "jual", "sell", "price")
        val stockIdx = findCol("stok min", "min stok") // check stock below excluding minStock
        val actualStockIdx = normalizedHeaders.indexOfFirst {
            (it == "stok" || it == "stock" || it == "qty" || it == "jumlah" || it == "sisa") ||
                (it.contains("stok") && !it.contains("min") && !it.contains("status") && !it.contains("nilai"))
        }
        val minStockIdx = findCol("stok min", "min stok", "min_stock", "minimal", "minimum")
        val notesIdx = findCol("catatan", "keterangan", "notes", "note")

        val dataRows = if (nameIdx >= 0 || skuIdx >= 0 || sellIdx >= 0) nonEmptyGrid.drop(1) else nonEmptyGrid
        val effectiveNameIdx = if (nameIdx >= 0) nameIdx else if (skuIdx == 0 && headers.size > 1) 1 else 0

        val products = mutableListOf<ImportedProductCandidate>()
        dataRows.forEachIndexed { rowIndex, row ->
            val rawName = row.getOrNull(effectiveNameIdx)?.trim().orEmpty()
            if (rawName.isBlank()) return@forEachIndexed

            val rawSku = row.getOrNull(skuIdx)?.trim().orEmpty()
            val sku = rawSku.ifBlank { "BRG-${String.format(Locale.US, "%03d", rowIndex + 1)}" }
            val category = row.getOrNull(catIdx)?.trim().orEmpty().ifBlank { "Umum" }
            val unit = row.getOrNull(unitIdx)?.trim().orEmpty().ifBlank { "pcs" }
            val buyPrice = parsePrice(row.getOrNull(buyIdx))
            val sellPrice = parsePrice(row.getOrNull(sellIdx))
            val stock = parseIntSafe(row.getOrNull(if (actualStockIdx >= 0) actualStockIdx else stockIdx), 0)
            val minStock = parseIntSafe(row.getOrNull(minStockIdx), 5)
            val notes = row.getOrNull(notesIdx)?.trim().orEmpty()

            products.add(
                ImportedProductCandidate(
                    sku = sku,
                    name = rawName,
                    category = category,
                    unit = unit,
                    buyPrice = buyPrice,
                    sellPrice = if (sellPrice > 0L) sellPrice else buyPrice,
                    stock = stock.coerceAtLeast(0),
                    minStock = minStock.coerceAtLeast(0),
                    notes = notes
                )
            )
        }

        return SpreadsheetParseResult(
            headers = headers,
            rawRows = dataRows,
            products = products,
            sourceLabel = sourceLabel
        )
    }

    private fun parsePrice(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        var cleaned = raw.trim()
            .replace("Rp", "", ignoreCase = true)
            .replace("IDR", "", ignoreCase = true)
            .replace(" ", "")
        // Handle decimal like 15000.00 or 15000,00 vs thousand separator 15.000
        if (Regex("""^\d+\.\d{1,2}$""").matches(cleaned)) {
            return cleaned.toDoubleOrNull()?.toLong() ?: 0L
        }
        cleaned = cleaned.replace(".", "").replace(",", "")
        return cleaned.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    }

    private fun parseIntSafe(raw: String?, fallback: Int): Int {
        if (raw.isNullOrBlank()) return fallback
        val cleaned = raw.trim().replace(",", ".")
        return cleaned.toDoubleOrNull()?.toInt() ?: fallback
    }

    private fun parseDelimitedText(rawText: String): List<List<String>> {
        val text = rawText.removePrefix("\uFEFF")
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val firstLine = lines.first()
        val delimiter = when {
            firstLine.count { it == ';' } > firstLine.count { it == ',' } &&
                firstLine.count { it == ';' } >= firstLine.count { it == '\t' } -> ';'
            firstLine.count { it == '\t' } > firstLine.count { it == ',' } -> '\t'
            else -> ','
        }

        return lines.map { parseCsvLine(it, delimiter) }
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun parseXlsxBytes(bytes: ByteArray): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetBytes = entries["xl/worksheets/sheet1.xml"]
            ?: entries.entries.firstOrNull { it.key.startsWith("xl/worksheets/sheet") && it.key.endsWith(".xml") }?.value
            ?: return emptyList()

        return parseWorksheetXml(sheetBytes, sharedStrings)
    }

    private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
        val strings = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var event = parser.eventType
        var inSi = false
        val currentSi = StringBuilder()
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "si") {
                        inSi = true
                        currentSi.clear()
                    } else if (inSi && parser.name == "t") {
                        currentSi.append(parser.nextText())
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "si" && inSi) {
                        strings.add(currentSi.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return strings
    }

    private fun parseWorksheetXml(xmlBytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
        var event = parser.eventType
        var currentRow: MutableList<String>? = null
        var currentColIndex = -1
        var currentCellType = ""
        var inInlineIs = false

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> currentRow = mutableListOf()
                        "c" -> {
                            val ref = parser.getAttributeValue(null, "r") ?: ""
                            currentColIndex = columnIndexFromCellRef(ref)
                            currentCellType = parser.getAttributeValue(null, "t") ?: ""
                        }
                        "is" -> inInlineIs = true
                        "v" -> {
                            val rawVal = parser.nextText()
                            val decoded = when (currentCellType) {
                                "s" -> rawVal.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: ""
                                else -> rawVal
                            }
                            setCellAt(currentRow, currentColIndex, decoded)
                        }
                        "t" -> if (inInlineIs) {
                            setCellAt(currentRow, currentColIndex, parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "is" -> inInlineIs = false
                        "row" -> {
                            currentRow?.let { if (it.any { cell -> cell.isNotBlank() }) rows.add(it) }
                            currentRow = null
                        }
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun setCellAt(row: MutableList<String>?, colIndex: Int, value: String) {
        if (row == null) return
        val idx = if (colIndex >= 0) colIndex else row.size
        while (row.size <= idx) {
            row.add("")
        }
        row[idx] = value
    }

    private fun columnIndexFromCellRef(ref: String): Int {
        if (ref.isBlank()) return -1
        var result = 0
        for (ch in ref) {
            if (ch in 'A'..'Z') {
                result = result * 26 + (ch - 'A' + 1)
            } else if (ch in 'a'..'z') {
                result = result * 26 + (ch - 'a' + 1)
            } else {
                break
            }
        }
        return result - 1
    }

    private fun csvRow(vararg cols: String): String {
        return cols.joinToString(",") { value ->
            val needsQuote = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains(';')
            if (needsQuote) "\"${value.replace("\"", "\"\"")}\"" else value
        }
    }

    private sealed interface CellValue {
        data class Text(val value: String) : CellValue
        data class Num(val value: Long) : CellValue
    }

    private fun writeZipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun buildWorksheetXml(rows: List<List<CellValue>>, colWidths: List<Int>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("<cols>")
        colWidths.forEachIndexed { idx, w ->
            val colNum = idx + 1
            sb.append("""<col min="$colNum" max="$colNum" width="$w" customWidth="1"/>""")
        }
        sb.append("</cols>")
        sb.append("<sheetData>")
        rows.forEachIndexed { rIdx, row ->
            val rowNum = rIdx + 1
            sb.append("""<row r="$rowNum">""")
            row.forEachIndexed { cIdx, cell ->
                val ref = "${colLetter(cIdx)}$rowNum"
                val styleIdx = if (rIdx == 0) "1" else if (cell is CellValue.Num) "2" else "0"
                when (cell) {
                    is CellValue.Text -> {
                        sb.append("""<c r="$ref" t="inlineStr" s="$styleIdx"><is><t>${escapeXml(cell.value)}</t></is></c>""")
                    }
                    is CellValue.Num -> {
                        sb.append("""<c r="$ref" s="$styleIdx"><v>${cell.value}</v></c>""")
                    }
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun colLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.append(('A'.code + (n % 26)).toChar())
            n = (n / 26) - 1
        }
        return sb.reverse().toString()
    }

    private fun escapeXml(raw: String): String {
        return buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&apos;")
                    else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') append(ch)
                }
            }
        }
    }

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Data Barang" sheetId="1" r:id="rId1"/>
    <sheet name="Transaksi Kasir" sheetId="2" r:id="rId2"/>
    <sheet name="Ringkasan Harian" sheetId="3" r:id="rId3"/>
  </sheets>
</workbook>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
  <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0F6B4E"/></patternFill></fill>
  </fills>
  <borders count="1">
    <border><left/><right/><top/><bottom/><diagonal/></border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="3">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
    <xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
  </cellXfs>
</styleSheet>"""
}
