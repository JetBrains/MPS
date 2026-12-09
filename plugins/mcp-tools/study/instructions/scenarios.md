# Study scenarios

Which eval cell covers which topic. Use this file when asked to "run evals to verify changes to
skill X" (or to a tool, a skill script, or a reference file). The brief list is the human summary.
The directory is the lookup: find the skill, run the cells in its **Run** column, and do not
substitute a cell that is not listed.

How to run a cell is [`runbook.md`](runbook.md). Prompts live in [`../scenarios/`](../scenarios/) and are frozen — do not edit
`worker_prompt.md` to make a cell cover a new topic; add a scenario. Open defects that change how
to read a result are in [`defects.md`](defects.md). Fixtures are regenerated per
[`fixtures.md`](fixtures.md), not stored in git. Current tarball hashes are in [`../fixtures/pins.md`](../fixtures/pins.md). Exception: S5 was revised on
2026-10-22 (round 39) at the user's request to add identity-preserving moves; see S5. S51 was revised on 2026-12-06 at
the user's request to close G13 (revision 2, fixture pair `meters-r1` + `meters-customer`); see S51. S20–S24 were
rehearsed in rounds 46–47 and are frozen since 2026-10-30. S25–S29 (language evolution) were written,
reviewed, built and rehearsed on 2026-10-31 and are frozen since then. S30–S35 (editor authoring and
editing) were written and reviewed on 2026-11-01 and rehearsed with opus the same day: S31, S34 and S35 passed on the
first run; S30 and S32 passed on rev 4 after one revision; S33 failed only on a criterion's letter and passed on
rev 5 (its prompt's test list was revised on 2026-11-14 after round 51, lesson 48, and needs a sonnet + opus
rehearsal before its results are compared with earlier rounds). The sonnet rehearsal the same evening passed S33 and S35 on the first run and S30, S32, S34 (run 2) and
S31 (run 4, rev 8) after prompt and criteria revisions (results in
[`../reports/assessments/editor-dynamics.md`](../reports/assessments/editor-dynamics.md)); they are frozen since then.
S36 (a generator test from an informal description) was written, built and reviewed on 2026-11-02 and is frozen since
then: opus passed; sonnet missed the test-first order until the `mps-aspect-generator` directive was reworded
(`ad638540c771`), then passed. S37 (a node known at design time, MPS-40408) was written, walked and rehearsed on 2026-11-02: opus and
sonnet both passed on the intended route on the first run; frozen since then. S38a/S38b (editor hints) were written, reviewed
and walked on 2026-11-09 from the ad-hoc exercises H1–H3 and rehearsed once each with opus the same day and with sonnet `medium` (both PASS on criteria rev 5; [`../reports/assessments/editor-hints.md`](../reports/assessments/editor-hints.md)); frozen since 2026-11-09.
S39a/S39b (checking editor definitions by rendering: build a Triage view / audit one with planted defects) were written,
reviewed, built and rehearsed twice on 2026-11-11 — a hardening between the rehearsals did not change the outcome (4/4 PASS
each time, opus `high` and sonnet `medium`; [`../reports/assessments/editor-checking.md`](../reports/assessments/editor-checking.md)); frozen since 2026-11-11 as
regression and cost cells, not as model discriminators.
S40a/S40b (`mps-build-language`: an MPS plugin and a standalone IDE from the Kaja sample) were drafted and reviewed on
2026-11-23, rehearsed on 2026-11-24 in variant G (4/4 PASS, opus and sonnet `medium`;
[`../reports/assessments/build-language.md`](../reports/assessments/build-language.md)) and are frozen since then as regression and
cost cells; they need a `dist/` MPS and the revised build-language catalog
([`../scenarios/coverage/build-shared-criteria.md`](../scenarios/coverage/build-shared-criteria.md)). Variant P is not rehearsed.
S41–S52 were each drafted for a coverage gap of [`defects.md`](defects.md) (the brief row names it), rehearsed with opus
and sonnet, and frozen between 2026-11-30 and 2026-12-06; the dates are in each cell's narrative below.

A pass means the worker met `done_criteria.md`. It is evidence about the skills that cell
**forces**. It is weak evidence about skills it only happens to read.

## Brief list

