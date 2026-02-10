package kz.aitu.bookly.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.repository.AuthRepository
import kz.aitu.bookly.domain.repository.BooksRepository
import kz.aitu.bookly.domain.repository.UserContentRepository
import kz.aitu.bookly.util.NetworkMonitor
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val booksRepository: BooksRepository,
    private val authRepository: AuthRepository,
    private val userContentRepository: UserContentRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    val isOnline = networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private var currentPage = 0
    private var isFetching = false
    private var lastQuery = "Android development"
    private var isEndReached = false

    init {
        observeSearchQuery()
        observeNetwork()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online && (_uiState.value is SearchUiState.Error || _uiState.value is SearchUiState.Idle)) {
                    searchBooks(lastQuery, newSearch = true)
                }
            }
        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .collectLatest { query ->
                    val targetQuery = if (query.isBlank()) "Android development" else query
                    if (targetQuery.length >= 2 || query.isEmpty()) {
                        searchBooks(targetQuery, newSearch = true)
                    }
                }
        }
    }

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun searchBooks(query: String = lastQuery, newSearch: Boolean = false) {
        if (!isOnline.value) {
            _uiState.value = SearchUiState.Error("No internet connection. Please turn on internet to see books.")
            return
        }

        val trimmedQuery = query.trim()
        if (isFetching || (isEndReached && !newSearch) || (trimmedQuery.isEmpty() && query.isNotEmpty())) return
        
        isFetching = true
        val currentState = _uiState.value
        
        if (newSearch) {
            currentPage = 0
            isEndReached = false
            lastQuery = trimmedQuery
            _uiState.value = SearchUiState.Loading
        } else if (currentState is SearchUiState.Success) {
            _uiState.value = currentState.copy(isLoadingMore = true)
        }

        viewModelScope.launch {
            booksRepository.searchBooks(trimmedQuery, currentPage).fold(
                onSuccess = { newBooks ->
                    if (newBooks.isEmpty()) {
                        isEndReached = true
                    }
                    val currentBooks = if (newSearch) emptyList() else (currentState as? SearchUiState.Success)?.books ?: emptyList()
                    _uiState.value = SearchUiState.Success(
                        books = currentBooks + newBooks,
                        isLoadingMore = false
                    )
                    currentPage++
                },
                onFailure = { error ->
                    _uiState.value = SearchUiState.Error(error.message ?: "An error occurred")
                }
            )
            isFetching = false
        }
    }

    fun getAverageRating(bookId: String): Flow<Double> {
        return userContentRepository.getAverageRating(bookId)
    }
    
    fun signOut() {
        authRepository.signOut()
    }
}

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val books: List<Book>, val isLoadingMore: Boolean = false) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}
