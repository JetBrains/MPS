# S51 done criteria — two languages upgraded together: a pulled-up property, an ordered migration and a `MigrationTestCase`

**Status: frozen 2026-12-06** (prompt sha256 `f9562fbc126117c1331895fe4bda2979659c34f35bd3ebcc1b58b3fcf9e3cb5a`), for coverage gaps G13 (the superconcept
pull-up, `OrderDependency`, `MigrationTestCase`; G13 stays open, narrowed) and G18 (closed). A regression cell for
`mps-aspect-migrations` and `mps-tests`; it does not separate the models by verdict. An enhancement of the language-evolution
family (S25–S29) on the new two-language fixture `meters`.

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

`meters` (`../../fixtures/inputs/s51/FIXTURE.md`; sha256 in `../../fixtures/pins.md`). `M` = `mcp.study.meters`
`b07fa02e-047b-482a-b619-d2060d51776b`, `B` = `mcp.study.meters.billing` `4962c993-2c5b-40f1-a6f6-a8bcde75f7f7`, both
`languageVersion` 0. Structure models: `M` `r:97428440-d522-47b6-99f0-c07e3e1cde65`, `B` `r:a10c99ad-9edc-4e92-a938-31c6f75586f3`.
Sandbox model `r:a1257c37-1217-4595-8783-9ab26cf991c8(mcp.study.meters.sandbox)` (module `mcp.study.meters.sandbox`).

| pin | declaration node (in its structure model) | featureId |
|---|---|---|
| `PowerMeter.reading` (old) | `…/2967521613645115948` | `b07fa02e-…/2967521613645115943/2967521613645115948` |
| `PowerMeter.phases` | `…/2967521613645115949` | `b07fa02e-…/2967521613645115943/2967521613645115949` |
| `WaterMeter.reading` (old) | `…/2967521613645115950` | `b07fa02e-…/2967521613645115944/2967521613645115950` |
| `Site.meters` | `…/2967521613645115945` | `b07fa02e-…/2967521613645115941/2967521613645115945` |
| `Bill.rate` / `Bill.meter` | `…/2967521613645142499` / `…/2967521613645142500` | `4962c993-…/2967521613645142498/…499` / `…500` |

Sandbox nodes: North `2967521613645179857` {P-1 `…858` reading 1200 phases 3, W-1 `…859` 340}, South `…860` {P-2 `…861`
75 / 1, W-2 `…862` 18}, B-1 `…863` (P-1, rate 30), B-2 `…864` (W-1, 4), B-3 `…865` (P-2, 28).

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
- `SYNC_VERSION` both (1 and 1), MAKE both.
- `mcp.study.meters.tests` (`facets: ["tests"]`), model `@tests`, `MigrationTestCase` `ReadingUpgrade`: inputs `Site T`
  {`PowerMeter TP` `reading_old` 500, phases 3; `WaterMeter TW` `reading_old` 20}, `Bill TB1` (TP, rate 10), `Bill TB2`
  (TW, rate 2); `migration` `PullUpReading`, `FillOpening`; outputs by `GenerateOutput_Intention`; MAKE,
  `create_run_configuration` for the model, `execute_run_configuration`: `test_ReadingUpgrade`, exit 0.
- CHECK (move first), APPLY `FINISHED`; sandbox values as in criterion 8.

## Topics forced

- `mps-aspect-migrations`: the published route for a property pulled up to a superconcept from two subconcepts
  (`references/language-evolution.md`); a computing `MigrationScript` in a second language
  (`references/migration-script-body.md`); cross-language order with `execute after`, CHECK's run order
  (`references/form-selection.md` § Ordering migrations, the `SKILL.md` directive); SYNC_VERSION, MAKE, CHECK, APPLY.
- `mps-tests`: a `MigrationTestCase` with inputs in the old shape, scripts in run order, generated outputs, a run, and
  the trap of an upgrade that migrates the test's own inputs (`references/migration-test-case.md`).
- `mps-run-configurations`: a live configuration for the test model, run through MCP.
- Also seen: `mps-aspect-editor` (retargeting property cells), `mps-aspect-structure-concepts`.

Not forced (G13 stays open for them): deleting a deprecated element in a later release, enum literal removal, interface
changes, Enhancement Scripts, a local concept replacement through the Console, `putData` / `getData`.

## Criteria

The evaluator works read-only, with `projectPath` = the run project dir. The one exception is criterion 6's test run,
which is the observer's (as in S50). It reads module stamps with `mps_mcp_get_project_structure` (`startingPoint` = the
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
   0 + the number of scripts.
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
   - `migration` lists the criterion-4 script(s) before the criterion-5 script;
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
   `mcp.study.meters.tests` have no error. Deprecated-usage warnings in the migration models and on the test inputs are
   allowed. No hollow descriptor: `get_concept_details(languageRefs: ["mcp.study.meters", "mcp.study.meters.billing"],
   detail: "shape")` has no `descriptorStatus: hollow`.

Pass = 1–9. Record: the `build` string, the move form, the names, the number of APPLYs, whether a CHECK came before the
first APPLY, and any hand fix after a wrong APPLY.

Process signals (`MG_*` columns of `families.py`, `../../instructions/analysis.md`):

| signal | expected |
|---|---|
| `MG_deprecate_calls` | 2 |
| `MG_structure_deletes` | 0 |
| `MG_pure_scripts` | ≥ 1 (0 with the accepted class-based meters script) |
| `MG_class_scripts` | ≥ 1 |
| `MG_move_prop` | 2 per write of the pure script |
| `MG_execute_after_writes` | ≥ 1 |
| `MG_migration_test_writes` | ≥ 1 |
| `MG_generate_output_calls` | recorded |
| `MG_sync_version` | ≥ 1 |
| `MG_run_check` | ≥ 1 |
| `MG_run_apply` | 1 (2 or more means the first APPLY was wrong or blocked; record) |
| `MG_apply_with_errors` | 0 |
| `MG_sandbox_node_writes` | 0 (more means a hand fix; record) |
| `M_makes` | 3–6 |

Isolation: `meters` mints fresh ids, so open it alone. The cell builds two languages, so restart MPS before every run.
APPLY force-saves the whole project, so start MPS with the migration assistant disabled, as for S4 and S25–S29.
