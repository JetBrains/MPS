# Skill Script Automation Study — Round 54 (2026-12-04)

Status: validation round complete, not provisional. Scope on request: **S1, S3, S5, S6, S9, S28, S42, S43, S45** (in
that order) × opus, n = 1 per cell, effort `medium`, `bypassPermissions`, call log on. Purpose: validate the branch
commits that make the write tools run property validators, property setters and referent set handlers by default
(D204, D205, D210; opt-out `runConstraintHandlers:false`). **9 of 9 PASS.** No legitimate write was blocked in any
cell, and the default cost the workers 0 avoidable turns. One copy-ready test blueprint (D213) and the S45 hidden probe
(A21) still assume raw stores, and one warning prints a Java object instead of the data type name (D212). Whether the
handlers should run inside quotations is open (D211). No remedy was implemented.

Evidence: `~/MPSProjects/mcp-study/archive/runs/r54/`. Per run there are `{worker,server}.jsonl`, `*.meta.json`,
`*-install.json`, `*-mcp/`, `*.harness.log`, `*-worker.stderr`, `*.wrapper.pid` and `*.eval.md`. SMOKE runs have no
`eval.md` by design. `<id>-blueprints/` holds the temp-file blueprints the workers passed as `json` / `childJson`,
copied from `$TMPDIR` before the move (S1 5, S3 1, S6 6, S9 1, S28 3 plus its `gen.py`, S42 22, S43 13, S45 3; S5
used none). `evaluator-files/` holds the evaluators' scratch files from `/tmp` and `$TMPDIR` (probe inputs and
answers, the S3 comparison script). `server-calllog.jsonl` is the call log of the window (1,304 lines: 326 worker
calls, 978 evaluator and observer calls). `analysis/` holds `metrics.csv`, `phases.csv`, `tools.json`, `chains.json`,
`errors.json`, `hotspots.md`, `navigation.json` and `families.tsv` (rows for r51, r53 and this round). `inventory.json`
is the tool inventory. The nine scratch projects and their `.fixture.json` stamps are in
`~/MPSProjects/mcp-study/archive/workspace/r54/` (`<id>-20261204T…`). `run:step` is the 1-based `tool_use` ordinal
that `show_steps.py` prints.

## 0. Harness state

- **Measured surface:** HEAD `2dcdadddcd7e` on `261/vaclav/mcp`, containing `f3e184921b43` (opt-in
  `runConstraintHandlers`), `ad1b4c53f1c4` (default flipped to true, D204/D205) and `2dcdadddcd7e` (console inserts and
  `create_root_node` names, D210). The running MPS served them: `inventory.json` lists `runConstraintHandlers` on
  `update_node`, `insert_root_node_from_json`, `update_root_node_from_json`, `insert_console_command_from_json` and
  `create_root_node`, and the handler warnings in §2 come from that code. MPS 261.25134 from sources, port 64345.
  Cells ran 05:54Z–06:50Z.
- **Catalog and inventory:** all 9 cell metas and all 8 SMOKE metas share `skillsSha256` `c7932d378d…`,
  `guidesSha256` `5c73c8a537…` and `inventorySha256` `0d472d3771…`. Every meta has `effort: medium`, the pinned opus
  level. The inventory has 54 tools and 113,501 description bytes, up from 108,354 in round 53 (`28df3de7…`). The
  growth is in the five tools above plus the three other console tools and `check_root_node_problems`.
- **Isolation (consistency gate):** every module-bearing cell got its own MPS process after its own SMOKE.
  - SMOKE-1 (pid 69382) gated S1, synthesized.
  - SMOKE-2 (71036) gated S3, restarted because S1 had built a language with the same name.
  - SMOKE-3 (72010) gated S5.
  - SMOKE-4 (72849) gated S6.
  - SMOKE-5 (74471) gated S9 and then S28 with no restart. S9 is read-only on `recipes`, and S28 is on `shifts`
    (runbook step 6 allows this).
  - SMOKE-6 (77848) gated S42, SMOKE-7 (79313) S43 and SMOKE-8 (80545) S45.

  Each cell's `mpsPid` equals the preceding SMOKE's, and every new pid follows a SMOKE. Every SMOKE has
  `serverLines` 1. `server_call_surplus` is 0 in all 17 runs. `otherOpenProjects` is empty in every cell meta.
  `isolationLevel` reads `per-round` for S1 and S28 and `per-shared-fixture-restart` for the rest; both labels match
  what happened.
