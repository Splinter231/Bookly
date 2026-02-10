package kz.aitu.bookly.data.local.entity

import androidx.room.Entity
import kz.aitu.bookly.domain.model.ReadingStatus

@Entity(tableName = "user_book_statuses", primaryKeys = ["userId", "bookId"])
data class UserBookStatusEntity(
    val bookId: String,
    val userId: String,
    val status: ReadingStatus,
    val progress: Int,
    val lastUpdated: Long
)
