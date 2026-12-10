## Operator → concept mapping

| Syntax | Concept |
|---|---|
| `typeof(x) :==: expr` | `CreateEquationStatement` |
| `infer typeof(x) :<=: expr` | `CreateLessThanInequationStatement` |
| `infer typeof(x) :>=: expr` | `CreateGreaterThanInequationStatement` |
| `typeof(x) :<<=: expr` (strong) | `CreateStrongLessThanInequationStatement` |
| `typeof(x) :>>=: expr` (strong) | `CreateStrongGreaterThanInequationStatement` |

`infer` is `checkOnly=false` (the default); `checkOnly=true` prints the same statement as `check(...)`. Both report a violation (`references/inference-rules.md`). The strong statements skip weak subtyping rules; a `join(A | B)` right-hand side and `coerce` are in `references/join-coerce-strong.md`.

Both `leftExpression` and `rightExpression` are `TypeClause` slots — always wrap the real Expression in a `NormalTypeClause` (`normalType` child holds the actual Expression). Do **not** put the Expression directly under `leftExpression`/`rightExpression`.

## (a) Hard equation `typeof(nodeToCheck) :==: <string>`

Assigns a literal type:

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.CreateEquationStatement",
  "children": [
    { "role": "leftExpression", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.NormalTypeClause",
      "children": [{ "role": "normalType", "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.TypeOfExpression",
        "children": [{ "role": "term", "nodes": [{
          "concept": "jetbrains.mps.lang.typesystem.structure.ApplicableNodeReference",
          "references": [{ "role": "applicableNode", "target": "<ref-to-rule's-ConceptReference>" }]
        }]}]
      }]}]
    }]},
    { "role": "rightExpression", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.NormalTypeClause",
      "children": [{ "role": "normalType", "nodes": [{
        "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
        "children": [{ "role": "quotedNode", "nodes": [{
          "concept": "jetbrains.mps.baseLanguage.structure.StringType"
        }]}]
      }]}]
    }]}
  ]
}
```

## (b) Inequation `infer typeof(toe.condition) :<=: <boolean>`

`typeof` of a child, literal-type RHS:

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.CreateLessThanInequationStatement",
  "children": [
    { "role": "leftExpression", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.NormalTypeClause",
      "children": [{ "role": "normalType", "nodes": [{
        "concept": "jetbrains.mps.lang.typesystem.structure.TypeOfExpression",
        "children": [{ "role": "term", "nodes": [{
          "concept": "jetbrains.mps.baseLanguage.structure.DotExpression",
          "children": [
            { "role": "operand", "nodes": [{
              "concept": "jetbrains.mps.lang.typesystem.structure.ApplicableNodeReference",
              "references": [{ "role": "applicableNode", "target": "<ref-to-rule's-ConceptReference>" }]
            }]},
            { "role": "operation", "nodes": [{
              "concept": "jetbrains.mps.lang.smodel.structure.SLinkAccess",
              "references": [{ "role": "link", "target": "<ref-to-LinkDeclaration-condition>" }]
            }]}
          ]
        }]}]
      }]}]
    }]},
    { "role": "rightExpression", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.NormalTypeClause",
      "children": [{ "role": "normalType", "nodes": [{
        "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
        "children": [{ "role": "quotedNode", "nodes": [{
          "concept": "jetbrains.mps.baseLanguage.structure.BooleanType"
        }]}]
      }]}]
    }]}
  ]
}
```

## (c) `typeof(a) :>=: typeof(b)`

Both sides `TypeOfExpression`: same shape as (b) but the `rightExpression`'s `normalType` is another `TypeOfExpression` (not a `Quotation`). Use `CreateGreaterThanInequationStatement` as the root.

## (d) Subtype rule body `return <float>;`

The `SubtypingRule` body's single statement is a BaseLanguage `ReturnStatement` whose `expression` is a `Quotation`:

```json
{
  "concept": "jetbrains.mps.baseLanguage.structure.ReturnStatement",
  "children": [{ "role": "expression", "nodes": [{
    "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
    "children": [{ "role": "quotedNode", "nodes": [{
      "concept": "jetbrains.mps.baseLanguage.structure.FloatType"
    }]}]
  }]}]
}
```

