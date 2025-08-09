import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState // Import for LiveData observation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kinsa.challenge.home.HomeViewModel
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
    val todoItemsList by homeViewModel.todoItems.observeAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("TODO List", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)

        if (todoItemsList.isEmpty()) {
            Text("No TODO items yet!")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(todoItemsList) { todoItem ->
                    val index = todoItemsList.indexOf(todoItem)
                    TodoItemRow(
                        item = todoItem,
                        onItemClicked = { homeViewModel.toggleTodoItemCompletion(index) }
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