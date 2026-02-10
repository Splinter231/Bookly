package kz.aitu.bookly.domain.repository

import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.model.Review
import kz.aitu.bookly.domain.model.UserBookStatus
import kotlinx.coroutines.flow.Flow

interface UserContentRepository {
    fun getReviews(bookId: String): Flow<List<Review>>
    fun getAverageRating(bookId: String): Flow<Double>
    suspend fun addReview(review: Review): Result<Unit>

    fun getUserBookStatus(userId: String, bookId: String): Flow<UserBookStatus?>
    suspend fun updateUserBookStatus(status: UserBookStatus): Result<Unit>
    fun getUserLibrary(userId: String): Flow<List<UserBookStatus>>
    
    fun getSavedBooks(): Flow<List<Book>>
}
