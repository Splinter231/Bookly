package kz.aitu.bookly.domain.model

enum class ReadingStatus {
    WANT_TO_READ, READING, COMPLETED, DROPPED
}

data class UserBookStatus(
    val bookId: String = "",
    val userId: String = "",
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val progress: Int = 0, // pages or percentage
    val totalPages: Int = 0,
    val lastUpdated: Long = 0L
)