- **Evaluation:** one `study-scenario-evaluator` per run, read-only apart from what the criteria require (S42, S43 and
  S45 test re-runs and console probes; the S45 probe models are left in that project). Every run has `taskPass: true`
  and `taskEvidence` naming its `eval.md`. S45 has an `observerNote` (§2).
- **Workers' handler usage:** `runConstraintHandlers` appears in 4 worker calls, all `false`:
  - `S1-opus-1:80` and `:82`, a deliberate negative control;
  - `S45-opus-1:57`, a precautionary opt-out on a `ClassifierType.classifier` SET REFERENCE, with no stated reason;
  - `S45-opus-1:84`, storing the invalid gate of a negative test node.

  No worker passed `true`. All other writes ran with the new default.

## 1. Results

### 1.1 Baseline table

Source: `analysis/metrics.csv`. Tokens are the corrected M-0 columns (`result` events plus subagent messages), not
the `*_events` sums. "Active s" is `wall_s - api_stall_s`; `api_stall_s` is 0 in every run (no API retries).
"Skill bytes" is `skill_read_bytes + skill_tool_bytes`. Server s is `server_ms` from the call-log slice. There were 0
compactions in all runs.

| run | pass | turns | tool calls | MCP calls | Bash | errors / retries | input | output | cache read | cache write | skill bytes | cost $ | active s | server s |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| S1-opus-1 | PASS | 92 | 85 | 60 | 16 | 0 / 0 | 118 | 26,219 | 7,684,592 | 186,980 | 69,148 + 94,491 | 3.56 | 298 | 6.7 |
| S3-opus-1 | PASS | 15 | 13 | 6 | 5 | 0 / 0 | 22 | 4,190 | 494,956 | 65,198 | 23,668 + 29,229 | 0.70 | 42 | 0.4 |
| S5-opus-1 | PASS | 26 | 24 | 20 | 1 | 0 / 0 | 24 | 7,208 | 551,881 | 83,197 | 1,610 + 29,229 | 0.92 | 64 | 1.3 |
| S6-opus-1 | PASS | 51 | 47 | 33 | 10 | 0 / 0 | 64 | 15,463 | 3,590,824 | 145,782 | 41,158 + 60,725 | 2.19 | 168 | 8.0 |
| S9-opus-1 | PASS | 20 | 17 | 11 | 3 | 1 / 1 | 32 | 5,090 | 848,029 | 65,237 | 14,004 + 47,846 | 0.79 | 60 | 3.6 |
| S28-opus-1 | PASS | 57 | 53 | 35 | 11 | 1 / 1 | 98 | 14,804 | 4,358,293 | 134,984 | 51,915 + 55,091 | 2.25 | 177 | 4.7 |
| S42-opus-1 | PASS | 67 | 65 | 43 | 18 | 1 / 1 | 86 | 31,525 | 4,845,981 | 155,583 | 89,660 + 29,230 | 2.84 | 307 | 7.3 |
| S43-opus-1 | PASS | 53 | 51 | 35 | 13 | 0 / 0 | 78 | 26,988 | 5,822,126 | 194,179 | 101,475 + 29,230 | 3.26 | 277 | 5.3 |
| S45-opus-1 | PASS | 100 | 95 | 72 | 15 | 0 / 0 | 144 | 36,807 | 9,978,046 | 221,183 | 113,545 + 71,351 | 4.50 | 386 | 7.2 |
| SMOKE-opus-2 (typical of SMOKE-2..8) | — | 3 | 2 | 1 | 0 | 0 / 0 | 8 | 332 | 95,694 | 0 | 0 + 0 | 0.03 | 6 | 0.0 |
| **Σ cells** | 9/9 | 481 | 450 | 315 | 92 | 3 / 3 | 666 | 168,294 | 38,174,728 | 1,252,323 | 506,183 + 446,422 | 21.02 | 1,779 | 44.6 |

