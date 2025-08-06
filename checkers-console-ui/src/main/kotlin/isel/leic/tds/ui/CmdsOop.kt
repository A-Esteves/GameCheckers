package isel.leic.tds.ui

import isel.leic.tds.checkers.*
import isel.leic.tds.storage.Storage


data class PossiblePlay(var FromPos: Square?, var ToPos: Square?)

data class PossiblePlayy(var FromPos: Square?, var ToPos: Square)
fun PossiblePlay.toString() = "${this.FromPos}${this.ToPos}"

data class Obligation(var flag: Boolean, var list: List<PossiblePlay>)
data class Obligationn(var flag: Boolean, var list: List<PossiblePlayy>)
fun Obligation.toString() = this.list.joinToString(separator = " ") { possiblePlay -> possiblePlay.toString()}.replace(" ", " ou ")

object ExitCommandOop : CommandOop<Game> {
    override val syntax get() = "quit"
    override fun show(game: Game) {}
    override fun action(game: Game?, args: List<String>) = null
}

class StartCommandOop(val storage: Storage<String, Board>) : CommandOop<Game> {
    override val syntax get() = "start name"
    override fun show(game: Game) = printBoard(game)
    override fun action(game: Game?, args: List<String>): Game {
        require(args.size == 1) { "You should provide a unique name for the new game!" }
        return Game(args[0], storage)
    }
}

class RefreshCommandOop(val storage: Storage<String, Board>) : CommandOop<Game> {
    override val syntax get() = "refresh"
    override fun show(game: Game) = printBoard(game)
    override fun action(game: Game?, args: List<String>): Game {
        require(game != null) { "You should start a new game before playing" }
        val board = storage.load(game.name)
        check(board != null) { "Cannot refresh without known game!" }
        return game.copy(board = board)
    }
}

class PlayCommandOop(val storage: Storage<String, Board>) : CommandOop<Game> {
    override val syntax get() = "play <toPosition> <fromPosition>"
    override fun show(game: Game) = printBoard(game)
    override fun action(game: Game?, args: List<String>) = checkersPlay(storage, game, args)
}


fun checkersPlay(storage: Storage<String, Board>, game: Game?, args: List<String>): Game {
    require(args.size == 2) { "Provide 2 arguments corresponding to fromPosition and ToPosition." }
    require(game != null) { "You should start a new game before playing" }

    val fromPos = args[0].toSquareOrNull()
    val toPos = args[1].toSquareOrNull()

    require(fromPos != null) { "fromPosition cant be null" }
    require(toPos != null) { "toPosition cant be null" }
    require(Square.values.contains(fromPos)) { "${args[0]} is not a playable square " }
    require(Square.values.contains(toPos)) { "${args[1]} is not a playable square " }


    val oppositePlayerPositions = game.board.moves.filter { it.player != game.player }.find { it.toPos == fromPos }
    require(oppositePlayerPositions == null) { "that position cant be played by you" }
    val currPlayerPositions = game.board.moves.filter { it.player == game.player }.find { it.toPos == fromPos }


    val piece = if (game.player==Player.WHITE && (currPlayerPositions?.checker?.symbol== 'w' || currPlayerPositions?.checker?.symbol== 'b') )
        if(toPos.row.number==8) currPlayerPositions.checker.changeType() else currPlayerPositions.checker
    else
        if(toPos.row.number==1) currPlayerPositions?.checker?.changeType() else currPlayerPositions?.checker




    require(piece != null) { "you dont have a piece at $fromPos" }

    val ableToEat = EAT(game)
    if (ableToEat.flag) {
        val mandatoryPlay = ableToEat.list.find { pos -> pos.FromPos == fromPos && pos.ToPos == toPos }

        require(mandatoryPlay != null) { "you must play ${ableToEat.list} square" }
    }
    if(!ableToEat.flag) moveLimitations(game, fromPos, toPos, piece)


    val board = game.board.play(fromPos, toPos, game.player, piece/*,nextplayer*/)




    val curMove = Move(game.player, fromPos , toPos,piece)
    val prevMove = game.board.moves.filter { it.toPos==fromPos }

    var x = game
    x.board.moves = x.board.moves - prevMove + curMove

    val maybeeat = EAT(x)

    if (ableToEat.flag){
        var x = maybeeat.list.find { pos -> pos.FromPos == toPos }

        if (maybeeat.flag && x != null )board.turner = board.turner else board.turner = board.turner?.turn()
    }
    else board.turner = board.turner?.turn()



    storage.save(game.name, board)

    return game.copy(board = board)


}



fun moveLimitations(game: Game, fromPos: Square, toPos: Square, checker: Checker) {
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


fun CanBeEaten(game: Game, fromPos: Square?, toPos: Square?): Boolean {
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
                var t = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number-1 && move.toPos?.column?.symbol == toPos.column.symbol-1  }
                var e = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol  }

                r ++
                c ++

                if (r == t?.toPos?.row?.number && c == t?.toPos?.column?.symbol && e == null && xpto.isEmpty() ) test = test + t else test = test

                var y = game.board.moves.find{move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c  }
                if (y != null) xpto = xpto + y
            }
            "NO" -> {
                var t = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number-1 && move.toPos?.column?.symbol == toPos.column.symbol+1  }
                var e = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol  }

                r ++
                c --

                if (r == t?.toPos?.row?.number && c == t?.toPos?.column?.symbol && e == null && xpto.isEmpty() ) test = test + t else test = test

                var y = game.board.moves.find{move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c  }
                if (y != null) xpto = xpto + y
            }
            "SE" -> {
                var t = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number+1 && move.toPos?.column?.symbol == toPos.column.symbol-1  }
                var e = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol  }

                r --
                c ++

                if (r == t?.toPos?.row?.number && c == t?.toPos?.column?.symbol && e == null && xpto.isEmpty() ) test = test + t else test = test

                var y = game.board.moves.find{move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c  }
                if (y != null) xpto = xpto + y
            }
            "SO" -> {
                var t = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number+1 && move.toPos?.column?.symbol == toPos.column.symbol+1  }
                var e = game.board.moves.find{move -> move.toPos?.row?.number == toPos.row.number && move.toPos?.column?.symbol == toPos.column.symbol  }

                r --
                c --

                if (r == t?.toPos?.row?.number && c == t?.toPos?.column?.symbol && e == null && xpto.isEmpty() ) test = test + t else test = test

                var y = game.board.moves.find{move -> move.toPos?.row?.number == r && move.toPos?.column?.symbol == c  }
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


fun EAT(game: Game?): Obligation {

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
