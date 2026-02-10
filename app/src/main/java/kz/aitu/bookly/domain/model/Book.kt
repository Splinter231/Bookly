package kz.aitu.bookly.domain.model

data class Book(
    val id: String,
    val title: String,
    val authors: String,
    val description: String,
    val imageUrl: String,
    val previewLink: String = "",
    val categories: List<String> = emptyList()
)
