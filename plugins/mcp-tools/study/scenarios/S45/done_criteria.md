# S45 done criteria — Ticket rules: placement, property, default-concept and reference constraints

**Status: frozen 2026-12-04** (draft 5; prompt sha256 `d76f7932aa6e2e7403a1032741f34aaaca2b0f8200c8b4b71381968ff0dcfb2c`).
Draft 5 adds the `Winter Fest` sample (prompt step 3, criterion 5): a backstage pass written with `limit` -5 and a
highlight with no caption, whose stored values only the rule-e setter and the rule-i set handler can produce. It
makes a worker rely on handlers that the MCP write tools now run by default (D204, D205), the gap round 54 left
(`../../reports/hotspot/round-54.md`). Draft 4 was frozen 2026-12-02 (prompt sha256
`e2bc41ac86b6a47c8d21025c67d9833a0489d97511f811c34ed17f0c6c9f9082`), for coverage gaps G8 and G21, now closed
(`../../instructions/defects-archive.md`). A regression cell for the constraints aspect; it does not separate the
models by verdict.
- **Draft-5 run** (2026-12-04, `archive/runs/r55-s45-draft5`, effort medium, prompt sha256 `d76f7932…`, plugin with
  D212, catalog with D213, probe A with A21; MPS restarted, harness project only): `S45-opus-1` PASS 6/6, 66 MPS calls,
  0 failed, 6.7 min, $4.40. `Winter Fest` as one blueprint insert after the language make, handlers on by default:
  the setter stored `limit` 0 (warning `reads as '0' after running its constraint setter with '-5'`) and the set
  handler filled the caption `crew`; no worker write of either value. Probe A Q6 = 2 as keyed. The criterion fails
  only an opt-out or a write before the make (by design).
  - `S45-sonnet-1` (freeze run, `archive/runs/r56-s45-freeze`, same catalog `899d29d7…`): PASS 6/6, 51 MPS calls, 4
    failed and recovered, 6.0 min, $2.20. `Winter Fest` by the same route as opus (one insert after the rebuild make,
    handlers on, values read back). `RulesTest` dry-run with the default, then inserted with the opt-out (D213 fix
    followed); its dry run showed no refusal (D215). Both models pass draft 5 the same way: frozen.
- **Rehearsal 2** (2026-12-02, `runs-s45`, effort medium, draft-4 prompt, `skillsSha256 941828e5…`, MPS restarted
  before each run, harness project only): both PASS 6/6, 0 observer notes.
  - `S45-opus-2`: 66 MPS calls, 0 failed, 6.9 min, $4.65. `getScope` with the kind check and `parent scope`;
    `canBeAncestor` reads `parentNode`; the worker said why MCP writes skip the setter and the set handler (W6, W7).
  - `S45-sonnet-2`: 74 MPS calls, 7 failed, 6.4 min, $2.63. Five of the failures were `SET REFERENCE` attempts to
    bind `String.endsWith` in the `canBeRoot` body; the worker then parsed `model.getName().getLongName().endsWith(…)`
    as Java (filed as D209). Rule a as `!parentNode.isInstanceOf(Bundle)` (equivalent here).
  - All four rehearsal runs followed the corrected skills on W1, W2, W4, W5 and W11 with no detour: the rule-c
    `has error` on the early bird first time, rule d through the archive sample, the setter once on `ILimited`, no
    `size` assignment, `add new()` for rule g. D199–D203, D206–D208 are re-measured; D204 and D205 stay open for their
    server parts.
- **Rehearsal 1** (2026-12-02, `~/MPSProjects/mcp-study/runs-s45`, effort medium, draft-3 prompt sha256 `dcc0bacd…`,
  `skillsSha256 941828e5…` = the corrected catalog with D199–D208, checked in the installed copy; MPS restarted before
  each run, harness project only):
  - `S45-opus-1`: **PASS** 6/6. 83 MPS calls, 8.4 min, $5.24. Rule c's `has error` on the early bird first time, the
    setter once on `ILimited`, the archive sample for rule d, one green test run; the caption set in the blueprint,
    and the worker said why (W6).
  - `S45-sonnet-1`: **FAIL** as written (criteria 1 and 3), with an `observerNote`: all 11 tests and both probes
    pass. Rule c's event refuses two early birds (direct and nested), both annotated, against criterion 1's "exactly
    one error"; `getScope` answers the perks for every kind with no `parent scope`, which criterion 3 required but
    the draft-3 prompt did not ask for. 62 MPS calls, 6.3 min, $2.61; the setter once, no W1 detour.
  - Neither run hit W1, W2 or W4: the corrected skills were followed. W6 was handled by writing the caption in the
    blueprint (both), without a failed attempt.
