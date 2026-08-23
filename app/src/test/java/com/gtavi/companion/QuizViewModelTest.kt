package com.gtavi.companion.ui.earn

import app.cash.turbine.test
import com.google.firebase.functions.FirebaseFunctions
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.auth.FakeAuthHelper
import com.gtavi.companion.core.data.model.QuizQuestion
import com.gtavi.companion.core.data.repository.QuizRepository
import com.gtavi.companion.core.data.repository.RemoteConfigRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var quizRepository: QuizRepository
    private lateinit var remoteConfigRepository: RemoteConfigRepository
    private lateinit var functions: FirebaseFunctions
    private lateinit var authHelper: AuthHelper
    private lateinit var viewModel: QuizViewModel

    private val sampleQuestions = (1..10).map { i ->
        QuizQuestion(
            id = "q$i",
            question = "Question $i?",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 0,
            category = "general",
            difficulty = "easy"
        )
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        quizRepository = mockk()
        remoteConfigRepository = mockk()
        functions = mockk()
        authHelper = FakeAuthHelper()

        coEvery { quizRepository.getDailyQuestions(any(), any()) } returns sampleQuestions
        every { remoteConfigRepository.getCoinPerCorrectAnswer() } returns 10
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state transitions to ANSWERING after loading questions`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(QuizPhase.ANSWERING, state.phase)
            assertEquals(10, state.questions.size)
            assertEquals(0, state.currentIndex)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selecting correct answer increments score and coinsEarned`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem() // initial ANSWERING state
            viewModel.selectAnswer(0) // correct index is 0
            val afterAnswer = awaitItem()
            assertEquals(QuizPhase.ANSWERED, afterAnswer.phase)
            assertEquals(1, afterAnswer.score)
            assertEquals(10, afterAnswer.coinsEarned) // 10 coins per correct
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selecting wrong answer does NOT increment score`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem()
            viewModel.selectAnswer(2) // wrong answer
            val afterAnswer = awaitItem()
            assertEquals(QuizPhase.ANSWERED, afterAnswer.phase)
            assertEquals(0, afterAnswer.score)
            assertEquals(0, afterAnswer.coinsEarned)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `double-tapping answer is ignored after ANSWERED state`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem()
            viewModel.selectAnswer(0) // first tap
            awaitItem()
            viewModel.selectAnswer(1) // second tap — should be ignored
            expectNoEvents() // no state change
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `nextQuestion advances to next question`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem()
            viewModel.selectAnswer(0)
            awaitItem() // ANSWERED
            viewModel.nextQuestion()
            val nextState = awaitItem()
            assertEquals(QuizPhase.ANSWERING, nextState.phase)
            assertEquals(1, nextState.currentIndex)
            assertNull(nextState.selectedAnswer)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `answering all 10 questions transitions to COMPLETE`() = runTest {
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem() // initial
            repeat(10) { i ->
                viewModel.selectAnswer(0) // always correct
                awaitItem() // ANSWERED
                if (i < 9) {
                    viewModel.nextQuestion()
                    awaitItem() // ANSWERING next
                } else {
                    viewModel.nextQuestion()
                    val complete = awaitItem()
                    assertEquals(QuizPhase.COMPLETE, complete.phase)
                    assertEquals(10, complete.score)
                    assertEquals(100, complete.coinsEarned) // 10 × 10
                }
            }
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `getCoinPerCorrectAnswer is respected`() = runTest {
        every { remoteConfigRepository.getCoinPerCorrectAnswer() } returns 25
        viewModel = QuizViewModel(quizRepository, remoteConfigRepository, functions, authHelper)
        viewModel.uiState.test {
            awaitItem()
            viewModel.selectAnswer(0)
            val state = awaitItem()
            assertEquals(25, state.coinsEarned)
            cancelAndConsumeRemainingEvents()
        }
    }
}
