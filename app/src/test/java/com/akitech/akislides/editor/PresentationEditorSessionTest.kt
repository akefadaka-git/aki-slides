package com.akitech.akislides.editor

import com.akitech.akislides.domain.PresentationDocument
import com.akitech.akislides.domain.Slide
import org.junit.Assert.*
import org.junit.Test

class PresentationEditorSessionTest {
    private fun session() = PresentationEditorSession(
        PresentationDocument(id = "deck-1", title = "First deck", slides = listOf(Slide("slide-1")))
    )

    @Test
    fun addsSlideAndUndoRedoRestoresDocument() {
        val editor = session()
        val original = editor.document
        val addedId = editor.addSlide()
        assertEquals(2, editor.document.slides.size)
        assertEquals(addedId, editor.document.slides.last().id)
        assertTrue(editor.canUndo)
        assertTrue(editor.undo())
        assertEquals(original, editor.document)
        assertTrue(editor.canRedo)
        assertTrue(editor.redo())
        assertEquals(2, editor.document.slides.size)
    }

    @Test
    fun addsAndEditsTextWithReversibleCommands() {
        val editor = session()
        val elementId = editor.addText("slide-1", "Hello")
        editor.updateText(elementId, "AKI SLIDES")
        assertEquals("AKI SLIDES", editor.document.slides.single().elements.single().text)
        assertTrue(editor.undo())
        assertEquals("Hello", editor.document.slides.single().elements.single().text)
        assertTrue(editor.undo())
        assertTrue(editor.document.slides.single().elements.isEmpty())
        assertTrue(editor.redo())
        assertEquals("Hello", editor.document.slides.single().elements.single().text)
    }

    @Test
    fun rejectsInvalidTargetsAndBlankTitles() {
        val editor = session()
        assertThrows(IllegalArgumentException::class.java) { editor.addText("missing", "x") }
        assertThrows(IllegalArgumentException::class.java) { editor.rename("   ") }
    }

    @Test
    fun newEditClearsRedoBranch() {
        val editor = session()
        editor.addSlide()
        assertTrue(editor.undo())
        editor.rename("Changed")
        assertFalse(editor.canRedo)
    }
}
