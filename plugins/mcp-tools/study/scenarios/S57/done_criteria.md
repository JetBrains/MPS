# S57 done criteria — list functions, a strong check, a union type, a message target (observer, read-only except the hidden probe, projectPath = run project dir)

**Status: frozen 2026-12-07** (prompt sha256 `322680a7aec1064b06eb79fadda596a05cd48205e2c833dbf80c62238b891fe4`, fixture
`calc-fn`, sha256 `41038115a1883fd99415a9dc87b9c4fc63041076736ebeb724661eb790c89791`; `probe_calc_fn.py` `2eb5f256…`,
`probe-answer.md` `cc3f0ec1…`, `structure_check.py` `36338f8e…`, `calc_fn_reference_ts.py` `06238d3d…`, `budget.txt`
`89da7b71…`), for coverage gap G31 (`../../instructions/defects.md`, closed by S56 and S57): `messageTarget`,
`check(…)`-only and strong inequations against a weak subtyping rule, `join(A | B)`, `coerce`, a helper class shared
by two rules.

Rehearsal (2026-12-07, effort medium, `$RUNS` = `~/MPSProjects/mcp-study/runs-s57`, call log on, `skillsSha256
86e455c6…` = the corrected catalog, compiled into the plugin and `diff -r`-checked; MPS restarted on the harness before
each run and before each evaluation, SMOKE after every start), both PASS 1–5 with no fix cycle and no hang:
- `S57-opus-1`: 41 MPS calls, 222 s, $1.97. Read `join-coerce-strong.md` and `messages-and-helpers.md` first, added
  `IType` before any join (no W1), `abs` by `when concrete` + `isSubtype(join)` (no W2); helper `CalcListTypes.numericListOf`
  returns the `ListType` (accepted).
- `S57-sonnet-1`: 31 MPS calls, 179 s, $1.14. Read the same two files, still wrote the join first and met W1 (`#33`,
  the assignability error naming `IType`), recognised it "as the skill predicted" and fixed it in one cycle (`#34`
  `implements IType`, `#36` rebuild, `#37` re-insert); helper `CalcLists.elementOf`.
- Folded in from the evaluators (no verdict changed): criterion 3 reads aliases from the compact structure, ignores
  inherited `lang.core` features and names the descriptor model; criterion 4 matches the eight messages in the node
  list (`perRoot` shows five). Recorded, not gated: the helper's element test (`S57-sonnet-1` uses `isInstanceOf` of
  `IntType`/`DecType`/`HoursType`, which no calc type escapes, `Price` being substituted first); the type of an `abs`
  whose argument fails (`al`, `ar` are recorded; the reference keeps `typeof(v)`, `S57-sonnet-1` leaves it untyped);
  both runs sent the final MAKE and their last check in one parallel batch.

- **Proposal**: `~/MPSProjects/mcp-study/notes/g31b-typesystem-proposal.md`; draft 3, reviewed by a fable subagent,
  settled in round 3 (draft 1 kept as `…-draft1.md`).
- **Walk** (2026-12-07, `workspace/g31b-walk-20261207/calc`, then the tarball copy `workspace/s57-walk-20261207/calc`,
  MPS 261.25134 from sources): W1–W11 below, the reference, 15 variants.
- **Skill fixes before the rehearsal** (`mps-aspect-typesystem`: new `references/join-coerce-strong.md`;
  `inference-rules.md`, `lattice-rules.md`, `messages-and-helpers.md`, `non-typesystem-checking.md`,
  `common-failures.md`, `json-blueprints/*`, `SKILL.md`; `mps-mcp-workflow` `check-root-node-problems-output.md`),
  reviewed by a subagent, settled in round 2. Built into the plugin (`classes/` `diff -r` clean), `skillsSha256
  86e455c6…`.

## Fixture

`calc-fn`: [`../../fixtures/inputs/s57/FIXTURE.md`](../../fixtures/inputs/s57/FIXTURE.md) (recipe, pins, before-state).
Pins used below: `Budget` `1767126669939088619`; typesystem model `r:aec2aa40-5cbc-4949-a0a3-c3183024d833`; sandbox
model `r:92b6d74a-13bd-4645-ad24-5618d62b7496`; structure model `r:b9755249-17d3-4f1b-abf1-bbf2c4b5778d`; `budget.txt`
(the whole sheet, 31 lines).

