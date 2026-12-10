## Root layout

Root has:

```
Editor test case <Name>
description: ...
before:  <Test case with sample nodes>      // role 25YQCW (testNodeBefore)
result:  <Test case with expected nodes>    // role 25YQFr (testNodeResult)
code:    <statements that drive the editor> // role LjaKd (code)
```

The `before` and `result` are each a `TestNode` with one child, `nodeToCheck`, holding the node under edit (a Recipe, a BaseLanguage `BlockStatement`, …). To build one, insert the `TestNode` with a shallow `nodeToCheck` blueprint (for BaseLanguage, a `BlockStatement` with an empty `StatementList`), then fill it with `mps_mcp_parse_java_and_insert`; `result` is built the same way, since `COPY_NODE` cannot copy into a single-valued role. At runtime MPS clones `before` and `result` as sibling roots inside **one** temporary model, so model-wide scopes (`model.roots(...)`) see declarations from both trees during completion — give root-scoped fixture declarations distinct names or account for the `result` copy. Caret position is marked by an **`AnonymousCellAnnotation`** (`LIFWc`) on the node that owns the cell where the caret should sit. Only the first annotation in each section is used. `before` always needs one, even in a test that only inspects cells: without it the checker warns "The 'before' section must have an AnonymousCellAnnotation attached" (put it on a cell id the root's editor really has, see `references/editor-test-case/cell-ids.md`). The `result` section typically also carries one to verify *where the caret ended up* after the action.

**Test data that breaks a validator on purpose** (e.g. `servings` 0 to test a guard) needs `runConstraintHandlers: false` on the write that carries it, in `before` and in `result`. Without it the write answers `ok:true` with a "rejected by its constraint validator; left it unset" warning, the value is not stored, and the test runs on different data. The same opt-out, with the reasoning, is the vacuity trap in `references/constraint-violations.md`.

## `AnonymousCellAnnotation`: what is set and what is compared

| Property | `before` (sets up the editor) | `result` (checked after `code`) |
|---|---|---|
| annotated node | the node whose editor gets the selection | must be the node that **owns the selected cell after the action**, e.g. a child created by a substitution, not the parent it started on |
| `cellId` | the cell to select | compared with the selected cell's id |
| `isLastPosition` / `caretPosition` | puts the caret at the end of the text / at offset N | **ignored** |
| `selectionStart` / `selectionEnd` | applied **after** the caret, default 0. Selecting the cell keeps any selection with start ≠ end and drops an empty one (start = end, the default 0..0 included), so for a plain caret the caret decides where typing lands; typed text replaces a kept selection. Write it as `selectionStart` < `selectionEnd`: a reversed range is kept too and duplicates text | compared with the label's selection (label cells only) |
| `nodeRangeSelectionStart` / `End` | if set, pushes a node-range selection | for a range selection, compared with the range, and `cellId` and offsets are ignored; otherwise both must be empty |
| `isInInspector` | selects the node (or, when the main editor does not show it, its nearest ancestor that has a cell there) in the main editor, then the cell in the inspector; `editor component` is then the inspector component from the first statement on | asserts the selection is in the inspector (a Java `assert`, so only with `-ea`) |
| `useLabelSelection` | not read by the test runtime | not read |

**Rule: in `result`, a caret at offset N is three properties.** Set `isLastPosition: true` (or `caretPosition: N`) and `selectionStart: N` and `selectionEnd: N`. With only `isLastPosition`, the check compares the default 0 with the real offset (`CellReference.java:61`). N is the offset after the action. For a caret at the end of the text, that is the full label length, not the length of the typed text. After typing over a `before` selection, N is that selection's start plus the typed length: `X` typed over 2..5 of `Pancakes` gives `PaXkes` with the caret at 3. After typing, the selection collapses onto the caret, so start and end are equal. A caret at 0 is the only case where the defaults happen to be right.

**In `before`, the caret alone places it.** An empty selection, the 0..0 default included, is dropped when the cell is selected, so `type "X"` lands at the caret. Only a selection with start ≠ end is kept. Write it as `selectionStart` < `selectionEnd`: typing then replaces that range, wherever the caret is, and `invoke action Backspace` / `Delete` delete it, leaving the caret at its start. A reversed range (start > end) is kept as well, but it is not normalised and duplicates text: `type "X"` over 5..2 of `Pancakes` gives `PancaXncakes`, and Backspace gives `Pancancakes`. Writing all three properties in `before` as well is harmless. The AddCellAnnotation intention (used in the MPS editor) writes all three from the live caret, and blueprints should match it.

Example: cell `property_name` with text `Pancakes`, code `type "X"`.

```text
before annotation:  "properties": [{"name": "cellId", "value": "property_name"}, {"name": "isLastPosition", "value": "true"},
                                   {"name": "selectionStart", "value": "8"}, {"name": "selectionEnd", "value": "8"}]
result annotation (text is now PancakesX):
                    "properties": [{"name": "cellId", "value": "property_name"}, {"name": "isLastPosition", "value": "true"},
                                   {"name": "selectionStart", "value": "9"}, {"name": "selectionEnd", "value": "9"}]
```

**Incomplete trees are fine.** `EditorTestCase` suppresses cardinality, constraint and typesystem errors in `before`/`result`, so an expected tree with an empty mandatory child is valid (`mps_mcp_check_root_node_problems` honours this); no `SuppressErrorsAnnotation` is needed for empty children. Conversely, `result` must contain every child that a substitution or `new initialized` created, e.g. the abstract placeholder in a new node's required child: a node of the link's target concept (`Expr`, or the concrete concept its constraints name as `defaultConcreteConcept`), not a concrete one you pick such as a number literal (`references/node-factories-and-triggers.md` in the `mps-aspect-actions` skill root after loading that companion skill from the same origin). Unresolved references are not suppressed (they are structure errors), and the tree compare treats any two unresolved references as equal, so assert a reference's name (`getResolveInfo()`) in `code`. To expect one in `result`, give the `result` `TestNode` a `SuppressErrorsAnnotation` (role `smodelAttribute`) with `filter` = `FLAVOUR_CLASS="class jetbrains.mps.errors.item.UnresolvedReferenceReportItem";` (the form the IDE's "Suppress error" intention writes; such a filter also hides problems that carry no class flavour, typesystem errors among them, because `ReportItemPredicate` compares only the flavours an item has). Also add a `LogEvent` (`level` ERROR, empty `message`) to the test's `logEvents`: the editor and the tree compare log each unresolved reference as an ERROR, which otherwise fails the test. A `LogEvent` matches its `message` exactly (no pattern), and these messages contain node ids, so the message stays empty. It then matches every ERROR and also hides real exceptions in that test, so keep such a test to the one paste. `has error` is not evaluated in an `EditorTestCase`; the runtime deletes it with the other test annotations.

**Caret at a cell edge.** A caret cannot be placed before the text of a `punctuation-left` cell or after a `punctuation-right` one (e.g. position 1 of `(`): the test fails with `Position N is not allowed`. Backspace/Delete at a node's edge act outside the node: `references/action-maps.md` in the `mps-aspect-editor-menus-and-keymaps` skill root after loading that companion skill from the same origin.

For a non-label cell (e.g. a collection), only the node and `cellId` are compared. Failure messages are mapped to fixes in `references/common-failures.md`.
