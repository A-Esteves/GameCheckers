package pt.isel

import MongoStorageAsync
import com.mongodb.ConnectionString
import com.mongodb.client.MongoCollection
import isel.leic.tds.checkers.*
import isel.leic.tds.storage.StringSerializer
import kotlinx.coroutines.runBlocking
import org.litote.kmongo.coroutine.*
import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.litote.kmongo.reactivestreams.*

class MongoStorageAsyncTest {

    class Student(val _id: Any, val name: String)

    private val connectionString = "mongodb+srv://grupo10:tds32d10@cluster0.2hkv1xu.mongodb.net/?retryWrites=true&w=majority"
    private val db: CoroutineDatabase = KMongo
        .createClient(ConnectionString(connectionString)).coroutine
        .getDatabase("checkers")
    private val coll = "game"
    private val gameId = "super"
    private val gameIdToDelete = "toDelete"

    @BeforeTest fun setup() {
        runBlocking {
            db.getCollection<Student>(coll).deleteOneById(gameId)
            db.getCollection<Student>(coll).deleteOneById(gameIdToDelete)
        }
    }
    @Test fun `Check Mongo Db Connection`() {
        runBlocking {
            val collStudents: CoroutineCollection<Student> = db.getCollection<Student>("test")
            collStudents.insertOne(Student(Random.nextInt(), "Ze Manel"))
        }
    }

    @Test fun `Save and load a complex entity Board - Move - Square`() {
        runBlocking {
            val serializer = object : StringSerializer<Board> {
                override fun write(obj: Board) = obj.serialize()
                override fun parse(input: String) = Board.deserialize(input)
            }
            val fs = MongoStorageAsync(coll, { BoardRun() }, serializer, db)
            val board = fs
                .new(gameId)
            fs.save(gameId, board)
            assertEquals(board.moves, fs.load(gameId)?.moves)
        }
    }

    @Test fun `Delete an entity`() {
        runBlocking {
            val serializer = object : StringSerializer<Board> {
                override fun write(obj: Board) = obj.serialize()
                override fun parse(input: String) = Board.deserialize(input)
            }
            val fs = MongoStorageAsync(coll,{ BoardRun() }, serializer, db)
            val board = fs
                .new(gameIdToDelete)
            fs.save(gameIdToDelete, board)
            fs.delete(gameIdToDelete)
            assertNull(fs.load(gameIdToDelete))
        }
    }

}
