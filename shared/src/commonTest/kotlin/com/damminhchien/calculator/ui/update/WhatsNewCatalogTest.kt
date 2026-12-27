package com.damminhchien.calculator.ui.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WhatsNewCatalogTest {
    @Test
    fun firstUpdateListsItsChanges() = assertEquals(3, whatsNewFor("1.0.1")?.size)

    @Test
    fun unknownVersionHasNoNotes() = assertNull(whatsNewFor("0.0.0"))
}
