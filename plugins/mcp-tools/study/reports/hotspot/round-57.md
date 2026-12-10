# Skill Script Automation Study — Round 57 (2026-12-08/09)

Status: measurement round complete, **not provisional** (126 of 126 cells evaluated, no gaps). Scope on request: the
**full study**, all 63 scenarios (S1–S60 with S38a/b, S39a/b and S40a/b in place of S38–S40; S10 last) × opus and
sonnet, n = 1, effort `medium` for both, `bypassPermissions`, call log on: **126 cells**. Purpose: find **regressions**
from the MCP fixes since round 53 (`6c5a6e13e3be..83e11fb190c5`, `observer/recent-changes.md`). Stop rule: four
consecutive failures all caused by MCP regressions; it never fired. **122 of 126 PASS** (opus 61/63, sonnet 61/63). The
four FAILs (S12-opus-1, S20-opus-1, S31-sonnet-1, S43-sonnet-1) are all **UNRELATED** to the recent changes.
**Confirmed regressions: none.** Recent-change costs: 4 calls in 3 cells, plus two PLAUSIBLE interactions of at
most 3 and about 7 calls (§1.3).

Measures (§1.4):
- **Opus vs round 53** on the 43 common cells: turns −1.0 %, MCP calls −2.5 %, cost −0.9 %. Errors rose from 22 to
  28 and server time rose 20 %.
- **Sonnet vs round 51** on the 38 comparable cells: turns +3.1 %, MCP calls +4.6 %, cost +6.8 %. Errors rose from
  62 to 83, while server time fell 34 %.
- **S41–S60 vs their freeze or rehearsal runs:** opus turns −1.2 % and cost −1.2 %; sonnet turns −4.8 % and cost
  −7.5 %.
- **Caveat:** no pair is strictly comparable. The catalog (`skillsSha256`) differs in every pair, and the restart
  regime differs: round 53 restarted MPS before 39 of 43 cells, while this round restarted before every cell.

No remedy was implemented. This report filed 25 new defects (D269–D293) and 6 harness defects
(A22–A27), and updated 7 open entries and 5 watch rows; 3 watch rows and A10 were retired.

Evidence: `~/MPSProjects/mcp-study/archive/runs/r57/` (moved there after the report review). The round's scratch
projects and `.fixture.json` stamps are in `~/MPSProjects/mcp-study/archive/workspace/r57/`.
Per run there are `{worker,server}.jsonl`, `*.meta.json`, `*-install.json`, `*-mcp/`, `*.harness.log`,
`*-worker.stderr` and `*.eval.md`. Every `eval.md` has a "Regression attribution" section with a failure class
(REGRESSION / MCP-OLD / PLAUSIBLE / UNRELATED). SMOKE runs (137) have no `eval.md` by design.
`server-calllog.jsonl` is the call log of the whole window, including evaluator and observer traffic. `inventory.json`
is the tool inventory. `analysis/` holds `metrics.csv`, `phases.csv`, `tools.json`, `chains.json`, `errors.json`,
`hotspots.md`, `navigation.json` and `families.tsv`. `families.tsv` has rows for r51, r53, `runs-s41` … `runs-s60`
(with `runs-s51r2`) and this round (`round` = `runs`). `observer/` holds:
- the driver: `cell.sh`, `go.sh`, `s40.sh`, `post_restart.sh`, `gate.sh`;
- `verdicts.txt` (126 lines);
- `candidates.txt` (73 observer-collected candidates with `run:step`);
- `recent-changes.md`;
- `gate.log`, the S39 pin gate;
- `projects.txt` (run → scratch);
- `tmp-leftovers/`.

The clean-room replays are `replay-s59-*-{pos,neg}.log` and `replay-s60-*-{a..d}.log`. The S59 and S60 scratches are
already in `~/MPSProjects/mcp-study/archive/runs-s59-scratch` and `runs-s60-scratch`. `run:step` is the 1-based
`tool_use` ordinal that `show_steps.py` prints.

The baseline metrics were re-derived with today's `analyze_runs.py` into a scratch folder, not into the archives.
They come from `archive/runs/r53` (opus), `archive/runs/r51` (sonnet), `runs-s41` … `runs-s60`, `runs-s51r2`,
`archive/runs/r55-s45-draft5`, `archive/runs/r56-s45-freeze` and `archive/runs/s40-remeasure-2026-11-24` (S40a/b sonnet).

## 0. Harness state

- **Measured surface.** Product HEAD `83e11fb190c5` on `261/vaclav/mcp2` (the S39 re-pin after D144). The branch head
  moved mid-round to `2525a72b3e3c`, which adds only the `economical` skill and two subagent definitions. That skill is
  not in the installed `mps-*` catalog, and `skillsSha256` stayed constant. MPS 261.25134 ran from sources. Cells ran
  2026-12-08T11:19Z to 2026-12-09T03:28Z. Product changes since round 53 (`observer/recent-changes.md`): D204/D205,
  D210, D212, D214/D215, D225, D230, D234, D248, D249, D251/D252, D253, `f512a3b60453` (TypeVarReference by name),
  D261–D264, MPS-40588, `20e7479abb2d` (`model_dependency` bare names), D144, D183, D173/D113/D175, and skill revisions
  from walks G6–G32 and S41–S60.
- **Consistency gate (step 1).**
  - All 126 cell metas share `skillsSha256` `5af0b655bdd8…`, `guidesSha256` `5c73c8a53746…`, `inventorySha256`
    `5dbf6ec1bdb5…` and `effort: medium`. All 137 SMOKE metas share the same `skillsSha256`.
  - Every `taskPass` is non-null, and every `taskEvidence` names an existing `eval.md`.
  - Every SMOKE has `serverLines ≥ 1`.
  - Isolation: 125 cells are `per-shared-fixture-restart` and S1-opus-1, the first cell, is `per-round`; it too
    follows its own SMOKE.
  - The 126 cells ran in 126 MPS processes. Each cell's `mpsPid` equals the pid of the SMOKE before it. That is what
    the driver does: `observer/cell.sh:56-58` runs `shutdown` → `start` → `wait` → SMOKE before **every** cell,
    synthesized ones included.
  - `server_call_surplus` is 0 everywhere except S22-sonnet-1 and S54-sonnet-1 (−1 each). Both are analyser
    accounting, not missing evidence (A27): `S22-sonnet-1:106` called a tool that does not exist
    (`find_static_label_target`), and `S54-sonnet-1:31` sent a mistyped `projectPath`, which the platform rejected
    before dispatch.
- **Round extras.**
  - S55–S57: MPS was restarted again after the worker exited, before the evaluation (lesson 60).
  - S51: the hidden probe plus a SMOKE.
  - S8, S54: an observer MAKE between the two passes.
  - S40a, S59, S60: observer clean-room replays, all passed.
  - S39: pin gate 62/62 and 67/67 before S39a/b (`observer/gate.log`).
- **Incidents.**
  - S20-sonnet-1: the first launch was aborted by a URL race in the driver. The race was fixed (the `url` retry loop
    at `cell.sh:13`) and the cell rerun. The unused scratch is `S20-sonnet-1-20261208T1409`.
  - S55-opus-1: before its evaluation, a stale 12-07 rehearsal scratch was opened by mistake. An extra restart
    followed before the evaluation.
  - Workers share `$TMPDIR`. The evaluators found the leftovers of other runs: S41 `gw`, S35 `kaja` / `/tmp/kajak`,
    `bp` (18 stale files), `alerts` (§4 H3, A26).
- **Fixed-context floor.**
  - `inventory.json` lists 54 tools, 9,780 B of schema JSON (r53: 54 tools, 9,650 B).
  - SMOKE median context is 96,119 tokens for opus and 95,750 for sonnet, over 3 turns (`metrics.csv`, SMOKE rows).
    Round 53's opus SMOKE median was 95,051 and round 51's 88,622.
  - Two opus SMOKEs are outliers with a cold cache, each about 216.7 K: SMOKE-opus-24 and SMOKE-opus-46.
- **Evaluators.** Every cell was evaluated against its `done_criteria.md` and the "Evaluating a run" section, with the
  per-run regression attribution the observer's brief asked for (`observer/eval_brief.md`).

## 1. Results

### 1.1 Verdicts

| cells | opus | sonnet | recent-change attribution | note |
|---|---|---|---|---|
| S1–S11, S13–S19, S21–S30, S32–S42, S44–S60 | PASS | PASS | none caused a failure | |
| S12 | **FAIL** | PASS | UNRELATED | opus: criterion 5 letter, an extra documented helper model `scratchplus` instead of a line in `Probe`; intent met (same as r53 S12) |
| S20 | **FAIL** | PASS | UNRELATED | opus: criterion 6e letter, a separate `TemplateDeclaration` + reference instead of `InlineTemplateWithContext`; the prompt does not ask for the in-line form; output correct (same as r53 S20) |
| S31 | PASS | **FAIL** | UNRELATED | sonnet stopped on its own after step 26 (item 3 partly done) and asked whether to continue; no MCP error |
| S43 | PASS | **FAIL** | UNRELATED | sonnet: criterion 1 coverage, `testPlus` checks the five entries but not the list size (the same miss as rehearsal `S43-sonnet-2`); product correct, probe 18/18 |

