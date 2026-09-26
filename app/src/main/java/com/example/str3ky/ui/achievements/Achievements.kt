package com.example.str3ky.ui.achievements

import com.example.str3ky.R
import com.example.str3ky.data.Achievement
import com.example.str3ky.data.User
import com.florianwalther.incentivetimer.core.ui.IconKey

data class AchievementDefinition(
    val id: String,
    val name: String,
    val chanceInPercent: Int = 100,
    val iconKey: IconKey,
    val streakThresholdDays: Int? = null,
    val hoursThreshold: Int? = null,
    val description: String = "",
    val badgeDrawableRes: Int? = null
) {
    fun toAchievement(
        isUnlocked: Boolean,
        isSeen: Boolean,
        daysRemaining: Int? = null,
        hoursRemaining: Int? = null
    ): Achievement {
        return Achievement(
            achievementId = id,
            name = name,
            chanceInPercent = chanceInPercent,
            iconKey = iconKey,
            isUnlocked = isUnlocked,
            isSeen = isSeen,
            daysRemaining = daysRemaining,
            hoursRemaining = hoursRemaining,
            description = description,
            badgeDrawableRes = badgeDrawableRes
        )
    }
}

fun achievementIdentity(achievement: Achievement): String {
    val fallbackName = achievement.name.ifBlank { "" }
    return achievement.achievementId?.ifBlank { fallbackName } ?: fallbackName
}

object Achievements {
    val BEGINNER_STREAK_DEF = AchievementDefinition(
        id = "beginner-streak",
        name = "Beginner Streak",
        iconKey = IconKey.STAR,
        streakThresholdDays = 3,
        description = "Completed a 3-day streak — nice start! Keep the momentum going to earn bigger streak badges.",
        badgeDrawableRes = R.drawable.medal_bronze
    )
    val NOVICE_STREAK_DEF = AchievementDefinition(
        id = "novice-streak",
        name = "Novice Streak",
        iconKey = IconKey.TV,
        streakThresholdDays = 7,
        description = "A full week of focused sessions — great dedication. Aim for longer streaks to unlock the Master badge.",
        badgeDrawableRes = R.drawable.medal_silver
    )
    val MASTER_STREAK_DEF = AchievementDefinition(
        id = "master-streak",
        name = "Master Streak",
        iconKey = IconKey.PETS,
        streakThresholdDays = 30,
        description = "30-day streak achieved! You're building a strong habit — outstanding work.",
        badgeDrawableRes = R.drawable.medal_gold
    )
    val TIME_TRAVELER_DEF = AchievementDefinition(
        id = "time-traveler",
        name = "Time Traveler",
        iconKey = IconKey.GROUP,
        hoursThreshold = 10,
        description = "Accumulated 10 hours of focus time. Small wins add up — keep going.",
        badgeDrawableRes = R.drawable.trophy_star
    )
    val TIME_MASTER_DEF = AchievementDefinition(
        id = "time-master",
        name = "Time Master",
        iconKey = IconKey.CAKE,
        hoursThreshold = 50,
        description = "50 hours of focused work — you're mastering your time. Great achievement.",
        badgeDrawableRes = R.drawable.trophy_cup
    )
    val TIME_LORD_DEF = AchievementDefinition(
        id = "time-lord",
        name = "Time Lord",
        iconKey = IconKey.BEVERAGE,
        hoursThreshold = 100,
        description = "100 hours of focus completed — impressive dedication and consistency.",
        badgeDrawableRes = R.drawable.award_6
    )

    val allDefinitions = listOf(
        BEGINNER_STREAK_DEF,
        NOVICE_STREAK_DEF,
        MASTER_STREAK_DEF,
        TIME_TRAVELER_DEF,
        TIME_MASTER_DEF,
        TIME_LORD_DEF
    )

