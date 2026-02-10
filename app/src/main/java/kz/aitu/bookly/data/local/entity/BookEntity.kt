package kz.aitu.bookly.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import kz.aitu.bookly.data.local.util.Converters

@Entity(
    tableName = "books",
    indices = [Index(value = ["title"]), Index(value = ["authors"])]
)
@TypeConverters(Converters::class)
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authors: String,
    val description: String,
    val imageUrl: String,
    val previewLink: String = "",
    val categories: List<String> = emptyList(),
    val lastUpdated: Long
)
