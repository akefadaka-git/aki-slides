package com.akitech.akislides.editor

import com.akitech.akislides.domain.DocumentValidation
import com.akitech.akislides.domain.PresentationDocument
import com.akitech.akislides.domain.PresentationDocumentValidator
import com.akitech.akislides.domain.Slide
import com.akitech.akislides.domain.SlideElement
import java.util.UUID

/** Validated in-memory document session with bounded undo/redo history. */
class PresentationEditorSession(initial: PresentationDocument) {
    private var current = initial
    private val history = EditorCommandHistory()

    val document: PresentationDocument get() = current
    val canUndo: Boolean get() = history.canUndo
    val canRedo: Boolean get() = history.canRedo

    init {
        require(PresentationDocumentValidator.validate(initial) == DocumentValidation.Valid) {
            "Cannot edit an invalid presentation document"
        }
    }

    fun rename(title: String) {
        val clean = title.trim()
        require(clean.isNotEmpty()) { "Presentation title is required" }
        commit(current.copy(title = clean))
    }

    fun addSlide(): String {
        val id = "slide-${UUID.randomUUID()}"
        commit(current.copy(slides = current.slides + Slide(id)))
        return id
    }

    fun addText(slideId: String, text: String = "Double tap to edit text"): String {
        require(current.slides.any { it.id == slideId }) { "Slide does not exist" }
        val id = "element-${UUID.randomUUID()}"
        val element = SlideElement(id = id, type = "text", text = text)
        commit(current.copy(slides = current.slides.map { slide ->
            if (slide.id == slideId) slide.copy(elements = slide.elements + element) else slide
        }))
        return id
    }

    fun addShape(slideId: String, type: String): String {
        require(type in setOf("rectangle", "ellipse", "line")) { "Unsupported shape type" }
        require(current.slides.any { it.id == slideId }) { "Slide does not exist" }
        val id = "element-${UUID.randomUUID()}"
        val shape = when (type) {
            "ellipse" -> SlideElement(id = id, type = type, x = 36f, y = 36f, width = 100f, height = 100f)
            "line" -> SlideElement(id = id, type = type, x = 36f, y = 36f, width = 180f, height = 4f, fillColor = "#202124", strokeColor = "#202124", strokeWidth = 0f)
            else -> SlideElement(id = id, type = type, x = 36f, y = 36f, width = 140f, height = 90f)
        }
        commit(current.copy(slides = current.slides.map { slide ->
            if (slide.id == slideId) slide.copy(elements = slide.elements + shape) else slide
        }))
        return id
    }

    fun updateText(elementId: String, text: String) {
        require(current.slides.any { slide -> slide.elements.any { it.id == elementId } }) {
            "Text element does not exist"
        }
        commit(current.copy(slides = current.slides.map { slide ->
            slide.copy(elements = slide.elements.map { element ->
                if (element.id == elementId && element.type == "text") element.copy(text = text) else element
            })
        }))
    }

    fun updateGeometry(elementId: String, x: Float, y: Float, width: Float, height: Float, rotation: Float) {
        requireElement(elementId)
        commit(updateElement(elementId) { it.copy(x = x, y = y, width = width, height = height, rotation = rotation) })
    }

    fun updateStyle(elementId: String, fontSize: Float, color: String, bold: Boolean, alignment: String) {
        requireElement(elementId)
        commit(updateElement(elementId) { it.copy(fontSize = fontSize, color = color, bold = bold, alignment = alignment) })
    }

    private fun requireElement(id: String) {
        require(current.slides.any { slide -> slide.elements.any { it.id == id } }) { "Element does not exist" }
    }

    private fun updateElement(id: String, transform: (SlideElement) -> SlideElement) = current.copy(
        slides = current.slides.map { slide -> slide.copy(elements = slide.elements.map { if (it.id == id) transform(it) else it }) }
    )

    fun undo(): Boolean = history.undo()
    fun redo(): Boolean = history.redo()

    private fun commit(next: PresentationDocument) {
        require(PresentationDocumentValidator.validate(next) == DocumentValidation.Valid) {
            "Edit would produce an invalid presentation"
        }
        if (next == current) return
        val before = current
        history.execute(object : EditorCommandHistory.Command {
            override fun execute() { current = next }
            override fun undo() { current = before }
        })
    }
}
