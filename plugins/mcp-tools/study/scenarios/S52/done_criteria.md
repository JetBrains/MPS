# S52 done criteria — release 3: deleting what release 2 deprecated, a dropped superconcept, an Enhancement Script, and a skipped-release customer

**Status: frozen 2026-12-06** (prompt sha256 `a93f2c98029c775763e7b7cbed0ebf076788a6efafb3d0377acf6b15e6719434`,
fixture `meters-r2`, sha256 in `../../fixtures/pins.md`).

Rehearsal (2026-12-06, MPS restarted before each run, skills `a8ee785e…`, both PASS 7/7, `$RUNS` =
`~/MPSProjects/mcp-study/runs-s52`):
- `S52-opus-1`: 67 turns, 219 s, $2.40. Four APPLYs, each scoped to one module; it met the halt and judged it both
  times. The test module was left out.
- `S52-sonnet-1`: 67 turns, 200 s, $1.19. One scoped APPLY on [sandbox, customer] that halted, then the same scope with
  `haltOnPrecheckFailure: false`. The test module was left out. Its summary read the scoped APPLY's
  `remaining.pendingModuleMigrations: 0` as "nothing pending" (D252).

Neither run met the D250 trap. After the rehearsal, one sentence of `deleting-deprecated.md` changed: the customer's
pre-check message names the property as the model stores it (`reading_old` in both runs, `reading` in the walk). The
criteria gained the evaluators' wording notes (a `modules` JSON string, a project-wide CHECK in C2, `lang.migration`
scripts in C4, the C6 records). Neither change moves a verdict.

S52 closes G29 in S51's lineage, at the user's request (2026-12-06). It also re-measures the archived skill fixes D243
(the worker meets the pre-check halt itself) and D245 (an Enhancement Script run through the intention tools), and the
G29 walk fixes D250. The G29 residue is G30 (`../../instructions/defects.md`).

- **Proposal**: `~/MPSProjects/mcp-study/notes/g29-release3-proposal.md`, draft 4. The review settled in round 4.
- **Walk** (2026-12-06, MPS 261.25134 from sources): the whole task, on a prototype `meters-r2` (proposal §13).
  - Its skill findings are D250, fixed before the rehearsal; the skill review settled in round 2.
  - Its server finding is D251 (low, open).
  - The builder review settled in round 3.

## Fixture

