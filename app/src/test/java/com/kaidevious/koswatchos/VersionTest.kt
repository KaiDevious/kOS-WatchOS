package com.kaidevious.koswatchos

import org.junit.Assert.assertEquals
import org.junit.Test

class VersionTest {
    @Test
    fun initialVersionIs010() {
        assertEquals("0.1.0", BuildConfig.VERSION_NAME)
    }
}
