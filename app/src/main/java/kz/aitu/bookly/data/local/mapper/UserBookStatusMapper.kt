package kz.aitu.bookly.data.local.mapper

import kz.aitu.bookly.data.local.entity.UserBookStatusEntity
import kz.aitu.bookly.domain.model.UserBookStatus

fun UserBookStatusEntity.toDomain(): UserBookStatus {
    return UserBookStatus(
        bookId = bookId,
        userId = userId,
        status = status,
        progress = progress,
        lastUpdated = lastUpdated
    )
}

fun UserBookStatus.toEntity(): UserBookStatusEntity {
    return UserBookStatusEntity(
        bookId = bookId,
        userId = userId,
        status = status,
        progress = progress,
        lastUpdated = lastUpdated
    )
}
