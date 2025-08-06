package isel.leic.tds.checkers

import org.junit.Test
import java.lang.IllegalArgumentException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TestPlayer {
    @Test
    fun `Create players`() {
        val playerWHITE = Player.WHITE
        val playerBLACK = Player.BLACK
        assertEquals('w', playerWHITE.symbol)
        assertEquals('b', playerBLACK.symbol)
    }

    @Test
    fun `Get player turn`() {
        val playerWHITE = Player.WHITE
        val playerBLACK = Player.BLACK
        assertEquals(Player.BLACK, playerWHITE.turn())
        assertEquals(Player.WHITE, playerBLACK.turn())
    }
    @Test
    fun `Create players from Strings`() {
        val playerWHITE = "w"
        val playerBLACK = "b"
        val emptyString = ""
        val bigString = "wklnwdk"
        val wrongChar = "t"
        assertEquals(Player.WHITE, playerWHITE.toPlayer())
        assertEquals(Player.BLACK, playerBLACK.toPlayer())
        assertFailsWith<IllegalArgumentException>(
            message = "There is no player for symbol $emptyString",
            block = {
                emptyString.toPlayer()
            }
        )
        assertFailsWith<IllegalArgumentException>(
            message = "There is no player for symbol $bigString",
            block = {
                bigString.toPlayer()
            }
        )
        assertFailsWith<IllegalArgumentException>(
            message = "There is no player for symbol $wrongChar",
            block = {
                wrongChar.toPlayer()
            }
        )
    }

    @Test
    fun `Get oposite player`() {
        val playerWHITE = Player.WHITE
        val playerBLACK = Player.BLACK
        val wrongPlayer = "s"
        assertEquals(Player.BLACK, playerWHITE.returnOppositePlayer())
        assertEquals(Player.WHITE, playerBLACK.returnOppositePlayer())
        assertFailsWith<IllegalArgumentException>(
            message = "There is no player $wrongPlayer",
            block = {
                wrongPlayer.toPlayer()
            }
        )
    }

}