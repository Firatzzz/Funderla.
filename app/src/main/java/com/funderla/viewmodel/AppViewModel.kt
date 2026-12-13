package com.funderla.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.funderla.data.AppDataRepository
import com.funderla.data.MockRepository
import com.funderla.data.SettingsRepository
import com.funderla.data.models.AppNotification
import com.funderla.data.models.AppState
import com.funderla.data.models.Bill
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.MoneyRequest
import com.funderla.data.models.Transaction
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.dailySpendingBars
import com.funderla.data.models.formatRupiah
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationEvent(
    val title: String,
    val message: String
)

class AppViewModel(
    private val settingsRepository: SettingsRepository,
    private val appDataRepository: AppDataRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MockRepository.createInitialState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _notificationEvents = MutableSharedFlow<NotificationEvent>(extraBufferCapacity = 8)
    val notificationEvents: SharedFlow<NotificationEvent> = _notificationEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val initialSettings = settingsRepository.settingsFlow.first()
            val savedData = appDataRepository.loadAppData()

            _uiState.update { current ->
                val base = if (savedData != null) {
                    val fallbackBars = MockRepository.createInitialState().chartBarsByMonth
                    val fallbackSpending = MockRepository.createInitialState().monthlySpendingByMonth
                    current.copy(
                        balance = savedData.balance,
                        balanceHidden = savedData.balanceHidden,
                        monthlySpending = savedData.monthlySpending,
                        transactions = savedData.transactions,
                        bills = savedData.bills,
                        goals = savedData.goals,
                        sharedGoals = savedData.sharedGoals,
                        profileCompletion = savedData.profileCompletion,
                        selectedInterests = savedData.selectedInterests,
                        primaryPaymentEnabled = savedData.primaryPaymentEnabled,
                        selectedMonth = savedData.selectedMonth,
                        chartBarsByMonth = savedData.chartBarsByMonth.ifEmpty { fallbackBars },
                        monthlySpendingByMonth = savedData.monthlySpendingByMonth.ifEmpty { fallbackSpending },
                        moneyRequests = savedData.moneyRequests,
                        notifications = savedData.notifications
                    )
                } else {
                    current
                }
                base.copy(
                    settings = initialSettings,
                    settingsLoaded = true,
                    dataLoaded = true
                )
            }

            // Emit reminder if there are unpaid bills upon opening app
            val stateAfterLoad = _uiState.value
            val unpaidBills = stateAfterLoad.bills.filter { !it.isPaid }
            if (stateAfterLoad.settings.instantNotifications && unpaidBills.isNotEmpty()) {
                val en = stateAfterLoad.settings.language.startsWith("English", ignoreCase = true)
                val title = if (en) "Bill Payment Reminder" else "Pengingat Pembayaran Tagihan"
                val message = if (en) {
                    "You have ${unpaidBills.size} unpaid bill(s) waiting for payment."
                } else {
                    "Ada ${unpaidBills.size} tagihan aktif yang belum dibayar."
                }
                _notificationEvents.tryEmit(NotificationEvent(title, message))
            }

            settingsRepository.settingsFlow.collect { savedSettings ->
                _uiState.update {
                    it.copy(
                        settings = savedSettings,
                        settingsLoaded = true
                    )
                }
            }
        }
    }

    private fun isEnglish(): Boolean =
        _uiState.value.settings.language.startsWith("English", ignoreCase = true)

    private fun msg(id: String, en: String): String = if (isEnglish()) en else id

    private fun persistAppData() {
        val snapshot = _uiState.value.toPersistedData()
        viewModelScope.launch {
            appDataRepository.saveAppData(snapshot)
        }
    }

    private fun pushReminderNotification(title: String, message: String, addToInAppList: Boolean = true) {
        if (addToInAppList) {
            val notif = AppNotification(
                id = "notif_${System.currentTimeMillis()}",
                title = title,
                message = message,
                timeLabel = if (isEnglish()) "Just now" else "Baru saja",
                isUnread = true
            )
            _uiState.update { state ->
                state.copy(notifications = (listOf(notif) + state.notifications).take(30))
            }
            persistAppData()
        }
        if (_uiState.value.settings.instantNotifications) {
            _notificationEvents.tryEmit(NotificationEvent(title, message))
        }
    }

    fun toggleBalanceHidden() {
        _uiState.update { it.copy(balanceHidden = !it.balanceHidden) }
        persistAppData()
    }

    fun selectMonth(month: String) {
        _uiState.update { state ->
            val monthTotal = state.transactions
                .filter { it.month == month && it.isExpense }
                .sumOf { it.amount }
                .takeIf { state.transactions.any { tx -> tx.month == month } }
                ?: state.monthlySpendingByMonth[month]
                ?: 0L
            state.copy(
                selectedMonth = month,
                monthlySpending = monthTotal
            )
        }
        persistAppData()
    }

    fun transferOrPay(
        title: String,
        amount: Long,
        category: TransactionCategory = TransactionCategory.TRANSFER
    ): Boolean {
        if (amount <= 0L) {
            emitMessage(msg("Nominal harus lebih dari Rp 0", "Amount must be greater than Rp 0"))
            return false
        }
        val current = _uiState.value
        if (amount > current.balance) {
            emitMessage(msg("Saldo tidak cukup", "Insufficient balance"))
            return false
        }

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = title.ifBlank { category.label },
            category = category,
            dateLabel = if (isEnglish()) "Today" else "Hari Ini",
            amount = amount,
            isExpense = true,
            month = current.selectedMonth,
            timestamp = System.currentTimeMillis()
        )

        recordExpenseTransaction(newTx)
        val successMsg = msg(
            "${newTx.title} sebesar ${formatRupiah(amount)} berhasil",
            "${newTx.title} of ${formatRupiah(amount)} succeeded"
        )
        emitMessage(successMsg)
        pushReminderNotification(
            title = msg("Transaksi Berhasil", "Transaction Successful"),
            message = successMsg
        )
        return true
    }

    private fun recordExpenseTransaction(newTx: Transaction) {
        _uiState.update { state ->
            val targetMonth = newTx.month
            val updatedMonthSpending = (state.monthlySpendingByMonth[targetMonth] ?: 0L) + newTx.amount
            val updatedSpendingMap = state.monthlySpendingByMonth.toMutableMap().apply {
                put(targetMonth, updatedMonthSpending)
            }
            val updatedTransactions = listOf(newTx) + state.transactions
            val updatedBarsMap = state.chartBarsByMonth.toMutableMap().apply {
                put(targetMonth, dailySpendingBars(updatedTransactions, targetMonth, english = isEnglish()))
            }
            state.copy(
                balance = state.balance - newTx.amount,
                monthlySpending = if (state.selectedMonth == targetMonth) updatedMonthSpending else state.monthlySpending,
                monthlySpendingByMonth = updatedSpendingMap,
                chartBarsByMonth = updatedBarsMap,
                transactions = updatedTransactions
            )
        }
        persistAppData()
    }

    fun topUp(amount: Long, source: String = "Transfer Bank"): Boolean {
        if (amount <= 0L) {
            emitMessage(msg("Nominal Top Up harus lebih dari Rp 0", "Top Up amount must be greater than Rp 0"))
            return false
        }
        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "Top Up ($source)",
            category = TransactionCategory.TOP_UP,
            dateLabel = if (isEnglish()) "Today" else "Hari Ini",
            amount = amount,
            isExpense = false,
            month = _uiState.value.selectedMonth,
            timestamp = System.currentTimeMillis()
        )
        _uiState.update { state ->
            state.copy(
                balance = state.balance + amount,
                transactions = listOf(newTx) + state.transactions
            )
        }
        persistAppData()
        val successMsg = msg(
            "Top Up ${formatRupiah(amount)} berhasil ditambahkan",
            "Top Up of ${formatRupiah(amount)} added"
        )
        emitMessage(successMsg)
        pushReminderNotification(
            title = msg("Top Up Berhasil", "Top Up Successful"),
            message = msg(
                "Saldo bertambah ${formatRupiah(amount)} melalui $source.",
                "Balance increased by ${formatRupiah(amount)} via $source."
            )
        )
        return true
    }

    fun requestMoney(fromName: String, amount: Long, note: String): Boolean {
        if (amount <= 0L) {
            emitMessage(msg("Nominal permintaan harus lebih dari Rp 0", "Request amount must be greater than Rp 0"))
            return false
        }
        val cleanName = fromName.ifBlank { if (isEnglish()) "Funderla Contact" else "Kontak Funderla" }
        val request = MoneyRequest(
            id = "req_${System.currentTimeMillis()}",
            fromName = cleanName,
            amount = amount,
            note = note.ifBlank { if (isEnglish()) "Fund request" else "Permintaan dana" },
            dateLabel = if (isEnglish()) "Just now" else "Baru saja"
        )
        _uiState.update { state ->
            state.copy(moneyRequests = listOf(request) + state.moneyRequests)
        }
        persistAppData()
        emitMessage(
            msg(
                "Permintaan dana ${formatRupiah(amount)} ke $cleanName terkirim",
                "Request for ${formatRupiah(amount)} sent to $cleanName"
            )
        )
        pushReminderNotification(
            title = msg("Permintaan Dana Terkirim", "Fund Request Sent"),
            message = msg(
                "Meminta ${formatRupiah(amount)} kepada $cleanName (${request.note}).",
                "Requested ${formatRupiah(amount)} from $cleanName (${request.note})."
            )
        )
        return true
    }

    fun addBill(
        title: String,
        dueDate: String,
        amount: Long,
        serviceName: String = "Tagihan"
    ): Boolean {
        if (title.isBlank() || amount <= 0L) {
            emitMessage(msg("Lengkapi nama tagihan dan nominal yang valid", "Enter a valid bill name and amount"))
            return false
        }
        val cleanDue = if (dueDate.isBlank()) {
            if (isEnglish()) "due this month" else "tenggat bulan ini"
        } else {
            val trimmed = dueDate.trim()
            if (trimmed.startsWith("tenggat", ignoreCase = true) || trimmed.startsWith("due", ignoreCase = true)) {
                trimmed
            } else {
                if (isEnglish()) "due $trimmed" else "tenggat $trimmed"
            }
        }
        val newBill = Bill(
            id = "bill_${System.currentTimeMillis()}",
            title = title.trim(),
            dueDate = cleanDue,
            amount = amount,
            isPaid = false,
            serviceName = serviceName
        )
        _uiState.update { state ->
            state.copy(bills = listOf(newBill) + state.bills)
        }
        persistAppData()
        emitMessage(msg("Tagihan \"${newBill.title}\" ditambahkan", "Bill \"${newBill.title}\" added"))
        pushReminderNotification(
            title = msg("Pengingat Tagihan Baru", "New Bill Reminder"),
            message = msg(
                "Tagihan \"${newBill.title}\" sebesar ${formatRupiah(amount)} ($cleanDue) menunggu pembayaran.",
                "Bill \"${newBill.title}\" of ${formatRupiah(amount)} ($cleanDue) is awaiting payment."
            )
        )
        return true
    }

    fun deleteBill(billId: String) {
        val removed = _uiState.value.bills.find { it.id == billId } ?: return
        _uiState.update { state ->
            state.copy(bills = state.bills.filterNot { it.id == billId })
        }
        persistAppData()
        emitMessage(msg("Tagihan \"${removed.title}\" dihapus", "Bill \"${removed.title}\" deleted"))
    }

    fun payBill(billId: String): Boolean {
        val current = _uiState.value
        val bill = current.bills.find { it.id == billId } ?: return false
        if (bill.isPaid) {
            emitMessage(msg("${bill.title} sudah lunas", "${bill.title} is already paid"))
            return false
        }
        if (bill.amount > current.balance) {
            emitMessage(msg("Saldo tidak cukup", "Insufficient balance"))
            return false
        }

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = bill.title,
            category = TransactionCategory.TAGIHAN,
            dateLabel = if (isEnglish()) "Today" else "Hari Ini",
            amount = bill.amount,
            isExpense = true,
            month = current.selectedMonth,
            timestamp = System.currentTimeMillis()
        )

        _uiState.update { state ->
            state.copy(
                bills = state.bills.map { if (it.id == billId) it.copy(isPaid = true) else it }
            )
        }
        recordExpenseTransaction(newTx)
        val paidMsg = msg(
            "${bill.title} berhasil dibayar (${formatRupiah(bill.amount)})",
            "${bill.title} paid (${formatRupiah(bill.amount)})"
        )
        emitMessage(paidMsg)
        pushReminderNotification(
            title = msg("Tagihan Lunas", "Bill Paid"),
            message = paidMsg
        )
        return true
    }

    fun addFundToGoal(goalId: String, amount: Long): Boolean {
        if (amount <= 0L) {
            emitMessage(msg("Nominal tabungan harus lebih dari Rp 0", "Savings amount must be greater than Rp 0"))
            return false
        }
        val current = _uiState.value
        if (amount > current.balance) {
            emitMessage(msg("Saldo tidak cukup", "Insufficient balance"))
            return false
        }
        val targetGoal = current.goals.find { it.id == goalId }
            ?: current.sharedGoals.find { it.id == goalId }
            ?: return false

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = if (isEnglish()) "Goal: ${targetGoal.title}" else "Tabungan: ${targetGoal.title}",
            category = TransactionCategory.INVESTASI,
            dateLabel = if (isEnglish()) "Today" else "Hari Ini",
            amount = amount,
            isExpense = true,
            month = current.selectedMonth,
            timestamp = System.currentTimeMillis()
        )

        var updatedPercent = targetGoal.progressPercent
        _uiState.update { state ->
            state.copy(
                goals = state.goals.map {
                    if (it.id == goalId) {
                        val updatedGoal = it.copy(savedAmount = (it.savedAmount + amount).coerceAtMost(it.targetAmount))
                        updatedPercent = updatedGoal.progressPercent
                        updatedGoal
                    } else it
                },
                sharedGoals = state.sharedGoals.map {
                    if (it.id == goalId) {
                        val updatedGoal = it.copy(savedAmount = (it.savedAmount + amount).coerceAtMost(it.targetAmount))
                        updatedPercent = updatedGoal.progressPercent
                        updatedGoal
                    } else it
                }
            )
        }
        recordExpenseTransaction(newTx)
        emitMessage(
            msg(
                "Berhasil menambah ${formatRupiah(amount)} ke ${targetGoal.title}",
                "Added ${formatRupiah(amount)} to ${targetGoal.title}"
            )
        )
        if (updatedPercent >= 100) {
            pushReminderNotification(
                title = msg("Target Tabungan Tercapai!", "Savings Goal Reached!"),
                message = msg(
                    "Selamat! Target \"${targetGoal.title}\" sudah mencapai 100%.",
                    "Congratulations! Your goal \"${targetGoal.title}\" has reached 100%."
                )
            )
        } else {
            pushReminderNotification(
                title = msg("Progress Target Bertambah", "Goal Progress Updated"),
                message = msg(
                    "Tabungan \"${targetGoal.title}\" kini mencapai $updatedPercent%.",
                    "Savings goal \"${targetGoal.title}\" is now at $updatedPercent%."
                )
            )
        }
        return true
    }

    fun addNewGoal(
        title: String,
        targetAmount: Long,
        isShared: Boolean,
        color: GoalColor = if (isShared) GoalColor.TEAL else GoalColor.PINK
    ): Boolean {
        if (title.isBlank() || targetAmount <= 0L) {
            emitMessage(msg("Lengkapi nama target dan nominal target", "Enter a valid goal name and target amount"))
            return false
        }
        val newGoal = Goal(
            id = "goal_${System.currentTimeMillis()}",
            title = title.trim(),
            savedAmount = 0L,
            targetAmount = targetAmount,
            color = color,
            isShared = isShared
        )
        _uiState.update { state ->
            if (isShared) {
                state.copy(sharedGoals = state.sharedGoals + newGoal)
            } else {
                state.copy(goals = state.goals + newGoal)
            }
        }
        persistAppData()
        emitMessage(msg("Target \"${newGoal.title}\" ditambahkan", "Goal \"${newGoal.title}\" added"))
        pushReminderNotification(
            title = msg("Pengingat Target Baru", "New Goal Reminder"),
            message = msg(
                "Target \"${newGoal.title}\" (${formatRupiah(targetAmount)}) siap dicapai!",
                "Goal \"${newGoal.title}\" (${formatRupiah(targetAmount)}) is ready to fund!"
            )
        )
        return true
    }

    fun deleteGoal(goalId: String) {
        val current = _uiState.value
        val removed = current.goals.find { it.id == goalId }
            ?: current.sharedGoals.find { it.id == goalId }
            ?: return
        _uiState.update { state ->
            state.copy(
                goals = state.goals.filterNot { it.id == goalId },
                sharedGoals = state.sharedGoals.filterNot { it.id == goalId }
            )
        }
        persistAppData()
        emitMessage(msg("Target \"${removed.title}\" dihapus", "Goal \"${removed.title}\" deleted"))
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
        persistAppData()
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
        persistAppData()
        emitMessage(msg("Profil tersimpan", "Profile saved"))
    }

    fun toggleInstantNotifications() {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(instantNotifications = !it.instantNotifications)
            }
        }
    }

    fun setPin(pin: String): Boolean {
        val cleanPin = pin.filter { it.isDigit() }
        if (cleanPin.length != 6) {
            emitMessage(msg("PIN harus terdiri dari 6 angka", "PIN must be 6 digits"))
            return false
        }
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(
                    securityPin = cleanPin,
                    pinEnabled = true
                )
            }
        }
        emitMessage(msg("PIN keamanan 6 digit aktif", "6-digit security PIN enabled"))
        return true
    }

    fun disablePin() {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(pinEnabled = false)
            }
        }
        emitMessage(msg("Kunci PIN dinonaktifkan", "PIN lock disabled"))
    }

    fun verifyPin(input: String): Boolean {
        val saved = _uiState.value.settings.securityPin
        return !saved.isNullOrBlank() && saved == input
    }

    fun completeOnboarding(name: String, photoPath: String?, pin: String?): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            emitMessage(msg("Masukkan nama lengkap terlebih dahulu", "Please enter your full name first"))
            return false
        }
        val cleanPin = pin?.filter { it.isDigit() }
        if (!cleanPin.isNullOrEmpty() && cleanPin.length != 6) {
            emitMessage(msg("PIN harus 6 angka atau kosongkan jika ingin diatur nanti", "PIN must be 6 digits or left empty"))
            return false
        }
        viewModelScope.launch {
            settingsRepository.updateSettings { current ->
                current.copy(
                    userName = cleanName,
                    profilePhotoPath = photoPath ?: current.profilePhotoPath,
                    securityPin = if (!cleanPin.isNullOrEmpty()) cleanPin else current.securityPin,
                    pinEnabled = !cleanPin.isNullOrEmpty(),
                    onboardingCompleted = true
                )
            }
        }
        emitMessage(msg("Selamat datang, $cleanName!", "Welcome, $cleanName!"))
        return true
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
        val msgText = if (language.startsWith("English", ignoreCase = true)) {
            "Language set to English"
        } else {
            "Bahasa diatur ke $language"
        }
        emitMessage(msgText)
    }

    fun updateUserName(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) {
            emitMessage(msg("Nama tidak boleh kosong", "Name cannot be empty"))
            return
        }
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(userName = clean)
            }
        }
        emitMessage(msg("Nama profil diperbarui menjadi $clean", "Profile name updated to $clean"))
    }

    fun updateProfilePhotoPath(photoPath: String?) {
        viewModelScope.launch {
            settingsRepository.updateSettings {
                it.copy(profilePhotoPath = photoPath)
            }
        }
        if (photoPath != null) {
            emitMessage(msg("Foto profil berhasil diperbarui", "Profile photo updated"))
        } else {
            emitMessage(msg("Foto profil dikembalikan ke default", "Profile photo reset to default"))
        }
    }

    fun markNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
        persistAppData()
    }

    fun resetSessionOnLogout() {
        _uiState.update { state ->
            MockRepository.createInitialState(
                settings = state.settings,
                settingsLoaded = state.settingsLoaded
            ).copy(dataLoaded = true)
        }
        viewModelScope.launch {
            appDataRepository.clearAppData()
        }
        emitMessage(msg("Anda telah keluar dari akun", "You have signed out"))
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val appDataRepository: AppDataRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(settingsRepository, appDataRepository) as T
        }
    }
}
