package isel.leic.tds.ui

import com.mongodb.ConnectionString
import com.mongodb.client.MongoDatabase
import isel.leic.tds.checkers.*
import isel.leic.tds.storage.MongoStorage
import isel.leic.tds.storage.StringSerializer
import org.litote.kmongo.KMongo

/**
 * Main function to connect with MongoDB.
 */
fun main() {
    val connectionString = "mongodb+srv://grupo10:tds32d10@cluster0.2hkv1xu.mongodb.net/?retryWrites=true&w=majority"
    val db: MongoDatabase = KMongo
        .createClient(ConnectionString(connectionString))
        .getDatabase("checkers")

    val serializer = object : StringSerializer<Board> {
        override fun write(obj: Board) = obj.serialize()
        override fun parse(input: String) = Board.deserialize(input)
    }
    val fs = MongoStorage("game", db, {BoardRun()} ,serializer)

    readCommandsOop(mapOf(
        "EXIT" to ExitCommandOop,
        "START" to StartCommandOop(fs),
        "PLAY" to PlayCommandOop(fs),
        "REFRESH" to RefreshCommandOop(fs),
    ))
}

/**
 * Function that prints the board, turn and player color.
 */
fun printBoard(game:Game) {
    print("  +---------------+   Turn = ${game.board.moves.last().player.turn().symbol}\n")
    Square.values.forEach { pos ->
        if (pos.column.symbol != 'a'){
        if (pos.row.number%2==0 && pos.column.index%2!=0 && game.board.getMove(pos) != null) print(" ")
        if (pos.row.number%2!=0 && pos.column.index%2==0 && game.board.getMove(pos) != null ) print(" ")}

        if (pos.column.symbol == 'a')
            print("${(pos.row.number)} |${game.board.getMove(pos)?.checker?.symbol ?: ""}")
        else
            print("${game.board.getMove(pos)?.checker?.symbol ?: " "}")

        if (pos.row.number%2!=0 && pos.column.index%2==0 && game.board.getMove(pos) == null ) print("-")

        if (pos.row.number%2!=0 && pos.column.index%2!=0) print(" ")
        if (pos.row.number%2==0 && pos.column.index%2==0) print(" ")
        if (pos.row.number%2==0 && pos.column.index%2!=0 && game.board.getMove(pos) == null) print("-")

        if (pos.column.symbol == 'h')
            if(pos.row.number == 8 ) print("|   Player = ${game.player.symbol}\n")
            else print("|\n")
    }

    print("  +---------------+\n")
    println("   a b c d e f g h")
    if(game.board is BoardWinner)
        game.board.winner.apply{ println("Player ${game.board.winner} wins.") }
}
