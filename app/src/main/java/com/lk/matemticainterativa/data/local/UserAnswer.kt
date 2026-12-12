package com.lk.matemticainterativa.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "user_answers",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class UserAnswer(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: UUID,

    val questionId: Int,

    val isCorrect: Boolean,

    val answeredAt: Long = System.currentTimeMillis()
)