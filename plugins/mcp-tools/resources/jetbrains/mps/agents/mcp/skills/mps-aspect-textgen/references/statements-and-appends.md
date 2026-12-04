# TextGen Statements and `append` Parts

Inside a textgen `body` (`StatementList`) you use these concepts. All are under `jetbrains.mps.lang.textGen.structure` unless noted.

## `AppendOperation` and its parts

The canonical output primitive. One `AppendOperation` statement owns an ordered `part` children list. Each part is one of:

| Part concept | Surface syntax | Meaning |
|---|---|---|
| `ConstantStringAppendPart` (property `value`) | `{literal text}` | Emit literal text verbatim |
| `NodeAppendPart` (child `value`) | `${expression}` | A node expression dispatches to that node's rule; a string expression is emitted as is (turn other values into a string first, e.g. `"" + node.count`) |
| `CollectionAppendPart` (child `list`, properties `withSeparator`, `separator`) | `$list{expr}` or `$list{expr with <sep>}` | Iterate a list of nodes, dispatch to each one's own textgen rule, optionally joined by a separator |
| `NewLineAppendPart` | `\n` | Emit a newline |
| `OperationCall` (reference `function`, children `parameter`) | `op name args` (the operation's name split into words, e.g. `type name node.base`) | Run a base-component operation, which appends its own text here (see `references/dispatch-and-base-component.md`) |
| `IndentPart` | `indent` | Emit the current indentation (like `indent buffer`) |

`ConstantStringAppendPart` and `NodeAppendPart` also carry the `withIndent` flag: the current indentation is emitted before the part, exactly as `indent buffer` would. The flag is visible only in the Inspector, JSON and AGENTIC VIEW, not in the editor or PLAIN TEXT.

An `AppendOperation` with its `textArea` reference set (`append to AREA { … }`) writes all of its parts to that layout area, then switches back (see `references/layout-and-context-objects.md`).

Multiple parts chain in a single `append` statement:

```
append {<} ${XmlCharEscape.escapeIdentifier(node.tagName)} ;     // two parts: literal + expression
append {&} ${node.entityName} {;} ;                               // three parts
```

For list dispatch:

```
append $list{node.content} ;                                      // children serialise via their own textgen
append $list{node.attributes} ;                                   // separator omitted
```

`$list{}` dispatches on each element's concept: the element's own rule, or else the rule of its nearest superconcept that has one. When no rule exists on the whole chain, the text `<!TextGen not found for '<concept>'!>` is written and the make reports "No textgen for <concept>".

For the `with <sep>` variant, set the two properties on the `CollectionAppendPart`: `withSeparator` `true` and `separator` the text (for example `" "` or `", "`). The separator goes only between elements.

A `\n` emission is simply `{ "concept": "jetbrains.mps.lang.textGen.structure.NewLineAppendPart" }` placed as a `part` child — no properties, no children.

## Layout / indentation statements

| Concept | Surface | Effect on indentation buffer | Effect on output |
|---|---|---|---|
| `IndentBufferOperation` | `indent buffer ;` | reads | emits the current depth's whitespace into the current text area |
| `WithIndentOperation` (child `list`) | `with indent { ... }` | `depth++` for the scope of `list`, then `depth--` | none by itself |
| `IncreaseDepthOperation` | `increase depth ;` | `depth++` unconditionally | none |
| `DecreaseDepthOperation` | `decrease depth ;` | `depth--` unconditionally | none |
| a part with `withIndent = true` (Inspector only) | not shown in the editor | reads, unchanged | emits the current depth's whitespace before the part (same as `indent buffer`) |

The depth is that of the **current text area** (each layout area has its own, starting at 0).

See `references/indentation-model.md` for the full mental model and worked examples.

## Binary output: `write`

`BinaryWriteOperation` (`jetbrains.mps.lang.textGen.structure.BinaryWriteOperation`, alias `write`) accepts a `byte[]` expression and produces a binary file. **Cannot be mixed** with text `append`s in the same textgen: a single `ConceptTextGenDeclaration` emits either text or bytes. An intention toggles a rule between text and binary modes.

```
write ${node.generateImageBytes()} ;
```

## Reporting generation errors: `found error`

`FoundErrorOperation` (alias `found error`) aborts generation of the current file with an error message. Its single optional child is the `Expression` producing the message:

```
if (node.name.isEmpty) { found error "class has no name" ; }
```

## Control flow

Textgen bodies are ordinary `StatementList`s, so all BaseLanguage statements are available: `IfStatement`, `LocalVariableDeclarationStatement`, `ReturnStatement`, loops, casts, method calls. The `return` statement exits the body early (common when deciding whether to close an element inline vs. across multiple lines).

## Accessors available in the body

Textgen bodies can freely call into smodel and behavior:

- `node` — the implicit `NodeParameter` (the node being serialised)
- `node.<property>` — `SPropertyAccess`
- `node.<childRole>` — `SLinkAccess` (single) or `SLinkListAccess` (list); usable as the `value` of a `NodeAppendPart` or the `list` of a `CollectionAppendPart`
- `node.prev-sibling` / `node.next-sibling` — `Node_GetPrevSiblingOperation` etc.; essential for context-dependent formatting
- `node.isInstanceOf(Concept)` + cast `left:Concept.method()` — dispatch on structural position
- `node.behaviorMethod()` — `Node_ConceptMethodCall`; invoke the concept's behavior
