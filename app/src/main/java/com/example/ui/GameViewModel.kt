package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    SETUP,
    LIVE_PLAY,
    GAME_OVER,
    HISTORY,
    STATS
}

class GameViewModel(
    application: Application,
    private val repository: GameRepository
) : AndroidViewModel(application) {

    var currentScreen by mutableStateOf(AppScreen.SETUP)
        private set

    // Live list of historical games
    val allGames: StateFlow<List<GameEntity>> = repository.allGames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allPlayers: StateFlow<List<PlayerEntity>> = repository.allPlayers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var targetScoreInput by mutableStateOf("100")
    
    val selectedPlayerIds = mutableStateListOf<Long>()

    init {
        viewModelScope.launch {
            val currentList = repository.allPlayers.first()
            if (currentList.isEmpty()) {
                val defaults = listOf(
                    PlayerEntity(name = "MIDHUN", avatarPath = "avatar_king_pic", colorHex = "#FF5722"),
                    PlayerEntity(name = "VIVEK", avatarPath = "avatar_queen_pic", colorHex = "#009688"),
                    PlayerEntity(name = "SUJITH", avatarPath = "avatar_gamer_girl_pic", colorHex = "#3F51B5"),
                    PlayerEntity(name = "SUHARA", avatarPath = "avatar_pro_player_pic", colorHex = "#FFEB3B")
                )
                repository.insertPlayers(defaults)
                
                val updatedList = repository.allPlayers.first()
                updatedList.forEach { selectedPlayerIds.add(it.id) }
            } else {
                currentList.forEach { selectedPlayerIds.add(it.id) }
            }
        }
    }

    fun togglePlayerSelection(id: Long) {
        if (selectedPlayerIds.contains(id)) {
            // Guarantee at least 2 players selected to play a match
            if (selectedPlayerIds.size > 2) {
                selectedPlayerIds.remove(id)
            }
        } else {
            selectedPlayerIds.add(id)
        }
    }

    fun addNewPlayerProfile(name: String, avatar: String, colorHex: String) {
        viewModelScope.launch {
            val newPlayer = PlayerEntity(
                name = name.trim().uppercase(java.util.Locale.getDefault()),
                avatarPath = avatar,
                colorHex = colorHex
            )
            val newId = repository.insertPlayer(newPlayer)
            selectedPlayerIds.add(newId)
        }
    }

    fun deletePlayerProfile(id: Long) {
        viewModelScope.launch {
            repository.deletePlayer(id)
            selectedPlayerIds.remove(id)
        }
    }

    fun updatePlayerProfile(id: Long, name: String, avatar: String, colorHex: String) {
        viewModelScope.launch {
            repository.updatePlayer(
                PlayerEntity(
                    id = id,
                    name = name.trim().uppercase(java.util.Locale.getDefault()),
                    avatarPath = avatar,
                    colorHex = colorHex
                )
            )
        }
    }

    var livePlayers by mutableStateOf<List<PlayerScore>>(emptyList())
        private set
    var liveRounds by mutableStateOf<List<RoundDetail>>(emptyList())
        private set
    var targetScore by mutableStateOf(100)
        private set
    var gameStartTime by mutableStateOf(0L)
        private set
    var finishedWinnerName by mutableStateOf("")
        private set
    var finishedGameId by mutableStateOf(-1L)
        private set

    val roundPointsInput = mutableStateMapOf<String, String>()
    var roundWinnerInput by mutableStateOf<String?>(null)

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
    }

    fun startNewGame(activePlayers: List<PlayerEntity>) {
        val target = targetScoreInput.toIntOrNull() ?: 100
        targetScore = if (target > 0) target else 100

        val pList = activePlayers.map { player ->
            PlayerScore(
                name = player.name,
                score = 0,
                colorHex = player.colorHex,
                avatarPath = player.avatarPath
            )
        }

        livePlayers = pList
        liveRounds = emptyList()
        gameStartTime = System.currentTimeMillis()
        finishedWinnerName = ""
        finishedGameId = -1L
        
        resetRoundInputs()
        navigateTo(AppScreen.LIVE_PLAY)
    }

    fun resetRoundInputs() {
        roundPointsInput.clear()
        livePlayers.forEach { player ->
            roundPointsInput[player.name] = ""
        }
        roundWinnerInput = null
    }

    fun submitRound() {
        if (livePlayers.isEmpty()) return

        val roundNo = liveRounds.size + 1
        val pointsMap = mutableMapOf<String, Int>()

        livePlayers.forEach { player ->
            val enteredPoints = roundPointsInput[player.name]?.toIntOrNull() ?: 0
            pointsMap[player.name] = enteredPoints
        }

        val newRound = RoundDetail(
            roundNumber = roundNo,
            scores = pointsMap,
            roundWinner = roundWinnerInput
        )

        val updatedRounds = liveRounds.toMutableList().apply { add(newRound) }
        liveRounds = updatedRounds

        val updatedPlayers = livePlayers.map { player ->
            val addedPoints = pointsMap[player.name] ?: 0
            player.copy(score = player.score + addedPoints)
        }
        livePlayers = updatedPlayers

        resetRoundInputs()

        // Check winner status: First to cross the target score wins
        val winnerCandidate = updatedPlayers.filter { it.score >= targetScore }
            .maxByOrNull { it.score } 

        if (winnerCandidate != null) {
            finishedWinnerName = winnerCandidate.name
            completeGame(updatedPlayers, updatedRounds)
        }
    }

    private fun completeGame(finalPlayers: List<PlayerScore>, finalRounds: List<RoundDetail>) {
        val game = GameEntity(
            startTime = gameStartTime,
            endTime = System.currentTimeMillis(),
            targetScore = targetScore,
            players = finalPlayers,
            rounds = finalRounds,
            winnerName = finishedWinnerName,
            isCompleted = true
        )

        viewModelScope.launch {
            val insertedId = repository.insertGame(game)
            finishedGameId = insertedId
            navigateTo(AppScreen.GAME_OVER)
        }
    }

    fun startRematch() {
        val resetPlayers = livePlayers.map { it.copy(score = 0) }
        livePlayers = resetPlayers
        liveRounds = emptyList()
        gameStartTime = System.currentTimeMillis()
        finishedWinnerName = ""
        finishedGameId = -1L
        resetRoundInputs()
        navigateTo(AppScreen.LIVE_PLAY)
    }

    fun deleteGame(id: Long) {
        viewModelScope.launch {
            repository.deleteGame(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllGames()
        }
    }

    fun addStepPoints(playerName: String, stepValue: Int) {
        val currentStr = roundPointsInput[playerName] ?: ""
        val currentInt = currentStr.toIntOrNull() ?: 0
        val newVal = (currentInt + stepValue).coerceAtLeast(0) // No negative round scores normally in domino
        roundPointsInput[playerName] = if (newVal > 0) newVal.toString() else ""
    }
}

class GameViewModelFactory(
    private val application: Application,
    private val repository: GameRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
