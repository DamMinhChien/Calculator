package com.damminhchien.calculator.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateCheckTest {
    @Test
    fun prefixedTag() {
        assertTrue(isNewerVersion("v1.0.1", "1.0.0"))
        assertFalse(isNewerVersion("v1.0.0", "1.0.0"))
    }

    @Test
    fun numericComparison() {
        assertTrue(isNewerVersion("1.10.0", "1.9.0"))
        assertTrue(isNewerVersion("2.0", "1.9.9"))
    }

    @Test
    fun missingPartIsZero() {
        assertFalse(isNewerVersion("1.0", "1.0.0"))
        assertTrue(isNewerVersion("1.0.1", "1.0"))
    }

    @Test
    fun olderOrUnknownTag() {
        assertFalse(isNewerVersion("0.9.0", "1.0.0"))
        assertFalse(isNewerVersion("nightly", "1.0.0"))
        assertFalse(isNewerVersion("", "1.0.0"))
    }

    @Test
    fun prereleaseOfSameVersion() {
        assertFalse(isNewerVersion("1.0.0-beta.1", "1.0.0"))
        assertTrue(isNewerVersion("1.1.0-rc1", "1.0.0"))
    }

    @Test
    fun readsGitHubRelease() {
        val json = """
            {"tag_name":"v1.2.0","html_url":"https://github.com/DamMinhChien/Calculator/releases/tag/v1.2.0",
             "body":"- Sửa lỗi","draft":false,"prerelease":false,
             "assets":[{"name":"notes.txt","browser_download_url":"https://x/notes.txt"},
                       {"name":"calculator-1.2.0.apk","browser_download_url":"https://x/calculator-1.2.0.apk"}]}
        """.trimIndent()
        val info = parseLatestRelease(json)
        assertEquals("v1.2.0", info?.tag)
        assertEquals("https://x/calculator-1.2.0.apk", info?.apkUrl)
        assertEquals("https://github.com/DamMinhChien/Calculator/releases/tag/v1.2.0", info?.pageUrl)
        assertEquals("• Sửa lỗi", info?.notes)
    }

    @Test
    fun brokenJsonIsNull() {
        assertNull(parseLatestRelease("không phải json"))
        assertNull(parseLatestRelease("""{"message":"Not Found"}"""))
    }
}
