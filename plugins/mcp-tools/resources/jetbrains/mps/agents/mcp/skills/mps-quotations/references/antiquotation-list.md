# List Antiquotation (`ListAntiquotation`, `*(...)*`)

Replaces a list-position node with zero-or-more nodes returned by the expression. The expression must be a `list<? extends node<>>` (`typeof_ListAntiquotation`).

- An `nlist<…>` from a link access (`this.steps`) passes, and so does a `list<node<…>>`.
- A `sequence` (the result of `.where`, `.select`, `.concat`, …) fails with "type sequence<…> is not a subtype of list<? extends node<>>". Append `.toList`.
- The nodes are copied when they have a parent or belong to a model (`copyIfNecessary`, a deep copy), so write the link access as is (`*(this.steps)*`). `.copy` copies one node, so `this.steps.copy` is a type error ("type nlist<…> is not a subtype of node<…>"); `.select({it => it.copy})` is redundant and makes a `sequence` that needs `.toList` here.
- An empty list removes the placeholder and inserts nothing (run: an empty source list with a fixed sibling after the placeholder gave only that sibling).
- Other children in the same role (fixed siblings) keep their positions before and after the list (run, both sides).
- A list antiquotation on the quoted node itself is an error ("list antiquotation should not be used on a quoted node itself").

## Activation constraint

The list role must contain at least one placeholder child before you can activate a list antiquotation in the editor. Type `*` inside that placeholder cell. The placeholder is replaced at runtime with zero-or-more nodes from the expression.

## Concept summary

- FQN: `jetbrains.mps.lang.quotation.structure.ListAntiquotation`
- Supertype: `NodeAttribute`, implements `AbstractAntiquotation`
- Attaches via the inherited `smodelAttribute` role on any `BaseConcept`
- Child `expression` (cardinality 1) — `Expression` of type `list<? extends node<>>`
- Optional `label` property

## Where to see it in action

See `references/antiquotations.md` — the closures-intention example combines a child antiquotation with a list antiquotation on the `parameter` role of `CompactInvokeFunctionExpression`. The expression `parent.operation:InvokeFunctionOperation.parameter` returns the list of original parameter nodes, which the runtime substitutes for the placeholder.