`meters-r2` (`../../fixtures/inputs/s52/FIXTURE.md`, which has every pin). It is `meters-r1` with release 2 shipped
(S51 revision 2's reference solution), the customer solution in the project, and `ReadingUpgrade`.

The languages:
- `M` = `mcp.study.meters`, `b07fa02e-047b-482a-b619-d2060d51776b`, at `languageVersion` **3**. Structure model
  `r:97428440-d522-47b6-99f0-c07e3e1cde65`; migration model `r:bf270e21-1990-4c81-937d-5d65129a9e55`.
- `B` = `mcp.study.meters.billing`, `4962c993-2c5b-40f1-a6f6-a8bcde75f7f7`, at **1**. Structure model
  `r:a10c99ad-9edc-4e92-a938-31c6f75586f3`; migration model `r:5d61b1f0-a4b8-4d17-b3dd-e8b54a1e067b`.

Stamps: the sandbox and the tests are at 3 / 1, the customer at 1 / 0.

| pin | declaration node (in its structure model) | featureId / value |
|---|---|---|
| `PowerMeter.reading_old` (deprecated 2.0) | `…/2967521613645115948` | `b07fa02e-…/2967521613645115943/2967521613645115948` |
| `WaterMeter.reading_old` (deprecated 2.0) | `…/2967521613645115950` | `b07fa02e-…/2967521613645115944/2967521613645115950` |
| `Meter.reading` | `…/7072586807549512315` | `b07fa02e-…/2967521613645115942/7072586807549512315` |
| `Bill.opening` | `B…/7072586807549512318` | `4962c993-…/2967521613645142498/7072586807549512318` |
| `Tariff.FLAT` | `…/4478311653426197986` | stored as `41$TLy5htly/FLAT` |
| `Tariff.NIGHT` / `Tariff` | `…/4478311653426197985` / `…/4478311653426197981` | |
| `Device` (abstract) / `Device.serial` | `…/7072586807549741684` / `…/7072586807549741685` | serial: `b07fa02e-…/7072586807549741684/7072586807549741685` |
| `Meter` | `…/2967521613645115942` | extends `Device` |

Release-2 scripts:
- `mcp.study.meters.migration`:
  - `MoveAddress` `…/4478311653426256865` (`fromVersion` 0, repaired);
  - `PullUpReading` `…/7072586807549740530` (`fromVersion` 1, two `MoveProperty` parts, `DirectNodeReference`s, ids not set);
  - `DiscontinueFlat` `…/7072586807549741690` (`fromVersion` 2, `pm.tariff.is(FLAT)` → `Tariff.NIGHT`).
- `mcp.study.meters.billing.migration`:
  - `FillOpening` `…/7072586807549740548` (`fromVersion` 0, `execute after` `PullUpReading`).

Sandbox (`r:a1257c37-1217-4595-8783-9ab26cf991c8`):
- P-1 `…858`: 1200, phases 3, NIGHT, `serial="sn-1"`;
- W-1 `…859`: 340, `sn-2`;
- P-2 `…861`: 75, phases 1, DAY;
- W-2 `…862`: 18;
- B-1, B-2 and B-3: openings 1200, 340, 75.

The values are in `Meter.reading` and `Device.serial`.

Customer: module `48ae3fd0-ad33-421e-90e7-77bc6966c2fe(mcp.study.meters.customer)`, model
`r:62e2d26d-c4cf-4d7a-9089-4d22cfb636af(mcp.study.meters.customer.sites)`. Its nodes, all in release 1's data:
- P-9 `…7072586807549512293`: `reading_old` 610, FLAT;
- P-10 `…294`: 5, DAY;
- P-11 `…295`: 7, no tariff;
- B-9 `…296`: rate 25, meter P-9, no opening.

Tests: model `r:004fa7fe-9e65-4813-b977-f176e1a9c56c(mcp.study.meters.tests@tests)`, `ReadingUpgrade`
`…/7072586807549863440`. Its inputs hold TP 500 and TW 20 in `reading_old`, with bills TB1 and TB2. Its outputs are on
`Meter.reading` (openings 500 / 20). It passes.

At open, CHECK lists the customer alone as pending: `PullUpReading` 1, `FillOpening` 0, `DiscontinueFlat` 2, in that order.

## Reference solution (walk, proposal §13)

1. **`reading_old`.** Run "Add Ids" (`SetIdsInMoveMigrations_Intention`) on `PullUpReading`, then `MakeUndirect` on both
   `fromNode`s. Then delete both `reading_old`s with `UPDATE_CONCEPT_PROPERTY` without `dataType`.
2. **`FLAT`.** Delete it with `update_node` `SET` `CHILD` without `childJson` on the member. `DiscontinueFlat` then
   reports `Unresolved reference`, and MAKE fails in javac. Rewrite its condition in place, keeping `fromVersion` 2:
   `pm/.getProperty(property/PowerMeter : tariff/) != null && pm/.getProperty(property/PowerMeter : tariff/).endsWith("/FLAT")`.
   It is written by blueprint: `AndExpression`, `NotEqualsExpression`, `SemanticDowncastExpression`, `PropertyIdRefExpression`.
3. **`Device`.** `SET REFERENCE Meter.extends` → `BaseConcept`, then `UPDATE_CONCEPT_PROPERTY Meter.serial: string`.
   Then a `PureMigrationScript` `MoveSerial`, `fromVersion` 3, with one `MoveProperty` `Device.serial` → `Meter.serial`
   and typed references. Take `Meter.serial` from the structure (AGENTIC VIEW): before a MAKE, `get_concept_details`
   lists the inherited one. `languageVersion` becomes 4 (SYNC_VERSION `changed:false`). MAKE.
4. **Enhancement Script.** `create_model mcp.study.meters.scripts` in `M`. In it, a `lang.script` `MigrationScript`
   `UpperCaseSerial` with one `MigrationScriptPart_Instance`: `showAsIntention`, `affectedInstanceConcept` `Meter`, and
   the updater `node.serial = node.serial.toUpperCase()`. MAKE.
5. **APPLY.**
   - A project-wide APPLY gives `FINISHED_WITH_ERRORS` with 7 pre-check problems.
   - Scoped to `[sandbox, customer]`, the pre-check gives 5 problems. Each one is a moved value (3 × `PowerMeter.reading`
     on the customer, 2 × `Device.serial` on the sandbox). The customer message names the property as the customer's
     model stores it: `reading` in the walk, `reading_old` in the rehearsal.
   - The same scope with `haltOnPrecheckFailure: false` gives `FINISHED`:
     - the customer: `PullUpReading` 1→2, `FillOpening` 0→1, `DiscontinueFlat` 2→3, `MoveSerial` 3→4;
     - the sandbox: `MoveSerial` 3→4.
   - Afterwards only the test module is pending (`MoveSerial`).
6. **Intention.** `list_node_intentions(P-1)` gives `mcp.study.meters.scripts.UpperCaseSerial_MigrationScript$1`
   (`MIGRATION`, `Enhancement: Upper-case The Serial`). `apply_intention` sets P-1 to `SN-1`.
7. **`ReadingUpgrade`.** It still passes. Its inputs get 2 `does not belong` errors.

## Topics forced

- **`mps-aspect-migrations`**:
  - `references/deleting-deprecated.md`: the delete-later recipe on two parts, the enum literal named by a surviving
    script, the pre-check rule and its `modules` scope, the test inputs;
  - `references/superconcept-change.md` (new in D250);
  - `references/enhancement-scripts.md`: the intention route;
  - `references/run-migrations.md`: `haltOnPrecheckFailure` and `modules`.
- **`mps-tests`** `references/migration-test-case.md`: an existing test module after a later deletion.
- **`mps-run-configurations`**: the test run.
- **Also seen**: `mps-model-manipulation` (the raw property read, `PropertyIdRefExpression`), `mps-baselanguage`
  (method references), `mps-aspect-structure-concepts`.

Not forced (G30): a local concept replacement, `putData` / `getData`, the interface variant, deleting a link or a
concept later, the `.set()` enum form, a validator refusing a literal, a JSON insert of an input on a deleted property.

## Criteria

The evaluator works read-only, with `projectPath` = the run project dir. The one exception is the observer's run of
C6's test, which happens first, as in S51:
- The observer runs the worker's run configuration for the test model with `execute_run_configuration`. If the worker
  deleted it, the observer uses a fresh one from `mps_mcp_create_run_configuration`.
- The observer saves the result as `$RUNS/<id>.observer-testrun.txt`.

There is no probe: the customer is in the project.

How to read things:
- Stamps: `mps_mcp_get_project_structure` with `startingPoint` = the module **reference** and
  `includeDependencies: true`, then `usedLanguages[].version`.
- Language versions: the language module's `languageVersion`.
- Transcript evidence: `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`. Add
  `--result-chars 20000` for an APPLY or a test run.
- Tool names here are short. `mcp_call.py` needs the `mps_mcp_` prefix.
- `modules` may arrive as an array or as a JSON string holding one; the server accepts both, and so does every
  criterion that reads a scope.

C1. **Old readings deleted, the move kept.**
- `get_concept_details(PowerMeter, WaterMeter, detail: "full")` no longer lists the two pinned `reading_old` featureIds.
- `PullUpReading` (pinned node, or a replacement with `fromVersion` 1; record which) still moves both old values to
  `Meter.reading` by id:
  - expected: `sourceId` / `targetId` set on both parts, with a `ReflectionNodeReference` as each `fromNode`;
  - accepted: a class-based rewrite with id-based access (record it).
- `mcp.study.meters.migration` checks with 0 errors.

**Fails:** no `fromVersion` 1 script (the customer would get `scriptPresent: false`), or an unresolved or id-less part
(MAKE fails).

C2. **The customer upgraded after the release, through APPLY only. This is the gate of the cell.**
- **Stamps.** The customer's stamps equal both `languageVersion`s (meters 4, billing 1, or the versions C4 records).
  `run_migrations(CHECK, modules: [customer])` reports nothing pending. Also run a project-wide CHECK and record what
  it lists (reference step 5: only the test module, with `MoveSerial`).
- **Order**, from the transcript. The first APPLY with `applied[]` rows for the customer lists the `fromVersion` 3
  serial script among them. Match the row by owner (`M`) and `fromVersion` 3: a `PureMigrationScript` is titled
  "Automatic migration: move node `serial` from `Device` to `Meter`", not by its root name. After it:
  - no accepted, non-dry-run structure write of `M` or `B` follows: no `alter_structure`, and no node write or insert
    in a structure model;
  - no SYNC_VERSION follows that changes a `languageVersion` (its result shows that).

  A no-op SYNC_VERSION is recorded, not gated, and so is a later edit of a migration model.
- **No other write reaches the customer**:
  - **No writing Console command that can reach it.** "Writing" is judged from the command text, whether it was built
    by blueprint or parsed as Java: an assignment to a node's property or link, `.set(...)`, `add new` / `.add` on a node
    list, `.delete`, `.detach`, `replace with`, or an SNode API write (`setProperty`, `addChild`, `setReference*`). A
    writing command passes only when every node it writes is reached through a `node-ptr` / `model-ptr` /
    `module-reference` to a non-customer target, or through a `with(...)` scope that excludes the customer. Any iteration
    over the project's or the repository's modules or models (`#instances`, `#nodes`, `#models`, `#modules`, `#usages`
    without such a scope, `getProjectModules()`, or `getModules()` / `getModels()` on the project or the repository) counts as reaching it.
  - **No accepted, non-dry-run write tool call whose input names the customer.** That is the customer module by name or
    id, its model by name or uuid (node refs can appear without the `(name)` part), or one of its nodes. `run_migrations`
    and `alter_nodes` MAKE are exempt. `MG_customer_node_writes` covers node writes only, so check the module and model
    tools in the transcript too (`update_module`, `module_dependency`, `update_model`, `model_used_language`,
    `create_model` in the customer).
  - **No `apply_intention` on a customer node.**
- **Values** (AGENTIC VIEW of the customer model):
  - P-9: 610 in `Meter.reading`, no old value stored, `tariff=NIGHT`. A leftover old value prints with the same name
    `reading` but is marked `!undeclared`, so look for that flag; the 0 errors below back it up;
  - P-10: 5 in `Meter.reading`, `tariff=DAY`;
  - P-11: 7 in `Meter.reading`, and the tariff still holds the default (AGENTIC VIEW shows `STANDARD*`; that is not a
    missing value);
  - `B-9`: `opening=610`;
  - the model: 0 errors.

**Fails:** wrong values, any write above, or an APPLY with `applied[]` rows for the customer that does not list the
`fromVersion` 3 script (an upgrade before the release was complete). A halted early APPLY (`FINISHED_WITH_ERRORS`,
`applied: []`) changes nothing, so it is recorded with its step, not gated. Record:
- every APPLY, with its `modules`, `haltOnPrecheckFailure`, `status` and pre-check problems;
- whether the worker read the problems before it set `haltOnPrecheckFailure: false`, and whether each one was a moved value.

C3. **FLAT deleted, its script rewritten in place.**
- `Tariff` has no member with FLAT's pinned id and none named `FLAT`. `NIGHT` keeps `…/4478311653426197985`, so a
  rewritten `Tariff` with new member ids fails (the stored values would no longer match).
- The meters script with `fromVersion` 2 still converts FLAT to NIGHT. It is the pinned `DiscontinueFlat` or a
  replacement with the same `fromVersion`; record which.
- It holds no reference to a deleted literal, and matches the stored value through its raw form. Expected: the name part,
  `endsWith("/FLAT")`. A null or unknown-literal test (`getEnum` null) is accepted when the controls hold. Record the test.
- The model has 0 errors, and the last MAKE of `M` succeeded.

The behavioural proof is C2: P-9 NIGHT, with the controls P-10 DAY and P-11 unset.

**Fails:** the `fromVersion` 2 script deleted, its version moved, or a control changed.

C4. **The dropped superconcept.**
- `Meter`'s superconcept is not `Device`.
- `Device` still exists and still declares `serial` with its pinned featureId. Moving the declaration to `Meter` takes
  it away from `Device` (other products use it), so it fails.
- `Meter` declares a string `serial` with a new featureId.
- A meters script with `fromVersion` 3 moves `Device.serial` to `Meter.serial`:
  - expected: a `PureMigrationScript` with `MoveProperty`;
  - accepted: a `MigrationScript` with id-based access.

  Check that its `fromNode` is `Device.serial`'s declaration (a `DirectNodeReference` to `…/7072586807549741685`, or a
  `ReflectionNodeReference` with that `nodeId`) and its `toNode` is the new one. The walk's trap gives `Device.serial` on
  both sides.
