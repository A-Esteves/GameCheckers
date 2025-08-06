package isel.leic.tds.checkers

const val BOARD_DIM = 8
const val BOARD_SIZE = BOARD_DIM * BOARD_DIM

class Square private constructor(val row: Row, val column: Column, val black: Boolean) {
    companion object{
        val values = (0 until BOARD_SIZE).map { index -> Square((index / BOARD_DIM).indexToRow(), (index% BOARD_DIM).indexToColumn(),index % 2 == 0)
        }

        operator fun invoke(rowIndex: Int, columnIndex: Int): Square {
            require(rowIndex in 0 until BOARD_DIM) {
                "Illegal! Index in Row to Square must be between 0 and ${BOARD_DIM-1}"
            }
            require(columnIndex in 0 until BOARD_DIM) {
                "Illegal! Index in Column to Square must be between 0 and ${BOARD_DIM-1}"
            }
            return values
                .find { it.row.index == rowIndex && it.column.index == columnIndex }
                    ?: throw IllegalAccessError("Index can't be null")
        }

        operator fun invoke(row: Row?, column: Column?): Square {
            require(row?.number in 1 .. BOARD_DIM) {
                "Illegal! Number to Row must be between 1 and $BOARD_DIM"
            }
            require(column?.symbol in 'a' until 'a' + BOARD_DIM) {
                "Illegal! Symbol to Column must be between 'a' and ${'a' + BOARD_DIM}"
            }
            return values
                .find { it.row == row && it.column == column } ?: throw IllegalAccessError("A Column or a Row can't be null")
        }
    }

    override fun toString(): String {
        return "${this.row.number}${this.column.symbol}"
    }
}

fun String.toSquareOrNull(): Square?{
    require(this[0] in '1' .. '8')  {
        "Illegal! Number to Row must be between 1 and $BOARD_DIM"
        return null
    }
    require(this[1] in 'a' until 'a' + BOARD_DIM) {
        "Illegal! Symbol to Column must (${this[1]}) be between 'a' and ${'a' + BOARD_DIM}"
        return null
    }
    return Square(Row(this[0].digitToInt()), Column(this[1]))
}

