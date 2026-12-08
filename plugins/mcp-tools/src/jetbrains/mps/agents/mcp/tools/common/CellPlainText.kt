package jetbrains.mps.agents.mcp.tools.common

import jetbrains.mps.editor.runtime.TextBuilderImpl
import jetbrains.mps.editor.runtime.style.StyleAttributes
import jetbrains.mps.nodeEditor.cellLayout.CellLayout_Horizontal
import jetbrains.mps.nodeEditor.cellLayout.CellLayout_Indent
import jetbrains.mps.nodeEditor.cellLayout.CellLayout_Vertical
import jetbrains.mps.nodeEditor.cellLayout.PunctuationUtil
import jetbrains.mps.nodeEditor.cells.EditorCell_Component
import jetbrains.mps.nodeEditor.cells.EditorCell_Indent
import jetbrains.mps.openapi.editor.TextBuilder
import jetbrains.mps.openapi.editor.cells.EditorCell
import jetbrains.mps.openapi.editor.cells.EditorCell_Collection
import javax.swing.AbstractButton
import javax.swing.JComponent
import javax.swing.JLabel

/**
 * `renderText()` of a cell tree, except for an indent-layout collection that spans several lines.
 * `CellLayout_Indent.doLayoutText` joins its lines with `\n` inside one text row. A layout that composes that row with
 * other cells loses the column: a horizontal one (the indented body of the `ConceptDeclaration` editor) indents only
 * its first line, and the second and later rows of a block of several rows inside an indent line (a vertical list)
 * land after the whole collection, padded by its char count. Such a collection is laid out by [IndentLines] into one
 * text row per line instead; every other collection is composed the way its layout's `doLayoutText` does, so a
 * projection whose indent collections each fit on one line gets exactly `renderText()`.
 *
 * A Swing component cell (`EditorCell_Component`, e.g. the `...` button after a build script's base directory) is
 * written as its button or label text in brackets, `[...]`, or as `[<component class>]`: its own `renderText()` is
 * `[JComponent <toString()> ]`, a dump of the component's bounds, border and icons. Such a cell reaches this object
 * rather than the grid renderer because a headless editor lays the component out at 0×0, so it is not a non-text leaf.
 * A component inside a layout this object does not compose (a flow or custom layout) still goes through `renderText()`;
 * when the tree holds a component cell, [render] reduces what such a dump leaves to `[<class>]`, but the other rows of
 * that composition keep the padding the dump's width gave them.
 */
internal object CellPlainText {

    private const val COMPONENT_DUMP = "[JComponent "

    fun render(root: EditorCell): String {
        val text = text(root).text
        return if (hasComponentCell(root)) scrubComponentDumps(text) else text
    }

    private fun hasComponentCell(cell: EditorCell): Boolean =
        cell is EditorCell_Component || (cell is EditorCell_Collection && cell.any(::hasComponentCell))

    private fun text(cell: EditorCell): TextBuilder {
        if (cell is EditorCell_Component) return TextBuilderImpl(componentText(cell.component))
        if (cell !is EditorCell_Collection) return cell.renderText()
        return when (cell.cellLayout.javaClass) {
            CellLayout_Indent::class.java -> indentText(cell)
            CellLayout_Horizontal::class.java -> TextBuilderImpl().also { result ->
                for (child in cell) result.appendToTheRight(text(child), PunctuationUtil.hasLeftGap(child))
            }
            CellLayout_Vertical::class.java -> TextBuilderImpl().also { result ->
                for (child in cell) result.appendToTheBottom(text(child))
            }
            else -> cell.renderText()
        }
    }

    /**
     * `renderText()` when it is one line and the collection holds no component cell; else line by line. A leaf that
     * spans several rows or lines in this rendering does so in `renderText()` too (a block of rows, or an indent
     * collection's `\n`), so a one-line `renderText()` has every leaf text equal to its `renderText()`, except for
     * component cells (see the class doc).
     */
    private fun indentText(collection: EditorCell_Collection): TextBuilder {
        val leaves = mutableListOf<EditorCell>()
        collectLeaves(collection, leaves)
        if (leaves.none(::hasComponentCell)) {
            val plain = collection.renderText()
            if (plain.size <= 1 && plain.lines.none { '\n' in it }) return plain
        }
        val texts = leaves.map(::text)
        val lines = IndentLines(EditorCell_Indent.getIndentText())
        var newLineAfter = false
        leaves.forEachIndexed { i, leaf ->
            if (isOnNewLine(collection, leaf) || newLineAfter) {
                newLineAfter = false
                lines.newLine(indentLevel(collection, leaf))
            }
            lines.append(texts[i], PunctuationUtil.hasLeftGap(leaf))
            if (CellLayout_Indent.isNewLineAfter(collection, leaf)) newLineAfter = true
        }
        return lines.result()
    }

