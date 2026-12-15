package com.lk.matemticainterativa.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class DatabaseProvider(context: Context) {
    val migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL("""
            CREATE TABLE IF NOT EXISTS user_answers (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId BLOB NOT NULL,
                questionId INTEGER NOT NULL,
                isCorrect INTEGER NOT NULL,
                answeredAt INTEGER NOT NULL,
                FOREIGN KEY(userId)
                    REFERENCES users(id)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """)

            db.execSQL("""
            CREATE INDEX index_user_answers_userId
            ON user_answers(userId)
        """)
        }
    }
    val db: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "app_database"
    )
        .addMigrations(migration)
//        .fallbackToDestructiveMigration(true) // if you need to delete the tables.
        //also you have to upgrade the AppDatabase version=(+1)
        .build()
}