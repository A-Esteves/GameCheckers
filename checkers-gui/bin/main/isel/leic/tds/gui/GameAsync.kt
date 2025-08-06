package isel.leic.tds.gui

import StorageAsync
import isel.leic.tds.checkers.*

data class GameAsync(
    val name: String,
    val board: Board,
    val player: Player
)

suspend fun startGame(name: String, storage: StorageAsync<String, Board>) : GameAsync {
    val board = storage.load(name) ?: return GameAsync(name, storage.new(name), Player.WHITE)
    if(board.moves.size <= 25) return GameAsync(name, board, Player.BLACK)
    return GameAsync(name, storage.new(name), Player.WHITE)
}

suspend fun GameAsync.play(storage: StorageAsync<String, Board>,fromPos:Square, toPos: Square) : GameAsync {
    val OppositePlayerPositions = this.board.moves.filter { it.player != this.player }.find { it.toPos == fromPos }
    require(OppositePlayerPositions == null) { "that position cant be played by you" }
    val CurrPlayerPositions = this.board.moves.filter { it.player == this.player }.find { it.toPos == fromPos }


    val piece = if (this.player==Player.WHITE)
        if(fromPos.row.number==7 && toPos.row.number==8) CurrPlayerPositions?.checker?.changeType() else CurrPlayerPositions?.checker
    else
        if(fromPos.row.number==2 && toPos.row.number==1) CurrPlayerPositions?.checker?.changeType() else CurrPlayerPositions?.checker




    require(piece != null) { "you dont have a piece at $fromPos" }

    val AbleToEat = EAT(this)
    if (AbleToEat.flag) {
        val mandatoryPlay = AbleToEat.list.find { pos -> pos.FromPos == fromPos && pos.ToPos == toPos }

        require(mandatoryPlay != null) { "you must play ${AbleToEat.list} square" }//melhorar o comet do require
    }
    if(!AbleToEat.flag) moveLimitations(this, fromPos, toPos, piece)


    val board = this.board.play(fromPos, toPos, this.player, piece)

    storage.save(this.name, board)
    return this.copy(board = board)
}

fun moveLimitations(game: GameAsync, fromPos: Square, toPos: Square, checker: Checker) {
    if (checker.symbol == 'w' || checker.symbol == 'b') {
        if (game.player == Player.WHITE) {
            require(fromPos.row.number + 1 == toPos.row.number) { "You can't play there." }
        }
        if (game.player == Player.BLACK) {
            require(fromPos.row.number - 1 == toPos.row.number) { "You can't play there." }
        }
        require(fromPos.column.index - 1 == toPos.column.index || fromPos.column.index == toPos.column.index - 1) { "You can't play there." }
    } else {

        require(fromPos.row != toPos.row && fromPos.column != toPos.column) { "local invalido" }
        var middlesquares = toPos.row.number - fromPos.row.number
        if (middlesquares < 0) middlesquares *= -1
        var r = fromPos.row.number
        var c = fromPos.column.index
        var test = listOf<Move>()
        val NS = toPos.row.number - fromPos.row.number
        val EO = toPos.column.index - fromPos.column.index
        val compass: String = if (NS > 0) {
            if (EO > 0) "NE" else "NO"
        } else {
            if (EO > 0) "SE" else "SO"
        }
        var validspots = listOf<Square>()



        while (middlesquares != 0) {
            when (compass) {
                "NE" -> {
                    r += 1
                    c += 1
                    validspots = validspots + Square(r.toRowOrNull(),c.indexToColumn())
                    test =
                            test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
                }
                "NO" -> {
                    r += 1
                    c -= 1
                    validspots = validspots + Square(r.toRowOrNull(),c.indexToColumn())
                    test =
                            test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
                }
                "SE" -> {
                    r -= 1
                    c += 1
                    validspots = validspots + Square(r.toRowOrNull(),c.indexToColumn())
                    test =
                            test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
                }
                "SO" -> {
                    r -= 1
                    c -= 1
                    validspots = validspots + Square(r.toRowOrNull(),c.indexToColumn())
                    test =
                            test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
                }
            }
            middlesquares -= 1
        }
        if (test.size <= 1) {
            if (test.isEmpty()) {

            } else {
                when (compass) {
                    "NE" -> {
                        val Food = toPos.row.number - 1 == test[0].toPos?.row?.number
                                && toPos.column.index - 1 == test[0].toPos?.column?.index
                        require(Food) { "unable to eat ${test[0].toPos}" }
                    }
                    "NO" -> {
                        val Food = toPos.row.number - 1 == test[0].toPos?.row?.number
                                && toPos.column.index + 1 == test[0].toPos?.column?.index
                        require(Food) { "unable to eat ${test[0].toPos}" }
                    }
                    "SE" -> {
                        val Food = toPos.row.number + 1 == test[0].toPos?.row?.number
                                && toPos.column.index - 1 == test[0].toPos?.column?.index
                        require(Food) { "unable to eat ${test[0].toPos}" }
                    }
                    "SO" -> {
                        val Food = toPos.row.number + 1 == test[0].toPos?.row?.number
                                && toPos.column.index + 1 == test[0].toPos?.column?.index
                        require(Food) { "unable to eat ${test[0].toPos}" }
                    }
                }

            }


        } else {
            require(test.isEmpty()) { "there are multiple pieces between those positions" }
        }
        val invalidsptos = validspots.find { move -> move.row == toPos.row && move.column == toPos.column }
        require(invalidsptos!=null){ "local invalido" }
    }
}


