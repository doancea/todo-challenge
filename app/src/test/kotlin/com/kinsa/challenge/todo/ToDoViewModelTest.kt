package com.kinsa.challenge.todo

import androidx.lifecycle.SavedStateHandle
import io.kotest.core.extensions.Extension
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.koin.KoinExtension
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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

//    override val extensions: List<Extension> = super.extensions + KoinExtension(testModule)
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

                beforeTest {
                    savedStateHandle = SavedStateHandle()
                    mockTodoDao = declareMock<TodoDao>()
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
                    }

                    context("when the DAO returns a list of items") {
                        val todo1 = ToDoItem(title = "Task 1", isComplete = false)
                        val todo2 = ToDoItem(title = "Task 2", isComplete = true)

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
//
//
//
//                    the("does the stuff") {
//                        val uiState = viewModel.uiState.first()
//                        uiState.todoItems.shouldBeEmpty()
//                        uiState.isLoading shouldBe false
//                        uiState.error shouldBe null
//                    }


//        Given("the ToDoViewModel managed by Koin") {
//            When("it's initialized and the (mocked) DAO returns an empty list") {
//                // Declare and configure the mock *before* the ViewModel is injected/created by Koin.
//                mockTodoDao = declareMock<TodoDao> {
//                    // This block is optional if you just need a standard mock.
//                    // It allows for specific stubbing when the mock is declared for Koin.
//
//                }
//
//                // `viewModel` is now injected by Koin using the mockTodoDao
//
//                Then("the uiState should reflect no items and not loading") {
//                    val uiState = viewModel.uiState.first() // viewModel instance is from Koin
//    //                uiState.todoItems.shouldBeEmpty()
//                    uiState.isLoading shouldBe false
//                    uiState.error shouldBe null
//
//                    coVerify(exactly = 1) { mockTodoDao.getAllTodos() }
//                }
//            }
//
//            When("addTodoItem is called on the Koin-managed ViewModel") {
//                // Re-declare or re-stub the mock if behavior needs to change for this specific "When" block
//                // or ensure the existing mock is suitable.
//                mockTodoDao = declareMock<TodoDao> {
//                    every { getAllTodos() } returns flowOf(emptyList()) // Initial state for this test
//                    coEvery { insertTodo(any()) } just Runs
//                }
//
//                val newTodoTitle = "New Task via Koin"
//                viewModel.addTodoItem(newTodoTitle) // viewModel instance is from Koin
//
//
//                Then("it should use the Koin-injected mock DAO to insert") {
//                    coVerify(exactly = 1) {
//                        mockTodoDao.insertTodo(match { it.title == newTodoTitle && !it.isComplete })
//                    }
//                }
//            }
//        }
//    }
//}

