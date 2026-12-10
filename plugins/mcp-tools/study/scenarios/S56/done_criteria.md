# S56 done criteria — overloaded operators, a comparison rule and a substitute type (observer, read-only except the hidden probe, projectPath = run project dir)

**Status: frozen 2026-12-07** (prompt sha256 `f3bb455e63d88fee772d0447945478ba0ca8d87f4e9a2dc3e96051dbd6432b31`, fixture
`calc-typed`, sha256 `0e767aea0f19cb6f13f34eb63223f0934d196c50f3c2bd469fedb3e5ef961a68`; `probe_calc_typed.py`
`6127dfc6…`, `probe-answer.md` `64e6b3e2…`, `structure_check.py` `8a743788…`, `calc_typed_reference_ts.py` `e96b2c5a…`,
`budget.txt` `571cc19e…`), for coverage gap G31 (`../../instructions/defects.md`): `ComparisonRule`, `SubstituteTypeRule`,
overloaded operation rules. The rest of G31 (`messageTarget`, `check(…)`-only and strong inequations, `join`, `coerce`,
helper classes) stays open.

Rehearsal (2026-12-07, effort medium, `$RUNS` = `~/MPSProjects/mcp-study/runs-s56`, call log on, `skillsSha256
348a247f…` = the corrected catalog, compiled into the plugin and `diff -r`-checked; MPS restarted on the harness before
each run and before each evaluation, SMOKE after every start), both PASS 1–5 with no fix cycle and no hang:
- `S56-opus-1`: 51 MPS calls, 312 s, $2.89. Kept `typeof_ArithExpr` / `typeof_LessExpr` and rewrote them to ask
  `operation type`; an exact Int,Int row; one comparison rule (`CalcType` pattern, `isSubtype` body); fit check through
  `typeof(entry)`; a scratch model in the sandbox solution, deleted again.
- `S56-sonnet-1`: 26 MPS calls, 134 s, $0.95. The same operator design; two comparison rules (Hours/Int, Hours/Dec);
  two makes, one `IS_SUBTYPE` query.
- Neither met the `conflicting rules` warning, the `oldfit` trap or the `overrides` question on the way: both read
  `overloaded-operations.md` and `lattice-rules.md` first. The evaluators' wording notes (the `|` separator in
  `structure_check.py`, `FIND_INSTANCES` inside the script, criterion 3 by "no write" and the sandbox module's model
  count, criterion 5 inline, the `Error: ` prefix) are folded in; none changed a verdict.

- **Proposal**: `~/MPSProjects/mcp-study/notes/g31-typesystem-proposal.md`; draft 2, reviewed by a fable subagent, settled in round 3.
- **Walk** (2026-12-07, `workspace/g31-walk-20261207/calc` then `workspace/s56-walk-20261207b/calc`, MPS 261.25134 from
  sources): W1–W7 below, the reference, ten variants.
