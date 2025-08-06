package isel.leic.tds.checkers

import kotlin.test.assertEquals
import isel.leic.tds.*
import isel.leic.tds.ui.ExitCommandOop
import isel.leic.tds.ui.Game
import isel.leic.tds.ui.RefreshCommandOop
import isel.leic.tds.ui.readCommandsOop
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class UiTest {

    @Test
    fun `Check command action returning null finishes de readCommands loop`() {
        redirectInOut(listOf("exit")) {
            readCommandsOop<Game>(mapOf(
                "EXIT" to ExitCommandOop
            ))
        }
    }

    @Test fun `Check invalid command`() {
        val lines = redirectInOut(listOf("dummy", "exit")) {
            readCommandsOop<Game>(mapOf(
                "EXIT" to ExitCommandOop
            ))
        }
        assertEquals("Invalid command DUMMY", lines[0])
        lines.forEach { println(it) }
    }





    fun redirectInOut(stmts: List<String>, block: () -> Unit): List<String> {
        /**
         * First store the standard input and output and
         * redirect to memory.
         */
        val oldOut = System.out
        val oldIn = System.`in`
        val mem = ByteArrayOutputStream()
        System.setOut(PrintStream(mem))
        System.setIn(ByteArrayInputStream("dummy\nexit\n".toByteArray()))
        /**
         * Execute given block.
         */
        block()
        /**
         * Restore standard input and output and return the resulting output lines.
         */
        System.setOut(oldOut)
        System.setIn(oldIn)
        return mem
            .toString()
            .split(System.lineSeparator())
            .map { if (it.startsWith("> ")) it.drop(2) else it }
    }
}