# Dispatch and Base Text Gen Component

## Which rule prints a sub-concept

There are two lookups, and they behave differently.

**Appended nodes inherit along the superconcept chain.** When a body appends a node (`${node.child}`, `$list{node.items}`), MPS takes the rule of the node's concept. When that concept has no `ConceptTextGenDeclaration`, it takes the rule of the nearest superconcept that has one, following `extends` up to, but not including, `BaseConcept`. Implemented interfaces are not searched. When no rule is found on the whole chain, the output gets `<!TextGen not found for '<concept>'!>` and the make reports "No textgen for <concept>"; only attributes without a rule are skipped silently. Source: `TextGenRegistry.getTextGenDescriptor` walks `ImmediateParentConceptIterator`. BaseLanguage relies on it: `BaseAssignmentExpression` has a rule, and none of the concrete assignment operators has one of its own.

- A sub-concept that prints exactly like its parent needs **no** declaration.
- A declaration with an **empty** `textGenBlock` (a block whose body has no statements) is a rule that prints nothing. It *hides* the inherited rule, so the sub-concept's output disappears.
- On a non-rootable concept, a declaration with **no** `textGenBlock` at all is an error ("Missing text generator code block", `check_MissingTextGenBlock`).
- To print the parent's text plus something extra, put the shared part in a base-component operation and call it from both rules (see below).

**Files are made per exact root concept.** Each model root whose concept has its own declaration becomes one output file. The generated `breakdownToUnits` compares `root.getConcept()` with equality, so a rootable sub-concept with no declaration produces **no file**, even when its superconcept has one. Give the rootable sub-concept its own declaration with `extension` (and `filename`/`encoding` as needed). That declaration may **omit** `textGenBlock`, which is allowed only for rootable concepts (MPS-22220), and the file body then comes from the superconcept's rule.

## Base text gen component (`LanguageTextGenDeclaration`)

One `LanguageTextGenDeclaration` root per textgen model. Holds language-level, reusable textgen state:

- `UnitContextDeclaration`s (role `contextObjects`): context-object types (see `references/layout-and-context-objects.md`).
- `OperationDeclaration`s (role `operation`) are **public**. An operation is visible from every text gen root of the model and of imported models (scope: `rootsIncludingImported`). It is called with an `OperationCall`, which is an **append part**, not an expression. The editor shows the call by the operation's `operationName`, the `name` split at camelCase into lower-case words, followed by the arguments, with no component prefix and no parentheses. An operation `typeName` called with `node.base` reads `append {extends } type name node.base {;} ;`. `operationName` is computed: set only `name`. An operation writes text into the current area, or into another area with `append to AREA`, and returns nothing; its `returnType` is `void`. BaseLanguage's `visibilityWithIndent` (shown as `visibility with indent`), `fileHeader` and `annotations` are operations.
- `UtilityMethodDeclaration`s (role `function`, editor alias "new private function") are **private**. A `UtilityMethodCall` resolves only inside the same `LanguageTextGenDeclaration` and the components it `extends`; from a per-concept rule it is "out of search scope". A utility function can return a value and can also `append`. Use one for logic that operations share, such as BaseLanguage's `getClassName` and `appendImport`, which read the `ctx` context object.

Its name is conventionally `<LanguageName>TextGen`. In baseLanguage the root is `BaseLanguageTextGen`, and its `UnitContextDeclaration` `ctx` is what `ClassConcept_TextGen` attaches with `context objects : BaseLanguageTextGen.ctx : ClassifierUnitContext`.

A language that extends another can reuse the parent's base component by declaring its own `LanguageTextGenDeclaration` whose `baseTextGen` reference (`extends` in the editor) points at the parent's. Then the parent's utility functions resolve inside the child component as well. Operations are public anyway. Context objects do not follow `extends`: a `UnitContextReference` sees only the `contextObjects` of its own component, so an extending component reaches the parent's context object through the parent's functions or operations.

Operations return `void`, so a per-concept rule cannot read a value from the base component; it can only let an operation append text.

## Skeleton

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.LanguageTextGenDeclaration",
  "properties": [{ "name": "name", "value": "MyLanguageTextGen" }],
  "children": [
    { "role": "contextObjects", "nodes": [
      { "concept": "jetbrains.mps.lang.textGen.structure.UnitContextDeclaration",
        "properties": [{ "name": "name", "value": "MyUnitContext" }]
      }
    ]}
  ]
}
```

The child roles are `contextObjects` (`UnitContextDeclaration`, 0..n), `operation` (`OperationDeclaration`, 0..n) and `function` (`UtilityMethodDeclaration`, 0..n); the `extends` link to a parent component is the `baseTextGen` reference. Confirm with `mps_mcp_get_concept_details jetbrains.mps.lang.textGen.structure.LanguageTextGenDeclaration` (`detail="shape"`) if in doubt.

## Utility classes in the textGen model

The textGen model is a regular MPS model, so you can place BaseLanguage `ClassConcept` roots next to your `ConceptTextGenDeclaration`s and call their static methods from append parts. This is the standard place for **escaping**, **formatting**, and other pure string helpers.

Example: `jetbrains.mps.core.xml.textGen.XmlCharEscape` — a `ClassConcept` with static methods `escapeIdentifier`, `escapeAttributeValue`, `escapeText`, each backed by a lookup map of characters → entity references. Used verbatim throughout the xml textgen:

```
append {<} ${XmlCharEscape.escapeIdentifier(node.tagName)} ;
append ${XmlCharEscape.escapeText(node.value)} ;
append ${XmlCharEscape.escapeAttributeValue(node.text)} ;
```

`StaticMethodCall` inside a `NodeAppendPart.value` is the idiom — the helper is resolved like any other BaseLanguage class. Remember to add `jetbrains.mps.baseLanguage` (and `collections` if you use maps/lists) to the textGen model's **used languages**.
