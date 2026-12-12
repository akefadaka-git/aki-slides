package com.akitech.akislides

import com.akitech.akislides.domain.DocumentValidation
import com.akitech.akislides.domain.PresentationDocument
import com.akitech.akislides.domain.PresentationDocumentValidator
import com.akitech.akislides.domain.Slide
import com.akitech.akislides.domain.SlideElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationDocumentValidatorTest {
    @Test
    fun acceptsValidEmptyPresentation() {
        val result = PresentationDocumentValidator.validate(
            PresentationDocument(id = "deck-1", title = "First deck")
        )
        assertEquals(DocumentValidation.Valid, result)
    }

    @Test
    fun rejectsBlankIdentityAndTitle() {
        val result = PresentationDocumentValidator.validate(
            PresentationDocument(id = " ", title = " ")
        )
        assertTrue(result is DocumentValidation.Invalid)
        assertEquals(2, (result as DocumentValidation.Invalid).reasons.size)
    }

    @Test
    fun rejectsDuplicateSlideAndElementIds() {
        val result = PresentationDocumentValidator.validate(
            PresentationDocument(
                id = "deck-1",
                title = "Deck",
                slides = listOf(
                    Slide("slide-1", listOf(SlideElement("element-1", "text"))),
                    Slide("slide-1", listOf(SlideElement("element-1", "shape")))
                )
            )
        )
        assertTrue(result is DocumentValidation.Invalid)
        val reasons = (result as DocumentValidation.Invalid).reasons
        assertTrue(reasons.contains("Slide IDs must be unique"))
        assertTrue(reasons.contains("Element IDs must be unique"))
    }
}
