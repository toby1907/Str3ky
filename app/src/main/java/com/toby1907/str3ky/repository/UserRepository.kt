package com.toby1907.str3ky.repository

import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.data.Achievement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface UserRepository {
    suspend fun save(user: User)
    fun getUser(): Flow<List<User>>
    suspend  fun deleteUsers(vararg users: User)
    suspend fun update(user: User)
    // Atomically read & update the current user.
    suspend fun updateUserAtomically(transform: suspend (User) -> User)

    // Atomically add achievements to the current user and return the list of achievements that were actually added
    suspend fun addAchievementsAtomically(achievementsToAdd: List<Achievement>): List<Achievement>

    // Atomically return the current user or create and persist a default user if none exists yet.
    suspend fun ensureDefaultUser(): User {
        val existing = getUser().first().firstOrNull()
        if (existing != null) return existing
        val created = User(
            totalHoursSpent = 0.0,
            achievementsUnlocked = emptyList(),
            longestStreak = 0
        )
        save(created)
        return getUser().first().firstOrNull() ?: created
    }
}
















