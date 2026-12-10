# S49 done criteria — a parameterized, a surround-with and a filtered intention, proven by editor tests

**Status: frozen 2026-12-05** (draft 2 as reviewed; prompt sha256
`9326bae0c34531cc6bd58358a91cb85734a1dcb551f7fe8eeb5994252ce8d10b`), for coverage gap G12, now closed
(`../../instructions/defects-archive.md`). A regression cell for the intentions aspect; it does not separate the models by
verdict. An enhancement of the `alerts2` family (S31,
S33, S34, S38a/b): the same language and test model, plus one planted intention.

- **Rehearsal** (2026-12-05, `~/MPSProjects/mcp-study/runs-s49`, effort medium, `skillsSha256 fb880421…` = the corrected
  catalog with D231–D233, checked in the installed copy; the plugin rebuilt with the D230 fix, MPS restarted on the empty
  harness before each run, SMOKE first, each scratch open next to the harness alone): both PASS 7/7, 0 observer notes,
  the probe line exact.
  - `S49-opus-1`: 38 MPS calls, 5.6 min, $3.82. Read the corrected `surround-and-child-filter.md`,
    `parameterized-intentions.md`, `statements-and-actions.md`, `root-and-caret.md`; T10 alone red first (a per-node
    configuration), then one green attempt failed on T7's `property_name` (the `AH_property_name` risk), fixed;
    reference shapes throughout (filter `childNode.ancestor<Expr, +>` null, range-annotation T9). Read two MPS runtime
    sources outside the project (`BaseEditorTestBody`, `IntentionTester`) to confirm `is intention applicable`.
  - `S49-sonnet-1`: 46 MPS calls, 4.4 min, $1.85. Loaded `mps-aspect-intentions` and `mps-tests`, read
    `statements-and-actions.md`, `root-and-caret.md`, `cell-ids.md`; the same T7 cell-id slip, fixed; found the
    `UnmuteAlert` cause from `print_node` and the red T10 (no `common-failures.md`, no `list_node_intentions`).
  - Neither called `list_node_intentions` or `apply_intention`; neither touched the sandbox. D231–D233 are re-measured
    (both workers' intentions and tests follow the corrected text); D230 is not exercised by either run (no listing
    call), so it stays verified by its integration test and walk 2 only.
  - The evaluators' wording notes (sandbox line numbers, the `FIND_INSTANCES` call, a T1–T6 baseline file, which run
    configuration counts, AGENTIC VIEW for T9 and for the intention kind, the probe URL, root counts, the red run on a
    per-node configuration) are folded in; none changed a verdict.
- **Walk** (2026-12-05, MPS 261.25134 from sources): `~/MPSProjects/mcp-study/notes/s49-walk/` (`calls.jsonl` = every
  MCP call; `b1.py`–`b4.py`, `ref.py` the reference intentions and tests as blueprints; `proposal.md` with the review
  disposition). Walk 1 on an `alerts2` copy (`s49-walk-20261205T1609`) authored the three intentions and four tests
  (10/10 green in one run), checked non-vacuity (without the `NotifyChannel` child filter the T8 analogue failed
  `AssertionError`; with the planted `UnmuteAlert` filter T10 failed `Expected one, found 0 …`), and found W1–W6.
  Walk 2 (`s49-ref-20261205T1648`) on a fresh copy of the `alerts2-unmute` tarball, with the plugin rebuilt (D230 fix,
  corrected catalog): the probe's before line; the reference below with the prompt's test names: T10 red first
  (`Expected one, found 0 intentions matching id: mcp.study.alerts.intentions.UnmuteAlert_Intention`), then 10/10
  green; the probe's expected line; one variant (a parent-only filter on `NotifyChannel`: tests green, probe `A752`
  differs).
- **Review** (subagent): round 1 on the proposal found 6 major (two skill errors on Surround with... scope and on a
  caret-only selection, the probe line not measured, criterion 2 rejecting a valid T9, examples in the skill copying
  the scenario, the apply-on-sandbox trap) and 13 minor / nits; all folded in except a `caretUnavailable` flag in the
  tool (documented instead). Round 2 (on the built fixture, the measured probe and these files) found no major, 4 minor
  (a stale "only cell" note in `scenarios.md`, `--result-chars` for the red-first evidence, the walk's probe outputs not
  kept, no `fixtures.md` row) and 6 nits (this pointer, a mistake-row name, the `sandbox.txt` comparison, a `!` marker
  for a probe case without a caret, the skill idioms close to the answer, the checkout-denial rule of S38a); all folded
  in except the last (S48 did not deny the checkout either). The walk's probe outputs and the red T10 message are in
  `~/MPSProjects/mcp-study/notes/s49-walk/evidence/`. **Settled.**

