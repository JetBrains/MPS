# Indentation Model

Counter-intuitive principle from the MPS docs: **`with indent` (and `increase/decrease depth`) does not produce any whitespace by itself.** These operations only move a depth counter, the *indentation buffer*. Nothing is written until `indent buffer`, the `indent` part or a part's `withIndent` flag emits the whitespace for the current depth.

**The counter belongs to a text area, not to the file.** Each area of the file's layout keeps its own depth, starting at 0 (`TextAreaImpl.myDepth`). Every depth statement and every `indent buffer` acts on the area that is current when it runs (`ctx.getBuffer().area()`). Without a layout the file has one area, so "per file" and "per area" coincide. The official page's "preserved for each root concept" describes that one-area case.

## Mental model

```
each text area: depth := 0
┌───────────────────────────────────────────┐
│ increase depth / with indent {...}        │  → current area's depth++ (no output)
│ decrease depth                            │  → current area's depth-- (no output)
│ indent buffer                             │  → emit "  " × depth into the current area (2 spaces/level, fixed)
│ `indent` part / withIndent flag on a part  │  → same as `indent buffer` right before that part; depth unchanged
│ append \n                                 │  → emit newline (does NOT auto-indent)
└───────────────────────────────────────────┘
```

## Depth and text areas

`append to AREA { parts }` (an `AppendOperation` whose `textArea` is set) makes `AREA` current only while **its own parts** are evaluated, then switches back. Consequences:

- `with indent { append to AREA { … } }` raises the depth of the area you were in, **not** of `AREA`. Text written to `AREA` stays at `AREA`'s own depth.
- Text written to another area does not inherit the depth of the rule that writes it. It starts at that area's own depth, usually 0, however deeply nested the writing rule is.
- To indent lines inside `AREA`, change the depth while `AREA` is current: in the rule of a node appended as one of `AREA`'s parts, or in an operation called as one of its parts. Either runs on the same buffer, so its `with indent` and `indent buffer` act on `AREA`.

## Rules of thumb

1. **Always pair `append \n` with `indent buffer` on the next line that should be indented.** MPS won't auto-indent after a newline; it's your responsibility to ask for it.
2. **Prefer `with indent { ... }` over `increase depth` / `decrease depth`.** The block form cannot leak depth on an early `return` or exception and matches how readers think about scope.
3. **Use `increase depth` / `decrease depth` when the scope is not a block.** The baseLanguage `BlockStatement_TextGen` does this because the opening `{` and closing `}` are emitted in the same body, but the nested statements dispatch to a separate rule whose `\n / indent buffer` must see `depth+1`.
4. **The `withIndent` flag on a part is `indent buffer` folded into the `append`.** It prepends the current depth's whitespace to that part and changes no depth (generated code: `tgs.indent()` before the part). An `indent buffer ;` statement in front of the `append` prints the same thing. The flag does **not** print the part one level deeper; for that, use `with indent { … }`. The flag is shown only in the Inspector, not in the editor and not in PLAIN TEXT: read it from JSON or AGENTIC VIEW (`withIndent=true`), and set it by JSON or with the `SetWithIndent` intention.
5. **Collections already dispatch per element; wrap them in `with indent { ... }` to indent every element.** `$list{node.statements}` does *not* indent on its own.

## Canonical "start a new line at the current depth" pattern

```
append \n ;
indent buffer ;
append {<} ${node.tagName} ... ;
```

## Worked example — `with indent { ... }` from `IfStatement_TextGen`

```
append \n ;
indent buffer ;
append {if (} ${node.condition} {) {} ;
with indent { append ${node.ifTrue} ; }
append \n {}} ...
```

`WithIndentOperation` holds a single `list` child of type `StatementList`. See `references/json-blueprints.md` for the full AST.

## Worked example — `increase depth` / `decrease depth` from `BlockStatement_TextGen`

```
if (node.parent.isInstanceOf(IfStatement)) { append { {} ; }
else                                       { append \n {{} ; }
increase depth ;
if (node.statements.isNotNull)             { append ${node.statements} ; }
decrease depth ;
append \n {}} ;
```

The opening `{` and closing `}` are emitted in the same body, but the nested statements dispatch to a separate rule that emits its own `\n / indent buffer` — those must see `depth+1`.

## Worked example — an operation that indents, from `ClassConcept_TextGen`

```
append visibility with indent node.visibility ;
```

This is **not** a flag and not a `WithIndentOperation`. It is an `OperationCall` part calling the base-component operation `visibilityWithIndent`, which the editor shows by its name split into words. The operation's body is `indent buffer ;` followed by the visibility text (`tgs.indent(); visibility(v)`). So it writes the current indentation and then the text, at the depth that is already current, with no extra level.

## The `withIndent` flag

`withIndent` is a boolean property on `NodeAppendPart` and on `ConstantStringAppendPart`. With it set, the part is preceded by the current indentation, which has the same effect as the operation above, written without an operation. The flag is invisible in the editor and in PLAIN TEXT (rule 4). `CollectionAppendPart` has `withSeparator` / `separator` instead, for `$list{...}` with separator text.
