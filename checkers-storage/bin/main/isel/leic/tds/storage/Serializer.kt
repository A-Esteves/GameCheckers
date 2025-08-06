package isel.leic.tds.storage

/**
 * Serializer interface for strings.
 * Given an object obj, parse(write(obj)) == obj (i.e. equals)
 */
interface StringSerializer<T> {
    fun write(obj: T) : String
    fun parse(input: String): T
}