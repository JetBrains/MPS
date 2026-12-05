# Intention Common Failures

| Symptom | Cause | Fix |
|---|---|---|
| Intention not offered | `forConcept` wrong, `isApplicable` returns false, or language not rebuilt | Check concept, print the `isApplicable` return, rebuild |
| Offered on parent but not inside a child | `isAvailableInChildNodes` is false | Set to true |
| Offered on the node and on some descendants but not on deeper ones | The `childFilterFunction` judges the caret's node at any depth, not the child of `node` on the way down; a filter comparing `childNode.parent` with `node` admits direct children only | Test the caret's ancestors instead, or drop the filter; see `references/surround-and-child-filter.md` |
| A surround-with intention is not in the Alt+Enter popup, or not in Ctrl+Alt+T | Surround-with intentions are only in **Surround with...** (Ctrl+Alt+T), and only for the first selected node itself (no ancestors) | Select the node to wrap (not a part of it) and use Ctrl+Alt+T; make `forConcept` match that node; in a test, `invoke surround with intention` on that selection |
| Editor test fails with `Expected one, found 0 intentions matching id: …` | Not offered at the `before` caret's node (or `parameter` matches no row). The search starts at the `before` caret's node, but a child filter judges the editor's current selection: if `code` moved the caret, the filter sees the new node | Check where the caret is and the filter, `isApplicable` and `forConcept`; for a parameterized intention, pass the test copy's value (`node<label>`) |
| Editor test fails with `Expected one, found <n> intentions matching id: …` (n ≥ 2) | `invoke intention` without a `parameter` on a parameterized intention with several rows | Add the `parameter` child |
| Warning `Naming policies … violated` on the description string | The literal is checked against the declaration's `capitalizationStyle` (default `TitleCase`) | Write Title Case, or set `capitalizationStyle` to `SentenceCase` (or `None`) on the declaration |
| Execute edits don't persist | Ran off-EDT or outside a write action | Let MPS wrap the body; don't spawn threads inside `execute` |
| Duplicate entries in popup | Two intentions with same description and overlapping applicability | Differentiate `description` or restrict `isApplicable` |
| Parameterized intention shows empty list | `queryFunction` returns empty, or `isApplicableFunction` filters out every `parameter` | Verify the query, and check any `parameter`-based conditions in `isApplicable` |
| Caret ends up in the wrong spot after execute | No `SelectInEditorOperation` at the end of the body | Call `created.select[in: editorContext, cell: LAST, selectionStart: -1]` as the final statement |
| `n as C` throws NPE | Used Java cast `(C) n` instead of MPS `asCast` | Use `n as C` (compiles to `SNodeTypeCastExpression` with `asCast = true`) |
| `add new initialized(...)` does not resolve | The intentions model is missing `jetbrains.mps.lang.actions` in its used languages | Run `mps_mcp_model_used_language(modelReference=<intentions-model>, usedLanguage="jetbrains.mps.lang.actions", kind="language")` |
| `:eq:` raises a typesystem error against `==` | Operands may be null; `==` is not null-safe | Use `:eq:` (`NPEEqualsExpression`) instead |
| `seq.isEmpty` resolves to the wrong concept | Two `IsEmptyOperation` concepts exist — collections (for sequences/roles) and baseLanguage (for strings) | Add the collections language, and verify the resolved operation; see "`isEmpty` / `isNotEmpty` ambiguity" in `references/collections-catalog/sequence-operations.md` in the `mps-collections-and-closures` skill root after loading that companion skill from the same origin |
