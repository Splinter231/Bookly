package kz.aitu.bookly.data.remote.api

import kz.aitu.bookly.data.remote.model.BooksResponseDto
import kz.aitu.bookly.data.remote.model.VolumeInfoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BooksApi {

    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("startIndex") startIndex: Int,
        @Query("maxResults") maxResults: Int = 20
    ): BooksResponseDto

    @GET("volumes/{bookId}")
    suspend fun getBook(@Path("bookId") bookId: String): VolumeInfoDto
}
