package io.github.alissonjr98.mylibrary.domain.updater

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun `returns true when remote version is higher`() {
        assertTrue(VersionComparator.isNewer("v0.1.1", "0.1.0"))
        assertTrue(VersionComparator.isNewer("1.0.0", "0.9.9"))
        assertTrue(VersionComparator.isNewer("v1.2.0", "1.1.9-debug"))
    }

    @Test
    fun `returns false when remote version is equal or lower`() {
        assertFalse(VersionComparator.isNewer("v0.1.0", "0.1.0"))
        assertFalse(VersionComparator.isNewer("0.1.0", "0.1.0-debug"))
        assertFalse(VersionComparator.isNewer("0.0.9", "0.1.0"))
    }
}
