# Type-Lattice Rules — Subtyping, Replacement, Comparison, Substitute

## `SubtypingRule`

Declares that instances of one type concept are subtypes of another. The body returns the direct supertype(s) as type nodes.

```
subtyping rule long_extends_float {
  applicable for concept = LongType as longType
  rule {
    return <float>;
  }
}
```

Return multiple supertypes via `nlist<>`:

```
subtyping rule supertypesOf_linkedlist {
  applicable for concept = LinkedListType as llt
  rule {
    nlist<> res = new nlist<>;
    res.add(<list<%(llt.elementType)%>>);
    res.add(<deque<%(llt.elementType)%>>);
    res.add(<stack<%(llt.elementType)%>>);
    return res;
  }
}
```

### `SubtypingRule` JSON blueprint

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.SubtypingRule",
  "properties": [
    { "name": "name", "value": "long_extends_float" }
  ],
  "children": [
    {
      "role": "applicableNode",
      "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
        "properties": [{ "name": "name", "value": "longType" }],
        "references": [{ "role": "concept", "target": "<LongType-node-ref>" }]
      }]
    }
  ]
}
```

`isWeak` (`weak = true` in the editor) makes the supertype weak, an implicit conversion: weak checks (`:<=:`, `isSubtype`, the least common supertype of several lower bounds, `coerce`, `:~:`) still use it, strong ones (`:<<=:`, `isStrongSubtype`) do not, except against a `join(…)`. Turning a rule weak therefore changes only the strong checks; `IS_SUBTYPE` then answers `isSubtype` true, `isStrongSubtype` false (`references/join-coerce-strong.md`).

Fill in `body` (a `StatementList`) with `ReturnStatement` → `Quotation` for the supertype — see `references/json-blueprints.md` for the AST. For `nlist<>` supertypes use BaseLanguage `LocalVariableDeclarationStatement` + `nlist.add(...)` calls, then `return res;`.

FQN: `jetbrains.mps.lang.typesystem.structure.SubtypingRule`
Concept ref: `c:7a5dda62-9140-4668-ab76-d5ed1746f2b2/1175147670730`

## `InequationReplacementRule`

(Editor label: "replacement rule".) Replaces a pending subtyping inequation `subType <: superType` with additional constraints. Used for structural subtyping (e.g. covariant generics, null-type rules). Both patterns match *type nodes*, not AST nodes.

```
replacement rule sequence_subtypeOf_sequence
  applicable for concept = SequenceType as left <: concept = SequenceType as right
  custom condition: true
  rule {
    if (right.elementType.isNotNull) {
      infer left.elementType :<=: right.elementType;
    }
  }
```

```
replacement rule any_type_supertypeof_nulltype
  applicable for concept = NullType as nullType <: concept = BaseConcept as baseConcept
  custom condition: ()->boolean {
    !(baseConcept.isInstanceOf(RuntimeTypeVariable));
  }
  rule {
    if (baseConcept.isInstanceOf(PrimitiveType) || baseConcept.isInstanceOf(PrimitiveTypeDescriptor)) {
      error "null type is not a subtype of primitive type" -> equationInfo.getNodeWithError();
    }
  }
```

Fields:
- `applicableNode` — LHS type pattern (the subtype)
- `supertypeNode` — RHS type pattern (the supertype)
- `isApplicableClause` (0..1) — `IsReplacementRuleApplicable_ConceptFunction` used as the custom condition guard
- `overridesFun` (0..1) — `OverridesConceptFunction` to suppress inherited rules
- `body` — can call `infer`, report errors, etc. `equationInfo.getNodeWithError()` gives the AST node that triggered the inequation.
- `isWeak` property — does not change which checks consult the rule: a replacement rule is used for weak and strong checks alike, and the check's own weak or strong flag is passed to the body

Use it for a type with arguments, where no `SubtypingRule` can list the supertypes: `Map<Text, Percent> <: Map<Text, Number>` because `Percent <: Number`.

```
replacement rule Map_subtypeOf_Map
  applicable for concept = MapType as subMap <: concept = MapType as superMap
  rule {
    infer subMap.key :<=: superMap.key;
    infer subMap.value :<=: superMap.value;
  }
