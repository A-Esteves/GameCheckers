package isel.leic.tds.checkers

import kotlin.IllegalArgumentException

/**
 * Class with the properties and types of a checker's piece.
 */
class Checker private constructor (val symbol: Char, val big: Boolean){
        val painter = when(symbol) {
                'w' -> "piece_w.png"
                'b' -> "piece_b.png"
                'W' -> "piece_wk.png"
                'B' -> "piece_bk.png"
                else -> null
        }
        companion object{
                private val values = listOf(Checker('w', false), Checker('b', false), Checker('W', true), Checker('B', true))
                operator fun invoke(symbol: Char): Checker{
                        return values
                                .find { it.symbol == symbol }
                                ?:throw IllegalArgumentException("Wrong symbol $symbol passed in the arguments!")
                }
                operator fun invoke(symbol: Char, big: Boolean): Checker{
                        return values
                                .find { it.symbol == symbol && it.big == big }
                                ?:throw IllegalArgumentException("Wrong symbol $symbol passed in the arguments!")
                }
        }
}

fun Checker.changeType() =
        if(this.big)Checker(this.symbol.lowercaseChar())
        else Checker(this.symbol.uppercaseChar())