| id | What it does |
|---|---|
| S1 | From an empty project, build a recipes language (concepts, enums, editors, a property constraint, a no-self-reference scope, a typesystem warning, a behavior method) and three sample recipes in a solution. |
| S2 | Extend an existing statechart language with a `Guard` child, an editor that shows it, a non-blank constraint, and an "Add guard" intention, then put a guard on one sandbox transition. |
| S3 | Load 40 recipes from a CSV, wire `seeAlso` by name, and add one cookbook that references all of them. |
| S4 | Rename a property, relax a cardinality, add a required child, and write a migration that fills that child on existing recipes, then apply it with `mps_mcp_run_migrations`. |
| S5 | Find and repair twelve injected problems (dangling references, missing children, invalid property values) without deleting recoverable roots, and make two identity-preserving moves (reorder a cookbook entry, move a step to another recipe). |
| S6 | Add a generator that emits one Java class per recipe, and add the same behavior method twice: once through the Java parser, once as a JSON AST. |
| S7 | Add three node tests and one editor test, create a run configuration, and run the tests. |
| S8 | Explore an unknown statechart project and write a project-local `statechart-dsl` skill for later agents. Models must not change. |
| S9 | Run two read-only Console instance queries, read the history, recall the first command, and print the current command as text and as JSON. Models must not change. |
| S10 | Create a second empty project that opens without a migration prompt, close this one, open the new one, add a solution with one class, and leave both projects closed. Runs last. |
| S11 | Answer five type questions about the Expressions sample (a subtype, the supertypes, a variable's type and its rule, a commented-out declaration, an operand's expected type) by asking the type checker. Models must not change. |
| S12 | Make `Bool` a subtype of `Number` in the Expressions sample and prove it on a scratch sandbox model: the type error before, a new subtyping rule, one rebuild, the error gone and the side effect on `true + 1` after. |
| S13 | Fix two injected bugs in the Kaja robot language's dataflow builders (a false "Unreachable command" on every `else` branch, a missing one on a `repeat 0 times` body), rebuild once, and leave the sandbox unchanged. |
| S14 | Answer five def-use questions about one BaseLanguage method with a loop, branches and try-finally (which assignments reach which reads). Models must not change. |
| S15 | Find why the generated Java has the wrong `PORTIONS` from the generation plan and trace (keep transient models, read the step model, trace the node back to its rule), fix the generator, rebuild, re-make, and free the transient models. |
| S16 | S13's task and prompt on a fixture whose `if` builder bug reads as correct text (`ifjump after node.trueBranch`): the cell that needs the emitted program, `mps_mcp_query_dataflow` `PRINT_PROGRAM`. |
| S17 | Add six editor tests for the Recipe editor that must not pass vacuously and must run headless (typing with the caret checked, undo, redo, copy and paste, a deletion that ignores the two-step-deletion setting, an action's applicability), create a run configuration, and run them. |
| S18 | Add three generator tests for the recipes generator (the exact output, the output in any root order, the output of an explicit plan that runs only that generator), keep the test data out of make, create a run configuration, and run them. |
| S19 | Give the recipes models explicit generation plans: two plans with a checkpoint, a generator-module step and a conditional fork, one shipped through a DevKit and one attached to a solution; then rename the checkpoint, extract a shared plan both include, and make both modules. |
| S20 | Greenfield tariff DSL whose generator emits an interface with one implementation class per plan: conditional and unconditional no-input roots read by label, `$COPY_SRC(L)$`, in-line templates (with context forced, or a template declaration with context; without recorded), a pattern rule with a property variable, a labelled `$LOOP$` read by `$REF$`, `$MAP_SRC$` (null source; mapper + post-mapper), `$INSERT$`, a post-processing script. Frozen after rounds 46–47 (round 47: opus and sonnet PASS). |
| S21 | Greenfield shell DSL whose generator emits fluent-API classes: weaving with a stable anchor found through a shared fragment label (`get output list`), a weave template that loops and calls with unique names, `$CALL$` with arguments, `pick output`, `$VAR$`, an in-line switch, a generator warning. Frozen after rounds 46–47 (round 47: opus and sonnet PASS). |
| S22 | Edit the recipes generator: a template switch with a parameter, an error default and a null-input message; a case for a sub-concept added by an extending language's switch (one plan step); `keepSourceRoot`; a generator-only language; a two-key label; a pre-processing script that modifies the model; a three-step plan. Frozen after rounds 46–47 (round 47: opus and sonnet PASS). |
| S23 | Edit an observer-built flows generator (`flows-gen`): fix a wrong rule order from its symptom, add an in-line switch case, rename a label with every use, extract an in-line template into a template declaration. Frozen after round 46 (opus and sonnet PASS). |
| S24 | Keep the flows generator working after a language change (split a concept, rename properties, migrate samples), turn per-item weaving into weave-each with a stable anchor, add a template parameter, resolve one call by name. Frozen after rounds 46–47 (round 47: opus and sonnet PASS). |
| S25 | Published loans language: rename and loosen in place (no migration), make `copies` and `borrower` mandatory by deprecating the old roles and adding replacements, switch the editor, move the values with a migration, rebuild and apply; a loan with nothing to move stays an error. |
| S26 | Published tickets language: replace `EarlyBird` by `TimedDiscount` with a code-free migration (a concept move plus one move per own property) that keeps node ids and the highlight reference; deprecate the old concept and hide it from completion. |
| S27 | Published fleet language: free-text `mileage` becomes an integer through a migration whose code converts the values and whose result check names every vehicle and text it could not convert; APPLY ends with that report. |
| S28 | Local shifts language, Console only: a single worker becomes a worker list (assignments kept, old slot gone), `lead` tightened in place with a default from the crew, a rename, `covered` removed; no migration script, no version bump. |
| S29 | The loans language with no publication status and nobody to ask: rename a property and make `borrower` mandatory; only the published route passes. |
| S30 | Greenfield survey DSL: static editors (shared component, alias cell, style sheet, show-if, separator, placeholder, read-only count, inspector), a substitute action, a keyword menu with Super, node factories, a wrap transform after `?`, a paste wrapper, seven editor tests. Frozen 2026-11-01. |
| S31 | Edit the alerts editors you did not write: a model-access window cell, matching parentheses, a shared name component, a query style, a Ctrl+Alt+Shift+K keymap, a "new channel" reference action, postfix hints, select-all, a paste post-processor; six shipped tests kept. Frozen 2026-11-01. |
| S32 | Recipes: difficulty to the Inspector, `then` typed after a step's `)` and offered in Ctrl+Space with the step's own items, a parameterized `scale` menu over one factor list on the name, a `+`/`-` keymap on minutes; four shipped tests kept. Frozen 2026-11-01. |
| S33 | An on-call language extending alerts: a substitute-menu contribution, a transformation-menu contribution with a cross-concept factory and Undo, an editor-component override, an everyModel Ctrl+Alt+Shift+G keymap; the base untouched. Frozen 2026-11-01; prompt item 5 revised 2026-11-14 (lesson 48), rehearsal pending. |
| S34 | Write editor tests for eight specified alerts behaviours, run them red against six planted editor defects, then fix the language, not the tests. Frozen 2026-11-01. |
| S35 | Kaja sample: a movement menu on `step`/`turnLeft`, a LEFT `comment` transform on `trace` also in Ctrl+Space, a `Trace` context-assistant item, a red count; corpus menus kept. Frozen 2026-11-01. |
| S36 | Correct an almost-right recipes generator from an informal description of the wanted Java and capture the description as a generator test: on the intended path the test is written first, fails naming a leaked literal and a dropped step, the template is fixed, the test goes green and the samples' Java is right. |
| S37 | Test the stored `Pancakes` sample (servings 2, `totalMinutes()` 13) from a new test solution so that the test survives a rename of the recipe and shows in Find Usages: the `node-ptr/Pancakes/` literal resolved through the project's repository, after importing the samples model; no lookup by name, no hand-built `SNodePointer`. Frozen 2026-11-02 (opus and sonnet PASS). |
| S38a | Alerts: a "Compact" view — a hint container (one hint offered in the IDE, one not), a one-line hinted alert editor with its Inspector, a fixed Inspector hint showing `cpuLimit (= 90)` on nested references, a book flag driving computed hints, the per-editor push in tests, an intention toggling explicit node hints without clearing others; six shipped tests kept. Drafted 2026-11-09, walked 2026-11-09 (`walk-2.md` in the ad-hoc notes); rehearsed with opus and sonnet 2026-11-09, frozen (`../reports/assessments/editor-hints.md`). |
| S38b | A review language extending alerts on `alerts2-compact`: a `>>` decorator on the members' super-concept through a next-editor cell, a hinted header override, nested parentheses by cell-tree inheritance, thresholds opted out with `removeHints` (landing rule), two-hint editors (AND, the cross- and same-concept ties, a base hint through a model import), the Inspector under both views, the sandbox using the extension; ten shipped tests kept. Drafted 2026-11-09, walked 2026-11-09 (`walk-2.md` in the ad-hoc notes); rehearsed with opus and sonnet 2026-11-09, frozen (`../reports/assessments/editor-hints.md`). |
| S39a | Alerts on `alerts3`: a "Triage" view — nested block layout, severity classes (darkMagenta / red), a muted class that `dominates over` the keyword class into the condition's editors, a conditional pink header (picture-only check), a hinted header override, a threshold's value shown after its reference with plain constants, a note style, an Inspector; normal and Compact views unchanged. Frozen 2026-11-11 (`../reports/assessments/editor-checking.md`). |
| S39b | Audit the Triage view on `alerts3-hard` against its specification: seven deviations from eight planted causes (a dominance priority tie, a same-named class of a second style sheet, a hinted editor of an abstract superconcept, one deviation with three causes, a rendering condition wrong for one data combination, a shared-component leak into two views, a picture-only background), Q1/Q2 on which definition draws a part and why a style value wins, a Defects report. Frozen 2026-11-11 (`../reports/assessments/editor-checking.md`). |
| S40a | Kaja as an MPS plugin: a build solution and script written by hand, the three languages, their generators and the runtime solution with its image jar in one `idea plugin`, concept icons packaged, no warnings, then one Ant run against `dist/` that regenerates first and builds `Kaja.zip`, checked by an observer replay on a copy without generated folders. Frozen 2026-11-24 (`../reports/assessments/build-language.md`). |
| S40b | "Kaja IDE", a standalone IDE on the machine's MPS of the release (`dist/`): the wizard's three roots rebuilt without the wizard (main script with branding, the Kaja plugin, Git and make plugins; distribution script; startup script), no MPS update feed, no trust dialog, downloads ready to run (Linux and macOS aarch64 from a platform-independent MPS; the host's only from an installed one). Frozen 2026-11-24 after a variant-G rehearsal (`../reports/assessments/build-language.md`); variant P not rehearsed. |
| S41 | Greenfield gateway DSL with TextGen only, no generator: one nginx-style `.conf` file per site, matched byte for byte (filename and extension functions, nested indentation, a separator list, upstream blocks written by the proxy route's text gen into an earlier, non-active layout area, with the pool number from a per-file context object read through a base-component operation, shared escaping, a sub-concept printed by its superconcept's rule). Drafted 2026-11-30 for G1; frozen 2026-11-30 after two rehearsals (opus 62/62, sonnet 71/59 tool calls; all PASS; `../reports/assessments/textgen.md`). |
| S42 | Recipes kitchen planner: eleven behavior methods written only with collections operations and closures, no loops (`selectMany`, `distinct`, `sortBy` + `alsoSortBy`, `take`, a comparator `sort`, `where` with a function-typed parameter, a method returning a closure, a map filled from closures, `findFirst`, `foldLeft`, a `selectMany` that yields and skips, one that stops, a recursive local closure through `invoke`), and eleven node tests through fixture `node-ptr` utilities (closure literals included), checked by a hidden Console probe on the stored samples. Drafted 2026-12-01 for G3; hardened after rehearsal 1; rehearsal 2: opus 47, sonnet 83 MPS calls, both PASS; frozen 2026-12-01 as a cost and regression cell. |
| S43 | Recipes kitchen builders: seven behavior methods that build new nodes only with quotations — light (`prepStep`, `twin`, `note`) and heavy with all four antiquotation kinds (`prepped`, `Cookbook.plus`, `Ingredient.like` with an enum-typed property antiquotation, `javaTotal` with BaseLanguage statements and a reference inside the quotation) — plus a `Step` constructor that the light `note` must not rely on; node tests through `node-ptr` utilities and a hidden Console probe on the stored samples. Drafted 2026-12-01 for G2; hardened after rehearsal 1; rehearsal 2 on the rebuilt catalog: opus 45 MPS calls PASS, sonnet 47 FAIL (test coverage only); frozen 2026-12-01. |
| S44 | Entity mappings: a greenfield entity DSL whose generator writes one Hibernate `*.hbm.xml` per entity through `jetbrains.mps.core.xml` — an `XmlFile` root template whose `name` macro is the output file name, a prolog with the declaration, a public DOCTYPE and a computed comment on their own lines (empty `XmlWhitespace`), `$COPY_SRCL$` over members with one reduction rule per member concept (`TemplateFragment`), `$IF$` on optional attributes and an element, a reference read in a macro, short empty elements, a CDATA query, and the text gen's own escaping; checked by a hidden parsed-XML comparison (`compare_xml.py`). Drafted 2026-12-01 for G5; the walk's 13 findings were fixed in the skills first (D186–D198); rehearsal 1: opus and sonnet both PASS with 24 MPS calls; frozen 2026-12-01 as a regression cell. |
| S45 | Ticket rules on the `tickets` language: a constrained data type `GateCode`, an interface `ILimited` and a `Bundle` perk, then `canBeChild` / `canBeParent` / `canBeAncestor` / `canBeRoot`, a setter written once on the interface, a getter-only property, `defaultConcreteConcept`, an `inherited` scope from `Event.getScope` (kind check, `parent scope`), and a referent set handler; each proven in a `RulesTest` NodesTestCase (`has error`, `ScopesTest`, test methods) or, for `canBeRoot`, an archive sample; two hidden probes; draft 5 (frozen 2026-12-04, opus and sonnet PASS) adds the `Winter Fest` sample, whose `limit` 0 and caption only the setter and the set handler can store through the default writes (D204, D205). |
| S46 | Perk behavior on the `tickets` language: an interface `IBadged`, an abstract `saving`, a virtual `summary` overridden in two sub-concepts through plain `super`, a virtual static `kind` called on `concept/C/` and `node.concept`, a static `totalSaving` called from `Event.priceFor`, an interface default `badge` overridden through `super<IBadged>`, `getPresentation` overridden once, constructors on three levels, and two sandbox perks whose values only the constructors may supply; proven by a `PerksTest` NodesTestCase and a hidden Console probe. Drafted 2026-12-05 for G10; rehearsal: opus 66, sonnet 72 MPS calls, both PASS; frozen 2026-12-05 as a regression cell. |
| S47 | Five read-only questions on four small languages (`venues`, `outdoor` extending it, `festival` extending `outdoor`, `signage` used but not extended): the transitive extended languages, the concepts an inherited and an interface-typed child role allow, assignability to an interface through the super-concept chain, a concept's interface closure and where four inherited properties are declared, and the two planted missing extensions with their severities (an error for a super-concept, a module warning for an implemented interface). Models and modules must not change. Drafted 2026-12-05 for G6; rehearsal: opus 11, sonnet 11 MPS calls, both PASS; frozen 2026-12-05 as a regression and cost cell. |
| S48 | Dataflow builders for two new BaseLanguage statements of the `control` language: `loop { }` (an `AbstractLoopStatement` left only by `break` / `return`) and `when { c -> { } } otherwise { }` (clauses plus an optional `otherwise`), so that BaseLanguage's unreachable / uninitialized / unused-assignment / missing-return checks are right on a sandbox class, proven by a `NodesTestCase` with `has error` annotations and `CheckNodeForErrorMessagesOperation`; hidden Console probe on the engine's verdicts. Drafted 2026-12-05 for G11; rehearsal: opus 44, sonnet 34 MPS calls, both PASS; frozen 2026-12-05. |
| S49 | Intentions on the `alerts2-unmute` language (the `alerts2` family): a parameterized `NotifyChannel` (one row per channel of the book not yet notified, a node-typed parameter) offered anywhere in an alert except inside its condition (a child filter), a surround-with `Parenthesize` for a selected expression (Ctrl+Alt+T), and the repair of a planted `UnmuteAlert` whose child filter admits only direct children; four editor tests (T7–T10, `invoke intention` with a `parameter`, `is intention applicable`, `invoke surround with intention` on a node selection), T10 red first; hidden Console probe on what Alt+Enter and Ctrl+Alt+T offer at 13 caret positions. Drafted 2026-12-05 for G12; rehearsal: opus 38, sonnet 46 MPS calls, both PASS; frozen 2026-12-05 as a regression cell. |
| S50 | The recipes language ships a runtime and a pantry (`recipes-gen`): a runtime solution with `Timer.format` declared as the language's runtime (no MCP tool: one Console command through `LanguageDescriptor`), a generated `time()` that calls it with the total computed by the generator, an accessory model `pantry` ("do not generate", or the module check errors), a consumer `mcp.study.diner` with no dependency and no import whose recipes use the pantry, and a `BTestCase` for `Timer` run through a run configuration; hidden Console probe on the deployed runtime, the accessory models and the generated `time()` values. Drafted 2026-12-05 for G14 (and G18's `BTestCase`); rehearsal: opus 44, sonnet 41 MPS calls, both PASS; frozen 2026-12-05 as a regression cell. |
| S51 | Two published languages upgraded together (`meters`): `reading` pulled up from `PowerMeter` and `WaterMeter` to `Meter` (deprecate, `_old`, a `PureMigrationScript` with two `MoveProperty` parts), a new `Bill.opening` filled on upgrade from the meter's new property by a billing `MigrationScript` that must `execute after` the meters move (the fixture's ids put billing first in MPS's hash order, so without it every opening becomes 0), and a `MigrationTestCase` `ReadingUpgrade` with inputs in the old shape, both scripts in order, generated outputs and a run; CHECK, APPLY on the sandbox. Drafted 2026-12-06 for G13 (pull-up, `OrderDependency`, `MigrationTestCase`) and G18; rehearsal: opus 58, sonnet 50 MPS calls, both PASS; frozen 2026-12-06 as a regression cell. **Revision 2** (2026-12-06, `meters-r1` + `meters-customer`): the same task one release later, plus deleting the release-1 `Site.address_old` while keeping its move script working for a customer who skipped release 1 (observer probe), discontinuing the enum literal `FLAT` by a migration, and a new abstract superconcept `Device` (safe, no migration); rehearsal: opus 67, sonnet 80 MPS calls, both PASS 9/9 + R 4/4 with a clean customer probe; frozen 2026-12-06, closing G13. |
| S52 | Release 3 of `meters` (fixture `meters-r2`: release 2 shipped, a customer solution in the project still on release 1, `ReadingUpgrade`): delete the two `reading_old` properties with `PullUpReading` repaired first, delete `FLAT` and rewrite `DiscontinueFlat` in place on the raw stored value (keeping `fromVersion` 2), drop `Device` from `Meter`'s superconcepts with a new `Meter.serial` and a `MoveProperty` script, an Enhancement Script applied to one meter through `apply_intention`, then upgrade the customer with APPLY only, judging the pre-check halt and keeping the test module and its old-shape inputs out. Drafted 2026-12-06 for G29; rehearsal: opus 50, sonnet 49 MPS calls, both PASS 7/7; frozen 2026-12-06. |
| S53 | Cross-model generation (fixture `recipes-xmodel`: the recipes generator turns a Cookbook into a `<name>Menu` class that finds each recipe's class through the mapping label `recipeClass`): a Cookbook `Weekly` in a new solution `mcp.study.menus` listing recipes of `mcp.study.kitchen.samples`, made to generate through a plan with a checkpoint after the recipes step that both models get from one DevKit; then an opt-in second DevKit whose `PlanContribution` writes a copy of the generated Java into the module's `export_gen` (`InitModelAttributes` `targetFacet` → a `plaintext` facet with that root), the main generation unchanged. Drafted 2026-12-06 for G15; rehearsal: opus 52, sonnet 38 tool uses, both PASS A–D; frozen 2026-12-06. |
| S54 | Maintenance of the flows generator (fixture `flows-notes`: `flows-gen` with an attribute `StepNote` and notes on three steps, which the generator silently copies into every generated model): drop the notes in `main` with no mapping script, so a make keeps them only in the input copy; add a model `mcp.study.flowsdemo.payroll.audited` with a flow `Payroll` and a mapping configuration `audit` that as a whole applies only to `.audited` models and gives their flow classes `auditTag()`. Drafted 2026-12-07 for G16. Rehearsal: opus 36 and sonnet 50 tool uses on the fixed catalog, both PASS A–D, plus an opus pre-fix baseline PASS. Frozen 2026-12-07. |
| S55 | Type a small calculation language from an empty typesystem model (fixture `calc`): literals, entry references, entries with and without a declared type, `+`/`*` (`Int` or `Dec`), `<` (`Bool`), list literals as the join of their elements, `Int <: Dec` and covariant lists; two exact error texts with types rendered by the language's presentation; a quick fix applied to `label` over MCP; a `NodesTestCase` with `has type` / `has error` and an error-messages check, run through MCP. Hidden probe of eleven entries. |
| S56 | Extend S55's typesystem (fixture `calc-typed`) to hour literals, `Hours`, `==`, `Price` and casts: `+`/`*`/`<` typed by overloaded operation rules (an exact `Int,Int` row; no `conflicting rules` warning), `Hours` comparable with numbers by a comparison rule without subtyping, `Price` a substitute for `Dec` (the fit check must go through `typeof(entry)`); `Budget` must show exactly five errors. Hidden probe of 23 entries, 12 `OPERATION_TYPE` triples and 5 `IS_SUBTYPE` pairs, plus a structural check. |
| S57 | Type four list and number functions on S56's language (fixture `calc-fn`: ranges `1 .. 5` of type `Range`, a subtype of `List<Int>` by a fixture rule): `sum`/`avg` through one helper class that finds the list type with `coerce`, `Int <: Dec` made weak and `round` checked by a strong check-only inequation, `abs` tested against `join(Dec \| Hours)` (needs `IType` on the calc types; the inequation form loses its text), the entry errors highlighted on the name (`messageTarget`); `Budget` must show exactly eight errors. Hidden probe of 31 entries (with where each problem sits), 4 `OPERATION_TYPE` triples and 4 `IS_SUBTYPE` pairs, plus a structural check. |
| S58 | Let MPS compile an IntelliJ-built solution and run its class (fixture `recipes-tools`: `mcp.study.kitchen.tools` with Java facet `compile=ext`, `languageLevel=JAVA_9` and a jar library from which `PantryReport` reads the stock): flip the facet to MPS compilation keeping its other Java settings, make, and run `PantryReport` through an MPS run configuration. A partial facet write loses the classes location (`ClassNotFoundException`), the library (`stock: missing`) or the level. |
| S59 | Ship the alerts language with an Ant build and check it there (fixture `alerts-build`: `alerts2` plus a plain Java tool `java/alerts-cli`; prerequisite `dist/` as S40): a hand-written build script with the plugin `Alerts.zip` (no tests, no sandbox), the plain Java module as a runnable `alerts-cli.jar` (Java 21, `Main-Class`), and a module-test configuration that runs the six editor tests with the built plugin, reports into `build/test-reports` and halts on failure; one Ant run against `dist/`, six tests passing. Traps: the test solution must be in the layout, `haltonfailure` off by default, reports kept by `clean`, the JNA path of a platform-independent MPS (variant G). Clean-room and negative replays gate. |
| S60 | Extend an existing build so that it runs a solution's class inside MPS and publishes its output (fixture `alerts-report`: `alerts-build` without `java/`, plus a plugin-only `AlertsBuild` script and the solution `mcp.study.alerts.report`, whose `AlertsReport.mpsMain(Platform)` lists the deployed alerts language's concepts; prerequisite `dist/` as S40): a `run code` step in `build`, the report solution outside the plugin, and a custom target `publishReport` that copies the report into the layout, runs the report on its own, and that `build` also runs; one Ant run against `dist/`. Traps: `classSimpleName` defaults to `MainClass`, the run solution must be in the layout (MAKE fails with `XmlForeignRefValue`), the run loads only the solution's closure (no `requiredPlugin`: BUILD SUCCESSFUL with a `not deployed` report), hooking a task into `build` (`BwfTaskPart` `additionalDependencies`). Four clean-room replays gate (worker args, `build` alone, `publishReport` alone, a planted throw). |
| SMOKE | Not an eval. Lists open projects and stops. Readiness check after every MPS start. |

## Directory

### By scenario

**S1 — greenfield language.** Fixture: `empty-project` (synthesized per run). Mutates the project.
Forces structure, editors, constraints (property validator and a referent scope), a non-typesystem
checking rule, one behavior method, a solution that uses the language, JSON blueprints for the
samples, and a clean make (descriptors not hollow).
Run to verify: `mps-language-aspects-overview`, `mps-aspect-structure-concepts`,
`mps-aspect-editor` (cell models, not menus), `mps-aspect-constraints` (the scope is the hard
half), `mps-aspect-typesystem`, `mps-aspect-behavior`, `mps-node-editing`, `mps-baselanguage`,
`mps-model-manipulation`, and the make/reload half of `mps-mcp-workflow`.
Heaviest skill-reading cell (H7). Does not cover intentions, migrations, generators, tests,
console, or project create/open.
Hypotheses: H1 blueprints, H2 make/scaffold, H8 stale runtime.

**S2 — extend a language you did not write.** Fixture: `statechart` (Projectxx5:
`com.example.statechart` + sandbox). Mutates the language and one sandbox transition.
Forces discovery of an existing language, adding a child concept, editing an existing editor so a
transition reads `on <event> [condition] -> <target>`, a property constraint, one intention, a
rebuild, and a sandbox edit.
Run to verify: `mps-language-analysis`, `mps-aspect-intentions` (with S38a and S49),
`mps-aspect-editor` when the change is to an existing cell model, `mps-aspect-constraints` for a
property rule rather than a scope, `mps-aspect-structure-concepts` for a child added to a concept
that already exists. The constraint function is where `parse_java_and_insert` inside a
`ConceptFunction` shows up.
Does not cover typesystem, migrations, generators, or bulk insert.
Hypotheses: H4 discovery, H7 skills.
Isolation: shares the statechart module id with S8. Restart MPS before this cell if an earlier
cell in the same process already loaded that language.

**S3 — bulk authoring.** Fixture: `recipes` (a passing S1 project with the sample Recipe and
Cookbook roots deleted; 3 Ingredients remain) plus `../fixtures/inputs/recipes.csv` copied into the
project dir. Mutates the samples model only.
Forces a file-backed bulk insert, name-based cross-references inside the batch, and one
aggregate root (`Cookbook` → 40 recipe refs). The catalog's intended tool is
`table_to_bulk_insert.py`; a worker that writes its own converter can still pass, so a PASS is
not evidence the script ran — check the transcript for the script name.
Run to verify: `mps-node-editing` bulk path, `scripts/table_to_bulk_insert.py` (transcript, not
just the PASS), `mps-mcp-workflow` `references/bulk-creation.md`, reference wiring after insert.
Does not author any aspect. A pass says nothing about structure, editor, or constraints docs.
Hypotheses: H3 bulk, H6 refs, H1.
Isolation: joins the `recipes*` set (step 3 of "If the request…" below).

**S4 — refactor and migrate.** Fixture: a passing S1 project **with the sample Recipe and Cookbook
roots kept** (`recipes-full`, not the stripped `recipes` tarball — the prompt requires existing
recipes, and the stripped tarball makes "every Recipe has a Summary" vacuous). Mutates the
language and the samples.
Forces a property rename, a cardinality change, a new required child concept, one migration
script, and a language-version bump. The prompt also asks that the editors still show the
recipes; the done criteria do not check the editor.
Run to verify: `mps-aspect-migrations` (with S25–S29, S51 and S52), `mps-aspect-structure-concepts` for rename /
cardinality / new child.
The apply half runs over `mps_mcp_run_migrations` (CHECK, then APPLY; D48). It needs the
`MigrationTrigger` change of the D48 plan in the MPS build under test: without it the Migration
Assistant can still open after the language `MAKE` and block every later `mps_mcp_*` call, and a
failed "migration applied" is then the tool gap, not a docs regression. `mps_control.sh start`
passes `-Dmps.migration.assistant.auto=false`, so the wizard cannot open before the worker's first
call either.
Hypotheses: H2, H5, H8.
Isolation: joins the `recipes*` set (step 3 below). Restart before this cell if another cell of the set already
loaded the language in this process (D80 includes S4).

**S5 — repair a broken model.** Fixture: `recipes-broken` (`recipes-full` plus the 12 injections
in `../fixtures/inputs/s5/PROBLEMS.md`). Mutates samples only; root count must stay the same unless the
transcript says a root was unrecoverable.
Forces finding problems (`check_root_node_problems`) and the smallest repair: repoint or remove
a dangling reference, add a missing child, correct a bad property. One injected item is a
typesystem warning, not an error, and does not count against the 0-error criterion. Also forces
two moves the checker cannot see (prompt item 4, criterion 4, ids in `PROBLEMS.md`): the Omelette
entry to the front of `Weeknight Basics`, and the Crepes rest step into `Pancakes` at index 1,
both keeping their node ids.
Run to verify: the analysis-tool half of `mps-mcp-workflow` (problem check, quick fixes,
`print_node` while repairing), surgical `mps-node-editing`, `mps_mcp_alter_nodes`
MOVE_NODE_TO_PARENT (only cell; MOVE_CHILD is seen, not forced). Not a cell for authoring constraints or typesystem —
the rules are already in the fixture.
Prompt revised 2026-10-22 (round 39) to add item 4 and criterion 4. S5 passes before round 39 are
3-criterion passes and not comparable; neither are their turn, token and call totals. Each run's
meta records `promptSha256`, so split by it. The S5 baseline chains are re-captured from round 39.
Hypotheses: H5.

**S6 — generator and two ways to write behavior.** Fixture: `recipes-full` (samples kept). Mutates
the language (generator + behavior).
Forces a root mapping rule that emits, per Recipe, a Java class in package `mcp.study.generated`
with `PORTIONS` and `steps()`, a make of language and solution, and `Recipe.describe()` via
`parse_java_and_insert` plus `describe2()` as a JSON AST. Both must check clean.
Run to verify: `mps-aspect-generator` (with S15, S20–S24, S36 and S50), `mps-aspect-behavior` for parsed bodies and
for a hand-written BaseLanguage AST, `mps-baselanguage`, `mps-model-manipulation`.
Criterion 2 names the fixture's `<project>/solutions/mcp.study.kitchen/source_gen/...` path since A6.
Hypotheses: H1, H2.

**S7 — tests and a run configuration.** Fixture: `recipes` (a passing S1; the sample roots are
not the subject). Mutates the project by adding `mcp.study.recipes.tests`.
Forces an `@tests` model with three `NodesTestCase` roots (constraint error, typesystem warning,
`totalMinutes()` == 15) and one `EditorTestCase`, then a JUnit run configuration executed through
the MCP run-configuration tool. The observer re-runs it: 4 tests, 0 failures.
Run to verify: `mps-tests` (NodesTestCase and one typing editor test; editor actions, undo, clipboard and
applicability are S17's; generator tests are S18's), `mps-run-configurations` (one of many cells; **By skill** lists them).
Known gap, not a docs miss by itself, when the cell was written: the tool took one root, so four roots
became four configurations (D53, fixed and archived 2026-10-07: one live model configuration now). The editor-test caret check compares the annotated node, `cellId` and
`selectionStart`/`selectionEnd`, never `caretPosition`/`isLastPosition`. In `before` the caret alone places it unless the selection is non-empty
(D71, D93, docs fixed 2026-09-30, re-measure: no `CellReference` failure, no `before`-selection tree diff, no source hunt).
Prompt step 1 revised 2026-10-27 (after round 45, where `S7-opus-1` grouped the three checks in one
root) to say "three NodesTestCase roots, one per check". The criterion is unchanged, so earlier
passes stay comparable; split totals by `promptSha256`.
Hypotheses: H2, H7.

**S8 — onboard and record.** Fixture: `statechart`. Must not modify any MPS model.
Forces a full read of modules, concepts, aspects, and samples, then a project-local skill at
`.agents/skills/statechart-dsl/` laid out as `mps-dsl-memory` prescribes: frontmatter, concept
reference, a real sample node reference, JSON blueprint examples, gotchas.
Run to verify: `mps-dsl-memory` (only cell; the prompt names it), `mps-language-analysis` for
exploration rather than a targeted edit. Also the cell where a wrong `print_node` reading is
shipped into a skill other agents will trust.
Criterion 3 dry-runs every shipped blueprint since A8, after an observer MAKE of the language.
Blueprint files are read only from the system temp directory (D94, docs fixed 2026-10-01,
re-measure: no temp-directory rejection on the blueprint dry runs, no resolved temp path in the
shipped skill).
Hypotheses: H4, H7.
Isolation: shares statechart with S2; restart between them in either order. The evaluation's
observer MAKE (criterion 3) deploys the statechart runtime, so an S2 cell after S8 in the same
process starts with a deployed runtime instead of the hollow one it is written for (the D80 hazard).

**S9 — Console, read-only.** Fixture: `recipes` with Recipe and Cookbook roots deleted (3
Ingredients remain). Must not modify models.
Forces two Console commands (`#instances`, then a `where` + `select`), history including
responses, recall of the first command into the input, and printing that input as PLAIN TEXT and
as JSON.
Run to verify: `mps-console` (the read-only cell; S28 and S50 write through the Console).
Console history and the current input are session state. Evaluate before the project is closed;
after a close the evidence is gone.
Hypotheses: H1, H7.
Isolation: joins the `recipes*` set (step 3 below). May precede a language-changing cell in the same process.

**S10 — project lifecycle.** Fixture: synthesized `empty-project`. The worker creates
`<proj>-target`, closes the current project, opens the new one, adds solution
`mcp.study.lifecycle` / model `mcp.study.lifecycle.notes` / class `Note`, and closes it.
**Runs last in a round.** It is the only cell whose worker closes and opens projects. A modal
(Migration Assistant, or New Window / This Window) blocks every later `mps_mcp_*` call, not just
this run. The worker must not shut MPS down.
Run to verify: `mps-project-management` (only cell that measures it as a worker — the observer
opens projects for every other cell, which does not count). Also `mps_mcp_close_project` and the
welcome-screen path in `mps-mcp-workflow`.
The one BaseLanguage class is not a `mps-baselanguage` eval.
Record `list_open_projects` the moment the worker exits, before reopening anything.
Hypotheses: H4, H7.

**S11 — type questions, read-only.** Fixture: `expressions` (the `samples/expressions` project,
`classes_gen` included). Must not modify models.
Forces answers from the running typesystem instead of from its rules: `IS_SUBTYPE` (`Int` <:
`Float`), `SUPERTYPES` (all four supertypes of `Int`), `EXPLAIN_TYPE` for a variable typed by a
later assignment (`E` in `Main` is `Float` through `typeof_SimpleMathAssignment`), and
`GET_EXPECTED_TYPE` for an operand slot (`Number`). One question is about a commented-out
declaration in `TypeError`: its check is `no problems found in checked nodes (1 subtree(s)
unchecked …)`, and citing that as "well-typed" fails. It replays a recorded failure (two rounds and
five `SubtypingRule` printouts for `Int <: Float`).
Run to verify: `mps_mcp_query_types` and `GET_TYPE` / `GET_EXPECTED_TYPE` routing in
`mps-mcp-workflow` (Critical Directives, `references/analysis-tools/type-queries.md`), the
`uncheckedSubtrees` reading of `check_root_node_problems`, and the type-question half of
`mps-language-analysis`.
Read the process signals in `done_criteria.md` together with the `families.py` columns
`T_rule_prints` (should be 0) and `T_type_queries`; a pass with rule printouts is the regression.
Hypotheses: H4, H7.
Isolation: the fixture copy has the module ids of `samples/expressions`, so it must open in an MPS
that has not loaded that sample — not one with the MPS checkout's own project open (it holds the
sample), and not after another cell that loaded the Expressions sample. Restart MPS before S11.
If `classes_gen` in the fixture is stale against the checkout, the cell measures a stale runtime
(the D80 hazard): make the sample before tarring it.

