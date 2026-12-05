package com.funderla.data

import com.funderla.data.models.AppNotification
import com.funderla.data.models.AppState
import com.funderla.data.models.BarChartPoint
import com.funderla.data.models.Bill
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.Settings
import com.funderla.data.models.Transaction
import com.funderla.data.models.TransactionCategory

object MockRepository {

    val availableMonths = listOf("Desember", "November", "Oktober")

    fun createInitialState(settings: Settings = Settings()): AppState {
        return AppState(
            balance = 12_450_000L,
            balanceHidden = false,
            monthlySpending = 3_120_000L,
            transactions = initialTransactions(),
            bills = initialBills(),
            goals = initialGoals(),
            sharedGoals = initialSharedGoals(),
            settings = settings,
            profileCompletion = 80,
            selectedInterests = setOf("Belanja", "Investasi"),
            primaryPaymentEnabled = true,
            selectedMonth = "Desember",
            chartBarsByMonth = initialChartBars(),
            monthlySpendingByMonth = mapOf(
                "Desember" to 3_120_000L,
                "November" to 2_840_000L,
                "Oktober" to 3_480_000L
            ),
            moneyRequests = emptyList(),
            notifications = initialNotifications()
        )
    }

    private fun initialTransactions(): List<Transaction> = listOf(
        Transaction(
            id = "tx_1",
            title = "Kopi Pagi",
            category = TransactionCategory.HIBURAN,
            dateLabel = "28 Des",
            amount = 25_000L,
            isExpense = true,
            month = "Desember"
        ),
        Transaction(
            id = "tx_2",
            title = "Belanja Bulanan",
            category = TransactionCategory.BELANJA,
            dateLabel = "27 Des",
            amount = 450_000L,
            isExpense = true,
            month = "Desember"
        ),
        Transaction(
            id = "tx_3",
            title = "Transportasi",
            category = TransactionCategory.TRANSPORT,
            dateLabel = "13 Des",
            amount = 50_000L,
            isExpense = true,
            month = "Desember"
        ),
        Transaction(
            id = "tx_4",
            title = "Kursus Desain UI",
            category = TransactionCategory.EDUKASI,
            dateLabel = "24 Nov",
            amount = 320_000L,
            isExpense = true,
            month = "November"
        ),
        Transaction(
            id = "tx_5",
            title = "Reksa Dana Pasar Uang",
            category = TransactionCategory.INVESTASI,
            dateLabel = "18 Nov",
            amount = 500_000L,
            isExpense = true,
            month = "November"
        ),
        Transaction(
            id = "tx_6",
            title = "Tiket Bioskop",
            category = TransactionCategory.HIBURAN,
            dateLabel = "19 Okt",
            amount = 90_000L,
            isExpense = true,
            month = "Oktober"
        ),
        Transaction(
            id = "tx_7",
            title = "Belanja Elektronik",
            category = TransactionCategory.BELANJA,
            dateLabel = "11 Okt",
            amount = 780_000L,
            isExpense = true,
            month = "Oktober"
        )
    )

    private fun initialBills(): List<Bill> = listOf(
        Bill(
            id = "bill_1",
            title = "Tagihan Listrik",
            dueDate = "tenggat 10 Des 2026",
            amount = 120_000L,
            isPaid = false,
            serviceName = "Listrik"
        ),
        Bill(
            id = "bill_2",
            title = "BPJS Kesehatan",
            dueDate = "tenggat 15 Des 2026",
            amount = 150_000L,
            isPaid = false,
            serviceName = "BPJS"
        ),
        Bill(
            id = "bill_3",
            title = "Internet & TV Kabel",
            dueDate = "tenggat 20 Des 2026",
            amount = 450_000L,
            isPaid = false,
            serviceName = "Internet"
        )
    )

    private fun initialGoals(): List<Goal> = listOf(
        Goal(
            id = "goal_1",
            title = "Beli Laptop Baru",
            savedAmount = 8_000_000L,
            targetAmount = 10_000_000L,
            color = GoalColor.PINK,
            isShared = false
        ),
        Goal(
            id = "goal_2",
            title = "Dana Darurat",
            savedAmount = 4_000_000L,
            targetAmount = 10_000_000L,
            color = GoalColor.YELLOW,
            isShared = false
        ),
        Goal(
            id = "goal_3",
            title = "Liburan Akhir Tahun",
            savedAmount = 1_500_000L,
            targetAmount = 10_000_000L,
            color = GoalColor.LIGHT_BLUE,
            isShared = false
        )
    )

    private fun initialSharedGoals(): List<Goal> = listOf(
        Goal(
            id = "shared_1",
            title = "Dana Liburan Keluarga",
            savedAmount = 5_400_000L,
            targetAmount = 9_000_000L,
            color = GoalColor.TEAL,
            isShared = true
        ),
        Goal(
            id = "shared_2",
            title = "Patungan Hadiah Ibu",
            savedAmount = 1_700_000L,
            targetAmount = 2_000_000L,
            color = GoalColor.PINK,
            isShared = true
        )
    )

    private fun initialChartBars(): Map<String, List<BarChartPoint>> = mapOf(
        "Desember" to listOf(
            BarChartPoint("M1", 210_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M2", 340_000L, TransactionCategory.BELANJA),
            BarChartPoint("M3", 480_000L, TransactionCategory.EDUKASI),
            BarChartPoint("M4", 290_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M5", 640_000L, TransactionCategory.BELANJA),
            BarChartPoint("M6", 460_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M7", 390_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M8", 310_000L, TransactionCategory.EDUKASI)
        ),
        "November" to listOf(
            BarChartPoint("M1", 180_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M2", 290_000L, TransactionCategory.BELANJA),
            BarChartPoint("M3", 320_000L, TransactionCategory.EDUKASI),
            BarChartPoint("M4", 540_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M5", 420_000L, TransactionCategory.BELANJA),
            BarChartPoint("M6", 310_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M7", 450_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M8", 330_000L, TransactionCategory.EDUKASI)
        ),
        "Oktober" to listOf(
            BarChartPoint("M1", 260_000L, TransactionCategory.BELANJA),
            BarChartPoint("M2", 410_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M3", 380_000L, TransactionCategory.EDUKASI),
            BarChartPoint("M4", 520_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M5", 690_000L, TransactionCategory.BELANJA),
            BarChartPoint("M6", 440_000L, TransactionCategory.HIBURAN),
            BarChartPoint("M7", 430_000L, TransactionCategory.INVESTASI),
            BarChartPoint("M8", 350_000L, TransactionCategory.EDUKASI)
        )
    )

    private fun initialNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            title = "Promo Hemat 20%",
            message = "Gunakan promo transaksi pertamamu untuk bayar tagihan listrik atau internet.",
            timeLabel = "10 menit lalu",
            isUnread = true
        ),
        AppNotification(
            id = "notif_2",
            title = "Pengingat Tagihan",
            message = "Tagihan Listrik Rp 120.000 jatuh tempo 10 Des 2026.",
            timeLabel = "2 jam lalu",
            isUnread = true
        ),
        AppNotification(
            id = "notif_3",
            title = "Target Laptop Hampir Tercapai",
            message = "Tabungan Beli Laptop Baru sudah mencapai 80%!",
            timeLabel = "Kemarin",
            isUnread = false
        )
    )
}
