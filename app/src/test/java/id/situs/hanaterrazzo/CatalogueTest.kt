package id.situs.hanaterrazzo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueTest {
    @Test
    fun readsTheFilesOfTheSite() {
        val items = """[{"id": 5, "name": "Quantum", "price": "IDR 1.800.000", "featured": true, "main": true, "new": "field"},
            {"id": 6, "name": "Vortex"}]"""
        val catalogue = parse(items, """[{"id": 1}, {"id": 2}]""")
        assertEquals(listOf(1, 2), catalogue.slides)
        assertEquals("Quantum", catalogue.items[0].name)
        assertTrue(catalogue.items[0].featured)
        assertEquals("", catalogue.items[1].sku) // a missing field is not a crash
        assertEquals("https://hana.situs.id/assets/3d/6.glb", catalogue.items[1].model)
    }
}
