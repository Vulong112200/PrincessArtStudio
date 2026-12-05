package com.kidart.princess.storage

import java.io.File
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties
import java.util.UUID

/** One saved creation: a folder holding meta.properties plus image files (see docs/ARCHITECTURE.md §4). */
class Artwork(val id: String, val dir: File, val meta: Properties) {
    val type: String get() = meta.getProperty("type", "")
    val updatedAt: Long get() = meta.getProperty("updatedAt", "0").toLongOrNull() ?: 0L
    operator fun get(key: String): String? = meta.getProperty(key)
    fun file(name: String) = File(dir, name)
}

/**
 * Folder-per-artwork store. Files are written to *.tmp then moved into place;
 * meta.properties is written last, so a folder without it is an unfinished save and is ignored.
 */
class ArtworkStore(private val root: File) {

    fun list(type: String? = null): List<Artwork> =
        (root.listFiles() ?: emptyArray())
            .mapNotNull { load(it.name) }
            .filter { type == null || it.type == type }
            .sortedByDescending { it.updatedAt }

    fun load(id: String): Artwork? {
        val dir = File(root, id)
        val metaFile = File(dir, META)
        if (!metaFile.isFile) return null
        return runCatching {
            val p = Properties()
            metaFile.reader(Charsets.UTF_8).use { p.load(it) }
            Artwork(id, dir, p)
        }.getOrNull()
    }

    /**
     * Saves (or overwrites) an artwork. [files] maps file name -> writer.
     * Returns the artwork id.
     */
    fun save(
        id: String?,
        type: String,
        data: Map<String, String>,
        files: Map<String, (OutputStream) -> Unit> = emptyMap(),
        now: Long = System.currentTimeMillis(),
    ): String {
        val artId = id ?: UUID.randomUUID().toString()
        val dir = File(root, artId).apply { mkdirs() }
        val created = load(artId)?.get("createdAt") ?: now.toString()
        files.forEach { (name, write) -> writeAtomic(File(dir, name)) { write(it) } }
        val p = Properties()
        data.forEach { (k, v) -> p.setProperty(k, v) }
        p.setProperty("type", type)
        p.setProperty("createdAt", created)
        p.setProperty("updatedAt", now.toString())
        writeAtomic(File(dir, META)) { out -> out.writer(Charsets.UTF_8).let { w -> p.store(w, null); w.flush() } }
        return artId
    }

    fun delete(id: String) = File(root, id).deleteRecursively()

    fun deleteAll() = (root.listFiles() ?: emptyArray()).forEach { it.deleteRecursively() }

    /** Removes folders left behind by an interrupted first save. */
    fun cleanupIncomplete() = (root.listFiles() ?: emptyArray())
        .filter { it.isDirectory && !File(it, META).isFile }
        .forEach { it.deleteRecursively() }

    fun totalBytes(): Long = root.walkBottomUp().filter { it.isFile }.sumOf { it.length() }

    private fun writeAtomic(target: File, write: (OutputStream) -> Unit) {
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.outputStream().use { write(it) }
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    companion object {
        const val META = "meta.properties"
        const val PREVIEW = "preview.png"
        const val LAYER = "layer.png"
    }
}
