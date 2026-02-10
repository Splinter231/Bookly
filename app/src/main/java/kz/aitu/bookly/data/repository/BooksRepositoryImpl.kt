package kz.aitu.bookly.data.repository

import kz.aitu.bookly.data.local.dao.BookDao
import kz.aitu.bookly.data.mapper.toDomain
import kz.aitu.bookly.data.mapper.toEntity
import kz.aitu.bookly.data.remote.api.BooksApi
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.repository.BooksRepository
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
        try {
            val startIndex = page * 20
            val response = api.searchBooks(query, startIndex)
            val books = response.items?.map { it.toDomain() } ?: emptyList()
            
            if (page == 0 && books.isNotEmpty()) {
                dao.insertBooks(books.map { it.toEntity() })
            }
            return Result.success(books)
        } catch (e: Exception) {
            if (page == 0) {
                val cachedBooks = dao.getAllBooks().first().map { it.toDomain() }
                return if (cachedBooks.isNotEmpty()) {
                    Result.success(cachedBooks)
                } else {
                    Result.failure(e)
                }
            }
            return Result.failure(e)
        }
    }

    override suspend fun getBookDetails(bookId: String): Result<Book> {
        return try {
            val response = api.getBook(bookId)
            val book = response.toDomain(bookId)
            Result.success(book)
        } catch (e: Exception) {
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

    override suspend fun getRecommendations(category: String): Result<List<Book>> {
        // Чтобы рекомендации были точнее, мы попробуем найти книги по названию категории
        // и добавим небольшую хитрость для BookDetailsViewModel
        return try {
            val response = api.searchBooks(category, 0, 10)
            val books = response.items?.map { it.toDomain() } ?: emptyList()
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
