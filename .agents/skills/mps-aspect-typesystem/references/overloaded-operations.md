# Overloaded operation rules

An operator whose result type depends on its operand types (`Matrix * Vector → Vector`, `Matrix * Matrix → Matrix`)
is best typed by a table of **overloaded operation rules** plus one inference rule that asks the table. The table is
what `mps_mcp_query_types` `OPERATION_TYPE` answers, and what other languages can extend without touching your rules.

## The table: `OverloadedOpRulesContainer`

A root (`jetbrains.mps.lang.typesystem.structure.OverloadedOpRulesContainer`, editor `overloaded operations rules
<name>`) whose `rule` children are `OverloadedOperatorTypeRule`s:

```
operation concepts: ProductExpression
left operand type: <MatrixType()> is exact: false use strong subtyping false
right operand type: <VectorType()> is exact: false use strong subtyping false
is applicable:
<no isApplicable>
operation type:
(operation, leftOperandType, rightOperandType)->node<> {
  <VectorType()>;
}
```

| part | role | notes |
|---|---|---|
| operation concepts | `operationConcept` [1..n] | `jetbrains.mps.lang.smodel.structure.ConceptReference` (ref `concept`); a superconcept covers all its subconcepts, several entries share one row |
| operand types | `leftOperandType`, `rightOperandType` [1] | an expression, normally a quotation of the type |
| `is exact` | `leftIsExact` / `rightIsExact` | `false`: the operand matches any **subtype** of the given type; `true`: only that type |
| `use strong subtyping` | `leftIsStrong` / `rightIsStrong` | match by strong subtyping only |
| applicability | `isApplicable` [0..1] | `OverloadedOpIsApplicableFunction`, a boolean body over `leftOperandType`, `rightOperandType`, `operation` |
| result | `function` [1] | `OverloadedOperatorTypeFunction`, body returns the type; parameters `operation`, `leftOperandType`, `rightOperandType` (`Operation_parameter`, `LeftOperandType_parameter`, `RightOperandType_parameter`) |

`OverloadedOpTypeRule_OneTypeSpecified` is the variant with one `operandType` that must match both operands.

### Several rows match the same operands

A row with **exact** operand types beside a broader non-exact row (exact `SquareMatrix,SquareMatrix` and
non-exact `Matrix,Matrix`, with `SquareMatrix` a subtype of `Matrix`) is preferred without complaint. Two **non-exact** rows that both
match warn on every use of the operator (the text starts with `conflicting rules for overloaded operation type`); the type chosen between
them is not stable (the same table answered the broad row's type after one rebuild and the narrow row's after
another), and `OPERATION_TYPE` lists both in `ruleConflicts`. Make the specific row exact, or exclude the overlap with `isApplicable`. After changing the table, ask
`OPERATION_TYPE` for each overlapping pair, and check a sample node for that warning.

## The inference rule that asks the table

One rule on the operators' common superconcept (here `ProductExpression extends AlgebraOp`). Wait for both operand types, look the result up, and report when no
row matches (`operation type` answers `null`; to name the operand types in the message, see `references/messages-and-helpers.md`):

```
inference rule typeof_AlgebraOp {
  applicable for concept = AlgebraOp as op
  do {
    when concrete (typeof(op.lhs) as a) {
      when concrete (typeof(op.rhs) as b) {
        node<> result = operation type(op, a, b);
        if (result.isNull) {
          error "no product rule for these operands" -> op;
        } else {
          typeof(op) :==: result;
        }
      }
    }
  }
}
```

`operation type(...)` is `GetOperationType` (children `operation`, `leftOperandType`, `rightOperandType`); declare the
local as `node<>` (`SNodeType` without a concept).

A subconcept of `AlgebraOp` that must be typed differently (an assignment-like operator typed by its left operand)
gets its own inference rule with `overrides = true`; without it the `AlgebraOp` rule fires on it too and reports
its table error next to the new rule (see `overrides` in `references/inference-rules.md`). One rule per operator
concept, each asking `operation type`, is equally fine.

## JSON blueprint of one row

```json
{
  "concept": "jetbrains.mps.lang.typesystem.structure.OverloadedOperatorTypeRule",
  "properties": [{"name": "leftIsExact", "value": "false"}, {"name": "rightIsExact", "value": "false"}],
  "children": [
    {"role": "operationConcept", "nodes": [{"concept": "jetbrains.mps.lang.smodel.structure.ConceptReference",
      "references": [{"role": "concept", "target": "<ProductExpression-concept-node-ref>"}]}]},
    {"role": "leftOperandType", "nodes": [{"concept": "jetbrains.mps.lang.quotation.structure.Quotation",
      "children": [{"role": "quotedNode", "nodes": [{"concept": "my.linalg.structure.MatrixType"}]}]}]},
    {"role": "rightOperandType", "nodes": [{"concept": "jetbrains.mps.lang.quotation.structure.Quotation",
      "children": [{"role": "quotedNode", "nodes": [{"concept": "my.linalg.structure.VectorType"}]}]}]},
    {"role": "function", "nodes": [{"concept": "jetbrains.mps.lang.typesystem.structure.OverloadedOperatorTypeFunction",
      "children": [{"role": "body", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.StatementList",
        "children": [{"role": "statement", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
          "children": [{"role": "expression", "nodes": [{"concept": "jetbrains.mps.lang.quotation.structure.Quotation",
            "children": [{"role": "quotedNode", "nodes": [{"concept": "my.linalg.structure.VectorType"}]}]}]}]}]}]}]}]}]}
  ]
}
```

Insert the container with its rows in one `mps_mcp_insert_root_node_from_json` (generate the array with
`blueprint.py`, see the json-blueprints directive), MAKE the language, then verify with `OPERATION_TYPE`
(`operatorConceptRef` + two `typeConceptRef` operands, or `operatorNode` for a node of a sample model).

## Verify

- `mps_mcp_query_types` `OPERATION_TYPE` per row and for a pair that must **not** match (`null`).
- `check_root_node_problems` on a sample using each operator — a `conflicting rules` warning means overlapping
  non-exact rows.
