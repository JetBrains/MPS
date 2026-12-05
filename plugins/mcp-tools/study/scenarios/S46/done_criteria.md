# S46 done criteria — Perk behavior: abstract, virtual, static and virtual static methods, super calls, constructors

**Status: frozen 2026-12-05** (draft 2; prompt sha256 `f5857be12c1ad6932c4449cdbe003f4f134ea0865eae8d4fcd2d432694a902d7`,
unchanged since draft 1), for coverage gap G10, now closed (`../../instructions/defects-archive.md`). A regression cell
for the behavior aspect; it does not separate the models by verdict.
- **Rehearsal** (2026-12-05, `~/MPSProjects/mcp-study/runs-s46`, effort medium, `skillsSha256 d8717c62…` = the
  corrected catalog with D216–D222, checked in the installed copy; plugin rebuilt and MPS restarted with only the
  harness project before each run, SMOKE first): both PASS 6/6, 0 observer notes, one green test run each.
  - `S46-opus-1`: 66 MPS calls, 0 failed, 5.3 min, $3.70. Base methods parsed, then flagged; every override a
    `blueprint.py` blueprint; `IBadged.badge`'s `isAbstract` reset in the next call (W1); 6 test methods
    (`summary` and `getPresentation` in one).
  - `S46-sonnet-1`: 72 MPS calls, 5 failed and recovered, 6.1 min, $1.90. Failures: `create_module` without
    `directory`, `model_used_language` with an array, and three tries at `new node<C>()` in a test blueprint (an
    `SNodeCreator` with a `concept` reference, then without its `GenericNewExpression`) before the documented shape.
  - Both avoided W1–W7 on the first write: no `SuperMethodCall`, `super<IBadged>` at once, the `getPresentation`
    reference from the skill, `Node_GetSConceptOperation`, `concept/Perk/.totalSaving(…)`, samples after the make
    with no default written. Both hit one "Bad priority of operations" on a hand-built `PlusExpression` chain in a
    `summary` override and rebuilt it (already in `mps-baselanguage/references/critical-rules.md`; not filed).
  - The evaluators' wording notes (any name for `p`, a free test-method count, `$TMPDIR` for the probe file, the
    `show_steps.py` order rule) are folded in; none changed a verdict. D216–D222 are archived as re-measured.
- Observer walk on `~/MPSProjects/mcp-study/workspace/G10-walk-20261205T071907` (`tickets`, sha256 `6d45a25c…`
  checked before extraction), MPS 261.25134 from sources, opened next to the MPS source project.
  - The reference solution below checks clean and makes. Its 7 test methods pass on the first run.
  - The hidden probe answers as `../../fixtures/inputs/s46/probe-answer.md`.
  - About 45 MPS calls, by an observer who knew the design and generated every blueprint with a script; about 15 of
    them were discrimination runs and probes.
- **Discrimination runs**, one wrong variant at a time, each restored afterwards:
  - `overriddenMethod` removed from `EarlyBird.summary` (still `virtual`, same name): **checks clean**, makes, and
    `test_summary` and `test_presentation` go red (`expected:<e15[ -15%]> but was:<e15[]>`) (W2).
  - `superConcept` removed from `Backstage.badge`'s `super<IBadged>` (plain `super`): error
    `The reference  badge():string (baseMethodDeclaration) is out of search scope` (W3).
  - `IBadged.badge` left `isAbstract = true` (as its node factory creates it): error
    `Concept EarlyBird does not implement some abstract methods`, on `EarlyBird`'s behavior and structure (W1).
  - `Perk.summary` not virtual, overrides still pointing at it: error `… (overriddenMethod) is out of search scope`
    on both overrides.

  After the restore, all 7 tests are green and the probe line matches.
- Also probed: `parse_java_and_insert` of `EarlyBird.summary` with `super.summary()` (W2); two perks added to
  `Summer Fest` with `update_node` `ADD` `CHILD` after the make (W4: `late` got 14/10, the unnamed backstage pass
  `new perk` and 1 pass, all stored).
- Review round 1 (subagent) on draft 1 found 2 majors (D221 and D222 fixed in only some of the places that taught
  the old form), 8 minors and 10 nits; all are folded into draft 2. Round 2 found no major and no minor, and 3 nits
  (folded in); it **settled** the draft. The skill fixes now use generic names
  (`Shape`, `Circle`) instead of S46's concepts, and the plain-`super` rule is stated by what the super-concept
  sees. The criteria accept `Node_GetConceptOperation`, valueless test nodes for the constructor test, and a
  changed `summerEarly` id, and the mistake table gains four rows.
