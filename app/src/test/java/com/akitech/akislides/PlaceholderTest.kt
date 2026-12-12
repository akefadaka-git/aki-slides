package com.akitech.akislides

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceholderTest {
    @Test
    fun initialVersionNameIsDefined() {
        assertEquals("0.1.0", BuildConfig.VERSION_NAME)
    }
}