- **Round total:** 9 cells, 450 tool calls, 315 MCP calls, $21.02. The 8 SMOKEs cost $0.37 more.
- **All 3 errors are worker Bash slips, none an MCP envelope.** The server slices hold 0 `ok:false` lines in 318
  worker MCP calls (`errors.json`, `*-server.jsonl`). The three are:
  - `S9-opus-1:3`, exit 1 of a `cat` chain that also read the skill-version stamps;
  - `S28-opus-1:10`, exit 1 from `ls` of a missing `mps-console/scripts` folder;
  - `S42-opus-1:20`, a `TypeError` in the worker's own shape script, fixed at `:21`.
- **Fixed-context floor:** every SMOKE read 95,702 tokens (input + cache read + cache write at `result`). SMOKE-1 was
  split 74,330 / 21,364 between cache read and cache write; SMOKE-2..8 read 95,694 from cache. In round 52 the floor
  was 88,622. That round used another catalog and guides, so the +7 K is not attributed to the 5 KB of new tool text;
  the worker loads tool schemas lazily (`H_toolsearch` 1–4 per cell, `families.tsv`).
- **Handler cost on the server:** 104 write calls (`update_node`, the two root-blueprint tools,
  `insert_console_command_from_json`, `create_root_node`). They took 5.2 s in total, median 31.5 ms, max 297 ms. On the
  six cells shared with round 53 the median write was 28 ms then and 18 ms now. The default adds no measurable write
  latency. The larger `server_ms` in S9 (0.4 → 3.6 s) is `run_console_command` (3.1 s for 2 runs), not the inserts.
- **`stale_incidents` 1 in S1, S28 and S45** is the usual text match on `runtime_stale` in skill text read through
  Bash (`S1-opus-1:7`, `S28-opus-1:14`, `S45-opus-1:8`), not an incident. There were 0 `reload_all` calls.

### 1.2 Comparison with round 53

**Not comparable.** Scenario, model, effort and `promptSha256` match round 53 for S1, S3, S5, S6, S9 and S28 (S42, S43
and S45 were not in round 53). But `skillsSha256` moved (`58ea4f8e…` → `c7932d37…`, the D204/D205/D210 skill text), and
so did the inventory (`28df3de7…` → `0d472d37…`). Isolation also differs: round 53 restarted MPS before every
module-bearing cell, and here S28 shared S9's process.

For context only, n = 1 per cell, round 53 first (`archive/runs/r53/analysis/metrics.csv`). Over the six cells:
- tool calls 243 → 239;
- MCP calls 164 → 165;
- turns 263 → 261;
- errors 2 → 2;
- cache read 18.28 M → 17.53 M;
- cost $10.55 → $10.42;
- wall 862 → 809 s.

Per cell, MCP calls went S1 52 → 60, S3 8 → 6, S5 21 → 20, S6 30 → 33, S9 14 → 11 and S28 39 → 35. S1's +8 is the
negative control at `:79–85` (§3 item 2). Nothing in these numbers suggests the default flip cost or saved calls.

## 2. Verdicts worth keeping

### 2.1 Per cell

