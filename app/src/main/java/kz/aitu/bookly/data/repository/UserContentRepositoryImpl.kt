package kz.aitu.bookly.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import kz.aitu.bookly.data.local.dao.UserBookStatusDao
import kz.aitu.bookly.data.local.mapper.toDomain
import kz.aitu.bookly.data.local.mapper.toEntity
import kz.aitu.bookly.domain.model.Book
import kz.aitu.bookly.domain.model.Review
import kz.aitu.bookly.domain.model.UserBookStatus
import kz.aitu.bookly.domain.repository.BooksRepository
import kz.aitu.bookly.domain.repository.UserContentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.launch
import kotlinx.coroutines.GlobalScope

@Singleton
class UserContentRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val booksRepository: BooksRepository,
    private val auth: FirebaseAuth,
    private val userBookStatusDao: UserBookStatusDao
) : UserContentRepository {

    private val reviewsRef = database.getReference("reviews")
    private val userStatusesRef = database.getReference("user_statuses")

    override fun getReviews(bookId: String): Flow<List<Review>> = callbackFlow {
        val query = reviewsRef.orderByChild("bookId").equalTo(bookId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val reviews = snapshot.children.mapNotNull { it.getValue(Review::class.java) }
                    .sortedByDescending { it.timestamp }
                trySend(reviews)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override fun getAverageRating(bookId: String): Flow<Double> {
        return getReviews(bookId).map { reviews ->
            if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
        }
    }

    override suspend fun addReview(review: Review): Result<Unit> {
        return try {
            val key = reviewsRef.push().key ?: return Result.failure(Exception("Failed to get key"))
            val finalReview = review.copy(id = key, timestamp = System.currentTimeMillis())
            reviewsRef.child(key).setValue(finalReview).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserBookStatus(userId: String, bookId: String): Flow<UserBookStatus?> = callbackFlow {
        // Сначала пробуем получить из локальной БД
        val localStatus = userBookStatusDao.getStatus(userId, bookId)?.toDomain()
        trySend(localStatus)

        val ref = userStatusesRef.child(userId).child(bookId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.getValue(UserBookStatus::class.java)
                if (status != null) {
                    trySend(status)
                    // Сохраняем в локальную БД для офлайна
                    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                    GlobalScope.launch {
                        userBookStatusDao.insertStatus(status.toEntity())
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // Если нет сети, мы уже отправили локальный статус
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun updateUserBookStatus(status: UserBookStatus): Result<Unit> {
        return try {
            val updatedStatus = status.copy(lastUpdated = System.currentTimeMillis())
            // Сохраняем в Firebase
            userStatusesRef.child(status.userId).child(status.bookId)
                .setValue(updatedStatus).await()
            // Сохраняем в локальную БД
            userBookStatusDao.insertStatus(updatedStatus.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserLibrary(userId: String): Flow<List<UserBookStatus>> = callbackFlow {
        // Сначала берем из локальной БД
        val localStatuses = userBookStatusDao.getStatusesForUser(userId)
            .map { entities -> entities.map { it.toDomain() } }
        
        val ref = userStatusesRef.child(userId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val statuses = snapshot.children.mapNotNull { it.getValue(UserBookStatus::class.java) }
                trySend(statuses)
                // Кэшируем всё в локальную БД
                @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
                GlobalScope.launch {
                    userBookStatusDao.insertStatuses(statuses.map { it.toEntity() })
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // Ошибка или офлайн - полагаемся на локальную БД через flow выше
            }
        }
        
        // Объединяем локальный поток и Firebase
        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
        val collectionJob = GlobalScope.launch {
            localStatuses.collect { trySend(it) }
        }

        ref.addValueEventListener(listener)
        awaitClose { 
            ref.removeEventListener(listener)
            collectionJob.cancel()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getSavedBooks(): Flow<List<Book>> {
        val userId = auth.currentUser?.uid ?: return flowOf(emptyList())
        return getUserLibrary(userId).flatMapLatest { statuses ->
            if (statuses.isEmpty()) return@flatMapLatest flowOf(emptyList())
            
            val bookFlows = statuses.map { status ->
                flow {
                    val cachedBook = booksRepository.getBookById(status.bookId)
                    if (cachedBook != null) {
                        emit(cachedBook)
                    } else {
                        val remoteBook = booksRepository.getBookDetails(status.bookId).getOrNull()
                        emit(remoteBook)
                    }
                }
            }
            
            combine(bookFlows) { books ->
                books.filterNotNull().toList()
            }
        }
    }
}
