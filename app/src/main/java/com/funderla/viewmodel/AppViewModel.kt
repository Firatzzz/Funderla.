package com.funderla.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funderla.data.MockRepository
import com.funderla.data.SettingsRepository
import com.funderla.data.models.AppNotification
import com.funderla.data.models.AppState
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.MoneyRequest
import com.funderla.data.models.Transaction
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MockRepository.createInitialState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { savedSettings ->
                _uiState.update { it.copy(settings = savedSettings) }
            }
        }
    }

    fun toggleBalanceHidden() {
        _uiState.update { it.copy(balanceHidden = !it.balanceHidden) }
    }

    fun selectMonth(month: String) {
        _uiState.update { state ->
            val monthTotal = state.monthlySpendingByMonth[month] ?: state.monthlySpending
            state.copy(
                selectedMonth = month,
                monthlySpending = monthTotal
            )
        }
    }

    fun transferOrPay(
        title: String,
        amount: Long,
        category: TransactionCategory = TransactionCategory.TRANSFER
    ): Boolean {
        if (amount <= 0L) {
            emitMessage("Nominal harus lebih dari Rp 0")
            return false
        }
        val current = _uiState.value
        if (amount > current.balance) {
            emitMessage("Saldo tidak cukup")
            return false
        }

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = title.ifBlank { category.label },
            category = category,
            dateLabel = "Hari Ini",
            amount = amount,
            isExpense = true,
            month = "Desember"
        )

        _uiState.update { state ->
            val updatedDesSpending = (state.monthlySpendingByMonth["Desember"] ?: state.monthlySpending) + amount
            val updatedSpendingMap = state.monthlySpendingByMonth.toMutableMap().apply {
                put("Desember", updatedDesSpending)
            }
            val updatedBarsMap = state.chartBarsByMonth.toMutableMap()
            val desBars = updatedBarsMap["Desember"]?.toMutableList()
            if (!desBars.isNullOrEmpty()) {
                val last = desBars.last()
                desBars[desBars.lastIndex] = last.copy(amount = last.amount + amount)
                updatedBarsMap["Desember"] = desBars
            }
            state.copy(
                balance = state.balance - amount,
                monthlySpending = if (state.selectedMonth == "Desember") updatedDesSpending else state.monthlySpending,
                monthlySpendingByMonth = updatedSpendingMap,
                chartBarsByMonth = updatedBarsMap,
                transactions = listOf(newTx) + state.transactions
            )
        }
        emitMessage("${newTx.title} sebesar ${formatRupiah(amount)} berhasil")
        return true
    }

    fun topUp(amount: Long, source: String = "Transfer Bank"): Boolean {
        if (amount <= 0L) {
            emitMessage("Nominal Top Up harus lebih dari Rp 0")
            return false
        }
        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "Top Up ($source)",
            category = TransactionCategory.TOP_UP,
            dateLabel = "Hari Ini",
            amount = amount,
            isExpense = false,
            month = "Desember"
        )
        _uiState.update { state ->
            state.copy(
                balance = state.balance + amount,
                transactions = listOf(newTx) + state.transactions
            )
        }
        emitMessage("Top Up ${formatRupiah(amount)} berhasil ditambahkan")
        return true
    }

    fun requestMoney(fromName: String, amount: Long, note: String): Boolean {
        if (amount <= 0L) {
            emitMessage("Nominal permintaan harus lebih dari Rp 0")
            return false
        }
        val cleanName = fromName.ifBlank { "Kontak Funderla" }
        val request = MoneyRequest(
            id = "req_${System.currentTimeMillis()}",
            fromName = cleanName,
            amount = amount,
            note = note.ifBlank { "Permintaan dana" },
            dateLabel = "Baru saja"
        )
        val notif = AppNotification(
            id = "notif_${System.currentTimeMillis()}",
            title = "Permintaan Dana Terkirim",
            message = "Meminta ${formatRupiah(amount)} kepada $cleanName (${request.note}).",
            timeLabel = "Baru saja",
            isUnread = true
        )
        _uiState.update { state ->
            state.copy(
                moneyRequests = listOf(request) + state.moneyRequests,
                notifications = listOf(notif) + state.notifications
            )
        }
        emitMessage("Permintaan dana ${formatRupiah(amount)} ke $cleanName terkirim")
        return true
    }

    fun payBill(billId: String): Boolean {
        val current = _uiState.value
        val bill = current.bills.find { it.id == billId } ?: return false
        if (bill.isPaid) {
            emitMessage("${bill.title} sudah lunas")
            return false
        }
        if (bill.amount > current.balance) {
            emitMessage("Saldo tidak cukup")
            return false
        }

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = bill.title,
            category = TransactionCategory.TAGIHAN,
            dateLabel = "Hari Ini",
            amount = bill.amount,
            isExpense = true,
            month = "Desember"
        )

        _uiState.update { state ->
            val updatedDesSpending = (state.monthlySpendingByMonth["Desember"] ?: state.monthlySpending) + bill.amount
            val updatedSpendingMap = state.monthlySpendingByMonth.toMutableMap().apply {
                put("Desember", updatedDesSpending)
            }
            state.copy(
                balance = state.balance - bill.amount,
                monthlySpending = if (state.selectedMonth == "Desember") updatedDesSpending else state.monthlySpending,
                monthlySpendingByMonth = updatedSpendingMap,
                bills = state.bills.map { if (it.id == billId) it.copy(isPaid = true) else it },
                transactions = listOf(newTx) + state.transactions
            )
        }
        emitMessage("${bill.title} berhasil dibayar (${formatRupiah(bill.amount)})")
        return true
    }

    fun addFundToGoal(goalId: String, amount: Long): Boolean {
        if (amount <= 0L) {
            emitMessage("Nominal tabungan harus lebih dari Rp 0")
            return false
        }
        val current = _uiState.value
        if (amount > current.balance) {
            emitMessage("Saldo tidak cukup")
            return false
        }
        val targetGoal = current.goals.find { it.id == goalId }
            ?: current.sharedGoals.find { it.id == goalId }
            ?: return false

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "Tabungan: ${targetGoal.title}",
            category = TransactionCategory.INVESTASI,
            dateLabel = "Hari Ini",
            amount = amount,
            isExpense = true,
            month = "Desember"
        )

        _uiState.update { state ->
            state.copy(
                balance = state.balance - amount,
                goals = state.goals.map {
                    if (it.id == goalId) {
                        it.copy(savedAmount = (it.savedAmount + amount).coerceAtMost(it.targetAmount))
                    } else it
                },
                sharedGoals = state.sharedGoals.map {
                    if (it.id == goalId) {
                        it.copy(savedAmount = (it.savedAmount + amount).coerceAtMost(it.targetAmount))
                    } else it
                },
                transactions = listOf(newTx) + state.transactions
            )
        }
        emitMessage("Berhasil menambah ${formatRupiah(amount)} ke ${targetGoal.title}")
        return true
    }

    fun addNewGoal(title: String, targetAmount: Long, isShared: Boolean) {
        if (title.isBlank() || targetAmount <= 0L) {
            emitMessage("Lengkapi nama target dan nominal target")
            return
        }
        val newGoal = Goal(
            id = "goal_${System.currentTimeMillis()}",
            title = title.trim(),
            savedAmount = 0L,
            targetAmount = targetAmount,
            color = if (isShared) GoalColor.TEAL else GoalColor.PINK,
            isShared = isShared
        )
        _uiState.update { state ->
            if (isShared) {
                state.copy(sharedGoals = state.sharedGoals + newGoal)
            } else {
                state.copy(goals = state.goals + newGoal)
            }
        }
        emitMessage("Target \"${newGoal.title}\" ditambahkan")
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val updated = state.selectedInterests.toMutableSet()
            if (updated.contains(interest)) {
                updated.remove(interest)
            } else {
                updated.add(interest)
            }
            val newCompletion = (72 + updated.size * 4).coerceIn(72, 100)
            state.copy(
                selectedInterests = updated,
                profileCompletion = newCompletion
            )
        }
    }

    fun saveProfileSetup(primaryPaymentEnabled: Boolean) {
        _uiState.update { state ->
            val bonus = if (primaryPaymentEnabled) 4 else 0
            val completion = (76 + state.selectedInterests.size * 4 + bonus).coerceIn(80, 100)
            state.copy(
                primaryPaymentEnabled = primaryPaymentEnabled,
                profileCompletion = completion
            )
        }
        emitMessage("Profil tersimpan")
    }

    fun toggleInstantNotifications() {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(instantNotifications = !it.instantNotifications)
            }
        }
    }

    fun toggleBiometric() {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(biometricEnabled = !it.biometricEnabled)
            }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(darkMode = !it.darkMode)
            }
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(language = language)
            }
        }
        emitMessage("Bahasa diatur ke $language")
    }

    fun markNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
    }

    fun resetSessionOnLogout() {
        _uiState.update { state ->
            MockRepository.createInitialState(settings = state.settings)
        }
        emitMessage("Anda telah keluar dari akun")
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(private val settingsRepository: SettingsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(settingsRepository) as T
        }
    }
}
