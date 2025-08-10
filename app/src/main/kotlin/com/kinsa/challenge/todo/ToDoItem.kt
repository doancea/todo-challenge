package com.kinsa.challenge.todo
import android.os.Parcelable
import androidx.room.Dao
import androidx.room.Delete
import kotlinx.parcelize.Parcelize
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Parcelize
@Entity(tableName = "todo_items")
data class ToDoItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val isComplete: Boolean = false
) : Parcelable

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_items ORDER BY id DESC")
    fun getAllTodos(): Flow<List<ToDoItem>> // Observe changes with Flow

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getTodoById(id: Int): ToDoItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Replace if item with same ID exists
    suspend fun insertTodo(todoItem: ToDoItem)

    @Update
    suspend fun updateTodo(todoItem: ToDoItem)

    @Delete
    suspend fun deleteTodo(todoItem: ToDoItem)

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteTodoById(id: Int)

    @Query("DELETE FROM todo_items")
    suspend fun clearAllTodos()
}