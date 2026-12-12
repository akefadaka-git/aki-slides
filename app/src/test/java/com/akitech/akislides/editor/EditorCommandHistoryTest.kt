package com.akitech.akislides.editor

import org.junit.Assert.*
import org.junit.Test

class EditorCommandHistoryTest {
    private class SetValue(
        private val read: () -> Int,
        private val write: (Int) -> Unit,
        private val next: Int
    ) : EditorCommandHistory.Command {
        private var previous = 0
        override fun execute() {
            previous = read()
            write(next)
        }
        override fun undo() = write(previous)
    }

    @Test fun undoAndRedoRestoreValues() {
        var value = 1
        val history = EditorCommandHistory()
        history.execute(SetValue({ value }, { value = it }, 2))
        assertEquals(2, value)
        assertTrue(history.undo())
        assertEquals(1, value)
        assertTrue(history.redo())
        assertEquals(2, value)
    }

    @Test fun newEditClearsRedoBranch() {
        var value = 0
        val history = EditorCommandHistory()
        history.execute(SetValue({ value }, { value = it }, 1))
        assertTrue(history.undo())
        history.execute(SetValue({ value }, { value = it }, 3))
        assertFalse(history.canRedo)
        assertEquals(3, value)
    }

    @Test fun capacityEvictsOldestUndo() {
        var value = 0
        val history = EditorCommandHistory(capacity = 2)
        for (next in 1..3) history.execute(SetValue({ value }, { value = it }, next))
        assertTrue(history.undo())
        assertTrue(history.undo())
        assertFalse(history.undo())
        assertEquals(1, value)
    }

    @Test fun failedExecuteDoesNotEnterHistory() {
        val history = EditorCommandHistory()
        try {
            history.execute(object : EditorCommandHistory.Command {
                override fun execute() { error("expected") }
                override fun undo() = Unit
            })
            fail("Expected failure")
        } catch (_: IllegalStateException) {
            assertFalse(history.canUndo)
        }
    }
}
