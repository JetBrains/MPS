# Heavy vs. Light Quotation

| Form | Concept | Alias | Best for |
|---|---|---|---|
| **Heavy quotation** | `jetbrains.mps.lang.quotation.structure.Quotation` | `<quotation>` | Any quoted node whose surface syntax you can type directly in the editor |
| **Light quotation (NodeBuilder)** | `jetbrains.mps.lang.quotation.structure.NodeBuilder` | `<light quotation>` | Avoiding bootstrapping cycles; concept names used as constructor arguments instead of embedded syntax |

## Why light quotation exists

Heavy quotation requires the quoted concept's language to be a **used language** of the host model. In two situations this is impossible or undesirable:

1. **Bootstrapping** — the quoted concept's language depends on the language you are currently authoring (or vice versa). Adding it as a used language would create a cycle. This matters for builds outside the IDE; in the IDE make it did not show (see below).
2. **Generators-of-generators** — code in a generator model that builds further generator templates. Embedded syntax becomes hard to read across three layers of meta.

In both cases `NodeBuilder` lets you reference concepts/links/properties by their declaration nodes (via `concept`/`link`/`property` reference slots), bypassing the used-language requirement.

## When To Pick Which

| Situation | Recommended form |
|---|---|
| Short, readable node literal in behavior / typesystem / intentions code | Heavy quotation |
| One or more children computed at runtime | Heavy quotation + child/list antiquotation |
| A property computed at runtime | Heavy quotation + property antiquotation |
| A reference target resolved at runtime | Heavy quotation + reference antiquotation |
| Bootstrapping (generating language infrastructure) or concept not importable | Light quotation (`NodeBuilder`) |
| More than 3 levels of nesting where embedded syntax is confusing | Light quotation (`NodeBuilder`) |

The quotation language ships one conversion intention, `ConvertToNodeBuilder` ("Convert to Light Quotation"), on a `Quotation`.

- It works headless: `mps_mcp_apply_intention` with id `jetbrains.mps.lang.quotation.intentions.ConvertToNodeBuilder_Intention` and the `Quotation` node itself as `nodeReference`.
- It converts all four antiquotation kinds. A child antiquotation followed by a list one becomes `# new arraylist<node<T>>{…}.concat(…)`.
- There is **no reverse conversion**: no intention is offered on a `NodeBuilder`. Write a heavy quotation directly when one is wanted.

## Quoting a language's own concepts (checked live, MPS 2026.1)

A heavy quotation of `L`'s concepts inside `L`'s own behavior model checks, makes and runs in the IDE.

- The write tools add `L` as a used language of that model (`details.addedUsedLanguages`).
- The module check reports nothing.
- The generated code refers to the concepts through meta ids only. The MPS documentation's bootstrapping concern (a cycle that "needs special handling during compilation") did not show in the IDE make; a build outside the IDE (a build-language script, Ant) was not checked. In the IDE, choose the form for readability, or as the task asks.
