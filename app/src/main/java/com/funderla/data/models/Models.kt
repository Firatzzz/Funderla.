package com.funderla.data.models

enum class TransactionCategory(val label: String) {
    BELANJA("Belanja"),
    EDUKASI("Edukasi"),
    HIBURAN("Hiburan"),
    INVESTASI("Investasi"),
    TRANSPORT("Transport"),
    TAGIHAN("Tagihan"),
    TRANSFER("Transfer"),
    TOP_UP("Top Up")
}

enum class GoalColor {
    PINK,
    YELLOW,
    LIGHT_BLUE,
    TEAL
}

enum class QuickActionType(val title: String) {
    TRANSFER("Transfer"),
    TOP_UP("Top Up"),
    BAYAR("Bayar"),
    MINTA("Minta")
}

data class Transaction(
    val id: String,
    val title: String,
    val category: TransactionCategory,
    val dateLabel: String,
    val amount: Long,
    val isExpense: Boolean = true,
    val month: String = "Desember",
    val timestamp: Long = 0L
)

data class Bill(
    val id: String,
    val title: String,
    val dueDate: String,
    val amount: Long,
    val isPaid: Boolean = false,
    val serviceName: String = "Tagihan"
)

data class Goal(
    val id: String,
    val title: String,
    val savedAmount: Long,
    val targetAmount: Long,
    val color: GoalColor,
    val isShared: Boolean = false
) {
    val progressFraction: Float
        get() = if (targetAmount <= 0L) 0f else (savedAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100).toInt().coerceIn(0, 100)
}

data class Settings(
    val instantNotifications: Boolean = true,
    val pinEnabled: Boolean = false,
    val securityPin: String? = null,
    val darkMode: Boolean = false,
    val language: String = "Bahasa Indonesia",
    val userName: String = "Ahmad Fauzi",
    val profilePhotoPath: String? = null,
    val onboardingCompleted: Boolean = false
)

data class MoneyRequest(
    val id: String,
    val fromName: String,
    val amount: Long,
    val note: String,
    val dateLabel: String
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isUnread: Boolean = true
)

data class BarChartPoint(
    val label: String,
    val amount: Long,
    val category: TransactionCategory,
    // Human-readable day, e.g. "13 Des" / "13 Dec", used by the chart tooltip.
    val dateLabel: String = label,
    // Short weekday, e.g. "Kam" / "Thu".
    val weekdayLabel: String = ""
)

data class PersistedAppData(
    val balance: Long = 0L,
    val balanceHidden: Boolean = false,
    val monthlySpending: Long = 0L,
    val transactions: List<Transaction> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val sharedGoals: List<Goal> = emptyList(),
    val profileCompletion: Int = 80,
    val selectedInterests: Set<String> = setOf("Belanja", "Investasi"),
    val primaryPaymentEnabled: Boolean = true,
    val selectedMonth: String = "Desember",
    val chartBarsByMonth: Map<String, List<BarChartPoint>> = emptyMap(),
    val monthlySpendingByMonth: Map<String, Long> = emptyMap(),
    val moneyRequests: List<MoneyRequest> = emptyList(),
    val notifications: List<AppNotification> = emptyList()
)

data class AppState(
    val balance: Long = 0L,
    val balanceHidden: Boolean = false,
    val monthlySpending: Long = 0L,
    val transactions: List<Transaction> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val sharedGoals: List<Goal> = emptyList(),
    val settings: Settings = Settings(),
    val settingsLoaded: Boolean = false,
    val dataLoaded: Boolean = false,
    val profileCompletion: Int = 80,
    val selectedInterests: Set<String> = setOf("Belanja", "Investasi"),
    val primaryPaymentEnabled: Boolean = true,
    val selectedMonth: String = "Desember",
    val chartBarsByMonth: Map<String, List<BarChartPoint>> = emptyMap(),
    val monthlySpendingByMonth: Map<String, Long> = emptyMap(),
    val moneyRequests: List<MoneyRequest> = emptyList(),
    val notifications: List<AppNotification> = emptyList()
) {
    fun toPersistedData(): PersistedAppData = PersistedAppData(
        balance = balance,
        balanceHidden = balanceHidden,
        monthlySpending = monthlySpending,
        transactions = transactions,
        bills = bills,
        goals = goals,
        sharedGoals = sharedGoals,
        profileCompletion = profileCompletion,
        selectedInterests = selectedInterests,
        primaryPaymentEnabled = primaryPaymentEnabled,
        selectedMonth = selectedMonth,
        chartBarsByMonth = chartBarsByMonth,
        monthlySpendingByMonth = monthlySpendingByMonth,
        moneyRequests = moneyRequests,
        notifications = notifications
    )
}

fun formatRupiah(amount: Long): String {
    val isNegative = amount < 0
    val absDigits = kotlin.math.abs(amount).toString()
    val grouped = StringBuilder()
    var count = 0
    for (i in absDigits.length - 1 downTo 0) {
        grouped.append(absDigits[i])
        count++
        if (count % 3 == 0 && i != 0) {
            grouped.append('.')
        }
    }
    val formatted = grouped.reverse().toString()
    return if (isNegative) "-Rp $formatted" else "Rp $formatted"
}
