# Union Types, `coerce`, and Weak versus Strong Checks

## Union types: `join(A | B)`

`JoinType` (`jetbrains.mps.lang.typesystem.structure.JoinType`, alias `join`) is a type whose `argument` children are
types. `T` is a subtype of `join(A | B)` when it is a subtype of `A` or of `B`. In a rule it is quoted like any type:
`<join(Text | Number)>`.

**Its arguments must implement `IType`.** The `argument` role takes `jetbrains.mps.lang.core.structure.IType`. A
language whose type concepts do not implement it cannot write `<join(Text | Number)>`: the insert fails with
`Concept assignability error … Expected concept(s): 'IType' … Parent concept: 'JoinType' … Role: 'argument'`. Let the
abstract type concept implement it (`mps_mcp_update_node` `ADD` `CHILD` `implements` on its `ConceptDeclaration`, a
`jetbrains.mps.lang.structure.structure.InterfaceConceptReference` whose `intfc` reference targets
`r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1234971358450`), then `MAKE` the language
with `rebuild: true` before inserting the quotation. `IType` declares no members.

```json
{ "concept": "jetbrains.mps.lang.quotation.structure.Quotation", "children": [{ "role": "quotedNode", "nodes": [{
  "concept": "jetbrains.mps.lang.typesystem.structure.JoinType", "children": [{ "role": "argument", "nodes": [
    { "concept": "my.calls.structure.TextType" }, { "concept": "my.calls.structure.NumberType" } ] }] }] }] }
```

**A failed check against a join keeps neither your text nor the union.** `check(typeof(x) :<=: <join(Text | Number)>)`
is solved through lang.typesystem's own replacement rule `JoinType_supertypeOf_arguments` whenever the actual type is
not a BaseLanguage type (for those, `CoerceUtil.canBeCoerced` decides). When no argument fits, it replaces the check
with `typeof(x) :<=: Text` (the first argument) and reports that, on the same node: `type Date is not a subtype of
Text`, with `JoinType_supertypeOf_arguments` as `rules[0].rule` in the check report. The statement's `errorString`
and its quick fixes (`helginsIntention`) are not used. When the message must name the union or carry your own
wording, test the type and report yourself, as in this checking rule on a declared type node:

```
checking rule check_MapType_key {
  applicable for concept = MapType as mt
  do {
    if (mt.key.isNotNull && !isSubtype(mt.key :< <join(Text | Number)>)) {
      error "a map key must be text or a number, not " + mt.key.getPresentation() -> mt.key;
    }
  }
}
```

In an inference rule, test a `when concrete` variable the same way.

`mps_mcp_query_types` `IS_SUBTYPE` takes a join as a `blueprint` operand (the `JoinType` node above without the
`Quotation`), and `GET_EXPECTED_TYPE` of a slot bounded by `check(… :<=: <join(Text | Number)>)` answers
`join(Text | Number)`.

## Viewing a type as a type concept: `coerce`

`coerce(t :< MapType)` (`CoerceExpression`) answers `t` itself when it is a `MapType`, else the nearest supertype of
`t` that is a `MapType` (found through the subtyping rules), else `null`. Use it instead of `t.isInstanceOf(MapType)`
whenever a type may be a map only through a subtyping rule: `isInstanceOf` sees the node's own concept and misses
those. It is weak; `coerceStrong` (`CoerceStrongExpression`) uses strong subtyping only. Leave the `strong` property
at `as_is`: it is an enum, not a switch. Call it on a concrete type, such as a `when concrete` variable; on a
`join(…)` it coerces the least common supertype of the arguments. `mps_mcp_query_types` `COERCE` asks the same
question from outside.

An index expression `m[k]` whose receiver is anything that is a map:

```
when concrete (typeof(get.receiver) as rt) {
  node<MapType> map = coerce(rt :< MapType);
  if (map.isNotNull) {
    typeof(get) :==: map.value;
  }
}
```

The statement form binds the coerced type for its body and has an optional `else` branch:
`coerce (rt :< MapType as map) { … map.value … } else { … }`. There, `map` is the pattern's `ConceptReference` name,
and the body refers to it with an `ApplicableNodeReference`, as a rule body refers to its applicable node.

```json
{ "concept": "jetbrains.mps.lang.typesystem.structure.CoerceExpression", "children": [
  { "role": "nodeToCoerce", "nodes": [{ "concept": "jetbrains.mps.lang.typesystem.structure.WhenConcreteVariableReference",
      "references": [{ "role": "whenConcreteVar", "target": "rt" }] }] },
  { "role": "pattern", "nodes": [{ "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
      "references": [{ "role": "concept", "target": "<MapType ConceptDeclaration r: ref>" }] }] } ] }
```

`pattern` is an `ApplicableNodeCondition`, usually a `ConceptReference`; its `name` property matters only in the
statement form. `CoerceStatement` has the same `nodeToCoerce` and `pattern` children plus `body` and `elseClause`
(`StatementList`).
Both work inside a helper method of the typesystem model that a rule calls (`references/messages-and-helpers.md`).

## Weak and strong subtyping

A `SubtypingRule` with `isWeak` true (`weak = true` in the editor) adds a **weak** supertype: an implicit conversion.
Weak checks use it; strong checks do not.

| weak (use weak rules too) | strong (ignore weak rules) |
|---|---|
| `:<=:`, `:>=:` (`infer` and `check`) | `:<<=:`, `:>>=:` (`CreateStrongLessThanInequationStatement`, `CreateStrongGreaterThanInequationStatement`) |
| `isSubtype(a :< b)` | `isStrongSubtype(a :<< b)` |
| `coerce` | `coerceStrong` |
| `:~:`, the least common supertype of several lower bounds, overloaded operation rows without `use strong subtyping` | `:~~:` |

So making an existing rule weak changes nothing for the weak checks that already relied on it; only strong checks
stop seeing the relation. `IS_SUBTYPE` answers both: `isSubtype` true and `isStrongSubtype` false for a weak-only
pair. A type is a strong subtype of itself (`isStrongSubtype` is not "proper").

**Exception: against a `join(…)` a strong check is decided weakly.** lang.typesystem's join replacement rule tests
each argument with `isSubtype`, so `isStrongSubtype(Symbol :<< <join(Text | Number)>)` is true when `Symbol` is only
weakly below `Text`. Where it matters, test the arguments one by one with `isStrongSubtype`.

A violated strong inequation reports `type A is not a strong subtype of B` on the node of its left `typeof` term. A
`Symbol` converts to text inside a concatenation, but a map literal's key must be text itself:

```
infer typeof(concat.right) :<=: <Text>;   // a Symbol is accepted: the weak rule Symbol <: Text applies
check(typeof(pair.key) :<<=: <Text>);     // a Symbol key is rejected: type Symbol is not a strong subtype of Text
```

`check` (`checkOnly` true) tests the pair once both types are known and never bounds a type variable; `infer`
(`checkOnly` false) also drives solving. Both report the violation. In JSON the strong statement takes the same
`leftExpression` / `rightExpression` `NormalTypeClause`s as the weak one, plus `"properties": [{ "name": "checkOnly",
"value": "true" }]` for `check`.

## Messages inside inequations

An inequation's `errorString` is evaluated when the rule runs, before the types are solved. `typeof(x)` inside it can
be the type variable of `x` and then prints its name (`found d3`), not the type. Write the text without the type, or test the
type inside `when concrete` and report with `error`, where the variable is concrete.
