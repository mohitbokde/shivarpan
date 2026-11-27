package com.mohit.shivarpan.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.mohit.shivarpan.R
import com.mohit.shivarpan.data.MissingYouTubeKeyException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** किसी भी स्क्रीन के डेटा की तीन अवस्थाएँ: लोड हो रहा है / मिल गया / गड़बड़। */
sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Success<T>(val data: T) : Load<T>
    data class Failure(val message: String) : Load<Nothing>
}

class Loader<T>(val state: Load<T>, val retry: () -> Unit)

/** key बदलने पर या retry() दबाने पर block दोबारा चलता है। */
@Composable
fun <T> rememberLoader(key: Any?, block: suspend () -> T): Loader<T> {
    var attempt by remember { mutableIntStateOf(0) }
    val state by produceState<Load<T>>(initialValue = Load.Loading, key, attempt) {
        value = Load.Loading
        value = try {
            Load.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Load.Failure(friendlyError(e))
        }
    }
    return Loader(state) { attempt++ }
}

fun friendlyError(e: Throwable): String = when {
    e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        Graph.str(R.string.err_permission)
    e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
        Graph.str(R.string.err_offline)
    e is MissingYouTubeKeyException -> Graph.str(R.string.err_no_youtube_key)
    e is IOException -> Graph.str(R.string.err_offline)
    else -> Graph.str(R.string.err_generic)
}
