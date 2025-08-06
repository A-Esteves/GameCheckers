package isel.leic.tds.checkers

import java.lang.IllegalArgumentException
import kotlin.test.*

class TestBoard {

    @Test
    fun `Playing twice on same position throws IllegalArgumentException`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            BoardRun()
                .play(Square(Row(3), Column('c')), Square(Row(3), Column('c')), Player.WHITE, Checker('w'))
        }
        assertEquals("Position 3c occupied! Please play on an empty position.", ex.message)
    }

    @Test
    fun `The same player can't play twice`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            BoardRun()
                .play(Square(Row(3), Column('c')), Square(Row(4), Column('b')), Player.WHITE, Checker('w'))
                .play(Square(Row(4), Column('b')), Square(Row(5), Column('c')), Player.WHITE, Checker('w'))
        }
        assertEquals("Player WHITE cannot play twice!", ex.message)
    }

    @Test
    fun `Deserialize a Board`() {
        val boardRun = "BoardRun\n" +
                "w1a1aw\n" +
                "w1c1cw\n" +
                "w1e1ew\n" +
                "w1g1gw\n" +
                "w2b2bw\n" +
                "w2d2dw\n" +
                "w2f2fw\n" +
                "w2h2hw\n" +
                "w3a3aw\n" +
                "w3c3cw\n" +
                "w3e3ew\n" +
                "w3g3gw\n" +
                "b6b6bb\n" +
                "b6d6db\n" +
                "b6f6fb\n" +
                "b6h6hb\n" +
                "b7a7ab\n" +
                "b7c7cb\n" +
                "b7e7eb\n" +
                "b7g7gb\n" +
                "b8b8bb\n" +
                "b8d8db\n" +
                "b8f8fb\n" +
                "b8h8hb"
        assertEquals(BoardRun().moves ,Board.deserialize(boardRun).moves)

        val boardWinner = "BoardWinner\nb5a3cb"
        val moveWinner = Move.deserialize("b5a3cb")
        assertEquals(BoardWinner(listOf(moveWinner), Player.BLACK).moves ,Board.deserialize(boardWinner).moves)

        val boardDraw = "BoardDraw\nb3e2db\nw4b6dw"
        val drawMoves = listOf(Move.deserialize("b3e2db"),Move.deserialize("w4b6dw"))
        assertEquals(BoardDraw(drawMoves).moves ,Board.deserialize(boardDraw).moves)
    }

    @Test
    fun `Wrong kind passed throws error`() {
        val boardWrong = "BoardWrong\nb5a3cb"

        assertFailsWith<IllegalArgumentException>(
            message = "There is no board type for input BoardWrong",
            block = {
                Board.deserialize(boardWrong).moves
            }
        )
    }

    @Test
    fun `Function get move`() {
        val inicialPosition = Square(Row(7), Column('e'))
        val expectedMove = Move.deserialize("b7e7eb")
        assertEquals(expectedMove, BoardRun().getMove(inicialPosition))
    }

    @Test
    fun `Playing again after winning or drawing throws error`() {
        val drawMoves = listOf(Move.deserialize("b3e2db"),Move.deserialize("w4b6dw"))
        val moveAfterDraw = Move.deserialize("b5a3cb")

        assertFailsWith<IllegalStateException>(
            message = "This game has already finished with a draw.",
            block = {
                moveAfterDraw.fromPos?.let { moveAfterDraw.toPos?.let { it1 ->
                    BoardDraw(drawMoves).play(it,
                        it1, moveAfterDraw.player, moveAfterDraw.checker)
                } }
            }
        )

        val winner = Player.WHITE
        val moveWinner = Move.deserialize("b5a3cb")
        val moveAfterWinning = Move.deserialize("w2b3aw")

        assertFailsWith<IllegalStateException>(
            message = "The player $winner won this game.",
            block = {
                moveAfterWinning.fromPos?.let { moveAfterWinning.toPos?.let { it1 ->
                    BoardWinner(listOf(moveWinner), Player.WHITE).play(it,
                        it1, moveAfterWinning.player, moveAfterWinning.checker)
                } }
            }
        )
    }



}