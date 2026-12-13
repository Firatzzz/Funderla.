package com.funderla

import com.funderla.data.models.Transaction
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.dailySpendingBars
import com.funderla.data.models.formattedDate
import com.funderla.data.models.formattedTime
import com.funderla.data.models.occurredAtMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TransactionDateUtilsTest {

    private fun millisOf(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 12,
        minute: Int = 0
    ): Long = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun expense(
        id: String,
        millis: Long,
        amount: Long,
        month: String = "Desember"
    ): Transaction = Transaction(
        id = id,
        title = "Transaksi",
        category = TransactionCategory.TRANSFER,
        dateLabel = "Hari Ini",
        amount = amount,
        isExpense = true,
        month = month,
        timestamp = millis
    )

    @Test
    fun `legacy transaction recovers real date and time from its id`() {
        val millis = millisOf(2026, Calendar.DECEMBER, 2, hour = 10, minute = 30)
        val tx = Transaction(
            id = "tx_$millis",
            title = "Jajan",
            category = TransactionCategory.TRANSFER,
            dateLabel = "Today",
            amount = 9_000L,
            month = "Desember",
            timestamp = 0L
        )

        assertEquals(millis, tx.occurredAtMillis())
        assertEquals("02 Des 2026", tx.formattedDate(english = false, withYear = true))
        assertEquals("10:30", tx.formattedTime())
    }

    @Test
    fun `legacy transaction without id timestamp falls back to stored day`() {
        val tx = Transaction(
            id = "legacy-1",
            title = "Lama",
            category = TransactionCategory.BELANJA,
            dateLabel = "05 Nov 2025",
            amount = 15_000L,
            month = "November",
            timestamp = 0L
        )

        val calendar = Calendar.getInstance().apply { timeInMillis = tx.occurredAtMillis() }
        assertEquals(2025, calendar.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, calendar.get(Calendar.MONTH))
        assertEquals(5, calendar.get(Calendar.DAY_OF_MONTH))
        assertEquals("05 Nov 2025", tx.formattedDate(english = false, withYear = true))
        assertTrue(tx.formattedTime().isEmpty())
    }

    @Test
    fun `daily bars follow the real transaction days`() {
        val transactions = listOf(
            expense("tx_${millisOf(2026, Calendar.DECEMBER, 2, 10)}", millisOf(2026, Calendar.DECEMBER, 2, 10), 9_000L),
            expense("tx_${millisOf(2026, Calendar.DECEMBER, 2, 11)}", millisOf(2026, Calendar.DECEMBER, 2, 11), 1_000L),
            expense("tx_${millisOf(2026, Calendar.DECEMBER, 13, 9)}", millisOf(2026, Calendar.DECEMBER, 13, 9), 3_000L),
            Transaction(
                id = "tx_${millisOf(2026, Calendar.DECEMBER, 13, 8)}",
                title = "Top Up",
                category = TransactionCategory.TOP_UP,
                dateLabel = "Hari Ini",
                amount = 50_000L,
                isExpense = false,
                month = "Desember",
                timestamp = millisOf(2026, Calendar.DECEMBER, 13, 8)
            )
        )

        val bars = dailySpendingBars(transactions, "Desember")

        assertEquals(2, bars.size)
        assertEquals(listOf("2", "13"), bars.map { it.label })
        assertEquals(listOf(10_000L, 3_000L), bars.map { it.amount })
        assertEquals(listOf("2 Des", "13 Des"), bars.map { it.dateLabel })
        assertTrue(bars.all { it.weekdayLabel.isNotBlank() })
    }

    @Test
    fun `daily bars keep only the latest active days`() {
        val transactions = (1..10).map { day ->
            val millis = millisOf(2026, Calendar.DECEMBER, day)
            expense("tx_$millis", millis, day * 1_000L)
        }

        val bars = dailySpendingBars(transactions, "Desember", maxBars = 3)

        assertEquals(listOf("8", "9", "10"), bars.map { it.label })
    }
}
