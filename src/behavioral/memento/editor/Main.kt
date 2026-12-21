package behavioral.memento.editor

fun main() {
    val editor = TextEditor()
    val history = History(editor)

    fun show(action: String) {
        println("%-30s %-28s undo=%d redo=%d".format(action, editor.render(), history.undoCount, history.redoCount))
    }

    show("start")

    history.edit { type("Salom") }
    show("type \"Salom\"")

    history.edit { type(", dunyo!") }
    show("type \", dunyo!\"")

    history.edit {
        moveCursor(5)
        type(" Kotlin")
    }
    show("insert \" Kotlin\" at 5")

    history.edit {
        moveCursorToEnd()
        backspace(8)
    }
    show("backspace x8")

    history.undo()
    show("undo")

    history.undo()
    show("undo")

    history.redo()
    show("redo")

    history.edit { type("!") }
    show("type \"!\"")

    val redone = history.redo()
    show("redo -> $redone")
}
