package kz.aitu.bookly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kz.aitu.bookly.data.local.dao.BookDao
import kz.aitu.bookly.data.local.dao.UserBookStatusDao
import kz.aitu.bookly.data.local.entity.BookEntity
import kz.aitu.bookly.data.local.entity.UserBookStatusEntity
import kz.aitu.bookly.data.local.util.Converters

@Database(entities = [BookEntity::class, UserBookStatusEntity::class], version = 5, exportSchema = false)
@TypeConverters(Converters::class)
abstract class BooklyDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun userBookStatusDao(): UserBookStatusDao
}
