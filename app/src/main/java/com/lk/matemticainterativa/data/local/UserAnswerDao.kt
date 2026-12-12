package com.lk.matemticainterativa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import java.util.UUID

@Dao
interface UserAnswerDao {

    @Insert
    suspend fun insert(answer: UserAnswer)

    @Query("SELECT * FROM user_answers WHERE userId = :userId")
    suspend fun getAnswersByUser(
        userId: UUID
    ): List<UserAnswer>

    @Query("SELECT * FROM user_answers WHERE userId = :userId AND isCorrect = 1")
    suspend fun getCorrectAnswers(
        userId: UUID
    ): List<UserAnswer>
}