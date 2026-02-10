package kz.aitu.bookly.domain.model

data class Review(
    val id: String = "",
    val bookId: String = "",
    val userId: String = "",
    val userName: String = "",
    val comment: String = "",
    val rating: Int = 0,
    val timestamp: Long = 0L
)
