package com.funderla

import com.funderla.data.SettingsRepository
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
    fun `payBill deducts balance and marks bill as Lunas`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val bill = viewModel.uiState.value.bills.first()

        val result = viewModel.payBill(bill.id)
        assertTrue(result)

        val updated = viewModel.uiState.value
        assertEquals(initialBalance - bill.amount, updated.balance)
        assertTrue(updated.bills.first { it.id == bill.id }.isPaid)
    }

    @Test
    fun `addFundToGoal deducts balance and increases goal progress`() = runTest {
        advanceUntilIdle()
        val initialBalance = viewModel.uiState.value.balance
        val goal = viewModel.uiState.value.goals.first() // Beli Laptop Baru 80%

        val result = viewModel.addFundToGoal(goal.id, 1_000_000L)
        assertTrue(result)

        val updated = viewModel.uiState.value
        assertEquals(initialBalance - 1_000_000L, updated.balance)
        val updatedGoal = updated.goals.first { it.id == goal.id }
        assertEquals(90, updatedGoal.progressPercent)
    }

    @Test
    fun `toggleDarkMode updates settings state`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.settings.darkMode)
        viewModel.toggleDarkMode()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.first().settings.darkMode)
    }
}
