package isel.leic.tds.ui


import isel.leic.tds.checkers.*
import isel.leic.tds.storage.Storage

data class Game(
    val name: String,
    val board: Board,
    val player: Player
){
    companion object{
        operator fun invoke(name: String, storage: Storage<String, Board>):Game{
            val board = storage.load(name) ?: return Game(name, storage.new(name), Player.WHITE)
            if(board.moves.size <= 25) return Game(name, board, Player.BLACK)
            storage.delete(name)
            return Game(name, storage.new(name), Player.WHITE)
        }
    }
}
