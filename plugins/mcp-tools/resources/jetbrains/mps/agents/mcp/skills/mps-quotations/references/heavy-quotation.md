# Heavy Quotation (`Quotation`)

`Quotation` extends `Expression` (returns `SNode`). Type `<` in an expression position and choose *quotation* from completion, or use `<q` + Ctrl+Space.

When using a concept name inside the quoted expression, use the concept identifier, **not** an alias. For example, use `IntegerType`, not `int`.

## Editor syntax examples

```
node<IntegerType>  n1 = <int>;               // quotes an IntegerType node
node<PlusExpression> n2 = <2 + 3>;           // quotes a PlusExpression with two IntegerConstant children
```

## Concept structure

```
Quotation
  ├── quotedNode [cardinality 1]        BaseConcept — the template node
  ├── modelToCreate [cardinality 0..1]  ModelNodeInitializer (optional — controls target model/node ID)
  └── smodelAttribute [cardinality 0..n] Attribute (inherited from BaseConcept)
```

## JSON blueprint

```json
{
  "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
  "children": [
    {
      "role": "quotedNode",
      "nodes": [
        {
          "concept": "<YourQuotedConceptHere>",
          "properties": [],
          "children": []
        }
      ]
    }
  ]
}
```

## Verbatim example — simple quotation (`MoneyType` with no children)

From `jetbrains.mps.baseLanguage.money.generator.baseLanguage.template.util`:
Node ref: `r:00000000-0000-4000-0000-011c895903f9(...)/1197379725523`

This quotation is used in a generator utility to produce a `MoneyType` type node. The projected
editor shows this as `<Money>` (the concept alias).

```json
{
  "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
  "reference": "r:00000000-0000-4000-0000-011c895903f9(jetbrains.mps.baseLanguage.money.generator.baseLanguage.template.util)/1197379725523",
  "children": [
    {
      "role": "quotedNode",
      "nodes": [
        {
          "concept": "jetbrains.mps.baseLanguage.money.structure.MoneyType",
          "reference": "r:00000000-0000-4000-0000-011c895903f9(...)/1197379725524"
        }
      ]
    }
  ]
}
```

## References inside the quotation

A reference from one quoted node to another node of the same quotation is rebuilt for every result (checked live, MPS 2026.1): the generated code creates both nodes, then points the new referring node at the new target. No antiquotation is needed. For example:

```
<String label = "";
label = label + "!";
>
```

Here both `label` uses are `VariableReference`s to the quoted declaration. In each built `StatementList` they refer to that list's own declaration, not to the quotation in the source model. In a JSON blueprint, give the target by name (`"target": "label"`); it resolves to the quoted declaration. (Checked with a `return` that refers to a quoted local; this example follows the same generated code but was not run.) A reference to a node outside the quotation that should vary at runtime needs a reference antiquotation (`references/antiquotation-reference.md`).
