package com.lk.matemticainterativa.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [User::class, UserAnswer::class], version = 3, exportSchema = false)
abstract class AppDatabase: RoomDatabase() {
    abstract fun userDao(): UserDao

    abstract fun userAnswerDao(): UserAnswerDao
}