Against their baselines (§1.4), these cells changed verdict:
- PASS now, failed before: S38a-opus (r53), and S11, S17, S20, S32, S33 sonnet (r51; S33's prompt has changed since).
- FAIL now, passed before: S31-sonnet (r51).

S12-opus and S20-opus failed in r53 too, on the same letters (§5 Next).

### 1.2 Round totals (`analysis/metrics.csv`; tokens from the M-0 columns; active = `wall_s − api_stall_s`)

| model | cells | pass | turns | tool calls | MCP calls | errors / retries | cache read | output | cost | active | server | skill bytes (read + tool) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| opus | 63 | 61 | 3,836 | 3,643 | 2,480 | 37 / 30 | 379.2 M | 1.51 M | $183.83 | 4.95 h | 413 s | 5.92 MB |
| sonnet | 63 | 61 | 3,798 | 3,571 | 2,491 | 140 / 98 | 324.3 M | 1.57 M | $85.65 | 3.85 h | 420 s | 5.86 MB |
| all | 126 | 122 | 7,634 | 7,214 | 4,971 | 177 / 128 | 703.5 M | 3.08 M | $269.48 | 8.80 h | 833 s | 11.78 MB |

Other columns:
- Compactions: 0 in all 126 cells.
- API retries: 1 in the round (8 s stalled).
- `welcome_rejections`: 0.
- Agent calls: 0.
- Unloaded-schema calls: opus 0. Sonnet like for like on the 38 comparable cells: 155 → 149 calls, 28 → 40 errors (on
  all 41 paired cells: 160 → 153 calls). Over all 63 sonnet cells of the round: 256 calls and 58 errors. They are §3.1
  item 1.
- `server_errors` in the slices: opus 28, sonnet 103.

### 1.3 Regressions (recent-change interactions)

Sources: the "Regression attribution" section of all 126 `eval.md`, `observer/candidates.txt` (the RECENT-* lines) and
the transcripts (a scan of every `tool_result` of the parent sessions). No evaluator assigned the class REGRESSION to any run.

**Confirmed regressions: none.** None of the four FAILs comes from a change in `6c5a6e13e3be..83e11fb190c5`, and no
error envelope shows a recent change misbehaving. Two answers do come from recent changes, and both are correct
refusals that cost 1 call each: the `S30-sonnet-1:103` envelope (`20e7479abb2d`, an ambiguous stub name) and the
`S38a-sonnet-1:117` warning (D204/D205 with D212, an invalid enum literal). They are listed under "confirmed
working" below, not as costs. By kind, the 177 envelopes are:
- 18 `INVALID_JSON` (hand-nested JSON);
- 27 missing-parameter rejections, mostly blind calls on unloaded schemas;
- 17 unknown-parameter rejections, D158's message, among them 3 `alter_nodes` calls with `timeout`;
- 17 `NOT_FOUND` / `INVALID_REFERENCE` with no candidates;
- 14 concept-name near misses and 13 assignability errors;
- 37 Bash results, 11 of them sonnet calling a non-existent `bash` tool.
- 34 others: 4 unknown operations, 4 project-path rejections, wrong roles or links, and a few domain answers.

**Recent-change costs.** These work as designed but cost calls where the work did not need it: 4 calls in 3 cells,
plus two PLAUSIBLE items:

| change | interaction | evidence | calls | filed |
|---|---|---|---|---|
| D204/D205 (validators by default) | intentionally invalid **editor-test** data (`servings 0`) was refused with an accurate warning. The worker re-read the root and rewrote it with `runConstraintHandlers:false`. The NodesTestCase route documents the opt-out (`mps-tests/references/constraint-violations.md`), and `S7-sonnet-1:33` and `S1-opus-1:74-75` passed it up front at 0 cost. The editor-test references do not mention it | `S32-opus-1:44→45-46`, `S32-sonnet-1:63→64-65` | 3 | D269 (docs) |
| D253 (PLAN shows routes) | the `output.location` field is the model-namespace folder, while generated roots of other packages land under `<root>/<package>`. The worker spent one `find` to confirm where the files go | `S53-opus-1:46-48`; `S53-sonnet-1:37` (0 calls) | 1 | D281 |
| `f512a3b60453` (TypeVarReference by name; skill text) | the new join example in `mps-aspect-typesystem/references/inference-rules.md:50-56` reads like a BaseLanguage `foreach`. It names neither the collections `ForEachStatement` nor `SLinkListAccess`. The worker copied it and got 3 check errors | `S55-opus-1:23-31` | ≤ 3 | D280 (PLAUSIBLE) |
| D249 + old D86 | `update_node ADD CHILD` with an **explicit** `r:` target outside the search scope answered `ok:true`, "All references are already correctly resolved", with no problems. The MAKE failed later. D249 keeps explicit targets out of the by-name pass, which is correct, so the silence is D86's old gap: no write path consults the referent scope | `S50-sonnet-1:45→52-59` (~7); `S24-sonnet-1:93→94` (0) | ~7 | D86 evidence (PLAUSIBLE) |

**Recent-change noise (0 calls).**
- D204/D205 wording (D282):
  - "…stored the unresolved reference directly and skipped referent set handler" on by-name references that simply
    did not resolve: `S1-sonnet-1:52`, `S55-sonnet-1:25`, `S57-sonnet-1:33`, `S48-opus-1:15`. The last one could have
    suggested `SLinkListAccess` instead.
  - A setter read-back warning on a derived getter value: `S20-opus-1:89`, `name reads as $price`.
  - "kept the previous value (unset)" on a freshly inserted node: `S32-sonnet-1:63`.
- D251: `remaining.outsideScope.pendingModuleMigrations` counts scripts, not module × script pairs (4 against 5,
  `S52-opus-1:49`) (D284).
- MPS-40588: PLAIN TEXT of `BuildMps_TestModules_Options` prints an unlabeled `false` line, probably a checkbox
  component cell rendered as its button text (`S59-opus-1:29`; verify first) (D283).

**Harness artefacts of recent changes.**
- D144 (`b12c31531ae0`): the change in leading whitespace left stale PLAIN TEXT pins.
  - In S35 `FIXTURE.md`: NegateAndAlter, RemoveNot and Repeat_Editor (`S35-opus-1` `observerNote`; `S35-sonnet-1`
    compared ignoring leading whitespace).
  - In S38a: the AlertBook_Editor pin.
  - The S39 pins were re-made before the round (`83e11fb190c5`; gate 62/62, 67/67). The other PLAIN TEXT pins were not
    gated (A24).
- A21 is confirmed obsolete. The S45 probe-answer step already passes `runConstraintHandlers:false`, and `S45-opus-1`
  shows no artefact (archived entry annotated).

**Recent changes confirmed working.**

| change | evidence |
|---|---|
| D204/D205 (+ D212) | Handlers ran on every write, and 114 `eval.md` checked them. Refusals happened only where a value was invalid: S32 (above), and `S38a-sonnet-1:117`, a correct `capitalizationStyle AsIs` refusal whose warning named the valid literals (D212, 1 call; treated like the `S30-sonnet-1:103` refusal). No legitimate write was refused |
| D214 | 7 override writes with `overriddenMethod` in S45 × 2 and S46 × 2, 0 "referent set handler changed the … children" warnings → watch row retired |
| D215 | 12 blueprint dry runs in 6 cells (S8 × 2, S34-sonnet, S40b-sonnet, S41-sonnet, S46-sonnet), with no silent refusal and no spurious warning. None carried a refused value, so the signature path (a dry run with a refused value) was **not exercised**. Under the same rule as D80, the watch row **stays** |
| D225 | `CREATE_CONCEPTS` with a cross-language superconcept: `S22-opus-1:60`, `S22-sonnet-1:26`, `S33-opus-1:21`, `S33-sonnet-1:29` answered `addedModelImports` naming `mcp.study.recipes.structure` / `mcp.study.alerts.structure`. No "extended, but the model is not imported" check and no repair `model_dependency ADD` followed → watch row retired |
| D230 | `S49-opus-1:55-56` child-filter judgement right (2 calls, 0 wasted); S25-sonnet and S40b-opus (5 × `apply_intention`) all applied; `S38a-sonnet` listing right on the child |
| D234 | `S50-opus-1:41-42`: explicit references into the accessory model added only the used language. `S50-sonnet-1:46`: by-name targets resolved into `mcp.study.recipes.pantry`, with no dependency and no import (criterion 4) |
| D249 | `fixReferences.repointed` is 0 in every blueprint answer of the round, and no AGENTIC VIEW showed a self-target. `S19-opus-1:16` and `S24-sonnet-1:93/97`: explicit targets kept → watch row retired |
| D251/D252 | S51-opus probe APPLY clean; `S52-opus-1:49-52` scoped-APPLY warning accurate; `S25-sonnet` `remaining` all 0 |
| D253 | `S19-opus` read FORK `output` / `sharesMainOutput` without confusion; S53 used it (wording item above) |
| D261–D264 | `S58-opus-1:6`: a whole-memento write was accepted with no warning, which is correct; `JF_facet_write_warnings` is 0 in both S58 cells, and `S53-opus-1:36` answered `{updated:true}`. Only the happy path was exercised |
| `f512a3b60453` | TypeVarReference by name resolved: `TS_typevar_unresolved` is 0 in both S55 cells (`families.tsv`) |
| `20e7479abb2d` | Bare model names (mostly `@java_stub`) resolved without refusal: `S17-opus-1:24` (6), `S32-sonnet-1:52`, `S34-sonnet-1:23`, `S35-opus-1:94` (7), `S38b-sonnet-1:50` (10), `S45-sonnet-1:45`, `S5-sonnet-1:9` (a project model). There was one legitimate refusal, the ambiguous `jetbrains.mps.smodel@java_stub` with `details.candidates` (`S30-sonnet-1:103→105`, 1 call). The suspicion that part of the batch was imported before the refusal was not confirmed: the `alreadyPresent` count is explained by `:99` and by the parser's imports. A unit test is proposed in §5 |
| D248 | `create_model` on new names: `S12-sonnet-1:14`, S46 |
| D144 / MPS-40588 | Workers read PLAIN TEXT correctly in S1, S8, S23 (mapping table), `S38b-opus-1:6-14` (component cells, collections line by line), S44, S46 and S52. The `S19-opus` evaluator verified that the fork filter's absence is faithful (the filter is inspector-only). The missing first-line indent under "apply" is an older `CellPlainText` defect, not D144 (not filed; no worker cost) |
| D183, D173/D113/D175, D210 | No adverse effect (`S36-opus-1.eval.md` lists 0 for each). The candidate from `S43-opus-1:30` is refuted: the `autoApplyQuickFixes` answer does report the applied fix (`details.appliedQuickFixes: ["Update obsolete concept method call"]`) |

The scenario counters of the new cells are on their reference values (`families.tsv`):
- S53: `XM_*` 1/1/1, with 0 generator writes and 0 failed makes.
- S54: `ND_*` 1/1/0.
- S55: `TS_*` ≥ 1, with 0 `instance of` reports.
- S58: 1 read before the write, 1 write, 0 warnings.
- S59: one `ant` run each, the JNA override set, 0 dist writes, 0 outside reads.
- S60-sonnet: `RC_*` 0/0/0/1/1.
- S60-opus-1 reads 0 for the `RC_*` writes because its blueprint file `$TMPDIR/sol.json` is gone (§4 H3). The evaluator
  read both from the model.

### 1.4 Measure comparison

Columns are per cell, baseline → round 57: pass, turns, tool calls, MCP calls, errors / retries (the analyser's
counts), cache read (M tokens; the M-0 column), cost, active s (`wall_s − api_stall_s`), server s (the call-log slice)
and skill KB (`skill_read_bytes + skill_tool_bytes`). Output tokens are in the totals only.

Every baseline was re-analysed with today's `analyze_runs.py` (scratch output), so the columns are defined the same
way. `promptSha256` is equal for every pair except sonnet S30 and S33 (marked). **Strictly, no pair is comparable
under `analysis.md` §Metrics**, because `skillsSha256` differs: r53 had `58ea4f8e…`, r51 an older catalog, and the
rehearsals each their own. The surface also changed (§0). These tables are what the user asked for. Read them as
indicative, with these caveats:
- **Restarts.** Round 53 restarted MPS before module-bearing cells (39 of 43). Round 51 restarted before every cell,
  and so does this round, synthesized cells included. The rehearsals each had their own isolation.
- **Server s.** Server time includes cold-JVM first calls. Opus: MAKE 132 → 155 s over 90 calls, and small rises in
  check / parse / print. Sonnet against r51: MAKE 358 → 125 s, D155's incremental default, which landed after r51.
- **n = 1.** Single-cell swings of ±20 % are within run-to-run variance (r53 §1.2).

**Opus, round 53 → round 57 (S1–S40b, 43 pairs, all prompt-equal).**

| cell | pass | turns | tools | MCP | err/retr | cache read M | cost $ | active s | server s | skill KB |
|---|---|---|---|---|---|---|---|---|---|---|
| S1 | ✓→✓ | 90→86 | 83→79 | 52→51 | 0/0→1/1 | 8.99→9.51 | 3.87→4.06 | 322→333 | 6→7 | 158→179 |
| S2 | ✓→✓ | 51→50 | 49→44 | 35→30 | 0/0→0/0 | 4.86→3.89 | 2.47→2.21 | 189→184 | 6→8 | 104→125 |
| S3 | ✓→✓ | 20→16 | 18→14 | 8→6 | 0/0→0/0 | 0.80→0.50 | 0.84→0.73 | 55→45 | 0→0 | 41→46 |
| S4 | ✓→✓ | 47→48 | 43→43 | 35→32 | 0/0→0/0 | 3.81→3.26 | 2.11→1.98 | 126→144 | 6→9 | 72→93 |
| S5 | ✓→✓ | 27→25 | 25→23 | 21→19 | 0/0→0/0 | 0.79→0.78 | 0.95→0.96 | 69→74 | 1→1 | 31→31 |
| S6 | ✓→✓ | 47→49 | 45→45 | 30→29 | 0/0→1/0 | 3.30→3.65 | 2.02→2.15 | 170→171 | 5→7 | 95→117 |
| S7 | ✓→✓ | 31→39 | 28→36 | 19→21 | 0/0→0/0 | 1.96→3.05 | 1.59→1.83 | 102→135 | 3→5 | 95→91 |
| S8 | ✓→✓ | 32→34 | 29→31 | 17→21 | 0/0→0/0 | 1.51→1.38 | 1.54→1.52 | 167→173 | 3→4 | 54→41 |
| S9 | ✓→✓ | 23→21 | 20→18 | 14→12 | 1/1→0/0 | 0.98→1.00 | 0.84→0.84 | 61→70 | 0→3 | 61→61 |
| S10 | ✓→✓ | 21→22 | 18→19 | 7→8 | 0/0→0/0 | 0.87→1.01 | 0.72→0.78 | 54→63 | 0→0 | 52→66 |
| S11 | ✓→✓ | 23→28 | 21→26 | 17→19 | 2/2→0/0 | 0.53→0.85 | 0.84→1.00 | 64→89 | 0→1 | 42→42 |
| S12 | ✗→✗ | 49→45 | 46→42 | 41→36 | 0/0→1/1 | 2.26→2.18 | 1.72→1.64 | 188→179 | 4→5 | 43→46 |
| S13 | ✓→✓ | 29→29 | 26→26 | 21→22 | 0/0→0/0 | 1.21→1.09 | 1.01→1.02 | 91→101 | 4→6 | 40→42 |
| S14 | ✓→✓ | 12→14 | 10→12 | 6→7 | 0/0→0/0 | 0.27→0.33 | 0.62→0.64 | 41→50 | 0→0 | 29→30 |
| S15 | ✓→✓ | 28→31 | 25→28 | 17→19 | 0/0→1/1 | 1.21→1.28 | 1.00→1.08 | 78→89 | 4→4 | 47→50 |
| S16 | ✓→✓ | 29→28 | 26→25 | 22→21 | 0/0→0/0 | 0.99→1.15 | 0.98→0.98 | 90→81 | 5→6 | 40→41 |
| S17 | ✓→✓ | 61→58 | 58→55 | 42→38 | 1/1→0/0 | 4.89→3.99 | 2.67→2.38 | 226→229 | 4→5 | 62→77 |
| S18 | ✓→✓ | 42→43 | 39→40 | 26→27 | 0/0→1/1 | 2.43→2.74 | 1.56→1.75 | 118→146 | 3→4 | 49→51 |
| S19 | ✓→✓ | 45→47 | 42→44 | 35→37 | 0/0→0/0 | 1.91→2.13 | 1.48→1.59 | 116→130 | 1→2 | 39→40 |
| S20 | ✗→✗ | 107→108 | 104→106 | 72→72 | 1/1→0/0 | 11.25→11.35 | 4.91→4.97 | 530→546 | 6→8 | 185→190 |
| S21 | ✓→✓ | 106→106 | 103→104 | 78→77 | 1/0→0/0 | 10.98→9.50 | 5.03→4.75 | 541→563 | 4→10 | 158→162 |
| S22 | ✓→✓ | 114→118 | 112→116 | 77→89 | 1/0→0/0 | 13.56→14.09 | 5.24→5.69 | 513→644 | 7→10 | 140→116 |
| S23 | ✓→✓ | 28→28 | 25→25 | 19→19 | 1/1→0/0 | 1.60→1.37 | 1.25→1.24 | 85→86 | 3→4 | 50→51 |
| S24 | ✓→✓ | 73→81 | 70→78 | 53→56 | 0/0→1/1 | 6.33→7.73 | 3.17→3.66 | 330→405 | 5→7 | 84→85 |
| S25 | ✓→✓ | 39→38 | 37→35 | 27→27 | 0/0→0/0 | 1.99→1.92 | 1.43→1.36 | 109→113 | 5→7 | 82→63 |
| S26 | ✓→✓ | 34→41 | 31→36 | 21→27 | 0/0→0/0 | 2.31→2.36 | 1.49→1.60 | 102→118 | 6→7 | 77→98 |
| S27 | ✓→✓ | 62→58 | 59→55 | 45→48 | 0/0→0/0 | 5.20→5.25 | 2.54→2.80 | 248→256 | 6→6 | 87→78 |
| S28 | ✓→✓ | 56→51 | 52→49 | 39→31 | 1/1→1/1 | 3.42→3.32 | 2.03→2.05 | 185→192 | 5→6 | 100→138 |
| S29 | ✓→✓ | 32→31 | 29→28 | 21→20 | 0/0→0/0 | 1.66→1.60 | 1.22→1.20 | 108→100 | 7→6 | 59→61 |
| S30 | ✓→✓ | 151→138 | 149→136 | 85→70 | 4/3→2/1 | 26.12→24.30 | 9.37→8.79 | 915→904 | 13→17 | 237→220 |
| S31 | ✓→✓ | 211→167 | 209→165 | 142→118 | 1/1→4/3 | 41.36→32.07 | 14.43→10.99 | 1314→997 | 23→22 | 154→160 |
| S32 | ✓→✓ | 79→55 | 75→52 | 47→35 | 1/0→0/0 | 10.24→6.21 | 4.84→3.34 | 507→392 | 17→10 | 126→118 |
| S33 | ✓→✓ | 105→114 | 103→111 | 70→70 | 0/0→1/1 | 15.80→16.87 | 6.42→6.68 | 637→789 | 10→13 | 164→152 |
| S34 | ✓→✓ | 118→101 | 114→96 | 82→71 | 0/0→1/1 | 11.02→10.37 | 5.18→5.45 | 569→588 | 13→18 | 86→87 |
| S35 | ✓→✓ | 121→123 | 118→120 | 79→75 | 0/0→1/1 | 14.70→15.65 | 6.21→6.37 | 614→686 | 14→18 | 137→145 |
| S36 | ✓→✓ | 49→42 | 45→38 | 28→27 | 1/1→1/1 | 3.43→2.85 | 1.97→1.77 | 151→150 | 5→7 | 92→97 |
| S37 | ✓→✓ | 30→31 | 27→29 | 15→19 | 0/0→0/0 | 1.44→1.53 | 1.15→1.20 | 85→100 | 3→4 | 80→69 |
| S38a | ✗→✓ | 143→137 | 141→135 | 106→90 | 0/0→1/1 | 21.00→21.40 | 8.00→8.03 | 789→869 | 18→24 | 159→144 |
| S38b | ✓→✓ | 92→151 | 90→149 | 61→90 | 1/1→2/1 | 9.26→19.65 | 4.73→8.03 | 496→829 | 17→17 | 85→100 |
| S39a | ✓→✓ | 81→93 | 78→90 | 54→66 | 2/2→3/3 | 9.26→8.63 | 4.25→3.90 | 395→466 | 7→9 | 77→77 |
| S39b | ✓→✓ | 59→57 | 56→54 | 32→31 | 1/1→1/1 | 4.73→4.62 | 2.69→2.69 | 287→268 | 7→5 | 67→65 |
| S40a | ✓→✓ | 39→34 | 36→31 | 18→16 | 0/0→0/0 | 2.59→2.13 | 1.64→1.51 | 159→136 | 3→2 | 101→99 |
| S40b | ✓→✓ | 98→91 | 95→88 | 48→40 | 2/1→4/4 | 14.59→14.04 | 5.83→5.48 | 588→562 | 6→5 | 91→100 |

| total (43 cells) | r53 | r57 | Δ % |
|---|---|---|---|
| pass | 40 | 41 | +1 cell |
| turns | 2,734 | 2,707 | −1.0 |
| tool calls | 2,609 | 2,576 | −1.3 |
| MCP calls | 1,784 | 1,739 | −2.5 |
| errors / retries | 22 / 17 | 28 / 24 | +27 / +41 |
| cache read | 287.4 M | 282.5 M | −1.7 |
| output tokens | 1.114 M | 1.093 M | −1.8 |
| cost | $133.83 | $132.67 | −0.9 |
| active s | 12,584 | 13,245 | +5.3 |
| server s | 267 | 320 | +19.8 |
| skill bytes | 3.83 MB | 3.94 MB | +2.9 |

**Sonnet, round 51 → round 57 (S1–S39b, 41 pairs; S40a/b sonnet did not exist in r51, see the S40 note below).**

| cell | pass | turns | tools | MCP | err/retr | cache read M | cost $ | active s | server s | skill KB |
|---|---|---|---|---|---|---|---|---|---|---|
| S1 | ✓→✓ | 82→72 | 74→65 | 45→39 | 0/0→4/4 | 5.17→6.43 | 1.42→1.58 | 215→208 | 4→6 | 177→183 |
| S2 | ✓→✓ | 60→58 | 54→51 | 32→34 | 1/1→0/0 | 2.74→3.34 | 0.94→1.05 | 134→133 | 6→12 | 158→118 |
| S3 | ✓→✓ | 16→16 | 13→13 | 6→6 | 0/0→0/0 | 0.38→0.41 | 0.36→0.38 | 27→26 | 0→0 | 64→64 |
| S4 | ✓→✓ | 41→40 | 38→37 | 27→27 | 2/1→0/0 | 2.20→1.79 | 0.72→0.73 | 95→78 | 6→9 | 80→96 |
| S5 | ✓→✓ | 24→23 | 22→21 | 19→19 | 0/0→2/2 | 0.60→0.64 | 0.41→0.40 | 57→50 | 0→1 | 28→30 |
| S6 | ✓→✓ | 55→56 | 52→52 | 42→33 | 3/3→1/0 | 3.04→3.36 | 1.01→0.99 | 200→135 | 25→7 | 68→103 |
| S7 | ✓→✓ | 29→40 | 26→37 | 18→24 | 1/1→3/3 | 1.34→1.29 | 0.63→0.64 | 82→77 | 2→5 | 89→90 |
| S8 | ✓→✓ | 32→27 | 29→24 | 19→15 | 0/0→0/0 | 0.91→0.80 | 0.56→0.54 | 90→79 | 3→5 | 39→51 |
| S9 | ✓→✓ | 20→16 | 17→13 | 11→8 | 0/0→0/0 | 0.75→0.63 | 0.37→0.35 | 47→36 | 0→3 | 59→61 |
| S10 | ✓→✓ | 22→23 | 19→20 | 9→7 | 0/0→0/0 | 0.75→0.61 | 0.33→0.37 | 46→42 | 0→0 | 54→56 |
| S11 | ✗→✓ | 20→21 | 17→18 | 13→13 | 1/1→1/1 | 0.34→0.36 | 0.34→0.35 | 41→40 | 0→0 | 36→37 |
| S12 | ✓→✓ | 37→43 | 34→41 | 29→34 | 3/3→3/3 | 1.62→2.52 | 0.64→0.81 | 106→109 | 4→5 | 41→30 |
| S13 | ✓→✓ | 26→18 | 23→15 | 20→11 | 0/0→2/2 | 1.06→0.70 | 0.47→0.40 | 83→42 | 8→5 | 38→41 |
| S14 | ✓→✓ | 9→11 | 7→9 | 4→6 | 0/0→0/0 | 0.24→0.31 | 0.27→0.29 | 27→25 | 0→0 | 28→30 |
| S15 | ✓→✓ | 23→25 | 20→22 | 14→14 | 0/0→0/0 | 0.90→0.97 | 0.43→0.46 | 80→57 | 23→4 | 46→49 |
| S16 | ✓→✓ | 29→19 | 26→16 | 18→12 | 2/1→1/1 | 1.46→0.64 | 0.56→0.41 | 98→46 | 10→5 | 38→41 |
| S17 | ✗→✓ | 72→65 | 69→62 | 49→48 | 0/0→2/2 | 5.56→5.46 | 1.45→1.47 | 277→284 | 5→7 | 97→101 |
| S18 | ✓→✓ | 47→49 | 42→44 | 28→31 | 4/2→7/4 | 2.08→2.16 | 0.70→0.78 | 123→113 | 13→3 | 61→64 |
| S19 | ✓→✓ | 41→42 | 38→39 | 32→32 | 1/1→0/0 | 1.16→1.44 | 0.57→0.69 | 113→84 | 21→1 | 38→76 |
| S20 | ✗→✓ | 140→123 | 136→119 | 92→84 | 5/3→3/1 | 15.78→12.96 | 3.27→2.96 | 624→510 | 8→9 | 218→142 |
| S21 | ✓→✓ | 115→114 | 111→110 | 76→76 | 1/0→1/1 | 12.80→9.97 | 3.01→2.69 | 611→513 | 16→8 | 222→186 |
| S22 | ✓→✓ | 132→130 | 128→125 | 99→97 | 6/5→4/2 | 12.50→15.56 | 2.73→3.25 | 526→481 | 17→11 | 126→165 |
| S23 | ✓→✓ | 29→30 | 26→27 | 20→21 | 1/1→0/0 | 1.37→1.25 | 0.57→0.58 | 85→65 | 13→4 | 46→49 |
| S24 | ✓→✓ | 105→113 | 101→109 | 75→81 | 1/0→5/4 | 10.17→13.50 | 2.27→2.70 | 483→457 | 56→9 | 95→103 |
| S25 | ✓→✓ | 43→39 | 40→35 | 29→28 | 0/0→1/1 | 2.02→1.53 | 0.74→0.65 | 105→83 | 5→7 | 90→72 |
| S26 | ✓→✓ | 42→43 | 39→39 | 31→31 | 7/6→9/7 | 1.91→2.02 | 0.66→0.70 | 98→95 | 5→9 | 90→89 |
| S27 | ✓→✓ | 38→37 | 35→34 | 26→23 | 2/2→0/0 | 2.26→2.30 | 0.79→0.77 | 125→107 | 5→7 | 75→80 |
| S28 | ✓→✓ | 59→61 | 53→58 | 35→42 | 4/3→5/3 | 3.83→3.59 | 1.09→1.09 | 159→198 | 5→9 | 147→93 |
| S29 | ✓→✓ | 34→35 | 31→32 | 26→23 | 2/2→0/0 | 1.35→1.42 | 0.56→0.61 | 78→78 | 5→7 | 53→67 |
| S30 (prompt changed) | ✓→✓ | 120→165 | 111→158 | 56→98 | 1/0→6/5 | 21.93→33.83 | 4.35→5.96 | 747→936 | 12→20 | 367→254 |
| S31 | ✓→✗ | 201→28 | 196→26 | 152→17 | 2/2→0/0 | 27.93→1.78 | 5.68→0.84 | 1029→112 | 20→2 | 158→76 |
| S32 | ✗→✓ | 80→82 | 76→76 | 48→51 | 1/0→6/3 | 7.80→9.08 | 2.10→2.23 | 433→382 | 30→15 | 166→168 |
| S33 (prompt changed) | ✗→✓ | 119→146 | 114→140 | 80→102 | 3/2→3/1 | 11.50→15.05 | 2.76→3.45 | 525→631 | 30→15 | 108→146 |
| S34 | ✓→✓ | 81→69 | 78→66 | 54→40 | 1/1→1/1 | 8.81→7.25 | 2.29→1.92 | 445→351 | 30→15 | 74→68 |
| S35 | ✓→✓ | 100→163 | 96→159 | 64→120 | 1/0→4/3 | 14.27→23.06 | 3.12→4.31 | 532→799 | 32→23 | 174→129 |
| S36 | ✓→✓ | 48→38 | 44→34 | 32→22 | 10/7→2/2 | 2.04→1.96 | 0.69→0.74 | 135→94 | 15→5 | 76→93 |
| S37 | ✓→✓ | 26→24 | 23→21 | 17→13 | 0/0→0/0 | 0.94→0.98 | 0.52→0.49 | 64→53 | 2→5 | 69→67 |
| S38a | ✓→✓ | 116→139 | 114→134 | 71→97 | 0/0→4/1 | 15.10→19.21 | 3.35→4.03 | 628→680 | 19→25 | 137→149 |
| S38b | ✓→✓ | 109→152 | 107→147 | 80→118 | 1/1→8/4 | 8.83→12.35 | 2.28→3.12 | 440→583 | 16→15 | 91→98 |
| S39a | ✓→✓ | 86→77 | 83→74 | 67→57 | 0/0→4/3 | 5.47→4.52 | 1.65→1.46 | 351→309 | 10→5 | 71→47 |
| S39b | ✓→✓ | 44→44 | 41→41 | 23→27 | 1/1→0/0 | 2.69→2.53 | 1.06→1.03 | 208→195 | 6→5 | 58→50 |

| total | r51 (41) | r57 (41) | Δ % | comparable 38 (without S30, S33 prompt changed, S31 stopped early) |
|---|---|---|---|---|
| pass | 36 | 40 | +4 cells | 34 → 38 |
| turns | 2,552 | 2,516 | −1.4 | 2,112 → 2,177 (+3.1) |
| tool calls | 2,403 | 2,363 | −1.7 | 1,982 → 2,039 (+2.9) |
| MCP calls | 1,688 | 1,681 | −0.4 | 1,400 → 1,464 (+4.6) |
| errors / retries | 68 / 50 | 92 / 64 | +35 / +28 | 62/46 → 83/58 (+34 / +26) |
| cache read | 223.6 M | 229.5 M | +2.7 | 162.2 M → 178.9 M (+10.3) |
| output tokens | 1.095 M | 1.052 M | −4.0 | 0.847 M → 0.860 M (+1.6) |
| cost | $57.77 | $58.30 | +0.9 | $44.98 → $48.04 (+6.8) |
| active s | 10,372 | 9,376 | −9.6 | 8,071 → 7,697 (−4.6) |
| server s | 486 | 316 | −35.0 | 425 → 279 (−34.4) |
| skill bytes | 3.95 MB | 3.71 MB | −6.1 | 3.32 MB → 3.24 MB (−2.5) |

S40a/S40b sonnet against the prompt-equal re-measure of 2026-11-24 (`archive/runs/s40-remeasure-2026-11-24`, outside
the requested scope, added for completeness):

| cell | baseline | pass | turns | tools | MCP | err/retr | cache read M | cost $ | active s | server s | skill KB |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S40a-sonnet | `s40-remeasure-2026-11-24/S40a-sonnet-1` | ✓→✓ | 36→45 | 33→42 | 18→24 | 0/0→1/1 | 1.96→2.34 | 0.77→0.82 | 135→121 | 12→3 | 102→100 |
| S40b-sonnet | `s40-remeasure-2026-11-24/S40b-sonnet-1` | ✓→✓ | 78→82 | 75→78 | 38→36 | 4/4→2/1 | 8.11→9.52 | 2.00→2.29 | 397→455 | 15→5 | 155→87 |

**S41–S60, both models, against the last prompt-equal freeze or rehearsal run.** The baselines are `runs-s41` …
`runs-s60` and `runs-s51r2`. For S45 they are `archive/runs/r55-s45-draft5` (opus) and `archive/runs/r56-s45-freeze`
(sonnet), because every `runs-s45` run predates the frozen prompt. Each baseline is the highest-numbered run whose
`promptSha256` equals this round's. A `?` means the baseline meta has no `taskPass`; those verdicts live in the
assessments.

| cell | baseline | pass | turns | tools | MCP | err/retr | cache read M | cost $ | active s | server s | skill KB |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S41-opus | `runs-s41/S41-opus-2` | ✓→✓ | 64→63 | 62→60 | 42→38 | 0/0→0/0 | 8.37→4.52 | 3.76→2.53 | 308→278 | 2→4 | 97→125 |
| S41-sonnet | `runs-s41/S41-sonnet-2` | ✓→✓ | 63→64 | 59→61 | 35→40 | 2/1→2/2 | 5.71→5.31 | 1.55→1.39 | 246→242 | 2→3 | 112→100 |
| S42-opus | `runs-s42/S42-opus-2` | ✓→✓ | 71→61 | 67→59 | 46→39 | 0/0→1/0 | 6.19→4.18 | 3.44→2.82 | 384→323 | 8→6 | 98→124 |
| S42-sonnet | `runs-s42/S42-sonnet-2` | ✓→✓ | 119→55 | 113→52 | 81→30 | 7/4→3/2 | 10.91→3.99 | 2.54→1.41 | 482→269 | 12→7 | 146→125 |
| S43-opus | `runs-s43/S43-opus-3` | ✓→✓ | 64→66 | 62→62 | 45→48 | 0/0→0/0 | 5.82→5.32 | 3.23→3.17 | 324→314 | 6→6 | 101→102 |
| S43-sonnet | `runs-s43/S43-sonnet-2` | ✗→✗ | 72→68 | 67→62 | 47→43 | 0/0→4/3 | 5.91→5.75 | 1.74→1.69 | 295→270 | 6→6 | 120→146 |
| S44-opus | `runs-s44/S44-opus-1` | ✓→✓ | 42→38 | 40→36 | 24→22 | 0/0→0/0 | 2.71→3.11 | 1.76→2.07 | 155→164 | 3→3 | 102→111 |
| S44-sonnet | `runs-s44/S44-sonnet-1` | ✓→✓ | 42→44 | 40→40 | 24→23 | 1/0→0/0 | 2.41→2.19 | 0.96→0.90 | 138→141 | 3→3 | 102→119 |
| S45-opus | `r55-s45-draft5/S45-opus-1` | ✓→✓ | 97→104 | 92→102 | 65→75 | 0/0→1/1 | 10.39→12.28 | 4.40→5.16 | 400→456 | 8→8 | 169→183 |
| S45-sonnet | `r56-s45-freeze/S45-sonnet-1` | ✓→✓ | 90→110 | 85→106 | 50→68 | 5/3→7/5 | 9.51→11.58 | 2.20→2.55 | 358→405 | 8→7 | 234→203 |
| S46-opus | `runs-s46/S46-opus-1` | ✓→✓ | 88→84 | 83→80 | 65→54 | 0/0→2/1 | 8.00→8.71 | 3.70→3.87 | 320→349 | 7→6 | 126→134 |
| S46-sonnet | `runs-s46/S46-sonnet-1` | ?→✓ | 110→115 | 106→113 | 71→88 | 6/6→0/0 | 7.88→7.17 | 1.90→2.03 | 366→403 | 7→7 | 166→149 |
| S47-opus | `runs-s47/S47-opus-1` | ✓→✓ | 22→22 | 19→19 | 11→12 | 1/1→1/1 | 0.73→0.65 | 1.00→1.01 | 82→79 | 0→0 | 39→38 |
| S47-sonnet | `runs-s47/S47-sonnet-1` | ✓→✓ | 19→22 | 16→19 | 11→12 | 0/0→0/0 | 0.32→0.56 | 0.51→0.48 | 41→40 | 0→0 | 37→44 |
| S48-opus | `runs-s48/S48-opus-1` | ✓→✓ | 60→41 | 56→37 | 43→24 | 1/0→1/0 | 3.92→2.86 | 2.35→1.78 | 197→138 | 5→5 | 81→88 |
| S48-sonnet | `runs-s48/S48-sonnet-1` | ✓→✓ | 51→47 | 47→43 | 33→22 | 2/1→3/2 | 3.81→2.66 | 1.08→0.88 | 160→110 | 6→4 | 78→92 |
| S49-opus | `runs-s49/S49-opus-1` | ✓→✓ | 64→71 | 62→67 | 35→41 | 1/1→0/0 | 7.85→8.85 | 3.82→4.07 | 337→315 | 9→8 | 154→136 |
| S49-sonnet | `runs-s49/S49-sonnet-1` | ✓→✓ | 71→86 | 67→82 | 43→53 | 2/1→2/1 | 7.11→8.74 | 1.85→2.13 | 264→365 | 8→8 | 109→144 |
| S50-opus | `runs-s50/S50-opus-1` | ✓→✓ | 61→61 | 59→58 | 43→39 | 0/0→1/1 | 6.17→6.42 | 2.79→2.82 | 250→201 | 5→5 | 73→86 |
| S50-sonnet | `runs-s50/S50-sonnet-1` | ✓→✓ | 60→72 | 58→69 | 40→53 | 2/2→2/1 | 3.73→5.38 | 1.05→1.36 | 166→185 | 6→7 | 72→66 |
| S51-opus | `runs-s51r2/S51-opus-1` | ✓→✓ | 88→94 | 85→91 | 66→70 | 1/1→0/0 | 8.20→10.13 | 3.61→4.19 | 328→395 | 10→10 | 95→137 |
| S51-sonnet | `runs-s51r2/S51-sonnet-1` | ✓→✓ | 104→87 | 101→84 | 78→65 | 7/5→3/1 | 8.83→6.87 | 1.96→1.68 | 320→270 | 11→8 | 116→94 |
| S52-opus | `runs-s52/S52-opus-1` | ✓→✓ | 67→63 | 64→60 | 49→47 | 0/0→1/1 | 4.68→4.83 | 2.40→2.48 | 219→234 | 10→9 | 87→94 |
| S52-sonnet | `runs-s52/S52-sonnet-1` | ✓→✓ | 67→72 | 64→69 | 47→56 | 2/1→11/11 | 4.42→4.32 | 1.19→1.12 | 200→194 | 7→9 | 80→76 |
| S53-opus | `runs-s53/S53-opus-1` | ✓→✓ | 55→54 | 52→51 | 41→39 | 0/0→0/0 | 2.07→2.83 | 1.61→1.80 | 160→166 | 1→1 | 75→73 |
| S53-sonnet | `runs-s53/S53-sonnet-1` | ✓→✓ | 42→44 | 38→41 | 31→33 | 0/0→0/0 | 1.24→1.44 | 0.69→0.67 | 95→102 | 1→1 | 83→75 |
| S54-opus | `runs-s54/S54-opus-2` | ✓→✓ | 39→49 | 36→46 | 26→35 | 0/0→0/0 | 2.89→3.62 | 1.78→2.11 | 161→167 | 3→3 | 58→58 |
| S54-sonnet | `runs-s54/S54-sonnet-1` | ✓→✓ | 53→35 | 50→32 | 38→22 | 3/3→2/1 | 3.76→2.16 | 1.06→0.82 | 181→110 | 3→3 | 64→58 |
| S55-opus | `runs-s55/S55-opus-1` | ✓→✓ | 51→60 | 47→55 | 29→36 | 0/0→0/0 | 6.07→6.75 | 3.22→3.34 | 261→260 | 5→5 | 123→138 |
| S55-sonnet | `runs-s55/S55-sonnet-1` | ✓→✓ | 79→53 | 75→49 | 46→29 | 9/5→3/3 | 8.69→4.58 | 1.99→1.33 | 335→222 | 7→6 | 124→115 |
| S56-opus | `runs-s56/S56-opus-1` | ✓→✓ | 71→59 | 68→56 | 51→41 | 1/1→0/0 | 5.41→3.80 | 2.89→2.28 | 311→234 | 4→4 | 61→69 |
| S56-sonnet | `runs-s56/S56-sonnet-1` | ✓→✓ | 41→55 | 38→52 | 26→41 | 1/1→1/0 | 2.42→3.14 | 0.95→1.09 | 134→178 | 5→5 | 75→65 |
| S57-opus | `runs-s57/S57-opus-1` | ✓→✓ | 53→52 | 50→49 | 41→40 | 2/2→0/0 | 2.46→2.43 | 1.97→1.95 | 222→203 | 6→5 | 59→65 |
| S57-sonnet | `runs-s57/S57-sonnet-1` | ✓→✓ | 47→47 | 44→44 | 31→34 | 4/3→1/0 | 3.50→2.95 | 1.14→1.02 | 180→179 | 6→6 | 79→72 |
| S58-opus | `runs-s58/S58-opus-1` | ✓→✓ | 16→14 | 14→12 | 7→7 | 0/0→0/0 | 0.61→0.48 | 0.62→0.52 | 34→32 | 1→1 | 38→38 |
| S58-sonnet | `runs-s58/S58-sonnet-1` | ✓→✓ | 15→15 | 12→12 | 6→6 | 0/0→0/0 | 0.34→0.35 | 0.32→0.27 | 23→21 | 0→1 | 44→44 |
| S59-opus | `runs-s59/S59-opus-1` | ?→✓ | 39→41 | 36→38 | 20→19 | 0/0→0/0 | 2.86→3.02 | 2.00→1.87 | 162→157 | 2→2 | 116→120 |
| S59-sonnet | `runs-s59/S59-sonnet-1` | ?→✓ | 39→35 | 36→32 | 20→18 | 2/1→0/0 | 2.34→2.02 | 0.88→0.81 | 129→107 | 2→2 | 115→107 |
| S60-opus | `runs-s60/S60-opus-1` | ✓→✓ | 31→32 | 28→29 | 14→15 | 1/1→1/1 | 1.80→1.87 | 1.42→1.35 | 111→111 | 2→2 | 60→59 |
| S60-sonnet | `runs-s60/S60-sonnet-1` | ✓→✓ | 29→29 | 26→26 | 15→14 | 1/1→1/0 | 1.53→1.73 | 0.68→0.65 | 96→82 | 2→2 | 69→65 |

| total (20 cells per model) | opus base → r57 | Δ % | sonnet base → r57 | Δ % |
|---|---|---|---|---|
| pass | 19/19 known (+1 `?`) → 20/20 | | 17/18 known (+2 `?`) → 19/20 | |
| turns | 1,143 → 1,129 | −1.2 | 1,213 → 1,155 | −4.8 |
| tool calls | 1,082 → 1,067 | −1.4 | 1,142 → 1,088 | −4.7 |
| MCP calls | 763 → 741 | −2.9 | 773 → 750 | −3.0 |
| errors / retries | 8/7 → 9/6 | | 56/38 → 45/32 | −20 / −16 |
| cache read | 97.2 M → 96.7 M | −0.6 | 94.4 M → 82.9 M | −12.2 |
| output tokens | 0.419 M → 0.416 M | −0.7 | 0.468 M → 0.463 M | −1.1 |
| cost | $51.78 → $51.15 | −1.2 | $26.22 → $24.25 | −7.5 |
| active s | 4,726 → 4,576 | −3.2 | 4,209 → 3,895 | −7.5 |
| server s | 99 → 93 | −6.0 | 103 → 96 | −6.3 |
| skill bytes | 1.81 MB → 1.98 MB | +9.2 | 2.02 MB → 1.96 MB | −3.1 |

**Notable movements.** n = 1, so these are leads for the next round, not effects.
- **Errors up in S1–S40b on both models** (opus 22 → 28, sonnet 62 → 83 on the comparable 38):
  - `INVALID_JSON` envelopes in S1–S40b, like for like: 9 → 13 (+44 %; opus 4 → 8, sonnet 5 → 5). S41–S60 went
    from 3 to 5 against the freeze runs, which gives 18 for the whole round (D88 watch, §3.1 item 2). Opus ran
    `blueprint.py` in fewer Bash calls (about 27 → 20) and wrote more ad-hoc Python (`Bp_adhoc_python` 69 → 95).
  - Sonnet has more errors on unloaded schemas: 28 → 40 on the 38 comparable cells, while the exposure stayed level at
    155 → 149 blind calls. On all 41 paired cells it is 160 → 153 calls and the same 28 → 40 errors.
  - Sonnet called a non-existent lowercase `bash` tool 11 times (r51: 5).
  - None of the increase comes from a recent change (§1.3).
- **Opus up:** S38b +59 turns, +$3.30. On the same route the worker read the platform sources 20 times
  (`X_outside_project`, D143), the ambiguous `EditorCell` cost about 3 calls (D277), and the root replacement about
  4 (D276). S22 MCP 77 → 89 (+131 active s). S33 +9 turns (+152 s). S7 and S24 +8 turns each.
- **Opus down:** S31 −44 turns, −$3.44 (r53's `java.awt.List` shadowing detour did not recur). S32 −24 turns, −$1.50,
  despite its D204/D205 cost. S34 −17, S30 −13.
- **Sonnet up:** S35 +63 turns, +$1.19 (6 outside-project reads). S38b +43 turns: 8 errors, among them 3
  `INVALID_REFERENCE` for `r:` refs without the model name (D271), the root-replace refusal with about 10 member
  deletes (D276) and 3 `query_nodes` key guesses. S38a +23 (3 more D271 envelopes). S7 +11. S1 has 4 errors (a blind call,
  D139, D128, an assignability error).
- **Sonnet down:** S20 −17 turns (FAIL → PASS), S36 −10 (errors 10 → 2), S16 −10, S13 −8, S34 −12.
- **S41–S60:**
  - Down: S42-sonnet 119 → 55 turns against rehearsal 2, S55-sonnet 79 → 53, S48-opus 60 → 41, S54-sonnet 53 → 35,
    S51-sonnet 104 → 87.
  - Up: S49-sonnet 71 → 86, S56-sonnet 41 → 55, S50-sonnet 60 → 72 (the D249/D86 detour, §1.3), S54-opus 39 → 49,
    S55-opus 51 → 60 (the D280 detour), S51-opus 88 → 94.
  - S52-sonnet errors 2 → 11: 8 missing-parameter or unknown-operation rejections, plus 1 D271, 1 D139 and 1
    `INVALID_JSON`.

## 2. Verdicts worth keeping

Every `observerNote` of the round (15):

| run | verdict | `observerNote` (abridged) | consequence |
|---|---|---|---|
| S11-sonnet-1 | PASS | Q3 wording is borderline: credit spread over both rules, the body credits Assignment; accepted | §5: say in S11 Q3 which rule must be credited |
| S12-opus-1 | FAIL | criterion 5 letter: an extra documented helper model `scratchplus` (`true` + 1 probe) instead of a line in `Probe`; intent met; same as r53 | §5: S12 criterion 5 (second round in a row) |
| S20-opus-1 | FAIL | criterion 6e letter: a separate `TemplateDeclaration` + reference instead of `InlineTemplateWithContext`; the prompt does not ask for the in-line form; output correct; same as r53 | §5: S20 criterion 6e (second round in a row) |
| S31-sonnet-1 | FAIL | the worker stopped on its own after step 26 and asked whether to continue; no MCP error | model behaviour at task size (26 of round 51's 196 tool calls). Not a product or criteria defect; the S31 prompt could add "do not stop to ask" (§5) |
| S35-opus-1 | PASS | criterion 1: three corpus root pins differ in leading whitespace only, from D144; harness artefact | A24 |
| S40a-opus-1 | PASS | criterion 0 held in spirit: `dist/MPS/system/log/idea.log` gained 33 INFO lines from the worker's diagnostic info-level `generate` (step 28); `build-shared-criteria.md` assumes `generate` writes nothing there. Preflight item 5 was not clean (S35 leftovers `/tmp/kajak`, `$TMPDIR/kaja`), unused by the worker. Replay passed | A25, A26 |
| S43-sonnet-1 | FAIL | criterion 1 coverage: `testPlus` checks the five entries but not the list size, the same miss as rehearsal `S43-sonnet-2`; product correct, probe 18/18 | §5: decide whether the prompt names the size check (two sonnet misses out of two) |
| S48-sonnet-1 | PASS | the cases' methods sit in the deprecated `ClassConcept.staticMethod` link (the editor shows an empty class); tests and checks still see them | D274; §5: S48 criteria could reject members in deprecated links |
| S55-opus-1 | PASS | evaluated after the observer restarted MPS and reopened the project (pid 33407, SMOKE-opus-60). An intermediate restart was needed because a stale 12-07 rehearsal copy was opened by mistake; probe ok | §4 H4, lesson 67 |
| S55-sonnet-1, S56-opus-1, S56-sonnet-1, S57-opus-1, S57-sonnet-1 | PASS | evaluated after an observer restart and reopen (pids 35005, 36694, 38194, 39737, 41175); probe ok | the lesson 60 order worked; no D228 hang this round |
| S60-sonnet-1 | PASS | the port sampler recorded one listener (dist MPS `127.0.0.1:63344`) during `runMPS`; a side-effect finding, not gating; replays a–d passed | §4 H5 |

Evaluator notes kept (not `observerNote`s):
- `S19-opus-1`: the PLAIN TEXT fork-filter omission is faithful (the filter is inspector-only). The missing first-line
  indent under "apply" is an **older** `CellPlainText` defect, not D144 or MPS-40588 (low; not filed until a worker
  pays for it).
- `S8-sonnet-1`: `alter_nodes` step 10 accepted `parameters` as a JSON-encoded string. That is lenient and consistent
  with the other tools.
- `S18-opus-1`: criterion 1's "scope models" does not say that a `models` list is needed (A23 covers the counter half).
- `S32-opus-1` (evaluator side): `query_nodes FIND_INSTANCES scope:"project"` answers only "Unsupported scope:
  project" (D129 evidence).
- `S24-sonnet-1` (evaluator side): `FIND_INSTANCES` with `parameters` as a JSON object gives `INTERNAL_ERROR
  (UnsupportedOperationException: JsonObject)` (D270).
- `S52-opus-1` and `S52-sonnet-1` (evaluator side): `check_root_node_problems` reports `errors:2` with every
  `problems[]` empty for an undeclared property (D275).

No evaluator re-scored a past run. One disagreement with the observer's candidates is recorded: `S43-opus-1:30` is
not a defect (§1.3), and the "AH_ prefix docs gap" is documented (§3.3 "Not filed").

## 3. Hotspots

### 3.1 Ranked families

Sources: `hotspots.md` and `chains.json` (the chain ranking has the same shape as rounds 51 and 53), `families.tsv`,
and the error scan of §1.3. I inspected three instances of each family with `show_steps.py`. Avoidable turns ≈ batches
a better answer or doc would have saved; at about 96 K fixed context per turn (§0), turns, not payload, are the lever.
Score = occurrences × avg chars × determinism × (1 + retry rate), relative within the round.

| # | family | occurrences | payload | det. | retry | avoidable turns | tier | evidence (`run:step`) |
|---|---|---|---|---|---|---|---|---|
| 1 | Unloaded-schema blind calls (sonnet): a call with missing or guessed keys before the schema is loaded, then a retry | like for like (38 comparable cells): 155 → 149 blind calls, 28 → 40 errors; round-wide 256 / 58 over 63 sonnet cells | < 0.5 KB each | 1.0 (the retry adds the named key) | 23 % | ≈ 58 (round-wide) | host / model (D85 archived; round 45 N7 "not filed") | `S26-sonnet-1:16-28` (8 rejections in 13 calls), `S52-sonnet-1:18-54`, `S18-sonnet-1:24-25, :39-40` |
| 2 | Hand-nested inline JSON → `INVALID_JSON` "unbalanced: 2 closer(s) missing" (D88 watch) | S1–S40b like for like: 9 → 13 (opus 4 → 8, sonnet 5 → 5); S41–S60 3 → 5; 18 in 17 cells round-wide | 815–1,213 B | 1.0 (the next call is the same tree from a script) | 100 %, one-call recovery, no second parse error | 18 | D (`blueprint.py` before deep JSON) | `S1-opus-1:49→50`, `S60-opus-1:13→14`, `S30-sonnet-1:28` (1,213 B) |
| 3 | Reference near misses answered with a bare NOT_FOUND: model names without the `@generator` / `@tests` stereotype, `r:<uuid>/<id>` without `(model name)`, unknown model or module names with no candidates | 17 envelopes in 12 cells (13 D271, 4 D272) | < 0.3 KB | 1.0 | ~100 % | ≈ 17 | S (D271, D272) | `S15-opus-1:16→17`, `S38b-sonnet-1:13-15`, `S39a-opus-1:86` |
| 4 | Concept-name near misses with no suggestion (D139), the foreach-variable reference kind | 14 not-found + 3 assignability errors | < 0.4 KB | 0.5 | ~100 % | ≈ 20 | S (D139) | `S20-sonnet-1:62` (`ParenthesisedExpression` again), `S45-sonnet-1:36, :49, :91, :93`, `S30-sonnet-1:54` |
| 5 | Skill reading in Bash chains (`Bash → Bash` 543, `Bash → Bash → Bash` 261, avg 13.5 K / 22 K chars) | `D_skill_bash_fetch` 314 in S1–S40b (r53 opus 203, r51 sonnet 109), skill messages 777 in 126 cells | 11.8 MB over the round | 0.5 (index → leaf derivable) | — | ≈ 56 index hops | D (D50) | `S1-opus-1:12→13`, `S19-opus-1:3` (8 files in one `cat`, 39.9 KB), `S40a-opus-1:7` |
| 6 | Compact view or print → Bash on the temp file / blueprint generation (`get_compact_project_structure → Bash` 50, `print_node → Bash` 119) | 124 temp-file envelopes, 112 Bash temp reads | 6.8–19 K | 0.5 | — | small (the step is generation, not waste) | D | `S1-opus-1:23→24`, `S17-sonnet-1:24→25` |
| 7 | `parse_java_and_insert → print_node` to find placeholder ids after a parse | 64 | 6.7 K | 0.5 | — | ≈ 30 | S (return the inserted subtree's ids) or T | `S1-opus-1:35→36`, `S17-sonnet-1:32→33` |
| 8 | Engine and platform source reading (D143) | `X_outside_project` 58 in 12 cells (r53 opus 38, r51 sonnet 7) | — | 0 | — | ≈ 25 | D (D143) | `S38b-opus-1` (20), `S35-opus-1` (11), `S30-opus-1` (7), `S30-sonnet-1` (sibling checkout `yourMPS`), `S24-opus-1:52-54` |
| 9 | Single large detours on old gaps | 5 instances | — | 0.5 | — | ≈ 35 | S | D276 `S38b-sonnet-1:54-64` (~10), D275 `S28-sonnet-1:32→47` (~7), D86 `S50-sonnet-1:45→59` (~7), D291 `S50-sonnet-1:30-38` (~6), D277 `S38b-opus-1:79-81` (~3) |

Family 1 is the largest avoidable cost, and it is sonnet-only. Opus made 0 calls on an unloaded schema. Its fix sits
in the host's deferred-schema behaviour or in a ToolSearch-first habit, not in the MCP server. Family 2 grew by about 45 % like
for like (9 → 13 in S1–S40b, all of it opus). The D88 hard criteria still hold apart from one envelope over 1 KB (1,213 B), and every instance recovered in one call.

### 3.2 Hypotheses

- **H1 "The recent MCP fixes introduce regressions": refuted for this matrix.** 0 REGRESSION classes in 126
  attributions. The 4 FAILs are UNRELATED. The pass rate rose against both baselines (opus 40 → 41 of 43, sonnet 36 →
  40 of 41).
- **H2 "D204/D205 (handlers by default) costs calls where invalid data is intended": confirmed, small.** 3 calls in the
  2 S32 cells. 0 where the worker had read the NodesTestCase guidance (S1-opus, S7-sonnet).
- **H3 "D249 hides out-of-scope explicit targets": refuted as a regression.** The silence is D86's pre-existing gap.
  D249 only stopped the by-name pass from repointing them, and `repointed` is 0 everywhere.
- **H4 "Cost moved with the recent changes": refuted.** Opus totals are flat (−1 % turns, −1 % cost). Sonnet is
  +3 % turns and +7 % cost on the 38 comparable cells, driven by blind calls and JSON envelopes, not by a changed tool.
- **H5 "Restarting MPS before every cell slows the server side": unmeasured.** Opus server time rose 20 % with 2.5 %
  fewer MCP calls, spread thinly over MAKE, check, parse and print. That is consistent with cold JVMs, but round 53
  restarted before 39 of 43 cells too, so the difference is not isolated.
- **H6 "Fewer `blueprint.py` runs explain the rise in `INVALID_JSON` (S1–S40b 9 → 13, opus 4 → 8)": plausible,
  unconfirmed.** Opus Bash runs
  of `blueprint.py` fell from about 27 to 20 and ad-hoc Python rose from 69 to 95 (`families.tsv`
  `Bp_shipped_script` 52 → 26 over S1–S40b). Whether a skill revision moved this is not established.

### 3.3 Defects (docs vs tool behaviour)

I deduplicated the 73 observer candidates (`observer/candidates.txt`) against `defects.md` and `defects-archive.md`,
then checked the medium ones and every refuted one against the transcripts (`show_steps.py`) or the skill text.

**New product and doc defects, D269–D293** (entries in `defects.md`; S = server, D = docs):

| id | kind | sev. | what | evidence |
|---|---|---|---|---|
| D269 | D | low | editor-test references do not say that deliberately invalid test data needs `runConstraintHandlers:false` (recent D204/D205 cost) | `S32-opus-1:44-46`, `S32-sonnet-1:63-65` |
| D270 | S | low | a nested JSON object or array where a string or object is expected → `INTERNAL_ERROR UnsupportedOperationException: JsonObject`, or the raw Gson "Expected a JsonObject but was JsonArray" | `S12-opus-1:26`, `S24-sonnet-1` evaluator, `S39a-sonnet-1:13` |
| D271 | S | low | reference near misses answered with a bare NOT_FOUND: no `@stereotype`, `r:` without `(model)`, a name in the node-id slot stored unresolved | 13 envelopes, see §3.1 item 3; `S57-sonnet-1:33` |
| D272 | S | low | `create_run_configuration` and `model_dependency` NOT_FOUND for model or module names list no candidates; one bad stub refuses the whole batch | `S39a-opus-1:86`, `S39b-opus-1:50`, `S34-opus-1:22`, `S35-sonnet-1:44` |
| D273 | S | medium | `insert_root_node_from_json` returns the whole inserted root by default: 453 nodes, 74,566 chars, over the client limit | `S40b-sonnet-1:60→61` |
| D274 | S | medium | blueprint children in a deprecated containment link (`ClassConcept.staticMethod`) are accepted silently; the check is silent and the editor shows an empty class | `S48-sonnet-1:37` (`observerNote`) |
| D275 | S | medium | values of an undeclared (deleted) property are invisible to MCP: the check reports 0 errors or an empty `problems[]`, and `SET PROPERTY` answers NOT_FOUND; only the Console clears them | `S28-sonnet-1:32, :47` (~7 calls), S52 evaluators × 2 |
| D276 | S | medium | `parse_java_and_insert` `replace` on a root is refused without naming a route | `S38b-sonnet-1:54` (~10 calls), `S38b-opus-1:82` (~4) |
| D277 | S | low | `parse_java_and_insert`: an ambiguous simple class name from two imported stub models is reported as `Unresolved reference` 46 times | `S38b-opus-1:79`, `S38a-opus-1:47` |
| D278 | S | low | `alter_structure UPDATE_CONCEPT_*` creates a missing feature, or deletes one when `dataType` / target is absent, and answers bare `data:true` | `S27-sonnet-1:12`, `S27-opus-1:17`, `S29-sonnet-1:13`, `S51-sonnet-1:16` |
| D279 | S | low | `update_node SET CHILD` returns the parent, not the new child, and a delete returns no `removed` field | `S34-sonnet-1:47, :62`, `S39b-sonnet-1:23-24`, `S49-sonnet-1:20-30` |
| D280 | D | low | the join example in `inference-rules.md:50-56` (added in `f512a3b60453`) reads like BaseLanguage `foreach` (PLAUSIBLE) | `S55-opus-1:23-31` |
| D281 | S | low | D253 follow-up: the PLAN `output.location` names the model-namespace folder, not where every root lands | `S53-opus-1:46-48`, `S53-sonnet-1:37` |
| D282 | S | low | D204/D205 warning wording: "skipped referent set handler" on plain unresolved references, a setter read-back warning on a derived getter, "kept the previous value (unset)" on a new node | `S1-sonnet-1:52`, `S20-opus-1:89`, `S32-sonnet-1:63`, `S48-opus-1:15`, `S55-sonnet-1:25`, `S57-sonnet-1:33` |
| D283 | S | low | MPS-40588: PLAIN TEXT prints an unlabeled `false` for a checkbox component cell (verify first) | `S59-opus-1:29` |
| D284 | S | low | D251: `pendingModuleMigrations` counts scripts, not module × script pairs | `S52-opus-1:49` |
| D285 | S | low | `search_root_node_by_name` answers `ok:true []` for existing roots about 64 s after an MPS start, with no warning | `S17-sonnet-1:21` (4 calls) |
| D286 | S | low | `create_module` for a solution requires `directory`, with no default (third and fourth instance after r44/r45) | `S7-sonnet-1:20`, `S55-sonnet-1:35` |
| D287 | S | low | `query_dataflow` on a `ClassConcept` gives an empty program and the misleading warning "language was not rebuilt" | `S14-sonnet-1:5` |
| D288 | S | low | `query_nodes FIND_USAGES rootsOnly:true` silently returns `[]` when every usage is a child node | `S37-opus-1:28` |
| D289 | S | low | `print_node editorHints` with two applicable editors: no warning, while MPS logs SEVERE and skips one | `S39a-opus-1:74` |
| D290 | S | low | `fixReferences.stillBroken` is a false alarm for by-name build macro references that resolve right after | `S40b-opus-1:73-77` (2 calls) |
| D291 | S | low | `parse_java_and_insert`: a static call by FQN stays `UnknownDotCall` when the class's `packageName` differs from its model name | `S50-sonnet-1:30, :35` (~6 calls) |
| D292 | S | low | `SYNC_VERSION` answers `changed:false` without saying what already bumped the version | `S25-opus-1:28`, `S26-opus-1:28`, `S26-sonnet-1:32`, `S29-opus-1:22` |
| D293 | S | low | a failed MAKE answers `"Make failed: "` with an empty cause | `S28-sonnet-1:31` |

**Harness defects, A22–A27:**
- A22: the call-log listener records an `INVALID_REQUEST` as `ok:true` (`S56-sonnet-1:16`).
- A23: `GT_generator_test_writes` counts per write, while S18 criteria expect ≥ 3 per root (`S18-opus-1:28`).
- A24: S35 and S38a PLAIN TEXT pins are stale after D144.
- A25: `build-shared-criteria.md:85-86` assumes an Ant `generate` writes nothing to `dist/MPS/system/log/idea.log`
  (`S40a-opus-1:28`).
- A26: workers share `$TMPDIR` (the S41 `gw` contamination; `kaja`, `bp`, `alerts` leftovers; the lost S60 blueprint).
- A27: `analyze_runs.py` counts a call to a non-existent tool and a `projectPath`-mismatch rejection as server calls
  (surplus −1 in `S22-sonnet-1`, `S54-sonnet-1`).

**Open entries with new evidence (rows updated):**
- D86: the out-of-scope explicit target is still silent; under D249 that is the expected path (`S50-sonnet-1:45→52`,
  `S24-sonnet-1:93→94`).
- D128: its D half is re-measured (0 `TypeKeyStatement` rejections in S7- and S17-sonnet). The S half widens to
  unknown child and reference roles (`S1-sonnet-1:50`, `S22-sonnet-1:54`).
- D129: `S32-opus-1` evaluator.
- D139: `ParenthesisedExpression` a third time (`S20-sonnet-1:62`), `ParenthesesExpression` (`S45-sonnet-1:49`),
  `CountOperation`, `NPEEqualsExpression` × 2, `SizeOperation` × 2, `FirstOperation`, `SParentAccess`,
  `SemanticDowncastExpression`, `ClosureParameterReference`, `ForeachVariable`: 14 envelopes.
- D143: `X_outside_project` 58 in 12 cells, and a sibling checkout read (`S30-sonnet-1`).
- D209: `S45-sonnet-1:43, :46` (qualified signature).
- D90: the S32 and `S38a-sonnet-1:117` warnings were read and acted on; there is still no evidence for the
  batch-failing half.

**Archived or retired:**
- Watch rows retired: D214, D225 and D249, each absent where exercised (§1.3; the entries were archived on
  2026-12-05/06).
- A10 archived: its mitigation held over 137 `shutdown` → `start` → SMOKE cycles; every SMOKE had `serverLines ≥ 1`
  and its own pid.
- A21's archived row is annotated: obsolete, with no artefact in `S45-opus-1`.

**Watch rows kept:**
- D80: not exercised (126 cells in 126 processes, 0 `reload_all`).
- D86: S1 and S2 absent (0 "is not a subconcept of"); the S50 and S24 evidence above.
- D88: 18 envelopes (S1–S40b 9 → 13 like for like); the row stays.
- D215: its signature path, a dry run with a refused value, was not exercised. 12 dry runs, none with a refused
  value; the row stays.
- A9: 2 worker instances, `S39a-opus-1:84` and `S38b-opus-1:36`.

**Not filed** (model quirks, single slips with a clear message, or refuted):
- sonnet called a lowercase `bash` tool 11 times in 11 cells (r51: 5);
- 3 `alter_nodes` calls passed `timeout`: D158's rejection named the allowed keys (`S12-sonnet-1:29`,
  `S21-sonnet-1:105`, `S39a-sonnet-1:62`);
- a hallucinated `find_static_label_target` (`S22-sonnet-1:106`);
- `VariableReference` to a collections `ForEachVariable` (`S1-sonnet-1:55`, `S22-sonnet-1:59`, `S55-sonnet-1:28`).
  The pattern is documented in `mps-collections-and-closures/references/foreach-statements.md:38`, and the
  assignability error names both concepts;
- caret cell ids inside an editor component (`TH_property_name`). They **are** documented in
  `mps-tests/references/editor-test-case/cell-ids.md:7` and routed from `editor-test-case.md:10` and
  `common-failures.md:29`. The workers read past them (`S33-opus-1:93-101`, about 9 calls; `S49-opus-1:59`;
  `S49-sonnet-1:72`). A pointer in `root-and-caret.md:20` is a cheap D if it recurs;
- `S43-opus-1:30` (refuted, see §2);
- `S6-opus-1:10`: the generator location exists (1 call);
- `S7-sonnet-1:24`: `module_dependency` key names (the message names them);
- `S11-opus-1:13`: a 1,346 B `IS_SUBTYPE` answer spilled to a temp file (the `maxInlineBytes` threshold);
- `S20-opus-1:89`: a by-name reference to `$price` given as `price`;
- `S28-sonnet-1:29`: `alter_structure` key names (named by the message);
- `S31-sonnet-1:19`: `search_concepts` did not surface `MatchingLabelStyleClassItem`;
- `S33-opus-1:62`: grepped `.msd` / `.mps` as text, a rule breach;
- `S38b-sonnet-1:51`: stubs unresolved after imports (unreproduced);
- `S43-sonnet-1:32`: `search_concepts` has no language filter (`modelReference` / `scope` exist);
- `S52-sonnet-1:61-62`: `haltOnPrecheckFailure:false` keeps no record of what it overrode;
- `S57-opus-1:11`: a redundant-looking `addedUsedLanguages` (harmless, unverified);
- `S2-sonnet-1`: the evaluator's comma-separated `conceptRefs`.

### 3.4 Remedies (proposed; none implemented)

| remedy | tier | owner | contract | saving | risk |
|---|---|---|---|---|---|
| D271 / D272 near-miss candidates | S | mcp-tools | On NOT_FOUND for a model, module or `startingPoint` name: try `<name>@<stereotype>`, resolve an `r:<uuid>` without a model name by uuid (or say that the name is missing), list the closest names (`ConceptSuggestions`-style ranking). `model_dependency` names the bad entry and keeps the rest only if the batch contract allows (today: atomic) | ≈ 17 turns per full round | low; the atomic batch must stay atomic unless decided otherwise |
| D139 edit-distance tier | S | mcp-tools | already specified in D139 | ≈ 20 turns per round | low |
| D273 summary by default for large inserts | S | mcp-tools | `insert_root_node_from_json` returns `responseDetail:"summary"` above N nodes and says how to get the tree | 1–2 turns plus a token spike per build cell | changes a default; workers that read ids from the tree need the summary's ids |
| D275 undeclared-property visibility | S | mcp-tools | the check reports "property X does not belong to concept C" per node; `SET PROPERTY` with `null` on an undeclared property clears it | ≈ 7 turns where hit | low |
| D276 root replacement route | S | mcp-tools | the refusal names `update_root_node_from_json` or `CLASS_CONTENT` into the root | ≈ 10 turns where hit | none |
| D269 / D280 doc lines | D | skills | D269: one sentence in `editor-test-case/root-and-caret.md` (and `menus-deletion-completion.md`) on invalid test data. D280: rewrite the join example with the collections `foreach` and `SLinkListAccess` | 1–3 turns each | low |
| D88 / H6 `blueprint.py` first | D | skills | the node-editing rule that deep blueprints go through `blueprint.py` (unchanged); first establish why opus used it less (H6) | ≈ 18 turns | none |
| Sonnet blind calls (family 1) | — | host | no MCP-side remedy with evidence. A ToolSearch-first line already exists in the workflow skill; the remaining lever is host schema loading | ≈ 58 turns (sonnet) | — |
| A26 per-worker `TMPDIR` | harness | observer | `run_worker.sh` sets `TMPDIR=$RUNS/<id>-tmp` (created empty) and archives it with the run | removes cross-run contamination; keeps blueprints for `families.py` | an MPS-side temp path must still be under `java.io.tmpdir` (D3): pass the same dir to MPS or accept the server's temp dir for `*.json` inputs |

Candidates with **no evidence** this round: a server composite for "parse then print the placeholders" (family 7 is
real, but the cost is spread thin); any change to D204/D205 defaults (their cost was 3 calls, all where the docs gap is
D269); any remedy for D80 (not exercised).

## 4. Harness findings

- **H1. A restart before every cell is affordable and clean.** There were 137 `shutdown` → `start` → `wait` → SMOKE
  cycles (`observer/cell.sh:56-58`). Every SMOKE had `serverLines ≥ 1`, and each cell's `mpsPid` equals its SMOKE's.
  That retires A10's open question (archived). The D80 watch was therefore not exercised. The cost is cold-JVM server
  time (§3.2 H5) and about 3 SMOKE turns per cell. The SMOKE floor is 96 K tokens at $0.012 (sonnet) to $0.025 (opus) median each.
- **H2. D144 moved PLAIN TEXT pins outside S39 (A24).** The runbook step-1a gate re-pinned S39 (62/62, 67/67), but the
  S35 `FIXTURE.md` pins (NegateAndAlter, RemoveNot, Repeat_Editor) and the S38a AlertBook_Editor pin differ only in
  leading whitespace. The evaluators accepted them by judgement. Lesson 58 asks for a grep of `fixtures/inputs/*/` for
  pins before the round; this round's gate covered only S39 (lesson 66).
- **H3. `$TMPDIR` is shared across workers (A26).** Lesson 53's sweep is not enough:
  - `S41-sonnet-1` found `S41-opus-1`'s `$TMPDIR/gw` (`gen.py`, `expected.conf`, blueprints);
  - `S40b-sonnet-1` found 18 stale files in `$TMPDIR/bp`;
  - S35's `/tmp/kajak` and `$TMPDIR/kaja` made S40's preflight item 5 unclean (`S40a-opus-1` `observerNote`);
  - the observer kept what it moved aside in `observer/tmp-leftovers/` (`alerts`, `alerts_base`, …).

  A shared folder also loses evidence. `S60-opus-1`'s `$TMPDIR/sol.json` is gone, so its `RC_runner_aspect_writes` and
  `RC_required_plugin_writes` read 0 although the model has both. `analysis.md` asks for `<run-id>-blueprints/` copies
  only for S25–S29 (and S51). S60, S53 and other cells whose counters read temp-file blueprints need the same, or a
  per-worker `TMPDIR` that is archived with the run.
- **H4. Stale rehearsal scratches in `workspace/` (lesson 67).** Before `S55-opus-1`'s evaluation, a 12-07 rehearsal
  copy was opened instead of the run's scratch. The observer noticed, restarted MPS again, and evaluated on the right
  copy (the `observerNote`). Lesson 64's "archive each run's scratch before the next launch" applies to rehearsal
  scratches left from earlier days too.
- **H5. S60 side effect: one port sample.** `S60-sonnet-1` `ports.log`: the dist MPS listened on `127.0.0.1:63344`
  during `runMPS` (03:19:33, one sample); not seen in `S60-opus-1`. Under `build-shared-criteria.md` this is a finding,
  not a gate: the second-endpoint risk of a run-code MPS. Recorded, not filed. Re-check the sampler interval before
  calling it a product side effect.
- **H6. The build criteria assume a quiet `generate` (A25).** An info-level Ant `generate`, run by `S40a-opus-1` at
  step 28 for diagnosis, wrote 33 INFO lines into `dist/MPS/system/log/idea.log`. Read literally, criterion 0 would
  fail a correct run.
- **H7. The analyser's surplus warnings are false alarms (A27).** Neither call reached the server:
  - `S22-sonnet-1:106` called a non-existent tool;
  - `S54-sonnet-1:31` sent a `projectPath` ending in `@0159` instead of `T0159`, and the platform rejected it before
    dispatch.

  Neither form is in the analyser's rejection signatures.
- **H8. The call log under-counts errors (A22).** `S56-sonnet-1:16` (`search_concepts` without `searchTexts`) is
  `ok:true, errorCode:null` in the call log, while the transcript shows the `INVALID_REQUEST`. `server_errors` is a
  lower bound.
- **H9. The driver's URL race is fixed** (`cell.sh:13`, a retry loop on `mps_control.sh url`). Its only cost was the
  aborted first `S20-sonnet-1` launch (unused scratch `S20-sonnet-1-20261208T1409`, `observer/notes.txt`).
- **H10. zsh glob aborts, workers and analysis.** There were 2 worker instances (A9 watch). In this wrap-up's own
  analysis, a glob over `archive/runs/r53/S*-sonnet-1-worker.jsonl` aborted one command line with "no matches found"
  (r53 has no sonnet runs). Any driver or analysis line that globs over runs needs `setopt null_glob` or a `find`
  (lesson 68).

## 5. Next

**Applied after the review (2026-12-09, uncommitted, on the user's decision):** criteria edits for S12 (criterion 5),
S20 (criterion 6e, also `coverage/generator.md` and `scenarios.md`), S11 (Q3), S18 and S17 (criterion 1 `models` list),
S48 (deprecated `staticMethod` link recorded, not failed) and `coverage/build-shared-criteria.md` plus S59/S60 (the
`dist/` check ignores `system/log/idea.log`); S43 left unchanged (its prompt is frozen and accepting the element checks
would remove the gap the cell discriminates on). A24: S35 and s31 (AlertBook_Editor) pins re-pinned, layout only. A26:
per-worker `TMPDIR` in `run_worker.sh`. Workspace: the 28 scratches `cleanup.md` allows were deleted
(`notes/cleanup-applied-20261209.txt`); 201 stay under its rules.

**Proposed `done_criteria.md` changes** (from the `observerNote`s; not applied, because the evaluator does not edit
criteria):
- **S12 criterion 5.** Accept an extra, documented helper or probe model (`scratchplus`, `scratch_plus`) beside
  `Probe`. This is the second consecutive opus FAIL on this letter (r53, r57).
- **S20 criterion 6e.** Accept a `TemplateDeclarationReference` to a template with context as well as
  `InlineTemplateWithContext`, or put the in-line form into the prompt. Second consecutive opus FAIL.
- **S43 criterion 1.** Either name the list-size check in the prompt, or accept the five element checks. Sonnet missed
  it in rehearsal 2 and in this round.
- **S11 Q3.** State which rule must be credited when the body credits `Assignment`.
- **S31.** Nothing in the criteria. The prompt could say "work through all items without stopping to ask" if the
  study wants to suppress the headless check-in (`S31-sonnet-1`).
- **S48.** Reject (or flag) members stored in a deprecated containment link (`ClassConcept.staticMethod`), until D274
  makes the tool refuse them.
- **S18 criterion 1.** Say that "scope models" needs a `models` list; align the `GT_generator_test_writes ≥ 3`
  expectation with the per-write counter (A23).
- **S35 and S38a pins.** Re-pin after D144 (A24), like S39 in `83e11fb190c5`. Extend step 1a's gate to every PLAIN
  TEXT pin.
- **`build-shared-criteria.md:85-86`.** Accept INFO lines that the worker's own diagnostic `generate` writes to
  `idea.log`, or move that log out of the dist tree (A25).

**Product and skills** (owners: mcp-tools server, skills):
- The medium items first: D273, D274, D275, D276.
- Then the cheap S items with recurring evidence: D271, D272, D139 (already specified).
- Docs: D269, D280.
- The recent-change follow-ups: D281, D282, D283 (verify), D284.
- Add a unit test that a refused `model_dependency` batch imports nothing (from `S30-sonnet-1:103`).

**Harness:**
- A26: a per-worker `TMPDIR`, mind D3.
- Copy temp-file blueprints to `<run-id>-blueprints/` for every cell whose counters read them, before the `$RUNS` move.
  Done differently (2026-12-09): with A26 the observer moves the run's `workerTmpdir` to `$RUNS/<id>-worker-tmp/`
  (runbook card step 6), and `families.py` reads blueprints from there (path relative to `workerTmpdir`, else the
  basename) as well as from `<run-id>-blueprints/`; only `/tmp` files still need moving by hand.
- A27, A22, A23.
- Archive stale rehearsal scratches before a round (H4).

**Re-measure next round:**
- D88: whether `INVALID_JSON` falls back to round-53 levels, and H6.
- The sonnet blind-call rate.
- D139 and D271 if fixed.
- D215's warning path with a refused value in a dry run, if a cell ever does one.
- The D80 watch stays unexercised while every cell restarts.
