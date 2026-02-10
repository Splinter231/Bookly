package kz.aitu.bookly

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kz.aitu.bookly.data.repository.AuthRepositoryImpl
import kz.aitu.bookly.domain.repository.AuthRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class AuthRepositoryTest {

    private lateinit var authRepository: AuthRepository
    private val firebaseAuth: FirebaseAuth = mock(FirebaseAuth::class.java)

    @Before
    fun setup() {
        authRepository = AuthRepositoryImpl(firebaseAuth)
    }

    @Test
    fun `isUserLoggedIn returns true when firebase user is not null`() {
        `when`(firebaseAuth.currentUser).thenReturn(mock(FirebaseUser::class.java))
        val result = authRepository.isUserLoggedIn()
        assertTrue(result)
    }

    @Test
    fun `isUserLoggedIn returns false when firebase user is null`() {
        `when`(firebaseAuth.currentUser).thenReturn(null)
        val result = authRepository.isUserLoggedIn()
        assertEquals(false, result)
    }
}
