# `NodesTestCase` utility methods and calling them from a test method

A utility method is a `jetbrains.mps.baseLanguage.classifiers.structure.DefaultClassifierMethodDeclaration` in the `NodesTestCase`'s `methods` role. It has `returnType`, `parameter`, `body` and an optional `visibility` (`PublicVisibility`). A test method (`SimpleNodeTest`) has **no `visibility` role**; a blueprint that gives it one is rejected with `Unknown child role 'visibility'`. Give it only `name`, `returnType` (`VoidType`) and `body`.

A test method calls a utility method as `this.brunch()`. The call is a `DotExpression` whose operand is a `ThisClassifierExpression` and whose operation is a `DefaultClassifierMethodCallOperation` with a `member` reference to the method declaration, plus `actualArgument` children for its arguments. `LocalMethodCall` and `LocalInstanceMethodCall` end up "out of search scope" there, and a BaseLanguage `ThisExpression` operand "cannot be child".

```json
{ "concept": "jetbrains.mps.baseLanguage.structure.DotExpression", "children": [
  { "role": "operand", "nodes": [
    { "concept": "jetbrains.mps.baseLanguage.classifiers.structure.ThisClassifierExpression" } ] },
  { "role": "operation", "nodes": [
    { "concept": "jetbrains.mps.baseLanguage.classifiers.structure.DefaultClassifierMethodCallOperation",
      "references": [ { "role": "member", "target": "<utility-method-noderef>" } ] } ] }
] }
```

A behavior method on the result chains onto it as another `DotExpression` with a `Node_ConceptMethodCall` (`this.brunch().shoppingList()`); `references/nodes-test-case.md` shows that call shape ("a test method that calls a behavior method").
