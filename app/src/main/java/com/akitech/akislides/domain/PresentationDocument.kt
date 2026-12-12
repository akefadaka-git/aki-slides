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
    val text: String? = null,
    val x: Float = 24f,
    val y: Float = 24f,
    val width: Float = 312f,
    val height: Float = 80f,
    val rotation: Float = 0f,
    val fontSize: Float = 24f,
    val color: String = "#202124",
    val bold: Boolean = false,
    val alignment: String = "start",
    val fillColor: String = "#FFCA28",
    val strokeColor: String = "#202124",
    val strokeWidth: Float = 2f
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

        document.slides.flatMap { it.elements }.forEach { element ->
            if (!element.x.isFinite() || !element.y.isFinite() || element.x !in 0f..10000f || element.y !in 0f..10000f) errors += "Element position must be finite and within bounds"
            if (!element.width.isFinite() || !element.height.isFinite() || element.width !in 1f..10000f || element.height !in 1f..10000f) errors += "Element dimensions must be finite, positive and within bounds"
            if (!element.rotation.isFinite() || element.rotation !in -360f..360f) errors += "Element rotation must be between -360 and 360 degrees"
            if (!element.fontSize.isFinite() || element.fontSize !in 1f..256f) errors += "Element font size must be between 1 and 256"
            if (!element.color.matches(Regex("^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$"))) errors += "Element color must be a 6- or 8-digit hex value"
            if (element.alignment !in setOf("start", "center", "end")) errors += "Element alignment is invalid"
            if (element.type !in setOf("text", "rectangle", "ellipse", "line")) errors += "Element type is invalid"
            if (!element.strokeWidth.isFinite() || element.strokeWidth !in 0f..64f) errors += "Element stroke width must be between 0 and 64"
            if (!element.fillColor.matches(Regex("^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$"))) errors += "Element fill color must be a 6- or 8-digit hex value"
            if (!element.strokeColor.matches(Regex("^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$"))) errors += "Element stroke color must be a 6- or 8-digit hex value"
        }
        return if (errors.isEmpty()) DocumentValidation.Valid else DocumentValidation.Invalid(errors)
    }
}