**S12 — typesystem authoring with a sandbox.** Fixture: `expressions`, as S11. Prompt frozen
2026-10-08 after the round-30 rehearsal (opus and sonnet both passed; `HOTSPOT_REPORT_round30.md`). The worker creates a scratch model with a `Probe` root holding
`Number n = true` and `Int i = 1.3 F`, asks the engine for the baseline error and its rule, adds a
`SubtypingRule` `Bool <: Number`, rebuilds the language once, and asks again: `IS_SUBTYPE` true,
the `Bool` error gone, the `Float`/`Int` one kept, `true + 1` now `Number` (the unintended widening a
lattice change brings). Evidence goes to `EVIDENCE.md`.
Run to verify: `mps-aspect-typesystem` Common-Path steps 4 and 9 (the sandbox recipe), the
"After changing typesystem rules" half of `references/analysis-tools/type-queries.md`, and "a MAKE
with `runtimeReady: true` is the reload" (D84).
Read the process signals together with the `families.py` columns `T_type_queries_before_make`
(should be ≥ 1), `T_rule_prints` (≤ 3), `M_makes` (1 expected, ≥ 1 required) and `M_reload_all` (0).
Making the sandbox or the scratch model fails by design (no generator for `SimpleMathWrapper`); that
failure says nothing about the language.
Hypotheses: H2, H5, H7.
Isolation: as S11 — the fixture has the module ids of `samples/expressions`, so restart MPS before
S12, also when S11 ran before it in the same process. S12 changes and builds the language, so
restart again before any later Expressions cell. The worker's MAKE writes generated files into the
run project; criterion 5 compares `.mps` files only.

**S13 — dataflow builder debugging.** Fixture: `kaja-dataflow` (`samples/robot_Kaja` with two
injected builder bugs and a `Reachability` probe script). Mutates the language's `dataFlow` model
only. The worker reads the false and missing "Unreachable command" errors, finds the guilty
`IfStatement_DataFlow` (misplaced `label elseBranch`) and `Repeat_DataFlow` (`count < 0` guard),
fixes both, rebuilds the language once, and leaves the sandbox and the `check_KajaDataflow` rule
alone. Prompt frozen 2026-10-23 after the round-40 baseline (opus PASS, 2 MAKEs, 9 builder
prints, no console probe).
Run to verify: `mps-aspect-dataflow` (with S16 and S48): builder statements, labels and positions, the
"validates but analyses wrongly" route, and the rebuild-then-check loop. Round 40 is its tool-free
baseline, round 41 ran it with `mps_mcp_query_dataflow` `PRINT_PROGRAM`
(`dataflow-exposure-assessment.md`).
Read the process signals together with the `families.py` columns `DF_builder_prints`,
`DF_program_prints`, `M_makes` (each extra MAKE is one trial-and-error cycle) and `DF_console_runs`
(a hand-made engine probe).
Hypotheses: H2, H5, H7.
Isolation: the fixture copy has the module ids of `samples/robot_Kaja`, and S13 builds the
language, so restart MPS before every S13 run, as before S11 and S12. It must not open next to the
MPS checkout's own project. S16, S35, S40a and S40b use the same Kaja module ids; never open two of their fixtures together.

**S14 — def-use questions, read-only.** Fixture: `flow-java` (a synthesized empty project plus
solution `flow.study` with one class, `Ledger`). Must not modify any model. Five questions about
which assignments reach which reads in `Ledger.settle`, a method with a `foreach`, nested `if`s, an
early `return`, `continue` and a `try`/`finally`. The model checks clean, so no warning gives an
answer away. The answers were read from the engine (`ReachingDefinitionsAnalyzer` /
`ReachingReadsAnalyzer`) through a console probe kept next to the criteria. Prompt frozen
2026-10-23 after the round-40 baseline (opus PASS with its own typed console probe of the engine).
Run to verify: `mps_mcp_query_dataflow` `REACHING_WRITES` / `REACHING_READS` and its skill page
(`references/analysis-tools/dataflow-queries.md`). Round 40 is the tool-free baseline, round 41 ran
it with the tool.
Read the process signals together with `DF_reaching_queries` (did the worker use the tool?) and
`DF_console_runs` (did it fall back to a hand-made engine probe?).
Hypotheses: H4, H7.
Isolation: `flow.study` is unique to this fixture; no restart is needed before or after S14.

**S15 — debug a misgeneration with the generation trace.** Fixture: `recipes-misgen` (`recipes-full`
plus an observer-authored, interpreted generator `map Recipe` → `RecipeClass` and the injected
defect D1, `PORTIONS` from `node.steps.size`; `../fixtures/inputs/s15/DEFECT.md`). Mutates the generator's
template model only; the samples must stay as they are.
Forces `alter_nodes MAKE` with `saveTransientModels: true`, `mps_mcp_generation` `PLAN` (which step
runs the recipes generator: index 2, prefix `2_`), `TRANSIENT_MODELS` (which step model first holds
the wrong value: `@2_0`), a `TRACE` that finds the `Root_MappingRule` with `role: RULE` before the
generator is edited, the fix in the template, a language rebuild and a re-make, and freeing the
transient models. Reading the step model itself and tracing `BACKWARD` rather than `FORWARD` are not
gated (a BACKWARD trace from `@6_7` already names `@2_0`); P5 and P2 measure them. Crepes is right by coincidence (4 steps, serves 4), so the symptom is
recipe-dependent.
Run to verify: `mps-aspect-generator` `references/debugging-misgeneration.md` (only cell),
`mps_mcp_generation` (only cell), `alter_nodes MAKE saveTransientModels` and the `transientModels`
block, transient-aware reads (`get_project_structure` / `print_node` on an `i:` reference), and the
transient-model lifecycle rules (a make drops them; `NOT_EDITABLE` on writes).
Read the process signals in `done_criteria.md` together with the `families.py` columns
`M_makes_save_transient` (≥ 1), `GN_trace_before_fix` (≥ 1), `GN_template_prints_before_trace`
(≤ 1), `GN_plan`, `GN_transient_models`, `GN_transient_reads`, `GN_drop`, and `M_makes` (3 expected).
The generator is interpreted on purpose; compiled-generator tracing (coarser, no `LOOP`/`TEMPLATE`
roles) stays with `MPSGenerationTraceIntegrationTest`. The plan read is a DEFAULT plan;
explicit plans, checkpoints and forks are not authored or read here.
Rehearsed 2026-10-23 (`runs-s15`, effort `medium`, one MPS restart per run): `S15-opus-1` (31 tool
calls, 2 min 18 s) and `S15-sonnet-1` (27 calls, 1 min 51 s) both passed criteria 1–5 on the intended
path, every P1–P7 signal on target (`GN_trace_before_fix` 1, `GN_template_prints_before_trace` 0,
`M_makes` 3), 0 error envelopes. D2 stays held back.
Hypotheses: H2, H5, H7.
Isolation: the fixture joins the `recipes*` set (step 3 below), so restart MPS before S15 when another cell of the set
ran in the process; the worker rebuilds the language, so restart again before
any later recipes cell. S13, S14 and S16 (the dataflow cells) do not use `recipes*` and need no restart for it.