fun CanBeEaten(game: GameAsync, fromPos: Square?, toPos: Square?): Boolean {
    if (fromPos == null || toPos == null) return false
    require(fromPos.row != toPos.row && fromPos.column != toPos.column) { "local invalido" }
    var middlesquares = toPos.row.number - fromPos.row.number
    if (middlesquares < 0) middlesquares *= -1
    var r = fromPos.row.number
    var c = fromPos.column.index
    var test = listOf<Move>()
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
                r += 1
                c += 1
                test =
                        test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
            }
            "NO" -> {
                r += 1
                c -= 1
                test =
                        test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
            }
            "SE" -> {
                r -= 1
                c += 1
                test =
                        test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
            }
            "SO" -> {
                r -= 1
                c -= 1
                test =
                        test + game.board.moves.filter { pos -> pos.toPos?.row?.number == r && pos.toPos?.column?.index == c && pos.fromPos?.row?.number != r }
            }
        }
        middlesquares -= 1
    }
    if (test.size > 1) return false
    if (test.isEmpty()) return false
    if (test.size == 1) return true
    return false
}


fun EAT(game: GameAsync?): Obligation {

    val gameMoves = game!!.board.moves
    val blackMoves = gameMoves.filter { pos -> pos.player == Player.BLACK }
    val whiteMoves = gameMoves.filter { pos -> pos.player == Player.WHITE }
    val list = listOf<PossiblePlay>()
    val res = Obligation(false, list)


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
                    if (CanBeEaten(game, blackMove.toPos, sq)) {
                        res.list = res.list + PossiblePlay(blackMove.toPos, sq)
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
                                res.list = res.list + PossiblePlay(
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
                                        res.list + PossiblePlay(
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
                        if (CanBeEaten(game, whiteMove.toPos, sq)) {
                            res.list = res.list + PossiblePlay(whiteMove.toPos, sq)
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
                                    res.list = res.list + PossiblePlay(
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
                                    res.list = res.list + PossiblePlay(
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

    return res
}
data class PossiblePlay(var FromPos: Square?, var ToPos: Square?) {
    fun PossiblePlay.toString() = "${this.FromPos}${this.ToPos}"
}
data class Obligation(var flag: Boolean, var list: List<PossiblePlay>) {
    fun Obligation.toString() =
            this.list.joinToString(separator = " ") { possiblePlay -> possiblePlay.toString() }.replace(" ", " ou ")
}