# Asserting a constraints violation

Open this file when a `NodesTestCase` must prove a constraints rule — a property validator, a constrained data type, `canBeChild`, `canBeParent`, `canBeAncestor`, or a `canBeRoot` (which `has error` cannot reach). The annotation basics are in `references/nodes-test-case.md`.

A failing property validator, constrained data type, `canBeChild`, `canBeParent` or `canBeAncestor` is an error report. Assert it with `has error`:

1. **Default: `NodeErrorCheckOperation` with no `errorRef`.** It passes when any error is reported on the annotated node. Annotate the node the checker reports on:
   - a property violation (validator or constrained data type) goes on the node that owns the property;
   - can-be-child goes on the child;
   - can-be-parent goes on **the parent**;
   - can-be-ancestor goes on **the descendant** that the ancestor refuses, not on the ancestor. The message names the descendant's direct parent, `Node '<parent>' cannot be ancestor of node '<descendant>'`, even when the refusing rule belongs to an ancestor further up. A `has error` on the ancestor fails with `does not have the expected 'error' message ''`.
   - can-be-root cannot be asserted with `has error`: the node of a `TestNode` is not a root (it sits under its `TestNode`), so `canBeRoot` is never checked on it. Prove a can-be-root rule with a root in a real model whose name or language the rule refuses; `mps_mcp_check_root_node_problems` on that model reports `The concept '<concept FQN>' cannot be root` on the root. Such a sample is an error on purpose: say so where it lives.
2. **Vacuity trap.** A write tool refuses a value that its validator or data type rejects: the call answers `ok:true` with a warning (`… was rejected by its constraint validator; left it unset` or `… is not a valid …`, with `kept the previous value …` where one was set) and the value is not written, so `has error` has nothing to find. Write the invalid value of a negative test node with `runConstraintHandlers: false` on the insert or `update_node` call that carries it, so it is stored as given. A setter or referent set handler on that call is skipped too, which is what a test snippet wants. "Any error" also matches an unrelated one, such as a missing obligatory child or an unresolved reference. Make the snippet otherwise valid, then run `mps_mcp_check_root_node_problems` on the test root before you run the test. The only error on the annotated node must be the intended one. The check still lists that error afterwards: `has error` does not hide the problems it expects, so a test model with negative test nodes is never "no problems found". It is right when every error sits on an annotated node.
3. **To be precise, add `expectedMessage`.** This is an `ExpectedMessageContainer` whose `text` property holds the exact message the check printed, e.g. `Property constraint violation for the property "servings"`. An empty `text` matches any message. If the language has a feedback aspect, the text the test run sees can differ from what the IDE check prints: confirm it with a test run, or leave `expectedMessage` out.
4. **Strict and rarely needed: `errorRef`.** Any `has error` with an `errorRef` passes only for an error reported by that rule, and `has constraints error` requires one. The `errorRef` is an `UnknownRuleReference`. Its `declaration` is the constraint **function** node (`propertyValidator`, `canBeChild`, …), not the `NodePropertyConstraint` or `ConceptConstraints` that holds it. Pointing at the container fails with `does not have the expected 'error' message ''`. The function's node id is the `SNodePointer` that the generated `source_gen/…/constraints/<Concept>_Constraints.java` passes to `setBreakingNode`, either directly or through a `…BreakingPoint` field. Use `errorRef` only to tell two rules on one node apart.

A `TestNode` snippet whose `Recipe` breaks a `servings` property validator. It has a valid step, so the validator's error is the only one. Insert it with `runConstraintHandlers: false`, or `servings` is refused and left unset:

```json
{
  "concept": "jetbrains.mps.lang.test.structure.TestNode",
  "children": [{ "role": "nodeToCheck", "nodes": [{
    "concept": "mcp.study.recipes.structure.Recipe",
    "properties": [{ "name": "name", "value": "ZeroServings" }, { "name": "servings", "value": "0" }],
    "children": [
      { "role": "steps", "nodes": [{ "concept": "mcp.study.recipes.structure.Step",
          "properties": [{ "name": "text", "value": "Mix" }, { "name": "minutes", "value": "5" }] }] },
      { "role": "smodelAttribute", "nodes": [{
          "concept": "jetbrains.mps.lang.test.structure.NodeOperationsContainer",
          "children": [{ "role": "nodeOperations", "nodes": [{
            "concept": "jetbrains.mps.lang.test.structure.NodeErrorCheckOperation",
            "children": [{ "role": "expectedMessage", "nodes": [{
              "concept": "jetbrains.mps.lang.test.structure.ExpectedMessageContainer",
              "properties": [{ "name": "text", "value": "Property constraint violation for the property \"servings\"" }] }] }]
          }] }] }] }
    ]
  }] }]
}
```

The strict variant adds an `errorRef` child to the same operation:

```json
{ "role": "errorRef", "nodes": [{
    "concept": "jetbrains.mps.lang.test.structure.UnknownRuleReference",
    "references": [{ "role": "declaration", "target": "<constraint-function-node-ref>" }] }] }
```
