package isel.leic.tds.gui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.material.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.*
import isel.leic.tds.checkers.*
import isel.leic.tds.storage.StringSerializer

import kotlin.system.exitProcess


val SQUARE_SIDE: Dp = 60.dp
val HEADER_THICKNESS: Dp = 20.dp
const val BOARD_SIDE = 8

@Composable
fun FrameWindowScope.Menu(onNew: (String) -> Unit) {
    val (newGameDialog, setNewGameDialog) = remember { mutableStateOf(false) }
    if (newGameDialog)
        dialogInput({ name ->
            onNew(name)
            setNewGameDialog(false)
        }) {
            setNewGameDialog(false)
        }
    MenuBar {
        Menu("Game", mnemonic = 'G') {
            Item("Start", onClick = { setNewGameDialog(true) })
            Item("Refresh", onClick = { }, enabled = false)
            Item("Exit", onClick = { exitProcess(0) })
        }
        Menu("Options", mnemonic = 'O') {
            CheckboxItem("Show targets", checked = true, onCheckedChange = { })
            CheckboxItem("Auto-Refresh", checked = true, onCheckedChange = { })
        }
    }
}




@Composable
fun boardViewBlack(
    board: Board?,
    onCellClick: (Square) -> Unit,
    possiblePlays: MutableState<List<Square>?>,
    sqclicked: MutableState<Square?>
) {
    var cont = 0

    Column(modifier = Modifier.background(Color.Red)) {
        Row(
            modifier = Modifier
                .background(color = Color.Red)
                .padding(start = HEADER_THICKNESS)
        ) {
            for (l in 'a'..'h') {
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = SQUARE_SIDE, height = HEADER_THICKNESS),
                    contentAlignment = Alignment.Center
                ) {
                    Text(l.toString())
                }
            }
        }
        repeat(BOARD_DIM) { row ->
            Row {
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = HEADER_THICKNESS, height = SQUARE_SIDE),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = (row + 1).toString())
                }
                repeat(BOARD_DIM) { col ->
                    val move = board?.moves?.find { it.toPos == Square(BOARD_SIDE - row - 1, col) }
                    cont++
                    val possiblePlay = possiblePlays.value?.contains(Square(BOARD_SIDE - row - 1, col))
                    cell(
                        cont % 2 != 0,
                        Square(BOARD_SIDE - row - 1, col),
                        onCellClick,
                        move?.checker,
                        possiblePlay,
                        sqclicked.value
                    )
                }
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = HEADER_THICKNESS, height = SQUARE_SIDE)
                )
            }
            cont++
        }
    }
}

@Composable
fun boardViewWhite(
    board: Board?,
    onCellClick: (Square) -> Unit,
    possiblePlays: MutableState<List<Square>?>,
    sqclicked: MutableState<Square?>
) {
    var cont = 0

    Column(modifier = Modifier.background(Color.Red)) {
        Row(
            modifier = Modifier
                .background(color = Color.Red)
                .padding(start = HEADER_THICKNESS)
        ) {
            for (l in 'a'..'h') {
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = SQUARE_SIDE, height = HEADER_THICKNESS),
                    contentAlignment = Alignment.Center
                ) {
                    Text(l.toString())
                }
            }
        }
        repeat(BOARD_DIM) { row ->
            Row {
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = HEADER_THICKNESS, height = SQUARE_SIDE),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = (BOARD_SIDE - row).toString())
                }
                repeat(BOARD_DIM) { col ->
                    val move = board?.moves?.find { it.toPos == Square(row, col) }
                    cont++
                    val possiblePlay = possiblePlays.value?.contains(Square(row, col))
                    cell(cont % 2 == 0, Square(row, col), onCellClick, move?.checker, possiblePlay, sqclicked.value)
                }
                Box(
                    modifier = Modifier
                        .background(color = Color.Red)
                        .size(width = HEADER_THICKNESS, height = SQUARE_SIDE)
                )
            }
            cont++
        }
    }
}

@Composable
fun cell(
    black: Boolean,
    position: Square,
    onCellClick: (Square) -> Unit,
    checker: Checker?,
    possiblePlay: Boolean?,
    sqclicked: Square?
) {
    var color = if (black) Color.DarkGray else Color.White
    if (possiblePlay == true) color = Color.Green

    val mod = if (/*possiblePlay==true*/ position == sqclicked) {
        Modifier
            .size(60.dp)
            .clickable(onClick = { onCellClick(position) })
            .background(color)
            .border(4.dp, Color.Red)
    } else {
        Modifier
            .size(60.dp)
            .clickable(onClick = { onCellClick(position) })
            .background(color)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = mod
    ) {
        val painter = checker?.painter
        if (painter != null) {
            Image(
                painter = painterResource(painter),
                contentDescription = "Piece",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun dialogMessage(msg: String?, onClose: () -> Unit) {
    if (msg != null)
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

object BoardSerializer : StringSerializer<Board> {
    override fun write(obj: Board) = obj.serialize()
    override fun parse(input: String) = Board.deserialize(input)
}


@Composable
fun bottomBar(game: GameAsync?, bottomMessages: MutableState<GameState.Messages?>) {
    Box(
        modifier = Modifier
            .size(width = SQUARE_SIDE * BOARD_SIDE + HEADER_THICKNESS * 2, height = HEADER_THICKNESS)
            .background(color = Color.Red)
            .padding(start = HEADER_THICKNESS)
    )
    {
        Text(bottomMessages.value?.initialMessage ?: "", modifier = Modifier.align(Alignment.TopStart))
        Text(bottomMessages.value?.gameName ?: "", modifier = Modifier.align(Alignment.TopStart))
        Text(bottomMessages.value?.player ?: "", modifier = Modifier.align(Alignment.TopCenter))
        if (bottomMessages.value?.initialMessage == null) {
            val turn = if (game?.board?.turner == game?.player) "Your turn" else "Waiting..."
            Text(turn, modifier = Modifier.align(Alignment.TopEnd))
        }
    }
}





