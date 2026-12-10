package com.toby1907.str3ky.repository

import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.data.UserDao
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.ui.achievements.achievementIdentity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import android.util.Log


class UserRepositoryImpl @Inject constructor(private val userDao: UserDao) : UserRepository {
    private val mutex = Mutex()

    override suspend fun save(user: User) {
        userDao.insertUser(user)
    }

    override fun getUser(): Flow<List<User>> {
        return userDao.getUser()
    }

    override suspend fun deleteUsers(vararg users: User) {
        userDao.deleteUsers(*users)
    }

    override suspend fun update(user: User) {
        userDao.updateUser(user)
    }

    override suspend fun updateUserAtomically(transform: suspend (User) -> User) {
        // Use a coroutine Mutex so we can safely call suspend functions inside the critical section
        mutex.withLock {
            val users = userDao.getUser().first()
            if (users.isNotEmpty()) {
                val current = users[0]
                val merged = transform(current)
                userDao.updateUser(merged)
            }
        }
    }

    override suspend fun addAchievementsAtomically(achievementsToAdd: List<Achievement>): List<Achievement> {
        return mutex.withLock {
            val users = userDao.getUser().first()
            if (users.isEmpty()) return@withLock emptyList()
            val current = users[0]
            val existingIdentities = current.achievementsUnlocked.map { achievementIdentity(it) }.toSet()
            val actuallyToAdd = achievementsToAdd.filter {
                val identity = achievementIdentity(it)
                identity !in existingIdentities && it.name !in existingIdentities
            }
            if (actuallyToAdd.isEmpty()) {
                Log.d("UserRepo", "addAchievementsAtomically: nothing to add (requested=${achievementsToAdd.map { achievementIdentity(it) }})")
                return@withLock emptyList()
            }
            val merged = (current.achievementsUnlocked + actuallyToAdd).distinctBy { achievementIdentity(it) }
            val updated = current.copy(achievementsUnlocked = merged)
            userDao.updateUser(updated)
            Log.d("UserRepo", "addAchievementsAtomically: added=${actuallyToAdd.map { achievementIdentity(it) }}")
            actuallyToAdd
        }
    }

    override suspend fun ensureDefaultUser(): User {
        return mutex.withLock {
            val existing = userDao.getUser().first().firstOrNull()
            if (existing != null && existing.id != null) {
                return@withLock existing
            }
            val defaultUser = User(
                totalHoursSpent = 0.0,
                achievementsUnlocked = emptyList(),
                longestStreak = 0
            )
            val insertedId = userDao.insertUser(defaultUser)
            defaultUser.copy(id = insertedId.toInt())
        }
    }
}















