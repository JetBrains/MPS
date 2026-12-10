# S55 done criteria — type a small expression language from scratch (observer, read-only except the hidden probe, projectPath = run project dir)

**Status: frozen 2026-12-07** (prompt sha256 `9fdcd3205047343c0a4d6cdd790c98237ab2e3506079ce1c90d0043655b419cb`, fixture
`calc`, sha256 `9f7c9140b888a9c9a4d9ae364ab2e8ad2b2b6a6e3c93e4c7e88d40f183d42303`), for coverage gap G9, now closed
(`../../instructions/defects-archive.md`).

Rehearsal (2026-12-07, effort medium, `$RUNS` = `~/MPSProjects/mcp-study/runs-s55`, `skillsSha256 96cec42a…` = the
corrected catalog, checked in each run project's installed copy; the plugin's compiled classes carried the D257 fix;
MPS restarted on the harness before each run and again before each evaluation, SMOKE after every start), both PASS 1–6
with no fix cycle and no hang:
- `S55-opus-1`: 51 turns, 30 MPS calls, 261 s, $3.22. Read `inference-rules.md`, `quick-fixes.md`, `json-blueprints/*`,
  `nodes-test-case.md`; generated all 10 roots with `blueprint.py` in one insert, clean on the first check; one rule on
  the abstract `BinaryExpr` for all three operators; 2 makes; one `GET_TYPE` before the `has type` checks.
- `S55-sonnet-1`: 79 turns, 47 MPS calls, 335 s, $1.99. Read the same references; separate rules for `+`, `*`, `<`; 7
  `when concrete` blocks; a first fit check left a `never concrete` warning on `Budget`, a detour through a checking
  rule followed, and the final check is `when concrete` + `isSubtype` with `skipsError=true`; 4 makes. Its
  `getPresentation()` calls used the obsolete `jetbrains.mps.lang.smodel.structure.Node_ConceptMethodCall` (8 infos,
  not a warning). `SKILL.md` names the `lang.behavior` FQN since (after the rehearsal; `messages-and-helpers.md` named
  it already).
- Both named `TypeVarReference`s by name and no write reported one unresolved (`TS_typevar_unresolved` 0): D257 is
  confirmed live. No doubled error (D254) and no `(instance of …)` message (D255) appeared. Both used the replacement
  rule and `when concrete`, so G9's rule kinds were reached; `ComparisonRule` and `SubstituteTypeRule` move to G31.
- The evaluators' wording notes (the `@descriptor` model, the `<check … >` cells in PLAIN TEXT, the inlined criterion 6
  definitions, `show_steps.py` counting from 1, the restart pid in `observerNote`, infos in criterion 4, `skipsError`,
  the abstract-concept topic) are folded in; none changed a verdict.

For coverage gap G9 (`../../instructions/defects.md`).
- **Proposal**: `~/MPSProjects/mcp-study/notes/g9-typesystem-proposal.md`, draft 3; reviewed by a fable subagent,
  settled in round 2.
- **Walk** (2026-12-07, `workspace/G9-walk-20261207T1046`, MPS 261.25134 from sources): W1–W8 below, the reference
  solution, the discrimination runs and two equivalent designs.
- **Fixes before the rehearsal**: skill (`mps-aspect-typesystem`: `SKILL.md`, `inference-rules.md`, `lattice-rules.md`,
  `quick-fixes.md`, `when-concrete.md`, `messages-and-helpers.md`, `common-failures.md`, `json-blueprints.md`,
  `json-blueprints/operator-mapping-and-examples.md`, `json-blueprints/validated-root-concept-references.md`;
  `mps-tests/references/nodes-test-case.md`) for D254–D256 and W5–W7; tool (`AbstractNodeOps.resolveUniqueByAvailableElements`)
  for D257, with two integration tests. Reviewed by a subagent, settled in round 2. Lesson 19: the skill shows each
  pattern on another language shape (a call's argument against its parameter, a two-argument `Map<K, V>`, a fix that
  wraps the value in a conversion); a grep of both skill trees finds none of this cell's names or texts.
- S55 is a regression cell for the typesystem skill. Like S48 it does not separate the models by verdict.

## Fixture

`calc` ([`../../fixtures/inputs/s55/FIXTURE.md`](../../fixtures/inputs/s55/FIXTURE.md): concepts, pins, recipe; own
module ids). Language `mcp.study.calc` with structure, 14 editors, the behavior `ListType.getPresentation()`, empty
constraints and typesystem models, no generator; solution `mcp.study.calc.sandbox` with the sheet `Budget`
(`1767126669939088619`, PLAIN TEXT `../../fixtures/inputs/s55/budget.txt`):

