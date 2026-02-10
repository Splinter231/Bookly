package kz.aitu.bookly.data.repository

import kz.aitu.bookly.data.local.dao.BookDao
import kz.aitu.bookly.data.mapper.toDomain
import kz.aitu.bookly.data.mapper.toEntity
import kz.aitu.bookly.data.remote.api.BooksApi
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.repository.BooksRepository
import kz.aitu.bookly.util.AppLogger
import kz.aitu.bookly.util.retryIO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BooksRepositoryImpl @Inject constructor(
    private val api: BooksApi,
    private val dao: BookDao
) : BooksRepository {

    override suspend fun searchBooks(query: String, page: Int): Result<List<Book>> {
        return try {
            val startIndex = page * 20
            val response = retryIO { api.searchBooks(query, startIndex) }
            val books = response.items?.map { it.toDomain() } ?: emptyList()
            
            // Кешируем все загруженные книги
            if (books.isNotEmpty()) {
                dao.insertBooks(books.map { it.toEntity() })
            }
            Result.success(books)
        } catch (e: Exception) {
            AppLogger.e("Error searching books: ${e.message}", e)
            // При ошибке сети, пытаемся отдать кеш только для первой страницы
            if (page == 0) {
                val cachedBooks = dao.getAllBooks().first().map { it.toDomain() }
                if (cachedBooks.isNotEmpty()) {
                    return Result.success(cachedBooks)
                }
            }
            Result.failure(e)
        }
    }

    override suspend fun getBookDetails(bookId: String): Result<Book> {
        return try {
            val response = retryIO { api.getBook(bookId) }
            val book = response.toDomain()
            // Обновляем кеш с полной информацией о книге
            dao.insertBooks(listOf(book.toEntity()))
            Result.success(book)
        } catch (e: Exception) {
            AppLogger.e("Error getting book details: ${e.message}", e)
            val cachedBook = dao.getBookById(bookId)?.toDomain()
            if (cachedBook != null) {
                Result.success(cachedBook)
            } else {
                Result.failure(e)
            }
        }
    }

    override fun getCachedBooks(): Flow<List<Book>> {
        return dao.getAllBooks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getBookById(id: String): Book? {
        return dao.getBookById(id)?.toDomain()
    }

    override suspend fun getRecommendations(query: String): Result<List<Book>> {
        return try {
            val response = retryIO { api.searchBooks(query, 0, 10) }
            val books = response.items?.map { it.toDomain() } ?: emptyList()
            Result.success(books)
        } catch (e: Exception) {
            AppLogger.e("Error getting recommendations: ${e.message}", e)
            Result.failure(e)
        }
    }
}
