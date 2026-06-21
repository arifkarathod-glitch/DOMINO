package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val gameDao: GameDao,
    private val playerDao: PlayerDao
) {
    val allGames: Flow<List<GameEntity>> = gameDao.getAllGames()
    val allPlayers: Flow<List<PlayerEntity>> = playerDao.getAllPlayers()

    suspend fun insertGame(game: GameEntity): Long {
        return gameDao.insertGame(game)
    }

    suspend fun deleteGame(id: Long) {
        gameDao.deleteGameById(id)
    }

    suspend fun clearAllGames() {
        gameDao.clearAllGames()
    }

    suspend fun insertPlayer(player: PlayerEntity): Long {
        return playerDao.insertPlayer(player)
    }

    suspend fun updatePlayer(player: PlayerEntity) {
        playerDao.updatePlayer(player)
    }

    suspend fun deletePlayer(id: Long) {
        playerDao.deletePlayerById(id)
    }

    suspend fun insertPlayers(players: List<PlayerEntity>) {
        playerDao.insertPlayers(players)
    }
}
