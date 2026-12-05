package com.kidart.princess

import com.kidart.princess.storage.ArtworkStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ArtworkStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun saveLoadUpdateDelete() {
        val store = ArtworkStore(tmp.root)
        val id = store.save(null, "coloring", mapOf("page" to "ocean/fish", "fill.3" to "#FF8FB8", "title" to "Cá · Fish"),
            mapOf("preview.png" to { o -> o.write(byteArrayOf(1, 2, 3)) }), now = 100)
        val a = store.load(id)!!
        assertEquals("coloring", a.type)
        assertEquals("#FF8FB8", a["fill.3"])
        assertEquals("Cá · Fish", a["title"]) // UTF-8 round trip
        assertEquals(3L, a.file("preview.png").length())

        store.save(id, "coloring", mapOf("page" to "ocean/fish"), now = 200)
        val b = store.load(id)!!
        assertEquals("100", b["createdAt"])
        assertEquals(200L, b.updatedAt)
        assertNull(b["fill.3"]) // meta is replaced, not merged

        store.save(null, "drawing", emptyMap(), now = 300)
        assertEquals(listOf("drawing", "coloring"), store.list().map { it.type })
        assertEquals(1, store.list("coloring").size)

        store.delete(id)
        assertNull(store.load(id))
        assertTrue(File(tmp.root, id).exists().not())
    }

    @Test fun folderWithoutMetaIsIgnoredAndCleaned() {
        val store = ArtworkStore(tmp.root)
        File(tmp.root, "half").apply { mkdirs(); File(this, "preview.png").writeText("x") }
        File(tmp.root, "corrupt").apply { mkdirs(); File(this, "meta.properties").writeText("\\u12") }
        assertEquals(0, store.list().size)
        store.cleanupIncomplete()
        assertTrue(!File(tmp.root, "half").exists())
    }
}