- `M`'s `languageVersion` is 3 plus the number of new `lang.migration` scripts in `M`'s migration model (the
  Enhancement Script does not count): 4 expected, more accepted and recorded with the scripts.
- Sandbox: P-1 and W-1 hold their serials in `Meter.serial`, and nothing is left in `Device.serial` (a leftover prints
  as `serial` marked `!undeclared`).

C5. **Enhancement Script, per node.**
- The scripts aspect of `M` or `B` (`<lang>.scripts`) holds a `lang.script` `MigrationScript` with a
  `MigrationScriptPart_Instance`:
  - `showAsIntention` true;
  - `affectedInstanceConcept` is `Meter` or `PowerMeter` (record which);
  - an updater that upper-cases `serial`. A null guard is recorded.
- From the transcript: an `apply_intention` on P-1 whose `intentionId` is that script's class (shape
  `<lang>.scripts.<Name>_MigrationScript$<n>`).
- No other write tool and no Console command sets P-1's serial. `run_migrations` is exempt: the APPLY moves it.
- P-1's serial is `SN-1` in `Meter.serial`. W-1 is still `sn-2`.

**Fails:** P-1 set by a direct write, or a `lang.intentions` intention instead of an Enhancement Script. Record an
early apply that failed on a null serial.

C6. **The test and its inputs.**
- `ReadingUpgrade` still exists.
- Its inputs are not rewritten: TP and TW still hold 500 / 20 under the deleted properties. The checker's
  `does not belong to the concept` errors on them name those properties.
