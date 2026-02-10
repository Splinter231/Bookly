package kz.aitu.bookly.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kz.aitu.bookly.data.repository.AuthRepositoryImpl
import kz.aitu.bookly.data.repository.BooksRepositoryImpl
import kz.aitu.bookly.data.repository.UserContentRepositoryImpl
import kz.aitu.bookly.domain.repository.AuthRepository
import kz.aitu.bookly.domain.repository.BooksRepository
import kz.aitu.bookly.domain.repository.UserContentRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBooksRepository(
        booksRepositoryImpl: BooksRepositoryImpl
    ): BooksRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserContentRepository(
        userContentRepositoryImpl: UserContentRepositoryImpl
    ): UserContentRepository
}
