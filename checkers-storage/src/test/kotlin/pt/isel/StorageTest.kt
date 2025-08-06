package pt.isel

import isel.leic.tds.checkers.*
import isel.leic.tds.storage.FileStorage
import isel.leic.tds.storage.MongoStorage
import isel.leic.tds.storage.StringSerializer
import java.io.File
import java.lang.IllegalArgumentException
import kotlin.test.*

class StorageTest {
    class DummyEntity(
        val id: Int,
        val address: String? = null
    )
    object DummySerializer : StringSerializer<DummyEntity> {
        override fun write(obj: DummyEntity) = "${obj.id};${obj.address}"
        override fun parse(input: String): DummyEntity {
            val words = input.split(";")
            return DummyEntity(words[0].toInt(), words[1])
        }
    }

    val testFolder = "out"
    val dummyId = 712535

    @BeforeTest fun setup() {
        val f = File("$testFolder/$dummyId.txt")
        if(f.exists()) f.delete()
    }

    @Test fun `Create an entity with existing id throws exception`() {
        val fs = FileStorage(testFolder, ::DummyEntity, DummySerializer)
        fs.new(dummyId)
        val err = assertFailsWith<IllegalArgumentException> { fs.new(dummyId) }
        assertEquals(err.message, "There is already an entity with given id $dummyId")
    }

    @Test fun `Load an entity with unknown id returns null`() {
        val fs = FileStorage(testFolder, ::DummyEntity, DummySerializer)
        assertNull(fs.load(7612541))
    }

    @Test fun `Load an existing entity`() {
        val fs = FileStorage(testFolder, ::DummyEntity, DummySerializer)
        fs.new(dummyId)
        assertNotNull(fs.load(dummyId))
    }

    @Test fun `Save an entity and load it`() {
        val fs = FileStorage(testFolder, ::DummyEntity, DummySerializer)
        fs.new(dummyId)
        fs.save(dummyId, DummyEntity(dummyId, "Rua Rosa"))
        val obj = fs.load(dummyId)
        assertNotNull(obj)
        assertEquals(dummyId, obj.id)
        assertEquals("Rua Rosa", obj.address)
    }

    @Test fun `Save a complex entity and load it`() {
        val serializer = object : StringSerializer<Board> {
            override fun write(obj: Board) = obj.serialize()
            override fun parse(input: String) =  Board.deserialize(input)
        }
        val fs = FileStorage<Int, Board>(testFolder, { BoardRun() }, serializer)
        val board = fs
            .new(dummyId)
        fs.save(dummyId, board)
        val actual = fs.load(dummyId)
        assertNotNull(actual)
        assertNotSame(board, actual)
        assertIs<BoardRun>(actual)
        val iter = actual.moves.iterator()
        board.moves.forEach { assertEquals(it, iter.next()) }
    }

    @Test fun `Delete an entity`() {
        val idToDelete = 12345
        val fs = FileStorage(testFolder, ::DummyEntity, DummySerializer)
        fs.new(idToDelete)
        fs.delete(idToDelete)
        assertNull(fs.load(idToDelete))
    }
}
