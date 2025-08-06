package isel.leic.tds.gui

import StorageAsync
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import isel.leic.tds.checkers.*
import isel.leic.tds.ui.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class GameStatePiece() {
    WAITING_CLICK,
    CLICKED,
    NOT_TURN,
    FINISHED
}

class GameState(val scope: CoroutineScope, val storage: StorageAsync<String, Board>) {
    private var jobRefresh: Job? = null
    private val gameState: MutableState<GameAsync?> = mutableStateOf(null)
    private val messageState: MutableState<String?> = mutableStateOf(null)
    val possiblePlays: MutableState<List<Square>?> = mutableStateOf(null)
    val sqq: MutableState<Square?> = mutableStateOf(null)
    val bottomMessages: MutableState<Messages?> = mutableStateOf(Messages(initialMessage = "Start a new Game"))

    data class Messages(
        val game: GameAsync? = null,
        val initialMessage: String? = null,
        val gameName: String? = null,
        val player: String? = null
    )


    val board get() = gameState.value
    val message get() = messageState.value

    fun startGame(name: String) {
        flag.value = GameStatePiece.WAITING_CLICK
        scope.launch {
            gameState.value = startGame(name, storage)
            jobRefresh = scope.launch {
                val (game, setGame) = gameState
                if (game != null) {
                    bottomMessages.value = Messages(
                            game = game,
                            initialMessage = null,
                            gameName = "Game:$name",
                            player = "You:${game.player.name}"
                    )
                    while (true) {
                        delay(1000)
                        val newBoard = storage.load(game.name)
                        if (newBoard != null && newBoard.moves != game.board.moves)
                            setGame(game.copy(board = newBoard))


                        val b = newBoard?.moves?.filter { move -> move.player == Player.BLACK }
                        val w = newBoard?.moves?.filter { move -> move.player == Player.WHITE }

                        if (w!!.isEmpty()) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended with Player Black winning")
                        }

                        if (b!!.isEmpty()) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended with Player White winning")
                        }

                        if (b.size == 1 && w.size == 1) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended in a draw")
                        }
                        if (flag.value == GameStatePiece.FINISHED) break
                    }
                }
            }
        }
    }

    fun dismissMessage() {
        messageState.value = null
    }


    var flag: MutableState<GameStatePiece> = mutableStateOf(GameStatePiece.WAITING_CLICK)
    var sq: Square? = null

    fun play(pos: Square) {
        val (game, setGame) = gameState
        if (game == null) {
            messageState.value = "You should start a new Game before playing!"
            return
        }

        if (flag.value == GameStatePiece.FINISHED) {
        // if game is finished its suppose to not do anything
        } else {
            if (game.board.turner != game.player) flag.value = GameStatePiece.NOT_TURN
            else (
                    if (flag.value != GameStatePiece.NOT_TURN) flag.value = flag.value
                    else flag.value = GameStatePiece.WAITING_CLICK
                    )
        }
        val moves = game.board.moves

        scope.launch {
            val OppositePlayerPositions = game.board.moves.filter { it.player != game.player }.find { it.toPos == pos }
            val PlayerPositions = game.board.moves.filter { it.player == game.player }.find { it.toPos == pos }
            val currPos = moves.find { move -> move.toPos == pos }

            when (flag.value) {
                GameStatePiece.CLICKED -> {
                    try {
                        val e = possiblePlays.value?.find { it == pos }
                        require(e != null) { "Wrong place!" }
                        possiblePlays.value = null

                        val newGame = game.play(storage, sq!!, pos, game.player, PrevPlayEat)

                        val b = newGame.board.moves.filter { move -> move.player == Player.BLACK }
                        val w = newGame.board.moves.filter { move -> move.player == Player.WHITE }

                        if (w.isEmpty()) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended with Player Black winning")
                        }

                        if (b.isEmpty()) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended with Player White winning")
                        }

                        if (b.size == 1 && w.size == 1) {
                            flag.value = GameStatePiece.FINISHED
                            bottomMessages.value = Messages(initialMessage = "This game ended in a draw")
                        }

                        setGame(newGame)
                        if (flag.value != GameStatePiece.FINISHED) flag.value = GameStatePiece.WAITING_CLICK
                        sqq.value = null

                    } catch (ex: Exception) {
                        if (ex.message != "Wrong place!") messageState.value = ex.message
                        if (OppositePlayerPositions != null) {
                            possiblePlays.value = null
                            flag.value = GameStatePiece.WAITING_CLICK
                            sqq.value = null
                        }
                        if (PlayerPositions != null) {
                            possiblePlays.value = null
                            sq = pos
                            sqq.value = pos
                            if (currPos != null && OppositePlayerPositions == null) flag.value = GameStatePiece.CLICKED
                            if (currPos?.toPos != null) {
                                possiblePlays.value = moveLimitations(game.player, currPos.toPos!!, currPos.checker, game)
                            }
                        }
                    }
                }

                GameStatePiece.WAITING_CLICK -> {
                    if (OppositePlayerPositions == null && PlayerPositions != null) {


                        sq = pos
                        sqq.value = pos
                        if (currPos != null) flag.value = GameStatePiece.CLICKED
                        if (currPos?.toPos != null) {
                            possiblePlays.value =
                                moveLimitations(game.player, currPos.toPos!!, currPos.checker, game)
                        }
                    }

                }

                GameStatePiece.NOT_TURN -> {
                    sqq.value = null
                }

                GameStatePiece.FINISHED -> {
                }

            }
        }
    }
}

