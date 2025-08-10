import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kinsa.challenge.home.HomeViewModel
import kotlinx.coroutines.flow.filter

// Import your HomeViewModel and TODOItem
// import your.package.name.home.data.TODOItem // If in a different package

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    HomeView(viewModel)
}


@Composable
fun HomeView(homeViewModel: HomeViewModel = viewModel()) {
    // Observe the LiveData and convert it to a State object
    // The `initial` value is used before the LiveData emits its first value.
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val newTodoItemTitle by rememberSaveable { mutableStateOf("")}

    LaunchedEffect(Unit) {
        snapshotFlow { uiState }
            .filter {
                !it.isLoading && (it.todoItems.isNotEmpty() || it.error != null)
            }
            .run { homeViewModel.loadTodoItems() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("TODO List", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)

        val todoItems = uiState.todoItems
        if (todoItems.isEmpty()) {
            Text("No TODO items yet!")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(todoItems.count()) { itemIndex ->
                    val todoItem = todoItems[itemIndex]
                    TodoItemRow(
                        item = todoItem,
                        onItemClicked = { homeViewModel.updateTodoItemCompletionStatus(itemIndex, todoItem) }
                    )
                }
            }
        }
        // You could add a button here to add new items, calling homeViewModel.addTodoItem("New Task")
    }
}

@Composable
fun TodoItemRow(item: TODOItem, onItemClicked: () -> Unit) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isComplete,
            onCheckedChange = { onItemClicked() }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.title,
            style = if (item.isComplete) {
                androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
            } else {
                androidx.compose.material3.MaterialTheme.typography.bodyLarge
            }
        )
    }
}