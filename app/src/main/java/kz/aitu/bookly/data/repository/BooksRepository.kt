package kz.aitu.bookly.data.repository

import kz.aitu.bookly.data.remote.RetrofitProvider
import kz.aitu.bookly.data.remote.mapper.toDomain
import kz.aitu.bookly.domain.model.Book

class BooksRepository {

    suspend fun searchBooks(
        query: String,
        page: Int
    ): List<Book> {
        val startIndex = page * 20
        val response = RetrofitProvider.booksApi
            .searchBooks(query, startIndex)

        return response.items
            ?.map { it.toDomain() }
            ?: emptyList()
    }
}
