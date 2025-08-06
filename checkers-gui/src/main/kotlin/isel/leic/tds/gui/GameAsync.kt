package isel.leic.tds.gui

import StorageAsync
import isel.leic.tds.checkers.*

data class GameAsync(
    val name: String,
    val board: Board,
    val player: Player
)

suspend fun startGame(name: String, storage: StorageAsync<String, Board>) : GameAsync {
    val board = storage.load(name) ?: return GameAsync(name, storage.new(name), Player.WHITE)
    if(board.moves.size == 24) return GameAsync(name, board, Player.BLACK)
    storage.delete(name)
    return GameAsync(name, storage.new(name), Player.WHITE)

}

suspend fun GameAsync.play(storage: StorageAsync<String, Board>,fromPos:Square, toPos: Square,player:Player,comeu:Boolean) : GameAsync {
        val currPlayerPositions = this.board.moves.filter { it.player == player }.find { it.toPos == fromPos }
        val piece = if (this.player==Player.WHITE && currPlayerPositions?.checker?.symbol== 'w' && toPos.row.number==8  ) currPlayerPositions.checker.changeType()
            else
                if(this.player==Player.BLACK && currPlayerPositions?.checker?.symbol== 'b' && toPos.row.number==1 ) currPlayerPositions?.checker?.changeType()
                else currPlayerPositions?.checker

        require(piece != null) { "you dont have a piece at $fromPos" }


        val board = this.board.play(fromPos,toPos, this.player, piece)


        val maybeeat = eatAsync(this)
        if (comeu){
            if (maybeeat.flag && maybeeat.list.find { pos -> pos.FromPos == toPos } != null ) board.turner = board.turner else board.turner = board.turner?.turn()
        }
        else board.turner = board.turner?.turn()

        storage.save(this.name, board)
        return this.copy(board = board)
}