    /** `[<button or label text>]`, else `[<simple class name>]`. */
    internal fun componentText(component: JComponent): String {
        val label = when (component) {
            is AbstractButton -> component.text
            is JLabel -> component.text
            else -> null
        }
        return "[" + (label?.takeIf { it.isNotBlank() } ?: component.javaClass.simpleName) + "]"
    }

    /**
     * Replaces each `[JComponent <toString()> ]` that `EditorCell_Component.renderText()` wrote by `[<class>]`, the class
     * read from the dump (`javax.swing.JButton[...` gives `JButton`). The dump ends at the `]` that closes its opening
     * `[`; an unbalanced dump runs to the end of its line, which is kept. Called only for a tree that holds a component
     * cell, so model text that merely contains `[JComponent ` is left alone elsewhere.
     */
    internal fun scrubComponentDumps(text: String): String {
        if (COMPONENT_DUMP !in text) return text
        val out = StringBuilder()
        var i = 0
        while (true) {
            val start = text.indexOf(COMPONENT_DUMP, i)
            if (start < 0) break
            out.append(text, i, start)
            var depth = 0
            var end = start
            while (end < text.length && text[end] != '\n') {
                if (text[end] == '[') depth++
                if (text[end] == ']' && --depth == 0) break
                end++
            }
            val body = text.substring(start + COMPONENT_DUMP.length, minOf(end, text.length))
            val className = body.takeWhile { it != '[' && it != ' ' && it != '@' }.substringAfterLast('.')
            out.append('[').append(className.ifBlank { "component" }).append(']')
            i = if (end < text.length && text[end] == ']') end + 1 else end
        }
        out.append(text, i, text.length)
        return out.toString()
    }

    /** The cells `CellLayout_Indent` lays out one after another: nested non-empty indent collections are flattened. */
    private fun collectLeaves(collection: EditorCell_Collection, leaves: MutableList<EditorCell>) {
        for (child in collection) {
            if (child is EditorCell_Collection && child.cellLayout is CellLayout_Indent && !child.isEmpty) {
                collectLeaves(child, leaves)
            } else {
                leaves += child
            }
        }
    }

    /** `CellLayout_Indent.isOnNewLine`, which is package-private. */
    private fun isOnNewLine(root: EditorCell, cell: EditorCell): Boolean {
        var current = cell
        while (current !== root) {
            if (current.style.get(StyleAttributes.INDENT_LAYOUT_ON_NEW_LINE) == true) return true
            val parent = current.parent ?: return false
            if (parent.firstCell() !== current) return false
            current = parent
        }
        return false
    }

    private fun indentLevel(root: EditorCell, cell: EditorCell): Int =
        generateSequence(cell) { it.parent }.takeWhile { it !== root }
            .count { it.style.get(StyleAttributes.INDENT_LAYOUT_INDENT) == true }

    /**
     * The lines of an indent layout, each as high as its highest block: a block's rows stay in the column where the
     * block starts, the cells after it on its line follow its widest row, and the next line starts below its last row.
     * A gap is one space, written as `CellLayout_Indent` writes it: after anything already written, also at the start
     * of a line. A block whose rows hold `\n` (an indent collection inside another layout) is split into one row per
     * text line; a `\n` in its last row ends the line there, and the cells after the block follow its last text line.
     */
    class IndentLines(private val indentText: String) {
        private val result = TextBuilderImpl()
        private var line: TextBuilder = TextBuilderImpl("")
        private var written = false

        fun newLine(indent: Int) {
            result.appendToTheBottom(line)
            line = TextBuilderImpl("")
            written = true
            repeat(indent) { line.appendToTheRight(TextBuilderImpl(indentText), false) }
        }

        fun append(block: TextBuilder, gap: Boolean) {
            if (gap && (written || line.width != 0)) line.appendToTheRight(TextBuilderImpl(" "), false)
            if (block.width != 0) written = true
            if (block.lines.none { '\n' in it }) {
                line.appendToTheRight(block, false)
                return
            }
            val rows = block.lines.flatMap { it.split('\n') }.map { it.trimEnd() }
            if ('\n' !in block.lines.last()) {
                line.appendToTheRight(stack(rows), false)
                return
            }
            line.appendToTheRight(stack(rows.dropLast(1)), false)
            result.appendToTheBottom(line)
            line = TextBuilderImpl(rows.last())
        }

        fun result(): TextBuilder = TextBuilderImpl().appendToTheBottom(result).appendToTheBottom(line)

        private fun stack(rows: List<String>): TextBuilder =
            rows.fold(TextBuilderImpl() as TextBuilder) { stack, row -> stack.appendToTheBottom(TextBuilderImpl(row)) }
    }
}
