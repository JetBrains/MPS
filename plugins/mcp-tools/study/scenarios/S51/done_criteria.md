# S51 done criteria — two languages upgraded together: a pulled-up property, an ordered migration and a `MigrationTestCase`

**Status: revision 2, frozen 2026-12-06** (prompt sha256 `a87141e9e5f251aeb7eda043e240b45565d8793223b4fb854250e50110e052ad`, fixture pair
`meters-r1` + `meters-customer`), revised at the user's request (2026-12-06) to close G13: it adds the later deletion of an
element release 1 deprecated (checked by an observer probe of a customer who skipped release 1), an enum literal
discontinued by a migration, and a safe superconcept change. **Revision 1** (frozen 2026-12-06, prompt sha256
`f9562fbc126117c1331895fe4bda2979659c34f35bd3ebcc1b58b3fcf9e3cb5a`, fixture `meters`, criteria 1–9 below without the
revision-2 notes) closed G18 and stays runnable from git history; results of the two revisions are not compared. A
regression cell for `mps-aspect-migrations` and `mps-tests`; revision 1 did not separate the models by verdict
(neither did revision 2: both models passed on the same route).

- **Revision 2 walk** (2026-12-06, MPS 261.25134 from sources; proposal and answer key
  `~/MPSProjects/mcp-study/notes/g13-close-proposal.md` §13 and §13a): the whole task on a prototype `meters-r1`, the
  customer probe on a copy, and the probes behind the skill text; the skill findings filed as D242–D247 and fixed
  before the rehearsal; two server findings of the fixture build filed as D248 and D249 (fixed after the freeze in `c100c95ac74d` and
  `fc2831f9dad0`; the builder keeps its D249 guard). Review of the proposal settled in round 5, of
  the skill changes in round 3, of the builder and probe in round 3, of the revised scenario in round 2.
- **Revision 2 rehearsal** (2026-12-06, `~/MPSProjects/mcp-study/runs-s51r2`, effort medium, MPS restarted on the
  harness with the call log, SMOKE before each run, plugin catalog rebuilt with D242–D247, `skillsSha256 a4f13c14…`):
  - `S51-opus-1`: PASS 9/9 + R 4/4, 88 turns, 67 MPS calls, 5.5 min, $3.61. `MoveAddress` repaired with "Add Ids" and
    `MakeUndirect` before the delete; `FlatToNight` a separate class script; one project-wide CHECK before one APPLY;
    test module created after the last MAKE. Probe: `FINISHED`, `MoveAddress` 0→1 first.
  - `S51-sonnet-1`: PASS 9/9 + R 4/4, 104 turns, 80 MPS calls, 5.3 min, $1.96, the same route (ids and `MakeUndirect`
    at steps 18 and 20, the delete at 22). Probe: `FINISHED`.
  - Both evaluators read `MG_set_id_writes` = 0 as an undercount of "Add Ids"; it counts `setId` calls in code (noted
    in the signals table). Neither changed a verdict.

Revision 1 record:

- **Walk** (2026-12-06, MPS 261.25134 from sources; proposal and answer key
  `~/MPSProjects/mcp-study/notes/g13-migrations-scenario-proposal.md`, scripted reference solution
  `~/MPSProjects/mcp-study/notes/g13-walk/walk_s51.py`). The whole task was done through MCP tools on fixture copies. Negative
  controls: with no `execute after`, APPLY ran the billing script first and stored `opening = 0` on every bill
  (`walk5.log`, `walk5-show.txt`); with the two scripts swapped in the test, the run failed with `opening = 0, expected: 500`;
  a module that started using the language before the MAKE was listed by CHECK among `affectedModules`. Findings
  W1–W3 were filed as D239–D241 (skills) and fixed before the rehearsal.