    val BEGINNER_STREAK = BEGINNER_STREAK_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        daysRemaining = BEGINNER_STREAK_DEF.streakThresholdDays
    )
    val NOVICE_STREAK = NOVICE_STREAK_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        daysRemaining = NOVICE_STREAK_DEF.streakThresholdDays
    )
    val MASTER_STREAK = MASTER_STREAK_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        daysRemaining = MASTER_STREAK_DEF.streakThresholdDays
    )
    val TIME_TRAVELER = TIME_TRAVELER_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        hoursRemaining = TIME_TRAVELER_DEF.hoursThreshold
    )
    val TIME_MASTER = TIME_MASTER_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        hoursRemaining = TIME_MASTER_DEF.hoursThreshold
    )
    val TIME_LORD = TIME_LORD_DEF.toAchievement(
        isUnlocked = false,
        isSeen = false,
        hoursRemaining = TIME_LORD_DEF.hoursThreshold
    )

    val allAchievements = listOf(
        BEGINNER_STREAK,
        NOVICE_STREAK,
        MASTER_STREAK,
        TIME_TRAVELER,
        TIME_MASTER,
        TIME_LORD
    )
}

private fun findDefinition(achievement: Achievement): AchievementDefinition? {
    val id = achievementIdentity(achievement)
    return Achievements.allDefinitions.firstOrNull {
        it.id == id || it.name == achievement.name
    }
}

private fun streakThresholdFor(achievement: Achievement): Int {
    return findDefinition(achievement)?.streakThresholdDays ?: achievement.daysRemaining ?: 0
}

private fun hoursThresholdFor(achievement: Achievement): Int {
    return findDefinition(achievement)?.hoursThreshold ?: achievement.hoursRemaining ?: 0
}

fun calculateStreakAchievementProgress(user: User, achievement: Achievement): Achievement {
    val threshold = streakThresholdFor(achievement)
    val daysRemaining = (threshold - user.longestStreak).coerceAtLeast(0)
    return achievement.copy(daysRemaining = daysRemaining)
}

fun calculateTimeAchievementProgress(user: User, achievement: Achievement): Achievement {
    val threshold = hoursThresholdFor(achievement)
    val hoursRemaining = (threshold - user.totalHoursSpent).coerceAtLeast(0.0)
    return achievement.copy(hoursRemaining = hoursRemaining.toInt())
}

fun getUpdatedAchievements(user: User): List<Achievement> {
    val seenByIdentity = user.achievementsUnlocked.associate { achievementIdentity(it) to it.isSeen }
    val seenByName = user.achievementsUnlocked.associate { it.name to it.isSeen }
    val unlockedByIdentity = user.achievementsUnlocked.map { achievementIdentity(it) }.toSet()
    val unlockedByName = user.achievementsUnlocked.map { it.name }.toSet()

    return Achievements.allDefinitions.map { definition ->
        val thresholdDays = definition.streakThresholdDays
        val thresholdHours = definition.hoursThreshold
        val isUnlocked = when {
            thresholdDays != null -> user.longestStreak >= thresholdDays
            thresholdHours != null -> user.totalHoursSpent >= thresholdHours
            else -> false
        }
        val identity = definition.id
        definition.toAchievement(
            isUnlocked = isUnlocked || unlockedByIdentity.contains(identity) || unlockedByName.contains(definition.name),
            isSeen = seenByIdentity[identity] ?: seenByName[definition.name] ?: false,
            daysRemaining = thresholdDays?.let { (it - user.longestStreak).coerceAtLeast(0) },
            hoursRemaining = thresholdHours?.let { (it - user.totalHoursSpent).toInt().coerceAtLeast(0) }
        )
    }
}

fun getNewlyUnlockedAchievements(user: User): List<Achievement> {
    val currentKeys = user.achievementsUnlocked.map { achievementIdentity(it) }.toSet()

    return Achievements.allDefinitions.filter { definition ->
        val met = when {
            definition.streakThresholdDays != null -> user.longestStreak >= definition.streakThresholdDays
            definition.hoursThreshold != null -> user.totalHoursSpent >= definition.hoursThreshold
            else -> false
        }
        met && !currentKeys.contains(definition.id) && !currentKeys.contains(definition.name)
    }.map { definition ->
        definition.toAchievement(
            isUnlocked = true,
            isSeen = false,
            daysRemaining = definition.streakThresholdDays?.let { (it - user.longestStreak).coerceAtLeast(0) },
            hoursRemaining = definition.hoursThreshold?.let { (it - user.totalHoursSpent).toInt().coerceAtLeast(0) }
        )
    }
}
