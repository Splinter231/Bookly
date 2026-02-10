package kz.aitu.bookly.data.local.dao

import androidx.room.*
import kz.aitu.bookly.data.local.entity.UserBookStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserBookStatusDao {
    @Query("SELECT * FROM user_book_statuses WHERE userId = :userId")
    fun getStatusesForUser(userId: String): Flow<List<UserBookStatusEntity>>

    @Query("SELECT * FROM user_book_statuses WHERE userId = :userId AND bookId = :bookId")
    suspend fun getStatus(userId: String, bookId: String): UserBookStatusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatuses(statuses: List<UserBookStatusEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: UserBookStatusEntity)

    @Query("DELETE FROM user_book_statuses WHERE userId = :userId AND bookId = :bookId")
    suspend fun deleteStatus(userId: String, bookId: String)
}