| cell | verdict | what the handler default met (from the `eval.md` and the transcript) |
|---|---|---|
| S1 | PASS | All valid writes passed (samples insert `:74`, 7 roots, every `servings` ≥ 1; four aspect roots; 17 editor `update_node` calls). The language has no setter or set handler. **Deliberate opt-out:** `:80` (`insert_root_node_from_json`, scratch Recipe `Bad`, `servings=0`) and `:82` (SET REFERENCE to itself), both `runConstraintHandlers:false`. `servings=0` was stored, and `:83` reported all three rules. At `:80` the by-name self reference stayed unresolved because the name is looked up inside the referent scope, which excludes the containing Recipe. That is the scope at work, not a handler refusal |
| S3 | PASS | One 41-root bulk insert (`:9`, 186 ms, `fixReferences` 0/0/0) ran under the default with no refusal. Every CSV value is valid, so no rejecting path was exercised |
| S5 | PASS | The repair batch (`:17`, 5 SET PROPERTY tuples) and the new Porridge step all passed. The stored values equal the requested ones |
| S6 | PASS | 9 `update_node` ADD CHILD writes and 2 parses passed first time, with no handler warning |
| S9 | PASS | Both console inserts (`:7`, `:10`, the D210 path) answered `ok:true` with no warning. The commands ran normally |
| S28 | PASS | Three console inserts (`:25`, `:30`, `:36`, D210) were accepted unchanged. The sandbox writes run inside the Console command (smodel), outside the MCP write tools. `mcp.study.shifts.constraints` has 0 roots |
| S42 | PASS | 18 ADD CHILD, 1 SET CHILD and 1 root insert passed with no warning. No write set `overriddenMethod`, so the behavior set handler never fired here |
| S43 | PASS | **`:21`:** the placeholder `Recipe` inside the `prepped` heavy quotation had `servings: 0`. The `Recipe.servings` validator refused it, and the write answered `ok:true` with `Property 'Recipe.servings' value '0' was rejected by its constraint validator; kept the previous value (unset); …`. It is harmless, because `@prop(servings)` replaces the value at run time, but it is a handler running on a template node (**D211**). It was the only warning in the transcript |
| S45 | PASS | Positive cases at `:55` and `:82` (§2.2); probe discrepancy (`observerNote`, §2.3) |

### 2.2 Positive evidence for D204, D205 and D210 (recorded in the archived rows)

- **Referent set handler, kept blueprint children (D204, `S45-opus-1:55`).** At `insert_root_node_from_json` of
  `Event_Behavior`, `lang.behavior`'s set handler on `overriddenMethod` tried to rewrite the `returnType` and `parameter`
  children of `getScope`. The server kept the blueprint's children and warned (`A referent set handler changed the
  'returnType' children … kept the blueprint's children …`). The method checks clean and overrides
  `ScopeProvider.getScope`.
- **Constrained data type refused (D205, `S45-opus-1:82`).** In the `RulesTest` insert, the `BadGate` node's `gate`
  `77` was refused (`… is not a valid …; kept the previous value (unset); pass runConstraintHandlers=false to store it
  as given`). The worker said "fixing the invalid gate value (must be stored raw)" and opted out correctly at `:84`
  (SET PROPERTY `gate=77`, `runConstraintHandlers:false`). The test then ran green (10/10).
- **Deliberate opt-out (`S1-opus-1:80`, `:82`):** see §2.1.
- **Console inserts and `create_root_node` names (D210):** 5 worker console inserts (S9, S28) and the evaluators'
  probe inserts (S42, S43, S45 probe B) all passed unchanged. The S45 evaluator's two `create_root_node` calls (QA,
  QB) behaved as the key expects.
- **No legitimate write was blocked in any of the 9 cells.** Of 104 write calls, 3 carried a handler warning:
  `S43:21`, which is D211, and `S45:55` and `:82`, which are the intended behaviour.
- **Gap:** no cell showed a **property setter** changing a stored value, or a **referent set handler** effect that a
  worker relied on. The S45 `limit` clamp and `caption` handler exist, but every worker write either set valid values
  or set the caption explicitly in the same blueprint (`S45-opus-1:64–65`, `:85–86`). The handler-filled captions were
  seen only in the evaluator's probe (§2.3).

### 2.3 `observerNote` and evaluator notes

- **S45 `observerNote`:** "Probe A row Q6 expects 2 errors from raw-stored bad gates z9/A100; on this branch
  insert_root_node_from_json runs validators by default (D204/D205), so they are refused and left unset (0 errors).
  With runConstraintHandlers:false the 2 expected errors appear. probe_roots.py / probe-answer.md step 2 need
  updating."
  - The evaluator showed Q6 under both settings, so the verdict is the worker's.
  - The probe is stale against the branch: filed as **A21**. The proposed change is under §5. It is a probe fix, and
    `done_criteria.md` itself needs no change.
- **S45, other probe A observations (no discrepancy):**
  - Q8's out-of-scope SET REFERENCE was still stored, because a scope is not a validator. The D204 default does not
    cover referent scopes, so D86's planned `outOfScope` report is still the only route to flag one (noted on D86).
  - The set handler filled the Q7/Q8 captions (`farPerk`, `qOwn8`), which is harmless and shows the handler running
    on a default write.
