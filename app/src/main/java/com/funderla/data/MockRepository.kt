package com.funderla.data

import com.funderla.data.models.AppNotification
import com.funderla.data.models.AppState
import com.funderla.data.models.Settings

object MockRepository {

    val availableMonths = listOf("Desember", "November", "Oktober")

    fun createInitialState(settings: Settings = Settings(), settingsLoaded: Boolean = false): AppState {
        return AppState(
            balance = 0L,
            balanceHidden = false,
            monthlySpending = 0L,
            transactions = emptyList(),
            bills = emptyList(),
            goals = emptyList(),
            sharedGoals = emptyList(),
            settings = settings,
            settingsLoaded = settingsLoaded,
            profileCompletion = 80,
            selectedInterests = setOf("Belanja", "Investasi"),
            primaryPaymentEnabled = true,
            selectedMonth = "Desember",
            monthlySpendingByMonth = mapOf(
                "Desember" to 0L,
                "November" to 0L,
                "Oktober" to 0L
            ),
            moneyRequests = emptyList(),
            notifications = initialNotifications()
        )
    }

    private fun initialNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            title = "Selamat Datang di Funderla",
            message = "Mulai catat transaksi, tambah tagihan aktif, dan atur target tabunganmu.",
            timeLabel = "Baru saja",
            isUnread = true
        )
    )
}