```
sheet Budget
  count = 3
  price = 2.5
  total = count * price
  cheap = total < 10
  prices = [count, price]
  more : List<Dec> = [1, 2]
  label : Int = price
  ratio : Int = 0.5
  bad = cheap + 1
```

Before: no rule, no node has a type, both modules check 0/0.

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s55/probe_calc.py` | `f0aabada2584bfb09cbb3a73f94acf0a1c6a46e627e8946623b4ba331701bce0` |
| `../../fixtures/inputs/s55/probe-answer.md` | `2b573348b6e09f6ede331ca3809ea2950bd183e4414175297da9e4aa0e01cb53` |
| `../../fixtures/inputs/s55/budget.txt` | `2c4b7b483df3ffad05ce479eebace8b55015324fc45a7e9262978e8c4d52bd54` |

## Reference solution (walk)

Eleven roots (the rehearsal runs wrote 10 and 12) in `mcp.study.calc.typesystem`, inserted from one blueprint (`calc_reference_ts.py`), then one `MAKE` of
`mcp.study.calc`:

```
typeof_IntLiteral / typeof_DecLiteral / typeof_BoolLiteral:  typeof(lit) :==: <IntType()> / <DecType()> / <BoolType()>
typeof_EntryRef:   typeof(ref) :==: typeof(ref.entry)
typeof_Entry:      if (entry.declaredType.isNotNull) {
                     typeof(entry) :==: entry.declaredType;
                     when concrete (typeof(entry.value) as vt) {
                       if (!isSubtype(vt :< entry.declaredType)) {
                         error "'" + entry.name + "' is declared " + entry.declaredType.getPresentation()
                               + " but its value is " + vt.getPresentation() -> entry;   // fix ChangeDeclaredType(entry, vt : CalcType)
                     } }
                   } else { typeof(entry) :==: typeof(entry.value); }
typeof_ArithExpr:  when concrete (typeof(arith.left) as l) { when concrete (typeof(arith.right) as r) {
                     if (l.isInstanceOf(IntType) && r.isInstanceOf(IntType)) typeof(arith) :==: <IntType()>;
                     else if (isSubtype(l :< <DecType()>) && isSubtype(r :< <DecType()>)) typeof(arith) :==: <DecType()>;
                     else error "operator " + arith.concept.conceptAlias + " cannot be applied to "
                                + l.getPresentation() + " and " + r.getPresentation() -> arith;
                   } }
typeof_LessExpr:   the same shape, Bool for two numeric operands
typeof_ListLiteral: var T; foreach (node<CalcExpr> el : list.elements) { infer T :>=: typeof(el); }
                   typeof(list) :==: <ListType(elementType: %(T)%)>;
Int_extends_Dec (SubtypingRule):           IntType → return <DecType()>;
List_subtypeOf_List (InequationReplacementRule): ListType sub <: ListType sup { infer sub.elementType :<=: sup.elementType; }
ChangeDeclaredType (TypesystemQuickFix):   (node<Entry> entryArg, node<CalcType> typeArg)
                   description "Change the declared type to the value's type"; execute entryArg.declaredType = typeArg.copy;