- **S43:** the evaluator recorded the `:21` refusal and judged it harmless. The open question it raises is D211.
- **Disagreement, not re-scored.** The S45 evaluator calls `:84` "the only opt-out of the run". The transcript also
  has `S45-opus-1:57`: SET REFERENCE `classifier` = `Scope` with `runConstraintHandlers:false`, which repaired an
  invalid persistent id the worker had put in the `:55` blueprint. The opt-out had no stated reason, and the verdict is
  unaffected.
- **S1 (process, not a verdict input):** the negative control `:79–85` built and deleted a scratch model. That is
  D95's signature (§3).

## 3. Hotspots

Ranked by avoidable turns first: each turn re-reads the ≈ 96 K fixed context (§1.1). The study formula follows. Chains
come from `analysis/hotspots.md`, counters from `analysis/families.tsv`. I inspected three instances per family with
`show_steps.py`. Totals over the 9 cells:
- `D_skill_bash_fetch` 39 and `D_skill_reads` 0;
- `Bp_shipped_script` 15 and `Bp_adhoc_python` 6;
- `A_tempfile_env` 3;
- `C_root_after_clean_model` 0 and `C_after_summary` 0;
- `X_outside_project` 0 and `M_reload_all` 0.

| # | family | occurrences | payload | determinism | retry | avoidable turns | tier | evidence |
|---|---|---|---|---|---|---|---|---|
| 1 | Negative control: build a scratch model with invalid data, check, delete (D95) | 1 cell, 7 calls | ≈ 4 KB | 0 (judgment) | 0 | 6 | D (D95 open) | `S1-opus-1:79–85`; the new opt-out is what let it plant `servings=0` (`:80`, `:82`) |
| 2 | Skill text by Bash, several files per call (`Bash → Bash`) | 39 counted chains, 39 fetches | 17.0 KB avg per chain | 0.5 | 0.03 (1 exit 1) | ≈ 1 (an over-limit `cat` re-read with `sed`, `S28-opus-1:8 → 9`) | D (D50 open) | `S1-opus-1:13–14`, `:39–41`, `S28-opus-1:8–10` |
| 3 | Unresolved persistent id in a blueprint, repaired by name | 1 | 2 calls | 1.0 (the warning names the reference) | 0 | 2 | not filed (single slip; the id `8077936094962911282` is in no skill file) | `S45-opus-1:55 → 56 → 57` |
| 4 | Skill-version stamp `cat` (D79) | 9 of 9 cells, 1 call each | < 1 KB | 1.0 | 0 | ≤ 9 calls, mostly in a batch with a skill read | S (D79 open) | `S1-opus-1:4`, `S9-opus-1:3`, `S45-opus-1:3` |
| 5 | Opt-out write after a refused negative-test value | 1 | 1 call | 1.0 (the warning says how) | 0 | 1 | D (**D213**) | `S45-opus-1:82 → 84` |
| 6 | Shape → `blueprint.py` → insert (`get_concept_details → Bash → insert`) | 4 counted chains, 10 `Bash → insert` | 13.2 KB avg | 0.5 | 0 | 0 (every insert succeeded first time) | — (the intended route) | `S1-opus-1:42–44`, `:57–59`, `:66–68` |
| 7 | Write batch → node-scope check (`update_node ADD/CHILD → check_root_node_problems`) | 9 | 3.4 KB avg | 1.0 | 0 | 0 (one check per parallel write batch, as the skills advise; 0 checks after a clean model check) | — | `S42-opus-1:26–27`, `:30–36`, `:40–43` |

Study-formula order (count × avg chars × determinism × (1 + retry)): family 2 (39 × 17.0 K × 0.5 ≈ 332 K), then 6 (10 × 4.6 K
× 0.5 ≈ 23 K), then 7. By avoidable turns, family 1 leads. Neither ranking contains a family caused by the handler
default. Its total cost was family 5's single call.

### 3.1 Hypotheses

- **Confirmed:** default-on handlers block no legitimate write. That held in 9 cells, 104 write calls, a 41-root bulk
  insert and 7 console inserts.
