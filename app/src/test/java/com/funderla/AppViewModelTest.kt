package com.funderla

import com.funderla.data.SettingsRepository
import com.funderla.data.models.GoalColor
import com.funderla.data.models.Settings
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import com.funderla.viewmodel.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSettingsRepository : SettingsRepository {
    private val flow = MutableStateFlow(Settings())
    override val settingsFlow: Flow<Settings> = flow

    override suspend fun updateSettings(transform: (Settings) -> Settings) {
        flow.value = transform(flow.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: AppViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AppViewModel(FakeSettingsRepository())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial histories for transactions, bills, and goals are empty`() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state.transactions.isEmpty())
        assertTrue(state.bills.isEmpty())
        assertTrue(state.goals.isEmpty())
        assertTrue(state.sharedGoals.isEmpty())
        assertEquals(0L, state.monthlySpending)
    }

    @Test
    fun `formatRupiah formats Indonesian currency with dot separator`() {
        assertEquals("Rp 12.450.000", formatRupiah(12_450_000L))
        assertEquals("Rp 3.120.000", formatRupiah(3_120_000L))
        assertEquals("Rp 25.000", formatRupiah(25_000L))
        assertEquals("Rp 0", formatRupiah(0L))
    }

    @Test
    fun `transfer deducts balance, increases spending, and adds transaction`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val initialSpending = viewModel.uiState.value.monthlySpending

        val result = viewModel.transferOrPay("Transfer Budi", 250_000L, TransactionCategory.TRANSFER)
        assertTrue(result)

        val updated = viewModel.uiState.value
        assertEquals(initialBalance - 250_000L, updated.balance)
        assertEquals(initialSpending + 250_000L, updated.monthlySpending)
        assertEquals("Transfer Budi", updated.transactions.first().title)
    }

    @Test
    fun `transfer rejects amount exceeding balance`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val result = viewModel.transferOrPay("Transfer Besar", initialBalance + 100_000L)
        assertFalse(result)
        assertEquals(initialBalance, viewModel.uiState.value.balance)
    }

    @Test
    fun `topUp increases balance`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val result = viewModel.topUp(500_000L, "BCA Virtual Account")
        assertTrue(result)
        assertEquals(initialBalance + 500_000L, viewModel.uiState.value.balance)
    }

    @Test
    fun `requestMoney creates request without changing balance`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val result = viewModel.requestMoney("Rina", 150_000L, "Patungan makan")
        assertTrue(result)
        assertEquals(initialBalance, viewModel.uiState.value.balance)
        assertEquals(1, viewModel.uiState.value.moneyRequests.size)
    }

    @Test
    fun `addBill, payBill, and deleteBill work as expected`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance

        assertTrue(viewModel.addBill("Tagihan Listrik", "10 Des 2026", 120_000L, "Listrik"))
        val addedBill = viewModel.uiState.value.bills.first()
        assertFalse(addedBill.isPaid)

        assertTrue(viewModel.payBill(addedBill.id))
        val afterPay = viewModel.uiState.value
        assertEquals(initialBalance - 120_000L, afterPay.balance)
        assertTrue(afterPay.bills.first { it.id == addedBill.id }.isPaid)

        viewModel.deleteBill(addedBill.id)
        assertTrue(viewModel.uiState.value.bills.isEmpty())
    }

    @Test
    fun `addNewGoal, addFundToGoal, and deleteGoal work as expected`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance

        assertTrue(viewModel.addNewGoal("Beli Laptop Baru", 10_000_000L, isShared = false, color = GoalColor.PINK))
        val goal = viewModel.uiState.value.goals.first()

        assertTrue(viewModel.addFundToGoal(goal.id, 1_000_000L))
        val updated = viewModel.uiState.value
        assertEquals(initialBalance - 1_000_000L, updated.balance)
        assertEquals(10, updated.goals.first { it.id == goal.id }.progressPercent)

        viewModel.deleteGoal(goal.id)
        assertTrue(viewModel.uiState.value.goals.isEmpty())
    }

    @Test
    fun `updateUserName, updateProfilePhotoPath, and toggleDarkMode persist in settings`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.settings.darkMode)
        viewModel.toggleDarkMode()
        viewModel.updateUserName("Budi Santoso")
        viewModel.updateProfilePhotoPath("/data/user/0/com.funderla/files/avatar.jpg")
        advanceUntilIdle()

        val settings = viewModel.uiState.first().settings
        assertTrue(settings.darkMode)
        assertEquals("Budi Santoso", settings.userName)
        assertEquals("/data/user/0/com.funderla/files/avatar.jpg", settings.profilePhotoPath)

        viewModel.updateProfilePhotoPath(null)
        advanceUntilIdle()
        assertNull(viewModel.uiState.first().settings.profilePhotoPath)
    }
}
