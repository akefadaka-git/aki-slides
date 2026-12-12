package com.akitech.akislides.editor

/**
 * Reversible command stack. A command must make its execute/undo pair symmetric.
 * New edits invalidate the redo branch; failed commands never enter history.
 */
class EditorCommandHistory(private val capacity: Int = 200) {
    interface Command {
        fun execute()
        fun undo()
    }

    private val undoStack = ArrayDeque<Command>()
    private val redoStack = ArrayDeque<Command>()

    init { require(capacity > 0) { "History capacity must be positive" } }

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun execute(command: Command) {
        command.execute()
        undoStack.addLast(command)
        while (undoStack.size > capacity) undoStack.removeFirst()
        redoStack.clear()
    }

    fun undo(): Boolean {
        val command = undoStack.removeLastOrNull() ?: return false
        try {
            command.undo()
            redoStack.addLast(command)
            return true
        } catch (failure: Throwable) {
            undoStack.addLast(command)
            throw failure
        }
    }

    fun redo(): Boolean {
        val command = redoStack.removeLastOrNull() ?: return false
        try {
            command.execute()
            undoStack.addLast(command)
            while (undoStack.size > capacity) undoStack.removeFirst()
            return true
        } catch (failure: Throwable) {
            redoStack.addLast(command)
            throw failure
        }
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
