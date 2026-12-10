### Cross-model filtered scope with `rootsIncludingImported` (Kaja `Require`)

Use when a reference should point to **root nodes in the current model and all imported models**, but must exclude entries that are already in use elsewhere (deduplication). `contextNode.model` retrieves the containing model; `model.rootsIncludingImported(Concept)` returns all root nodes of that concept from the current model plus every transitively imported model.

**Verbatim example from Kaja `Require_Constraints`, link `library`** — offer every visible `Library` root, but exclude those already referenced by other `Require` nodes in the same `Script`:

```
final sequence<node<Library>> libraries =
    contextNode.model.rootsIncludingImported(Library).where({library =>
        contextNode.ancestor<concept = Script, +>.descendants<concept = Require>
            .where({it => it != contextNode; })
            .select({it => it.library; })
            .all({it => it != library; });
    });
ListScope.forNamedElements(libraries);
```

Key constructs:
- `contextNode.model` — `DotExpression` with operation `Node_GetModelOperation` (`jetbrains.mps.lang.smodel.structure.Node_GetModelOperation`). Returns the `SModel` of the node.
- `model.rootsIncludingImported(Library)` — operation `Model_RootsIncludingImportedOperation` (`jetbrains.mps.lang.smodel.structure.Model_RootsIncludingImportedOperation`); child `conceptArgument` → `RefConcept_Reference` pointing to the concept whose roots you want.
- The `where` predicate at the outer level filters the full library list to only those not already claimed by a sibling `Require` (excluding `contextNode` itself so the current node's own slot stays open).
- `ListScope.forNamedElements(sequence<>)` — wraps the filtered sequence without an anonymous subclass; every element must implement `INamedConcept`. A `StaticMethodCall` with `classConcept` → `r:314576fc-3aee-4386-a0a5-a38348ac317d(jetbrains.mps.scope)/5455284157994035575` (`ListScope`) and `baseMethodDeclaration` → `r:314576fc-3aee-4386-a0a5-a38348ac317d(jetbrains.mps.scope)/5455284157994035599` (`forNamedElements`). The model `jetbrains.mps.scope` is a library model: use these refs rather than looking it up with `mps_mcp_get_project_structure`.

### Variant: exclude the referrer itself (no self-reference)

Use when a root must not reference itself, e.g. "a `Recipe` cannot list itself in `seeAlso`". Offer every visible root of the concept except the one that contains the reference:

```
ListScope.forNamedElements(
    contextNode.model.rootsIncludingImported(Recipe).where({it => it :ne: contextNode.ancestor<concept = Recipe, +>; }));
```

- `ancestor<concept = Recipe, +>` (`+` = include `contextNode` itself) finds the enclosing `Recipe` whether `contextNode` is the reference node or its parent.
- `:ne:` is the null-safe `NPENotEqualsExpression` (node equality in the `mps-model-manipulation` skill).
- Use `model.roots(Recipe)` (`Model_RootsOperation`) instead when imported models must not be offered.
- This is a scope, i.e. a constraint. When the task asks for a constraint, a typesystem checking rule that reports the self-reference does not satisfy it.
