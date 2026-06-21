package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarPath: String, // "avatar_king_pic", "avatar_queen_pic", "avatar_gamer_girl_pic", "avatar_pro_player_pic"
    val colorHex: String = "#FF6B35"
)