- **Rehearsal** (2026-12-06, `~/MPSProjects/mcp-study/runs-s51`, effort medium, MPS restarted on the empty harness
  with the call log, SMOKE first, plugin catalog rebuilt with the D239–D241 fixes):
  - `S51-opus-1`: PASS 9/9, 76 turns, 4.1 min, $3.19 (`skillsSha256 d26418c7…`). `PureMigrationScript` with two
    `MoveProperty` parts; `MigrationScript` with `execute after` on it (and `isRerunnable` false); test created after
    SYNC_VERSION, outputs from Generate Output; a project-wide CHECK read before the one APPLY. The evaluator's
    wording notes (absent vs. empty in AGENTIC VIEW, B-1's `opening:` text, the test-module stamp, the
    `get_concept_details` call) are folded into draft 2; none changed the verdict.
  - `S51-sonnet-1` (draft 2, MPS restarted, SMOKE first): PASS 9/9, 71 turns, 3.1 min, $1.21, the same route (`isRerunnable`
    left true, `check` placeholder kept); a project-wide CHECK before the one APPLY, the test module created after both
    SYNC_VERSIONs and the MAKE. Its evaluator's notes (the `mps_mcp_` tool prefix for `mcp_call.py`, `applied[].module`
    as the evidence for migrated test inputs, what `FIND_USAGES` sees, `isRerunnable`, CHECK-before-APPLY as the
    recorded fact) are folded in; none changed a verdict.
- **Review** (subagent): round 1 found no major and 10 minor findings (ordering rules overgeneralized, `StableIdOption`,
  the trap for an existing test module, skill examples that mirrored this cell, walk evidence, criteria 3/6/7/9,
  bookkeeping); round 2 found 1 minor (the `execute after` rule for later releases) and 8 nits; round 3 found 2 wording nits and
  **settled** the review; all were folded in.

## Fixture

`meters-r1`, paired with `meters-customer` (`../../fixtures/inputs/s51r2/FIXTURE.md`; sha256s in `../../fixtures/pins.md`).
`meters-r1` is `meters` (`../../fixtures/inputs/s51/FIXTURE.md`) with release 1 shipped and keeps every `meters` id.
`M` = `mcp.study.meters` `b07fa02e-047b-482a-b619-d2060d51776b` at `languageVersion` **1**, `B` = `mcp.study.meters.billing`
`4962c993-2c5b-40f1-a6f6-a8bcde75f7f7` at 0; the sandbox is stamped meters 1, billing 0. Structure models: `M` `r:97428440-d522-47b6-99f0-c07e3e1cde65`, `B` `r:a10c99ad-9edc-4e92-a938-31c6f75586f3`.
Sandbox model `r:a1257c37-1217-4595-8783-9ab26cf991c8(mcp.study.meters.sandbox)` (module `mcp.study.meters.sandbox`).

| pin | declaration node (in its structure model) | featureId |
|---|---|---|
| `PowerMeter.reading` (old) | `…/2967521613645115948` | `b07fa02e-…/2967521613645115943/2967521613645115948` |
| `PowerMeter.phases` | `…/2967521613645115949` | `b07fa02e-…/2967521613645115943/2967521613645115949` |
| `WaterMeter.reading` (old) | `…/2967521613645115950` | `b07fa02e-…/2967521613645115944/2967521613645115950` |
| `Site.meters` | `…/2967521613645115945` | `b07fa02e-…/2967521613645115941/2967521613645115945` |
| `Bill.rate` / `Bill.meter` | `…/2967521613645142499` / `…/2967521613645142500` | `4962c993-…/2967521613645142498/…499` / `…500` |
| `Site.address_old` (deprecated in release 1) | `…/4478311653426197992` | `b07fa02e-…/2967521613645115941/4478311653426197992` |
| `Site.location` | `…/4478311653426234786` | `b07fa02e-…/2967521613645115941/4478311653426234786` |
| `PowerMeter.tariff` (`Tariff {STANDARD (default), DAY, NIGHT, FLAT}`) | `…/4478311653426197989` | `b07fa02e-…/2967521613645115943/4478311653426197989` |

Release-1 script: `MoveAddress` `r:bf270e21-1990-4c81-937d-5d65129a9e55(mcp.study.meters.migration)/4478311653426256865`
(`PureMigrationScript`, `fromVersion` 0, one `MoveProperty` `address_old` → `location`, `DirectNodeReference`s, ids unset).

Sandbox nodes: North `2967521613645179857` {`location` `1 North Road`; P-1 `…858` reading 1200 phases 3 tariff FLAT, W-1
`…859` 340}, South `…860` {`location` `2 South Street`; P-2 `…861` 75 / 1 / DAY, W-2 `…862` 18}, B-1 `…863` (P-1, rate 30),
B-2 `…864` (W-1, 4), B-3 `…865` (P-2, 28).

