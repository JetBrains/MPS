## ReferentSetHandler: side effects on reference assignment

`ConstraintFunction_ReferentSetHandler` fires when a reference is set through `SNodeAccessUtil.setReferenceTarget`: the user picking a new referent (completion, drag-and-drop), smodel code such as `ref.perk = target` (`SLinkOperations.setTarget`), or an MCP write called with `runConstraintHandlers=true`. By default (`runConstraintHandlers=false`), the MCP write tools (`mps_mcp_update_node` `SET REFERENCE` and blueprint `references`) store the target directly and do **not** fire it, so a field the handler would copy stays as it was. Either pass `runConstraintHandlers=true`, set that field explicitly in the same write, or test the handler from smodel (a test method or a Console command on free nodes). Unlike the scope (which filters what is *available*), the set handler reacts to the new target with **side effects** — copying properties from the new referent to the referrer, or triggering auto-rename.

**Order.** `SNodeAccessUtilImpl.setReferenceTargetImpl` first asks the reference descriptor's `validate`, then sets the reference, and only then runs the handler (`onReferenceSet`). So the reference already points at `newReferentNode` while the body runs, and the handler cannot block or undo the set; a `validate` that answers false skips both the set and the handler. Under `runConstraintHandlers=true`, MCP reference writes keep this order and call `validate` once. They honor a false `validate` the same way (keeping the previous target or leaving a new node's link unset, and skipping `onReferenceSet`) and surface the rejection in `warnings` — pass `runConstraintHandlers=false` to bypass it and store the target directly. A target that does not resolve is stored without calling `onReferenceSet`, so the handler is never told `newReferentNode = null` for a link that is not cleared; a `null` there always means the link was cleared. A handler that sets its own link again gets a plain write, as in the editor.

The set handler is the `referentSetHandler` child of `NodeReferentConstraint` (alongside `searchScopeFactory`).

**Parameters inside the body** (`ConstraintFunction_ReferentSetHandler.body → StatementList`):

| Name | Concept FQN | What it is |
|---|---|---|
| `referenceNode` | `jetbrains.mps.lang.constraints.structure.ConstraintFunctionParameter_referenceNode` (stable c-ref: `c:3f4bc5f5-c6c1-4a28-8b10-c83066ffa4a1/1163200647017`) | The node that holds the reference (the referrer) |
| `oldReferentNode` | `jetbrains.mps.lang.constraints.structure.ConstraintFunctionParameter_oldReferentNode` (c-ref `c:3f4bc5f5-c6c1-4a28-8b10-c83066ffa4a1/1163202694127`) | The previously set target, `null` on the first set — allows diffing old vs new to decide what side effects to apply |
| `newReferentNode` | `jetbrains.mps.lang.constraints.structure.ConstraintFunctionParameter_newReferentNode` (stable c-ref: `c:3f4bc5f5-c6c1-4a28-8b10-c83066ffa4a1/1163202640154`) | The node the user just picked as the new target |

The handler body returns `void`; the trailing statement need not be an expression.

**Common patterns**:

1. **Auto-rename referrer on pick** — copies the target's name into the referrer's own name property on assignment:

   ```
   referenceNode.name = newReferentNode:TargetConcept.name;
   ```

2. **Copy multiple properties** — used when the referrer caches several fields from the target (e.g. parameter count, kind flags):

   ```
   referenceNode.paramCount = newReferentNode:Routine.paramCount;
   referenceNode.isVoid = newReferentNode:Routine.isVoid;
   ```

`NodeReferentConstraint` also has an optional `keepsReference` child, `ConstraintFunction_RefSetHandlerKeepsReference` (alias `keeps reference`, "whether reference set handler keeps original reference"). Without it the editor shows `keeps original reference <true>` and the reference is set (live-checked). What a function there changes was not live-checked; do not use it to reject a pick without testing it. There is no `keeps original reference;` statement concept.

**Minimal blueprint** (the `referentSetHandler` child of `NodeReferentConstraint`):

```json
{
  "concept": "jetbrains.mps.lang.constraints.structure.ConstraintFunction_ReferentSetHandler",
  "children": [
    { "role": "body", "nodes": [
      { "concept": "jetbrains.mps.baseLanguage.structure.StatementList" }
    ]}
  ]
}
```

Add as the `referentSetHandler` child of the enclosing `NodeReferentConstraint`.

**Typed access in the body.** `oldReferentNode` and `newReferentNode` are `node<>`-typed, so a property read needs a cast: `newReferentNode:Perk.name` is an `SNodeTypeCastExpression` whose `conceptArgument` child is a `RefConcept_Reference` (not a `concept` reference, which is a deprecated link), followed by an `SPropertyAccess`. `referenceNode` is typed by the constrained concept, so `referenceNode.caption` needs no cast.

**Live-checked shape** (caption follows the target unless the user changed it):

```
referent set handler (referenceNode, oldReferentNode, newReferentNode)->void {
  if (newReferentNode != null && (referenceNode.caption.isEmpty || oldReferentNode != null && referenceNode.caption.equals(oldReferentNode:Perk.name))) {
    referenceNode.caption = newReferentNode:Perk.name;
  }
}
```

Here `referenceNode.perk` is already `newReferentNode` inside the body (the reference is set first), and `ref.perk == target` holds afterwards.
