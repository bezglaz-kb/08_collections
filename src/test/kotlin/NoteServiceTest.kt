import org.junit.Assert.*
import org.junit.Test
import org.junit.Before

class NoteServiceTest {
    @Before
    fun setUp() {
        NoteService.noteSpace.clear()
        NoteService.commentSpace.clear()
    }

    @Test
    fun getAllNotes() {
        val note1 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Заметка юзера 1"))
        val note2 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Еще одна заметка юзера 1"))
        val note3 = NoteService.noteSpace.add(Note(id = 0, ownerId = 2, text = "Заметка юзера 2"))

        val activeNotes = NoteService.noteSpace.getAll()
        assertEquals(3, activeNotes.size)
    }

    @Test
    fun getById() {
        val note1 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Заметка юзера 1"))
        val note2 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Еще одна заметка юзера 1"))
        val note3 = NoteService.noteSpace.add(Note(id = 0, ownerId = 2, text = "Заметка юзера 2"))

        val chosenNote = NoteService.noteSpace.getById(3)
        assertEquals("Заметка юзера 2", chosenNote.text)
    }

    @Test
    fun DeleteOneNote() {
        val note1 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Заметка юзера 1"))
        val note2 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Еще одна заметка юзера 1"))
        val note3 = NoteService.noteSpace.add(Note(id = 0, ownerId = 2, text = "Заметка юзера 2"))

        NoteService.noteSpace.delete(note2)
        val activeNotes = NoteService.getNotesByOwner(1)
        assertEquals(1, activeNotes.size)
    }

    @Test(expected = TargetIsDeletedException::class)
    fun deleteByIdError() {
        val note1 = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Заметка юзера 1"))
        val note2 =
            NoteService.noteSpace.add(Note(id = 0, ownerId = 1, isDeleted = true, text = "Еще одна заметка юзера 1"))
        val note3 = NoteService.noteSpace.add(Note(id = 0, ownerId = 2, text = "Заметка юзера 2"))

        NoteService.noteSpace.deleteById(2)
    }

    @Test
    fun EditNote() {
        val note = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Оригинальный текст"))

        NoteService.noteSpace.editById(note.id, "Обновленный текст")

        assertEquals("Обновленный текст", note.text)
    }

    @Test(expected = TargetIsDeletedException::class)
    fun EditNoteErrorDelete() {
        val note = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, isDeleted = true, text = "Оригинальный текст"))

        NoteService.noteSpace.editById(note.id, "Обновленный текст")
    }

    @Test(expected = IllegalArgumentException::class)
    fun EditNoteErrorNotExist() {
        val note = NoteService.noteSpace.add(Note(id = 0, ownerId = 1, text = "Оригинальный текст"))

        NoteService.noteSpace.editById(9999, "Обновленный текст")
    }
}