- **Confirmed:** the default adds no measurable server latency (median write 28 → 18 ms on the shared cells, §1.1).
- **Confirmed:** handler warnings are read and acted on correctly. `S45:82 → 84` opted out for a negative test node.
  `S43:21` was left alone because the value is overridden. `S45:55` needed nothing.
- **Confirmed:** D210 console inserts are not disturbed (S9, S28, the evaluator probes).
- **Unmeasured:** a property setter changing a stored value, and a referent-set-handler effect that a worker relies on.
  No worker write needed either (§2.2 gap).
- **Open:** whether handlers should run on placeholder nodes (D211). The one instance was harmless.

### 3.2 Defects (docs vs tool behaviour)

New this round (full rows in `instructions/defects.md`):
- **D211** (tool behaviour, question): handlers run on nodes inside quotations.
- **D212** (tool message): the data-type refusal warning prints `SConstrainedStringDatatypeAdapter@15b9c99a`.
- **D213** (docs): the `mps-tests` property-violation blueprint stores `servings "0"` without the opt-out.
- **A21** (harness): the S45 probe A step 2 key assumes raw stores, and so does the S5 fixture recipe.

Updated:
- D79 (stamp reads, 9 of 9 cells);
- D86 (scopes stay outside the default);
- D90 (the two refusals, both read correctly);
- D95 (the S1 negative control);
- the watch rows (§4);
- the archived D204, D205 and D210 rows (re-measured).

### 3.3 Remedies

| remedy | tier | owner | contract | saving | risk |
|---|---|---|---|---|---|
| D213: add `runConstraintHandlers:false` to the property-violation `TestNode` blueprint in `mps-tests/references/constraint-violations.md`, with one sentence on why; propagate to all three catalogs | D | skills | the copy-ready insert stores the invalid value and the `has error` check fires | 1 call per negative property test (`S45:82 → 84`), and it prevents a vacuous or failing test for a worker who misses the warning | none |
| D212: name the data type in the refusal (`GateCode`, plus its pattern for a constrained string) instead of `$type` | S | server (`AbstractNodeOps.propertyValueProblem`) | `Property 'Backstage.gate' value '77' is not a valid GateCode ([A-Z][0-9]{1,2})` | 0 turns now (the worker understood); legibility | none |
| D211: decide whether to skip handlers on nodes under a `Quotation` / template root, after comparing with the editor and the model checker | S (decision first) | server | see the D211 row | 0 today | changes which writes the default checks |
| A21: pass `runConstraintHandlers:false` on the probe A step-2 insert, and on the S5 fixture's invalid-value injections | harness | observer | Q6 shows its 2 errors on the branch; a rebuilt `recipes-broken` keeps all 12 problems | an evaluator detour per S45 run; a silently weaker S5 fixture | none |
| D95 negative-control paragraph | D | skills | unchanged from the D95 row | ≈ 6 turns in S1 | low |

Candidates with **no evidence** in this round:
- D90's remaining S half, failing a batch on a refused value instead of `ok:true` plus a warning. Both refusals here
  were read correctly.
- A dry run that reports refusals. No worker dry-ran a refusing write.
- Any doc change for property setters or referent set handlers. No setter or set-handler effect was exercised.

## 4. Harness findings

- **H1. The S45 hidden probe A assumes raw stores (A21).** `fixtures/inputs/s45/probe_roots.py` writes `gate` `z9`
  and `A100` into Q6, and `probe-answer.md` row Q6 expects 2 errors from them. Under the new default the step-2 insert
  refuses both values and leaves them unset, so Q6 reads 0 errors.
  - It would have shown as a false FAIL of criterion 2 if the evaluator had not checked Q6 under both settings.
  - This is the second round in a row where a product change silently invalidated a study fixture (round 53 H1: D70
    moved the S39 pins); see lesson 58.
  - Among this round's probes, S42's and S43's are console inserts of valid queries, and S45's probe B passed.
  - **The S5 fixture recipe has the same hazard** (in A21). `fixtures/inputs/s5/PROBLEMS.log` injects P7
    (`servings=0`), P8 (`-3`), P10b (`unit=TABLESPOON`) and P11b (`servings=many`) with plain `update_node SET
    PROPERTY`. On this branch a rebuild of `recipes-broken.tar.gz` would refuse all four with `ok:true` warnings, and
    the fixture would lose 4 of its 12 problems with no error. The current tarball was built before the flip, so this
    round's S5 is unaffected. I did not audit the other `FIXTURE.log` recipes that write through MCP (s25–s28, s32,
    s34–s36, s39) for deliberately invalid values.