var PrevPlayEat = true

fun moveLimitations(player: Player, fromPos: Square, checker: Checker, game: GameAsync): List<Square>? {
    val plays = eatAsync(game)
    val filteredPlays = plays.list.filter { jogada -> jogada.FromPos == fromPos }
    var lista: List<Square>? = emptyList()
    if (filteredPlays.isNotEmpty()) {
        for (i in filteredPlays) {
            if (lista != null) {
                lista = lista + listOf(i.ToPos)
            }
        }
    }


    if ((checker.symbol == 'w' || checker.symbol == 'b')) {
        if (plays.list.isEmpty()) {
            if (player == Player.WHITE) {

                if (fromPos.column.index == 0) {
                    val pos1 =
                            Square((fromPos.row.number + 1).toRowOrNull(), (fromPos.column.index + 1).indexToColumn())
                    val t = game.board.moves.find { sq -> sq.toPos == pos1 }
                    if (t == null) lista = listOf(pos1)
                } else {
                    if (fromPos.column.index == 7) {
                        val pos2 = Square(
                                (fromPos.row.number + 1).toRowOrNull(),
                                (fromPos.column.index - 1).indexToColumn()
                        )
                        val t = game.board.moves.find { sq -> sq.toPos == pos2 }
                        if (t == null) lista = listOf(pos2)

                    } else {
                        val pos1 = Square(
                                (fromPos.row.number + 1).toRowOrNull(),
                                (fromPos.column.index + 1).indexToColumn()
                        )
                        val pos2 = Square(
                                (fromPos.row.number + 1).toRowOrNull(),
                                (fromPos.column.index - 1).indexToColumn()
                        )
                        val t = game.board.moves.find { sq -> sq.toPos == pos1 }
                        val tt = game.board.moves.find { sq -> sq.toPos == pos2 }
                        if (t == null) {
                            if (tt == null) {
                                lista = listOf(pos1, pos2)
                            }
                            if (tt != null) {
                                lista = listOf(pos1)
                            }
                        }
                        if (t != null) {
                            if (tt == null) {
                                lista = listOf(pos2)
                            }
                        }

                    }

                }


            }
            if (player == Player.BLACK) {

                if (fromPos.column.index == 0) {
                    val pos1 =
                            Square((fromPos.row.number - 1).toRowOrNull(), (fromPos.column.index + 1).indexToColumn())
                    val t = game.board.moves.find { sq -> sq.toPos == pos1 }
                    if (t == null) lista = listOf(pos1)


                } else {
                    if (fromPos.column.index == 7) {
                        val pos2 = Square(
                                (fromPos.row.number - 1).toRowOrNull(),
                                (fromPos.column.index - 1).indexToColumn()
                        )
                        val t = game.board.moves.find { sq -> sq.toPos == pos2 }
                        if (t == null) lista = listOf(pos2)


                    } else {

                        val pos1 = Square(
                                (fromPos.row.number - 1).toRowOrNull(),
                                (fromPos.column.index + 1).indexToColumn()
                        )
                        val pos2 = Square(
                                (fromPos.row.number - 1).toRowOrNull(),
                                (fromPos.column.index - 1).indexToColumn()
                        )
                        val t = game.board.moves.find { sq -> sq.toPos == pos1 }
                        val tt = game.board.moves.find { sq -> sq.toPos == pos2 }
                        if (t == null) {
                            if (tt == null) {
                                lista = listOf(pos1, pos2)
                            }
                            if (tt != null) {
                                lista = listOf(pos1)
                            }
                        }
                        if (t != null) {
                            if (tt == null) {
                                lista = listOf(pos2)
                            }
                        }

                    }

                }


            }
        }


    } else {
        if (plays.list.isEmpty()) {

            var validspots = listOf<Square>()
            var ne = fromPos
            var no = fromPos
            var se = fromPos
            var so = fromPos
            var f = true
            var cne = true
            var cno = true
            var cse = true
            var cso = true
            while (f) {
                if (ne.row.number != 8 && ne.column.symbol != 'h' && cne) {
                    val t = Square((ne.row.number + 1).toRowOrNull(), (ne.column.symbol + 1).toColumnOrNull())
                    if (game.board.moves.find { move -> move.toPos == t } == null) ne = t
                    else {
                        cne = false
                        ne = fromPos
                    }
                }
                if (no.row.number != 8 && no.column.symbol != 'a' && cno) {
                    val t = Square((no.row.number + 1).toRowOrNull(), (no.column.symbol - 1).toColumnOrNull())
                    if (game.board.moves.find { move -> move.toPos == t } == null) no = t
                    else {
                        cno = false
                        no = fromPos
                    }
                }
                if (se.row.number != 1 && se.column.symbol != 'h' && cse) {
                    val t = Square((se.row.number - 1).toRowOrNull(), (se.column.symbol + 1).toColumnOrNull())
                    if (game.board.moves.find { move -> move.toPos == t } == null) se = t
                    else {
                        cse = false
                        se = fromPos
                    }
                }
                if (so.row.number != 1 && so.column.symbol != 'a' && cso) {
                    val t = Square((so.row.number - 1).toRowOrNull(), (so.column.symbol - 1).toColumnOrNull())
                    if (game.board.moves.find { move -> move.toPos == t } == null) so = t
                    else {
                        cso = false
                        so = fromPos
                    }
                }
                validspots = validspots + ne + no + se + so
                if ((ne.row.number == 8 || ne.column.index == 7 || !cne) && (no.row.number == 8 || no.column.index == 0 || !cno)
                        && (se.row.number == 1 || se.column.index == 7 || !cse) && (so.row.number == 1 || so.column.index == 0 || !cso)
                ) f = false


            }

            lista = validspots.filter { pos -> pos != fromPos }


        }

    }
    return lista

}

