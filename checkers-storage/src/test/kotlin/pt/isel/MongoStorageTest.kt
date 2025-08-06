package pt.isel

import com.mongodb.ConnectionString
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import isel.leic.tds.checkers.*
import isel.leic.tds.storage.MongoStorage
import isel.leic.tds.storage.StringSerializer
import org.litote.kmongo.KMongo
import org.litote.kmongo.deleteOneById
import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MongoStorageTest {

    class Student(val _id: Any, val name: String)

    private val connectionString = "mongodb+srv://grupo10:tds32d10@cluster0.2hkv1xu.mongodb.net/?retryWrites=true&w=majority"
    private val db: MongoDatabase = KMongo
        .createClient(ConnectionString(connectionString))
        .getDatabase("checkers")
    private val coll = "game"
    private val gameId = "super"
    private val gameIdToDelete = "toDelete"

    @BeforeTest fun setup() {
        db.getCollection(coll).deleteOneById(gameId)
        db.getCollection(coll).deleteOneById(gameIdToDelete)
    }

    @Test fun `Check Mongo Db Connection`() {
        val collStudents: MongoCollection<Student> = db.getCollection("test", Student::class.java)
        collStudents.insertOne(Student(Random.nextInt(), "Ze Manel"))
    }

    @Test fun `Save and load a complex entity Board - Move - Square`() {
        val serializer = object : StringSerializer<Board> {
            override fun write(obj: Board) = obj.serialize()
            override fun parse(input: String) = Board.deserialize(input)
        }
        val fs = MongoStorage(coll, db, { BoardRun() } ,serializer)
        val board = fs
            .new(gameId)
        fs.save(gameId, board)
        assertEquals(board.moves, fs.load(gameId)?.moves)
    }

    @Test fun `Delete an entity`() {
        val serializer = object : StringSerializer<Board> {
            override fun write(obj: Board) = obj.serialize()
            override fun parse(input: String) = Board.deserialize(input)
        }
        val fs = MongoStorage(coll, db, { BoardRun() } ,serializer)
        val board = fs
            .new(gameIdToDelete)
        fs.save(gameIdToDelete, board)
        fs.delete(gameIdToDelete)
        assertNull(fs.load(gameIdToDelete))
    }

}
