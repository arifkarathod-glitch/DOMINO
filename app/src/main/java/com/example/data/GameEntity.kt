package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class PlayerScore(
    val name: String,
    val score: Int,
    val colorHex: String = "#FF6B35",
    val avatarPath: String = "avatar_king_pic"
)

data class RoundDetail(
    val roundNumber: Int,
    val scores: Map<String, Int>, // Key is player name, value is points gained in this round
    val roundWinner: String? = null // Name of the player who went 'Domino!' (if any)
)

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val targetScore: Int,
    val players: List<PlayerScore>,
    val rounds: List<RoundDetail>,
    val winnerName: String,
    val isCompleted: Boolean = false
)
