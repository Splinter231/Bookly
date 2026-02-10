package kz.aitu.bookly.data.remote.model

data class VolumeInfoDto(
    val title: String?,
    val authors: List<String>?,
    val description: String?,
    val imageLinks: ImageLinksDto?,
    val previewLink: String?,
    val categories: List<String>?
)