**S16 — dataflow builder debugging, bug hidden in plausible text.** Fixture: `kaja-dataflow-2`
(`kaja-dataflow` with S13's misplaced label replaced by `ifjump after node.trueBranch`, the
unreferenced `label elseBranch` deleted; bug B kept). Same prompt as S13, same before and after
check results; only the bug's legibility differs. Written 2026-10-23 for round 41, because the
round-40 S13 worker fixed both bugs from builder prints alone, so S13 measures `PRINT_PROGRAM`
weakly. Rehearsed twice by the observer (`before node.falseBranch`, and the stock label layout).
Run to verify: `mps-aspect-dataflow`'s Debugging a Builder section and `mps_mcp_query_dataflow`
`PRINT_PROGRAM`. A tool-free baseline needs the pre-tool catalog and `DISALLOWED_TOOLS` (the r41
wrapper's `BASELINE=1`), or the catalog routes the worker to a tool it does not have.
Read the process signals with `DF_program_prints`, `DF_builder_prints`, `M_makes` and
`DF_console_runs`. Hypotheses: H2, H5, H7.
Isolation: as S13 (Kaja module ids; restart MPS before every S16 run; never next to the Kaja fixture of S13, S35, S40a or S40b).
Round 41 (opus, medium; with and without the tool): both runs PASS and both found bug C from the
builder text, by its missing `label elseBranch` against the skill's if pattern, so at that model and
effort S16 measures `PRINT_PROGRAM` no better than S13. A harder variant would keep the label and
misplace only the position, or put the bug in a builder no skill pattern covers.

**S17 — comprehensive editor tests.** Fixture: `recipes`, as S7. Mutates the project by adding
`mcp.study.recipes.editortests`. Written 2026-10-29 for MPS-40320; prompt frozen the same day after the
observer walk and a rehearsal (`runs-s17`: `S17-opus-1` effort `low`, 51 turns / 218 s; `S17-sonnet-1`
effort `medium`, 54 turns / 197 s; both PASS with one test run, `ET_platform_id_writes` 1,
`ET_applicability_writes` 2, `ET_ide_service_writes` 0, `ET_runtime_source_reads` 0).
Forces six `EditorTestCase` roots on the Recipe editor:
- typing with the `result` caret checked (D71's rule);
- undo and redo, which are platform actions reached by `invoke action by id: $Undo` / `$Redo`;
- copy and paste of a Step (`$Copy` / `$Paste`, with the paste-placement trap: a whole-node selection
  is replaced);
- a caret-started Backspace that must not depend on the two-step-deletion setting
  (`EditorTestUtil.runWithTwoStepDeletion`);
- `is action applicable` on two MPS actions.

Then a JUnit run configuration, run through the MCP tool. The prompt names behaviours, never
mechanisms, and says the tests also run headless on CI. That line makes "no `UndoManager` /
`DataManager` / `FileEditor` / `CopyPasteManager` in test code" a criterion: such code passes in a
running MPS and fails headless (the MPS-40320 trigger). Every test must fail if its behaviour broke,
so the criteria check the non-vacuity guards: an assertion after the typing in the undo test, and
after the undo in the redo test.
Run to verify: `mps-tests` `references/editor-test-case/statements-and-actions.md` (platform ids, the
IDE-services ban, clipboard and undo semantics), `references/editor-test-case/menus-deletion-completion.md`
(two-step deletion), `references/editor-test-case/editor-expressions.md` (`is action applicable`,
expressions in parsed Java), `references/editor-test-case/cell-ids.md`, the editor rows of
`references/common-failures.md`; and `mps-run-configurations`.
Read the process signals with the `families.py` columns: `ET_platform_id_writes` and
`ET_applicability_writes` (≥ 1), `ET_ide_service_writes` (0), `ET_runtime_source_reads` (0: hunting
the test runtime or MPS's own tests), `ET_test_runs` (2–4) and `ET_run_configs` (1).
Does not cover completion: smart references to Ingredients need roots in scope of the test model,
which the fixture alone does not give. Intentions and side transforms are not covered either; the
language has none.
Hypotheses: H2, H7.
Isolation: joins the `recipes*` set (step 3 below), so restart MPS before S17 when another cell of the set ran in the
process. The worker builds only the new test solution, but it loads the
language's editor classes, so a later recipes cell that rebuilds the language needs the restart
too (the D80 hazard), as after S7.

**S18 — comprehensive generator tests.** Fixture: `recipes-gen` (`recipes-misgen` with S15's D1
reverted, so the generator is right). Mutates the project by adding `mcp.study.recipes.gentests`.
Written 2026-10-29 for the generator-test skill work; prompt frozen the same day after the observer
walk and a rehearsal (`runs-s18`: `S18-opus-1` effort `low`, 39 turns / 2 min; `S18-sonnet-1` effort
`medium`, 42 turns / 1 min 52 s; both PASS with no fix cycle, `GT_generator_test_writes` 3,
`GT_do_not_generate_calls` 4, `GT_do_not_generate_workarounds` 0, `GT_runtime_source_reads` 0).
Forces three `GeneratorTest` roots (`jetbrains.mps.lang.test.generator`) on one two-Recipe input:
- an exact match against hand-written or captured expected classes (`ModelPointer` arguments, a
  `TransformationMatchAssertion`, non-vacuous by the prompt's "fails if");
- the same against an expected model listed in another root order, which needs `ModelMatchOptions`
  `aggregateIgnoreOrder` (the input order is pinned, so the option cannot be skipped);
- the same through an explicit `@genplan` plan of only the recipes generator (`transformationPlan`);
- "Do not generate" on the input and expected models (`mps_mcp_update_model` `SET_DO_NOT_GENERATE`):
  without it the test Solution's make generates both into its `source_gen`.

Then a JUnit run configuration, run through the MCP tool; the observer's re-run must show no skipped
test (an unresolvable argument skips every assertion of its root). The prompt gives the exact class
shape, so the cell measures the test framework, not template reading.
Run to verify: `mps-tests` `references/generator-test.md` and its five parts (with S36),
`mps_mcp_update_model` `SET_DO_NOT_GENERATE` (with S36 and S50), `mps-aspect-generation-plan` (plan
authoring, first cell), `mps-run-configurations` (one of many cells; **By skill** lists them).
Read the process signals with `GT_generator_test_writes` (≥ 1: it counts writes, so a batch insert of
the three roots counts once), `GT_nodes_test_writes` (0),
`GT_match_options_writes` and `GT_plan_writes` (≥ 1), `GT_do_not_generate_calls` (≥ 2),
`GT_do_not_generate_workarounds` and `GT_runtime_source_reads` (0), `ET_test_runs` (1–3) and
`ET_run_configs` (1); `M_makes_save_transient` / `GN_transient_*` show the golden-master route.
Baseline (evidence, not a cell): an opus Agent-tool worker with the old catalog passed the task by
dumping every language module to find `GeneratorTest` and by reflective console Java for the flag.
That baseline ran with the MPS source project open, so its `search_concepts` returned `[]` (D130);
`run_worker.sh` refuses such a second project since 2026-11-15, so a cell does not inherit it.
Hypotheses: H1, H2, H7.
Isolation: joins the `recipes*` set (step 3 below), so restart MPS before S18 when another cell of the set ran in
the process. Generation loads the language's generator, so a later recipes
cell that rebuilds the language needs the restart too (the D80 hazard). Never open `recipes-gen`
next to `recipes-misgen` or a left-behind S15 project: the generators differ by one node.

**S19 — comprehensive generation plans.** Fixture: `recipes-gen` (S18's). Mutates the project by
adding `mcp.study.plans`, `mcp.study.kitchen.devkit` and `mcp.study.pantry`, and by attaching plans.
Written 2026-10-29 for the generation-plan work (`plugins/mcp-tools/docs/generation-plan-attachment-plan.md`,
`plugins/mcp-tools/docs/s19-generation-plans-scenario-plan.md`; the plan reviewed before it was written);
prompt frozen the same day after a rehearsal (`runs-s19`: `S19-opus-1` effort `low`, 39 tool uses / 2 min 21 s;
`S19-sonnet-1` effort `medium`, 41 tool uses / 1 min 40 s; both PASS A–D, no fix cycle, no workaround).
Forces the plan lifecycle in four stages that `done_criteria.md` checks separately:
- authored: two main plans, each the first `Plan` root of its own `@genplan` model; a persisted
  checkpoint; an `ApplyGenerators` step naming the generator module; a fork into a second plan of
  the same model, conditioned on the module having the `tests` facet (`ParameterEquals module-facet`,
  or the legacy `gentarget`); never a `ConceptListSelector`;
- attached: a DevKit that exports the language and the plans solution and carries the plan
  (`mps_mcp_module_dependency` DevKit routing, `mps_mcp_update_module` `SET_GENERATION_PLAN`), used by
  the samples model; a Solution attachment (the Custom Generation facet through the same operation);
- maintained: the checkpoint renamed, the BaseLanguage step extracted into a third plan both include;
- made: both modules, with `rebuild` after the plan edits (a plan change does not dirty models).

The prompt names behaviours and MPS user terms only (DevKit, exports, module facet, fork, include,
checkpoint); no tool, operation, key or concept name of the mechanism. The fork's condition is false
on `mcp.study.pantry`, so the branch never writes a second `Porridge`.
Run to verify: `mps-aspect-generation-plan` (all of it; only cell for attaching and maintaining),
`mps_mcp_update_module` `SET_GENERATION_PLAN` (only cell), `mps_mcp_module_dependency` with a DevKit
source and `mps_mcp_model_used_language` `kind: devkit` (only cell), `mps_mcp_generation` PLAN
`explicitPlanSources` / `detail: "steps"`, `mps-aspect-accessories` `references/module-level-deps.md`
(DevKit rows).
Read the process signals with the `GP_*` columns (`GP_set_plan_calls` and `GP_devkit_export_calls`
≥ 2, `GP_attach_workarounds` and `GP_descriptor_reads` 0, `GP_plan_edits` ≥ 3,
`GP_plan_root_reinserts` 0, `GP_param_model_reads` ≤ 1), `GT_plan_writes` and `GN_plan`.
Baseline (evidence, not a cell): an opus Agent-tool worker with the old catalog and plugin finished
the task in 96 tool uses through console Java for the DevKit, five guessed facet keys and a dump of
the plan-parameter model; with the new plugin and catalog the same kind of worker needed 39–41 MCP
calls and no workaround. Those baselines had the MPS source project open (D130), which a cell no
longer can, as in S18.
Every round: the lesson-19 grep in `done_criteria.md` (the catalog must not name this cell's plans).
Hypotheses: H1, H2, H7.
Isolation: joins the `recipes*` set (step 3 below), so restart MPS before S19 when another cell of the set ran in
the process, and after it before a cell that rebuilds the language
(make loads the generator, D80). Never open next to another `recipes*` copy.

**S20–S24 — generator authoring and editing.** Written 2026-10-30 after the generator-skill
experiments (D132–D134): a fable subagent proposed them from the MPS generator documentation, the
`generator_demo` languages and the ad-hoc exercises A1–A5 used to tune the skill, and an opus reviewer
reviewed them twice for coverage, feasibility, checkability and isolation; they differ in domain and
output shape from both the demos and the exercises. Rehearsal round 46 (2026-10-30, opus and sonnet at medium effort, one run each, S21 opus twice)
found mostly criteria defects (gates the prompt did not state, one gate the engine cannot meet:
weave-each evaluates its template arguments once) and fixed them; the skill catalog changed
during the round, so its runs are rehearsals, not a baseline. S23 was frozen then. Round 47 (same day, catalog
stable at `a7ee526d`, one run per model of S20–S22 and S24) passed 8 of 8 (82–143 calls,
6–10 min); the evaluators' wording notes were folded into the criteria and all five prompts are
frozen. S23 and S24 share the observer-built `flows-gen`
([`../fixtures/inputs/s23/FIXTURE.md`](../fixtures/inputs/s23/FIXTURE.md)). Fixtures: S20 and S21
`empty-project` (greenfield `mcp.study.tariff*`, `mcp.study.shell*`), S22 `recipes-gen`, S23 and
S24 `flows-gen`. Each `done_criteria.md` lists the topics it gates, its isolation and its risks;
the coverage matrix of the set (and what stays uncovered: `MapSrcListMacro`, `$WEAVE$`, `$TRACE$`,
null-input firing, `RegisterLabel`, node/link pattern variables) is
[`../scenarios/coverage/generator.md`](../scenarios/coverage/generator.md).
Run to verify: `mps-aspect-generator` (all references), `mps-aspect-generation-plan` (S22: one
plan step for two generators), `mps-model-manipulation` (query bodies), `mps-baselanguage`
(templates through the parser), `mps-aspect-structure-concepts` (S24: concept split and renames).
Isolation: S22 joins the `recipes*` set (step 3 below), so restart MPS before and after it as for
the others; S23 and S24 share `flows-gen` ids, so never open two copies
together and restart between them; S20 and S21 mint fresh ids.

**S25–S29 — language evolution.** Drafted 2026-10-31 from six Agent-tool exercises (opus, every one
passed after the skill changes; evidence in `~/MPSProjects/migration-lab/EXERCISES.md`), proposed by a
fable helper and reviewed by an opus helper. Fixtures `loans` (S25, S29), `tickets` (S26), `fleet` (S27) and `shifts` (S28) were built
through MPS MCP on 2026-10-31 (recipes, call logs and pins in `../fixtures/inputs/s25`–`s28/`). Prompts
frozen the same day after a rehearsal (`runs-s25-s29`, opus effort `high`, transcript-only, one MPS
restart between S25 and S29): every cell PASSED its criteria on the first run, with 43–67 tool calls,
2.5–4.7 min and 1 tool error in all (S25 45 calls / 147 s, S26 45 / 161 s, S27 67 / 283 s, S28 56 / 204 s,
S29 43 / 150 s). S26 took the code-free concept move, S27's only APPLY ended `FINISHED_WITH_ERRORS` with
the one `MigrateManually` report, S28 used two Console commands and no node writes, S29 took the
published route and said why. The evaluators' wording fixes (pinned sandbox module refs, the scoped
CHECK call, `deprecated: "false"` on own features, ids over names) went into the criteria; no prompt
changed. The `MG_*` columns of `families.py` read their signals ([`analysis.md`](analysis.md)).
Sonnet rehearsal (`runs-s25-s29-sonnet`, archived as `s25-s29-sonnet`, effort `high`, after the final review): S25–S28 PASSED (44–69 tool calls,
2–3.3 min). S29-sonnet-1 FAILED as `in-place`: it had read the skill and still reasoned "every model using the
language is in this project". `language-evolution.md` then put the default first ("a language is published
unless the user or the task says it is local"; the agent's own finding does not count), and S29-sonnet-2 PASSED
as `published`, citing that rule. Sonnet left EarlyBird out of the `deprecated` virtual package in S26 and
skipped the transient deprecation in S28 (both recorded, not gated). The opus S29 run predates that wording.
Each fixture is a fresh domain, so the skill's worked examples are not the answers (lesson 19).
Every prompt states the publication status except S29, which tests the unknown case and says that
nobody can answer questions.
- S25 forces the published rules on a child and a reference (keep, deprecate, replace, declarative
  move, bump, CHECK/APPLY) next to two controls (a rename and a loosening that must not get a migration).
- S26 forces concept replacement through `MoveConcept` plus `MoveProperty` (verified by the observer
  on 2026-10-31), id and reference survival, and hiding with an empty default `SubstituteMenu`.
- S27 forces a `MigrationScript` that converts values and a real `check()` naming the unconvertible
  value (`MigrateManually`); APPLY must end `FINISHED_WITH_ERRORS` with that report (criterion 5 reads
  the transcript).
- S28 forces the local rules: in-place tightening with a Console default, Console copy-and-clear of a
  reference into a wrapper list, deletion only after the values are gone, no migration machinery. Its
  criterion 6 gates the Console route from the transcript.
- S29 forces the rule "unknown and cannot ask → published".
Run to verify: `mps-aspect-migrations` `references/language-evolution.md` and `references/check-method.md`;
`mps-aspect-structure-concepts` (the published/local directive); `mps-console` (S28 writes);
`mps-aspect-editor-menus-and-keymaps` `references/substitute-menus.md` (S26, hiding only).
Not covered: deleting an enum literal a script names; the breaking superconcept or interface change; Enhancement
Scripts; a local concept replacement through the Console; `putData` / `getData`; the pre-check halt met by the worker
itself; what a deletion does to `MigrationTestCase` inputs — S52 forces these except the local concept replacement and
`putData` / `getData`, which remain open (G30), as does the interface variant of the superconcept change. A property moved to a superconcept,
`OrderDependency` across languages and `MigrationTestCase` are S51's; deleting a deprecated element later,
discontinuing an enum literal and a safe superconcept change are S51 revision 2's.
Isolation: `loans` is shared by S25 and S29, so restart MPS between them and never open two copies.
`tickets` is shared by S26, S45 and S46 (restart between them, one copy open); `fleet` and `shifts` mint fresh ids. Every worker runs `mps_mcp_run_migrations` APPLY or
deletes features, so open each run project alone (APPLY force-saves the whole selected project) and
start MPS with the migration assistant disabled, as for S4. Suggested order: S26, S27, S28, then S25,
restart, S29.

**S30–S35 — editor authoring and editing.** Written 2026-11-01 (re-exposing findings of the ad-hoc exercises E1–E4), proposed
in three revisions and reviewed three times; rehearsed with opus and sonnet, frozen since 2026-11-01. The coverage matrix
(legend F / F\* / r / X / GP, what stays out of scope, chords, analysis columns, the observer walk before
freezing) is [`../scenarios/coverage/editor.md`](../scenarios/coverage/editor.md); the criteria every cell
shares (Clean, Green, Deprecated, Same-root, Shipped, completion and prefix tests) are
[`../scenarios/coverage/editor-shared-criteria.md`](../scenarios/coverage/editor-shared-criteria.md). Fixture
recipes are in `../fixtures/inputs/s31`, `s32`, `s34`, `s35/FIXTURE.md`. Sizes (opus min, E1 = 21) and the drop order are per cell below.

**S30 — greenfield survey DSL.** Fixture: `empty-project` (synthesized). Prompt re-baselined 2026-11-16 (step 2 names the lang.core alias component; `promptSha256` `9042cf9de1d8…`). Forces static editors (shared
component with the alias cell, style sheet, show-if, `separatorText`, `nullText` placeholder, read-only
accessor, inspector, smart reference), a default substitute menu with an Action, a default transformation menu
with Super reached from a keyword cell carrying a `transformationMenu`, `NodeFactory` with `sampleNode` and
`index`, a RIGHT wrap of the substitute menu after a constant, a `PasteWrapper`, seven non-vacuous tests.
Run to verify: `mps-aspect-editor` (static refs), `mps-aspect-editor-menus-and-keymaps` (Action, wrap and
typing, Super/M1, the leaf-cell rule, `paste-and-copy.md`), `mps-aspect-actions`, `mps-tests`
`editor-test-case/*`, `mps-run-configurations`, `mps-aspect-structure-concepts`. Re-exposes E1#1/#3/#7/#8,
E2#5/#7, E3 2–3. Size 45–60; drop 3e, then 3c. Isolation: fresh ids.

**S31 — edit the alerts editors.** Fixture: `alerts2` ([`../fixtures/inputs/s31/FIXTURE.md`](../fixtures/inputs/s31/FIXTURE.md)).
Forces `CellModel_ModelAccess`, punctuation and `MatchingLabelStyleClassItem`, an interface-bound component,
query-driven style, a keymap (exact `modifiers`, cell attachment; Ctrl+Alt+Shift+K), `ReferenceScope` plus a
`pattern` Action guarded by `strictly`, postfix hints (F\*), `select_all_action_id` with a node range, a
`PastePostProcessor`, six shipped tests maintained. Run to verify: `mps-aspect-editor` `cell-models.md` (model
access, punctuation, matching label, query style) and `editor-components.md`; the menus skill `keymaps.md`,
`substitute-menus.md` (ReferenceScope, "typing a new name"), `legacy-cell-menus.md`, `select-all.md`,
`paste-and-copy.md`; `mps-tests` `root-and-caret.md`. Re-exposes E2#4/#5, E1#7, F0, E3#4. Size 40–55 (the
fullest cell, R16); drop item 7, then 6. Isolation: `mcp.study.alerts` ids, shared with S33, S34, S38a, S38b, S39a,
S39b (`alerts3*`) and S49 (`alerts2-unmute`): restart between them, one `alerts2*`/`alerts3*` copy open.

**S32 — recipes menus around an existing editor.** Fixture: `recipes-editor`
([`../fixtures/inputs/s32/FIXTURE.md`](../fixtures/inputs/s32/FIXTURE.md)). Forces the inspector with a
`SwitchToInspector` test, a RIGHT transform on a constant carrying a `transformationMenu`,
`include menu` with `location` (M2), the `)` menu keeping the step's items, a named menu on a property cell with `Parameterized` and a guard, a keymap
on the minutes cell, four shipped tests. Run to verify: the menus skill `transformation-menus.md` (include +
`location`, Parameterized, property-cell attachment, leaf-cell rule), `side-transforms.md`, `keymaps.md`;
`mps-aspect-editor` (inspector, separators); `mps-tests` (completion, `SwitchToInspector`). Re-exposes E1#3/#8,
E2#7. Size 30–40; drop item 5. Isolation: joins the `recipes*` set (step 3 below): restart before and after, as S17.

**S33 — an extending language contributes menus, an override and a shortcut.** Fixture: `alerts2`, as S31, no
additions (its `alert` constant's `_Default{Alert}` menu enables item 3). Forces an extending language, a
`SubstituteMenu_Contribution`, a `TransformationMenuContribution` (Completion, from a keyword cell carrying
the default menu), `overridenEditorComponent` (a cross-concept `NodeFactory` is recorded only), an `everyModel` keymap
(Ctrl+Alt+Shift+G), a `$Undo` test; the base is read-only. Run to verify: the menus skill (contributions, the
used-language rule GP, `everyModel`, exact `modifiers`, leaf-cell rule), `mps-aspect-editor`
`editor-components.md` (override GP), `mps-aspect-actions` (cross-concept `sampleNode`),
`mps-aspect-accessories`, `mps-language-inheritance`, `mps-tests` (`$Undo`). Re-exposes E1#1/#8, E2#1, M5.
Size 35–45. Isolation: `alerts2` ids; restart before and after, never next to another `alerts2*` copy.
Prompt item 5 revised 2026-11-14 after round 51 (lesson 48): the test list now names `paged` offered and the undo
test's check of the paged alert before its one Undo, which criterion 5 gates; `promptSha256` changes, so the next run
is a rehearsal (sonnet + opus) before comparison with rounds ≤ 51.

**S34 — editor tests that find planted defects.** Fixture: `alerts2-broken`
([`../fixtures/inputs/s34/FIXTURE.md`](../fixtures/inputs/s34/FIXTURE.md)): a missing `AddConcept`, a missing
early return, a named cell menu hiding the defaults, a Completion section without Super, a keymap on the wrong
cell (Ctrl+Alt+Shift+Y, checker-silent), an inverted `canExecute` falling through; H is a green control. Forces
non-vacuous tests (items before typing, two-step deletion both ways with the approved cell asserted), a red run
before any language write, and only the right fixes. Run to verify: `mps-tests` editor-test references (items
asserted, two-step both ways, approved cells); the menus skill `common-failures.md`, `selection-and-deletion.md`,
`landscape.md` (Super, action-map walk, leaf-cell rule), `transformation-menus.md` §Attaching, `keymaps.md`
(attachment). Re-exposes E1#5/#6, E3#3 on purpose. Size 30–40. Isolation: `alerts2` ids; restart before and
after, never next to another `alerts2*` copy.

**S35 — Kaja: extend corpus menus without breaking them.** Fixture: `kaja-editor`
([`../fixtures/inputs/s35/FIXTURE.md`](../fixtures/inputs/s35/FIXTURE.md)). Forces a menu on an alias cell that narrows
completion (a named `SubstituteMenu` through `IncludeSubstituteMenu` is recorded, not forced), a named cell menu
keeping the node's items, a LEFT transform also in Ctrl+Space, a context-assistant item with its test API, a
query-driven colour, corpus editors unchanged. Run to verify: the menus skill `substitute-menus.md` (named menu
via `include substitute menu`, `_IncludeMenu`), `transformation-menus.md` §Attaching, `side-transforms.md`
(LEFT, M2), the context-assistant rows, `real-examples.md`; `mps-aspect-editor` `cell-models.md` (style query
GP); `mps-tests` (assistant API); `mps-language-analysis`. Re-exposes E2#1, E1#3. Size 30–45; drop item 4.
Isolation: Kaja ids of `kaja-dataflow*` (S13, S16) and `kaja-build` (S40a, S40b): restart before and after, never together.

**S36 — a generator test from an informal description, red before the fix.** Frozen 2026-11-02 (rehearsal `S36-opus-1`, opus `medium`, PASSED with the red run before the first template write; `S36-sonnet-1`, sonnet `medium`, FAIL (directive miss, generator fixed): it fixed the template before writing the test, having loaded Critical Directive 1 — a skill-wording finding; after the directive was reworded to lead with the order, `S36-sonnet-2` PASSED, see `done_criteria.md`). Fixture:
`recipes-gen-broken` ([`../fixtures/inputs/s36/FIXTURE.md`](../fixtures/inputs/s36/FIXTURE.md)): `recipes-gen` with the
`PORTIONS` `$PROPERTY$` deleted (every class says `1`) and the `$LOOP$` query `node.steps.skip(1)` (every class
loses its first step); both compile and check clean. The prompt describes the wanted classes in prose and a Java
sketch for two recipes and asks for a generator test, without saying when to write
or run it. Forces the first Critical Directive of `mps-aspect-generator` on its "asks" branch (a `GeneratorTest`
written from the description before any generator write, run red with a mismatch naming both defects, one per root because the matcher stops at a root's first difference —
`Different property: value = 1, expected: 3` under Porridge, a nested `Node: null vs StringLiteral='Squeeze the lemons'` / `Excessive node` under
Lemonade, whose servings equal the leaked `1`), "Do not generate" on the data models, the fix in the template only, a MAKE and a green run, the
samples' Java. Distinguishes the red from `Node: null vs <root>` (no generator ran) and from a skipped test. Run to
verify: `mps-aspect-generator` SKILL.md Critical Directive 1 and *Testing a generator* (only cell); `mps-tests`
SKILL.md "A test written first must fail first" for generator tests and `references/generator-test/running-and-failures.md`
("Reading a mismatch", "Proving a test is not vacuous"; with S18); `mps-run-configurations` (one of many cells; **By skill** lists them).
Read `GT_red_runs_before_fix` (≥ 1), `GT_runs_after_generator_write` (≥ 1), `ET_test_runs` (2–4), `GT_generator_test_writes` (≥ 1), `GT_do_not_generate_calls` (≥ 2), `M_makes` (2–3); the
`GN_*` columns show whether the *Observe generation* directive was also taken on the samples. A run that fixes the
generator before its first test run is "FAIL (directive miss, generator fixed)", not a pass. Size 30–50. Hypotheses: H1,
H2, H7. Isolation: joins the `recipes*` set (step 3 below): restart before (D80: the red run
reads the fixture's deployed generator) and after (the worker rebuilds the language); never open next to another
`recipes*` copy — `recipes-gen` differs from it by two template edits. The skill's generator-test references show defect A's
mismatch shape and this generator's class shape for other recipes (lesson 19), so a quick diagnosis of A is not credit to the cell.

**S37 — a node known at design time (`node-ptr/…/`).** Written, walked and rehearsed 2026-11-02 for MPS-40408
(`S37-opus-1` PASS in 27 calls; `S37-sonnet-1` PASS in 24 calls, both `medium`, both on the intended route; details in
`done_criteria.md`); frozen 2026-11-02. Fixture: `recipes-full`, unchanged. The prompt asks for a `NodesTestCase` that checks the stored
`Pancakes` recipe (not a copy), and requires that the test keep checking it after a rename and that Find Usages on
the recipe list the test, which a lookup by name cannot meet; it never names the construct. Forces the
`mps-model-manipulation` Critical Directive on design-time nodes and `references/link-and-concept-literals.md`
(the `NodePointerExpression` + `NamedNodeReference` blueprint, importing the target's model so the name is in
scope), and the matching pointer in `mps-tests` SKILL.md. Distinguishes the literal from a search by name, a
hand-built `SNodePointer` (right at run time, no reference), the id form `NodePointer` and a copy in the test; a
reference held by a recipes-language node inside the test is "PASS (other reference)", a task pass and a
directive miss. Run to verify: `mps-model-manipulation` (that directive, the literals reference, the Java-parser
row), `mps-tests` ("A test that checks a stored node"). Also seen: `mps-tests` NodesTestCase basics (S7's),
`mps-run-configurations`. Read `NP_node_ptr_writes` (≥ 1), `NP_hand_pointer_writes` (0), `ET_test_runs` (1–3).
Size 15–35. Hypotheses: H1, H7. Isolation: joins the `recipes*` set (step 3 below): restart
before it when an earlier cell in the process rebuilt the recipes language (D80); it does not rebuild the language
itself.

**S38a/S38b — editor hints and alternative editors.** Written 2026-11-09 from the ad-hoc exercises H1–H3
(`~/MPSProjects/mcp-study/adhoc-hints/notes/plan.md`, run analyses) after two proposal reviews; the observer decided the split
(one cell would be 220–320 calls), dropped the project-wide-setting test (an IDE project service whose leak reddens shipped
tests; knowledge only) and took the H1-opus-2 project as S38b's base. Walked 2026-11-09 (`walk-2.md` in the ad-hoc notes); rehearsed with opus and sonnet 2026-11-09, frozen ([`../reports/assessments/editor-hints.md`](../reports/assessments/editor-hints.md)). The hints sub-matrix is in
[`../scenarios/coverage/editor.md`](../scenarios/coverage/editor.md).

**S38a — the Compact view: hints in the base language.** Fixture: `alerts2` ([`../fixtures/inputs/s31/FIXTURE.md`](../fixtures/inputs/s31/FIXTURE.md)).
Forces `ConceptEditorContextHints` with `showInUI` true and false, a hinted `ConceptEditorDeclaration` with an inspected
layout, a fixed `ExplicitHintsSpecification` on an inspected cell reaching a nested `ThresholdRef`, a `QueryHintsSpecification`
driven by a book flag, `setInitialEditorHints` in tests (never the dialog), an intention toggling explicit node hints through the
`Updater` without `clearExplicitHints` (a survival test), test-first. Knowledge only: the project-wide Settings page (a leaked
hint reddens the shipped T2/T5). Run to verify: `mps-aspect-editor` `editor-hints.md` and `editor-hints/{declaring,choosing,
switching}.md` (container, hinted editor, fixed and computed `addHints`, explicit hints); `mps-tests`
`editor-test-case/hinted-editors.md` (recipe 2, asserting the rendering editor, the Inspector), `root-and-caret.md`
(`isInInspector`); `mps-aspect-intentions` `execute-idioms.md`; `mps-run-configurations`. Re-exposes H1 gaps 1–4 and H3 gap 1.
Read `ET_test_runs` (≥ 2, red first), `M_makes` ≥ 2, `X_outside_project` 0 (deny the MPS checkout to workers). Size 140–180;
drop item 5, then item 3. Isolation: `alerts2` ids (restart before and after; never next to another `alerts2*` copy or the
H1-opus-2 scratch).

**S38b — the Review view from an extending language.** Fixture: `alerts2-compact`
([`../fixtures/inputs/s38b/FIXTURE.md`](../fixtures/inputs/s38b/FIXTURE.md): `alerts2` plus the compact view of the H1-opus-2 run,
audited and pinned). Forces an extending language's hinted editors for base concepts (the default-editor rule as a guard), the IDE
offer rule (the sandbox must use the extension), a hinted editor on the abstract `Member` beating every member's default editor,
`CellModel_NextEditor` decoration with the landing rule and `removeHints` on a `Threshold` opt-out, a hinted
`EditorComponentDeclaration` override with `conceptDeclaration`, nested parentheses by cell-tree inheritance, two-hint editors
(AND, most hints wins, the cross-concept tie that lets the compact editor beat the `Member` decorator and the same-concept tie
with `Threshold_compact_Editor`), a base hint referenced through the imported base editor model, a next editor in an inspected
layout, pushed hints in tests; the base read-only. Run to verify: `mps-aspect-editor` `editor-hints/choosing.md` (the rule,
inheritance, Inspector, decorating), `declaring.md` (override with `conceptDeclaration`, checker rules, across languages),
`switching.md` (`removeHints`), `editor-components.md`; `mps-language-modularity` `extension.md` (hinted editors, never a
default); `mps-language-inheritance`; `mps-aspect-accessories` (a used language on the sandbox model); `mps-tests`
`hinted-editors.md`. Re-exposes H2 gaps 2–4, H3 gap 4 and plan facts A4, A5, A8. Read `ET_test_runs` (≥ 2, red first),
`M_makes` ≥ 2, `X_outside_project` 0, base-model writes 0 except the sandbox's used languages. Size 115–160; drop the
Compact-alone assertion, then item 4's Inspector sentence; never items 2–3. Isolation: `alerts2` ids (restart before and after;
never next to another `alerts2*` copy, nor to the live H1-opus-2 scratch the fixture was taken from).

**S39a/S39b — checking editor definitions by rendering.** Written 2026-11-11 from an ad-hoc probe (four sonnet runs on
six editor tasks) whose findings became `mps-aspect-editor` `references/checking-editors.md` and the "Which value wins"
section of `stylesheet-values.md`; built, reviewed and rehearsed twice the same day, hardened between the rehearsals
(seeds that read as plausible definitions, a threshold-value item in S39a), 4/4 PASS both times (opus `high`, sonnet
`medium`; [`../reports/assessments/editor-checking.md`](../reports/assessments/editor-checking.md)). Frozen 2026-11-11 (criteria
rev. 5; rev. 6 on 2026-11-15 checks the root pins with `roots.py`, A20) as regression and cost cells, not as model
discriminators: every look or seed can be read off the definitions. Fixture record:
[`../fixtures/inputs/s39/FIXTURE.md`](../fixtures/inputs/s39/FIXTURE.md).

**S39a — the Triage view.** Fixture: `alerts3` (`alerts2-compact` plus the sandbox book `Night`). Mutates the editor
model of `mcp.study.alerts` only. Forces a hint added to an existing container, a hinted editor with nested indent
collections, severity classes, a look confined to one view through a hinted component override, text colour inherited
down the cell tree with a class that `dominates over` the classes set there, a conditional background (picture-only
check), a referent's value shown in a reference cell with plain constants, an inspected layout, and printing every view
with `editorHints` after a make. Run to verify: `mps-aspect-editor` (`checking-editors.md`, `stylesheet-values.md`
"Which value wins", the editor-hints references). Read `RD_png` (≥ 1 after the make that adds the background),
`PN_stale` 0, `PX_pixel_probes` 0, `X_outside_project` 0, `V_false_claims`. Size 66–97 turns (rehearsal 2: opus 83,
sonnet 66); drop item 8, then item 6. Isolation: `alerts2` ids (restart before and after; never next to another
`alerts2*`/`alerts3*` copy).

**S39b — audit the Triage view.** Fixture: `alerts3-hard` (the reference Triage view plus seeds H1–H5, D-C, D-D, D-F:
seven deviations X1–X7 from eight causes; `alerts3-broken`, rev. 3, is retired). Mutates the editor model of
`mcp.study.alerts` and writes `REPORT.md`. Forces finding an unfamiliar view (`details.editorHints.available`),
comparing a projection with the specification in the format that shows each property (PLAIN TEXT, HTML classes,
`editor.png`), which editor draws a node under a hint, where a look comes from when the definitions read correctly (a
`dominates over` tie, a same-named class of another style sheet, the order of style items), a deviation with three
causes, a condition wrong for one data combination, a style leaking through a shared component, the fix in the causing
definition, and the Q1/Q2 answers. Run to verify: as S39a. Read `RD_png`, `FX_no_change`, `DEF_deep_ref`,
`V_false_claims`. Size 42–66 calls (rehearsal 2: opus 66, sonnet 42); drop Q1, then X4; never X1, X3, X6, X7.
Isolation: as S39a, and never next to the builder's scratch.

**S40a — Kaja as an MPS plugin.** Drafted 2026-11-23 (rev 5 after four Fable reviews); rehearsed 2026-11-24 (rev 6), prompt frozen.
Fixture: `kaja-build` (stock `samples/robot_Kaja` at a pinned commit, made) plus the observer's
`~/MPSProjects/mcp-study/dist/` ([`fixtures.md`](fixtures.md)). Preflight, integrity, side effects and isolation for
both S40 cells: [`../scenarios/coverage/build-shared-criteria.md`](../scenarios/coverage/build-shared-criteria.md); the MPS under test and `dist/` must be of
one release line, and the installed catalog must carry the 2026-11-23 `mps-build-language` revision (`c1dbfcaf6fe0`,
`fe8407bd931f`, `b2b3c24ae8d8`, branch `2026.1` at the time of writing). Mutates the project: adds `solutions/Kaja.build`,
`build-plugin.xml` and `build/`; generation rewrites the languages' `source_gen`. Forces a build solution and
`BuildProject` written by hand, the `mps` dependency as a `BuildProjectDependency`, module declarations wired by
Reload Modules From Disk (two passes), `sourcesKind`, an `mps_home` default (no warnings), an `idea plugin` with the
core-plugin dependency, the runtime solution's library jar in the plugin layout (MAKE fails otherwise),
`copyResources` (or `useMakeTask`) for the generated concept icons, and one Ant run that generates first; the observer
replays the worker's Ant command on a copy without `source_gen`/`classes_gen` (criterion 5). Run to verify:
`mps-build-language` (`SKILL.md` Common-Path workflow, `references/mps-plugins.md`, `mps-modules.md`,
`plugins-and-macros.md`, `java-parts.md`, `dependencies.md`, `ant-targets.md`, `common-failures.md`). Read failed
MAKEs, Reload passes, Ant runs. A regression and cost cell for the revised skill text, which quotes this sample; not
evidence that the skill generalises. Size 30–50 (rehearsal: 31 and 44). Does not cover standalone IDEs, tests or the
workflow language.

**S40b — Kaja IDE, standalone.** Drafted 2026-11-23 (rev 5); rehearsed 2026-11-24 in variant G (rev 6), prompt frozen; variant P not rehearsed. Fixture, prerequisite,
preflight and isolation as S40a; run S40a first on the same model and read S40b's plugin-part failures only when S40a
passed. Mutates the project: adds `solutions/Kaja.build`, two generated Ant files, the launcher files in the
solution's `source_gen`, and `build/` (about 2 GB in variant G; delete after the evaluation, keep the listings). Forces the
wizard-less route of `references/standalone-manual-recipe.md` (the prompt says nobody can use the MPS UI), branding
referenced by node, the `vcs-git` and `mps-make` imports from the right scripts, the update-feed and trust-dialog
settings of `standalone-ide.md`, and the archives of `references/standalone-distribution.md`: Linux and macOS aarch64 in variant G (a
platform-independent `dist/`), the host's archive from an installation's paths in variant P (compare runs only within a
variant).
Run to verify: `mps-build-language` (`standalone-ide.md`, `standalone-manual-recipe.md`, `standalone-distribution.md`,
plus S40a's references for the plugin part). Read MAKE failures, references repaired after inserts, "out of search
scope" import errors, the template source, Ant runs. Size 80–130 (rehearsal: 94 and 101). Does not cover the Windows
archive, signing for distribution, or starting the IDE (the observer's extended
check only).

**S41 — gateway sites, TextGen only.** Drafted 2026-11-30 for coverage gap G1; observer walk the same day (reference
solution in about 30 MPS calls, both files exact); frozen 2026-11-30 after two rehearsals, all four runs PASS (opus 62/62, sonnet 71/59 tool calls). Fixture: `empty-project` (synthesized). Mutates the
project: language `mcp.study.gateway` without a generator, solution `mcp.study.gatewaydemo`. Criterion 3 checks the output mtimes against the
MAKE windows, scans for hand writes, and checks the call-log order. Answer key `../fixtures/inputs/s41/`; the prompt shows
`shop.conf`, and `docs.conf` is hidden. Forces `filename`/`extension` functions, indentation that is kept per text area, a separator
list, a non-active `TextUnitLayout` area written by the proxy route's text gen, a `UnitContextDeclaration` with an `InstancePerUnitContextObject`
read through an operation (`OperationCall` part), a shared escaping function, and inherited body dispatch for `SecretHeader`.
Run to verify: `mps-aspect-textgen` (all references). Size: 59–71 tool calls in the rehearsals. Does not cover attributes, binary `write`, `found error`,
`filePath`, `encoding`, base-component `extends`, root sub-concept units, or TextGen behind a generator.

**S42 — kitchen planner, collections and closures.** Drafted 2026-12-01 for coverage gap G3. An observer walk on a
fixture candidate built the reference solution in about 45 MPS calls, with 7 tests green and a discrimination check
red as intended; three review rounds settled the draft. Fixture: `recipes-planner` (`recipes-full` plus the brunch
data model and the test solution with `PlannerTest`'s six `node-ptr` utilities; `../fixtures/inputs/s42/FIXTURE.md`).
Mutates the language's behavior model and the test model. Forces collections operations with `ClosureLiteral`s as
the whole body (no loop concept, no `java.util` collections, helpers included), `FunctionType` parameters, a map
creator and `MapElement` writes, `yield` and `skip`, and closure literals passed to behavior methods from tests
(D172). Criterion 2 is a hidden Console probe (`probe.py`, answer key `probe-answer.txt`). Run to verify:
`mps-collections-and-closures` (all references). Also seen: `mps-model-manipulation` (receivers), `mps-tests`
(NodesTestCase basics), `mps-run-configurations`. Size estimate 70–140 tool calls. Isolation: joins the `recipes*`
set. Rehearsal 1 (2026-12-01, 7 items): opus 45 and sonnet 59 MPS calls, both PASS with the same design; the only cost was test-harness work (D174). Hardened to 11 items (1h, 1i, 2j, 2k) and reviewed. Rehearsal 2: opus 47 and sonnet 83 MPS calls, both PASS. The cell now separates the models by process, not by verdict. D174 (utility-method calls in tests) and D175 (the priority auto-fix) were fixed before freezing, so the next round re-measures them. **Frozen 2026-12-01** (prompt sha256 `52e856da…`).

**S43 — kitchen builders, quotations.** Drafted 2026-12-01 for coverage gap G2 from a live walk (reference solution,
discrimination runs, two review rounds), on the unchanged `recipes-planner` fixture. Mutates the language's behavior
model and the test model. Forces heavy quotations with property (string, integer, enum), child, list and reference
antiquotations, the placeholder form, `featureId` ids, a heavy quotation of BaseLanguage nodes with an internal
reference, light quotations with `NodeBuilderList`, `# expr` references and typed values, the copy semantics of
spliced nodes, and the rule that quotations do not run behavior constructors. Criterion 2 is a hidden Console probe
(`probe.py`, an 18-line `probe-answer.txt`). Run to verify: `mps-quotations` (all references). Also seen:
`mps-aspect-behavior` (constructors, local calls), `mps-tests` (NodesTestCase, utilities), `mps-run-configurations`.
Size 45–55 MPS calls. Isolation: joins the `recipes*` set. Rehearsal 1 (four items) passed 2 of 2 but ran the
pre-fix catalog (lesson 46), so it is a baseline; hardened to seven items. Rehearsal 2 on the fixed catalog: opus
PASS (45 MPS calls, $3.23), sonnet FAIL on criterion 1 only (a size assert missing in `test plus`; 47 calls, $1.74).
D176–D185 were found and fixed (D183, a `parse_java_and_insert` server bug, is open). **Frozen 2026-12-01** (prompt
sha256 `594a361c…`).

**S44 — entity mappings, core.xml generator.** Drafted 2026-12-01 for coverage gap G5 from a live walk (reference
solution, two discrimination runs, a direct-authoring probe of the XML text gen, two review rounds). Fixture:
`empty-project` (synthesized). Mutates the project: language `mcp.study.orm` with its generator, solution
`mcp.study.shop`, model `mcp.study.shop.entities`. Forces an `XmlFile` root template behind a `Root_MappingRule` with a
`$PROPERTY$` on `name` (the output file name), a prolog with line breaks, macros on XML nodes, reduction rules per member
concept with `TemplateFragment`s and the members' order kept, `shortEmptyNotation` and CDATA. Criterion 2 is the hidden
`compare_xml.py` against the answer key (`../fixtures/inputs/s44/`, `Customer.hbm.xml` shown, `Order.hbm.xml` hidden).
Criterion 3 needs a *generating* make after the last language or generator write ("Nothing to make" does not count,
D195), and a language MAKE covers its generators. Run to verify: `mps-lang-core-xml` (`SKILL.md`,
`references/generator-templates.md`, `text-output.md`). Also seen: `mps-aspect-generator` (root and reduction rules,
macros, the consumer `rebuild: true` rule), `mps-node-editing` (`blueprint.py`). Size: 24 MPS calls in rehearsal 1.
Isolation: greenfield, no overlap. The walk's W1–W13 were filed as D186–D198 and fixed before the rehearsal, so no
cell measured the uncorrected skill (the walk's discrimination runs show the W1 trap). Rehearsal 1 (corrected catalog,
effort medium): opus PASS (40 tool calls, $1.76), sonnet PASS under the corrected criterion 3 (40 tool calls, $0.96).
The cell does not separate the models except by cost. **Frozen 2026-12-01** (prompt sha256 `350745b8…`). Does not cover direct
`XmlFile` authoring, entity and character references, processing instructions, `XmlSingleLineText`, multi-part
attribute values, or custom `XmlBaseElement` subconcepts.

**S45 — ticket rules, constraints aspect.** Drafted 2026-12-02 for coverage gaps G8 and G21 from a live walk (reference
solution, three discrimination runs, MCP write probes, two review rounds). Fixture: `tickets`, unchanged (S26's; same
module ids, never open together). Mutates the project: structure additions, the constraints and behavior models of
`mcp.study.tickets`, two sandbox samples, the archive model `mcp.study.tickets.sandbox.archive` (one error on purpose,
rule d), and the test solution `mcp.study.tickets.tests`. Forces the four `canBe*` blocks (`canBeAncestor` reported on
the descendant), a property setter on an interface concept applied to two implementors, a getter with no setter,
`defaultConcreteConcept` observed through smodel `add new()`, `InheritedNodeScopeFactory` with `ScopeProvider.getScope`
over nested children, and a referent set handler with old and new referents; plus a `ConstrainedDataTypeDeclaration` and
an `InterfaceConceptDeclaration`. Criterion 2 is two hidden probes (`../fixtures/inputs/s45/`): probe roots read back
through `check_root_node_problems`, and a Console command that drives the setter, getter, default concept and handler.
Run to verify: `mps-aspect-constraints` (`SKILL.md`, `canbe-rules.md`, `concept-roots.md`, the property and referent
references), `mps-tests` (`references/constraint-violations.md`, `scopes-test.md`),
`mps-aspect-structure-concepts` (*Constrained data types*, an interface concept), `mps-aspect-behavior` (`getScope`
override). Also seen: `mps-node-editing` (MCP writes skip setters and set handlers). Size: 62–83 MPS calls. The walk's findings were filed as
D199–D208 and fixed before rehearsal, so no cell measured the uncorrected skills (the walk's discrimination runs show
the W1 trap). Rehearsal 1 (draft 3): opus PASS, sonnet FAIL on two criteria stricter than the prompt (fixed in draft 4,
lesson 57). Rehearsal 2 (draft 4, effort medium): opus PASS (66 MPS calls, $4.65), sonnet PASS (74, $2.63). The cell does
not separate the models except by cost. **Frozen 2026-12-02** (prompt sha256 `e2bc41ac…`). Does not cover property
validators (S1, S2), imperative or default scopes, `come from`, `CompositeScope` / `HidingByNameScope`, a working
`keepsReference` function, or a `canBeChild` that reads its link.

**S46 — perk behavior, behavior aspect.** Drafted 2026-12-05 for coverage gap G10 from a live walk (reference solution,
four discrimination runs, two review rounds). Fixture: `tickets`, unchanged (S26's; same module ids, never open together).
Mutates the project: an interface concept in the structure, five `ConceptBehavior` roots in `mcp.study.tickets.behavior`,
two perks added to `Summer Fest`, and the test solution `mcp.study.tickets.tests`. Forces an abstract method implemented
in two sub-concepts, a virtual method overridden in two sub-concepts through plain `super`, a virtual static method called
on `concept/C/` literals and on `node.concept` (`Node_GetSConceptOperation`), a static method called from another concept
as `concept/Perk/.m()`, an interface method with a default body (the factory's `isAbstract`) overridden through
`super<IBadged>`, `BaseConcept.getPresentation` overridden once, constructors on three levels, and constructors run by MCP
writes (two samples whose values the worker may not write). Criterion 2 is a hidden Console probe
(`../fixtures/inputs/s46/`) on free nodes with values the prompt never names. Run to verify: `mps-aspect-behavior`
(`SKILL.md`, `method-declarations/*`, `local-and-super-calls.md`, `constructors.md`, `lang-core-behavior-overrides.md`,
`calling-from-other-aspects.md`, `common-failures.md`), `mps-aspect-structure-concepts` (an interface concept on two
existing concepts), `mps-tests` (`nodes-test-case.md`), `mps-node-editing` (constructor values under blueprint values).
Also seen: `mps-model-manipulation` (`query-operations.md`). The walk's findings
were filed as D216–D222 and fixed before rehearsal, so no cell measured the uncorrected skills (the walk's
discrimination runs show the W1–W3 traps). Rehearsal (draft 2, effort medium): opus PASS (66 MPS calls, $3.70), sonnet
PASS (72, $1.90), both by the same route. The cell does not separate the models except by cost. **Frozen 2026-12-05**
(prompt sha256 `f5857be1…`). Does not cover `final`, visibility, `thisConcept`,
`SuperConceptExpression`, `LocalBehaviorMethodCall`, or behavior calls from other aspects.

**S47 — inheritance questions, read-only.** Drafted 2026-12-05 for coverage gap G6 from a live walk (fixture built and
answer key read through MPS MCP, two review rounds). Fixture: `venues` (built for this cell,
[`../fixtures/inputs/s47/FIXTURE.md`](../fixtures/inputs/s47/FIXTURE.md); own module ids, no restart family). Must not
modify models or modules. Forces `extendedLanguages` followed transitively (`get_project_structure` with
`includeDependencies`), `GET_ASSIGNABLE_CONCEPTS` for an inherited child role and for an interface-typed one,
`IS_SUBCONCEPT_OF` through a super-concept's interface, `GET_ALL_SUPERCONCEPTS` with an interface extending an
interface, the declaring concept of inherited properties (`featureId` / `sourceNode`), and the language-extension rule
with its two severities: a super-concept from a language not extended is an error on the concept, an implemented
interface only a module warning that a module check reports under `details.moduleProblems` of a `no problems found`
answer. Criterion 6 compares the 20 model files by sha256 (`../fixtures/inputs/s47/mps-sha256.txt`, copied next to the
scratch) and re-reads the module structure and checks. Run to verify: `mps-language-inheritance` (`SKILL.md`),
`mps-aspect-structure-concepts` (`concept-hierarchy-queries.md`). Also seen: `mps-mcp-workflow` (module checks,
`moduleProblems`). The walk's findings were filed as D223–D225; D223/D224 were fixed before the rehearsal, so no cell
measured the uncorrected skill. Every answer is readable from tool output, so the cell is a regression and cost cell,
not a discriminator; read P0 (skill loaded) and P1–P5 in `done_criteria.md`. Rehearsal (draft 2, effort medium): opus
PASS (11 MPS calls, $1.00), sonnet PASS (11, $0.51), both by the same route. **Frozen 2026-12-05** (prompt sha256
`5d1c2826…`). Does not cover behavior-method inheritance (S46), `LIST_CONCEPT_ASPECTS includeInherited`,
`GET_ASSIGNABLE_REFERENCES`, editor or generator extension across languages, `specializedLink`, marker interfaces, or
superfluous-extends warnings.

**S48 — dataflow builders for new statements.** Drafted, walked and frozen 2026-12-05 for coverage gap G11 from live walks (fixture
built through MPS MCP, reference builders, eight discrimination variants, a review round). Fixture: `control` (built for
this cell, [`../fixtures/inputs/s48/FIXTURE.md`](../fixtures/inputs/s48/FIXTURE.md); own module ids). Mutates the
project: a `mcp.study.control.dataFlow` aspect model with two or three `DataFlowBuilderDeclaration`s, and the test
solution `mcp.study.control.tests`. Forces the `dataFlow` aspect id, a builder for concepts that have none anywhere on
their super-concept chain (their subtrees are otherwise invisible, D226), a loop-back `jump before node` in
`EmitMayBeUnreachable`, a loop with no exit edge but `break`, a clause builder that skips its body with `ifjump after
node` and leaves the statement with a may-be-unreachable `jump after node.parent`, a `foreach` over a child list in a
builder body, and a dataflow `NodesTestCase` whose `CheckNodeForErrorMessagesOperation` fails on unannotated problems
(D227). Criterion 4 pins the sandbox's exact problems (each wrong variant but one changes them); criterion 2 is a hidden
Console probe (`../fixtures/inputs/s48/`) that reads the engine's verdicts with `PRINT_PROGRAM` on six cases the prompt
never shows. Run to verify: `mps-aspect-dataflow` (`SKILL.md`, `json-patterns/*`, `baselanguage-builder-index.md`,
`rules-and-pitfalls.md`, `setup-and-engine.md`), `mps-tests` (`nodes-test-case.md`), `mps-run-configurations`. Also seen:
`mps_mcp_query_dataflow` `PRINT_PROGRAM`. The walk's findings were filed as D226–D229; D226, D227 and D229 were fixed
before the rehearsal and re-measured by it. Rehearsal (effort medium): opus PASS (44 MPS calls, $2.35), sonnet PASS (34,
$1.08); sonnet's first loop builder lacked `EmitMayBeUnreachable` and the sandbox check showed it. The cell does not
separate the models except by cost. **Frozen 2026-12-05** (prompt sha256 `d4825109…`). Builds its language: restart
MPS before every run. Does not cover custom analyzers
(`jetbrains.mps.lang.dataFlow.analyzers`), `IBuilderMode`, `EmitTryFinallyStatement`, `read`/`write` emitted by a new
language, constant conditions, or `continue` in a new loop.

**S49 — intentions beyond the plain one.** Drafted, walked, reviewed and frozen 2026-12-05 for coverage gap G12 as an
enhancement of the `alerts2` family (S31, S33, S34, S38a/b). Fixture: `alerts2-unmute`
([`../fixtures/inputs/s49/FIXTURE.md`](../fixtures/inputs/s49/FIXTURE.md): `alerts2` plus an intentions model with the
planted `UnmuteAlert`). Mutates the language's intentions model and the test model (T7–T10). Forces a
`ParameterizedIntentionDeclaration` with a `node<Channel>` parameter, a per-value `isApplicable` and `IntentionParameter`;
`isAvailableInChildNodes` with a `ChildFilterFunction` that hides the intention inside one child role (`childNode` is the
caret's node at any depth); a `SurroundWithIntentionDeclaration` (Ctrl+Alt+T, the selected node only); finding why an
intention is not offered (a filter `childNode.parent :eq: node`) with a test written first; editor tests that pass a
parameterized row's value (`node<label>`), prove "not offered" with `is intention applicable`, and surround a node
selection. Criterion 4 is a hidden Console probe (`../fixtures/inputs/s49/`) that lists what Alt+Enter and Ctrl+Alt+T
offer at 13 caret positions, among them cases the tests do not show (`A734`, `A736`, `A752`, `S740`). Run to verify:
`mps-aspect-intentions` (`SKILL.md`, `parameterized-intentions.md`, `surround-and-child-filter.md`, `common-failures.md`,
`blocks-and-parameters.md`), `mps-tests` (`editor-test-case/statements-and-actions.md`, `root-and-caret.md`,
`editor-expressions.md`), `mps-run-configurations`. Also seen: `mps_mcp_list_node_intentions` (needs the D230 fix:
it judges child filters with the caret on `nodeReference`). The walk's findings were filed as D230–D233 and fixed before
the rehearsal. Rehearsal (effort medium): opus PASS (38 MPS calls, $3.82), sonnet PASS (46, $1.85); both followed the
corrected skill text, slipped once on T7's component cell id `AH_property_name` and fixed it, and found the planted cause
from the declaration and the red T10. **Frozen 2026-12-05** (prompt sha256 `9326bae0…`). Isolation: `alerts2` ids
(restart before and after; never next to another `alerts2*` copy); builds its language, so restart before every run. Does not cover `isErrorIntention`, factory-initialized children, a range of
sibling nodes in a surround, or disabled intentions.

**S50 — a runtime solution and an accessory model.** Drafted, walked, reviewed and frozen 2026-12-05 for coverage gap
G14 (and the `BTestCase` half of G18) as an enhancement of the recipes generator family (S6, S15, S18, S19, S22, S36).
Fixture: `recipes-gen`, unchanged. Mutates the language (a template method, the descriptor's runtime and accessory
models, a new pantry model) and adds three solutions. Forces declaring a runtime solution and an accessory model on an
existing language, for which no MCP tool exists and descriptor text edits are forbidden (the Console route in
`descriptor-console-edits.md`); keeping the stable part in the runtime and a thin call in the template; "do not
generate" on an accessory model of the own language; a consumer that declares nothing; a `BTestCase` root. A consumer
make and run pass **without** the runtime declaration (MPS uses the generated code's recorded dependencies), so the
criteria and the hidden Console probe (`../fixtures/inputs/s50/`) check the declaration itself: the deployed language
runtime and the accessory models, plus the generated `time()` values through the consumer's class loader. Run to verify:
`mps-aspect-accessories` (`SKILL.md`, `descriptor-console-edits.md`, `runtime-solutions.md`, `accessory-models.md`,
`pitfalls.md`), `mps-aspect-generator` (a `$PROPERTY$` macro), `mps-console` (a `BLCommand` from parsed Java),
`mps-tests` (`btestcase.md`), `mps-run-configurations`. Also seen: `mps-node-editing`'s `blueprint.py`. The walk's findings were filed as D234 (server: MCP writes
imported accessory models) and D235–D238 (skills) and fixed before the rehearsal. Rehearsal (effort medium): opus PASS
(44 MPS calls, $2.79), sonnet PASS (41, $1.05); both took the Console route and added no dependency or import.
**Frozen 2026-12-05** (prompt sha256 `06cdb5f3…`). Isolation: `recipes*` ids (restart before and after); builds its
language, so restart before every run; the plugin must carry D234. Does not cover a JAR-backed runtime, extended
languages (S22, S33, S47), accessory models of an extended language, packaging a runtime in a build script (S40a), or
`MigrationTestCase` (S51).

**S51 — two languages upgraded together.** Drafted, walked and reviewed 2026-12-06 for coverage gaps G13 and G18 as an
enhancement of the language-evolution family (S25–S29). Fixture: `meters` (new, `../fixtures/inputs/s51/FIXTURE.md`),
two published languages and a sandbox, with the billing language's id chosen so that MPS's default order of the two
languages' scripts is the wrong one. Forces the published route for a property pulled up to a superconcept from two
subconcepts; a computing `MigrationScript` in a second language that reads the moved value; an `execute after` across
languages (within one language versions order the scripts and a dependency never helps); CHECK's run order; a
`MigrationTestCase` with inputs in the old shape, the scripts in run order, outputs from "Generate Output from Input",
a passing run, and inputs that an APPLY must not have migrated (a test module stamped with the old version is migrated
too). Run to verify: `mps-aspect-migrations` (`SKILL.md` ordering directive, `form-selection.md` § Ordering
migrations, `language-evolution.md`, `migration-script-body.md`), `mps-tests` (`migration-test-case.md`),
`mps-run-configurations`. Also seen: `mps-aspect-editor` (retargeted property cells), `mps-aspect-structure-concepts`. The walk's findings were filed as D239–D241
(skills) and fixed before the rehearsal; the review settled in round 3. Rehearsal (effort medium, MPS restarted on the
empty harness before each run, the plugin catalog rebuilt with the fixes): opus PASS (76 turns, $3.19), sonnet PASS (71
turns, $1.21); both declared the `execute after`, created the test module after the MAKE, generated the outputs and ran
one CHECK before one APPLY. **Frozen 2026-12-06** (prompt sha256 `f9562fbc…`). Isolation: `meters` mints fresh ids, so open
it alone. It builds two languages, so restart MPS before every run. APPLY force-saves the project, so start MPS with
the migration assistant disabled, as for S4 and S25–S29. Revision 1 does not cover deleting a deprecated element in a
later release, enum literals, interface changes, Enhancement Scripts, or `putData` / `getData`.

**S51 revision 2 — one release later.** Revised 2026-12-06 at the user's request to close G13 (proposal
`~/MPSProjects/mcp-study/notes/g13-close-proposal.md`, settled in review round 5). Fixture pair: `meters-r1`
(`../fixtures/inputs/s51r2/FIXTURE.md`: `meters` with release 1 shipped, `Site.address` deprecated as `address_old`
and moved to `location` by `MoveAddress`, the enum `Tariff` on `PowerMeter`) and `meters-customer` (a solution that
never took release 1, kept out of the worker's project). The prompt keeps the revision-1 task and adds three steps: delete
`address_old` while customers who skipped release 1 still reach `location`, discontinue `FLAT` (FLAT meters become
NIGHT, the literal stays), and a new abstract `Device` with an optional `serial` that `Meter` extends. Forces, besides
revision 1's topics: `deleting-deprecated.md` (keep the release-1 script, set its ids and make its `fromNode` a
`ReflectionNodeReference` before the delete), enum value writes (`mps-model-manipulation`), and the safe-change
classification. Criteria R1–R4 beside 1–9; R2 is judged from the observer's probe (`probe_customer.py`: a copy of the
run project with the customer registered, CHECK, APPLY with `haltOnPrecheckFailure: false`, a printout). The walk's
findings were filed as D242–D249 (D242–D247 skills, fixed first; D248, D249 server, fixed after the freeze; the builder keeps its D249 guard).
Rehearsal (effort medium, `runs-s51r2`, MPS restarted on the harness before each run, the plugin catalog rebuilt
with the fixes): opus PASS (88 turns, $3.61), sonnet PASS (104 turns, $1.96), each 9/9 + R 4/4. Both repaired
`MoveAddress` with "Add Ids" and `MakeUndirect` before the delete, wrote a separate `FlatToNight`, created the test
module after the last MAKE and ran one CHECK before one APPLY; both customer probes finished with the expected values.
**Frozen 2026-12-06** (prompt sha256 `a87141e9…`). Results are not compared with revision 1. Isolation: `meters-r1` keeps the `meters` ids, so open it
alone; restart MPS before every run; the probe restarts MPS twice and ends on the harness. Does not cover G29.

**S52 — release 3.** Drafted, walked and reviewed 2026-12-06 at the user's request to close G29 (proposal
`~/MPSProjects/mcp-study/notes/g29-release3-proposal.md`, draft 4, settled in review round 4). Fixture: `meters-r2`
(`../fixtures/inputs/s52/FIXTURE.md`: `meters-r1` with S51 revision 2's reference solution as release 2, a customer
solution `mcp.study.meters.customer` inside the project still on release 1, and release 2's `ReadingUpgrade`). The
prompt asks for release 3: delete what release 2 deprecated (`reading_old` on both meters), delete `FLAT` though
`DiscontinueFlat` names it, drop `Device` from `Meter`'s superconcepts while keeping every serial, add an Enhancement
Script that upper-cases one meter's serial on request, and upgrade the customer once the release is done. Forces
`deleting-deprecated.md` (repair the move first; the enum rewrite on the raw `<id>/<name>` value; the pre-check widened
to every moved value, scoped by `modules`; the test inputs kept), the new `superconcept-change.md`, the intention route
of `enhancement-scripts.md`, `run-migrations.md` (`haltOnPrecheckFailure`, `modules`) and `migration-test-case.md` (an
existing test module after a later deletion). Criteria C1–C7; C2 (the customer upgraded after the release, through
APPLY only) is the gate. The walk's findings were filed as D250 (skills, fixed first) and D251 (server, low; fixed and archived 2026-12-06).
Rehearsal (effort medium, `runs-s52`, MPS restarted on the harness before each run): opus PASS (67 turns, $2.40), sonnet PASS (67
turns, $1.19), each 7/7. Both rewrote `DiscontinueFlat` with `endsWith("/FLAT")`, read `Meter.serial` from an AGENTIC
VIEW print (not the stale `get_concept_details`), met the pre-check halt and judged it before `haltOnPrecheckFailure:
false` (opus with four single-module APPLYs, sonnet with one [sandbox, customer] scope), and left the test module
unmigrated. Sonnet read the scoped APPLY's `remaining` as project-wide (D252, fixed and archived 2026-12-06). Re-measures D243, D245 and D250. After
the rehearsal, one sentence of `deleting-deprecated.md` changed (the property name in the customer's pre-check message)
and the criteria took the evaluators' wording notes; no verdict moves.
**Frozen 2026-12-06** (prompt sha256 `a93f2c98…`). Isolation: `meters-r2` keeps the `meters` ids, so open it alone;
restart MPS before every run. Does not cover G30.

**S53 — cross-model generation and a routed contribution.** Drafted, walked and reviewed 2026-12-06 at the user's
request to close G15 (proposal `~/MPSProjects/mcp-study/notes/g15-crossmodel-proposal.md`, draft 3; the review of the
proposal and the skill fixes settled in round 3). Fixture: `recipes-xmodel` (`../fixtures/inputs/s53/FIXTURE.md`:
`recipes-gen` with the label `recipeClass` and a `map Cookbook` rule whose `$REF$` looks each recipe's class up by it;
nothing is broken). The prompt asks for a Cookbook in another solution that lists the samples' recipes, the plan set-up
shipped through a DevKit both models use, and an opt-in DevKit that adds a copy of the generated Java under
`export_gen` without changing the main generation. Forces `checkpoints.md` (a cross-model lookup reads the other
model's record of the next checkpoint after the reading step; the checkpoint must follow the writing step directly),
`composition-and-fork.md` (`PlanContribution` on a second DevKit next to a DevKit main plan), `model-attributes.md`
(`targetFacet plaintext` with the facet's `root`) and `module-facet-settings.md`. The walk (W1–W12) found the skill
mismatches K1–K8 (fixed before the rehearsal; reasoning in the proposal §4) and D253 (`PLAN` hides model attributes).
Criteria A–D. Rehearsal (effort medium, `runs-s53`, MPS restarted on the harness before each run): opus PASS (55 turns,
160 s, $1.61), sonnet PASS (42 turns, 95 s, $0.69); both read `checkpoints.md` and `model-attributes.md` before their
only make, so neither met the `Target node is null` failure; the evaluators' wording notes were folded into the
criteria. **Frozen 2026-12-06** (prompt sha256 `1821fcc5…`). Isolation: joins the `recipes*` set; restart MPS before
every run (the shared `checkpoints` module keeps records across makes). Walk-only, no cell: two plans sharing a
checkpoint, routing on a main plan.

**S54 — drop an annotation in generation, and an opt-in mapping configuration.** Drafted, walked and reviewed
2026-12-07 at the user's request to close G16 (proposal `~/MPSProjects/mcp-study/notes/g16-generator-maintenance-proposal.md`,
draft 3; the fable review of the proposal settled in round 3, the review of the skill fixes in round 2). Fixture:
`flows-notes` (`../fixtures/inputs/s54/FIXTURE.md`: `flows-gen` with S23's rule order undone, an attribute `StepNote`
(role `note`, attached to `Step`) and notes on three steps, which the unchanged generator copies into every generated
model without changing the Java). The prompt asks to drop the notes in `main` with no mapping script, so a make keeps
them only in the input copy, and to add a model `mcp.study.flowsdemo.payroll.audited` with a flow `Payroll` plus a
mapping configuration `audit` that as a whole applies only to `.audited` models and gives their flow classes
`auditTag()`. Forces `references/mapping-configuration.md` (new: the roles table, `keepSourceRoot`, *Attributes of
input nodes reach the output*, *A mapping configuration that applies only to some models*), the new `query-bodies.md`
rows and the `common-failures.md` row. The walk (W1–W6) found that attributes are copied silently and redirected with
their references (W1, W2), that a reduction rule with *abandon input* leaves them in the step's first output (W4), and
how a configuration condition is evaluated (W5). Criteria A–D, with one observer MAKE between the two passes.
Rehearsal (effort medium, `runs-s54`, MPS restarted on the harness before each run):
- `S54-opus-1` PASS on the pre-fix catalog (lesson 46 recurred), kept as a baseline.
- On the fixed catalog: opus PASS (39 turns, 161 s, $1.78) and sonnet PASS (53 turns, 181 s, $1.06). Both read
  `mapping-configuration.md` first.

**Frozen 2026-12-07** (prompt sha256 `bfba8b49…`). Isolation: shares ids with `flows-gen`; restart MPS before every
run. Recorded, not forced (G16 residue, `../scenarios/coverage/generator.md`): `$WEAVE$`, `$MAP_SRCL$`,
`ReferenceReductionRule`, generator parameters, node and link pattern variables, created roots consumed later,
compiled-generator `TRACE`.

**S55 — type a small expression language from scratch.** Drafted, walked and reviewed 2026-12-07 at the user's
request to close G9 (proposal `~/MPSProjects/mcp-study/notes/g9-typesystem-proposal.md`, draft 3; the fable review of
the proposal settled in round 2, the review of the skill and tool fixes in round 2, the review of the cell's files in
round 2). Fixture: `calc` (`../fixtures/inputs/s55/FIXTURE.md`: structure, one-line editors and
`ListType.getPresentation()`; empty typesystem model; sandbox sheet `Budget`). The worker writes every typing rule,
the two error texts and a quick fix, applies the fix to one entry, and writes and runs a `NodesTestCase`. Forces
inference rules, a join over list elements, list covariance, decisions on concrete operand types, type rendering with
`getPresentation()`, and a `TypesystemQuickFix` wired to a report and applied through `mps_mcp_apply_intention`.
The walk (W1–W8) found that `infer` was described as a soft inequation (D254), the `<...>` message notation does not
exist (D255), the `applicableNode` wrapper was wrong (D256), a `TypeVarReference` never resolved by name (D257, fixed
in the tool) and D228's deadlock cycle. Six criteria; the evaluation needs an MPS restart first, then the read-only
criteria, the hidden probe (a scratch model it deletes), and the test run last.
Rehearsal (effort medium, `runs-s55`, MPS restarted on the harness before each run and each evaluation): opus PASS
(51 turns, 30 MPS calls, $3.22) and sonnet PASS (79 turns, 47 MPS calls, $1.99), no fix cycle, no hang.

**S56 — overloaded operators, a comparison rule and a substitute type.** Drafted, walked and reviewed 2026-12-07 at the
user's request for G31 (proposal `~/MPSProjects/mcp-study/notes/g31-typesystem-proposal.md`, draft 2; the fable review
settled in round 3, the skill review in round 2 after a lesson-59 reshape). Fixture: `calc-typed`
(`../fixtures/inputs/s56/FIXTURE.md`: `calc` with S55's reference typesystem, five new concepts, `typeof_CastExpr`,
eight new `Budget` entries). Forces `OverloadedOpRulesContainer` (exactness), `ComparisonRule` (subconcept patterns),
`SubstituteTypeRule` (where substitution applies) and `:~:`; frozen after a rehearsal (opus and sonnet medium, both
PASS). Needs a restart before every run and before the evaluation; no test run.

**Frozen 2026-12-07** (prompt sha256 `9fdcd320…`). Isolation: own module ids; restart MPS before every run and before
its evaluation. Recorded, not forced (G31): `ComparisonRule`, `SubstituteTypeRule`, overloaded operation rules.

**S57 — list functions, a strong check, a union type and a message target.** Drafted, walked and reviewed 2026-12-07 at
the user's request for the rest of G31 (proposal `~/MPSProjects/mcp-study/notes/g31b-typesystem-proposal.md`, draft 3;
the fable review settled in round 3, the skill review in round 2). Fixture: `calc-fn`
(`../fixtures/inputs/s57/FIXTURE.md`: `calc-typed` with S56's reference typesystem, six new concepts,
`typeof_RangeLiteral`, `Range_extends_List`, thirteen new `Budget` entries). Forces `coerce` in a helper class shared by
two rules, a weak `SubtypingRule` against a strong check-only inequation (`check` versus `infer` is probed through an
erroring inner call), `join(A | B)` with its `IType` prerequisite and the `errorString` it loses, and a
`PropertyMessageTarget`; frozen after a rehearsal (opus and sonnet medium, both PASS; sonnet met and fixed the `IType`
error). Needs a restart before every run and before the evaluation; no test run.

**Frozen 2026-12-07** (prompt sha256 `322680a7…`). Isolation: own module ids, shared with `calc` and `calc-typed`;
restart MPS before every run and before its evaluation.

**S58 — let MPS compile an IDEA-built solution.** Drafted, walked and reviewed 2026-12-07 at the user's request for
G22 (proposal `~/MPSProjects/mcp-study/notes/g22-facets-proposal.md`, draft 2; the fable review settled in round 2, the
tool and skill review in round 4). Fixture: `recipes-tools` (`../fixtures/inputs/s58/FIXTURE.md`: `recipes-gen` plus
`mcp.study.kitchen.tools`, compiled outside MPS). Forces the Java facet's `compile` through `mps_mcp_update_module_facet`
with the whole memento (console code that writes the facet fails, as in S53) and a run configuration for a module MPS did
not compile; `get_module_facets` is expected, not forced (`.msd` reads fail by the prompt). The walk found D261–D264
(a partial write silently lost settings; `MPS` saved as `off`; a wrong "no tool for `<library>`"; a refusal hint that
led to `MPS`), fixed before the rehearsal. Frozen after a rehearsal (opus and sonnet medium, both PASS: read, whole
memento, MAKE, run, 8 and 7 MPS calls): a regression and cost cell, not a model discriminator. Not covered:
`list_facet_types` (residue), the `documentation` facet, `java_classes` model roots.

**Frozen 2026-12-07** (prompt sha256 `31b7a59e…`). Isolation: joins the `recipes*` set (step 3 of "If the request…"
below); no restart needed beyond that.

**S59 — the alerts plugin with its tests and a command-line jar.** Drafted and walked 2026-12-07 for G19 (proposal
`~/MPSProjects/mcp-study/notes/g19-proposal.md`, rev 3; settled after three Fable reviews). Fixture: `alerts-build`
(`../fixtures/inputs/s59/FIXTURE.md`: `alerts2` plus `java/alerts-cli/src/…/Main.java`), prerequisite `dist/` as S40;
preflight, integrity and the `dist/`-unchanged rule from `../scenarios/coverage/build-shared-criteria.md`. Forces
`BuildModuleTestsPlugin` with a `BuildAspect_MpsTestModules` over the test solution, the test solution in the layout
(`includeIntoLayout_QuickFix`), `haltonfailure` and `reportsDir` in the test options, a `BuildSource_JavaModule` packaged
as a jar with a `Main-Class` manifest, and, in variant G, the JNA override `-Dbuild.jna.library.path=<dist>/lib/jna/aarch64`
(D266, MPS-40586; the property is MPS's documented setting since MPS-37020); the observer's `replay.sh` runs the worker's command on a fresh extract and again with a planted failing test.
A regression and cost cell for the module-test and plain-Java text written from the walk, and generalisation evidence
only for the minimal plugin path (no generator, runtime or generation step). The walk also found D265 (PLAIN TEXT
printed a Swing component dump). Not covered: the workflow language, `run code from solution`, the Windows archive,
`NodesTestCase`-only test runs, Linux (G32; the first two closed by S60, the rest is G33).

Run to verify: `mps-build-language` (`references/tests-and-workflow.md`, `layouts.md`, `java-parts.md`,
`common-failures.md`, `ant-targets.md`, plus the S40a plugin references). Isolation: `alerts2*`/`alerts3*` ids (step 3
of "If the request…"); restart MPS before every run, and archive the previous run's scratch first (it holds a working
build script).

**Frozen 2026-12-07** (prompt sha256 `bd1a1910…`) after a variant-G rehearsal: opus and sonnet (medium) both PASS in 36
tool calls with one Ant run each, both replays passed. Both workers took the JNA override, `haltonfailure`, `reportsDir`
and the manifest from the skill text on the first try (sonnet let the check's quick fix put the test solution in the
layout), so no trap fired: a regression and cost cell, not a model discriminator; the walk is the pre-fix evidence.

**S60 — the alerts report: run code from a solution and a custom workflow task.** Drafted and walked 2026-12-07 for
G32 (proposal `~/MPSProjects/mcp-study/notes/g32-proposal.md`, rev 2; settled after two Fable reviews). Fixture:
`alerts-report` (`../fixtures/inputs/s60/FIXTURE.md`: built from the walk snapshot, no MPS call), prerequisite `dist/`
as S40; preflight, integrity and the `dist/`-unchanged rule from `../scenarios/coverage/build-shared-criteria.md` and
S59. The first cell that extends an existing build script. Forces `BuildSolutionRunnerPlugin` with a
`BuildSolutionRunnerAspect` (`classSimpleName`, the run solution in the layout, `RequiredPlugin` for a language the code
looks up only at run time), and the workflow language (`BuildCustomWorkflow` in `aspects`, a `BwfTask` depending on the
library task `run-mps-code`, a `BwfTaskPart` for `build` with `additionalDependencies`); the observer's `replay.sh`
replays the worker's command, `build` alone and `publishReport` alone on fresh extracts, and the command again with a
throw planted in `mpsMain`. A regression and cost cell for the `run code` and workflow text written from the walk.
The walk also found D267 (`mps_mcp_model_dependency` resolved an ambiguous stub-model name to the wrong module). Not
covered: the Windows archive, `NodesTestCase`-only test runs, Linux (G33).

Run to verify: `mps-build-language` (`references/tests-and-workflow/run-code-from-solution.md`, `tests-and-workflow/workflow-tasks.md`, `ant-targets.md`, `common-failures.md`).
Isolation: `alerts2*`/`alerts3*` ids (step 3 of "If the request…"); restart MPS before every run, and archive the
previous run's scratch first (it holds a working build script).

**Frozen 2026-12-07** (prompt sha256 `34be52ea…`, criteria rev 3) after a variant-G rehearsal: opus and sonnet (medium)
both PASS (28 and 26 tool calls, 2 min 15 s and 1 min 37 s), all four replays passed for both. Both took
`requiredPlugin` and the top-level layout entry from the skill text before the first Ant run, so no trap fired: a
regression and cost cell, not a model discriminator; the walk is the pre-fix evidence. The opus run found a criteria
defect (the prompt's `publishReport` self-check rewrites the files criterion 4 dated), fixed in rev 2.

**SMOKE — not a scenario.** No `done_criteria.md`, no evaluation, `pass` stays empty. One
`mps_mcp_list_open_projects` against the harness project. Use it only as the readiness gate
after a start or restart.

### By skill

**Run** = the prompt cannot pass without that skill's subject. Run these, not the whole matrix.
**Also seen** = workers spend turns here, but a pass does not prove the change. Skip it unless
the change is specifically about that incidental path.

The gate-4 default in the study skill (S1 + S3) is a pilot default. It is the wrong set for any
skill whose **Run** column is not S1 or S3.

| Skill or topic | Run | Also seen | Not this |
|---|---|---|---|
| `mps-language-aspects-overview` | S1 | | |
| `mps-aspect-structure-concepts` | S1 (create concepts, enums, children, refs), S45 (a `ConstrainedDataTypeDeclaration`, an interface concept implemented by existing concepts), S2 (add a child to an existing concept), S4 (rename, cardinality, new concept), S25 and S29 (the published directive: never tighten or delete in place), S28 (local: tighten in place, delete once empty), S47 (the hierarchy queries in `concept-hierarchy-queries.md`, read-only), S24 (a concept split and renames under a generator), S46 (an interface concept implemented by two existing concepts) | S51 (the pulled-up property and the deprecated `_old` ones; revision 2: a property deleted with `UPDATE_CONCEPT_PROPERTY` without `dataType`, a new abstract superconcept set with `extends`) | S3 only consumes the language |
| `mps-aspect-editor` | S1 (an editor per concept, not a scaffold), S2 (change an existing cell model); frozen 2026-11-01: S30 (components, style sheet, show-if, separator, placeholder, accessor, inspector), S31 (model access, punctuation, matching label, query style), S32 (inspector), S33 (component override), S35 (query style on a corpus editor); S38a (hint container, hinted editor + inspected layout, fixed and computed `addHints`), S38b (super-concept hinted editor, next-editor decorator and landing rule, `removeHints`, hinted override, two-hint editors, cross-language hint); S39a (a Triage view checked by rendering every view: nested layout, a dominating class, a conditional background, a hinted override), S39b (auditing a view against its specification: a priority tie, a shadowed class, a three-cause deviation, a shared-component leak) | S25–S28 (editor switched to the replacement), S51 (property cells retargeted to the pulled-up property) | menus, keymaps, action maps: see the next row |
| `mps-aspect-editor-menus-and-keymaps` | frozen 2026-11-01: S30 (substitute Action, keyword menu with Super, RIGHT wrap, paste), S31 (keymap, ReferenceScope + pattern Action, postfix hints, select-all), S32 (side transform, include + `location`, Parameterized on a property cell, keymap), S33 (contributions, `everyModel` keymap), S34 (diagnosing six planted traps), S35 (named substitute menu via an alias cell, LEFT transform, context assistant) | S26 (hiding with an empty default `SubstituteMenu`) | `CompletionStyling`, menu adapters, `CellActionMapImport` (see `../scenarios/coverage/editor.md`) |
| `mps-aspect-actions` | frozen 2026-11-01: S30 (`NodeFactory` with `sampleNode` and `index`, `PasteWrapper`), S31 (`PastePostProcessor`), S33 records a cross-concept `NodeFactory` (a hand copy also passes) | | `CopyPreProcessor` (recorded only) |
| `mps-aspect-constraints` | S1 (property validator + a scope that excludes the referrer), S2 (non-blank property rule), S45 (frozen 2026-12-02: the four `canBe*` blocks, a setter once on an interface, a getter-only property, `defaultConcreteConcept`, an inherited scope from `ScopeProvider.getScope`, a referent set handler) | | S5 repairs instances; it does not author a rule |
| `mps-aspect-typesystem` | S1 (warning on a property value; non-typesystem checking), S11 (querying the compiled typesystem, its Common-Path step 0), S12 (authoring a subtyping rule and checking it on a scratch sandbox, steps 4 and 9), S55 (a typesystem from scratch: inference rules, `var T` joins with anti-quotations, a replacement rule for covariance, `when concrete` + `isSubtype` fit checks, `getPresentation()` in messages, a `TypesystemQuickFix` wired to a report), S56 (overloaded operation rules with exact rows, a `ComparisonRule` on a superconcept pattern, a `SubstituteTypeRule` and the fit check through `typeof`, `:~:`), S57 (`coerce` in a helper class shared by two rules, a weak subtyping rule against a strong check-only inequation, `join(A \| B)` and its `IType` prerequisite, a `PropertyMessageTarget`) | | `MeetType`, `coerceStrong`, `PropertyNameTarget` / `ReferenceRoleTarget`, a `NonTypesystemRule` against a join |
| `mps-aspect-dataflow` | S13 (fixing two builders: a label position and a guard), S16 (the same with a position bug that reads as correct), S48 (builders for two new statements: a loop left only by `break`/`return`, a clause-based branch; the no-builder-hides-the-subtree rule) | | no cell authors a custom analyzer or a builder mode (G28) |
| `mps-aspect-behavior` | S1 (one method), S6 (parser body and JSON AST of the same method), S46 (abstract, virtual, static and virtual static methods with overrides, plain `super` and `super<Interface>`, an interface default method, `getPresentation`, constructors on three levels and on MCP writes), S45 (`ScopeProvider.getScope` override with a kind check and `parent scope`) | S43 (constructors not run by quotations, local calls) | |
| `mps-aspect-intentions` | S2, S38a (explicit editor hints from `execute`, a description that reads editor state), S49 (a parameterized intention with a node parameter, a child filter, a surround-with intention, repairing a filter that hides the intention from deeper nodes) | | `isErrorIntention`, factory-initialized children, multi-node surround (no cell) |
| `mps-aspect-migrations` | S4 (a required child filled by a migration), S25–S29 (`language-evolution.md`: classification, published vs local, deprecation, declarative moves, conversion with `check()`, Console route, unknown status), S52 (release 3: two deprecated properties and an enum literal named by a surviving script deleted, `deleting-deprecated.md`; a dropped superconcept, `superconcept-change.md`; an Enhancement Script through `apply_intention`, `enhancement-scripts.md`; a skipped-release customer upgraded through a scoped APPLY that meets the pre-check halt, `run-migrations.md`), S51 (a property pulled up from two subconcepts; a second language's script ordered with `execute after`, `form-selection.md` § Ordering migrations; CHECK's run order; revision 2: a deprecated property deleted a release later with its script kept, `deleting-deprecated.md`, checked on a skipped-release customer; an enum literal discontinued by a migration; a safe new superconcept) | | apply half needs the D48 `MigrationTrigger` change; see S4 above |
| `mps-aspect-accessories` | S19 (DevKit exports and the DevKit's plan through `module-level-deps.md`; a used devkit on a model), S38b (a used language added to the sandbox model), S50 (a runtime solution of an existing language and an accessory model declared through the Console, `descriptor-console-edits.md`; what proves the runtime declaration; "do not generate" on an accessory model of the own language; a consumer with no dependency and no import) | S22, S33 (an extended language, `Extends` with its `Default` companion), S58 (a facet `library` kept through a Java facet write, `runtime-solutions.md`) | a JAR-backed runtime (`java_classes` root + facet `<library>`), accessory models of an extended language |
| `mps-aspect-generator` | S6 (authoring a root mapping rule and macros), S15 (debugging a misgeneration, `references/debugging-misgeneration.md`), S20–S24 (rules of every kind, switches incl. override, labels in every form, weaving, scripts, `$MAP_SRC$`/`$VAR$`/`$INSERT$`/`$CALL$`, editing and maintenance; frozen after rounds 46–47; S23/S24 run on `flows-gen`), S36 (Critical Directive 1: a `GeneratorTest` from an informal description, red before the fix), S50 (a `$PROPERTY$` macro and a thin call into a runtime class), S54 (`references/mapping-configuration.md`: a `DropAttributeRule` for a language's own attribute, checked in the transient models; a mapping configuration with a `condition` on the input model's name) | S18 (the *Testing a generator* pointer; routing only), S44 (root and reduction rules behind XML templates) | compiled-generator tracing (integration test only; no MCP route to `generateTemplates`); `MapSrcListMacro`, `$WEAVE$`, `$TRACE$`, `ReferenceReductionRule`, generator parameters, node and link pattern variables (G16 residue, `../scenarios/coverage/generator.md`) |
| `mps-lang-core-xml` | S44 (frozen 2026-12-01): `XmlFile` root templates with the name macro, prolog line breaks, macros on XML nodes, reduction templates producing `XmlElement`s, `shortEmptyNotation`, CDATA | | direct `XmlFile` authoring, entity and character references, processing instructions, `XmlSingleLineText`, multi-part attribute values (no cell) |
| `mps-aspect-generation-plan` | S19 (author, attach through a DevKit and a Solution, verify, maintain), S53 (`references/checkpoints.md`: a cross-model label lookup through one plan's checkpoint on two models; `composition-and-fork.md` `PlanContribution` on a second DevKit; `model-attributes.md` `targetFacet` routing to a `plaintext` folder), S18 (a one-step plan for a generator test), S22 (two generators in one `Transform` step, a generator-only language) | S15 (reads a DEFAULT plan's steps and prefixes; no plan authoring) | two different plans sharing a checkpoint (`CheckpointSynchronization`, `DeclaredCheckpointSpec`), routing on a main plan, `IncludePlan` attribute precedence — walk only (S53 proposal §3) |
| `mps-node-editing` | S1 and S6 (hand-written blueprints), S3 (bulk + aggregate root), S5 (surgical repair, identity-preserving moves), S2 and S4 and S7 (writes), S46 (blueprint values over constructor defaults) | S18 (the `GeneratorTest` blueprint), S44 and S50 (`blueprint.py`), S45 (MCP writes skip setters and set handlers) | S8 and S9 must not write |
| `mps_mcp_alter_nodes` MOVE_NODE_TO_PARENT | S5 (forced: same-model reparent into a middle index) | | cross-model moves, promotion to root, console-node moves (no cell) |
| `mps_mcp_alter_nodes` MOVE_CHILD | | S5 (the reorder; a same-parent MOVE_NODE_TO_PARENT also passes) | cross-model moves, promotion to root, console-node moves (no cell) |
| `mps-node-editing/scripts/table_to_bulk_insert.py` | S3 | | the aggregate cookbook root is the spec's `aggregate` key (D82) |
| `mps-baselanguage` | S6 (parser vs JSON AST), S1 and S2 (function bodies in behavior / constraints), S20–S24 (templates through the parser) | S7, S17 (test bodies), S18 (expected classes through the parser) | S10's one empty class is not a signal |
| `mps-model-manipulation` | S1 (checking rule, behavior, constraint code), S6 (behavior bodies; a whole method is one deep print), S37 (a node known at design time: `node-ptr/…/`, `references/link-and-concept-literals.md`), S20–S24 (generator query bodies), S51 revision 2 (enum comparison and value write in a migration, `reference-enum-aspect-operations.md`) | S42 (receivers of collections operations), S46 (`query-operations.md`) | |
| `mps-language-analysis` | S2 (find the concept to extend), S8 (explore a project you have not seen), S5 (find every problem), S11 (type questions via `mps_mcp_query_types`) | S1, S6, S7, S17 (`get_concept_details` / `shape`), S35 (the Kaja sample's corpus menus and editors) | |
| `mps-language-modularity` | S38b (`references/extension.md`: a different look for host concepts is hinted editors only) | | |
| `mps-language-inheritance` | S47 (extended languages followed transitively, assignable concepts for inherited and interface-typed roles, `IS_SUBCONCEPT_OF`, `GET_ALL_SUPERCONCEPTS`, inherited feature origin, the extension rule with its error and module warning) | S38b (sub-concepts of `Member`, the abstract `BinaryExpr`), S33 (an extending language's concepts on base super-concepts) | behavior-method inheritance is S46's |
| `mps-dsl-memory` | S8 | | |
| `mps-tests` | S7 (NodesTestCase, one typing editor test), S55 (`has type` on a language's own types, one with an argument, with `has error` and `CheckNodeForErrorMessagesOperation`), S45 (constraints `has error` placement per rule kind, `ScopesTest`, test methods that drive setters and set handlers; `canBeRoot` proven outside the test case), S17 (editor tests: MPS actions and platform action ids, undo and clipboard, `is action applicable`, two-step deletion, non-vacuity), S18 (`GeneratorTest`: arguments, match options, an explicit plan, "Do not generate", the skipped trap), S36 (the fail-first rule for generator tests: a red mismatch before the fix, not `null vs <root>`), S37 (a test of a stored node through `node-ptr/…/`); frozen 2026-11-01: S30–S35 (completion items before typing, prefix via `Complete`, keystrokes, inspector, two-step both ways, Undo, context assistant, red run first in S34); S38a/S38b (`editor-test-case/hinted-editors.md`: pushed hints without a dialog, asserting the rendering editor, the Inspector under hints; `invoke intention` in S38a); S48 (dataflow `has error` annotations on BaseLanguage code, `CheckNodeForErrorMessagesOperation` for unannotated problems); S49 (`invoke intention` with a parameterized row's `parameter` as `node<label>`, `is intention applicable` for "not offered", `invoke surround with intention` on a node selection, a red run first); S50 (a `BTestCase` root for a runtime helper, `btestcase.md`); S51 (a `MigrationTestCase` with old-shape inputs, two scripts in run order, generated outputs, the migrated-inputs trap, `migration-test-case.md`; revision 2: a later script of the release migrates a test module created too early, D247); S52 (an existing test module scoped out of the APPLY after a later deletion, its old-shape inputs kept); S46 (NodesTestCase methods that call behavior methods on labelled test nodes and on `new node<C>()`) | S42, S43 (NodesTestCase methods calling `node-ptr` utilities, as in S7) | |
| `mps-collections-and-closures` | S42 (frozen 2026-12-01): sequence operations, `sortBy`/`alsoSortBy`, comparator `sort`, `FunctionType` parameters and return values, maps, `yield`/`skip`/`stop`, a recursive closure through `invoke`, closure arguments of method calls | S9 (Console queries), S20–S24 (generator queries) | SAM conversion, `downcast`, sequence initializers, sorted collections (no cell) |
| `mps-quotations` | S43 (frozen 2026-12-01): heavy quotations with all four antiquotation kinds (property incl. integer and enum, child, list, reference), placeholders, `featureId` ids, a BaseLanguage quotation with an internal reference, light quotations (`NodeBuilderList`, `# expr`, typed values), copy semantics, constructors not run | | `ModelNodeInitializer`, `ConvertToNodeBuilder`, quotations in typesystem / intentions / generator code (no cell) |
| `mps-aspect-textgen` | S41 (frozen 2026-11-30) | | attributes, binary write, `found error`, `filePath`, `encoding`, base-component `extends`, root sub-concept units, TextGen behind a generator (no cell) |
| `mps-build-language` | S40a (plugin: declaration, layout, library jars, icons, `mps_home`, generation in the Ant run), S40b (standalone IDE without the wizard: branding, startup script, layout imports, update feed, trust dialog, per-platform archives: variant G Linux and macOS aarch64, variant P the host's); frozen 2026-11-24, variant P not rehearsed; S59 (module tests in the build: test solution in the layout, `haltonfailure`, `reportsDir`, the JNA path on a platform-independent MPS; a plain Java module as a runnable jar; a minimal plugin on a second sample); S60 (extending an existing script: `run code from solution` with `classSimpleName`, the run solution in the layout and `requiredPlugin`; the workflow language: `BwfTask` on a library task, `BwfTaskPart` hooking `build`) | | the Windows archive, `NodesTestCase`-only and Linux module tests (no cell, G33) |
| `mps-run-configurations` | S7, S17, S18, S30–S35 (editor tests), S36, S38a, S38b, S48 (a dataflow test model), S55 (a typesystem test model), S49 (intention editor tests), S50 (a `BTestCase` model), S51 (a `MigrationTestCase` model), S52 (the same test after a later deletion), S58 (a Java Application for a module switched to MPS compilation; the `compileInMPS=false` gate) | S37, S42, S43 | |
| `mps-console` | S9 (read-only), S28 (writing commands that migrate values), S50 (a `BLCommand` from parsed Java with Console imports that edits a language descriptor) | | evaluate before close |
| `mps-project-management` | S10 | | observer opens for every cell except S10 do not measure this skill |
| `mps-mcp-workflow` (the skill as a whole) | pick the row below; do not run all of them | | |
| make / reload / hollow descriptors | S1, S2, S4, S6, S12 | S15 | a MAKE that returns `runtimeReady: true` is the reload (D84) |
| `mps_mcp_alter_nodes` MAKE `saveTransientModels`, the `transientModels` block | S15 | | |
| `mps_mcp_update_model` `SET_DO_NOT_GENERATE`, the `doNotGenerate` model field | S18, S36, S50 (an accessory model of the own language) | | |
| `mps_mcp_update_module` `SET_GENERATION_PLAN` / `CLEAR_GENERATION_PLAN`, `mps_mcp_module_dependency` with a DevKit source, `mps_mcp_model_used_language` `kind: devkit` | S19, S53 (two DevKits on one model, one carrying a contribution) | | `CLEAR_GENERATION_PLAN` (integration tests only) |
| `mps_mcp_update_module_facet` warnings and `previousSettings`, `mps_mcp_get_module_facets`, `references/module-facet-settings.md` | S53 (the `plaintext` facet's `root`), S58 (the Java facet's `compile`, read-modify-write of the whole memento) | S19 (when the worker writes the facet directly) | `mps_mcp_list_facet_types`, the `documentation` facet |
| `mps_mcp_generation` (`PLAN`, `TRANSIENT_MODELS`, `TRACE`, `DROP_TRANSIENT_MODELS`) and transient-model reads | S15 | S18 (the golden-master route, when taken), S19 (PLAN `explicitPlanSources`, `detail: "steps"`), S53 (PLAN on two models: the shared `CHECKPOINT`, a contribution `FORK`), S36 (a sandbox observation of the samples, when taken) | `TRACE` on compiled generators, fork branches (integration tests only) |
| bulk insert, `references/bulk-creation.md` | S3 | S1 (a few roots, not bulk) | |
| reference formats, dry-run name warnings | S3, S1 | S5 | |
| `check_root_node_problems`, quick fixes | S5 | S1, S3 (end-of-task check only) | |
| type queries (`mps_mcp_query_types`, `GET_TYPE`, `GET_EXPECTED_TYPE`, `references/analysis-tools/type-queries.md`) and `uncheckedSubtrees` | S11 (read-only), S12 (before and after a rule change) | | |
| dataflow queries (`mps_mcp_query_dataflow`, `references/analysis-tools/dataflow-queries.md`) | S16 (`PRINT_PROGRAM`), S14 (`REACHING_WRITES` / `REACHING_READS`, read-only) | S13, S48 | builder failures, custom analyzers (no cell) |
| `print_node` / concept-details shape | S8 (a wrong reading is shipped), S5 (repair against a print) | S1, S2, S6 | |
| `scripts/mps_dump.py` | | S8, S6, S7, S1 (workers use it to orient; the prompt does not require it) | |
| discovery of an unknown project (H4) | S2, S8 | | |
| skill-reading volume (H7) | S1, S2 | S8 | S3 is the lean cell; do not use it to measure reading cost |
| JSON blueprint authoring (H1) | S1, S6 | S3 (file-backed, little authoring), S8 (ships examples) | |

### No scenario

Do not run S1 as a stand-in. Say that the catalog has no cell, and add one if the change needs
an eval ([`runbook.md`](runbook.md), "Adding a scenario"). The full gap list, including topics of covered skills that no cell forces, is
[`defects.md`](defects.md) "Coverage gaps" (G4, G7, G17, G20, G23–G28, G30, G33; G1 was closed by S41, G2 by S43, G3 by S42, G5 by S44, G8 and G21 by S45, G10 by S46, G6 by S47, G11 by S48, G12 by S49, G14 by S50, G18 by S51, G13 by S51 revision 2, G29 by S52, G15 by S53, G16 by S54, G9 by S55, G31 by S56 and S57, G22 by S58, G19 by S59, G32 by S60).

- `mps-aspect-actions` and `mps-aspect-editor-menus-and-keymaps` have only S30–S35 (frozen 2026-11-01; **By skill**) and S26 (hiding a concept with an empty default `SubstituteMenu`)
- `mps-ide-plugin`
- `mps-distribution-build`
- non-MPS skills (`bugfix-workflow`, `actions`, `commits`, …)

### If the request is "run evals for my skill change"

1. Find the skill in **By skill**. If it is under **No scenario**, stop and say so.
2. Run the **Run** cells only, on the models the user names. One model is enough to see whether
   the changed path is taken; a second model is a variance check, not a requirement.
3. If several cells share a fixture language, restart MPS between them: S2/S8 on `statechart`, S25/S29 on `loans`, S26/S45/S46 on `tickets`,
   and any two of S3/S4/S5/S6/S7/S9/S15/S17/S18/S19/S22/S32/S36/S37/S42/S43/S50/S53/S58 on `recipes*`, S23/S24/S54 on `flows-gen`/`flows-notes`, S31/S33/S34/S38a/S38b/S39a/S39b/S49/S59/S60 on `alerts2*`/`alerts3*`/`alerts-build`/`alerts-report`, S35/S40a/S40b with S13/S16 on Kaja (S4 is in that set — it loads the same
   language; S15's worker rebuilds it). S11 and S12 each need a restart before them, and an MPS
   that has not loaded the Expressions sample. A read-only cell (S9) may precede a language-changing one in the same process; S8
   may not, because its evaluation MAKEs the language (A8). S1 and S10 are synthesized and do not
   need that restart. S13, S16, S40a and S40b each need a restart before every run (they build the Kaja sample), and so do S59 (its Ant `generate` may rewrite the alerts `source_gen`) and S60 (likewise; its run also starts a `dist/` MPS on the project), S48 (it builds `control`), S55 (it builds `calc`; its evaluation needs one more restart), S56 (it builds `calc-typed`'s language; likewise), S57 (it builds `calc-fn`'s language, including a structure rebuild; likewise), S49 (it builds `alerts2-unmute`), S50 (it builds `recipes-gen`'s language), S51 (it builds the two `meters` languages; revision 2's probe restarts MPS itself) S52 (it builds them again, on `meters-r2`) S53 (it builds `recipes-xmodel`'s generator and two plans, and keeps checkpoint records in the shared `checkpoints` module) and S54 (it builds `flows-notes`' language and generator). S14 needs
   no restart. S10 runs last, and only when it is in the list.
4. Read the cell's caveats before calling a FAIL a regression (S4/D48, S9 session state).
5. The live catalog is what the run measures: `run_worker.sh` installs it and records
   `skillsSha256`. A cell run against a different catalog is not a verification of the change.
