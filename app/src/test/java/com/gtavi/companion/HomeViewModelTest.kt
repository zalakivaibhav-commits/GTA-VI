package com.gtavi.companion.ui.home

import app.cash.turbine.test
import com.gtavi.companion.core.data.local.LocalPrefsDataStore
import com.gtavi.companion.core.data.model.NewsPost
import com.gtavi.companion.core.data.repository.NewsRepository
import com.gtavi.companion.core.data.repository.RemoteConfigRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var newsRepository: NewsRepository
    private lateinit var remoteConfigRepository: RemoteConfigRepository
    private lateinit var localPrefs: LocalPrefsDataStore
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        newsRepository = mockk()
        remoteConfigRepository = mockk()
        localPrefs = mockk()

        every { newsRepository.getLatestNews(any()) } returns flowOf(emptyList())
        every { remoteConfigRepository.getReleaseTimestampMillis() } returns 1795046400000L
        every { remoteConfigRepository.getDailyRewardItems() } returns listOf("Play Quiz", "Earn Coins")
        every { remoteConfigRepository.getCoinPerCorrectAnswer() } returns 10
        every { remoteConfigRepository.getMaxAdsPerDay() } returns 5
        coEvery { remoteConfigRepository.fetchAndActivate() } just Runs
        every { localPrefs.isDailyModalShownToday } returns flowOf(false)
        coEvery { localPrefs.markDailyModalShownToday() } just Runs
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.countdownJob?.cancel()
        }
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel {
        return HomeViewModel(newsRepository, remoteConfigRepository, localPrefs).also {
            viewModel = it
            it.countdownJob?.cancel()
        }
    }

    @Test
    fun `showDailyModal is true when not shown today`() = runTest {
        val vm = createViewModel()
        vm.uiState.test {
            val state = awaitItem()
            assertTrue("Daily modal should show on first visit", state.showDailyModal)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `showDailyModal is false when already shown today`() = runTest {
        every { localPrefs.isDailyModalShownToday } returns flowOf(true)
        val vm = createViewModel()
        vm.uiState.test {
            val state = awaitItem()
            assertFalse("Daily modal should be hidden when already shown", state.showDailyModal)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `news posts are loaded from repository`() = runTest {
        val mockPosts = listOf(
            NewsPost(id = "1", title = "Trailer 2 Released", body = "Body text..."),
            NewsPost(id = "2", title = "Character Reveal", body = "More text...")
        )
        every { newsRepository.getLatestNews(any()) } returns flowOf(mockPosts)
        val vm = createViewModel()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(2, state.newsPosts.size)
            assertEquals("Trailer 2 Released", state.newsPosts[0].title)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `dismissDailyModal with dontShowAgain=true marks modal as shown`() = runTest {
        val vm = createViewModel()
        vm.dismissDailyModal(dontShowAgain = true)
        coVerify { localPrefs.markDailyModalShownToday() }
        vm.uiState.test {
            assertFalse(awaitItem().showDailyModal)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `dismissDailyModal with dontShowAgain=false does NOT mark modal as shown`() = runTest {
        val vm = createViewModel()
        vm.dismissDailyModal(dontShowAgain = false)
        coVerify(exactly = 0) { localPrefs.markDailyModalShownToday() }
    }

    @Test
    fun `releaseTargetMillis is populated from remoteConfig`() = runTest {
        val expectedMillis = 1795046400000L
        every { remoteConfigRepository.getReleaseTimestampMillis() } returns expectedMillis
        val vm = createViewModel()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(expectedMillis, state.releaseTargetMillis)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toCountdownParts correctly decomposes 1 day 2 hours 3 mins 4 secs`() {
        val millis = (1 * 86400 + 2 * 3600 + 3 * 60 + 4) * 1000L
        val parts = millis.toCountdownParts()
        assertEquals(1L, parts.days)
        assertEquals(2L, parts.hours)
        assertEquals(3L, parts.minutes)
        assertEquals(4L, parts.seconds)
    }
}
