package kz.aitu.bookly.data.remote.mapper

import kz.aitu.bookly.data.remote.model.BookItemDto
import kz.aitu.bookly.domain.model.Book

fun BookItemDto.toDomain(): Book {
    return Book(
        id = id,
        title = volumeInfo.title ?: "Unknown title",
        authors = volumeInfo.authors?.joinToString(", ") ?: "Unknown author",
        description = volumeInfo.description ?: "No description",
        imageUrl = volumeInfo.imageLinks?.thumbnail?.replace("http://", "https://") ?: "",
        previewLink = volumeInfo.previewLink ?: "",
        categories = volumeInfo.categories ?: emptyList()
    )
}
