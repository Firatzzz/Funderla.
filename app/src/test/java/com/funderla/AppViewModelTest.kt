package com.funderla

import com.funderla.data.AppDataRepository
import com.funderla.data.SettingsRepository
import com.funderla.data.models.GoalColor
import com.funderla.data.models.PersistedAppData
import com.funderla.data.models.Settings
import com.funderla.data.models.TransactionCategory
import com.funderla.data.models.formatRupiah
import com.funderla.ui.theme.stringsForLanguage
import com.funderla.viewmodel.AppViewModel
import com.funderla.viewmodel.NotificationEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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

private class FakeAppDataRepository : AppDataRepository {
    var stored: PersistedAppData? = null

    override suspend fun loadAppData(): PersistedAppData? = stored

    override suspend fun saveAppData(data: PersistedAppData) {
        stored = data
    }

    override suspend fun clearAppData() {
        stored = null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var settingsRepo: FakeSettingsRepository
    private lateinit var appDataRepo: FakeAppDataRepository
    private lateinit var viewModel: AppViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        settingsRepo = FakeSettingsRepository()
        appDataRepo = FakeAppDataRepository()
        viewModel = AppViewModel(settingsRepo, appDataRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial balance is 0 and histories are empty`() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(0L, state.balance)
        assertTrue(state.transactions.isEmpty())
        assertTrue(state.bills.isEmpty())
        assertTrue(state.goals.isEmpty())
        assertTrue(state.sharedGoals.isEmpty())
        assertEquals(0L, state.monthlySpending)
        assertTrue(state.settingsLoaded)
        assertTrue(state.dataLoaded)
    }

    @Test
    fun `data persists across ViewModel recreation simulating clear recent apps`() = runTest {
        advanceUntilIdle()
        assertTrue(viewModel.topUp(1_500_000L, "BCA Virtual Account"))
        assertTrue(viewModel.addBill("Tagihan Listrik", "10 Des 2026", 120_000L, "Listrik"))
        assertTrue(viewModel.addNewGoal("Beli Laptop", 5_000_000L, isShared = false, color = GoalColor.PINK))
        assertTrue(viewModel.transferOrPay("Kopi Pagi", 50_000L, TransactionCategory.HIBURAN))
        advanceUntilIdle()

        // Simulate process kill & restart (clear recent apps) with a fresh ViewModel using same repositories
        val restartedVm = AppViewModel(settingsRepo, appDataRepo)
        advanceUntilIdle()

        val restored = restartedVm.uiState.value
        assertEquals(1_450_000L, restored.balance)
        assertEquals(50_000L, restored.monthlySpending)
        assertEquals(2, restored.transactions.size)
        assertEquals(1, restored.bills.size)
        assertEquals("Tagihan Listrik", restored.bills.first().title)
        assertEquals(1, restored.goals.size)
        assertEquals("Beli Laptop", restored.goals.first().title)
        assertTrue(restored.transactions.all { it.timestamp > 0L })
    }

    @Test
    fun `formatRupiah formats Indonesian currency with dot separator`() {
        assertEquals("Rp 12.450.000", formatRupiah(12_450_000L))
        assertEquals("Rp 25.000", formatRupiah(25_000L))
        assertEquals("Rp 0", formatRupiah(0L))
    }

    @Test
    fun `notifications emit for bills, goals, and transactions when instantNotifications enabled`() = runTest {
        advanceUntilIdle()
        val emitted = mutableListOf<NotificationEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.notificationEvents.collect { emitted.add(it) }
        }

        assertTrue(viewModel.topUp(500_000L))
        assertTrue(viewModel.addBill("Tagihan Internet", "20 Des 2026", 150_000L, "Internet"))
        assertTrue(viewModel.addNewGoal("Dana Darurat", 1_000_000L, isShared = false, color = GoalColor.YELLOW))
        val goalId = viewModel.uiState.value.goals.first().id
        assertTrue(viewModel.addFundToGoal(goalId, 250_000L))
        advanceUntilIdle()

        assertTrue(emitted.size >= 4)
        assertTrue(emitted.any { it.title.contains("Tagihan", ignoreCase = true) })
        assertTrue(emitted.any { it.title.contains("Target", ignoreCase = true) })
        job.cancel()
    }

    @Test
    fun `language switch to English translates UI strings`() = runTest {
        advanceUntilIdle()
        viewModel.setLanguage("English")
        advanceUntilIdle()

        val strings = stringsForLanguage(viewModel.uiState.value.settings.language)
        assertTrue(strings.isEnglish)
        assertEquals("Home", strings.navHome)
        assertEquals("Statistics", strings.navStats)
        assertEquals("Goals", strings.navGoals)
        assertEquals("Explore", strings.navExplore)
        assertEquals("Profile", strings.navProfile)
    }

    @Test
    fun `onboarding, built-in PIN, profile name and photo persist in settings`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.settings.onboardingCompleted)

        assertTrue(viewModel.completeOnboarding("Siti Rahma", "/data/user/0/com.funderla/files/siti.jpg", "123456"))
        advanceUntilIdle()

        val afterOnboarding = viewModel.uiState.first().settings
        assertTrue(afterOnboarding.onboardingCompleted)
        assertEquals("Siti Rahma", afterOnboarding.userName)
        assertEquals("/data/user/0/com.funderla/files/siti.jpg", afterOnboarding.profilePhotoPath)
        assertTrue(afterOnboarding.pinEnabled)
        assertTrue(viewModel.verifyPin("123456"))
        assertFalse(viewModel.verifyPin("000000"))

        assertTrue(viewModel.setPin("654321"))
        advanceUntilIdle()
        assertTrue(viewModel.verifyPin("654321"))

        viewModel.disablePin()
        viewModel.updateProfilePhotoPath(null)
        advanceUntilIdle()
        val afterDisable = viewModel.uiState.first().settings
        assertFalse(afterDisable.pinEnabled)
        assertNull(afterDisable.profilePhotoPath)
    }
}
