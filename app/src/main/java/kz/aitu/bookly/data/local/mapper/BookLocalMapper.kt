package kz.aitu.bookly.data.local.mapper

import kz.aitu.bookly.data.local.entity.BookEntity
import kz.aitu.bookly.domain.model.Book

fun BookEntity.toDomain(): Book {
    return Book(
        id = id,
        title = title,
        authors = authors,
        description = description,
        imageUrl = imageUrl,
        previewLink = "" // Local cache might not have it initially
    )
}

fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        authors = authors,
        description = description,
        imageUrl = imageUrl,
        lastUpdated = System.currentTimeMillis()
    )
}
