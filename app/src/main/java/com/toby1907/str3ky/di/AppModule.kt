package com.toby1907.str3ky.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton
import com.toby1907.str3ky.data.GoalDatabase
import com.toby1907.str3ky.data.GoalDao
import com.toby1907.str3ky.data.UserDao
import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.toby1907.str3ky.repository.GoalRepository
import com.toby1907.str3ky.repository.GoalRepositoryImpl
import com.toby1907.str3ky.repository.SettingsRepository
import com.toby1907.str3ky.repository.UserRepository
import com.toby1907.str3ky.use_case.AddGoal
import com.toby1907.str3ky.use_case.DeleteGoal
import com.toby1907.str3ky.use_case.GetGoals
import com.toby1907.str3ky.use_case.GoalUseCases
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("timer_service_state", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideGoalDatabase(@ApplicationContext context: Context): GoalDatabase = GoalDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideGoalDao(db: GoalDatabase): GoalDao = db.goalDao()

    @Provides
    @Singleton
    fun provideUserDao(db: GoalDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideGoalRepositoryImpl(goalDao: GoalDao, @ApplicationContext context: Context): GoalRepositoryImpl {
        return GoalRepositoryImpl(goalDao, context)
    }

    @Provides
    @Singleton
    fun provideGoalRepository(impl: GoalRepositoryImpl): GoalRepository = impl

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository {
        return com.toby1907.str3ky.repository.UserRepositoryImpl(userDao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(dataStore: DataStore<Preferences>): SettingsRepository {
        return SettingsRepository(dataStore)
    }

    @Provides
    @Singleton
    fun provideGoalUseCases(repository: GoalRepositoryImpl): GoalUseCases {
        return GoalUseCases(
            getGoals = GetGoals(repository),
            deleteGoal = DeleteGoal(repository),
            addGoal = AddGoal(repository)
        )
    }

    @Provides
    @Singleton
    fun provideNotificationAdapter(helper: com.toby1907.str3ky.core.notification.DefaultNotificationHelper): com.toby1907.str3ky.core.notification.NotificationAdapter {
        return com.toby1907.str3ky.core.notification.DefaultNotificationAdapter(helper)
    }

    @Provides
    @Singleton
    fun provideTimerServiceAdapter(manager: com.toby1907.str3ky.core.notification.TimerServiceManager): com.toby1907.str3ky.core.notification.TimerServiceAdapter {
        return com.toby1907.str3ky.core.notification.DefaultTimerServiceAdapter(manager)
    }

    // Fallback: provide an unqualified CoroutineScope so injection works even if @ApplicationScope is omitted
    @Provides
    @Singleton
    fun provideDefaultCoroutineScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

}
