## (e) Statements that emit a message

Used inside `InferenceRule`/`NonTypesystemRule`/`InequationReplacementRule` bodies:

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.ReportErrorStatement",
  "children": [
    { "role": "errorString", "nodes": [{
      "concept": "jetbrains.mps.baseLanguage.structure.StringLiteral",
      "properties": [{ "name": "value", "value": "expected message here" }]
    }]},
    { "role": "nodeToReport", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.ApplicableNodeReference",
      "references": [{ "role": "applicableNode", "target": "<ref-to-rule's-ConceptReference>" }]
    }]}
  ]
}
```

Replace `ReportErrorStatement` with `WarningStatement` (slot `warningText` instead of `errorString`) or `InfoStatement` (slot `infoText`) as needed. A whole `NonTypesystemRule` around such a statement is in `references/non-typesystem-checking.md` ("Blueprint — warning on a property value"). A statement can additionally carry `helginsIntention` (quick-fix; see `references/quick-fixes.md`) and `messageTarget` (see `references/messages-and-helpers.md`) children.

## (f) Anti-quotation `%(expr)%`

Inside a `Quotation`, an `Antiquotation` splices a node computed by an expression into the quoted node. It is an attribute: put a placeholder child in the role to fill (any concept the role accepts; an abstract one is fine) and the `Antiquotation` in that placeholder's `smodelAttribute` role. `<MapType(key: %(K)%, value: %(V)%)>` with type variables `K` and `V`:

```json
{ "concept": "jetbrains.mps.lang.quotation.structure.Quotation", "children": [{ "role": "quotedNode", "nodes": [{
  "concept": "my.calls.structure.MapType", "children": [
    { "role": "key", "nodes": [{ "concept": "my.calls.structure.ValueType", "children": [{ "role": "smodelAttribute", "nodes": [{
        "concept": "jetbrains.mps.lang.quotation.structure.Antiquotation", "children": [{ "role": "expression", "nodes": [{
          "concept": "jetbrains.mps.lang.typesystem.structure.TypeVarReference",
          "references": [{ "role": "typeVarDeclaration", "target": "K" }] }] }] }] }] }] },
    { "role": "value", "nodes": [ /* the same with "V" */ ] }
  ] }] }] }
```

There are property, list and reference anti-quotation variants too; see the `mps-quotations` skill for the full catalog.

## (g) Names that resolve inside one insert

A blueprint that inserts a whole rule may name its own declarations instead of harvesting ids: `ApplicableNodeReference.applicableNode` → the rule's `ConceptReference` `name`, `WhenConcreteVariableReference.whenConcreteVar` → the `when concrete` variable, `TypeVarReference.typeVarDeclaration` → `var K`, a `VariableReference` → a local variable or `foreach` variable, and, in the same batch, `TypesystemIntention.quickFix` → the `TypesystemQuickFix` name and `TypesystemIntentionArgument.quickFixArgument` → its `QuickFixArgument` name. Check `fixReferences.stillBroken` of the insert; a name that two nodes in scope share stays unresolved. A link or property target (`SLinkAccess.link`, `SPropertyAccess.property`, `RefConcept_Reference.conceptDeclaration`, `ConceptReference.concept`) takes the persistent `sourceNode` reference from `mps_mcp_get_concept_details`.

## (h) `when concrete (typeof(left) as l) { … }`

```json
{ "concept": "jetbrains.mps.lang.typesystem.structure.WhenConcreteStatement", "children": [
  { "role": "argument", "nodes": [ /* TypeOfExpression of the operand */ ] },
  { "role": "argumentRepresentator", "nodes": [{
      "concept": "jetbrains.mps.lang.typesystem.structure.WhenConcreteVariableDeclaration",
      "properties": [{ "name": "name", "value": "l" }],
      "children": [{ "role": "type", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.UndefinedType" }] }] }] },
  { "role": "body", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.StatementList", "children": [
      { "role": "statement", "nodes": [ /* uses WhenConcreteVariableReference -> "l" */ ] }] }] }
]}
```
