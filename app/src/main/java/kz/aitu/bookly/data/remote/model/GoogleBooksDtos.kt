package kz.aitu.bookly.data.remote.model

import com.google.gson.annotations.SerializedName

data class BooksResponseDto(
    val items: List<BookItemDto>?
)

data class BookItemDto(
    val id: String,
    val volumeInfo: VolumeInfoDto
)

data class ImageLinksDto(
    val thumbnail: String?
)
