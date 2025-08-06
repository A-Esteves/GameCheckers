package isel.leic.tds.checkers

data class Move(val player: Player, val fromPos: Square?, val toPos: Square?, val checker: Checker) {
    fun serialize() = "${player.symbol}${fromPos}${toPos}${checker.symbol}"
    companion object {
        /**
         * @param input Must have 3 characters corresponding to  line and column!
         */
        fun deserialize(input: String) : Move {
            require(input.length == 6) { "The input string must have 2 pairs of characters, fromPosition and toPosition" }

            return Move(
                input[0].toString().toPlayer(),
                Square(input[1].toString().toInt().toRowOrNull(), input[2].toColumnOrNull()),
                Square(input[3].toString().toInt().toRowOrNull(), input[4].toColumnOrNull()),
                Checker(input[5])
            )
        }
    }
}