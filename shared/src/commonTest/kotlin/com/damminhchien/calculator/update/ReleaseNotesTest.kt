package com.damminhchien.calculator.update

import kotlin.test.Test
import kotlin.test.assertEquals

class ReleaseNotesTest {
    @Test
    fun generatedNotesWithoutContentAreEmpty() {
        val raw = """
            <!-- Release notes generated using configuration in .github/release.yml at v1.0.5 -->


            **Full Changelog**: https://github.com/DamMinhChien/Calculator/compare/v1.0.4...v1.0.5
        """.trimIndent()
        assertEquals("", cleanReleaseNotes(raw))
    }

    @Test
    fun pullRequestListIsCleaned() {
        val raw = """
            ## What's Changed
            ### Bug fixes
            * fix: sửa lỗi **gõ** phím by @DamMinhChien in https://github.com/DamMinhChien/Calculator/pull/12
            * feat: thêm [chủ đề](https://x.vn) mới in https://github.com/DamMinhChien/Calculator/pull/13

            **Full Changelog**: https://github.com/DamMinhChien/Calculator/compare/v1.0.4...v1.0.5
        """.trimIndent()
        val expected = """
            Bug fixes
            • fix: sửa lỗi gõ phím
            • feat: thêm chủ đề mới
        """.trimIndent()
        assertEquals(expected, cleanReleaseNotes(raw))
    }

    @Test
    fun handwrittenNotesAreKept() {
        val raw = """
            Có gì mới:
            - Sửa lỗi `ln`
            - Thêm đồ thị



            Cảm ơn bạn!
        """.trimIndent().replace("\n", "\r\n")
        val expected = """
            Có gì mới:
            • Sửa lỗi ln
            • Thêm đồ thị

            Cảm ơn bạn!
        """.trimIndent()
        assertEquals(expected, cleanReleaseNotes(raw))
    }

    @Test
    fun newContributorsAreRemoved() {
        val raw = """
            ## New Contributors
            * @a made their first contribution in https://github.com/x/y/pull/1
            * Thêm A
        """.trimIndent()
        assertEquals("• Thêm A", cleanReleaseNotes(raw))
        assertEquals("", cleanReleaseNotes(""))
    }
}
