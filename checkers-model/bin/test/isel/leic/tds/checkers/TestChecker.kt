package isel.leic.tds.checkers

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class TestChecker {
    @Test
    fun `Create all Checkers`() {
        val checkerw = Checker('w')
        val checkerW = Checker('W')
        val checkerb = Checker('b')
        val checkerB = Checker('B')
        assertSame(Checker('w', false), checkerw)
        assertSame(Checker('b', false), checkerb)
        assertSame(Checker('B', true), checkerB)
        assertSame(Checker('W', true), checkerW)
    }

    @Test
    fun `Check type of Checkers`() {
        val checkerw = Checker('w')
        val checkerW = Checker('W')
        val checkerb = Checker('b')
        val checkerB = Checker('B')
        assertEquals(false, checkerw.big)
        assertEquals(false, checkerb.big)
        assertEquals(true, checkerB.big)
        assertEquals(true, checkerW.big)
    }

    @Test
    fun `Wrong arguments passed`() {
        assertFailsWith<IllegalArgumentException>(
            message = "Wrong symbol s passed in the arguments!",
            block = {
                Checker('s')
            }
        )
        assertFailsWith<IllegalArgumentException>(
            message = "Wrong symbol q passed in the arguments!",
            block = {
                Checker('q', false)
            }
        )
        assertFailsWith<IllegalArgumentException>(
            message = "Wrong symbol m passed in the arguments!",
            block = {
                Checker('m', true)
            }
        )
        assertFailsWith<IllegalArgumentException>(
            message = "Wrong symbol V passed in the arguments!",
            block = {
                Checker('V')
            }
        )
    }

    @Test
    fun `Change Type of Checker`() {
        val checkerw = Checker('w').changeType()
        val checkerW = Checker('W').changeType()
        val checkerb = Checker('b').changeType()
        val checkerB = Checker('B').changeType()
        assertEquals(true, checkerw.big)
        assertEquals(true, checkerb.big)
        assertEquals(false, checkerB.big)
        assertEquals(false, checkerW.big)
        assertSame(Checker('W', true), checkerw)
        assertSame(Checker('B', true), checkerb)
        assertSame(Checker('b', false), checkerB)
        assertSame(Checker('w', false), checkerW)
    }

}
