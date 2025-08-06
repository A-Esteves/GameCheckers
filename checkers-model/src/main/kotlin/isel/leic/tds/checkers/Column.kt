package isel.leic.tds.checkers


class Column private constructor(val symbol: Char, val index: Int) {
    companion object {
        val values = (0 until BOARD_DIM).map { index -> Column('a' + index, index) }

        operator fun invoke(symbol: Char): Column {
            return values
                .find { it.symbol == symbol }?: throw IndexOutOfBoundsException("Illegal coordinates must be between 'a' and ${'a' + BOARD_DIM}")
        }
    }
}

fun Char.toColumnOrNull(): Column?{
    require(this in 'a' until 'a' + BOARD_DIM) {
        "Illegal coordinates must be between 'a' and ${'a' + BOARD_DIM}"
        return null
    }
    return Column(this)
}

fun Int.indexToColumn(): Column {
    require(this in 0 until BOARD_DIM) {
        throw IndexOutOfBoundsException("Illegal coordinates must be between 0 and ${BOARD_DIM-1}")
    }
    return Column.values[this]
}