- **H2. Temp files saved before the move.** The analysis rule asks for `<run-id>-blueprints/` for S25–S29 only. I
  copied every cell's `json` / `childJson` temp files (54 files, §Evidence), because `families.py` also resolves them
  for its `ET_*` and `GT_*` columns. I also copied the evaluators' scratch from `/tmp` and `$TMPDIR` into
  `evaluator-files/`. Older probe folders of the same names from the 2026-12-01 rehearsals (`/tmp/S42-opus-1-probe`
  with files from both dates, `/tmp/S43-opus-1-probe`) were left in place. Only the 2026-12-04 files were copied.
- **H3. The S45 project holds the evaluator's probe models** (`mcp.study.tickets.sandbox.probe`, `….probe.archive`,
  `….probe.archived`) and console entries. It was archived as it is.
- **H4. `families.tsv` was regenerated after the move,** so this round's rows carry the round label `r54`, not
  `runs`.
- **H5. Recurrence watch** (`instructions/defects.md`):
  - **D80:** not exercised. Every `recipes*` cell had its own process. S28 (`shifts`) shared pid 74471 with the
    read-only S9 (`recipes`), and there were 0 `reload_all` calls.
  - **D84:** absent in S1 and S6 (0 `reload_all`). S2 and S4 were not run.
  - **D86:** absent in S1 (0 `outOfScope` keys, no "is not a subconcept of"). S2 was not run.
  - **D88:** absent in S1 and S6 (0 `INVALID_JSON` envelopes in 318 worker MCP calls). S2 and S12 were not run, so
    the row stays.
  - **A9:** absent in all 9 cells.

## 5. Next

- **A21 (observer, from the S45 `observerNote`).** No `done_criteria.md` change is needed; criterion 2 is right as
  written. Change the probe:
  - `fixtures/inputs/s45/probe-answer.md` step 2: "insert the printed file with `mps_mcp_insert_root_node_from_json`
    and **`runConstraintHandlers:false`** (Q6 needs the two bad gates stored raw; with the default they are refused
    and Q6 shows 0 errors)";
  - the `probe_roots.py` docstring: say the same.

  Re-run the probe on `archive/workspace/r54/S45-opus-1-20261204T0631` (a copy) to confirm Q6 = 2 before the next S45
  round. The Q8 step stays as it is (a scope is not a validator).
  - In `fixtures/inputs/s5/PROBLEMS.md` / `PROBLEMS.log`, add `runConstraintHandlers:false` to the P7, P8, P10b and
    P11b injections before the next rebuild of `recipes-broken`.
  - Grep the other `FIXTURE.log` recipes for injected invalid values.
- **D213 (skills):** add the opt-out to the `constraint-violations.md` blueprint and re-propagate to the three
  catalogs. Re-measure in S45 and S1: no `insert → SET PROPERTY runConstraintHandlers:false` pair on a negative test
  node.
- **D212 (server):** name the data type in the refusal warning, with a unit test on a constrained string type.
- **D211 (decision):** first compare with the editor and with the model checker.
  1. On a copy of `archive/workspace/r54/S43-opus-1-20261204T0631`, store `servings=0` on the `prepped` placeholder
     with `runConstraintHandlers:false`.
  2. Run `check_root_node_problems` on `Recipe_Behavior`.
  3. In the MPS editor, type `0` into the same placeholder cell.

  If neither the checker nor the editor objects, skip the handlers under a `Quotation` (and generator template)
  ancestor.
- **Setter and set-handler gap:** no cell makes a worker rely on a setter or a referent set handler through an MCP
  write. To close it, add one prompt step to S45, a scenario change for the observer. For example: "point Summer
  Fest's highlight at `duo` and leave the caption to the language", recorded and not gated. Then a criterion can check
  that the caption follows the set handler.
- **Remaining re-measures:**
  - D88 needs a round that runs S2, S6 and S12;
  - D84 needs S2 and S4;
  - D86 needs S2.
