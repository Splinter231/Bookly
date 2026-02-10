package kz.aitu.bookly.domain.repository

import kz.aitu.bookly.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BooksRepository {
    suspend fun searchBooks(query: String, page: Int): Result<List<Book>>
    suspend fun getBookDetails(bookId: String): Result<Book>
    
    // Методы для работы с кешем
    fun getCachedBooks(): Flow<List<Book>>
    suspend fun getBookById(id: String): Book?

    suspend fun getRecommendations(category: String): Result<List<Book>>
}
