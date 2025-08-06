package isel.leic.tds.gui

import FileStorageAsync
import MongoStorageAsync
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.*
import isel.leic.tds.checkers.*
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

/*
//Main using MongoDB
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose for Desktop",
        state = WindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize.Unspecified
        )
    ) {
        val connectionString = "mongodb+srv://grupo10:tds32d10@cluster0.2hkv1xu.mongodb.net/?retryWrites=true&w=majority"
        val db: CoroutineDatabase = KMongo.createClient(connectionString).coroutine.getDatabase("checkers")
        val scope = rememberCoroutineScope()
        val game = remember {
            GameState(
                scope,
                MongoStorageAsync("game", {BoardRun()}, BoardSerializer, db)
            )
        }
        Menu(game::startGame)
        Column {
            if (game.board?.player == Player.BLACK)
                boardViewBlack(game.board?.board, game::play, game.possiblePlays, game.sqq)
            else
                boardViewWhite(game.board?.board, game::play, game.possiblePlays, game.sqq)
            dialogMessage(game.message, game::dismissMessage)
            bottomBar(game.board, game.bottomMessages)

        }
    }
}

 */

//Main using FileStorageAsync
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
            if (game.board?.player == Player.BLACK)
                boardViewBlack(game.board?.board, game::play, game.possiblePlays, game.sqq)
            else
                boardViewWhite(game.board?.board, game::play, game.possiblePlays, game.sqq)
            dialogMessage(game.message, game::dismissMessage)
            bottomBar(game.board, game.bottomMessages)
        }
    }
}


