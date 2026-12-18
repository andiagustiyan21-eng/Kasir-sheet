package com.example

import com.example.data.local.ProductEntity
import com.example.data.spreadsheet.SpreadsheetEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpreadsheetEngineTest {

    @Test
    fun `xlsx export and re-import round trip preserves products`() = runTest {
        val products = listOf(
            ProductEntity(
                id = 1,
                sku = "BRG-001",
                name = "Kopi Susu Gula Aren",
                category = "Minuman",
                unit = "cup",
                buyPrice = 7000L,
                sellPrice = 15000L,
                stock = 25,
                minStock = 5,
                notes = "Dingin"
            ),
            ProductEntity(
                id = 2,
                sku = "BRG-002",
                name = "Roti & Keju",
                category = "Makanan",
                unit = "porsi",
                buyPrice = 8500L,
                sellPrice = 16000L,
                stock = 12,
                minStock = 4,
                notes = ""
            )
        )

        val out = ByteArrayOutputStream()
        SpreadsheetEngine.exportWorkbookXlsx(out, products, emptyList())
        val bytes = out.toByteArray()
        assertTrue(bytes.isNotEmpty())

        val parsed = SpreadsheetEngine.parseSpreadsheetStream(
            ByteArrayInputStream(bytes),
            "test.xlsx"
        ).getOrThrow()

        assertEquals(2, parsed.products.size)
        assertEquals("BRG-001", parsed.products[0].sku)
        assertEquals("Kopi Susu Gula Aren", parsed.products[0].name)
        assertEquals(7000L, parsed.products[0].buyPrice)
        assertEquals(15000L, parsed.products[0].sellPrice)
        assertEquals(25, parsed.products[0].stock)

        assertEquals("BRG-002", parsed.products[1].sku)
        assertEquals("Roti & Keju", parsed.products[1].name)
        assertEquals(16000L, parsed.products[1].sellPrice)
    }

    @Test
    fun `semicolon csv with rupiah formatting parses cleanly`() = runTest {
        val csv = "\uFEFFKode Barang;Nama Barang;Kategori;Harga Modal;Harga Jual;Stok\n" +
            "SKU-10;Teh Manis;Minuman;Rp 2.000;Rp 5.000;40\n"
        val parsed = SpreadsheetEngine.parseSpreadsheetStream(
            ByteArrayInputStream(csv.toByteArray(Charsets.UTF_8)),
            "barang.csv"
        ).getOrThrow()

        assertEquals(1, parsed.products.size)
        assertEquals("SKU-10", parsed.products[0].sku)
        assertEquals("Teh Manis", parsed.products[0].name)
        assertEquals(2000L, parsed.products[0].buyPrice)
        assertEquals(5000L, parsed.products[0].sellPrice)
        assertEquals(40, parsed.products[0].stock)
    }

    @Test
    fun `google sheet url normalizes to csv export url`() {
        val input = "https://docs.google.com/spreadsheets/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/edit?gid=98765#gid=98765"
        val normalized = SpreadsheetEngine.normalizeGoogleSheetUrl(input)
        assertEquals(
            "https://docs.google.com/spreadsheets/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/export?format=csv&gid=98765",
            normalized
        )
    }
}
