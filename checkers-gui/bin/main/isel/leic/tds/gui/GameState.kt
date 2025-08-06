package isel.leic.tds.gui

import StorageAsync
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import isel.leic.tds.checkers.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameState(val scope: CoroutineScope, val storage: StorageAsync<String, Board>) {
    private var jobRefresh: Job? = null
    private val gameState: MutableState<GameAsync?> = mutableStateOf(null)
    private val messageState: MutableState<String?> = mutableStateOf(null)

    val board get() = gameState.value
    val message get() = messageState.value

    fun startGame(name: String) {
        scope.launch {
            gameState.value = startGame(name, storage)
            jobRefresh = scope.launch {
                val (game, setGame) = gameState
                if(game != null) {
                    while(true) {
                        delay(500)
                        val newBoard = storage.load(game.name)
                        if(newBoard != null && newBoard.moves != game.board.moves)
                            setGame(game.copy(board = newBoard))
                    }
                }
            }
        }
    }

    fun dismissMessage() {
        messageState.value = null
    }

    fun play(fromPos: Square, toPos: Square) {
        val (game, setGame) = gameState
        if(game == null) {
            messageState.value = "You should start a new Game before playing!"
            return
        }
        val moves = game.board.moves
        val lastPlayer = if(moves.isEmpty()) Player.WHITE else moves.last().player
        scope.launch {
            try {
                val newGame = game.play(storage, fromPos, toPos)
                setGame(newGame)
                messageState.value = boardMessage(newGame.board)
            } catch (ex: Exception) {
                messageState.value = ex.message
                val newBoard = storage.load(game.name)
                if(newBoard != null && newBoard.moves != game.board.moves)
                    setGame(game.copy(board = newBoard))
            }
        }
    }

    fun boardMessage(board: Board): String? {
        return when(board) {
            is BoardWinner -> "Game finished with winner ${board.winner}"
            is BoardDraw -> "Game finished with DRAW!"
            is BoardRun -> null
        }
    }
}