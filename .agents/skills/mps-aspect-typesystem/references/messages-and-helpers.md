# Messages, `messageTarget`, and Shared Helpers

## Node feature to highlight (`messageTarget`)

By default, the error/warning marker decorates the whole node passed via `nodeToReport`. To mark just one **property**, **reference** or **child** cell of that node, add a `messageTarget` child (`0..1`) to the `error` / `warning` / `info` statement, **in addition to** `nodeToReport`; the problem stays on that node and keeps its quick fixes. The concepts (all in `jetbrains.mps.lang.typesystem.structure`, under the abstract `MessageTarget`):

| concept | reference / child | highlights |
|---|---|---|
| `PropertyMessageTarget` | reference `propertyDeclaration` → a `PropertyDeclaration` | one property cell |
| `ReferenceMessageTarget` | reference `linkDeclaration` → a `LinkDeclaration` | a reference cell **or a child role**: it takes containment links too; there is no separate child target |
| `PropertyNameTarget` | child `propertySpec` (an expression naming the property; not verified here) | a property chosen at run time |
| `ReferenceRoleTarget` | child `referenceRole` (an expression naming the link; not verified here) | a link chosen at run time |

The declaration a target names is the feature's `sourceNode` from `mps_mcp_get_concept_details`; an inherited feature (such as `name` from `INamedConcept`) points into the model of the concept that declares it. To highlight the `param` reference of an argument:

```json
{ "role": "messageTarget", "nodes": [{
  "concept": "jetbrains.mps.lang.typesystem.structure.ReferenceMessageTarget",
  "references": [{ "role": "linkDeclaration", "target": "<sourceNode of Arg.param>" }] }] }
```

Verify with `mps_mcp_check_root_node_problems` on the root or node (the default node list, not `perRoot`): a targeted problem is listed under that node's `properties[…].problems`, `references[…].problems` or `children[…].problems` instead of its own `problems`. `perRoot` rows give only the node.

## Rendering a type in a message

A type is a node, and `"text " + type` calls `SNode.toString()`: the node's `name` if it has one, else `(instance of NumberType)`. Render it with the `getPresentation()` behavior method instead:

```
error "argument " + arg.param.name + " needs " + arg.param.type.getPresentation() + ", got " + at.getPresentation() -> arg.value;
```

`getPresentation()` is a `Node_ConceptMethodCall` (`jetbrains.mps.lang.behavior`) whose `baseMethodDeclaration` is `BaseConcept.getPresentation`, `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640`, also for a concept that overrides it. By default a node without a name answers its concept alias (`Number`), else the concept name, so a type concept with arguments (`Map<Text, Number>`) prints only `Map` unless the language overrides `getPresentation` on it (`mps-aspect-behavior`); an `INamedConcept` answers its name. An operator's symbol in a message is `op.concept.conceptAlias` (`Node_GetSConceptOperation`, then `ConceptAliasOperation`). Read the rendered text with `mps_mcp_check_root_node_problems` on a sandbox node before you write it into a test or a prompt.

## Shared BaseLanguage helpers in the typesystem model

Reusable helper code (utility classes, shared algorithms called from rules *and* quick-fixes) can live as a plain BaseLanguage `ClassConcept` **root node** directly in the typesystem model. No separate utility module is required, and generation picks it up alongside the rules.

ChemMastery's `ElementSummary` is an instance of this pattern: a class held in `jetbrains.mps.samples.ChemMastery.typesystem` that counts element occurrences across compounds and is called from checking rules that validate chemical equations. Its body uses BaseLanguage collections (`map<string, int>`, `hashmap<…>`, `sequence<node<Compound>>`), smodel closures (`.ofConcept<T>.forEach({…})`, `.where({…})`), and `node<…>` types — all of which are available in typesystem bodies as well.

A rule calls a static method as a `jetbrains.mps.baseLanguage.structure.StaticMethodCall` (`classConcept` → the class, `baseMethodDeclaration` → the method; both resolve by name when the class is inserted in the same batch, or take the roots' `r:` references). A helper method may use the typesystem's own expressions — `isSubtype(a :< b)`, `coerce(t :< C)` (`references/join-coerce-strong.md`) — when a rule calls it: they run in that rule's type-checking context. Pass it concrete types (a `when concrete` variable), not `typeof(...)`.

Guidelines:
- Keep these classes **small and rule-facing** — they are read together with the rules.
- Prefer `public static` methods on a single helper class when the state is trivial; use instance state only when the helper models a computation (as `ElementSummary` does).
- When two rules need the same decision (what a type is viewed as, which types an operand accepts), put it in one method that both call, rather than a copy in each rule.
- Call them from a rule/quick-fix body exactly as you would any BaseLanguage class. No special import is needed beyond the model already depending on BaseLanguage + smodel.

If helpers grow large or are reused by other languages, promote them to a separate solution/runtime module.
