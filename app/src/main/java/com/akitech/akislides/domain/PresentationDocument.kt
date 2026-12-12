package com.akitech.akislides.domain

data class PresentationDocument(
    val schemaVersion: Int = 1,
    val id: String,
    val title: String,
    val slides: List<Slide> = emptyList()
)

data class Slide(
    val id: String,
    val elements: List<SlideElement> = emptyList()
)

data class SlideElement(
    val id: String,
    val type: String,
    val text: String? = null
)

sealed interface DocumentValidation {
    data object Valid : DocumentValidation
    data class Invalid(val reasons: List<String>) : DocumentValidation
}

object PresentationDocumentValidator {
    fun validate(document: PresentationDocument): DocumentValidation {
        val errors = mutableListOf<String>()
        if (document.schemaVersion != 1) errors += "Unsupported schema version"
        if (document.id.isBlank()) errors += "Document ID is required"
        if (document.title.isBlank()) errors += "Document title is required"

        val slideIds = document.slides.map { it.id }
        if (slideIds.any(String::isBlank)) errors += "Slide IDs must not be blank"
        if (slideIds.distinct().size != slideIds.size) errors += "Slide IDs must be unique"

        val elementIds = document.slides.flatMap { it.elements }.map { it.id }
        if (elementIds.any(String::isBlank)) errors += "Element IDs must not be blank"
        if (elementIds.distinct().size != elementIds.size) errors += "Element IDs must be unique"

        return if (errors.isEmpty()) DocumentValidation.Valid else DocumentValidation.Invalid(errors)
    }
}
