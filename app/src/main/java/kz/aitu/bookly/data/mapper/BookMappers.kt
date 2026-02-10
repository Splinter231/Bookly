package kz.aitu.bookly.data.mapper

import kz.aitu.bookly.data.local.entity.BookEntity
import kz.aitu.bookly.data.remote.model.BookItemDto
import kz.aitu.bookly.data.remote.model.VolumeInfoDto
import kz.aitu.bookly.domain.model.Book

// Remote Item to Domain
fun BookItemDto.toDomain(): Book {
    return Book(
        id = id,
        title = volumeInfo.title ?: "No Title",
        authors = volumeInfo.authors?.joinToString(", ") ?: "Unknown author",
        description = volumeInfo.description ?: "No description",
        imageUrl = volumeInfo.imageLinks?.thumbnail?.replace("http://", "https://") ?: "",
        previewLink = volumeInfo.previewLink ?: "",
        categories = volumeInfo.categories ?: emptyList()
    )
}

// Remote VolumeInfo to Domain (for details)
fun VolumeInfoDto.toDomain(id: String): Book {
    return Book(
        id = id,
        title = title ?: "No Title",
        authors = authors?.joinToString(", ") ?: "Unknown author",
        description = description ?: "No description",
        imageUrl = imageLinks?.thumbnail?.replace("http://", "https://") ?: "",
        previewLink = previewLink ?: "",
        categories = categories ?: emptyList()
    )
}

// Entity to Domain
fun BookEntity.toDomain(): Book {
    return Book(
        id = id,
        title = title,
        authors = authors,
        description = description,
        imageUrl = imageUrl,
        previewLink = previewLink,
        categories = categories
    )
}

// Domain to Entity
fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        authors = authors,
        description = description,
        imageUrl = imageUrl,
        previewLink = previewLink,
        categories = categories,
        lastUpdated = System.currentTimeMillis()
    )
}
