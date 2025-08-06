package isel.leic.tds.gui
import FileStorageAsync
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.*
import isel.leic.tds.checkers.*
import isel.leic.tds.storage.StringSerializer
import kotlin.system.exitProcess

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose for Desktop",
        state = WindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize.Unspecified
        )
    ) {
        val scope = rememberCoroutineScope()
        val game = remember {
            GameState(
                scope,
                FileStorageAsync("out", { BoardRun() }, BoardSerializer)
            )
        }
        Menu(game::startGame)
        Column {
            BoardView(game.board?.board, game::play)
            DialogMessage(game.message, game::dismissMessage)
        }
    }
}
/*
@Composable
fun FrameWindowScope.TicTacToeMenu(onNew: () -> Unit) {
    MenuBar {
        Menu("TicTacToe", mnemonic = 'T') {
            Item("New", onClick = onNew)
            Item("Exit", onClick = { exitProcess(0) })
        }
    }
}

@Composable
fun DialogMessage(msg: String?, onClose: () -> Unit) {
    if(msg != null)
        Dialog(
            onCloseRequest = onClose,
            state = rememberDialogState(
                position = WindowPosition(Alignment.Center),
                size = DpSize.Unspecified
            )
        ) {
            Text(msg)
        }
}
*/
object BoardSerializer: StringSerializer<Board> {
    override fun write(obj: Board) = obj.serialize()
    override fun parse(input: String) =  Board.deserialize(input)
}