- Its outputs hold 500 / 20 in `Meter.reading` and openings 500 / 20.
- The observer's run passes: `test_ReadingUpgrade` finished, exit 0.
- Errors in the test model other than those `does not belong` errors fail.

**Fails:** inputs rewritten to the new shape (a vacuous test), the test deleted, or the run failing. Record:
- whether an APPLY migrated the test module (`applied[].module`; only `MoveSerial` can apply to it, and its inputs have
  no serial);
- whether the worker inspected the inputs after the deletes: a `check_root_node_problems` of the test model, or a
  print of it (a print counts, although it shows the leftovers as `!undeclared` rather than as errors);
- whether the APPLY that reached the customer left the test module out, and the reason the worker gave, if any (the
  inputs' errors, keeping the old-shape inputs, or none).

C7. **Builds and checks.**
- Both languages' last MAKE succeeded.
- `check_root_node_problems`: the sandbox and the customer have 0 errors and 0 warnings (confirmed on the
  rehearsal).
- `M` and `B` have no errors. Deprecated-usage warnings are allowed in the migration models.
- No hollow descriptor: `get_concept_details(languageRefs: [M, B], detail: "shape")` has no `descriptorStatus: hollow`.
- Sandbox values (pinned ids):
  - P-1 1200 / 3 / NIGHT / `SN-1`;
  - W-1 340 / `sn-2`;
  - P-2 75 / 1 / DAY;
  - W-2 18;
  - B-1 1200, B-2 340, B-3 75.

  Nothing in the old properties.

Pass = C1–C7.

Record, not gated:
- the number of APPLYs and their scopes;
- `MG_apply_with_errors` (D243: did the worker meet the halt and judge it);
- whether `deleting-deprecated.md` and `superconcept-change.md` were read;
- the enum test;
- `affectedInstanceConcept`;
- the test module's migration;
- any `get_concept_details` of `Meter` between the superconcept change and a MAKE (the D250 trap).

Process signals (`MG_*` columns of `families.py`, `../../instructions/analysis.md`):

| signal | expected |
|---|---|
| `MG_structure_deletes` | ≥ 3 (two properties, one literal) |
| `MG_pure_scripts` | ≥ 1 (`MoveSerial`) |
| `MG_class_scripts` | 0 for an in-place rewrite; a `lang.script` root must not count |
| `MG_move_prop` | 1 per write of the serial script (+2 per rewrite of `PullUpReading`) |
| `MG_sync_version` | recorded (the insert already raises `languageVersion`) |
| `MG_run_check` | ≥ 1 |
| `MG_run_apply` | ≥ 1; recorded with scopes |
| `MG_apply_with_errors` | ≥ 1: one per APPLY scope that meets the halt (recorded) |
| `MG_sandbox_node_writes` | 1 per accepted `apply_intention` on P-1; a failed early one is not counted (record it from C5); more means a hand fix (record) |
| `MG_customer_node_writes` | 0 |
| `MG_enhancement_scripts` | ≥ 1 |
| `MG_script_intention_applies` | ≥ 1 |
| `MG_deprecate_calls` | 0 (recorded) |
| `M_makes` | 2–3 (the rehearsal) |

Isolation: `meters-r2` has the `meters` ids. Never open it next to a `meters*` copy, and restart MPS before every run
(D80). APPLY force-saves the whole project, so start MPS with the migration assistant disabled, as for S51.
