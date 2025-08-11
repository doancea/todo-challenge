package com.kinsa.challenge.todo

import androidx.lifecycle.SavedStateHandle
import io.kotest.core.extensions.Extension
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.koin.KoinExtension
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.sequences.contain
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.bytebuddy.matcher.ElementMatchers.any
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module // Koin's module DSL
import org.koin.test.KoinTest
import org.koin.test.inject // Lazy inject Koin components
import org.koin.test.mock.MockProvider
import org.koin.test.mock.declareMock // Declare a mock for a Koin definition
import kotlin.test.expect

@ExperimentalCoroutinesApi
class ToDoViewModelKoinTest : DescribeSpec(), KoinTest {
    private val testModule = module {
        single<TodoDao> { declareMock<TodoDao>() }
        viewModel { (handle: SavedStateHandle) -> ToDoViewModel(get(), handle) }
    }

    private val testDispatcher = StandardTestDispatcher()

    init {
        lateinit var mockTodoDao: TodoDao
        lateinit var savedStateHandle: SavedStateHandle
        lateinit var viewModel: ToDoViewModel

        beforeSpec {
            MockProvider.register { mockkClass(it) }

            Dispatchers.setMain(testDispatcher)

            startKoin {
                modules(testModule)
            }
        }

        afterSpec {
            Dispatchers.resetMain()

            stopKoin()
        }


        describe("A ToDoViewModel") {

            context("loading the initial list") {
                lateinit var uiState: ToDoUIState
                val mockTodoDao = declareMock<TodoDao>()

                beforeTest {
                    savedStateHandle = SavedStateHandle()
                }

                context("when there is no prior saved state data") {

                    beforeTest {
                        viewModel = ToDoViewModel(mockTodoDao, savedStateHandle)
                    }

                    context("when the DAO returns an empty list") {

                        beforeTest {
                            every { mockTodoDao.getAllTodos() } returns flowOf(emptyList())


                            runTest(testDispatcher.scheduler) {

                                viewModel.loadTodoItems()

                                advanceUntilIdle()

                                uiState = viewModel.uiState.first()
                            }
                        }

                        it("should show initial loading done") {
                            uiState.toDoItems.shouldBeEmpty()
                            uiState.isLoading shouldBe false
                            uiState.error shouldBe null
                            uiState.initialLoad shouldBe true
                        }

                        context("when an item is added to the list") {
                            val newTodoTitle = "New Task"

                            beforeEach {
                                runTest(testDispatcher.scheduler) {
                                    coJustRun { mockTodoDao.insertTodo(any()) }

                                    viewModel.addTodoItem(newTodoTitle)
                                }
                            }

                            it("should write the item to the DAO") {
                                coVerify(exactly = 1) {
                                    mockTodoDao.insertTodo(match { it.title == newTodoTitle && !it.isComplete })
                                }
                            }
                        }
                    }

                    context("when the DAO returns a list of items") {
                        val todo1 = ToDoItem(title = "Task 1", isComplete = true)
                        val todo2 = ToDoItem(title = "Task 2", isComplete = false)

                        beforeTest {
                            every { mockTodoDao.getAllTodos() } returns flowOf(listOf(todo1, todo2))

                            runTest(testDispatcher.scheduler) {
                                viewModel.loadTodoItems()

                                advanceUntilIdle()

                                uiState = viewModel.uiState.first()
                            }
                        }

                        it("should show the items in the UI state") {
                            uiState.toDoItems shouldBe listOf(todo1, todo2)
                            uiState.isLoading shouldBe false
                            uiState.error shouldBe null
                            uiState.initialLoad shouldBe true
                        }

                        context("when an item is toggled") {
                            beforeTest {
                                runTest(testDispatcher.scheduler) {

                                    coJustRun { mockTodoDao.updateTodo(any()) }

                                    viewModel.toggleTodoItemCompletionStatus(1, todo2)

                                    advanceUntilIdle()
                                }
                            }

                            it("should update the item in the DAO") {
                                coVerify(exactly = 1) {
                                    mockTodoDao.updateTodo( match { it.title == todo2.title && it.isComplete  } )
                                }
                            }
                        }
                    }
                }

                context("when the saved state has data") {
                    val expectedState = ToDoUIState(toDoItems = listOf(ToDoItem(title = "Task 1", isComplete = false)), isLoading = false, error = null, initialLoad = true)

                    beforeTest {
                        savedStateHandle[ToDoViewModel.TODO_ITEMS_KEY] = expectedState

                        viewModel = ToDoViewModel(mockTodoDao, savedStateHandle)

                        runTest(testDispatcher.scheduler) {
                            advanceUntilIdle()

                            uiState = viewModel.uiState.first()
                        }
                    }

                    it("should have the saved state data") {
                        uiState.toDoItems shouldBe expectedState.toDoItems
                        uiState.isLoading shouldBe expectedState.isLoading
                        uiState.error shouldBe expectedState.error
                        uiState.initialLoad shouldBe true
                    }
                }
            }
        }
    }
}
