package com.akitech.akislides.editor

import com.akitech.akislides.domain.PresentationDocument
import com.akitech.akislides.domain.Slide
import org.junit.Assert.*
import org.junit.Test

class PresentationEditorSessionTest {
    private fun session() = PresentationEditorSession(
        PresentationDocument(id = "deck-1", title = "First deck", slides = listOf(Slide("slide-1")))
    )

    @Test fun addsSlideAndUndoRedoRestoresDocument() {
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

    @Test fun addsAndEditsTextWithReversibleCommands() {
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

    @Test fun geometryAndStyleAreScopedAndUndoable() {
        val editor = session()
        val first = editor.addText("slide-1", "First")
        val second = editor.addText("slide-1", "Second")
        val untouched = editor.document.slides.single().elements.last()
        editor.updateGeometry(first, 40f, 50f, 180f, 60f, 15f)
        editor.updateStyle(first, 32f, "#FF0000", true, "center")
        val changed = editor.document.slides.single().elements.first()
        assertEquals(40f, changed.x)
        assertEquals(32f, changed.fontSize)
        assertEquals("#FF0000", changed.color)
        assertTrue(changed.bold)
        assertEquals(untouched, editor.document.slides.single().elements.last())
        assertTrue(editor.undo())
        assertEquals(24f, editor.document.slides.single().elements.first().fontSize)
        assertTrue(editor.undo())
        assertEquals(24f, editor.document.slides.single().elements.first().x)
        assertTrue(editor.redo())
        assertEquals(40f, editor.document.slides.single().elements.first().x)
        assertEquals(second, editor.document.slides.single().elements.last().id)
    }

    @Test fun rejectsInvalidGeometryAndStyleWithoutChangingDocument() {
        val editor = session()
        val id = editor.addText("slide-1", "Safe")
        val original = editor.document
        assertThrows(IllegalArgumentException::class.java) {
            editor.updateGeometry(id, Float.NaN, 0f, 10f, 10f, 0f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            editor.updateStyle(id, 20f, "red", false, "start")
        }
        assertEquals(original, editor.document)
    }

    @Test fun addsShapeObjectsWithGeometryAndUndoRedo() {
        val editor = session()
        val rectangle = editor.addShape("slide-1", "rectangle")
        editor.addShape("slide-1", "ellipse")
        editor.addShape("slide-1", "line")
        val objects = editor.document.slides.single().elements
        assertEquals(listOf("rectangle", "ellipse", "line"), objects.map { it.type })
        assertEquals(rectangle, objects[0].id)
        assertEquals(100f, objects[1].width)
        assertEquals(4f, objects[2].height)
        assertTrue(editor.undo())
        assertEquals(2, editor.document.slides.single().elements.size)
        assertTrue(editor.redo())
        assertEquals(3, editor.document.slides.single().elements.size)
        assertThrows(IllegalArgumentException::class.java) { editor.addShape("slide-1", "triangle") }
    }

    @Test fun rejectsInvalidTargetsAndBlankTitles() {
        val editor = session()
        assertThrows(IllegalArgumentException::class.java) { editor.addText("missing", "x") }
        assertThrows(IllegalArgumentException::class.java) { editor.rename("   ") }
    }

    @Test fun newEditClearsRedoBranch() {
        val editor = session()
        editor.addSlide()
        assertTrue(editor.undo())
        editor.rename("Changed")
        assertFalse(editor.canRedo)
    }
}