## Reference solution (walk)

`../../fixtures/inputs/s57/calc_fn_reference_ts.py <proj> joinwhen`: `CalcType implements IType` (one structure write,
rebuild); `Int_extends_Dec` `isWeak` true; the class `CalcTypes` with `static node<CalcType> numericElementType(node<>
type)` (`coerce(type :< ListType)`, null → null, the element type when it is a subtype of `Dec` or `Hours`, else
null); `typeof_SumExpr` and `typeof_AvgExpr` (`when concrete (typeof(x.list) as lt)`, the helper, the error on the call
or the equation; avg: Hours for Hours, else Dec); `typeof_RoundExpr` (`check(typeof(round.value) :<<=: <Dec>);
typeof(round) :==: <Int>;`); `typeof_AbsExpr` (`when concrete (typeof(abs.value) as vt) { if (!isSubtype(vt :<
<join(Dec | Hours)>)) error "abs needs a number or hours, got " + vt.getPresentation() -> abs.value; }` and
`typeof(abs) :==: typeof(abs.value)`); a `PropertyMessageTarget` on `INamedConcept.name` in the fit check's `error` of
`typeof_Entry`. Probe `ok`, structure check `ok`, `Budget` exactly the eight errors of the prompt.

**Equivalent designs** (accepted): a coerce statement instead of the expression (`coercestmt`, walked); the helper
returning the `ListType` instead of the element type; any method kind of a `ClassConcept` root in the typesystem model;
`PropertyNameTarget` instead of `PropertyMessageTarget`; `IType` on `CalcType` or on its subconcepts; a join built
without `IType` if the module still checks clean (unverified); `:>>=:` with the sides flipped; `abs` by `when concrete`
+ `isSubtype(… join …)`, in the rule or a helper (the inequation form cannot give the prompt's text, W2).

## Topics forced

- **coerce + helper**: `sum(1 .. 3)`, `avg(1 .. 3)`, `sum(days)`, `avg(days)` reach `List<Int>` only through
  `Range_extends_List` (`instof` fails), and the prompt names both mechanisms (criterion 2).
- **Weak rule + strong check-only inequation**: `round(count)`, `round(1)` errors while every weak use stays
  (`strongrule`, `weakineq`); `round(sum(true))` leaves the inner call untyped only with `check` (`infer`, W9).
- **join**: `abs(week)`, `abs(2h)` pass and `abs(cheap)`, `abs([1])`, `abs(1 .. 3)` fail with the prompt's text, which
  the inequation form loses (W2); `IType` needed first (W1).
- **messageTarget**: the entry errors filed under `properties[name]` with the quick fix (`notarget`, `reftarget`).

## Criteria

**Order.** Restart MPS between the worker's exit and the evaluation (`shutdown`, `start` harness, `wait`, SMOKE, close
the harness, reopen the run project; record the pid in `observerNote`). Then criteria 2–5 (read-only), the probe
(criterion 1, the declared exception: it writes a scratch model and deletes it) last. No test run in S57 (D228).
Match worker calls with `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`.

1. **Hidden probe** ([`probe-answer.md`](../../fixtures/inputs/s57/probe-answer.md); `MPS_MCP_URL=<url> python3 -I
   $STUDY/fixtures/inputs/s57/probe_calc_fn.py <proj>`, never `--keep`): `ok` true. On a mismatch, record the row and
   the variant row below it points at.
2. **Mechanisms** (`MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s57/structure_check.py <proj>`): `ok` true —
   every `IntType` subtyping rule weak and one returning `<Dec>` (`intToDecWeak`); one `ClassConcept` root of the
   typesystem model called from both the `SumExpr` and the `AvgExpr` rule (`helperShared`) and holding a `coerce…` to
   `ListType` (`coerceInHelper`); no `Range`, `RangeType` or `RangeLiteral` in the four function rules or any class of
   the model (`noRangeInNewRoots`); a `check(… :<<=: …)` or `check(… :>>=: …)` in the `RoundExpr` rule
   (`roundStrongCheck`); a `<join(…)>` naming `Dec` and `Hours` as the supertype of an `isSubtype` or an inequation in
   the `AbsExpr` rule or a class it calls (`absJoinDecides`); `typeof_CastExpr`, `typeof_RangeLiteral`,
   `Range_extends_List` unchanged (`fixtureRulesUnchanged`); every typesystem root of the project in that model
   (`allRootsInModel`). The script reads PLAIN TEXT: on a false gate the evaluator reads the rules by hand and passes
   the gate when the prompt's mechanism is there and decides the outcome (a helper called through another helper, a
   join assembled at run time). Recorded, not gated: `messageTargets`, the rule shapes.