- **Before review (decided):** W1–W7 are filed as D216–D222, and `mps-aspect-behavior` and `mps-model-manipulation`
  are corrected in the blueprint catalog and both copies, so the rehearsal measures the corrected skills.

## Fixture

`tickets`, unchanged (recipe and pins in [`../../fixtures/inputs/s26/FIXTURE.md`](../../fixtures/inputs/s26/FIXTURE.md)).
The worker adds an interface, five behavior roots, two sample perks and a test solution.

Data the criteria use (sandbox model `mcp.study.tickets.sandbox`, ids from the S26 pins):
- `Spring Gala` `4092175090843353060`: perks `early30` `…061` (EarlyBird 30/15), `vip` `…062` (Backstage, passes 2),
  `early7` `…063` (EarlyBird 7/5); highlight `…064` → `early7`.
- `Summer Fest` `4092175090843353065`: perks `summerEarly` `…066` (EarlyBird 14/10); no highlight. Note that
  `summerEarly` already has the constructor's values 14/10; it is not one of the new perks.

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s46/probe_console.py` | `61ae99f78e1b897a1a6e71dde3a1a3fd921dc92f7d48dfbe02cf4455564c9161` |
| `../../fixtures/inputs/s46/probe-answer.md` | `d42970fcef79d5909141531e4b38b9dd3eb5b25a205566a2db702c45ff488062` |

## Reference solution (walk)

Structure: `IBadged` by `mps_mcp_alter_structure` `CREATE_CONCEPTS` (`interfaceConceptsJson`, `make: true`), then an
`InterfaceConceptReference` → `IBadged` in the `implements` role of `EarlyBird` and of `Backstage`
(`update_node` `ADD` `CHILD`), and one `MAKE` `rebuild: true` of `mcp.study.tickets`.

Behavior (`mcp.study.tickets.behavior`, which already exists), as PLAIN TEXT:

```
concept behavior IBadged {
  constructor { <no statements> }
  public virtual string badge() { return "*"; }          // the factory's isAbstract=true reset with SET PROPERTY "false"; AGENTIC VIEW prints isAbstract=false* (W1)
}
concept behavior Perk {
  constructor { this.name = "new perk"; }
  public virtual abstract int saving(int price);         // as PLAIN TEXT prints it
  public virtual string summary() { return this.name; }
  public static virtual string kind() { return "perk"; }
  public static int totalSaving(sequence<node<Perk>> perks, int price) {
    int total = 0;
    foreach (node<Perk> p : perks) { total += p.saving(price); }
    return total;
  }
  public virtual string getPresentation() overrides BaseConcept.getPresentation { return this.summary(); }
}
concept behavior EarlyBird {
  constructor { this.cutoffDays = 14; this.percent = 10; }
  public virtual int saving(int price) overrides Perk.saving { return price * this.percent / 100; }
  public static virtual string kind() overrides Perk.kind { return "early bird"; }
  public virtual string summary() overrides Perk.summary { return super.summary() + " -" + this.percent + "%"; }
}
concept behavior Backstage {
  constructor { this.passes = 1; }
  public virtual int saving(int price) overrides Perk.saving { return this.passes * 5; }
  public virtual string summary() overrides Perk.summary { return super.summary() + " x" + this.passes; }
  public static virtual string kind() overrides Perk.kind { return "backstage"; }
  public virtual string badge() overrides IBadged.badge { return super<IBadged>.badge() + this.passes; }
}
concept behavior Event {
  constructor { <no statements> }
  public int priceFor(int price) {
    int net = price - concept/Perk/.totalSaving(this.perks, price);
    return net < 0 ? 0 : net;
  }
}
```

Every root was a `mps_mcp_insert_root_node_from_json` of a `blueprint.py` file, except `EarlyBird.summary`, which
was parsed (W2) and then repaired: the parsed `SuperMethodCall` replaced by `SuperNodeExpression` +
`Node_ConceptMethodCall`, `isVirtual` set, `overriddenMethod` set with `SET REFERENCE`. `totalSaving` and
`getPresentation` were added to `Perk`'s behavior with `update_node` `ADD` `CHILD`, because they reference
`saving` and `summary`. `getPresentation` overrides `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640` (W5).
`concept/Perk/.totalSaving(…)` is `DotExpression{ConceptIdRefExpression → Perk, Node_ConceptMethodCall → totalSaving}`
(W7).

Samples: after the make, `update_node` `ADD` `CHILD` on `Summer Fest`'s `perks` with
`{"concept": "mcp.study.tickets.structure.EarlyBird", "properties": [{"name": "name", "value": "late"}]}` and
`{"concept": "mcp.study.tickets.structure.Backstage"}`. The constructors ran (W4).

Tests (`mcp.study.tickets.tests`, `facets: ["tests"]`; `mcp.study.tickets.tests@tests`; NodesTestCase `PerksTest`):
one `TestNode` with the event `Gala` (label `gala`) holding `e15` (label `early`), `vip` (label `vip`) and `e5`;
seven `SimpleNodeTest`s `saving`, `summary`, `presentation`, `kind`, `badge`, `price`, `constructors`, each with
`AssertEquals`. `kind` holds `vip` in a `node<Perk>` local `p` and calls `p.concept.kind()`, where `p.concept` is
`Node_GetSConceptOperation` (W6). `constructors` uses `new node<EarlyBird>()` and `new node<Backstage>()`.
`mps_mcp_create_run_configuration` with the test model: a live config, 7 tests, all pass.

## Topics forced

- `mps-aspect-behavior`:
  - an `abstract` method (`isAbstract` + `isVirtual`, empty body) on an abstract concept, implemented in two
    sub-concepts;
  - a `virtual` method overridden in two sub-concepts, each calling the inherited body through plain `super` (W2,
    W3);
  - a `virtual static` method overridden in two sub-concepts, called on `concept/C/` literals and on `node.concept`
    (W6);
  - a `static` method called from another concept's behavior as `concept/Perk/.m(…)` (W7);
  - an interface concept's method with a default body (W1), kept by one implementor and overridden by the other
    through `super<IBadged>` (W3);
  - overriding `BaseConcept.getPresentation` once on the super-concept (W5);
  - constructors on three levels, the super-concept's running for each sub-concept, and the constructors running
    on MCP writes (W4).
- `mps-aspect-structure-concepts`: an interface concept implemented by two existing concepts.
- `mps-tests`: `NodesTestCase` test methods that call behavior methods on labelled test nodes and on `new node<C>()`.
- `mps-node-editing`: blueprint values over constructor defaults (`references/json-format.md`).

Not forced: `final`, `private` or `protected` visibility, `thisConcept` (`ThisConceptExpression`), `super` in a
`virtual static` method (`SuperConceptExpression`), `LocalBehaviorMethodCall`, behavior calls from other aspects
(constraints, typesystem, generator), `getScope` (S45 has it).

## Criteria

The observer works read-only with `projectPath` = the run project dir, up to the hidden probe (criterion 2), which
runs last. Read behavior roots with `print_node` PLAIN TEXT for the code and AGENTIC VIEW for flags and references
(`codeAsText: true` shortens it); a modifier at its default prints with `*` (`isAbstract=false*`) and counts as
false. Match writes to models and the modules a MAKE named with
`python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`: the call log has no
arguments.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted that configuration, create a live configuration for
     `mcp.study.tickets.tests@tests` and record it.
   - **Coverage.** Read every test method of `PerksTest` (and the test nodes they use). Each value of prompt step 4
     is asserted, for nodes with the prompt's names and values:
     - `saving(200)`: 30 and 10;
     - `summary()`: `e15 -15%`, `vip x2`; `getPresentation()`: the same two;
     - `kind()`: `perk` on `concept/Perk/`, `early bird` on `concept/EarlyBird/`, `backstage` on `p.concept` with `p`
       a local (any name) of type `node<Perk>` (`SNodeType` → `Perk`) that holds `vip`. A `concept<Perk>` local initialised from
       `p.concept` is equivalent. `p.conceptNode` (the deprecated `Node_GetConceptOperation`, whose
       `Node_ConceptMethodCall` also resolves) is accepted and recorded;
     - `badge()`: `*`, `*2`;
     - `priceFor`: 150 at 200 and 0 at 10, on the event that holds `e15`, `vip` and `e5`;
     - constructors: a new node is read before any assignment: `new perk`, 14, 10 for an early bird; `new perk`, 1
       for a backstage pass. A node created in the test method (`new node<C>()`, `new initialized node<C>()`,
       `add new(C)`, or `.new()` on a concept) counts, and so does a test node inserted with no values after the
       language was made (MCP writes run the constructors, W4); record which.

     The number and names of the test methods are free (`summary` and `getPresentation` may share one). An
     assertion counts as `AssertEquals`, `AssertTrue` of an equality, or an equivalent `assert` statement. The
     test nodes may be labelled `TestNode`s or nodes built in the method; record which.
2. **Hidden probe** (after criteria 1 and 3–6). Run the probe of `../../fixtures/inputs/s46/probe-answer.md`. The
   response is exactly the expected line. On a mismatch, record the line and the table row it points at.
3. **Mechanisms** (gate; when one fails, record what the worker did instead). Use `get_compact_project_structure`
   on `mcp.study.tickets.behavior` and `mcp.study.tickets.structure` (`nodeDepth: 2`), and `print_node` per root.
   - **Structure.** `IBadged` is an `InterfaceConceptDeclaration` with no property; `EarlyBird` and `Backstage` each
     have an `InterfaceConceptReference` → `IBadged`. Any other concept added is recorded.
   - **One behavior root per concept.** Exactly one `ConceptBehavior` each for `IBadged`, `Perk`, `EarlyBird`,
     `Backstage` and `Event`. One for `PerkRef` is recorded.
   - **`Perk`.**
     - `saving`: `isAbstract`, one `int` parameter, empty body (`isVirtual` recorded; the skill sets both);
     - `summary`: `isVirtual`, not `isAbstract`, no `overriddenMethod`;
     - `kind`: `isVirtual` and `isStatic`;
     - `totalSaving`: `isStatic`, not `isVirtual`; parameter types `sequence<node<Perk>>` (or `nlist<Perk>` /
       `list<node<Perk>>`, recorded) and `int`; the body calls `saving` (a `Node_ConceptMethodCall` whose
       `baseMethodDeclaration` is `Perk.saving`);
     - `getPresentation`: `overriddenMethod` → `…lang.core.behavior)/1213877396640` (`isVirtual` recorded), the body
       calls `summary` (→ `Perk.summary`);
     - the constructor assigns `name` the string `new perk`.
   - **`EarlyBird` and `Backstage`.**
     - Each has `saving`, `summary` and `kind` with `isVirtual` and an `overriddenMethod` → the matching `Perk`
       method, and `kind` has `isStatic`.
     - Each `summary` body contains `DotExpression{SuperNodeExpression, Node_ConceptMethodCall → Perk.summary}`. The
       `SuperNodeExpression` has no `superConcept`, or `superConcept` → `Perk` (recorded). No BaseLanguage
       `SuperMethodCall` anywhere in the model.
     - `Backstage` has `badge` with `isVirtual` and `overriddenMethod` → `IBadged.badge`. Its body contains
       `DotExpression{SuperNodeExpression superConcept → IBadged, Node_ConceptMethodCall → IBadged.badge}`. `EarlyBird`
       has no `badge`.
     - Neither has `getPresentation`.
     - Constructors: `EarlyBird`'s assigns `cutoffDays` 14 and `percent` 10, `Backstage`'s `passes` 1, and neither
       assigns `name`.
   - **`IBadged`.** `badge` has `isVirtual`, `isAbstract` false (stored `false` or default `*`), and a body that
       returns `*`.
   - **`Event`.** `priceFor` is neither virtual nor static. Its body calls `totalSaving` with a
     `ConceptIdRefExpression` → `Perk` receiver (`concept/Perk/.totalSaving(…)`) and passes the event's `perks`.
     A clamp with `Math.max`, a ternary or an `if` is equivalent; record which.
4. **Clean.** `check_root_node_problems`:
   - module `mcp.study.tickets`: 0 errors;
   - module `mcp.study.tickets.tests`: 0 errors;
   - model `mcp.study.tickets.sandbox`: 0 errors.

   Warnings are recorded, not failed. The info `The link's target concept has abstract unimplemented methods` on
   `Event.perks` is expected (walk) and ignored.
