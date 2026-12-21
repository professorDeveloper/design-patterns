package behavioral.memento.editor

class TextEditor {
    private var text: String = ""
    private var cursor: Int = 0

    fun type(input: String) {
        text = text.substring(0, cursor) + input + text.substring(cursor)
        cursor += input.length
    }

    fun moveCursor(position: Int) {
        cursor = position.coerceIn(0, text.length)
    }

    fun moveCursorToEnd() {
        cursor = text.length
    }

    fun backspace(count: Int) {
        val start = (cursor - count).coerceAtLeast(0)
        text = text.removeRange(start, cursor)
        cursor = start
    }

    fun save(): EditorMemento = Snapshot(text, cursor)

    fun restore(memento: EditorMemento) {
        require(memento is Snapshot) { "Unknown memento: $memento" }
        text = memento.text
        cursor = memento.cursor
    }

    fun render(): String = "\"" + text.substring(0, cursor) + "|" + text.substring(cursor) + "\""

    private class Snapshot(val text: String, val cursor: Int) : EditorMemento
}
