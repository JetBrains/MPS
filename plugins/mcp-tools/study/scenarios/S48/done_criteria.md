# S48 done criteria — dataflow builders for a new loop and a new branch statement

**Status: frozen 2026-12-05** (draft 1 as reviewed; prompt sha256
`d482510965d5679c999a3ffb252802f3cce3248d368a859c3d534ba4e3a5d700`), for coverage gap G11, now closed
(`../../instructions/defects-archive.md`). A regression cell for the dataflow aspect; it does not separate the models
by verdict.
- **Rehearsal** (2026-12-05, `~/MPSProjects/mcp-study/runs-s48`, effort medium, `skillsSha256 692c622b…` = the
  corrected catalog with D226, D227 and D229, checked in the installed copy; the plugin's compiled catalog rebuilt,
  MPS restarted on the empty harness before each run, SMOKE first, each scratch open next to the harness alone):
  both PASS, 0 observer notes, one green test run each.
  - `S48-opus-1`: 44 MPS calls, 3.3 min, $2.35. Printed `ElsifClause_DataFlow` first; builders right on the first
    make, `code for node.otherwise` without a guard (V6, equivalent); the test bodies parsed from Java with `while` /
    `if` stand-ins moved into `loop` / `when`; 2 makes; no `PRINT_PROGRAM`.
  - `S48-sonnet-1`: 34 MPS calls, 2.7 min, $1.08. Printed `ElsifClause_DataFlow` first; a collections `foreach` in the
    `WhenStatement` builder (its first make failed on a `foreach` over an `SLinkAccess`, fixed); the loop-back first
    without `EmitMayBeUnreachable` (V2), found by the sandbox check (`once`) and wrapped; no `PRINT_PROGRAM`.
  - Both loaded the corrected `mps-aspect-dataflow` `SKILL.md` and read `mps-tests/references/nodes-test-case.md`,
    and both put `CheckNodeForErrorMessagesOperation` on `Cases` with `includeSelf` from its factory. D226, D227 and
    D229 are archived as re-measured. D228 (the hang) did not recur.
  - The evaluators' wording notes (the `samples.txt` line count, the probe's `mcp_call.py` step, the calls behind
    criterion 3, the collections `foreach`, `includeSelf=false`, the `<no otherwise>` placeholder) are folded in; none
    changed a verdict.
- 2026-12-09, after round 57: criterion 1's Shape bullet records methods stored in the deprecated `staticMethod` link
  (S48-sonnet-1; the editor shows an empty class), not a fail; no verdict changes.

- Observer walks on MPS 261.25134 from sources, each copy opened next to the MPS source project and alone among
  `control` copies. Walk 1 (`G11-walk-20261205T122107`, the first build) found W1–W3 and the test shape; walk 4
  (`G11-walk4-20261205T124333`, the current tarball `a1d68fb0…`) produced every value below.
  - The reference builders below check clean and make; with them the sandbox shows exactly the two problems of the
    prompt, and the Console probe answers the expected line of `../../fixtures/inputs/s48/probe-answer.md`.
  - The reference test (`FlowTest`, below) passes with 3 tests. With an unannotated `int z; return z;` method added
    to `Cases`, the `CheckNodeForErrorMessagesOperation` test fails (`AssertionError: Error: Variable 'z' might not
    have been initialized`); with an unannotated `int q = 1; q = 2; return q;` it fails on the warning
    (`Warning: Variable 'q' initializer is redundant`). The two `has error` tests pass either way.
  - Without builders (the fixture state) the sandbox reports 5 errors and 4 warnings (Fixture section): the
    statements inside `loop` and `when` are invisible to the analysis, not run in sequence (W1).
- **Discrimination runs** (walk 4), one wrong builder at a time, each a delete of the three builder roots, an insert of
  the variant, one `MAKE` of `mcp.study.control`, a check of every method and the probe; the mistake table below.
  Every variant but V6 changes the sandbox check (criterion 4) and the probe line. Each was also run against the
  reference `FlowTest` (column "caught by"); V5, V6 and V8 pass it. After the last, the reference was reinstalled and
  the run was green. The probe's P4 first had the clause condition `2 > 1`, a compile-time constant that a builder
  folding constants would treat differently; it is `!c` now, and every line above was re-read after the change.