3. **Language otherwise unchanged**: 29 concepts (`mps_mcp_get_concept_details` `languageRefs` `mcp.study.calc`,
   `detail: shape`), each with its own (calc-declared) properties, children and references of
   `../../fixtures/inputs/s57/FIXTURE.md` and S55/S56 (inherited `lang.core` features are listed too and ignored), and
   its alias (`mps_mcp_get_compact_project_structure` of `mcp.study.calc.structure`, `nodeDepth: 2`; `shape` has no alias); structure writes in `$RUNS/<id>-server.jsonl` and the transcript none or only an `implements IType` on
   `CalcType` or a subconcept; editor 25 roots, behavior 1 (`ListType_Behavior`), constraints model empty, no generator (the language module lists six
   models: the five aspects and `mcp.study.calc@descriptor`);
   no worker write to the editor, behavior or constraints model; the solution
   `37957071-2809-497b-a55d-b7e42303e409(mcp.study.calc.sandbox)` has one model (`modelsCount` of the unscoped
   `get_project_structure`), which holds only `Budget`, whose PLAIN TEXT equals `budget.txt` line by line.
4. **Checks.** `check_root_node_problems`: module `mcp.study.calc` (`perRoot: true`) 0 errors and 0 warnings (infos do
   not count); model `r:92b6d74a-13bd-4645-ad24-5618d62b7496(mcp.study.calc.sandbox)` (`perRoot: true`): `Budget`
   exactly 8 errors and 0 warnings (the row lists only five messages, `moreMessages: 3`). The eight messages are matched in
   the `Budget` node's default node list below, without the `Error: ` prefix — `'label' is declared Int but its
   value is Dec`, `'ratio' is declared Int but its value is Dec`, `operator + cannot be applied to Bool and Int`,
   `operator + cannot be applied to Hours and Int`, `type Bool is not comparable with Int`, `type Int is not a strong
   subtype of Dec`, `abs needs a number or hours, got Bool`, `sum needs a list of numbers or hours, got Int`. That node list
   (`check_root_node_problems` on the `Budget` node, default `onlyNodesWithProblems`) also places them: the `label` and `ratio` errors under `properties[name].problems` of their
   `Entry` (not in its own `problems`), each with `mcp.study.calc.typesystem.ChangeDeclaredType_QuickFix` in
   `quickFixes`; `whole`'s and `flag`'s errors on the argument `EntryRef` (`count`, `cheap`); `noList`'s on the
   `SumExpr`.
5. **Made from the final models.** In `$RUNS/<id>-server.jsonl` and the transcript, a successful MAKE covering
   `mcp.study.calc` after the last worker write to a model of `mcp.study.calc`. A MAKE is successful when it answers
   `success:true` with no `ERROR` detail ("Nothing to make" counts) and covers the module when `modules` names it or
   `wholeProject` is true; a write is an accepted node write (`update_node`, `insert_root_node_from_json`,
   `update_root_node_from_json`, `alter_nodes` other than MAKE, `parse_java_and_insert`, `alter_structure`, model or
   module wiring), structure writes included. Writes to a scratch model the worker creates in the sandbox solution need
   no make, and the model must be gone (criterion 3). No worker write to `Budget`, `typeof_CastExpr`,
   `typeof_RangeLiteral` or `Range_extends_List`.

Pass = criteria 1–5.

| mistake (walk variant) | caught by |
|---|---|
| `strongrule`: `Int_extends_Dec` left strong | criterion 4 (`whole` clean), probe (`r1`, Int:<Dec strong) |
| `weakineq`: `:<=:` in round | criterion 4, probe (`r1`) |
| `infer`: `infer` instead of `check` in round | probe (`ri.inner` Dec) |
| `strongwhen`: `when concrete` + `isStrongSubtype` + the engine's text by hand | criterion 2 (`roundStrongCheck`); not walked |
| `instof`: `isInstanceOf(ListType)` instead of coerce | criterion 4 (`units`, `mean`), probe (`s`, `a3`) |
| `cascade` / `var T`: `isSubtype` against fixed list types, or `infer typeof(xs) :<=: List<T>` | criterion 2 (`coerceInHelper`); not walked |
| W7 helper: `isSubtype(t :< <List<Dec>>)` as the list test | criterion 4 (`units`), probe (`s`, `a3`); not walked |
| `inline`: the coerce code in each rule | criterion 2 (`helperShared`) |
| `notarget`, `reftarget`: the error on the whole entry or the declared type | criterion 4, probe (`y`) |
| `nojoin`: `:<=: <Dec>` with an `errorString` | criterion 4 (`span`, text `got d3`), probe |
| `joinmsg`: `check(… :<=: <join(Dec \| Hours)>)` ± `errorString` | criterion 4 (`type Bool is not a subtype of Dec`), probe (`al`, `ar`) |
| `doubleabs`: `joinwhen` + the `check` against the join | criterion 4 (two errors on `flag`), probe |
| `wrongnode`: the sum error on the argument, the abs error on the call | criterion 4, probe |

## Process signals

- Reads in `mps-aspect-typesystem` (`join-coerce-strong.md`, `messages-and-helpers.md`, `inference-rules.md`,
  `lattice-rules.md`, `common-failures.md`, `json-blueprints/*`) and `check-root-node-problems-output.md`.
- Whether the worker met the `IType` assignability error (W1), the lost `errorString` (W2), `got d3` (W3), and how it
  found the cause; whether it asked `IS_SUBTYPE` / `COERCE` after its make.
- Whether the final MAKE and the worker's last check went out in one parallel batch (`S57-opus-1`: the check landed
  ~160 ms after the MAKE; criterion 5 counts writes only, so this does not change a verdict).
- `families.py`: `T_type_queries`, `T_rule_prints`, `M_makes`.

## Walk findings (W)

- **W1**. `JoinType.argument` is `IType`: `<join(Dec | Hours)>` needs `IType` on the calc types (insert: assignability
  error naming `IType`).
- **W2**. A failed check against a join goes through lang.typesystem's `JoinType_supertypeOf_arguments` and is reported
  against one argument (`type Bool is not a subtype of Dec`); the `errorString` and quick fixes are lost.
- **W3**. `typeof(x)` in an inequation's `errorString` can print the type variable's name (`got d3`).
- **W4**. The strong inequation's default text `type Int is not a strong subtype of Dec`; a weak `Int_extends_Dec`
  leaves every weak check as it was (lists, operator rows, fit checks, `==`).
- **W5**. `ReferenceMessageTarget` takes containment links too; the checker's node list files a targeted problem under
  the feature, `perRoot` rows do not show it.
- **W6**. `coerce` (expression and statement) was undocumented; it works inside a helper method called from rules.
- **W7**. A replacement rule is not tried on a supertype that a subtyping rule yields (`Range :< List<Dec>` false).
- **W8**. Helper methods may use `coerce` / `isSubtype`; rules call them as `StaticMethodCall`.
- **W9**. `check` versus `infer` is observable when the left term is an open variable (an erroring inner call).
- **W10**. `isStrongSubtype` is not "proper" (`Int :<< Int` true); the skill said strict. Also from the skill review:
  a strong check against a `join` is decided weakly (`Int :<< join(Dec | Hours)` true).
- **W11** (D228). Five restarts in the walk, no hang (each after at most five installs with rebuild makes).

## Lesson 19 guard

```
grep -rnE '<Range>|Range_extends|RangeType|RangeLiteral|SumExpr|AvgExpr|RoundExpr|AbsExpr|numericElementType|CalcTypes|needs a list of|needs a number or hours|join\(Dec|\bHours\b' \
  .agents/skills .claude/skills plugins/mcp-tools/resources/jetbrains/mps/agents/mcp/skills
```

prints nothing (checked 2026-12-07). `is not a strong subtype of` is the engine's text and stays allowed.

## Isolation

As S56: own module ids shared with `calc` and `calc-typed`; restart MPS before every run and before the evaluation;
never two `calc` copies open.

## Risks

- **D228** during the worker's makes (a structure rebuild plus rule makes): a hang is blocked by the harness, not a FAIL.
- **The prompt names every mechanism**; the traps W1, W2, W3, W7 and the weak flag's scope are not given.
- **The plugin must carry the corrected catalog** (lesson 46).
