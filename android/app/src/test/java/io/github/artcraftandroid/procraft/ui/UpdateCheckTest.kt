package io.github.artcraftandroid.procraft.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The theme mod's update check: a stale manifest or withdrawn release must never offer a downgrade. */
class UpdateCheckTest {
    @Test
    fun versionOfTagReadsTheWorkflowTag() {
        assertEquals("0.0.9-theme.27", versionOfTag("theme-0.0.9-theme.27-27"))
        assertEquals("", versionOfTag("v0.0.9"))
        assertEquals("", versionOfTag("theme-0.0.9-theme.27"))
    }

    @Test
    fun onlyStrictlyNewerVersionsCount() {
        assertTrue(isNewerVersion("0.0.9-theme.28", "0.0.9-theme.27"))
        assertTrue(isNewerVersion("0.0.10-theme.1", "0.0.9-theme.98"))
        assertTrue(isNewerVersion("0.0.9-theme.1", "0.0.9-beta"))
        assertFalse(isNewerVersion("0.0.9-theme.27", "0.0.9-theme.27"))
        assertFalse(isNewerVersion("0.0.9-theme.26", "0.0.9-theme.27"))
        assertFalse(isNewerVersion("0.0.9-beta", "0.0.9-theme.27"))
        assertFalse(isNewerVersion("not-a-version", "0.0.9-theme.27"))
    }
}
