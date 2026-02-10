package kz.aitu.bookly.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.model.ReadingStatus
import kz.aitu.bookly.domain.model.Review
import kz.aitu.bookly.domain.model.UserBookStatus
import kz.aitu.bookly.domain.repository.AuthRepository
import kz.aitu.bookly.domain.repository.BooksRepository
import kz.aitu.bookly.domain.repository.UserContentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BookDetailsUiState {
    object Loading : BookDetailsUiState()
    data class Success(val book: Book) : BookDetailsUiState()
    data class Error(val message: String) : BookDetailsUiState()
}

@HiltViewModel
class BookDetailsViewModel @Inject constructor(
    private val booksRepository: BooksRepository,
    private val userContentRepository: UserContentRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val bookId: String = checkNotNull(savedStateHandle["bookId"])

    private val _uiState = MutableStateFlow<BookDetailsUiState>(BookDetailsUiState.Loading)
    val uiState: StateFlow<BookDetailsUiState> = _uiState

    private val _recommendations = MutableStateFlow<List<Book>>(emptyList())
    val recommendations: StateFlow<List<Book>> = _recommendations

    val reviews = userContentRepository.getReviews(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userBookStatus = authRepository.currentUser.flatMapLatest { user ->
        if (user != null) {
            userContentRepository.getUserBookStatus(user.uid, bookId)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        loadBook()
    }

    fun loadBook() {
        _uiState.value = BookDetailsUiState.Loading
        viewModelScope.launch {
            booksRepository.getBookDetails(bookId).fold(
                onSuccess = { loadedBook ->
                    _uiState.value = BookDetailsUiState.Success(loadedBook)
                    // Формируем более точный поисковый запрос для рекомендаций
                    val category = loadedBook.categories.firstOrNull()
                    val titleWords = loadedBook.title.split(" ").take(2).joinToString(" ")
                    val smartQuery = if (category != null && category.isNotBlank()) {
                        "\"$titleWords\"+subject:\"$category\""
                    } else {
                        titleWords
                    }
                    loadRecommendations(smartQuery)
                },
                onFailure = { error ->
                    _uiState.value = BookDetailsUiState.Error(error.message ?: "Failed to load book details")
                }
            )
        }
    }

    private fun loadRecommendations(query: String) {
        viewModelScope.launch {
            booksRepository.getRecommendations(query).onSuccess { recommendedBooks ->
                _recommendations.value = recommendedBooks.filter { it.id != bookId }
            }
        }
    }

    fun updateStatus(status: ReadingStatus) {
        viewModelScope.launch {
            val currentUserId = authRepository.currentUser.first()?.uid ?: return@launch
            val currentStatus = userBookStatus.value ?: UserBookStatus(bookId, currentUserId, status)
            userContentRepository.updateUserBookStatus(currentStatus.copy(status = status))
        }
    }
    
    fun updateProgress(progress: Int) {
        viewModelScope.launch {
            val currentUserId = authRepository.currentUser.first()?.uid ?: return@launch
            val currentStatus = userBookStatus.value ?: UserBookStatus(bookId, currentUserId, ReadingStatus.READING)
            userContentRepository.updateUserBookStatus(currentStatus.copy(progress = progress))
        }
    }

    fun addReview(comment: String, rating: Int) {
        viewModelScope.launch {
            val user = authRepository.currentUser.first() ?: return@launch
            val review = Review(
                bookId = bookId,
                userId = user.uid,
                userName = user.email ?: "Anonymous",
                comment = comment,
                rating = rating
            )
            userContentRepository.addReview(review)
        }
    }
}
