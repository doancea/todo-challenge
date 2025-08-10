import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TODOItem(
    val title: String,
    val isComplete: Boolean = false // Default to not complete
): Parcelable
