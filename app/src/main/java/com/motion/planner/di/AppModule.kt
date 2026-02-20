package com.motion.planner.di

import com.motion.planner.data.repository.CalendarRepositoryImpl
import com.motion.planner.data.repository.TaskRepositoryImpl
import com.motion.planner.domain.repository.CalendarRepository
import com.motion.planner.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository
}
