package isel.leic.tds.checkers

const val MAX_MOVES = BOARD_SIZE * BOARD_SIZE
val listPlays = (0 until BOARD_SIZE)
            .map { index -> ((index / BOARD_DIM)+1).toString() + ('a'+index% BOARD_DIM).toString()}
            .filter { move -> (move[0].digitToInt()%2 != 0 && move[1].code%2 !=0) || (move[0].digitToInt()%2 == 0 && move[1].code%2 ==0) }

sealed class Board(var moves: List<Move>,var turner : Player?) {

    companion object {
        fun deserialize(input: String): Board {
            val lines = input.split("\n")
            val kind = lines[0]
            var t = lines[1][0].toString().toPlayer()
            val moves = lines.drop(2).map { Move.deserialize(it) }
            val lastPlayer = moves.last().player


            return when (kind) {
                BoardRun::class.simpleName -> BoardRun(moves,t , lastPlayer)
                BoardDraw::class.simpleName -> BoardDraw(moves)
                BoardWinner::class.simpleName -> BoardWinner(moves, moves.last().player)
                else -> { throw IllegalArgumentException("There is no board type for input $kind")}
            }
        }
    }
    fun serialize() = "${this::class.simpleName}\n${turner?.serialize()}\n${moves.joinToString("\n") { it.serialize() }}"

    abstract fun play(fromPos: Square, toPos: Square, player: Player,checker: Checker): Board

    fun getMove(actualPos:Square): Move? {
        return moves.find { it.toPos == actualPos }
    }
}

    class BoardDraw(moves: List<Move>) : Board(moves,Player.BLACK) {
        override fun play(fromPos: Square, toPos: Square, player: Player,checker: Checker ): Board {
            throw IllegalStateException("This game has already finished with a draw.")
        }
    }

    class BoardWinner(moves: List<Move>, val winner: Player) : Board(moves,winner) {
        override fun play(fromPos: Square, toPos: Square, player: Player,checker: Checker ): Board {
            throw IllegalStateException("The player $winner won this game.")
        }
    }


    fun initialSquares():List<Move>{
        var x:List<Move> = emptyList()

        listPlays.filter { it[0].digitToInt() > BOARD_DIM-3 || it[0].digitToInt() <= 3 }.forEach { pos->
            val position = if(pos[0].toString() > 5.toString()) Move( Player.BLACK,pos.toSquareOrNull() ,pos.toSquareOrNull(),Checker('b'))
            else Move( Player.WHITE,pos.toSquareOrNull() ,pos.toSquareOrNull(),Checker('w') )

            x = x + position
        }
        return x

    }


    class BoardRun(moves: List<Move> = initialSquares(), turner: Player = Player.WHITE, val lastPlayer: Player = Player.BLACK) : Board(moves,turner) {
        override fun play(fromPos: Square, toPos: Square, player: Player,checker: Checker ): Board {
            //require(turner == player){"not your turn"}

            require(!moves.any { m -> m.toPos==toPos })
            { "Position $toPos occupied! Please play on an empty position." }

            val CurMove = Move(player, fromPos , toPos,checker)
            val PrevMove = moves.filter { it.toPos==fromPos }

            val NS = toPos.row.number-fromPos.row.number
            val OE = toPos.column.index-fromPos.column.index
            val compass:String =if(NS>0){ if(OE>0) "NE" else "NO"} else{ if(OE>0) "SE" else "SO" }

            val PrevSquare= when(compass){
                "NE"-> Square((toPos.row.number-1).toRowOrNull(),(toPos.column.index-1).indexToColumn())
                "NO"-> Square((toPos.row.number-1).toRowOrNull(),(toPos.column.index+1).indexToColumn())
                "SE"-> Square((toPos.row.number+1).toRowOrNull(),(toPos.column.index-1).indexToColumn())
                else -> Square((toPos.row.number+1).toRowOrNull(),(toPos.column.index+1).indexToColumn())
            }

                val MoveEaten = moves.filter { it.toPos==PrevSquare }

                moves = moves - PrevMove - MoveEaten + CurMove

            return when {
                checkWinner(moves, player) -> BoardWinner(moves , player)
                checkDraw(moves, player) -> BoardDraw(moves )
                else -> BoardRun(moves , player)
            }
        }
    }


private fun checkWinner(moves: List<Move>, player: Player) = moves.count{ move -> move.player == player.returnOppositePlayer() } == 0


private fun checkDraw(moves: List<Move>, player: Player):Boolean {
        if (moves.filter { pos-> pos.player==player }.size==1 &&
            moves.filter { pos-> pos.player!=player }.size==1) return true
        return false

}

