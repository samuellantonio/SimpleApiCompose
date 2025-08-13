package com.example.simpleapicompose.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simpleapicompose.data.model.Post
import com.example.simpleapicompose.domain.PostRepository
import kotlinx.coroutines.launch

sealed class PostUiState {
    object Loading : PostUiState()
    data class Success(val posts: List<Post>) : PostUiState()
    data class Error(val message: String) : PostUiState()
}

class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    var uiState: PostUiState by mutableStateOf(PostUiState.Loading)
        private set

    private var allPosts: List<Post> = emptyList()

    var filters: PostFilters by mutableStateOf(PostFilters())
        private set

    val filteredPosts: List<Post>
        get() = applyFilters()

    init { loadPosts() }

    fun loadPosts() {
        uiState = PostUiState.Loading
        viewModelScope.launch {
            try {
                allPosts = repository.fetchPosts()
                uiState = PostUiState.Success(allPosts)
            } catch (e: Exception) {
                uiState = PostUiState.Error(e.localizedMessage ?: "Error desconocido")
            }
        }
    }

    fun updateQuery(q: String) { filters = filters.copy(query = q) }
    fun updateUserId(uid: Int?) { filters = filters.copy(userId = uid) }
    fun updateMaxItems(n: Int?) { filters = filters.copy(maxItems = n) }
    fun updateSortBy(s: SortBy) { filters = filters.copy(sortBy = s) }

    private fun applyFilters(): List<Post> {
        var result = allPosts

        val q = filters.query.trim()
        if (q.isNotEmpty()) {
            result = result.filter { p ->
                p.title.contains(q, ignoreCase = true) ||
                        p.body.contains(q, ignoreCase = true)
            }
        }

        filters.userId?.let { uid ->
            result = result.filter { it.userId == uid }
        }

        result = when (filters.sortBy) {
            SortBy.TITLE_ASC -> result.sortedBy { it.title.lowercase() }
            SortBy.TITLE_DESC -> result.sortedByDescending { it.title.lowercase() }
            SortBy.ID_ASC -> result.sortedBy { it.id }
            SortBy.ID_DESC -> result.sortedByDescending { it.id }
            SortBy.NONE -> result
        }

        filters.maxItems?.let { n -> result = result.take(n) }

        return result
    }
}
