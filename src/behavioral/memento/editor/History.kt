package behavioral.memento.editor

class History(private val editor: TextEditor) {
    private val undoStack = ArrayDeque<EditorMemento>()
    private val redoStack = ArrayDeque<EditorMemento>()

    fun edit(change: TextEditor.() -> Unit) {
        undoStack.addLast(editor.save())
        redoStack.clear()
        editor.change()
    }

    fun undo(): Boolean {
        val memento = undoStack.removeLastOrNull() ?: return false
        redoStack.addLast(editor.save())
        editor.restore(memento)
        return true
    }

    fun redo(): Boolean {
        val memento = redoStack.removeLastOrNull() ?: return false
        undoStack.addLast(editor.save())
        editor.restore(memento)
        return true
    }

    val undoCount: Int
        get() = undoStack.size

    val redoCount: Int
        get() = redoStack.size
}
