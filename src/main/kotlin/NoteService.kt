interface HasId {
    var id: Int
}

interface Deletable: HasId{
    var isDeleted: Boolean
}

interface Textable: HasId{
    var text: String
}

data class Note (
    override var id: Int,
    val ownerId: Int,
    override var text: String,
    override var isDeleted: Boolean = false,
    val canDelete: Boolean = true,
    val canEdit: Boolean = true,
    val canComment: Boolean = true
) : Deletable, Textable

data class Comment (
    override var id: Int,
    val noteId: Int,
    val fromId: Int,
    val date: Int,
    override var text: String,
    override var isDeleted: Boolean = false,
) : Deletable, Textable

class TargetIsDeletedException (message: String) : RuntimeException (message)

class SomeService<T : HasId>{
    private val items = mutableListOf<T>()
    private var nextId: Int = 0

    fun add(item: T): T {
        nextId ++
        item.id = nextId
        items.add(item)
        return item
    }
    fun getAll():List<T> = items

    fun getById (id: Int): T {
        val item = items.find {it.id==id} ?: throw IllegalArgumentException("This item not found")
        return item
    }

    fun createComment (target: Deletable, comment: T): T {
        if (target.isDeleted) {
            throw TargetIsDeletedException ("Target has been deleted")
        }
        return add(comment)
    }

    fun delete (item: T) {
        if (item is Deletable) {
            if (item.isDeleted) {
                throw TargetIsDeletedException("Target has been deleted")
            }
            item.isDeleted = true
        } else throw IllegalArgumentException("This item cannot be deleted")
    }

    fun deleteById (id: Int) {
        val item = getById(id)
        delete (item)
    }

    fun edit (item: T, newText: String) {
        if (item is Deletable) {
            if (item.isDeleted) {
                throw TargetIsDeletedException("Target has been deleted")
            }
        }
        if (item is Textable) {
            item.text = newText
        } else throw IllegalArgumentException("This item cannot be edited")
    }

    fun editById (id:Int, newText: String) {
        val item = getById(id)
        edit (item, newText)
    }

    fun clear() {
        items.clear()
        nextId = 0
    }
}
object NoteService {
    val noteSpace = SomeService<Note>()
    val commentSpace = SomeService<Comment>()

    fun getNotesByOwner (ownerId: Int): List<Note> {
        return noteSpace.getAll().filter{it.ownerId==ownerId && !it.isDeleted}
    }

    fun getCommentsForNote (noteId: Int): List<Comment> {
        return commentSpace.getAll().filter{it.noteId==noteId && !it.isDeleted}
    }
}