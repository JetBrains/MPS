# Non-Typesystem Checking Rules (`NonTypesystemRule`)

Use when you need to **report problems** but not contribute to type inference. Examples: "variable not read", "throw type not caught".

## Fields

- `applicableNode` — the concept the rule runs on. Holds a `ConceptReference` (the concrete subconcept of the abstract `ApplicableNodeCondition`) placed DIRECTLY in the role — there is no `ApplicableNodeCondition` wrapper and no nesting. Its `concept` reference is the applicable concept; its `name` property is the variable bound in the body.
- `overrides` — if true, suppresses inherited non-typesystem rules from superconcepts
- `body` — imperative BaseLanguage that calls reporters:
  - `error "msg" -> nodeToReport;`
  - `warning "msg" -> nodeToReport;`
  - `info "msg" -> nodeToReport;` — an `info` alone does not make `mps_mcp_check_root_node_problems` unclean; it is listed in `details.infoMessages` on every verdict and report

## Blueprint — warning on a property value

The whole rule in one insert: `checking rule check_StepMinutes { applicable for concept = Step as step; do { if (step.minutes == 0) { warning "Step takes 0 minutes" -> step; } } }`. It nests 6 levels, so generate it with mps-node-editing's `scripts/blueprint.py` (load the `mps-node-editing` companion skill from the same origin; its "Scripts" section is the contract) and pass the printed `path` as `json` to `mps_mcp_insert_root_node_from_json` on the language's `<lang>.typesystem` model:

```
python3 .claude/skills/mps-node-editing/scripts/blueprint.py - <<'EOF'
BL = "jetbrains.mps.baseLanguage.structure."
T = "jetbrains.mps.lang.typesystem.structure."
SM = "jetbrains.mps.lang.smodel.structure."
CONCEPT = "<Step's sourceNode>"            # mps_mcp_get_concept_details, detail "shape"
PROPERTY = "<its minutes property's sourceNode>"
app = lambda: node(T + "ApplicableNodeReference", refs={"applicableNode": "step"})
cond = node(BL + "EqualsExpression", children={
    "leftExpression": node(BL + "DotExpression", children={
        "operand": app(),
        "operation": node(SM + "SPropertyAccess", refs={"property": PROPERTY})}),
    "rightExpression": node(BL + "IntegerConstant", props={"value": 0})})
report = node(T + "WarningStatement", children={
    "warningText": node(BL + "StringLiteral", props={"value": "Step takes 0 minutes"}),
    "nodeToReport": app()})
body = node(BL + "StatementList", children={"statement": node(BL + "IfStatement", children={
    "condition": cond,
    "ifTrue": node(BL + "StatementList", children={"statement": report})})})
emit(node(T + "NonTypesystemRule", props={"name": "check_StepMinutes"}, children={
    "applicableNode": node(T + "ConceptReference", props={"name": "step"}, refs={"concept": CONCEPT}),
    "body": body}), stem="checkrule", single=True)
EOF
```

- `applicableNode: "step"` names the rule's own `ConceptReference`, so it resolves inside the same insert: expect `fixReferences` 0/0/0. The insert imports whichever of `lang.typesystem`, `baseLanguage` and `lang.smodel` the model lacks (`details.addedUsedLanguages`).
- An error or an info instead of the warning: `ReportErrorStatement` with `errorString`, or `InfoStatement` with `infoText`; `nodeToReport` stays. A quick fix (`helginsIntention`) or a highlighted feature (`messageTarget`) is one more child of the statement: `references/quick-fixes.md`, `references/messages-and-helpers.md`.
- Outside a typesystem aspect model the insert still succeeds, but `mps_mcp_check_root_node_problems` reports `The concept '…NonTypesystemRule' cannot be root` on the root: insert it into `<lang>.typesystem`.

## `isStrongSubtype(typeof(expr) :<< expectedType)`

Tests whether the type of `expr` is a subtype of `expectedType` by **strong** subtyping: subtyping rules marked weak are ignored (`references/join-coerce-strong.md`). It is not "proper": a type is a strong subtype of itself. Example:

```
checking rule CheckExcessTypeCasts {
  applicable for concept = CastExpression as expr
  do {
    if (isStrongSubtype(expr.expression.type :<< expr.type)) {
      info "Typecast expression is superfluous" -> expr;
    }
  }
}
```

## FQN and concept ref

- FQN: `jetbrains.mps.lang.typesystem.structure.NonTypesystemRule`
- Concept ref: `c:7a5dda62-9140-4668-ab76-d5ed1746f2b2/1195214364922`
- Key children: `applicableNode`, `body`
- Key property: `overrides`
