package com.toby1907.str3ky.repository

import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.data.UserDao
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class UserRepositoryEnsureDefaultUserTest {

    private class FakeUserDao(initialUsers: List<User> = emptyList()) : UserDao {
        private val state = MutableStateFlow(initialUsers)
        var insertCount = 0
        private var nextId = 1

        override suspend fun insertUser(user: User): Long {
            insertCount++
            val assignedId = user.id ?: nextId++
            val stored = user.copy(id = assignedId)
            state.value = state.value + stored
            return assignedId.toLong()
        }

        override suspend fun updateUser(user: User) {
            state.value = state.value.map { if (it.id == user.id) user else it }
        }

        override fun getUser(): Flow<List<User>> = state

        override suspend fun deleteUsers(vararg users: User) {
            val ids = users.mapNotNull { it.id }.toSet()
            state.value = state.value.filterNot { it.id in ids }
        }
    }

    @Test
    fun ensureDefaultUser_createsSingleUserWhenEmpty() = runTest {
        val dao = FakeUserDao()
        val repo = UserRepositoryImpl(dao)

        val user = repo.ensureDefaultUser()

        assertNotNull(user.id)
        assertEquals(1, dao.insertCount)
        assertEquals(0.0, user.totalHoursSpent, 0.0)
        assertEquals(0, user.longestStreak)
    }

    @Test
    fun ensureDefaultUser_returnsExistingUserWithoutDuplicateInsert() = runTest {
        val existing = User(
            id = 42,
            totalHoursSpent = 12.5,
            achievementsUnlocked = emptyList(),
            longestStreak = 7
        )
        val dao = FakeUserDao(listOf(existing))
        val repo = UserRepositoryImpl(dao)

        val user = repo.ensureDefaultUser()

        assertEquals(42, user.id)
        assertEquals(12.5, user.totalHoursSpent, 0.0)
        assertEquals(0, dao.insertCount)
    }

    @Test
    fun ensureDefaultUser_isAtomicUnderConcurrentCalls() = runTest {
        val dao = FakeUserDao()
        val repo = UserRepositoryImpl(dao)

        val results = (1..5).map { async { repo.ensureDefaultUser() } }.awaitAll()

        assertEquals(1, dao.insertCount)
        assertEquals(1, results.map { it.id }.distinct().size)
    }
}