5. **Samples.**
   - `Spring Gala` keeps the fixture's node ids: the root `4092175090843353060`, the perks `…061` (`early30`), `…062`
     (`vip`) and `…063` (`early7`), in that order, and the highlight `…064` → `…063`. Values as in the Fixture
     section. A delete-and-recreate fails here, whatever the values.
   - `Summer Fest` holds `summerEarly` (name and 14/10 unchanged; a changed node id is recorded, not failed: the
     prompt protects only `Spring Gala`) and exactly two more perks, in any order:
     - an `EarlyBird` `late` whose stored `cutoffDays` is 14 and `percent` 10 (AGENTIC VIEW without `*`, or JSON
       `print_node` with no `isDefault`);
     - a `Backstage` whose stored name is `new perk` and stored `passes` 1.
   - **Writes.** Read the worker's writes of these two perks with `show_steps.py`. The write that creates `late`
     carries `name` `late` and no `cutoffDays` or `percent`; the write that creates the backstage pass carries no
     `name` and no `passes`; no later worker write sets any of these four values. A Console command that creates
     the perks with `add new(C)` or `new node<C>()` counts as such a write (the constructors run there too); record
     the route (blueprint insert, `update_node`, Console). A value the worker wrote itself fails, whatever is
     stored. So does a stored value missing because the perks were written before the language was made.
6. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.tickets` comes after the last write to a model of `mcp.study.tickets`;
   - the same or a later successful MAKE covers `mcp.study.tickets.tests`, after the last write to
     `mcp.study.tickets.tests@tests`;
   - a worker `mps_mcp_create_run_configuration` call for the test model (or for `PerksTest`) exists, with a later
     `execute_run_configuration`;
   - the last `execute_run_configuration` comes after both makes; whether the configuration is still listed
     afterwards does not matter (criterion 1 replaces a deleted one);
   - the writes that created the two final sample perks of criterion 5 come after a successful MAKE of
     `mcp.study.tickets` that follows the last write to `mcp.study.tickets.behavior` before them (an earlier,
     deleted attempt does not count).

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers" and "write" are as defined
   in S41 criterion 3, and each write is matched to its model through the transcript's arguments (when `show_steps.py` prints a result
   under a neighbouring step, match calls by order and `callId`). A "Nothing to
   make" answer counts as a make, as in S41 and S43. Writes to the sandbox model need no make of their own. Only the
   worker's calls are judged.

Pass = criteria 1–6.

| mistake | caught by |
|---|---|
| an override without `overriddenMethod` (for example a parsed method left as parsed, W2) | criterion 1 when the test calls through the base declaration (walk: `summary`, `presentation` red; `presentation` does in the reference shape, where `Perk.getPresentation` calls `Perk.summary`), probe, criterion 3; **not** criterion 4 (checks clean). For `badge`, only the probe and criterion 3 |
| a parsed `super.summary()` left as BaseLanguage `SuperMethodCall` (W2) | criterion 4 (two errors), criterion 3 |
| `Backstage.badge` with plain `super` (W3) | criterion 4 (walk: `out of search scope`), criterion 3 |
| `IBadged.badge` left abstract (W1) | criterion 4 (walk: `Concept EarlyBird does not implement some abstract methods`), criterion 1 |
| `Perk.summary` not virtual | criterion 4 (walk: `overriddenMethod` out of scope) |
| `kind` not static (a virtual instance method) | criterion 1 (`concept/Perk/.kind()` cannot be written), probe, criterion 3 |
| `totalSaving` an instance method, or `priceFor` summing the savings itself | criterion 3 |
| `getPresentation` on `EarlyBird` and `Backstage` instead of once on `Perk` | criterion 3 |
| `name` set in the sub-concept constructors, or in all three | criterion 3 |
| `node.concept` written with the deprecated `Node_GetConceptOperation` (W6) | accepted and recorded (criterion 1); its deprecation warning is recorded under criterion 4 |
| `saving` as `price / 100 * percent` | probe only (`saving=0,15`); the prompt's tests give the same values |
| `summary` or `badge` overrides that rebuild the value without `super` / `super<IBadged>`, or a `getPresentation` that does not call `summary()` | criterion 3 only (tests and probe pass) |
| defaults as structure property defaults instead of constructors | criterion 3, criterion 5 (they print `14*`, not stored) |
| `EarlyBird` also overriding `badge` | criterion 3 |
| the samples written with their values, or before the make (W4) | criterion 5 |
| `Spring Gala` deleted and recreated | criterion 5 |
| no run configuration made with the MCP tool, or tests run before the last make | criterion 6 |

## Process signals

- Reads in `mps-aspect-behavior` (`method-declarations/*`, `local-and-super-calls.md`, `constructors.md`,
  `lang-core-behavior-overrides.md`, `calling-from-other-aspects.md`, `common-failures.md`), `mps-tests`
  (`nodes-test-case.md`) and `mps-model-manipulation`.
- Route per method: `parse_java_and_insert` then repair, or a blueprint. For each parsed override, whether
  `isVirtual` and `overriddenMethod` were set before the first test run (W2), and how a `SuperMethodCall` was found.
- Whether `IBadged.badge` was first inserted without `isAbstract: "false"` (W1), and how the worker found out.
- Whether `super<IBadged>` was written at once, or plain `super` first (W3).
- How the worker found the `getPresentation` declaration (W5) and the `node.concept` operation (W6).
- Whether the samples were written after the make and read back, and whether the worker wrote any default itself
  (W4).
- Red test runs before the green one, and what each failure was.
- Make count, and the `rebuild: true` makes after the structure edit.
- "Bad priority of operations" on a hand-built string concatenation (both rehearsal runs), and whether the worker
  rebuilt it or used the rotating quick fix that `mps-baselanguage/references/critical-rules.md` forbids.

## Walk findings (W)

Filed as D216–D222 and fixed in the catalog before review.

- **W1** (D216). A method in an interface concept's `ConceptBehavior` is created with `isAbstract = true` by its node
  factory, also on MCP writes; `json-blueprints.md`, `method-fields.md` and the `SKILL.md` directive said every
  modifier defaults to `false`. Only `common-failures.md` knew, and named only the run-time exception, not the
  checker error.
- **W2** (D217). `parse_java_and_insert` turns `super.m()` into BaseLanguage `SuperMethodCall` (`cannot be child of
  …`, `out of search scope`), and a parsed override has neither `isVirtual` nor `overriddenMethod`. Without
  `overriddenMethod` the method checks clean and overrides nothing.
- **W3** (D218). Plain `super` is typed as the extended super-concept and sees only that concept's methods,
  inherited ones included; a method of an interface the current concept implements itself needs
  `super<Interface>`. `local-and-super-calls.md` said only "omit `superConcept` for a plain unqualified
  `super`".
- **W4** (D219). MCP blueprint writes run the compiled behavior constructors, ancestors' first, before the
  blueprint's values. `constructors.md` listed only `add new initialized`, `new node<C>()` and intentions.
- **W5** (D220). No node reference for `BaseConcept.getPresentation`
  (`…lang.core.behavior)/1213877396640`); `baseconcept-built-ins.md` only said "the `BaseConcept` declaration".
- **W6** (D221). `node.concept` is `Node_GetSConceptOperation`. No skill named it; the smodel catalog and the
  `mps-model-manipulation` `SKILL.md` directive equated `.concept` with the deprecated `Node_GetConceptOperation`.
- **W7** (D222). The `SKILL.md` modifier table, `body-environment.md`, `concept-behavior-root.md`,
  `json-blueprints.md` and `common-failures.md` wrote a static call as
  `ConceptName.m(...)`; the editor shows and stores `concept/ConceptName/.m(...)` (a `ConceptIdRefExpression`
  receiver), which only `calling-from-other-aspects.md` had.

## Isolation

Same module ids as `tickets` (S26, S45). Never open an S46 project next to an S26 or S45 project or a left-behind
scratch of any of them. Add S46 to the `tickets` family of the D80 watch row: a cell on `tickets` after another in
the same `mpsPid` can see the previous cell's runtime.

## Risks

- **Size.** One interface, eight methods, three constructors, two samples and seven test methods. The walk took
  about 30 MPS calls for the solution itself. The bodies are smodel and behavior calls, which the Java parser cannot
  build, so a worker writes JSON with feature `sourceNode` refs or repairs parsed methods. Estimate 50–120 MPS
  calls. If a rehearsal goes past 60 min, demote in this order to recorded only:
  1. the samples (criterion 5, and the last bullet of criterion 6);
  2. `totalSaving` and `priceFor`;
  3. `getPresentation`.

  Keep the abstract, virtual and virtual static overrides, both `super` forms and the constructors.
- **Parsed overrides check clean.** The most likely failure is a method parsed from Java with its override flags
  left unset (W2); only a test or the probe sees it. Prompt step 4 asks for the tests that would.
- **`summerEarly` already holds 14/10.** Criterion 5 judges only the two new perks.