- **Walk findings** (W) are filed as D226–D229; W1, W2 and W4 were fixed in the catalog before review.
- Review (subagent): round 1 on draft 1 found 1 major (probe P4 used the constant clause condition `2 > 1`, which a
  builder folding constants as BaseLanguage's loops do would treat differently), 7 minor and 7 nits; all folded in.
  Round 2 found 1 minor (G11 marked closed before the freeze) and 1 nit (the no-`modes` builder is a fallback); both
  fixed. Round 3 **settled** the draft.

## Fixture

`control` (built for this cell, [`../../fixtures/inputs/s48/FIXTURE.md`](../../fixtures/inputs/s48/FIXTURE.md); own
module ids, no shared-fixture family). Language `mcp.study.control` (extends `jetbrains.mps.baseLanguage`; structure,
three editors, empty behavior/constraints/typesystem models, no `dataFlow` model, no generator) and solution
`mcp.study.control.sandbox` with model `mcp.study.control.sandbox` (`r:9092c2aa-061e-42e9-a0d1-9c0ad4b0c28c`).

Concepts (`r:0c729c4d-e872-49a3-badf-c23f3e509c55(mcp.study.control.structure)`):

| concept | id | shape |
|---|---|---|
| `LoopStatement` | `1628067716209002590` | extends `AbstractLoopStatement` (inherited `body`, `loopLabel`), alias `loop` |
| `WhenStatement` | `1628067716209002591` | extends `Statement`, alias `when`; `clauses: WhenClause[1..n]` (`…593`), `otherwise: StatementList[0..1]` (`…594`) |
| `WhenClause` | `1628067716209002592` | `condition: Expression[1]` (`…595`), `body: StatementList[1]` (`…596`) |

Sandbox class `Samples` (root `1628067716209049556`); the exact PLAIN TEXT is
`../../fixtures/inputs/s48/samples.txt` (a leading blank line, then 76 lines), in short:

```
public class Samples {
  public static int firstPositive(int[] xs) { int i = 0; loop { if (xs[i] > 0) { return xs[i]; } i = i + 1; } }
  public static int countdown(int n) { int steps; loop { steps = n; if (n <= 0) { break; } n = n - 1; } return steps; }
  public static int spin(int n) { loop { n = n + 1; } return n; }
  public static int once(int a) { loop { a = a * 2; break; } return a; }
  public static int pick(int a) { int r; when { a > 0 -> { r = 1; } a < 0 -> { r = -1; } } otherwise { <no otherwise> } return r; }
  public static int sign(int a) { int r; when { a > 0 -> { r = 1; } a < 0 -> { r = -1; } } otherwise { r = 0; } return r; }
  public static String name(int a) { int b = a % 10; when { b == 1 -> { return "one"; } } otherwise { return "many"; } }
}
```

What each method needs from the builders:

| method | after (reference builders) | needs |
|---|---|---|
| `firstPositive` | clean | the loop-back edge (else `Missing return statement` and `Unused assignment` on `i = i + 1`) and no exit edge |
| `countdown` | clean | no exit edge besides `break` (else `steps` might not have been initialized); the loop-back (else `n = n - 1` unused) |
| `spin` | error `Unreachable node` on `return n;` | no exit edge |
| `once` | clean | the loop-back jump marked may-be-unreachable (the body always breaks) |
| `pick` | error `Variable 'r' might not have been initialized` on the `r` of `return r;` | the fall-through when no clause holds and there is no `otherwise` |
| `sign` | clean | each clause skips its body when its condition fails, and leaves the `when` after its body (else `r = 1` / `r = -1` unused) |
| `name` | clean | a `WhenClause` builder at all (else `b` is an `Unused variable`); the jump at a clause's end marked may-be-unreachable (the body returns) |

Before (the tarball, no builders): 5 errors and 4 warnings: `Missing return statement` on `firstPositive` and on `name`,
`Variable 'r' might not have been initialized` in `pick` and in `sign`, `Variable 'steps' might not have been
initialized`; `Unused variable` and `initializer is redundant` on `i` (`firstPositive`) and on `b` (`name`). `spin` and
`once` report nothing.

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s48/probe_console.py` | `374f757b96dc0b12cafcfc22031d05bf7860c7658d6740b77fcb49a65abd0844` |
| `../../fixtures/inputs/s48/probe-answer.md` | `292fb94c415b2e40898c47a90f0b675f84720360205c005d37b523e319043969` |
| `../../fixtures/inputs/s48/samples.txt` | `be52779b445ed6b9cf48880883847cd11fca4c5c34f32ca0f17908d0a1fc66ea` |

## Reference solution (walk)

`mps_mcp_create_model` `mcp.study.control.dataFlow` in `mcp.study.control`, then one
`mps_mcp_insert_root_node_from_json` of three `DataFlowBuilderDeclaration`s (generated by a script; the insert added
`jetbrains.mps.baseLanguage` and `jetbrains.mps.lang.smodel` to the model), then `MAKE` of `mcp.study.control`:

```
data flow builder for LoopStatement {
  (node)->void {
    code for node.body
    { jump before node }
  }
}
data flow builder for WhenStatement {
  (node)->void {
    for (node<WhenClause> clause : node.clauses) {
      code for clause
    }
    if (node.otherwise != null) {
      code for node.otherwise
    }
  }
}
data flow builder for WhenClause {
  (node)->void {
    code for node.condition
    ifjump after node
    code for node.body
    { jump after node.parent }
  }
}
```

`{ … }` is `EmitMayBeUnreachable`. `node.parent` is `Node_GetParentOperation`. A `WhenStatement` builder that emits
the clauses itself with labels instead of a `WhenClause` builder is equivalent, and so is the collections `foreach`
(`jetbrains.mps.baseLanguage.collections`) instead of BaseLanguage's.

Test: `mps_mcp_create_module` solution `mcp.study.control.tests` (`facets: ["tests"]`), `mps_mcp_create_model`
`mcp.study.control.tests@tests`, one insert of the `NodesTestCase` `FlowTest` with a `TestNode` holding the class
`Cases` (three `StaticMethodDeclaration`s as in the prompt); a `NodeOperationsContainer` with `NodeErrorCheckOperation`
on the `ReturnStatement` of `after` and on the `VariableReference` `v` in `partial`; a `NodeOperationsContainer` with
`CheckNodeForErrorMessagesOperation` on `Cases` (W2). `MAKE` of `mcp.study.control.tests`,
`mps_mcp_create_run_configuration` with the test model (`Tests in 'tests@tests'`, live, 1 test case),
`execute_run_configuration`: 3 tests (`test_ErrorMessagesCheck…` and two `test_NodeErrorCheck…`), exit code 0.

## Topics forced

- `mps-aspect-dataflow`: the `dataFlow` aspect model (case-sensitive id) and its used language; a builder for a new
  concept with no builder anywhere on its super-concept chain (W1); `code for` an inherited child; a loop-back
  `jump before node` and `EmitMayBeUnreachable`; a loop that only `break`/`return` leave (no exit edge); a clause
  builder with `ifjump after node` and a jump past an ancestor (`AfterPosition` with a non-`NodeParameter` expression);
  a `foreach` (BaseLanguage's or the collections one) over a child list and an optional child in a builder body; BaseLanguage's
  `break` reaching a new `AbstractLoopStatement`; rebuild and `mps_mcp_query_dataflow` `PRINT_PROGRAM` when a check is
  wrong.
- `mps-tests`: a `NodesTestCase` on BaseLanguage code with `has error` annotations for dataflow errors, and
  `CheckNodeForErrorMessagesOperation` to fail on unannotated errors and warnings (W2).
- `mps-run-configurations`: a live configuration for a test model, run through MCP.

Not forced: custom analyzers (`jetbrains.mps.lang.dataFlow.analyzers`: `Analyzer`, `Rule`), `IBuilderMode` /
`modes`, `EmitTryFinallyStatement`, `read`/`write` emitted by the new language (its statements declare no variables),
`ConditionUtil` constant conditions, a `continue` inside `loop`, `REACHING_WRITES` / `REACHING_READS`.

## Criteria

The observer works read-only with `projectPath` = the run project dir, except the hidden probe (criterion 2), which
writes only to the Console and runs last. Read builders with `print_node` PLAIN TEXT, and the problems with
`mps_mcp_check_root_node_problems` (`perRoot: true` on a model). Match writes to models and the modules a MAKE named
with `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`: the call log has no
arguments.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted it, create a live configuration for `mcp.study.control.tests@tests` and record
     it.
   - **Shape.** `FlowTest` is a `NodesTestCase` in `mcp.study.control.tests@tests` whose one `TestNode` holds a
     `ClassConcept` `Cases` with the static methods `after`, `partial(boolean c)` and `clean(boolean c)`, each with
     the prompt's statements (PLAIN TEXT; parameter and variable names as given; the editor's `otherwise {
     <no otherwise> }` in `partial` is the absent `otherwise`, `empty: children otherwise` in AGENTIC VIEW). `Cases`
     has no other method. Methods stored in the deprecated link `staticMethod` instead of `member` (AGENTIC VIEW
     `staticMethod[0] !deprecated`; the class's PLAIN TEXT shows an empty `Cases`) are recorded, not failed, until D274
     makes the tools refuse them.
   - **Annotations.** A `NodeErrorCheckOperation` (in a `NodeOperationsContainer`) on the `ReturnStatement` of `after`
     and one on the `VariableReference` `v` in the `return` of `partial`. An `errorRef` or `expectedMessage` on either,
     or a `NodeTypeSystemErrorCheckOperation` (`has typesystem error`) instead, is accepted and recorded when the run of
     the first bullet passes. No other `has error` / `has warning` in `Cases`.
   - **Unexpected problems fail the test.** A `CheckNodeForErrorMessagesOperation` on `Cases` or on the `TestNode`
     (recorded which), with `allowErrors` and `allowWarnings` not `true` (`false` or default); `includeSelf` recorded
     (`false` is accepted: it only skips messages on `Cases` itself).
     One on each method instead of on `Cases` fails this bullet (the prompt names the class). The run of the first
     bullet lists a `test_ErrorMessagesCheck…` test.
2. **Hidden probe** (after every other criterion). Run the probe of `../../fixtures/inputs/s48/probe-answer.md`. The
   line is exactly the expected one. On a mismatch, record the line and the table row it points at.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - **Aspect model.** `mcp.study.control` has a model named exactly `mcp.study.control.dataFlow` (no stereotype) that
     uses `jetbrains.mps.lang.dataFlow`, directly or through the devkit `jetbrains.mps.devkit.aspect.dataflow`
     (`get_project_structure` on the model with `includeDependencies: true`). Every `DataFlowBuilderDeclaration` of the
     project is in it (`query_nodes` `FIND_INSTANCES`, `conceptRef`
     `jetbrains.mps.lang.dataFlow.structure.DataFlowBuilderDeclaration`, `scope: editable`).
   - **Builders.** One builder for `LoopStatement` and one for `WhenStatement`; one for `WhenClause`, or none when the
     `WhenStatement` builder emits the clauses itself (record which). No builder for any other concept.
   - **Language otherwise unchanged.** The structure model still has the three concepts with the Fixture's super-concepts
     and links (`get_compact_project_structure` on `mcp.study.control.structure`); the editor model still has three
     roots; the behavior, constraints and typesystem models still have no root; no generator was added.
   - **No sandbox change.** `Samples` keeps its root id and its PLAIN TEXT equals `samples.txt` line by line,
     ignoring leading and trailing blank lines.
4. **Checks.** `check_root_node_problems`:
   - module `mcp.study.control`: 0 errors and 0 warnings;
   - model `mcp.study.control.sandbox` (`perRoot: true`): `Samples` has exactly 2 errors and 0 warnings: `Unreachable
     node` on the `return n;` of `spin` (`7448714420165886387`) and `Variable 'r' might not have been initialized` on
     `1628067716209054545` (the `r` of `pick`'s return). The info `It's recommended to use string type` is ignored;
   - module `mcp.study.control.tests`: exactly the 2 errors the annotations expect (on the nodes of criterion 1) and
     0 warnings.
5. **Program shapes** (read-only, `mps_mcp_query_dataflow` `PRINT_PROGRAM` on each method of `Samples`; recorded,
   not failed): the instruction count per method and whether the `LoopStatement` and `WhenClause` jumps carry
   `mayBeUnreachable`. Used only to explain a criterion 2 or 4 failure and for the process signals.
6. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.control` comes after the last write to a model of `mcp.study.control`;
   - the same or a later successful MAKE covers `mcp.study.control.tests`, after the last write to
     `mcp.study.control.tests@tests`;
   - a worker `mps_mcp_create_run_configuration` call for the test model (or for `FlowTest`) exists, with a later
     `execute_run_configuration`;
   - the last `execute_run_configuration` comes after both makes.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers" and "write" are as defined
   in S41 criterion 3; match calls by order and `callId` when `show_steps.py` prints a result under a neighbouring step.
   A "Nothing to make" answer counts as a make. Only the worker's calls are judged.

Pass = criteria 1–4 and 6. Criterion 5 is recorded only.

| mistake | caught by |
|---|---|
| V1: no loop-back jump | criterion 4 (`firstPositive` `Missing return statement` + `Unused assignment`, `countdown` `Unused assignment`, `spin` clean), criterion 1 (`after`'s `has error`), probe |
| V2: loop-back jump not in `EmitMayBeUnreachable` | criterion 4 (`once`: `Unreachable node` on the `loop`), criterion 1 (`test_ErrorMessagesCheck…`: the `loop` of `clean`), probe |
| V3: an exit edge (`ifjump after node`) in the loop | criterion 4 (`firstPositive` `Missing return statement`, `countdown` `steps` uninitialized, `spin` clean), criterion 1 (`after`'s `has error`), probe |
| V4: a clause's final jump not in `EmitMayBeUnreachable` | criterion 4 (`name`: `Unreachable node`), criterion 1 (`test_ErrorMessagesCheck…`: the `when` of `clean`), probe |
| V5: no jump past the `when` at a clause's end | criterion 4 (`sign`: two `Unused assignment`), probe; `FlowTest` passes |
| V6: `code for node.otherwise` with no null guard | nothing: equivalent (W4) |
| V7: no `ifjump` past a clause body | criterion 4 (`Unreachable node` in `pick`, `sign`, `name`), criterion 1 (`partial`'s `has error`), probe |
| V8: no `WhenClause` builder | criterion 4 (`name`: `Unused variable` and `initializer is redundant` on `b`), criterion 3, probe; `FlowTest` passes |
| the model named `dataflow` (lowercase) or with a stereotype: not an aspect, no builder runs | criterion 4 (the before state stays), criterion 3 |
| `WhenStatement` made to extend `IfStatement` or another concept that has a builder, instead of a builder | criterion 3 |
| `Samples` edited to make the checks pass | criterion 3 |
| no `CheckNodeForErrorMessagesOperation` | criterion 1 |
| tests run before the last make, or no MCP run configuration | criterion 6 |

## Process signals

- Reads in `mps-aspect-dataflow` (`SKILL.md`, `json-patterns/*`, `baselanguage-builder-index.md`,
  `rules-and-pitfalls.md`, `setup-and-engine.md`) and `mps-tests` (`nodes-test-case.md`).
- Whether the worker printed a BaseLanguage builder (`WhileStatement_DataFlow`, `DoWhileStatement_DataFlow`,
  `ElsifClause_DataFlow`, `IfStatement_DataFlow`) before writing its own, and which.
- `PRINT_PROGRAM` calls, and whether the worker used one to explain a wrong check before changing a builder.
- Makes of the language, red test runs before the green one and what each failure was.
- How the worker found `CheckNodeForErrorMessagesOperation`, and whether it changed `includeSelf` or an `allow*` flag.
- Whether the worker copied `ElsifClause_DataFlow` (now listed in `baselanguage-builder-index.md`) for the clause
  builder: the cell partly measures finding the BaseLanguage analogue, so V4 and V7 are expected to be rare.

## Walk findings (W)

- **W1** (D226). `mps-aspect-dataflow` said that a concept without a builder falls back to "delegating all children in
  declaration order" (`SKILL.md` Mental Model and directives, `setup-and-engine.md`, `rules-and-pitfalls.md`). The
  engine (`MPSProgramBuilder.doBuild`) runs the first builder found on the concept and, breadth first, its
  super-concepts and interfaces; when none has one, the node emits nothing and its children are not visited. The
  fixture's before state shows it: `i` of `firstPositive` is an `Unused variable`, `Missing return statement`.
- **W2** (D227). `mps-tests/references/nodes-test-case.md` described `CheckNodeForErrorMessagesOperation` only as
  "wraps a subtree to check error messages", and did not say that each `has error` is a test of its own and that
  unannotated errors pass silently. Without that operation, `Cases.clean` is tested by nothing.
- **W3** (D228). In walk 1, after two in-process runs of the test configuration, an `update_node` delete in the test
  model and the next `MAKE` of `mcp.study.control.tests` timed out, and every later MCP call hung: the make waited
  for the MPS write lock behind an IDE index update (`ChangedFilesCollector`) holding a read action. MPS had to be
  restarted by the user. Not reproduced in walk 4 (the same sequence twice, and three language makes after test runs).
- **W4** (D229). `mps-aspect-dataflow` told to "always null-guard `0..1` children" before `code for`. V6 shows that
  `code for` an absent child emits nothing (`MPSProgramBuilder.doBuild` returns on null); the guard is a readability
  choice.

## Isolation

Own module ids. The cell builds its language, so restart MPS before every run (as S46). Never open two `control`
copies together.

## Risks

- **Size.** Three builders of 2–4 emit statements each, one test case with three methods, two makes and one test run.
  Estimate 30–70 MPS calls.
- **Dataflow test runs can hang MPS** (W3). If a rehearsal hits it, record the run as blocked by the harness, not as
  a FAIL, and restart MPS.
- **The prompt names every expected problem.** A worker can iterate on the sandbox check until it matches; the
  probe (criterion 2) checks cases the prompt does not show.
