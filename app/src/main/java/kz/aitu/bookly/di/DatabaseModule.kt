package kz.aitu.bookly.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kz.aitu.bookly.data.local.BooklyDatabase
import kz.aitu.bookly.data.local.dao.BookDao
import kz.aitu.bookly.data.local.dao.UserBookStatusDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BooklyDatabase {
        return Room.databaseBuilder(
            context,
            BooklyDatabase::class.java,
            "bookly_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideBookDao(database: BooklyDatabase): BookDao {
        return database.bookDao()
    }

    @Provides
    fun provideUserBookStatusDao(database: BooklyDatabase): UserBookStatusDao {
        return database.userBookStatusDao()
    }
}