```

Both patterns are `ConceptReference`s placed directly in `applicableNode` and `supertypeNode`. The body relates the type nodes themselves, so its inequation has no `typeof`. The rule replaces the whole check: what its body does not state does not hold, and a mismatch is reported through the body's inequation. It is tried only on the pair as asked, not on a supertype that a `SubtypingRule` yields on the way: with `Celsius <: Temp<Whole>` by a subtyping rule and `Temp<Whole> <: Temp<Real>` by a replacement rule, `Celsius :< Temp<Real>` is **false**. Return the wider supertype from the subtyping rule too, or add a replacement rule for that pair, and confirm with `IS_SUBTYPE`. `isSubtype(a :< b)` in a rule, `mps_mcp_query_types` `IS_SUBTYPE`, and every inequation consult it. `EXPLAIN_TYPE` lists an inequation that went through it as a `subtype_by_replacement` entry; an `isSubtype` call inside a `when concrete` block leaves no trace entry, so ask `IS_SUBTYPE` with the two types as blueprints instead.

FQN: `jetbrains.mps.lang.typesystem.structure.InequationReplacementRule`
Concept ref: `c:7a5dda62-9140-4668-ab76-d5ed1746f2b2/1201607707634`

## `ComparisonRule`

Makes two types **comparable** that are not subtypes of each other (returns `boolean`). Comparability is what `:~:` (`CreateComparableEquationStatement`) checks and what `IS_SUBTYPE` reports as `isComparable`: two types are comparable when one is a subtype of the other (subtyping and replacement rules, either order), or when a comparison rule for the pair returns `true`. A rule returning `false` vetoes nothing; it only fails to add the pair. It does not make the types equal or subtypes of each other.

The two patterns match by concept, **including subconcepts**, and the pair is tried in both orders. `any_type_comparable_with_nulltype` below names `BaseConcept`, so it sees every type and filters in the body. A pattern never matches a concept that is merely a *subtype* by a `SubtypingRule`: if `NarrowType <: WideType` holds only through such a rule, a comparison rule for (`WideType`, `X`) does not fire for (`NarrowType`, `X`). Name the common superconcept and filter in the body. Verify with `IS_SUBTYPE` in both orders: `isSubtype` stays `false`, `isComparable` turns `true`.

```
comparison rule any_type_comparable_with_nulltype
  applicable for concept = BaseConcept as baseConcept , concept = NullType as nullType
  rule {
    if (baseConcept.isInstanceOf(PrimitiveType) || baseConcept.isInstanceOf(PrimitiveTypeDescriptor)) {
      return false;
    }
    return true;
  }
  weak = false
```

```
comparison rule interface_node_types_are_comparable
  applicable for concept = SNodeType as sNodeType1 , concept = SNodeType as sNodeType2
  rule {
    if (sNodeType1.concept.isInstanceOf(InterfaceConceptDeclaration) ||
        sNodeType2.concept.isInstanceOf(InterfaceConceptDeclaration)) {
      return true;
    }
    return false;
  }
  weak = false
```

Fields:
- `applicableNode` — first type pattern
- `anotherNode` — second type pattern
- `body` — returns `boolean`
- `isWeak` property — if `true`, the rule is used only for weak checks, not for strong ones

### `ComparisonRule` JSON blueprint

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.ComparisonRule",
  "properties": [
    { "name": "name", "value": "myTypes_comparable" }
  ],
  "children": [
    {
      "role": "applicableNode",
      "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
        "properties": [{ "name": "name", "value": "firstType" }],
        "references": [{ "role": "concept", "target": "<FirstType-node-ref>" }]
      }]
    },
    {
      "role": "anotherNode",
      "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
        "properties": [{ "name": "name", "value": "secondType" }],
        "references": [{ "role": "concept", "target": "<SecondType-node-ref>" }]
      }]
    }
  ]
}
```

FQN: `jetbrains.mps.lang.typesystem.structure.ComparisonRule`
Concept ref: `c:7a5dda62-9140-4668-ab76-d5ed1746f2b2/1188811367543`

## `SubstituteTypeRule`

Replaces a type node with a different node during type-checking — useful for a type alias (`typedef`) or when the actual type depends on an annotation. The body evaluates to the substitute node, or `null` to leave the type unchanged.

**Where it applies.** The engine substitutes a type node when it enters the solver on either side of an equation or inequation, repeatedly until no rule applies. A type node that a rule reads straight from the model and uses outside an equation is **not** substituted: in `isSubtype(argType :< fn.returnType)`, `fn.returnType.isInstanceOf(...)`, or a `mps_mcp_query_types` operand given as a stored type node, the original node is seen. So go through `typeof` of a node that an equation ties to the type node: write `isSubtype(argType :< typeof(call))` after `typeof(call) :==: fn.returnType`, not `isSubtype(argType :< fn.returnType)`. The rule is also applied to the type node as a whole, not to the types nested in its children. Verify with `GET_TYPE` on a node whose type comes from such a type node: it answers the substitute.

```
substitute type rule substituteType_MyType {
  applicable for concept = MyType as mt
  substitute {
    if (mt.isConditionSatisfied()) {
      return new node<IntegerType>;
    }
    null;
  }
}
```

```
substitute type rule substituteType_SubstituteAnnotation {
  applicable for concept = SubstituteAnnotation as substituteAnnotation
  substitute {
    if (substituteAnnotation.condition.isSatisfied(attributedNode)) {
      return substituteAnnotation.substitute;
    }
    null;
  }
}
```

`attributedNode` — implicit variable available in the body that refers to the AST node the type annotation was attached to.

### `SubstituteTypeRule` JSON blueprint

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.SubstituteTypeRule",
  "properties": [
    { "name": "name", "value": "substitute_WrapperType" }
  ],
  "children": [
    {
      "role": "applicableNode",
      "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
        "properties": [{ "name": "name", "value": "wrapperType" }],
        "references": [{ "role": "concept", "target": "<WrapperType-node-ref>" }]
      }]
    }
  ]
}
```

Add a `body` child (`StatementList`) whose last expression is the substitute node (or a `ReturnStatement`).

FQN: `jetbrains.mps.lang.typesystem.structure.SubstituteTypeRule`
Concept ref: `c:7a5dda62-9140-4668-ab76-d5ed1746f2b2/6405009306797516074`