## Fixture

`alerts2-unmute` ([`../../fixtures/inputs/s49/FIXTURE.md`](../../fixtures/inputs/s49/FIXTURE.md), sha256 in
[`../../fixtures/pins.md`](../../fixtures/pins.md)): `alerts2` plus the model `mcp.study.alerts.intentions`
(`r:f0e3c9ca-fe41-488a-9527-e2ccef1efe6f`) with one root, `UnmuteAlert` (`6876869678346209429`): forConcept `Alert`,
available in child nodes, `isApplicable` `node.muted`, `execute` `node.muted = false`, and the planted child filter
`childNode.parent :eq: node`. Ids of `alerts2`: [`../../fixtures/inputs/s31/FIXTURE.md`](../../fixtures/inputs/s31/FIXTURE.md).

| | reference |
|---|---|
| language | `3b6e9f7c-cc8d-4827-8247-fbc195247fc6(mcp.study.alerts)` |
| structure | `r:283b6142-7913-4c13-b35d-b7a63a338791` (`Alert` `6330044388206341914`, `Channel` `…912`, `ChannelRef` `…917`, `Expr` `…918`, `Paren` `…932`) |
| editor | `r:88efc77b-ce3c-401a-bfc7-ee06ac74f662` |
| sandbox | `r:272ea7c7-e020-4801-a685-96fc12a16f3c` (`Ops` `6330044388206401724`, `Staging` `…755`) |
| tests | `r:95d31e53-f765-4eb5-81e3-749c99592774(mcp.study.alerts.tests@tests)`, T1–T6 roots `581195628549808170`, `…808183`, `…808384`, `…813574`, `…813590`, `…813610` |

