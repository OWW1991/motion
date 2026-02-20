package com.motion.planner.di

import android.content.Context
import androidx.room.Room
import com.motion.planner.data.local.MotionDatabase
import com.motion.planner.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMotionDatabase(@ApplicationContext context: Context): MotionDatabase =
        Room.databaseBuilder(context, MotionDatabase::class.java, MotionDatabase.DATABASE_NAME)
            .build()

    @Provides
    fun provideTaskDao(database: MotionDatabase): TaskDao = database.taskDao()
}
