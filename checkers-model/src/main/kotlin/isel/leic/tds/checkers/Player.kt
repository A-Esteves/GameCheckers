package isel.leic.tds.checkers

import java.lang.IllegalArgumentException

enum class Player(val symbol: Char) {
    WHITE('w'), BLACK('b');
    fun turn() = if(this == WHITE) BLACK else WHITE

    fun serialize() = "$symbol"
}

fun String.toPlayer(): Player {
    require(this.length == 1) {"Illegal symbol with more than a single char."}
    return Player
        .values()
        .find { it.symbol == this[0] }
        ?: throw IllegalArgumentException("There is no player for symbol $this")
}

fun Player.returnOppositePlayer(): Player{
    return Player
        .values()
        .find { it.symbol != this.symbol }
        ?: throw IllegalArgumentException("There is no player ${this.symbol}")
}