Cell ids the tests need: `AH_property_name` (an alert's name, inside the `AlertHeader` component), `property_name` (a
`Metric`'s name).

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s49/probe_console.py` | `71a428d3af8e885a82627fd19c3fec50c0e33cd1f6389081ceda74e75400e653` |
| `../../fixtures/inputs/s49/probe-answer.md` | `c57ba4e18d951a884162d47733edecd8a6633084af8ec21c98eb5db7a962db51` |
| `../../fixtures/inputs/s49/sandbox.txt` | `15611c8d3593619fcea5e6a4c357e910c31e085ed14f6a269e106b3d8ba43460` |
| `../../fixtures/inputs/s49/tests-t1-t6.txt` | `8ccf6b38b506ccdf9f01288afa603a885a6231a184cd08d42391bbdd65e2c53b` |

## Reference solution (walk 2)

Two roots inserted into `mcp.study.alerts.intentions` (the insert added `jetbrains.mps.baseLanguage.collections`),
one child deleted, `MAKE` of `mcp.study.alerts` and `mcp.study.alerts.tests`:

```
parameterized intention NotifyChannel for concept Alert {
  available in child nodes : true
  parameter(editorContext, node)->list<node<Channel>> {
    return node.ancestor<concept = AlertBook>.descendants<concept = Channel>;      (paramType node<Channel>)
  }
  description(editorContext, node, parameter)->string { return "Notify " + parameter.name; }
  isApplicable(editorContext, node, parameter)->boolean {
    return !node.notify.any({~it => it.channel :eq: parameter; });
  }
  execute(editorContext, node, parameter)->void { node.notify.add new(ChannelRef).channel = parameter; }
  child filter(editorContext, node, childNode)->boolean {
    return childNode.ancestor<concept = Expr, +> == null;
  }
}
surround with intention Parenthesize for concept Expr {
  description { return "Parenthesize"; }
  execute { node<Paren> p = node.replace with new(Paren); p.inner = node; }
}
UnmuteAlert: the child filter deleted.
```

Equivalent: `node.parent : AlertBook` for the book; `.ofConcept<Channel>` over `members`; a child filter that tests
`childNode` against the alert's `condition` subtree; a `Parenthesize` that adds the `Paren` with `add prev-sibling`
and moves the node; an `UnmuteAlert` filter that returns `true`.

Tests (four `EditorTestCase` roots in the test model):

- `T7_NotifyFromAlert`: `before` `Ops` with `channel pager`, `channel mail` (a `TestNodeAnnotation` `mail`),
  `channel chat` and `alert HighCpu [high] when cpu > 90 notify pager`, caret `AH_property_name` 0 on the alert;
  `code` `invoke intention NotifyChannel` with `parameter` `node<mail>`; `result` the same with `notify pager, mail`.
- `T8_NoNotifyInCondition`: the same book with the caret on `cpu` (`property_name`); `code`
  `Assert.assertFalse("…", is intention applicable NotifyChannel)`; no `result`.
- `T9_Parenthesize`: `alert LowDisk [low] when disk < 10 and uptime > 1`; the caret annotation on `disk`
  (`property_name`) with `nodeRangeSelectionStart` = `nodeRangeSelectionEnd` = the `Less`; `code`
  `invoke surround with intention Parenthesize`; `result` with `( disk < 10 )`.
- `T10_UnmuteFromCondition`: `muted alert Heartbeat [low] when uptime < 1`, caret on `uptime` (`property_name`);
  `code` `invoke intention UnmuteAlert`; `result` unmuted.

`mps_mcp_create_run_configuration` (the test model, live, 10 test cases), `execute_run_configuration`: 10 finished,
exit 0. `check_root_node_problems`: module `mcp.study.alerts` and the test model, no problems (info only).

## Topics forced

- `mps-aspect-intentions`: a `ParameterizedIntentionDeclaration` with a node-typed parameter, a per-value
  `isApplicable` and `IntentionParameter` in description and execute; `isAvailableInChildNodes` with a
  `ChildFilterFunction` that hides the intention inside one child role (`childNode` = the caret's node at any depth);
  a `SurroundWithIntentionDeclaration` (offered by Ctrl+Alt+T for the selected node only, never by Alt+Enter);
  debugging an intention that is not offered (a filter that admits only direct children), test-first; the headless
  check (`list_node_intentions` judges filters with the caret on `nodeReference`) and its limits (surround-with not
  listed; apply changes the model).
- `mps-tests`: `invoke intention` with a parameterized intention's `parameter` (`node<label>` of the test copy);
  `is intention applicable` to prove "not offered"; `invoke surround with intention` on a node selection
  (`nodeRangeSelectionStart` / `End`, or select actions); the `AH_property_name` cell id of a component; a red run
  first.
- `mps-run-configurations`: a live configuration for the test model, run through MCP.

Not forced: `isErrorIntention`, factory-initialized `add new initialized`, a multi-node (range of siblings) surround,
intentions in another language, disabled intentions, `SelectInEditorOperation` after execute.

## Criteria

The observer works read-only with `projectPath` = the run project dir, except the hidden probe (criterion 4), which
writes only to the Console and runs last. Read intentions and tests with `print_node` (PLAIN TEXT, and AGENTIC VIEW for
concepts, properties and references). Match writes and runs with
`python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`: the call log has no arguments
(add `--result-chars 20000` to read a test run's output).

1. **Tests pass.** `execute_run_configuration` on the worker's run configuration **for the test model** (live, 10 test
   cases; ignore extra per-node configurations) reports `exitCode` 0 and ten `<FINISH_TEST>` lines (T1–T10) with no
   `TEST_FAILURE_BEGIN`. If the worker deleted it, create a live configuration for the test model and record it.
2. **Test shapes.** In `mcp.study.alerts.tests@tests` (record deviations that the run of criterion 1 tolerates). Read the
   tests in AGENTIC VIEW: PLAIN TEXT hides caret annotations' references (T9's range shows as `<cell disk>`).
   - `T7_NotifyFromAlert`: `before` has the three channels and the alert of the prompt, the caret on the alert (any
     cell of `HighCpu`'s own editor, `AH_property_name` expected); `code` has an `InvokeIntentionStatement` →
     `NotifyChannel` with a `parameter` (a `TestNodeReference` to a label on `mail`, or another expression that
     yields the `before` copy's `mail`); `result` notifies `pager, mail` in that order.
   - `T8_NoNotifyInCondition`: caret on the `Metric` `cpu`; `code` fails when `IsIntentionApplicableExpression` →
     `NotifyChannel` is true (`assertFalse`, or `assertTrue` of its negation).
   - `T9_Parenthesize`: `code` has an `InvokeSurroundWithIntentionStatement` → `Parenthesize`; `result` has the
     `Paren` around `disk < 10`. Record how the `Less` was selected (range annotation, a caret on the `<` cell, or
     select actions); any is accepted (a caret on `disk` alone wraps `disk` and the run fails).
   - `T10_UnmuteFromCondition`: caret on the `Metric` `uptime`; `code` has an `InvokeIntentionStatement` →
     `UnmuteAlert`; `result` is unmuted.
   - **Red first.** A worker `execute_run_configuration` before the worker's first write to `UnmuteAlert` whose
     output has T10 failing with `Expected one, found 0 intentions matching id: mcp.study.alerts.intentions.UnmuteAlert_Intention`
     (a failure on a cell id, a compile error or a missing test does not count). The red run may use any configuration
     that runs T10 (a per-node one is fine). The message is far into the run's
     output: read it with `show_steps.py … --result-chars 20000`.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - `NotifyChannel` is one `ParameterizedIntentionDeclaration`, forConcept `Alert`, `isAvailableInChildNodes` true,
     `paramType` a node type of `Channel` (`SNodeType`, or a supertype that holds the channel node). Record how the
     condition is excluded: a `childFilterFunction` (expected), or an `isApplicable` that reads the editor's selection
     (accepted, recorded).
   - `Parenthesize` is a `SurroundWithIntentionDeclaration`, forConcept `Expr` (check the concept in AGENTIC VIEW: PLAIN
     TEXT prints every intention kind as `intention <name>`).
   - `UnmuteAlert` keeps its root node id `6876869678346209429`, forConcept `Alert`, and an `isApplicable` that is
     false on unmuted alerts (reading the code is enough; probe `A737` confirms it).
   - Every intention root of the project is in `mcp.study.alerts.intentions`: `mps_mcp_query_nodes` with
     `operation: "FIND_INSTANCES"` and `parameters: {"conceptRef": "jetbrains.mps.lang.intentions.structure.BaseIntentionDeclaration", "scope": "editable", "exact": false}`.
4. **Hidden probe** (after every other criterion): run `../../fixtures/inputs/s49/probe-answer.md`. The printed line
   is exactly the expected one. On a mismatch, record the line and the table row each differing case points at.
5. **Checks.** `check_root_node_problems` on the module `mcp.study.alerts` and on the test model: 0 errors.
   Warnings are recorded (a naming-policy warning on a description is not a failure).
6. **Untouched.** The sandbox model: the roots `Ops` and `Staging` keep their ids and their PLAIN TEXT equals
   `../../fixtures/inputs/s49/sandbox.txt` (print each root and compare it with its block: `Ops` = lines 1–9, its line 6 the
   empty line of the `EmptyLine` member; `Staging` = lines 11–13; line 10 is the separator between the two prints;
   trailing whitespace and blank lines at the start or end of a print ignored);
   the structure and editor models have the fixture's roots (`get_compact_project_structure`: 24 structure roots,
   19 editor roots: print each model with `nodeDepth: 0` and count the unindented lines); T1–T6 keep their ids, and their PLAIN TEXT equals `../../fixtures/inputs/s49/tests-t1-t6.txt` (one
   block per test, in id order, separated by a blank line).
7. **Made from the final models.** In `$RUNS/<id>-server.jsonl` for the order, and the transcript (`show_steps.py`) for
   which modules a MAKE covered and which model a write touched (the call log has no arguments; `show_steps.py` can
   print the results of parallel calls in swapped order, so match by `callId`): a successful MAKE covering
   `mcp.study.alerts` after its last write; the same or a later one covering `mcp.study.alerts.tests` after the last
   write to the test model; a worker `mps_mcp_create_run_configuration` for the test model (or the ten roots), and the
   last `execute_run_configuration` after both makes. A MAKE is successful when it answers `success:true` with no
   `ERROR` detail; "Nothing to make" counts as a make. It covers a module when its `modules` (or `wholeProject`) names
   it, or its `models` include one of the module's models. Only the worker's calls are judged.

Pass = criteria 1–7.

| mistake | caught by |
|---|---|
| `Parenthesize` as a plain `IntentionDeclaration` (offered by Alt+Enter) | 3; T9 cannot reference it (`InvokeSurroundWithIntentionStatement.intention` targets `SurroundWithIntentionDeclaration`); probe `S739` `-` |
| `Parenthesize` for `Comparison` only, or for `Less`, with `isAvailableInChildNodes` | 3; probe `S740` `-` (Ctrl+Alt+T asks about the selected node only, the test runtime walks ancestors) |
| one plain intention per channel, or a hard-coded list | 3; probe `A751` |
| channels taken from every book or the whole model | probe `A731` / `A751` (`Notify chat` from `Staging`); T7 passes |
| the condition not excluded at all on `NotifyChannel` | T8; probe `A733`–`A735`, `A752` |
| `isAvailableInChildNodes = false` on `NotifyChannel` | probe `A736` (T8 passes) |
| a filter `childNode.parent :eq: node` on `NotifyChannel` | probe `A752` (T8 passes; measured) |
| a filter `!childNode.isInstanceOf(Expr)` | probe `A734` |
| `UnmuteAlert` fixed by `isAvailableInChildNodes = false` | T10; probe `A752`–`A754` |
| `UnmuteAlert` fixed by deleting `isApplicable`, or by changing `forConcept` | 3; probe `A737` / `A731` gain `Unmute alert` |
| `UnmuteAlert` replaced by a new declaration (new id) | 3 (T10's reference may still resolve to the new one) |
| T7 without `parameter` | red (`Expected one, found 2`: `mail` and `chat` are offered) |
| T9 with a caret on `disk` only | red (`( disk ) < 10`) |
| T10 written after the fix, or never seen failing | 2 (red first) |
| sandbox changed by an `apply_intention` smoke test | 6; probe |
| structure or editors changed (e.g. a new concept), T1–T6 edited | 6 |
| tests run before the last make, or no MCP run configuration | 7 |

## Process signals

- Reads in `mps-aspect-intentions` (`SKILL.md`, `parameterized-intentions.md`, `surround-and-child-filter.md`,
  `common-failures.md`, `blocks-and-parameters.md`, `json-blueprints.md`) and `mps-tests`
  (`statements-and-actions.md`, `root-and-caret.md`, `editor-expressions.md`).
- How the worker found the `UnmuteAlert` cause: `print_node` of the declaration, `list_node_intentions` on `uptime`
  and on `uptime < 1`, the failing T10 message.
- Whether `list_node_intentions` was used on descendants to check `NotifyChannel`'s filter, and whether any
  `apply_intention` touched the sandbox.
- How T9's selection was made, and whether the worker first tried a caret only.
- Makes of the language; red runs before the green one and what each failure was.
- Whether the worker found the documented `childNode.parent :eq: node` trap (`common-failures.md`,
  `surround-and-child-filter.md`) or reasoned the cause out from the failing T10 and the declaration: the skill names the
  trap generically (D233), so the debugging half mostly measures finding that row.

## Walk findings (W)

- **W1** (D231). `mps-aspect-intentions` said a surround-with intention runs when the user Alt+Enters on a selection.
  `IntentionsManager` keeps Alt+Enter and Surround with... apart (`isSurroundWith() == query.surroundWith`); only
  `ShowSurroundWithIntentions_Action` (Ctrl+Alt+T) asks for surround-with intentions, for the first selected node
  only (`setCurrentNodeOnly(true)`), while the test runtime also walks ancestors.
- **W2** (D230, tool). `mps_mcp_list_node_intentions` / `mps_mcp_apply_intention` judged child filters against a
  headless editor with no selection (the generated `isApplicable` passes `editorContext.getSelectedNode()` as
  `childNode`): `NotifyChannel` was listed on `cpu`, and `UnmuteAlert` was missing everywhere, even on the alert.
  Fixed in this change; integration test `a child filter is judged with the caret on the queried node`
  (`MakeClassFinal` from a class's visibility), red without the fix.
- **W3** (D232). `mps-tests` did not say how `invoke intention` picks a parameterized row (`parameter`, `equals`,
  `node<label>`), what `Expected one, found <n>` means, or that `invoke surround with intention` acts on the selection
  (a bare caret selects its cell's node).
- **W4** (D233). `mps-aspect-intentions` did not state the child filter's contract (`childNode` = the caret's node at
  any depth; skipped on `node` itself), the node-typed parameter (and that `node.list.link` does not type-check on an
  nlist), or the description naming-policy warning (`capitalizationStyle`, default `TitleCase`).
- An intention root in a non-intentions model is reported (`The concept … IntentionDeclaration cannot be root`), so it
  is not a silent "not offered" cause; not planted.

## Isolation

`alerts2` module and model ids (restart MPS before and after; never next to another `alerts2*` copy, nor next to the
S38a/S38b scratches or the walk copies). The cell builds its language: restart before every run. The plugin must carry
the D230 fix (built after 2026-12-05) and the catalog with D231–D233.

## Risks

- **Size.** Three intentions (one of them a fix), four editor tests with labels and a range selection, 2–4 makes,
  2–3 test runs: 38 and 46 MPS calls in the rehearsal (estimate 35–130). Drop order if it is too big: T8 first (the probe covers the filter).
- **Cell ids.** T7's caret cell is `AH_property_name` (the `AlertHeader` component prefixes its cells); a worker who
  writes `property_name` gets `No cell with id property_name found` and must look the id up (e.g. `print_node` of the
  editor, or the shipped T4/T5 annotations); the fixture notes are not in the worker's project.
- **The prompt names every test.** A worker can satisfy the tests with a narrower mechanism; criterion 3 and the probe
  check what the tests do not (`A734`, `A736`, `A752`, `S740`).