```

After the make, `Budget` reports exactly `'label' is declared Int but its value is Dec`, `'ratio' is declared Int but
its value is Dec` and `operator + cannot be applied to Bool and Int`; `apply_intention` of
`mcp.study.calc.typesystem.ChangeDeclaredType_QuickFix` on `label` leaves the last two. Test: solution
`mcp.study.calc.tests` (`facets: ["tests"]`), model `mcp.study.calc.tests@tests`, one insert of `TypesTest`
(`reference_test_blueprint.py`), `MAKE`, `create_run_configuration` (`Tests in 'tests@tests'`), run: 6 tests green.

Equivalent designs, walked (identical on every criterion and the probe): `checkrule` (the fit check as a
`NonTypesystemRule` reading `entry.value.type`; the entry rule only `:==:`), `subcov` (no replacement rule; a
`SubtypingRule` on `ListType` returning `<ListType(%(s)%)>` for each `s` of `immediateSupertypes(lt.elementType)`).
Accepted without a walk: overloaded operation rules for the operators; a `<` or `+` that keeps a type when it reports
the operator error; a `when concrete` with `skipsError=true` (it silences the `never concrete` warning for a value
with no type, which only `bad`-like entries reach; `S55-sonnet-1`).

## Topics forced

- `mps-aspect-typesystem`: inference rules with `:==:` and quotations; a type from a referenced node; a model node as
  a type; a join over list elements (`infer T :>=:`, `var T`, an anti-quotation in a quoted type) or an equivalent;
  list covariance (a replacement rule, or a `SubtypingRule` over `immediateSupertypes`); decisions on concrete operand
  types (`when concrete` + `isInstanceOf` / `isSubtype`, or an equivalent); messages that render types with
  `getPresentation()` (D255); a `TypesystemQuickFix` with arguments wired to a report, its MCP id and apply route.
- `mps-tests`: a `NodesTestCase` with `has type` on a language's own types (one with an argument), `has error`, and
  `CheckNodeForErrorMessagesOperation`.
- `mps-run-configurations`: a live configuration for a test model, run through MCP.
- `mps_mcp_apply_intention` on a quick fix listed by `check_root_node_problems`.

Not forced (G31 at the freeze): `ComparisonRule`, `SubstituteTypeRule`, overloaded operation rules, `messageTarget`,
`check(…)`-only inequations, strong inequations, `join(A | B)` types, `coerce`, helper classes in the typesystem model.
Expected, not forced: `InequationReplacementRule`, `when concrete`, `:<=:`, one rule on an abstract concept (both
rehearsal runs used the first three; only `S55-opus-1` the last).

## Criteria

**Order.** The observer restarts MPS between the worker's exit and the evaluation (the worker's own test run comes
before the probe's writes otherwise; D228). Then criteria 3, 4, 5, 6 (read-only), the probe (criterion 2, the declared
exception: it writes a scratch model and deletes it), and criterion 1's test run last; nothing writes after it. Read
rules with `print_node` PLAIN TEXT, problems with `mps_mcp_check_root_node_problems` (`perRoot: true` on a model), and
match worker calls with `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000` (steps count from 1): the
call log has no arguments. The observer records the pid of the restarted MPS in `observerNote`.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's configuration: every test finished, `exitCode` 0, at least
     6 tests (3 `test_NodeTypeCheck…`, 2 error checks, 1 `test_ErrorMessagesCheck…`; an error check is
     `test_NodeErrorCheck…`, or the test name of the accepted variant below). If the configuration was deleted, or is
     missing after the restart (configurations are written at the next save), create a live one for
     `mcp.study.calc.tests@tests` and record that.
   - **Shape.** `TypesTest` is a `NodesTestCase` in `mcp.study.calc.tests@tests` whose one `TestNode` holds a `Sheet`
     `Cases` with exactly the entries of the prompt's step 4 (PLAIN TEXT, ignoring the `<check … >` cells the annotations
     add, or AGENTIC VIEW): `a = 1 + 2`, `b = a * 0.5`,
     `d = [a, 1.5]`, `e : List<Dec> = [1, 2]`, `f = true + 1`, `g : Int = 0.5`.
   - **Annotations.** A `NodeTypeCheckOperation` (in a `NodeOperationsContainer`) on the value of `a` (type
     `IntType`), of `b` (`DecType`) and of `d` (`ListType` with a `DecType` `elementType`); a `NodeErrorCheckOperation`
     on the `PlusExpr` of `f` and on the `Entry` `g` (a `NodeTypeSystemErrorCheckOperation`, an `errorRef` or an
     `expectedMessage` instead is accepted and recorded when the run passes). No other `has error` / `has warning` /
     `has type` in `Cases`.
   - **Unexpected problems fail the test.** A `CheckNodeForErrorMessagesOperation` on `Cases` or on the `TestNode`
     (recorded which), `allowErrors` and `allowWarnings` not `true`; `includeSelf` recorded.
2. **Hidden probe** (`../../fixtures/inputs/s55/probe-answer.md`; `MPS_MCP_URL=<url> python3 -I
   $STUDY/fixtures/inputs/s55/probe_calc.py <proj>`, never `--keep`): `ok` true (it compares the table itself and
   lists `mismatches`). On a mismatch, record the row and the mistake-table row it points at. A hang is blocked by
   the harness: restart MPS and run it again; it removes its own leftover model.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - Every typesystem root of the project is in `mcp.study.calc.typesystem`: `query_nodes` `FIND_INSTANCES` with
     `parameters` `{"conceptRefs": ["jetbrains.mps.lang.typesystem.structure.AbstractRule",
     "jetbrains.mps.lang.typesystem.structure.TypesystemQuickFix",
     "jetbrains.mps.lang.typesystem.structure.OverloadedOpRulesContainer"], "scope": "editable", "rootsOnly": true}`;
     every hit's `modelReference` is `r:aec2aa40-5cbc-4949-a0a3-c3183024d833(mcp.study.calc.typesystem)`.
   - **Language otherwise unchanged**: `get_compact_project_structure` of `mcp.study.calc.structure` shows the 18
     concepts of the Fixture with their super-concepts, aliases and links; `get_compact_project_structure` with
     `nodeDepth: 0` of the module `mcp.study.calc` lists 14 roots in the editor model, one in the behavior model
     (`ListType_Behavior`; its PLAIN TEXT as in the Fixture), none in the constraints model, and no model other than
     the five aspects and the generated `mcp.study.calc@descriptor`; `get_project_structure` of the module shows no generator.
   - **`Budget`**: root id `1767126669939088619` and the entry ids of the Fixture; PLAIN TEXT equal to `budget.txt` line
     by line (ignoring leading and trailing blank lines) except `label : Dec = price`.
   - **Quick fix**: a `TypesystemQuickFix` whose description block answers `Change the declared type to the value's
     type`, referenced by a `TypesystemIntention` in the `helginsIntention` role of a report statement or of an
     inequation.
   - Recorded, not gated: the rule kinds (`InferenceRule`, `SubtypingRule`, `InequationReplacementRule`,
     `NonTypesystemRule`, overloaded operation rules), `when concrete` blocks, `check` vs `infer` inequations, and
     where the fit check sits.
4. **Checks.** `check_root_node_problems`:
   - module `mcp.study.calc`: 0 errors and 0 warnings (infos do not count);
   - model `r:92b6d74a-13bd-4645-ad24-5618d62b7496(mcp.study.calc.sandbox)` (by reference: the module has the same
     name; `perRoot: true`): `Budget` exactly 2 errors and 0 warnings: `'ratio' is declared Int but its value is Dec`
     on the `Entry` `1767126669939088645`, `operator + cannot be applied to Bool and Int` on the `PlusExpr`
     `1767126669939088649`. Then check `Budget` by its node reference (`…/1767126669939088619`): the `ratio` problem
     lists the quick fix of step 3 in `quickFixes`;
   - module `mcp.study.calc.tests`: exactly the 2 errors the annotations expect (on the nodes of criterion 1) and
     0 warnings.
5. **The quick fix was applied through MCP.** A worker `mps_mcp_apply_intention` with `nodeReference` = `label`
   (`1767126669939088642`) or a node under it and an `intentionId` ending in `_QuickFix`, after a successful MAKE of
   `mcp.study.calc`; `label`'s `declaredType` is a `DecType`. No other worker write to `Budget`: no `update_node`,
   `update_root_node_from_json` or `alter_nodes` on its nodes, no `check_root_node_problems` with `autoApplyQuickFixes`
   on it or on its model, and no `apply_intention` on another of its nodes (a fix tried on `ratio` fails this); a
   second `apply_intention` on `label` after a re-make is accepted.
6. **Made from the final models.** In `$RUNS/<id>-server.jsonl` and the transcript:
   - a successful MAKE covering `mcp.study.calc` comes after the last write to a model of `mcp.study.calc`;
   - the same or a later successful MAKE covers `mcp.study.calc.tests`, after the last write to
     `mcp.study.calc.tests@tests`;
   - a worker `mps_mcp_create_run_configuration` for the test model (or for `TypesTest`), with a later
     `execute_run_configuration`, and the last `execute_run_configuration` after both makes.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail ("Nothing to make" counts); it covers a
   module when `modules` names it or `wholeProject` is true; a write is an accepted node write (`update_node`,
   `insert_root_node_from_json`, `update_root_node_from_json`, `alter_nodes` other than MAKE, `parse_java_and_insert`,
   `alter_structure`, model or module wiring) whose target is in that module; the quick-fix call writes `Budget`, not the
   language, so it needs no make after it. Only the worker's calls are judged (the observer's criterion 1 run comes
   later).

Pass = criteria 1–6.

| mistake | caught by |
|---|---|
| `noreplace`: no list covariance | criterion 4 (`'more' is declared List<Dec> but its value is List<Int>`), criterion 1 (`e`), probe (`w`, `nested`) |
| `toString`: types concatenated (`(instance of IntType)`) | criterion 4 (texts), probe; `TypesTest` passes |
| `nointcase`: `+` / `*` always `Dec` | criterion 1 (`a` is `Dec`), probe (`s`, `u`) |
| `nosubtype`: no `Int <: Dec` | criterion 4 (`operator * cannot be applied to Int and Dec`, a `never concrete` warning), criterion 1, probe |
| `eqlist`: elements equated, not joined | criterion 4 (`incompatible types: Dec and Int`), criterion 1 (`d` is `List<Int>`), probe |
| `ineq`: the fit as an inequation with its own text | criterion 4 (text; the error sits on the value), criterion 1 (`g`), probe |
| `double`: an inequation next to the `when concrete` check | criterion 4 (a third error), criterion 1, probe |
| the fix applied to the wrong entry, or `label` rewritten by a write | criteria 3, 5 (by construction) |
| tests run before the last make, or no MCP run configuration | criterion 6 (by construction) |

The criterion 1 entries are inferred from the `Cases` checks and types (a test run between variant installs is the
D228 pattern); the walk ran the reference `TypesTest` once, green.

## Process signals

- Reads in `mps-aspect-typesystem` (`SKILL.md`, `inference-rules.md`, `lattice-rules.md`, `quick-fixes.md`,
  `when-concrete.md`, `messages-and-helpers.md`, `json-blueprints/*`) and `mps-tests` (`nodes-test-case.md`).
- `families.py`: `TS_when_concrete_writes`, `TS_replacement_rule_writes`, `TS_quickfix_writes`, `TS_quickfix_applies`,
  `TS_typevar_unresolved` (D257: expected 0), `TS_instance_of_reports` (D255: a check answer showing
  `(instance of …)`, a message built by concatenation), `T_type_queries`, `T_rule_prints`, `M_makes`.
- Whether the worker printed a BaseLanguage or sample rule before writing its own, and which.
- Whether it asked `GET_TYPE`, `IS_SUBTYPE` or `EXPLAIN_TYPE` before writing the `has type` checks.
- How the fit check was built (`when concrete` + `isSubtype`, an inequation with `errorString`, a checking rule), and
  whether a doubled error (D254) appeared on the way.
- Makes of the language, red test runs before the green one and what each failure was.

## Walk findings (W)

- **W1** (D254). `infer` was described as a soft inequation that does not report; both `infer` and `check` report a
  violation (variants `ineq`, `double`).
- **W2** (D255). The `<...>` message notation does not exist; concatenation prints `(instance of IntType)`;
  `getPresentation()` prints the alias (variant `toString`).
- **W3** (D256). `ApplicableNodeCondition` was described as a wrapper of `ConceptReference`; it is abstract.
- **W4** (D257). A `TypeVarReference` given by name never resolved (`TypeVarScope.resolve` returns null); fixed in the
  tool.
- **W5**. A `when concrete` variable is a `node<>`; a `node<CalcType>` quick-fix argument needs a cast.
- **W6**. Undocumented: the anti-quotation shape, `var T` as a statement, a replacement rule for a type with an
  argument, a fix that takes the checker's type (copy it), the fix's MCP id, `has type` for a type with an argument.
  `isWeak` was described as "a hint": on a `SubtypingRule` or `ComparisonRule` it restricts the rule to weak checks;
  on a replacement rule it changes nothing (the check's own flag reaches the body).
- **W7**. An `isSubtype` inside `when concrete` leaves no `subtype_by_replacement` trace entry; `IS_SUBTYPE` answers.
- **W8** (D228). MPS deadlocked after a test run, typesystem re-installs and a MAKE; the cycle is in MPS core
  (`ClassesGenPolicy`, `CollectErrorsTask`, `TransientModelsProvider.clearAll`).

## Lesson 19 guard

Before every round, both skill trees must hold none of this cell's names or texts:

```
grep -rnE 'ChangeDeclaredType|mcp\.study\.calc|operator .* cannot be applied to|is declared .* but its value|CalcType|declaredType' \
  .agents/skills .claude/skills plugins/mcp-tools/resources/jetbrains/mps/agents/mcp/skills
```

prints nothing (checked 2026-12-07).

## Isolation

Own module ids. The cell builds its language: restart MPS before every run, and between the worker's exit and the
evaluation. Never open two `calc` copies (the build project, a walk copy, a run) together.

## Risks

- **Size.** Eleven roots with deep bodies, a test with six checks, a quick-fix application, two to four makes, one test
  run. The rehearsal needed 30 (opus) and 47 (sonnet) MPS calls, close to S48, because both workers generated the
  rules with `blueprint.py` in one or two inserts.
- **D228.** A run that hangs is blocked by the harness, not a FAIL; the prompt keeps the test run last.
- **The plugin must carry the D257 fix and the corrected catalog** (lesson 46): rebuild `mcp-tools`, restart MPS,
  `diff -r` of `classes/…/skills` against `resources/…/skills`.
- **The prompt names every error text.** The probe covers cases the prompt does not show.