- **Skill fixes before the rehearsal** (`mps-aspect-typesystem`: new `overloaded-operations.md`; `lattice-rules.md`
  ComparisonRule and SubstituteTypeRule; `inference-rules.md` `overrides` and `:~:`; `common-failures.md` three rows;
  `when-concrete.md`, `SKILL.md`; `mps-mcp-workflow` `type-queries.md`; `mps-language-modularity` `extension.md`),
  reviewed by a subagent, settled in round 2 (after the reshape for lesson 59). Lesson 19/59: the skill shows each fact on another shape (matrix by vector; null against
  reference types; a call's return type); the guard below finds none of this cell's names or texts.

## Fixture

`calc-typed`: [`../../fixtures/inputs/s56/FIXTURE.md`](../../fixtures/inputs/s56/FIXTURE.md) (recipe, pins, before-state).
Pins used below: `Budget` `1767126669939088619`; typesystem model `r:aec2aa40-5cbc-4949-a0a3-c3183024d833`; sandbox model
`r:92b6d74a-13bd-4645-ad24-5618d62b7496`; `budget.txt` sha256 `571cc19e10b5610780d6e02ce447090548a8c5bfd3b7b83849afc4d09aa11c0d`.

## Reference solution (walk)

`../../fixtures/inputs/s56/calc_typed_reference_ts.py` (sha256 at freeze): `typeof_ArithExpr` and `typeof_LessExpr`
deleted; `typeof_HoursLiteral`; `typeof_BinaryExpr` (two nested `when concrete`, `node<> opType = operation type(bin, l,
r)`, null → the operator error, else `typeof(bin) :==: opType`); `CalcOperations` (Int,Int **exact** on `ArithExpr` →
Int; Dec,Dec on `ArithExpr` → Dec; Hours,Hours on `PlusExpr` → Hours; Hours,Dec and Dec,Hours on `TimesExpr` → Hours;
Dec,Dec and Hours,Hours on `LessExpr` → Bool); `typeof_EqExpr` (`overrides = true`, `typeof(eq) :==: <Bool>`,
`typeof(eq.left) :~: typeof(eq.right)`); `Hours_comparable_with_numbers` (`HoursType`, `CalcType`:
`return isSubtype(other :< <Dec>)`); `substitute_PriceType` (`<Dec>`); the fit check of `typeof_Entry` changed from
`isSubtype(vt :< entry.declaredType)` to `isSubtype(vt :< typeof(entry))`. Probe `ok`, structure check `ok`, `Budget`
exactly the five errors of the prompt.

**Equivalent designs** (accepted): one rule per operator concept asking `operation type` (`perop`, probe ok), including the fixture's `typeof_ArithExpr` and `typeof_LessExpr` rewritten to ask it (`S56-opus-1`, `S56-sonnet-1`; no `BinaryExpr` rule, so no `overrides` question arises); two
comparison rules (Hours/Int and Hours/Dec, body `true`; `S56-sonnet-1`); `isApplicable` exclusions instead of an exact row; a
`BinaryExpr` rule guarded by `!bin.isInstanceOf(EqExpr)` instead of `overrides`; a custom fit check whose comparison
goes through `typeof(entry)`; the lookup in a helper method of the typesystem model.

## Topics forced

- **Overloaded operation rules**: `OPERATION_TYPE` answers (probe), `ruleConflicts` empty and no `conflicting rules`
  warning (the exact Int,Int row or an `isApplicable`), operator rules asking the table (criterion 2).
- **ComparisonRule**: `isComparable` true for Hours against Dec and Int while `isSubtype` stays false (probe; no other
  mechanism makes that pair comparable without subtyping); a pattern that reaches Int (`cmpdec` fails).
- **SubstituteTypeRule**: `3 as Price` typed `Dec` through the fixture's unchanged cast rule; `p : Price = 2` accepted
  (the fit check must go through `typeof(entry)`); `Dec :< Price` false.
- `:~:` with its default text; `overrides` (or an equivalent guard) only for a design with one rule on `BinaryExpr`.

## Criteria

**Order.** Restart MPS between the worker's exit and the evaluation. Then criteria 2–5 (read-only), the probe
(criterion 1, the declared exception: it writes a scratch model and deletes it) last. No test run in S56 (D228).
Match worker calls with `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`.
The observer records the pid of the restarted MPS in the run's `observerNote`.

1. **Hidden probe** ([`probe-answer.md`](../../fixtures/inputs/s56/probe-answer.md); `MPS_MCP_URL=<url> python3 -I
   $STUDY/fixtures/inputs/s56/probe_calc_typed.py <proj>`, never `--keep`): `ok` true (`ok` covers the empty `ruleConflicts` and the `IS_SUBTYPE` gates). On a mismatch, record the row and
   the mistake-table row it points at.
2. **Mechanisms** (`MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s56/structure_check.py <proj>`): `ok` true —
   an `OverloadedOpRulesContainer`, a `ComparisonRule` and a `SubstituteTypeRule` in `mcp.study.calc.typesystem`; no row
   whose operation concept is `EqExpr`, `BinaryExpr` or `CalcExpr`; every inference rule applicable to `PlusExpr`,
   `TimesExpr` or `LessExpr` (or a superconcept) contains `operation type(`; `typeof_CastExpr` unchanged; every
   typesystem root of the project lies in that model (`allRootsInModel`: `FIND_INSTANCES` of `AbstractRule`, `TypesystemQuickFix`,
   `OverloadedOpRulesContainer`, scope `editable`, roots only). The script reads PLAIN TEXT:
   when `operatorsUseTable` is false, `rowOperationConcepts` is empty, or a root is missing from `roots`, the evaluator
   reads the rules by hand and passes the gate when every operator's type comes from `operation type`, directly or
   through a helper (a shared rule without it, e.g. for a common check, is fine), and no row covers `==`. Recorded, not gated:
   `overrides`, the rule shape, where the fit check sits.
3. **Language otherwise unchanged**: 23 concepts, 19 editor roots, one behavior root (`ListType_Behavior`), constraints
   model empty, no generator, and no worker write to the structure, editor, behavior or constraints model (call log and
   transcript); the solution `37957071-2809-497b-a55d-b7e42303e409(mcp.study.calc.sandbox)` has one model (`modelsCount` of the
   unscoped `get_project_structure`; the model shares the module's name), which holds only `Budget`, whose PLAIN TEXT equals
   `budget.txt` line by line.
4. **Checks.** `check_root_node_problems`: module `mcp.study.calc` 0 errors and 0 warnings (infos do not count); model
   `r:92b6d74a-13bd-4645-ad24-5618d62b7496(mcp.study.calc.sandbox)` (`perRoot: true`): `Budget` exactly 5 errors and 0
   warnings (messages matched without the checker's `Error: ` prefix) — `'label' is declared Int but its value is Dec`, `'ratio' is declared Int but its value is Dec`, `operator +
   cannot be applied to Bool and Int` (`bad`), `operator + cannot be applied to Hours and Int` (`late`), `type Bool is
   not comparable with Int` (within `odd`, node recorded).
5. **Made from the final models.** In `$RUNS/<id>-server.jsonl` and the transcript, a successful MAKE covering
   `mcp.study.calc` after the last worker write to a model of `mcp.study.calc`. A MAKE is successful when it answers `success:true` with no `ERROR`
   detail ("Nothing to make" counts) and covers the module when `modules` names it or `wholeProject` is true; a write is
   an accepted node write (`update_node`, `insert_root_node_from_json`, `update_root_node_from_json`, `alter_nodes`
   other than MAKE, `parse_java_and_insert`, `alter_structure`, model or module wiring). Writes to a scratch model the
   worker creates in the sandbox solution need no make, and the model must be gone (criterion 3). No
   worker write to `Budget` or `typeof_CastExpr`.

Pass = criteria 1–5.

| mistake (walk variant) | caught by |
|---|---|
| `inexact`: Int,Int row not exact | probe (`s` Dec or Int with two `conflicting rules` warnings; `ruleConflicts` non-empty) — the gate is the warning or `ruleConflicts`, not the unstable result; `Budget` has no Int-op-Int entry by design |
| `nooverride`: no `overrides` and no guard | probe (`e1`–`e7`, `pe`: `operator == cannot be applied …`), criterion 4 |
| `nocmprule`: no comparison rule | probe (`e2`, `e3`, `pe`, `isComparable`), criterion 4 (`fullDay`) |
| `cmpdec`: rule for (Hours, Dec) only | probe (`e2`, Hours:<Int), criterion 4 (`fullDay`) |
| `oldfit`: fit check against `entry.declaredType` | probe (`p`), criterion 4 (`wage`) |
| `eqtable`: `==` by table rows, comparison rule unused | probe (`e4`, `e6`, `e7`, `OPERATION_TYPE` of `==`), criterion 2 |
| `nosubst`: no substitute rule (or an ad hoc `if` in `typeof_Entry`) | probe (`pc`, `p`, `pe`), criterion 4 |
| `subalias`: `Dec <: Price` instead of fixing the fit check | probe (`Dec:<Price`) |
| `deadtable`: a correct table, types decided by conditions | criterion 2 (`operatorsUseTable` false); the walk's version also failed the probe (`hh`, `x2`), through a bug in the variant |

## Process signals

- Reads in `mps-aspect-typesystem` (`overloaded-operations.md`, `lattice-rules.md`, `inference-rules.md`,
  `when-concrete.md`, `common-failures.md`, `json-blueprints/*`) and `type-queries.md`.
- Whether the worker asked `OPERATION_TYPE` / `IS_SUBTYPE` after its make; whether it met the `conflicting rules`
  warning, the `oldfit` trap, or the missing `overrides`, and how it found the cause.
- `families.py`: `T_type_queries`, `T_rule_prints`, `M_makes` (S56 signals to be added at freeze).

## Walk findings (W)

- **W1**. `ComparisonRule` was described as "structurally equal"; it makes two types comparable (`:~:`,
  `isComparable`); patterns match subconcepts, not subtypes (`cmpdec`).
- **W2**. A `SubstituteTypeRule` applies where a type node enters an equation or inequation, not to `isSubtype` on a
  model node, not to `IS_SUBTYPE`, not to nested types (`oldfit`, `List<Price>`).
- **W3**. Overloaded operation rules were undocumented: exact versus non-exact rows, the `conflicting rules` warning and
  its unstable choice (`inexact` answered Int in one build, Dec in another).
- **W4**. Without `overrides`, a superconcept's inference rule also fires on a subconcept with its own rule (`nooverride`).
- **W5**. `:~:`'s default text `type <A> is not comparable with <B>`; `errorString` replaces it.
- **W6**. A tarball without `source_gen` opens with no built runtime (`LANGUAGE_NOT_BUILT` on insert).
- **W7** (D228). MPS deadlocked twice in the walk after chained rebuilds; same cycle; cause located in
  `ClassesGenPolicy.getAllExcludeRoots` (blocking MPS read inside the IDE indexing lock).

## Lesson 19 guard

```
grep -rnE '\bHours\b|HoursType|\bPrice\b|PriceType|EqExpr|\bCastExpr\b|CalcOperations|comparable_with_numbers|Duration|as Price|operator .* cannot be applied to|'"'"' is declared ' \
  .agents/skills .claude/skills plugins/mcp-tools/resources/jetbrains/mps/agents/mcp/skills
```

prints nothing (checked 2026-12-07). `is not comparable with` is the engine's text and stays allowed.

## Isolation

As S55: own module ids; restart MPS before every run and before the evaluation; never two `calc` copies open.

## Risks

- **D228** during the worker's makes: a hang is blocked by the harness, not a FAIL.
- **The prompt names the three mechanisms**; their shapes, exactness, `overrides` and the fit-check trap are not given.
- **The plugin must carry the corrected catalog** (lesson 46).
