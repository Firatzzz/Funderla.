package com.funderla.data.models

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val monthNames = listOf(
    "januari", "februari", "maret", "april", "mei", "juni",
    "juli", "agustus", "september", "oktober", "november", "desember"
)

private val monthNamesEnglish = listOf(
    "january", "february", "march", "april", "may", "june",
    "july", "august", "september", "october", "november", "december"
)

private val yearPattern = Regex("""(?:19|20)\d{2}""")
private val idTimestampPattern = Regex("""(\d{13,})$""")
private const val MIN_VALID_MILLIS = 1_483_228_800_000L // 2017-01-01
private const val MAX_VALID_MILLIS = 4_102_444_800_000L // 2100-01-01

/**
 * Legacy transactions were stored without a timestamp, but their id still contains the
 * moment they were created (for example `tx_1765594200123`). Recovering it keeps old
 * history, charts, and PDF exports on the real transaction date.
 */
private fun Transaction.timestampFromId(): Long? {
    val value = idTimestampPattern.find(id)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: return null
    return value.takeIf { it in MIN_VALID_MILLIS..MAX_VALID_MILLIS }
}

private fun Transaction.hasExactTime(): Boolean =
    timestamp > 0L || timestampFromId() != null

/** Returns a 0-based month index for the app's Indonesian month keys, or -1 when unknown. */
fun monthIndexOf(month: String): Int {
    val normalized = month.trim().lowercase(Locale.ROOT)
    val idIndex = monthNames.indexOf(normalized)
    if (idIndex >= 0) return idIndex
    return monthNamesEnglish.indexOf(normalized)
}

/**
 * Resolves the real moment a transaction happened. New transactions carry a timestamp,
 * older ones recover it from their id, and the remaining legacy records fall back to the
 * month/day information available on them.
 */
fun Transaction.occurredAtMillis(): Long {
    if (timestamp > 0L) return timestamp
    timestampFromId()?.let { return it }

    val now = Calendar.getInstance()
    val calendar = Calendar.getInstance().apply {
        timeInMillis = now.timeInMillis
        val monthIndex = monthIndexOf(month)
        if (monthIndex >= 0) set(Calendar.MONTH, monthIndex)
        val parsedDay = dateLabel.filter { it.isDigit() }.take(2).toIntOrNull()
        if (parsedDay != null) {
            set(Calendar.DAY_OF_MONTH, parsedDay.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
        }
        // Keep the real year when an older record still stores it in its label.
        yearPattern.find(dateLabel)?.value?.toIntOrNull()?.let { set(Calendar.YEAR, it) }
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

/** Assigns a concrete timestamp to legacy transactions so exports keep their real day. */
fun Transaction.ensureTimestamp(): Transaction =
    if (timestamp > 0L) this else copy(timestamp = occurredAtMillis())

fun Transaction.dayOfMonth(): Int =
    Calendar.getInstance().apply { timeInMillis = occurredAtMillis() }.get(Calendar.DAY_OF_MONTH)

fun Transaction.formattedDate(english: Boolean, withYear: Boolean = false): String {
    val locale = if (english) Locale.ENGLISH else Locale("id", "ID")
    val pattern = if (withYear) "dd MMM yyyy" else "dd MMM"
    return SimpleDateFormat(pattern, locale).format(Date(occurredAtMillis()))
}

/**
 * Returns the recorded time for transactions that carry a real timestamp.
 * Legacy records only know their day, so they intentionally return an empty value
 * instead of showing a made-up time.
 */
fun Transaction.formattedTime(): String =
    if (hasExactTime()) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(occurredAtMillis()))
    } else {
        ""
    }

/**
 * Builds one bar per day that actually has spending in the selected month.
 * Only the most recent [maxBars] active days are kept so the chart stays readable.
 * Each point also carries the explicit day/weekday so the chart can show the real date.
 */
fun dailySpendingBars(
    transactions: List<Transaction>,
    month: String,
    maxBars: Int = 8,
    english: Boolean = false
): List<BarChartPoint> {
    val locale = if (english) Locale.ENGLISH else Locale("id", "ID")
    val dateFormatter = SimpleDateFormat("d MMM", locale)
    val weekdayFormatter = SimpleDateFormat("EEE", locale)

    val perDay = transactions
        .filter { it.month == month && it.isExpense && it.amount > 0L }
        .groupBy { it.dayOfMonth() }
        .map { (day, dayTransactions) ->
            val referenceDate = Date(
                dayTransactions.minOf { it.occurredAtMillis() }
            )
            BarChartPoint(
                label = day.toString(),
                amount = dayTransactions.sumOf { it.amount },
                category = dayTransactions.maxByOrNull { it.amount }?.category
                    ?: TransactionCategory.BELANJA,
                dateLabel = dateFormatter.format(referenceDate),
                weekdayLabel = weekdayFormatter.format(referenceDate)
            )
        }
        .sortedBy { it.label.toIntOrNull() ?: 0 }

    return if (perDay.size <= maxBars) perDay else perDay.takeLast(maxBars)
}
