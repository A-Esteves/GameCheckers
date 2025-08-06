package isel.leic.tds.checkers

class Row private constructor(val number: Int, val index: Int) {
    companion object {
        val values = (0 until BOARD_DIM).map { index -> Row(BOARD_DIM -index, index) }

        operator fun invoke(number: Int): Row {
            return values
                .find { it.number == number }?: throw IndexOutOfBoundsException("Illegal row coordinates must be between 1 and $BOARD_DIM")
        }
    }
}

fun Int.toRowOrNull(): Row?{
    require(this in 1 until BOARD_DIM +1) {
        "Illegal coordinates must be between 1 and $BOARD_DIM"
        return null
    }
    return Row(this)
}

fun Int.indexToRow(): Row {
    require(this in 0 until BOARD_DIM) {
        throw IndexOutOfBoundsException("Illegal coordinates must be between 0 and ${BOARD_DIM -1}")
    }
    return Row.values[this]
}
