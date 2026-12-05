package com.kidart.princess.drawing

/**
 * Bounded undo/redo list (ADR-004). When more than [cap] operations exist, the oldest is handed
 * to [bake] (drawn permanently into the base bitmap) and can no longer be undone.
 */
class DrawHistory<T>(private val cap: Int = 50, private val bake: (T) -> Unit) {
    private val ops = ArrayDeque<T>()
    private val redo = ArrayDeque<T>()

    val items: List<T> get() = ops
    val canUndo get() = ops.isNotEmpty()
    val canRedo get() = redo.isNotEmpty()

    fun add(op: T) {
        ops.addLast(op)
        redo.clear()
        while (ops.size > cap) bake(ops.removeFirst())
    }

    fun undo(): Boolean {
        redo.addLast(ops.removeLastOrNull() ?: return false)
        return true
    }

    fun redo(): Boolean {
        ops.addLast(redo.removeLastOrNull() ?: return false)
        return true
    }

    fun clear() { ops.clear(); redo.clear() }
}