fun eatAsync(game: GameAsync?): Obligationn {

    val gameMoves = game!!.board.moves
    val blackMoves = gameMoves.filter { pos -> pos.player == Player.BLACK }
    val whiteMoves = gameMoves.filter { pos -> pos.player == Player.WHITE }
    val list = listOf<PossiblePlayy>()
    val res = Obligationn(false, list)


    when (game.player) {
        Player.BLACK -> blackMoves.forEach { blackMove ->
            whiteMoves.forEach { whiteMove ->
                if (blackMove.checker.symbol == 'B' && whiteMove.toPos!!.row.number != 1 && whiteMove.toPos!!.row.number != 8
                        && whiteMove.toPos!!.column.symbol != 'a' && whiteMove.toPos!!.column.symbol != 'h'
                ) {

                    val NS = whiteMove.toPos!!.row.number - blackMove.toPos!!.row.number
                    val OE = whiteMove.toPos!!.column.index - blackMove.toPos!!.column.index
                    val compass: String = if (NS > 0) {
                        if (OE > 0) "NE" else "NO"
                    } else {
                        if (OE > 0) "SE" else "SO"
                    }

                    val sq = when (compass) {
                        "NE" -> Square(
                                (whiteMove.toPos!!.row.number + 1).toRowOrNull(),
                                (whiteMove.toPos!!.column.index + 1).indexToColumn()
                        )

                        "NO" -> Square(
                                (whiteMove.toPos!!.row.number + 1).toRowOrNull(),
                                (whiteMove.toPos!!.column.index - 1).indexToColumn()
                        )

                        "SE" -> Square(
                                (whiteMove.toPos!!.row.number - 1).toRowOrNull(),
                                (whiteMove.toPos!!.column.index + 1).indexToColumn()
                        )

                        else -> Square(
                                (whiteMove.toPos!!.row.number - 1).toRowOrNull(),
                                (whiteMove.toPos!!.column.index - 1).indexToColumn()
                        )
                    }

                    if (CanBeEatenn(game, blackMove.toPos, sq)) {

                        res.list = res.list + PossiblePlayy(blackMove.toPos, sq)
                        res.flag = true
                    }
                } else {
                    if (blackMove.toPos!!.row.number - 1 == whiteMove.toPos!!.row.number && whiteMove.toPos!!.row.number != 1) {

                        if (blackMove.toPos!!.column.symbol - 1 == whiteMove.toPos!!.column.symbol && whiteMove.toPos!!.column.symbol != 'a') {
                            val c = whiteMove.toPos!!.column.symbol - 1
                            val r = whiteMove.toPos!!.row.number - 1
                            val f =
                                    gameMoves.find { pos -> pos.toPos!!.column.symbol == c && pos.toPos!!.row.number == r }
                            if (f == null) {
                                res.list = res.list + PossiblePlayy(
                                        blackMove.toPos,
                                        Square(r.toRowOrNull(), c.toColumnOrNull())
                                )
                                res.flag = true
                            }
                        }
                        if (blackMove.toPos!!.column.symbol + 1 == whiteMove.toPos!!.column.symbol && whiteMove.toPos!!.column.symbol != 'h') {
                            val c = whiteMove.toPos!!.column.symbol + 1
                            val r = whiteMove.toPos!!.row.number - 1
                            val f =
                                    gameMoves.find { pos -> pos.toPos!!.column.symbol == c && pos.toPos!!.row.number == r }
                            if (f == null) {
                                res.list =
                                        res.list + PossiblePlayy(
                                                blackMove.toPos,
                                                Square(r.toRowOrNull(), c.toColumnOrNull())
                                        )
                                res.flag = true
                            }
                        }
                    }
                }
            }
        }

        else ->
            whiteMoves.forEach { whiteMove ->
                blackMoves.forEach { blackMove ->
                    if (whiteMove.checker.symbol == 'W' && blackMove.toPos!!.row.number != 1 && blackMove.toPos!!.row.number != 8
                            && blackMove.toPos!!.column.symbol != 'a' && blackMove.toPos!!.column.symbol != 'h'
                    ) {


                        val NS = blackMove.toPos!!.row.number - whiteMove.toPos!!.row.number
                        val OE = blackMove.toPos!!.column.index - whiteMove.toPos!!.column.index
                        val compass: String = if (NS > 0) {
                            if (OE > 0) "NE" else "NO"
                        } else {
                            if (OE > 0) "SE" else "SO"
                        }

                        val sq = when (compass) {
                            "NE" -> Square(
                                    (blackMove.toPos!!.row.number + 1).toRowOrNull(),
                                    (blackMove.toPos!!.column.index + 1).indexToColumn()
                            )

                            "NO" -> Square(
                                    (blackMove.toPos!!.row.number + 1).toRowOrNull(),
                                    (blackMove.toPos!!.column.index - 1).indexToColumn()
                            )

                            "SE" -> Square(
                                    (blackMove.toPos!!.row.number - 1).toRowOrNull(),
                                    (blackMove.toPos!!.column.index + 1).indexToColumn()
                            )

                            else -> Square(
                                    (blackMove.toPos!!.row.number - 1).toRowOrNull(),
                                    (blackMove.toPos!!.column.index - 1).indexToColumn()
                            )
                        }
                        if (CanBeEatenn(game, whiteMove.toPos, sq)) {
                            res.list = res.list + PossiblePlayy(whiteMove.toPos, sq)
                            res.flag = true
                        }
                    } else {
                        if (whiteMove.toPos!!.row.number + 1 == blackMove.toPos!!.row.number && blackMove.toPos!!.row.number != 8) {

                            if (whiteMove.toPos!!.column.symbol - 1 == blackMove.toPos!!.column.symbol && blackMove.toPos!!.column.symbol != 'a') {
                                val c = blackMove.toPos!!.column.symbol - 1
                                val r = blackMove.toPos!!.row.number + 1
                                val f =
                                        gameMoves.find { pos -> pos.toPos!!.column.symbol == c && pos.toPos!!.row.number == r }
                                if (f == null) {
                                    res.list = res.list + PossiblePlayy(
                                            whiteMove.toPos,
                                            Square(r.toRowOrNull(), c.toColumnOrNull())
                                    )
                                    res.flag = true
                                }
                            }
                            if (whiteMove.toPos!!.column.symbol + 1 == blackMove.toPos!!.column.symbol && blackMove.toPos!!.column.symbol != 'h') {
                                val c = blackMove.toPos!!.column.symbol + 1
                                val r = blackMove.toPos!!.row.number + 1
                                val f =
                                        gameMoves.find { pos -> pos.toPos!!.column.symbol == c && pos.toPos!!.row.number == r }
                                if (f == null) {
                                    res.list = res.list + PossiblePlayy(
                                            whiteMove.toPos,
                                            Square(r.toRowOrNull(), c.toColumnOrNull())
                                    )
                                    res.flag = true
                                }
                            }
                        }
                    }
                }
            }

    }
    PrevPlayEat = res.flag
    return res
}

