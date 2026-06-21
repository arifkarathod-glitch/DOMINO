package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val playerListType = Types.newParameterizedType(List::class.java, PlayerScore::class.java)
    private val roundListType = Types.newParameterizedType(List::class.java, RoundDetail::class.java)

    @TypeConverter
    fun fromPlayerList(players: List<PlayerScore>?): String {
        if (players == null) return "[]"
        return moshi.adapter<List<PlayerScore>>(playerListType).toJson(players)
    }

    @TypeConverter
    fun toPlayerList(playersJson: String?): List<PlayerScore> {
        if (playersJson.isNullOrEmpty()) return emptyList()
        return moshi.adapter<List<PlayerScore>>(playerListType).fromJson(playersJson) ?: emptyList()
    }

    @TypeConverter
    fun fromRoundList(rounds: List<RoundDetail>?): String {
        if (rounds == null) return "[]"
        return moshi.adapter<List<RoundDetail>>(roundListType).toJson(rounds)
    }

    @TypeConverter
    fun toRoundList(roundsJson: String?): List<RoundDetail> {
        if (roundsJson.isNullOrEmpty()) return emptyList()
        return moshi.adapter<List<RoundDetail>>(roundListType).fromJson(roundsJson) ?: emptyList()
    }
}
