package kz.aitu.bookly.data.repository

import kz.aitu.bookly.data.remote.BooksApi
import kz.aitu.bookly.data.remote.mapper.toDomain
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.repository.BooksRepository
import javax.inject.Inject

class BooksRepositoryImpl @Inject constructor(
    private val booksApi: BooksApi
) : BooksRepository {

    override suspend fun searchBooks(query: String, page: Int): Result<List<Book>> {
        return try {
            val startIndex = page * 20
            val response = booksApi.searchBooks(query, startIndex)
            val books = response.items?.map { it.toDomain() } ?: emptyList()
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getBookDetails(bookId: String): Result<Book> {
        return try {
            val book = booksApi.getBook(bookId).toDomain()
            Result.success(book)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