fun CanBeEatenn(game: GameAsync, fromPos: Square?, toPos: Square?): Boolean {
    if (fromPos == null || toPos == null) return false
    require(fromPos.row != toPos.row && fromPos.column != toPos.column) { "local invalido" }
    var middlesquares = toPos.row.number - fromPos.row.number
    if (middlesquares < 0) middlesquares *= -1
    var r = fromPos.row.number
    var c = fromPos.column.symbol
    var test = listOf<Move>()
    var xpto = listOf<Move>()
    val NS = toPos.row.number - fromPos.row.number
    val OE = toPos.column.index - fromPos.column.index
    val compass: String = if (NS > 0) {
        if (OE > 0) "NE" else "NO"
    } else {
        if (OE > 0) "SE" else "SO"
    }

    while (middlesquares != 0) {

        when (compass) {

            "NE" -> {
                val t =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number - 1 && move.toPos?.column?.symbol == toPos.column.symbol - 1 }
                val e =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol }

                r++
                c++

                if (r == t?.toPos?.row?.number && c == t.toPos?.column?.symbol && e == null && xpto.isEmpty()) test =
                        test + t else test = test

                val y =
                        game.board.moves.find { move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c }
                if (y != null) xpto = xpto + y
            }

            "NO" -> {
                val t =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number - 1 && move.toPos?.column?.symbol == toPos.column.symbol + 1 }
                val e =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol }

                r++
                c--

                if (r == t?.toPos?.row?.number && c == t.toPos?.column?.symbol && e == null && xpto.isEmpty()) test =
                        test + t else test = test

                val y =
                        game.board.moves.find { move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c }
                if (y != null) xpto = xpto + y
            }

            "SE" -> {
                val t =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number + 1 && move.toPos?.column?.symbol == toPos.column.symbol - 1 }
                val e =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol }

                r--
                c++

                if (r == t?.toPos?.row?.number && c == t.toPos?.column?.symbol && e == null && xpto.isEmpty()) test =
                        test + t else test = test

                val y =
                        game.board.moves.find { move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c }
                if (y != null) xpto = xpto + y
            }

            "SO" -> {
                val t =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number + 1 && move.toPos?.column?.symbol == toPos.column.symbol + 1 }
                val e =
                        game.board.moves.find { move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol }

                r--
                c--

                if (r == t?.toPos?.row?.number && c == t.toPos?.column?.symbol && e == null && xpto.isEmpty()) test =
                        test + t else test = test

                val y =
                        game.board.moves.find { move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c }
                if (y != null) xpto = xpto + y
            }
        }
        middlesquares -= 1
    }
    if (test.size > 1) return false
    if (test.isEmpty()) return false
    if (test.size == 1) return true
    return false
}