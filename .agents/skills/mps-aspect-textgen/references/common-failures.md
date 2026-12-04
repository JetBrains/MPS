# TextGen Common Failures

| Symptom | Cause | Fix |
|---|---|---|
| Missing output for a concept | The parent rule didn't `append` this child, or the concept has a declaration with an empty block that hides its superconcept's rule | Append the child in the parent rule; delete the empty declaration |
| `<!TextGen not found for '<concept>'!>` in the file, and the make reports "No textgen for <concept>" | No rule on the concept or on any of its superconcepts (interfaces do not count) | Add a declaration for the concept or for a superconcept |
| Wrong file extension | `extension` function returns wrong value (or was left as a property literal) | Remember `extension` is a function body — it must `return` a string |
| Broken indentation | Mixed `indent buffer` without first emitting `\n`; or forgot `with indent` | Always pair `append \n ; indent buffer ;`; use `with indent { ... }` for nested depth |
| Stray newlines | Emitting `\n` unconditionally at concept boundaries | Gate on `prev-sibling` + behavior method (`hasNewLineAfter()`) like xml does |
| Unescaped special characters (`<`, `&`) in output | Emitting raw properties with `${node.prop}` | Route values through a utility class (`XmlCharEscape.escapeText(...)` pattern) |
| `null` or `undefined` in output | `${someRef.name}` where `someRef` is unresolved | Guard with `if (x.isNotNull) { ... }` |
| Compile errors about missing methods on `node` | Used a behavior method without adding the behavior model's language to the textGen model's used-languages | Add the behavior language, rebuild |
| Changes invisible | TextGen model not rebuilt | Rebuild the language module; regenerate consumer |
| A rootable sub-concept's root produces no file | Files are made per exact root concept; the superconcept's declaration does not cover it | Add a declaration for the sub-concept with `extension` (and `filename`); leave out `textGenBlock` to reuse the superconcept's body (allowed for rootable concepts only) |
| A nested sub-concept prints nothing although its superconcept's rule works | It has a declaration with an **empty** block, which hides the inherited rule | Delete that declaration: without one, the superconcept's rule prints the node |
| "Missing text generator code block" on a declaration | A non-rootable concept's declaration has no `textGenBlock` | Delete the declaration to inherit the superconcept's rule, or give it a block |
| A `UnitContextReference` "cannot be child of" a node, or its name is unresolved | The context object is used in a per-concept rule | Read it in an operation (or utility function) of the base component, and call the operation from the rule as an `OperationCall` part |
| `UtilityMethodCall` "out of search scope" from a per-concept rule | Utility functions are private to their base component | Make it an `OperationDeclaration` (public, appends instead of returning), or call it from one |
| Lines written to another area are not indented, or are indented by the body's depth | Depth is per text area; `with indent` around `append to AREA` raised the current area's depth | Change the depth while `AREA` is current: in the rule of a node appended as an `AREA` part, or in code called from such a part |
| MAKE answers `success:true` but `details` has `ERROR` "TextGen threw an exception for model …" / "Failed to generate text for <file>", and the file holds `Errors while generating text outcome (Failed), please check log file for exceptions` instead of its text | A rule threw during TextGen. A common cause: base-component code reads a context object that the root's declaration does not attach (no `InstancePerUnitContextObject`), so it is `null` | Add the `InstancePerUnitContextObject` to the file-generating root's `contextObjects`, rebuild the language, make the model again, and read `details` for `ERROR` entries every time |
| The file lacks a final newline | MPS adds nothing at the end of a text unit | Append `\n` after the last line |
| Language make warns "references across templates for different roots are not allowed … contextObjectInstance_<name>" | Generator noise that the make may print for a `UnitContextDeclaration` | Harmless; the make succeeds and the context object works. Ignore it |
| Indented code comes out flush-left | Forgot `indent buffer` after `\n`, or depth counter still at 0 | Pair every `append \n ;` that starts an indented line with `indent buffer ;`; wrap the containing region in `with indent { ... }` |
| A part with the `withIndent` flag is not one level deeper | The flag only emits the current indentation (like `indent buffer`) and changes no depth | Wrap the statement in `with indent { ... }` |
| Depth leaks across an early return | `increase depth` without a matching `decrease depth` on the early-exit path | Prefer `with indent { ... }` over paired `increase/decrease depth` |
| `write` / `append` mixed in one rule | `BinaryWriteOperation` cannot co-exist with text appends | Keep text and binary rules in separate `ConceptTextGenDeclaration`s (toggle via intention) |
| Imports are emitted inline near the call site | Not using a named layout area | Declare an `IMPORTS` layout area and an imports context object; have the deep rule call a base-component operation that consults the context object and appends into the area |
| Attribute's textgen ignored | The attribute's concept has no `ConceptTextGenDeclaration` | Define one; remember textgen processes attributes in reverse-containment order and uses `${attributed node}` to recurse into the target |
