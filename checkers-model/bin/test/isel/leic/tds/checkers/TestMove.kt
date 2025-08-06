package isel.leic.tds.checkers

import org.junit.Test
import kotlin.test.assertEquals

class TestMove {

    @Test
    fun `Serialize a Move`() {
        val move = Move(Player.WHITE, Square(1.toRowOrNull(), 'a'.toColumnOrNull()), Square(2.toRowOrNull(), 'b'.toColumnOrNull()), Checker('w'))
        assertEquals("w1a2bw" ,move.serialize())
    }

    @Test
    fun `Deserialize a Move`() {
        val move = "w1a2bw"
        assertEquals(Player.WHITE ,Move.deserialize(move).player)
        assertEquals(Square(1.toRowOrNull(), 'a'.toColumnOrNull()) ,Move.deserialize(move).fromPos)
        assertEquals(Square(2.toRowOrNull(), 'b'.toColumnOrNull()) ,Move.deserialize(move).toPos)
        assertEquals(Checker('w') ,Move.deserialize(move).checker)
    }
}