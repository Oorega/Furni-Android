
package com.example.furni

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.entity.User
import com.example.furni.ui.auth.AuthViewModel
import com.example.furni.util.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthenticationTest {

    private lateinit var context: Context
    private lateinit var database: FurniDatabase
    private lateinit var authViewModel: AuthViewModel

    private val prefsName = "furni_prefs"
    private val sessionKey = "logged_in_user_id"

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().clear().commit()

        database = Room.inMemoryDatabaseBuilder(
            context,
            FurniDatabase::class.java
        ).allowMainThreadQueries().build()

        authViewModel = AuthViewModel(database, context)
    }

    @After
    fun cleanup() {
        database.close()
    }

    private suspend fun waitForAuthResult() =
        withTimeout(5000) {
            authViewModel.uiState.first {
                !it.isLoading && (it.isSuccess || it.error != null)
            }
        }

    @Test
    fun registerWithValidData_succeedsAndSavesSession() = runBlocking {
        authViewModel.register(
            "Sara Mohsen",
            "sara@example.com",
            "Password123"
        )

        val result = waitForAuthResult()

        assertTrue(result.isSuccess)
        assertNull(result.error)

        val userId = context.getSharedPreferences(
            prefsName, Context.MODE_PRIVATE
        ).getLong(sessionKey, -1L)

        assertTrue(userId > 0)

        val savedUser = database.userDao().getUserById(userId)

        assertNotNull(savedUser)
        assertEquals("sara@example.com", savedUser?.email)
    }

    @Test
    fun registerWithDuplicateEmail_fails() = runBlocking {
        database.userDao().insertUser(
            User(
                firstName = "Sara",
                lastName = "Mohsen",
                email = "sara@example.com",
                password = "Password123"
            )
        )

        authViewModel.register(
            "Another User",
            "sara@example.com",
            "Password456"
        )

        val result = waitForAuthResult()

        assertFalse(result.isSuccess)
        assertNotNull(result.error)
    }

    @Test
    fun registerWithInvalidEmail_fails() = runBlocking {
        authViewModel.register(
            "Sara Mohsen",
            "invalid-email",
            "Password123"
        )

        val result = waitForAuthResult()

        assertFalse(result.isSuccess)
        assertEquals(
            "Please enter a valid email address",
            result.error
        )
    }

    @Test
    fun registerWithWeakPassword_fails() = runBlocking {
        authViewModel.register(
            "Sara Mohsen",
            "sara@example.com",
            "password"
        )

        val result = waitForAuthResult()

        assertFalse(result.isSuccess)
        assertNotNull(result.error)
    }

    @Test
    fun loginWithCorrectCredentials_succeedsAndSavesSession() = runBlocking {
        val userId = database.userDao().insertUser(
            User(
                firstName = "Sara",
                lastName = "Mohsen",
                email = "sara@example.com",
                password = "Password123"
            )
        )

        authViewModel.login(
            "sara@example.com",
            "Password123"
        )

        val result = waitForAuthResult()

        assertTrue(result.isSuccess)

        val savedId = context.getSharedPreferences(
            prefsName, Context.MODE_PRIVATE
        ).getLong(sessionKey, -1L)

        assertEquals(userId, savedId)
    }

    @Test
    fun loginWithWrongPassword_failsAndDoesNotCreateSession() = runBlocking {
        database.userDao().insertUser(
            User(
                firstName = "Sara",
                lastName = "Mohsen",
                email = "sara@example.com",
                password = "Password123"
            )
        )

        authViewModel.login(
            "sara@example.com",
            "WrongPassword123"
        )

        val result = waitForAuthResult()

        assertFalse(result.isSuccess)
        assertEquals("Invalid email or password", result.error)

        val savedId = context.getSharedPreferences(
            prefsName, Context.MODE_PRIVATE
        ).getLong(sessionKey, -1L)

        assertEquals(-1L, savedId)
    }

    @Test
    fun sessionManager_returnsSavedUserId() = runBlocking {
        val userId = 15L

        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putLong(sessionKey, userId)
            .commit()

        val sessionManager = SessionManager(context)

        assertEquals(userId, sessionManager.getUserId())
    }

    @Test
    fun sessionManager_returnsNullWhenNoSessionExists() {
        val sessionManager = SessionManager(context)

        assertNull(sessionManager.getUserId())
    }
}