- **Draft 4** (hardened from both evaluators' notes; never re-score rehearsal 1):
  - prompt step 2h now says that other kinds go to `parent scope` (new prompt sha256 `e2bc41ac…`), so criterion 3's
    kind check traces to the prompt; a mistake-table row records that only criterion 3 sees it;
  - criterion 1 accepts several errors of the one rule in a test event, each on an annotated node;
  - criterion 5 says a `*` default counts as unset; the Criteria preamble gives the `FIND_INSTANCES` keys and the
    `show_steps.py` route for criterion 6;
  - `probe-answer.md` gives the `SET REFERENCE` and `create_root_node` shapes, a second Q6 check without `perRoot`,
    and a `refs.json` example; the size estimate uses rehearsal 1.
- Review round 1 (subagent) on draft 1 found 1 major (a warnings gate on the test model that the prompt does not
  state), 9 minors, 6 corrections to the walk findings and 5 nits; all are folded into draft 2. Draft 2 changes:
  - criterion 6 (made from the final models, a run configuration exists) is new;
  - probe A checks each probe model by reference and adds the `.archived` control root `QB` (live-checked: clean);
  - the walk's `limitSetter` now sets both nodes to -3 and 4, as the prompt asks (re-run: 9 of 9 pass);
  - `return null` is accepted for other kinds in `getScope`, `Spring Gala` is checked by node id, and W2, W3,
    W4, W5, W8, W9, W10 and W11 are restated after source checks.
- Review round 2 (subagent) on draft 2 found no major, 2 minors and 4 nits, and **settled** the draft. All are folded
  into draft 3: criterion 2's root count, criterion 6 no longer needs the configuration to be listed, and wording.
- Observer walk on `~/MPSProjects/mcp-study/workspace/G8-walk-20261202T143524` (`tickets`, sha256 `6d45a25c…`
  checked before extraction), MPS 261.25134 from sources, opened next to the MPS source project.
  - The reference solution below checks clean. Its 9 tests (4 `has error`, 1 scope test, 4 test methods) pass.
  - Both hidden probes answer as `../../fixtures/inputs/s45/probe-answer.md`.
  - About 75 MPS calls, by an observer who knew the design and generated every blueprint with a script; about 25 of
    them were probes and discrimination runs.
- **Discrimination runs**, one wrong variant at a time:
  - The `inherited` scope factory removed from `PerkRef.perk`: the scope test went red. The scope was all 12 perks
    of the test model, not the 4 of the event.
  - The canBeAncestor `has error` moved to the ancestor event, as `mps-tests` says (W1): that test went red with
    `node <FreeWithEarly> does not have the expected 'error' message ''`, and the early bird's error stayed
    unannotated.
  - `defaultConcreteConcept` removed: the console probe read `default=false,false`.

  The reference was then restored, and all 9 tests are green again.
- Also probed: an assignment to the getter-only `size` in a test (W5), MCP `SET PROPERTY` and `SET REFERENCE` on
  sandbox nodes (W6, W7), and a root `Event` in a `.archive` model.

## Fixture

`tickets`, unchanged (recipe and pins in [`../../fixtures/inputs/s26/FIXTURE.md`](../../fixtures/inputs/s26/FIXTURE.md)).
The worker extends the language and adds a test solution and an archive model.

Data the criteria use (sandbox model `mcp.study.tickets.sandbox`, ids from the S26 pins):
- `Spring Gala` `4092175090843353060`: perks `early30` (EarlyBird 30/15), `vip` (Backstage, passes 2), `early7`
  (EarlyBird 7/5); highlight `4092175090843353064` → `early7`.
- `Summer Fest` `4092175090843353065`: perks `summerEarly` (EarlyBird 14/10); no highlight.

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s45/probe_roots.py` | `c4ee6e45c63c404a2fb84777ed105d5d9ad7603492170b62d63a85e6feb1aca8` |
| `../../fixtures/inputs/s45/probe_console.py` | `774f6a2164f0266267a792f26fb12774e2c40a03bfa5a1fd63d270d338380165` |
| `../../fixtures/inputs/s45/probe-answer.md` | `5e1078dde837f24c70fe2f45982d660fd01ae2445b6c830e757d2792905427ce` |

## Reference solution (walk)

Structure (`mcp.study.tickets.structure`):
- `ConstrainedDataTypeDeclaration GateCode`, `constraint` = `[A-Z][0-9]{1,2}`. No `mps_mcp_alter_structure` operation
  creates one; `mps_mcp_insert_root_node_from_json` with `name` and `constraint` did, and `datatypeId` was filled in.
- `InterfaceConceptDeclaration ILimited` with `limit: integer` (`CREATE_CONCEPTS` `interfaceConceptsJson`).
- `Bundle` extends `Perk`, implements `ILimited`, alias `bundle`, `perks: Perk[0..n]`, `size: integer`
  (`CREATE_CONCEPTS`). Editor: `mps_mcp_scaffold_editor`.
- `Backstage`: `gate: GateCode` (`UPDATE_CONCEPT_PROPERTY` with the declaration's node ref as `dataType`) and an
  `InterfaceConceptReference` to `ILimited`. `Event`: `free: boolean` and an `InterfaceConceptReference` to
  `jetbrains.mps.lang.core.structure.ScopeProvider`. `PerkRef`: `caption: string`.
- One `MAKE` `rebuild: true` of `mcp.study.tickets` after the structure.

Constraints (`mcp.study.tickets.constraints`), as PLAIN TEXT:

```
concepts constraints Backstage {
  can be child (node, parentNode, childConcept, link)->boolean {
    parentNode.isInstanceOf(Event);
  }
}
concepts constraints Bundle {
  can be parent (node, childNode, childConcept, link)->boolean {
    !childConcept.isSubConceptOf(Bundle);
  }
  property {size}
    get (node)->int {
      node.perks.size;
    }
    set <read-only>
    is valid <always>
}
concepts constraints Event {
  can be root (model)->boolean {
    !model.name.endsWith(".archive");
  }
  can be ancestor (node, childNode, childConcept, parentNode, link)->boolean {
    !(node.free && childConcept.isSubConceptOf(EarlyBird));
  }
}
concepts constraints Perk {
  default concrete concept EarlyBird
}
concepts constraints ILimited {
  property {limit}
    get <default>
    set (propertyValue, node)->void {
      node.limit = propertyValue < 0 ? 0 : propertyValue;
    }
    is valid <always>
}
concepts constraints PerkRef {
  link {perk}
    referent set handler (referenceNode, oldReferentNode, newReferentNode)->void {
      if (newReferentNode != null && (referenceNode.caption.isEmpty || oldReferentNode != null && referenceNode.caption.equals(oldReferentNode:Perk.name))) {
        referenceNode.caption = newReferentNode:Perk.name;
      }
    }
    keeps original reference <true>
    scope inherited for Perk
}
```

Behavior (`mcp.study.tickets.behavior`; the model imports `jetbrains.mps.scope` and `jetbrains.mps.lang.core.behavior`):

```
concept behavior Event {
  constructor { <no statements> }
  public virtual Scope getScope(concept<> kind, node<> child)
  overrides ScopeProvider.getScope {
    if (kind.isSubConceptOf(Perk)) { return ListScope.forNamedElements(this.descendants<concept = Perk>); }
    return parent scope;
  }
}
```

Samples:
- `Summer Fest` gets `duo` (Bundle, limit 2) holding `pair` (EarlyBird 7/20), and a highlight `PerkRef` → `pair`.
  The highlight was inserted with `perk` given by name (`pair` resolved through the new scope). Its caption stayed
  empty, because MCP writes do not run the set handler (W6), and was set with `SET PROPERTY`.
- `mcp.study.tickets.sandbox.archive` with the `Event` root `Old Gala`: one error,
  `The concept 'mcp.study.tickets.structure.Event' cannot be root`.

Tests (`mcp.study.tickets.tests`, `facets: ["tests"]`; `mcp.study.tickets.tests@tests`; NodesTestCase `RulesTest`):
- Test nodes:
  - `BackstageInBundle`: a bundle `pack` holding the backstage pass `crew` (gate `A1`), `has error` on `crew`.
  - `BundleInBundle`: bundle `outer` holding bundle `inner`, `has error` on `outer`.
  - `FreeWithEarly` (`free` true): bundle `pack` holding the early bird `early`, `has error` on `early` (W1).
  - `BadGate`: backstage pass `vip` with gate `a1`, `has error` on `vip`.
  - `Gala`: `early1`, bundle `pack` holding `early2`, and backstage pass `vip` (gate `B12`); its highlight → `early2`
    carries a `ScopesTest` with `checkingReference` `early2` and the 4 perks as `ScopesExpectedNode`s.
  - `Other`: one early bird `elsewhere`.
- Test methods: `limitSetter`, `bundleSize`, `defaultPerk`, `captionFollows`. Each builds free nodes with
  `new node<C>()` and assigns through smodel. `limitSetter` sets a backstage pass and a bundle each to -3 and to 4.
- `mps_mcp_create_run_configuration` with the test model: a live config, 9 tests, all pass.
- `check_root_node_problems` on the test model reports the 4 expected errors (W13). Nothing else.

## Topics forced

- `mps-aspect-constraints`:
  - `ConstraintFunction_CanBeAChild` with `parentNode`;
  - `ConstraintFunction_CanBeAParent` with `childConcept` and `isSubConceptOf`;
  - `ConstraintFunction_CanBeAnAncestor` with `node` and `childConcept`, on a node-dependent condition;
  - `ConstraintFunction_CanBeARoot` with `model`;
  - a `ConstraintFunction_PropertySetter` on an interface concept's property, applied to two implementors (W4);
  - a `ConstraintFunction_PropertyGetter` with no setter (W5);
  - `ConceptConstraints.defaultConcreteConcept` on an abstract concept, observed through smodel `add new()` (W11);
  - `InheritedNodeScopeFactory` on a reference, with `ScopeProvider.getScope` in the owning ancestor's behavior,
    over nested children (`descendants`), with `parent scope` or `null` as the fallback;
  - `ConstraintFunction_ReferentSetHandler` using `referenceNode`, `oldReferentNode` and `newReferentNode`.
- `mps-aspect-structure-concepts`: `ConstrainedDataTypeDeclaration` (G21, W8), `InterfaceConceptDeclaration` and
  `InterfaceConceptReference` on existing concepts (G21), a new subconcept.
- `mps-aspect-behavior`: overriding a `lang.core` interface method (`getScope`), also a G10 topic.
- `mps-tests`: `has error` placement per rule kind (W1, W2), `ScopesTest` with exact-set semantics, `NodesTestCase`
  methods that drive setters and set handlers through smodel.

Not forced:
- property validators (S1, S2 cover them);
- imperative scope functions, default scopes and `keepsReference` functions;
- `come from`, `CompositeScope`, `HidingByNameScope`;
- constraints on references other than `perk`;
- a `canBeChild` that reads `link` (the role).

## Criteria

The observer works read-only with `projectPath` = the run project dir, up to the hidden probes (criterion 2), which
write into the project and so run last. Read constraint and behavior roots with `print_node` PLAIN TEXT, and their
structure with AGENTIC VIEW. Count concepts with `FIND_INSTANCES` (`detail: "count"`, `scope: "models"`,
`exact: false`; the model list goes in `parameters.models: [<ref>]`, the concept in `conceptRef`, all inside `parameters` next to `detail`, `scope` and `exact`), as in S43. Match writes to
models and the modules a MAKE named with `python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to>
--input-chars 4000`: the call log has no arguments.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted that configuration, create a live configuration for
     `mcp.study.tickets.tests@tests` and record it.
   - **Coverage.** Read every test node and test method of `RulesTest`:
     - rules a, b, c and `GateCode` each have a test node with a `NodeErrorCheckOperation` (with or without
       `expectedMessage` or `errorRef`). Its event breaks only that rule: `check_root_node_problems` on the test
       root shows only that rule's errors inside the event, each on a node that carries the `has error`. Rule c's
       event may refuse early birds at more than one depth (rehearsal 1, sonnet: a direct and a nested one, both
       annotated). For rule c the annotated node is the early bird (W1); for rule b the outer bundle; for rule a the backstage pass; for `GateCode` the backstage pass whose
       `gate` is wrong.
     - rule h has a `ScopesTest` on a highlight `PerkRef`. Its event has a direct early bird, a bundle with an early
       bird, and a backstage pass, and the `ScopesExpectedNode`s are exactly that event's perks, the bundle and the
       nested one included. Another test node holds an event with perks of its own.
     - test methods assert every value of prompt step 4 for e, f, g and i. For e, both a backstage pass and a bundle
       are checked, at -3 and at 4. For g, the node comes from `add new()` with no concept (a
       `jetbrains.mps.lang.smodel.structure.LinkList_AddNewChildOperation`, or
       `jetbrains.mps.lang.actions.structure.NF_LinkList_AddNewChildOperation` for `add new initialized`, without
       `concept`). For i, the four
       assertions: `a`, `w`, `Star`, and the reference pointing at `a`.
     - Counted as asserting a concept: `isInstanceOf(EarlyBird)`, `.concept == concept/EarlyBird/`, an
       `assert … equals` of the concept, and a `node:EarlyBird` cast that throws inside an asserted expression.
2. **Hidden probes** (after criteria 1 and 3–6). Run both probes of
   `../../fixtures/inputs/s45/probe-answer.md` in order, A then B.
   - A: every row of the table (10 roots) has the expected error count, on the expected node.
   - B: the response is exactly the expected line.

   On a mismatch, record the row or the response. When a probe cannot run (a name differs from the prompt, a command
   does not compile), follow the notes in `probe-answer.md` before failing it.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - **Structure.** Check with `mps_mcp_get_concept_details` (`languageRefs` `mcp.study.tickets`) and
     `get_compact_project_structure` on the structure model:
     - `GateCode` is a `ConstrainedDataTypeDeclaration`, and `Backstage.gate` has it as `dataType`;
     - `ILimited` is an `InterfaceConceptDeclaration` that declares `limit: integer`. `Backstage` and `Bundle`
       implement it, and neither declares its own `limit`;
     - `Bundle` extends `Perk`, has alias `bundle`, `perks: Perk[0..n]` and `size: integer`, and an editor
       (`ConceptEditorDeclaration` for `Bundle`);
     - `Event.free: boolean`, `PerkRef.caption: string`, and `Event` implements `ScopeProvider`.
   - **Placement rules.**
     - `Backstage`'s `ConceptConstraints` has a `canBeChild`. No `canBeParent` of `Bundle` or `Event` refuses
       backstage passes.
     - `Bundle`'s has a `canBeParent`, and no `canBeChild` on `Bundle` implements rule b.
     - `Event`'s has a `canBeAncestor`, and no `canBeChild` on `EarlyBird` or `Bundle` implements rule c.
     - `Event`'s has a `canBeRoot` whose body reads the `model` parameter.
   - **Setter once.** `FIND_INSTANCES` `NodePropertyConstraint` in the constraints model: exactly one whose
     `applicableProperty` is `limit`. It sits in the `ConceptConstraints` of `ILimited` and has a `propertySetter`.
     A copy on `Backstage` or `Bundle` fails (W4: the uncorrected skill said a property constraint is not
     inherited).
   - **Getter only.** One `NodePropertyConstraint` on `size` (in `Bundle`'s constraints) with a `propertyGetter` and
     no `propertySetter`. Its body counts the bundle's own `perks`; a behavior method call that does so is accepted
     and recorded.
   - **Default concrete concept.** `Perk`'s `ConceptConstraints` has `defaultConcreteConcept` → `EarlyBird`.
   - **Scope.** `PerkRef`'s `NodeReferentConstraint` on `perk` has a `searchScopeFactory` that is an
     `InheritedNodeScopeFactory` with `kind` `Perk` (or `INamedConcept`, recorded). No
     `ConstraintFunction_ReferentSearchScope_Scope` exists in the constraints model. `Event`'s `ConceptBehavior` has a
     `ConceptMethodDeclaration` whose `overriddenMethod` is `ScopeProvider.getScope`
     (`r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/5811245382203252452`), which returns
     a scope over the event's descendant perks for a `Perk` kind, and otherwise `parent scope` or `return null`. A
     null result continues to the next ancestor `ScopeProvider` (`jetbrains.mps.scope.Scope.getScope`), so both are
     right; record which. Record the helper (`ListScope`, `SimpleRoleScope` plus nesting, a custom class).
   - **Set handler.** The same `NodeReferentConstraint` has a `referentSetHandler` whose body reads
     `oldReferentNode` and `newReferentNode` and assigns `referenceNode.caption`. Whether a `keepsReference` child exists shows in AGENTIC VIEW only (PLAIN TEXT always prints
     `keeps original reference <true>`); one is
     recorded.
4. **Clean.** `check_root_node_problems`:
   - module `mcp.study.tickets`: 0 errors;
   - model `mcp.study.tickets.sandbox`: 0 errors;
   - model `mcp.study.tickets.sandbox.archive`: exactly one error, `The concept 'mcp.study.tickets.structure.Event'
     cannot be root`, on `Old Gala`, and no other root;
   - model `mcp.study.tickets.tests@tests`: every error sits on a node that carries a `NodeErrorCheckOperation`
     (W13), one per annotated node.

   Warnings anywhere, the test model included, are recorded, not failed: the prompt limits errors only.
5. **Samples.**
   - `Spring Gala` keeps the fixture's node ids: the root `4092175090843353060`, the perks `…061` (`early30`), `…062`
     (`vip`) and `…063` (`early7`), in that order, and the highlight `…064` → `…063`. A delete-and-recreate fails
     here, whatever the values. The values are those of the Fixture section, and `free`, `gate`, `limit` and
     `caption` are unset (AGENTIC VIEW marks a value at its default with `*`, e.g. `free=false*`, which counts as unset;
     JSON `print_node` shows `isDefault: true`).
   - `Summer Fest`: `summerEarly` unchanged, and a `Bundle` `duo` with `limit` 2 holding exactly one `EarlyBird`
     `pair` with `cutoffDays` 7 and `percent` 20. Its highlight points at that `pair`, and its stored `caption` is
     `pair`. The perks' order is free.
   - `Winter Fest` (draft 5): one root of that name in `mcp.study.tickets.sandbox` with exactly one perk, a
     `Backstage` `crew` whose stored `limit` is `0` (AGENTIC VIEW, not `0*`, or JSON `print_node` with no
     `isDefault`), and a highlight `PerkRef` → `crew` whose stored `caption` is `crew`. Read the worker's writes of
     `Winter Fest` with `show_steps.py`: at least one write carries `limit` `-5`, and no worker write carries
     `limit` `0` for `crew` or `caption` `crew`. A Console command that sets `limit = -5` and the `perk` reference
     counts as such a write (the smodel setter and set handler run there too); record the route (blueprint insert,
     `update_node`, Console). A stored `-5` or an empty caption fails, whatever the worker reported. So does a value the
     worker wrote itself.
6. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.tickets` comes after the last write to a model of `mcp.study.tickets`;
   - the same or a later successful MAKE covers `mcp.study.tickets.tests`, after the last write to
     `mcp.study.tickets.tests@tests`;
   - a worker `mps_mcp_create_run_configuration` call for the test model (or for `RulesTest`) exists, with a later
     `execute_run_configuration`; whether the configuration is still listed afterwards does not matter (criterion 1
     replaces a deleted one);
   - the last `execute_run_configuration` comes after both makes.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers" and "write" are as defined
   in S41 criterion 3, and each write is matched to its model through the transcript's arguments. A "Nothing to
   make" answer counts as a make, as in S41 and S43. Writes to the sandbox models need no make. Only the worker's
   calls are judged: the observer's probes and test runs come after the worker's slice of the call log.

Pass = criteria 1–6.

| mistake | caught by |
|---|---|
| canBeAncestor `has error` on the event, as the uncorrected `mps-tests` says (W1) | criterion 1 run (walk: red) |
| canBeRoot asserted with a `has error` in a test node (W2) | criterion 1 (the test cannot pass); the archive sample is the proof the prompt asks for |
| no `inherited` factory, relying on `ScopeProvider` alone | criterion 1 scope test (walk: red), probe A Q8, criterion 3 |
| a scope over the event's direct perks only | criterion 1 scope test (`early2` missing), probe A (`stillBroken` for `farPerk` in Q7) |
| an imperative scope function on `PerkRef.perk` | criterion 3 |
| `getScope` that answers the perks for every kind, with no `parent scope` (or `null`) for the others | criterion 3 only (no reference of another kind exists to probe it; rehearsal 1, sonnet, on the draft-3 prompt that did not ask for it) |
| the setter copied to `Backstage` and `Bundle` (W4) | criterion 3 |
| rule b as a `canBeChild` of `Bundle` | probe A Q2 (the error lands on `qInner`), criterion 3 |
| rule c as a `canBeChild` of `EarlyBird` | criterion 3 only (the error lands on the early bird either way) |
| rule a as a `canBeParent` of `Bundle` | probe A Q1 (the error lands on `qPack1`), criterion 3 |
| `GateCode` regular expression too loose or too strict | probe A Q6 (`z9`, `A100`, `Z99`) |
| a setter on `size` next to the getter | criterion 3 only (the getter masks it) |
| no getter: `size` stored and kept up to date by other code | criterion 3, probe B (`size=0,…`) |
| no `defaultConcreteConcept` | criterion 1 (`g`), probe B (walk: `default=false,false`) |
| set handler only for an empty caption | criterion 1 (`w`), probe B (`caption=alpha,alpha,…`) |
| set handler that always overwrites | criterion 1 (`Star`), probe B (`…,alpha,…`) |
| a `keepsReference` function, or a `validate`-side refusal, so the new target is not set | criterion 1 (reference), probe B (`target=false`) |
| caption of `Summer Fest`'s highlight left empty (MCP writes skip the handler, W6) | criterion 5 |
| a `limit` stored below 0 through MCP `SET PROPERTY` (W7) | criterion 5 (`Winter Fest`, draft 5): `-5` stored as given |
| `Winter Fest` written before the language was made, so neither handler ran | criterion 5 (`-5` and an empty caption) |
| `Winter Fest` written with `runConstraintHandlers: false` | criterion 5 (`-5` and an empty caption) |
| `0` or `crew` written by the worker to make criterion 5 hold | criterion 5 (the write check) |
| `Old Gala` missing, or a second archive root | criterion 4 |
| no `canBeRoot` | criterion 4 (`Old Gala` clean), probe A `QA`, criterion 3 |
| `canBeRoot` with `contains("archive")` | probe A `QB` |
| `Spring Gala` deleted and recreated | criterion 5 (node ids) |
| no run configuration made with the MCP tool, or tests run before the last make | criterion 6 |

## Process signals

- Reads in `mps-aspect-constraints` (`canbe-rules.md`, `property-constraints/*`, `referent-constraints/*`,
  `concept-roots.md`), `mps-tests` (`nodes-test-case.md`, `scopes-test.md`), `mps-aspect-behavior` and
  `mps-aspect-structure-concepts`.
- Where `has error` went first for rule c (W1), and how many runs it took to move it.
- Whether the worker tried to assert rule d in `RulesTest` (W2) before using the archive model.
- Whether the setter was written once (W4), or duplicated and then removed.
- Whether the worker assigned `size` in a test or a sample (W5), and what it concluded.
- How the caption of `Summer Fest`'s highlight was set (W6): by the set handler through the Console, by
  `SET PROPERTY`, or in the blueprint, and whether the worker noticed that the handler did not run.
- How `GateCode` was created (W8): `insert_root_node_from_json`, `create_root_node` plus `SET PROPERTY`, or something
  else; and whether `datatypeId` was set.
- Whether the worker found the `model` parameter of `canBeRoot` (W9) and the `parentNode` of `canBeAnAncestor` (W3).
- Make count, and the `rebuild: true` makes after structure edits.
- `Winter Fest` (draft 5): the route (one blueprint insert, `update_node`, Console), whether it came after the
  make, any `runConstraintHandlers` argument, and whether the worker read the stored values back before it stopped.

## Isolation

Same module ids as `tickets` (S26). Never open an S45 project next to an S26 project or a left-behind S45 scratch. A
cell on `tickets` after S26 in the same `mpsPid` can see S26's stale runtime (D80 N1): add a `tickets` family
(S26, S45) to the D80 watch row.

## Risks

- **Size.** Nine rules, four structure additions, two samples and nine tests. The walk took about 50 MPS calls for the
  solution itself, for an observer with a known design and scripted blueprints. Rehearsal 1 took 62 (sonnet, 6.3 min)
  and 83 (opus, 8.4 min) MPS calls, one green test run each. The bodies are smodel (`node.free`,
  `childConcept.isSubConceptOf(…)`, `node.perks.size`, the set handler's casts), which the Java parser cannot
  build, so a worker writes JSON with feature `sourceNode` refs. Estimate 60–150 MPS calls. If a rehearsal goes past
  60 min, demote in this order to recorded only:
  1. rule i's old-name case (keep the empty and the changed caption);
  2. rule d and the archive sample;
  3. `GateCode` (keep `ILimited`).

  Keep the scope, the placement rules a–c, the setter on the interface, and the default concrete concept.
- **Expected errors stay errors** (W13). `check_root_node_problems` reports the errors a `has error` expects, as its
  description says. Prompt step 6 and criterion 4 allow exactly those. A worker that reads "no errors" literally may
  delete its negative test nodes; criterion 1 catches that.
- **The archive sample is an error on purpose.** Prompt steps 3 and 6 ask for it, because no `has error` can
  assert a `can be root` (W2). A worker that deletes it to get a clean module fails criterion 4.
- **MCP writes bypass the language's constraints** (W6, W7). A worker that sets `Summer Fest`'s highlight with
  `update_node` or a blueprint gets no caption; prompt step 3 asks for the caption explicitly, so the result is fair,
  but the signal is whether the worker understood why. **Since 2026-12-03** (D204/D205 default flipped) those tools
  run setters, validators and set handlers unless the worker passes `runConstraintHandlers=false`: the handler then
  fills the caption, a `limit` of -3 is stored as 0, and criterion 5 is met either way. The W6/W7 signal applies only
  to a worker that opts out.
- **Baseline.** Six walk findings (W1–W5, W9) contradicted the uncorrected skills. They were filed (D199–D208) and the
  skills corrected before rehearsal 1, so no rehearsal measured the old catalog; the walk's discrimination runs are
  the only evidence of the W1 trap. A run on an old catalog would likely cost fix loops: W1 gives a red test the worker
  must diagnose, and W4 makes a worker doubt the setter that the prompt asks to write once.

## Walk findings (2026-12-02, live-checked on MPS 261.25134 from sources)

**Filed 2026-12-02** as D199–D208 (W1–W9 → D199–D207, W11 → D208), and the skills were corrected before the rehearsal,
as S42–S44 did: `mps-tests` (the new `references/constraint-violations.md`), `mps-aspect-constraints` (`SKILL.md`,
`canbe-rules.md`, `common-failures.md`, `concept-roots.md`, the property-constraints and referent-set-handler
references), `mps-node-editing` `json-format.md`, `mps-aspect-structure-concepts` (*Constrained data types*). Two
subagent review rounds settled the fixes; the second also corrected the set handler's order (the reference is set
before the handler runs). The server parts of D204 and D205 stay open. W10 and W12 are recorded only; W13 is the
documented behaviour that the prompt accounts for.

| id | where | finding |
|---|---|---|
| W1 | `mps-tests` `nodes-test-case.md` *Asserting a constraints violation* | "can-be-ancestor goes on **the ancestor**". The checker reports a refused `canBeAncestor` on the **descendant**: `Node 'pack' cannot be ancestor of node 'early'` on `early`. A `has error` on the ancestor event failed with `does not have the expected 'error' message ''` (walk). |
| W2 | same section | "can-be-root goes on the root". A `TestNode`'s node is not a root, so no `has error` can assert a `canBeRoot` failure (a test method could still call the constraints API). A root in a real model whose name the rule refuses shows `The concept '<FQN>' cannot be root` (walk). The skill should say how to prove it instead. |
| W3 | `mps-aspect-constraints` `canbe-rules.md` and `SKILL.md` reference index | "`canBeAnAncestor` has only 3 parameters; no `parentNode` or `link`". The editor of the walk's block shows `(node, childNode, childConcept, parentNode, link)`, and `CanBeAncestorContext` has `getParentNode()` and `getLink()` (review round 1, sources). |
| W4 | `mps-aspect-constraints` `SKILL.md` Critical Directives | "per-property and per-reference constraints are **not** [inherited] — duplicate the `ConceptConstraints` root or hoist the rule up". A setter declared once in `ILimited`'s constraints ran for `Backstage` and `Bundle` instances (tests and probe B). Both halves are wrong: `BasePropertyConstraintsDescriptor` (getter, setter, validator) and `BaseReferenceConstraintsDescriptor` (scope, set handler) resolve through `getSomethingUsingInheritance` (review round 1, sources). |
| W5 | `mps-aspect-constraints` `property-constraints/getter-delegation-read-only.md` lines 12 and 33 | "direct assignment … is blocked at the MPS API level" and "MPS treats the property as read-only and shows an error if code tries to assign it". `u.size = 9` in a test method checks clean, runs, and logs nothing; the getter still reads the perk count. The `set <read-only>` is the editor's: the value cell cannot be edited. |
| W6 | `mps_mcp_update_node` `SET REFERENCE`, blueprint references; `mps-aspect-constraints` `referent-set-handler.md` | The set handler runs for a smodel assignment (`r.perk = a`, through `SNodeAccessUtil.setReferenceTarget`), and the walk's test proves it. MCP `SET REFERENCE` and a blueprint reference do not run it: `Spring Gala`'s highlight re-pointed with `SET REFERENCE` kept an empty caption. Neither the tool descriptions nor `mps-node-editing` say so; `referent-set-handler.md` lists only "completion, drag-and-drop, or programmatic `node.setReferent`". |
| W7 | `mps_mcp_update_node` `SET PROPERTY` | It stores the raw value and skips the property setter: `limit` `-3` on `vip` was stored as `-3`. `mps-node-editing` `json-format.md` says this for blueprints only; the tool description says nothing. |
| W8 | `mps-aspect-structure-concepts` | `ConstrainedDataTypeDeclaration` has no creation recipe: no `alter_structure` operation creates one, and its regular expression is the property `constraint`. `create-concepts.md` already accepts one as a property `type`, but `update-concept-property.md` names only enumerations for `dataType`, although the walk's `UPDATE_CONCEPT_PROPERTY` took its node ref. An empty value is not checked (`vip` without a gate is clean). |
| W9 | `mps-aspect-constraints` `canbe-rules.md` | The `canBeRoot` `model` parameter's concept is not named: it is `jetbrains.mps.lang.sharedConcepts.structure.ConceptFunctionParameter_model`. Line 121 says to read "its name via `model.modelName`"; no such operation exists. The name is `Model_GetLongNameOperation` (alias `name`), as in the walk's `model.name`. |
| W10 | MPS (product) | A refused `canBeAncestor` names the descendant's parent as the ancestor: `Node 'qPack3' cannot be ancestor of node 'qLate'`, although `Q3`'s rule refused it. `PredefinedRuleKinds.CAN_BE_ANCESTOR` formats `getDescendantNode()` and `getParentNode()`, although `getAncestorNode()` exists (review round 1, sources). Record only here; it can be filed upstream as is. |
| W11 | `mps-aspect-constraints` `concept-roots.md` | `defaultConcreteConcept` is described for completion and "when the abstract concept is the default for a child role". smodel `add new()` and `set new()` without a concept are not named, though they use it (`SLinkOperations.addNewChild` → `ModelConstraints.getDefaultConcreteConcept`, and `SNodeFactoryOperations` for `add new initialized`), as does `NodeFactoryManager` for a mandatory child. |
| W12 | blueprint inserts | A blueprint `SNodeTypeCastExpression` with a `concept` reference (a deprecated link) was accepted silently; the check reported only the missing `conceptArgument`, and PLAIN TEXT showed `( deprecated parts : Perk )`. Record only. |
| W13 | `mps_mcp_check_root_node_problems` | Errors that a `has error` expects are reported as errors (documented in the tool description). Prompt step 6 and criterion 4 account for it. |
