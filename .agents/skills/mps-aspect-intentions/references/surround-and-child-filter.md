# Surround-With Intentions and Child Filters

Two patterns that work with multi-selection or deep-descendant cursor positions.

## `SurroundWithIntentionDeclaration` — wrap a selection

`SurroundWithIntentionDeclaration` is offered by the editor's **Surround with...** action (Ctrl+Alt+T), never by Alt+Enter: the Alt+Enter popup and `mps_mcp_list_node_intentions` leave surround-with intentions out, and the Surround with... popup shows nothing else. The popup asks about the **first selected node only**, not its ancestors (`isAvailableInChildNodes` has no effect here), so `forConcept` must match the node to wrap, and `node` is that node. A bare caret selects its cell's node (the caret in a name cell selects that one node); a whole node, or a range of siblings, is selected by extending the selection (the editor's Select Up / Select Next actions). `editorContext.getSelectedNodes()` returns all selected nodes.

An editor test's `invoke surround with intention` is looser: it also searches the first selected node's ancestors. A test can therefore pass where Ctrl+Alt+T offers nothing; select exactly the node to wrap in the test, and make `forConcept` match it. Wrapping one expression needs no loop: replace `node` with the wrapper, then put `node` into it (`node<W> w = node.replace with new(W); w.<role> = node;`).

### Verbatim example — `WrapInParens` (ChemMastery)

Body of `WrapInParens` (forConcept `ElementRef`):

```
List<SNode> selectedNodes = editorContext.getSelectedNodes();
node<Parens> parens = node.add prev-sibling(new node<Parens>());
foreach n in selectedNodes {
  if (n.isInstanceOf(CompoundComponent)) {
    parens.elements.add(n as CompoundComponent);
  }
}
parens.select[in: editorContext, cell: LAST, selectionStart: -1];
```

### Walk-through

1. `editorContext.getSelectedNodes()` — the multi-selection as a `List<SNode>`.
2. `node.add prev-sibling(new node<Parens>())` — insert a fresh `Parens` before the current node and capture a typed reference to it.
3. Iterate the selection, guard with `isInstanceOf`, move each into `parens.elements` with a null-safe cast. The old nodes detach from their previous parent automatically because `elements` is a containment role.
4. Place the caret at the end (`selectionStart: -1`) of the `LAST` editor cell of `parens` so the user can keep typing.

See `references/execute-idioms.md` for the `SelectInEditorOperation` JSON shape.

## `ChildFilterFunction` — narrow `isAvailableInChildNodes`

When `isAvailableInChildNodes = true`, the intention becomes eligible at every descendant of a `forConcept` ancestor. A `ChildFilterFunction` narrows that further: it returns `false` to hide the intention while the caret is on that descendant.

How the generated `isApplicable` uses it:

- `childNode` is the editor's **selected node** (the caret's node), however deep below `node` it is, not the child of `node` on the way down. A filter `childNode.parent :eq: node` therefore admits only direct children: on a grandchild the intention disappears.
- With the caret on `node` itself the filter is not called; `isApplicable` alone decides.
- The filter runs after `isApplicable`, so it only narrows. Each declaration is offered once, on the nearest matching node from the caret up.
- To hide the intention inside one child role, test the caret's ancestors, e.g. for a BaseLanguage `IfStatement`, `childNode.ancestor<concept = StatementList, +> == null` (`+` is `OperationParm_Inclusion`, so the caret's node itself counts) hides it everywhere inside the branches. To admit any depth, drop the filter.
- To prove where it is offered, use `is intention applicable` in an editor test with the caret on the descendant (the `mps-tests` skill), or `mps_mcp_list_node_intentions` on that descendant.

### Parameters (all implicit)

- `node` — `ConceptFunctionParameter_node` — the nearest enclosing `forConcept` ancestor (typed).
- `childNode` — `jetbrains.mps.lang.intentions.structure.ConceptFunctionParameter_childNode` — the descendant under the cursor.
- `editorContext` — `ConceptFunctionParameter_editorContext`.

### Verbatim example — `AddOnEntry` (StateChart)

`AddOnEntry` (forConcept `State`, available in child nodes) hides itself whenever the cursor is inside a *nested* State so only the innermost enclosing State's menu offers the action. Body:

```
childNode.ancestor<concept = State> :eq: node;
```

Pieces:

- `:eq:` is MPS's **null-safe equality** (concept `jetbrains.mps.baseLanguage.structure.NPEEqualsExpression`). Use it instead of `==` when either side can be `null` — here `childNode.ancestor<concept = State>` is nullable.
- `childNode.ancestor<concept = State>` walks up from the descendant to its nearest enclosing `State` (concept `Node_GetAncestorOperation` with an `OperationParm_Concept` parameter; see `references/dot-expression-basics.md` in the `mps-model-manipulation` skill root after loading that companion skill from the same origin).

The trailing boolean expression (no explicit `return`) is the filter's result.

### JSON shape — `ChildFilterFunction` body

The child filter sits in `IntentionDeclaration.childFilterFunction`:

```json
{
  "concept": "jetbrains.mps.lang.intentions.structure.ChildFilterFunction",
  "children": [
    { "role": "body", "nodes": [
      { "concept": "jetbrains.mps.baseLanguage.structure.StatementList",
        "children": [ { "role": "statement", "nodes": [
          { "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
            "children": [ { "role": "expression", "nodes": [
              { "concept": "jetbrains.mps.baseLanguage.structure.NPEEqualsExpression",
                "children": [
                  { "role": "leftExpression", "nodes": [
                    { "concept": "jetbrains.mps.lang.smodel.structure.Node_GetAncestorOperation",
                      "children": [ /* operand = childNode, parameter = OperationParm_Concept(State) */ ]
                    }
                  ]},
                  { "role": "rightExpression", "nodes": [
                    { "concept": "jetbrains.mps.lang.intentions.structure.ConceptFunctionParameter_node" }
                  ]}
                ]
              }
            ]}]
          }
        ]}]
      }
    ]}
  ]
}
```

### Companion `isApplicable` idiom

Also verbatim from `AddOnEntry`:

```
node.onEntry.operations.isEmpty;
```

Uses the **collections** `IsEmptyOperation` to make an additive intention stop offering itself once it has been applied.