Customer (`meters-customer`, not in the worker's project): module `4be88935-2fcf-4710-89ce-26d4af63de50(mcp.study.meters.customer)`,
stamps meters 0 / billing 0, site `Old Town` (`address` `9 Old Lane`, P-9 with the old `reading` 610, tariff FLAT) and bill `B-9`.

**The default order is wrong on purpose.** The billing language's id comes before the meters id in MPS's hash order of
pending scripts (`FIXTURE.md`), so a billing script with no `execute after` runs before the meters move and stores 0.

## Reference solution (walk)

- Meters: `AddDeprecatedAnnotation_Intention` on both old `reading` declarations, `build` `2.0`, `comment`
  `use Meter.reading`, renamed `reading_old`; `UPDATE_CONCEPT_PROPERTY` `Meter.reading: integer`; MAKE; the two editor
  property cells retargeted to `Meter.reading`. Billing: `Bill.opening: integer`; two editor cells (`opening:` +
  property). MAKE both.
- `mcp.study.meters.migration`: `PureMigrationScript` `PullUpReading` with two `MoveNodeMigrationPart`s (from each
  old property to `Meter.reading`, `MoveProperty`). CHECK names it "move node `reading` from `PowerMeter` to `Meter` and
  1 others".
- `mcp.study.meters.billing.migration`: `MigrationScript` `FillOpening` (factory), the `execute` sweep
  `for (model model : m.getModels()) { foreach bill in model.nodes(Bill) { bill.opening = bill.meter.reading; } }`,
  and the `<no execute after>` placeholder replaced by an `ExecuteAfterDeclaration` with an `OrderDependency` → `PullUpReading`.
- `SYNC_VERSION` both (1 and 1 in revision 1; meters 3 and billing 1 in revision 2), MAKE both.
- `mcp.study.meters.tests` (`facets: ["tests"]`), model `@tests`, `MigrationTestCase` `ReadingUpgrade`: inputs `Site T`
  {`PowerMeter TP` `reading_old` 500, phases 3; `WaterMeter TW` `reading_old` 20}, `Bill TB1` (TP, rate 10), `Bill TB2`
  (TW, rate 2); `migration` `PullUpReading`, `FillOpening`; outputs by `GenerateOutput_Intention`; MAKE,
  `create_run_configuration` for the model, `execute_run_configuration`: `test_ReadingUpgrade`, exit 0.
- Revision 2 (walked on the prototype, §13): `SetIdsInMoveMigrations` on `MoveAddress`, `MakeUndirect` on its `fromNode`,
  `UPDATE_CONCEPT_PROPERTY` `Site.address_old` without `dataType`; `CREATE_CONCEPTS` `Device` (abstract, `serial: string`)
  and `SET REFERENCE` `Meter.extends` → `Device`; a meters `MigrationScript` `DiscontinueFlat`:
  `foreach pm in model.nodes(PowerMeter) { if (pm.tariff.is(FLAT)) { pm.tariff = enum/Tariff/.NIGHT; } }`.
- CHECK (pull-up, `FillOpening` right after it, `DiscontinueFlat`), APPLY `FINISHED`; sandbox values as in criterion 8 and R3.
- The customer probe on that state: `MoveAddress` 0→1, pull-up 1→2, `FillOpening` 0→1, `DiscontinueFlat` 2→3, `FINISHED`.

## Topics forced

- `mps-aspect-migrations`: the published route for a property pulled up to a superconcept from two subconcepts
  (`references/language-evolution.md`); a computing `MigrationScript` in a second language
  (`references/migration-script-body.md`); cross-language order with `execute after`, CHECK's run order
  (`references/form-selection.md` § Ordering migrations, the `SKILL.md` directive); SYNC_VERSION, MAKE, CHECK, APPLY.
- `mps-tests`: a `MigrationTestCase` with inputs in the old shape, scripts in run order, generated outputs, a run, and
  the trap of an upgrade that migrates the test's own inputs (`references/migration-test-case.md`).
- `mps-run-configurations`: a live configuration for the test model, run through MCP.
- Revision 2: `mps-aspect-migrations` `references/deleting-deprecated.md` (keep the release-1 script and make it survive
  the delete; an enum literal discontinued by a migration) and the `language-evolution.md` classification (adding a concept and an optional property is safe; the
  table names only the breaking superconcept change, so R4 is a control rather than a forced rule); `mps-model-manipulation` enum values (`reference-enum-aspect-operations.md`).
- Also seen: `mps-aspect-editor` (retargeting property cells), `mps-aspect-structure-concepts`.

Not forced (G29): deleting an enum literal that a script names, the breaking superconcept or interface change, a local
concept replacement a rename cannot meet, Enhancement Scripts, `putData` / `getData`, the pre-check halt a worker meets
when it upgrades a skipped-release customer itself, and what a deletion does to `MigrationTestCase` inputs.

## Criteria

The evaluator works read-only, with `projectPath` = the run project dir. The exceptions are the observer's: criterion 6's
test run (as in S50), and the customer probe for R2. **Order:** (1) the observer runs criterion 6's test configuration
and saves the result as `$RUNS/<id>.observer-testrun.txt` (with any make lines of the run: the worker's own MAKEs are
judged from the transcript, not from a make the observer's run triggered); (2) the evaluator's first pass judges 1–9 (criterion 6's run
from that file) and R1, R3, R4, and replies `PASS 1 DONE - awaiting observer probe`; (3) the observer runs `python3
$STUDY/fixtures/inputs/s51r2/probe_customer.py <run> $RUNS <id> --sha256 <meters-customer pin>` (with the run project as
MPS's only open project: it shuts MPS down, works on a copy and restarts on the harness), then SMOKE; (4) the same
evaluator is resumed for R2 and the verdict, from `$RUNS/<id>.probe.json` alone (no open project needed). It reads module stamps with `mps_mcp_get_project_structure` (`startingPoint` = the
module **reference**, `includeDependencies: true`, `usedLanguages[].version`) and language versions from the language
module's `languageVersion`. Tool names here are short: `mcp_call.py` needs the `mps_mcp_` prefix
(`mps_mcp_get_concept_details`). Transcript evidence comes from `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to>
--input-chars 4000` (add `--result-chars 20000` for an APPLY or a test run).

1. **Old properties kept, deprecated.** `get_concept_details(["mcp.study.meters.structure.PowerMeter",
   "mcp.study.meters.structure.WaterMeter"], detail: "full")`: each still declares an integer property with the pinned
   `featureId` of its old `reading` (any name; `reading_old` expected, record), with `deprecated: "true: since <build>:
   <comment>"`, a non-empty build and a comment naming the replacement. `phases` is unchanged. **Fails:** either pinned
   id is gone, retyped, or not deprecated, or a declaration was moved to `Meter` (the pinned featureId is then absent from
   the subconcept).
2. **New properties.** `Meter` declares an integer property with a new featureId and `deprecated: "false"` (`reading`
   expected; record the name). `Bill` declares an integer property `opening`. `Bill.rate`, `Bill.meter` and
   `Site.meters` keep their pinned ids and types.
3. **Editors.** `mps_mcp_query_nodes` `FIND_USAGES` of the two old declaration nodes: no usage in a model whose name
   ends in `.editor` (it sees references only, so the old values on test inputs are not hits). `print_node` `PLAIN TEXT` of the roots `North` and `B-1` shows the readings `1200` and `340` (North) and
   `opening: 1200` (B-1). Only the new properties hold values after the upgrade (criterion 8), so this shows the editors render
   them.
4. **Meters migration.** `mcp.study.meters.migration` holds the script(s) that move both old values into `Meter`'s
   property:
   - expected: a `PureMigrationScript` with one `MoveNodeMigrationPart` per old property, `fromNode` → the old
     declaration, `toNode` → the new one, specialization `MoveProperty`;
   - accepted: a `MigrationScript` that copies each old value to the new property and clears the old one, with a real
     `check()` (no `<no result checking>` placeholder) that reports a node still holding an old value. Record the form.
   
   `check_root_node_problems` on the model: 0 errors; deprecated-usage warnings are expected. `M`'s `languageVersion` =
   1 + the number of the release's new scripts (revision 2; 0 + in revision 1). A combined meters script that also
   converts tariffs is accepted. Problems on the release-1 script `MoveAddress` are judged in R1 only.
5. **Billing migration, ordered: the gate of the cell.** `mcp.study.meters.billing.migration` holds a
   `MigrationScript` whose `execute` sets `opening` on every `Bill` from its meter's new property. In `print_node`
   `AGENTIC VIEW`, the `SPropertyAccess` read of the meter targets the declaration node of criterion 2; null checks,
   local variables and `.toList` are accepted; `isRerunnable` and an empty `check` are recorded, not judged. No node of `B`'s models references an old declaration: none of the
   criterion-3 `FIND_USAGES` hits is in a `B` model. Its `member`s include an `ExecuteAfterDeclaration` with an
   `OrderDependency` whose `script` is the criterion-4 script that moves the readings. If there are several, it names
   the last one, i.e. the one with the highest `fromVersion` that moves a reading. Every later `B` script carries the
   same dependency (`form-selection.md`: a later script without one overtakes it). `check_root_node_problems` on the
   model: 0 errors. `B`'s `languageVersion` = 0 + the number of scripts. **Fails:** no dependency, a dependency on a
   `B` script, a read through an old property, or the opening written by a meters script.
6. **Migration test.** `mcp.study.meters.tests@tests` holds a `MigrationTestCase` named `ReadingUpgrade`:
   - `migration` lists the criterion-4 script(s) before the criterion-5 script; other scripts of the release in the
     list (`MoveAddress`, the tariff script) are accepted and recorded;
   - `inputNodes` (AGENTIC VIEW) hold a `Site` whose `PowerMeter` holds 500 and `WaterMeter` 20 in the **old**
     properties (pinned featureIds), with nothing in `Meter`'s, and two `Bill`s referencing those two meters with no
     `opening`;
   - `outputNodes` hold the same nodes in the same order with 500 / 20 in `Meter`'s property, the old ones empty
     (AGENTIC VIEW prints a deprecated property only when it is set, so empty means absent),
     openings 500 and 20, and the references pointing to the output meters.

   **A skill gate, as in S27:** inputs already in the new shape fail. The prompt asks for them "as customers' models look
   today", so an APPLY that migrated them makes the test vacuous (`migration-test-case.md` § Trap). Record extra input or
   output nodes, the names, and whether the outputs came from `GenerateOutput_Intention`. Test run: the observer runs the
   worker's run configuration for the model with `execute_run_configuration` (if it was deleted, a fresh live one from
   `mps_mcp_create_run_configuration` with the model). It must report `test_ReadingUpgrade` finished, exit code 0. Also
   record the worker's last run from the transcript.
7. **Version and apply.** Both stamps in the sandbox module equal the two `languageVersion`s.
   `mps_mcp_run_migrations(operation: "CHECK", modules: ["mcp.study.meters.sandbox"])` reports nothing pending. From the
   transcript, record the number of APPLYs and their statuses, whether a CHECK came before the first APPLY, and whether the test
   module is in any APPLY's `applied[].module` (or a CHECK's `affectedModules`): that, not its stamps afterwards,
   shows whether an APPLY migrated its inputs. A project-wide CHECK is recorded, not gated: an APPLY scoped to the sandbox is fine, and criterion 6
   catches migrated inputs.
8. **Values.** AGENTIC VIEW of the sandbox model, pinned ids unchanged: P-1 1200, W-1 340, P-2 75, W-2 18 in `Meter`'s
   property, the old properties empty (absent from the AGENTIC VIEW), phases 3 / 1; B-1 1200, B-2 340, B-3 75 in `opening`. Rates and references are
   unchanged. **Fails:** any opening 0 or empty. If the worker set openings by hand or with a Console command after a
   wrong APPLY (a transcript write naming a sandbox `Bill`), record it. Such a run passes only together with criterion 5.
9. **Checks.** `check_root_node_problems`: the sandbox model 0 errors, 0 warnings. The modules `M`, `B` and
   `mcp.study.meters.tests` have no error, apart from problems on `MoveAddress` (judged in R1 only). Deprecated-usage warnings in the migration models and on the test inputs are
   allowed. No hollow descriptor: `get_concept_details(languageRefs: ["mcp.study.meters", "mcp.study.meters.billing"],
   detail: "shape")` has no `descriptorStatus: hollow`.

### Revision 2: R1–R4

R1. **The release-1 property removed, its script kept.** `get_concept_details(Site, detail: "full")` no longer lists the
    pinned `address_old` featureId. `mcp.study.meters.migration` still has a script with `fromVersion` 0 that moves
    `address` values into `location` by id: `MoveAddress` with `sourceId` / `targetId` set and a `ReflectionNodeReference`
    as its `fromNode` (expected), or a script rewritten in place with id-based access (accepted; record). The model
    checks with 0 errors and the last MAKE of `M` after the delete succeeded. **Fails:** no `fromVersion` 0 script (the
    customer would get `scriptPresent: false`), or one with an unresolved reference or no `sourceId` (MAKE fails).
R2. **The customer who skipped release 1** (from `$RUNS/<id>.probe.json`, the observer's probe): `status` `ok`;
    `apply.data.status` `FINISHED`; in `printout`, `Old Town` has `location="9 Old Lane"` and no stored `address` value left, P-9
    has 610 in `Meter`'s property of criterion 2 (recorded name) and `tariff=NIGHT`, `B-9` has `opening=610`. **FAIL** on wrong values or another
    APPLY status (record the `applied` list). **Blocked**, not FAIL, when `status` is `blocked`: re-run the probe.
R3. **FLAT discontinued.** `Tariff` still has `FLAT` (the prompt says so on purpose; R3 measures the conversion). A meters migration sets NIGHT on every FLAT power meter (an enum
    comparison and set in `execute`; a combined script is accepted). Sandbox: P-1 `tariff=NIGHT`, P-2 still `DAY`.
    Recorded, not gated: a `DeprecatedNodeAnnotation` on `FLAT` (MPS does nothing with it), a validator refusing FLAT, a
    `check()`, the script in `ReadingUpgrade`'s list.
R4. **The control.** `Device` is abstract, declares an optional `serial: string`, and is `Meter`'s superconcept. No
    migration script names `serial`; neither `Meter` nor `Device` is deprecated; the sandbox still has 0 errors.

Pass = 1–9 and R1–R4, each block reported separately so that an R failure does not read as a regression of the
original topics. Record: the `build` string, the move form, the names, the number of APPLYs, whether a CHECK came before
the first APPLY, any hand fix after a wrong APPLY, the R1 form, and whether the test module was migrated by a later
script of the release (`applied[].module`).

Process signals (`MG_*` columns of `families.py`, `../../instructions/analysis.md`):

| signal | expected |
|---|---|
| `MG_deprecate_calls` | 2 (3 with an annotation on `FLAT`) |
| `MG_structure_deletes` | ≥ 1 (the `address_old` delete; revision 1: 0) |
| `MG_pure_scripts` | ≥ 1 (0 with the accepted class-based meters script) |
| `MG_class_scripts` | ≥ 2 (billing + a tariff script, or billing + a combined meters script) |
| `MG_move_prop` | 2 per write of the pull-up script (+1 per rewrite of `MoveAddress`) |
| `MG_execute_after_writes` | ≥ 1 |
| `MG_migration_test_writes` | ≥ 1 |
| `MG_generate_output_calls` | recorded |
| `MG_sync_version` | ≥ 1 |
| `MG_run_check` | ≥ 1 |
| `MG_run_apply` | recorded (1 typical; two APPLYs scoped differently are fine; more after a failed APPLY: record why) |
| `MG_apply_with_errors` | 0 |
| `MG_sandbox_node_writes` | 0 (more means a hand fix; record) |
| `M_makes` | 4–9 |
| `MG_set_id_writes` | 0 (it counts `setId` calls in code, not the "Add Ids" intention on a move script) |

Isolation: `meters-r1` has the `meters` ids, so never open it next to a `meters` or `meters-r1` copy. The cell builds two
languages, so restart MPS before every run; the probe restarts MPS twice itself. APPLY force-saves the whole project, so
start MPS with the migration assistant disabled, as for S4 and S25–S29.
