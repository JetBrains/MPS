# D253: `PLAN` shows model attributes and where each branch writes

Status: implemented 2026-12-06 (plan settled in review round 2, round-2 notes at the end; implementation review settled in round 2; live-checked on the S53 rehearsal project).

## Defect

`mps_mcp_generation` `PLAN` (`common/GenerationOps.kt`) renders a `FORK` as `{hasCondition, conditionPrintable?,
branchInputStereotypePrefix, branch}` and the plan itself without any model setup. A plan's `InitModelAttributes`
(`targetFacet`), whether on a fork branch, a `PlanContribution`'s plan or the main plan, and the attribute the legacy
`Fork.gentarget` / `forkAs` sets, are invisible. They decide which facet folder make writes the generated files to.
The G15 walk (`~/MPSProjects/mcp-study/notes/g15-crossmodel-proposal.md` §3, W7–W10) showed the costly outcomes, all
silent at make time:
- a branch without an attribute writes to the module default, the main branch's `source_gen` (W9);
- `targetFacet = tests` on a non-`@tests` model of a module with a `tests` facet drops the branch output
  (`no output location … skipped`, W10);
- a `plaintext` facet without a `root` writes into `source_gen` too;
- a `targetFacet` naming a facet the module lacks, or one that is no generation target, silently falls back to the
  Java facet;
- an attribute on the **main** plan moves the main output out of the compiled folder.

Today the only check is the files a `rebuild` MAKE leaves (`model-attributes.md`).

## What MPS does

- `ModelGenerationPlan.Fork.configure(SModel)` applies the fork's `ModelSetup`; `ModelGenerationPlan.configure(SModel)`
  (default no-op; `RigidGenerationPlan` applies its `myModelSetup`) does the same for the main plan. Both are public.
- `ModelSetup` is an opaque `apply(SModel)`. Its only implementation, `ModelSetupImpl`, calls
  `ModelWithAttributes.setAttribute(key, value)` for each entry when the model implements `ModelWithAttributes`; the
  only sources are `ModelSetup.withAttributes` (`GenPlanTranslator:239`, `RegularPlanBuilder:323`).
- `GenerationSession`: `plan.configure(currInputModel)` once for the main branch (`:200`); a fork's input is a fresh
  `cloneTransientModel` (`:383`, `CloneUtil.cloneModelWithImports`: roots, imports, devkits, used languages, **no
  attributes**, as the FIXME at `:390` says), then `forkStep.configure(branchInput)` (`:389`). Attributes are copied
  step to step only within one branch (`:306-307`). So **a branch's attributes are exactly its own fork's setup**, at
  every depth; nothing is inherited from the main plan or a parent branch.
- Where a setup comes from: `GenPlanTranslator.modelConfiguratorOpt` runs for the main plan, for every `IncludePlan`
  (on the same builder: the last write wins, `RegularPlanBuilder:350`) and for every fork branch (`buildFork`, after
  `setGenerationTarget`, so `InitModelAttributes` replaces the `gentarget` attribute, `:323` vs `:335`).
  `CompositeInterpretedPlanProvider.build` feeds contribution forks through the same `buildFork`, before the primary
  plan's steps.
- A legacy `gentarget` / `forkAs` on a fork without a filter also installs `ModuleFacetPresentLegacyForkCondition`
  (`RegularPlanBuilder:320-322`): the branch runs only when the original input model's module has a facet of that type.
- make picks the output facet in `ModuleStaleFileManager.getGenerationTargetFacet(inputModel, targetFacet)`
  (`jetbrains.mps.make.facets`, generated, `:201-224`): a `@tests` model with a `TestsFacet` → that (ignoring
  `targetFacet`); else the module facet of type `targetFacet` when it is a `GenerationTargetFacet`; else the
  `JavaModuleFacet`; else the first `GenerationTargetFacet`. `forOutputModel` writes nothing when that facet's
  `getOutputRoot(inputModel)` is null; files land in `getOutputLocation(inputModel)` (the plaintext `folders` setting
  and `JavaModuleOperations.getOverriddenOutputDir` change it). A make with an alternate output dir redirects all of it.
- Cross-model lookups read persisted checkpoints through `GenerationTargetFacet.find(model)` (first generation-target
  facet in facet order, skipping `TestsFacet` for non-test models), not through make's rule.

## Approach

**Plugin only; no MPS core change.** Observe what a setup would write by applying it to a recording probe:
a `java.lang.reflect.Proxy` (class loader `ModelWithAttributes::class.java.classLoader`) implementing
`ModelWithAttributes`, hence `SModel`. Its handler dispatches on method name and arity: `setAttribute(key, value)`
records (a `null` value removes the key), `getAttribute(key)` / `getAttribute(key, default)` / `forEachAttribute` answer
from the record, `equals` / `hashCode` / `toString` by identity, every other method throws
`UnsupportedOperationException`. `Fork.configure(probe)` and `plan.configure(probe)` then yield the attribute map. Any
`Throwable` from `configure` (rethrowing cancellation and `VirtualMachineError` as `renderPlan` already does) means
"unknown". No side effects: `configure` only reads the setup's map.

Rejected: an accessor on `ModelSetup` / `Fork` / `RigidGenerationPlan` in `core/generator` — provisional core API
(`ModelGenerationPlan.configure` is marked PROVISIONAL), widened for one tool, and the probe is exact for every setup MPS
builds. If core later exposes the attributes, the probe is replaced in one place.

The output-facet choice is replicated in the plugin (`GenerationOps.outputOf`, about 25 lines), not called:
`ModuleStaleFileManager` is a package-private class (generated, in the make-facets solution) with a private method, and
the plugin does not depend on that module. The KDoc names the source so the two are kept in step.

The legacy fork condition's facet type is read from `ModuleFacetPresentLegacyForkCondition`'s private field
`myGenerationTarget` reflectively, guarded: when the class or field is not there, only `legacyFacetCondition: true` is
reported. (The attribute is not a substitute: `InitModelAttributes` may have replaced it.)

## Result shape (additive)

Top level of a `PLAN` answer (both `detail` values, rendered before the compact cut-off), when the plan is computed:
- `modelAttributes` — `{key: value}` the main plan's setup sets (an `InitModelAttributes` of the main plan or of the
  last included plan that has one); present only when non-empty; `modelAttributesKnown: false` instead when the probe
  failed.
- `output` — where make writes the main branch's files, resolved for the original model:
  `{facet, root, location, targetFacet?, targetFacetApplied?, targetFacetIgnoredBecause?}`. `root` / `location` are
  absolute paths or `null` (null `root` = make writes nothing). For a DEFAULT plan only `facet`, `root`, `location`.
  Left out when `generatable: false` (make skips the model anyway).

On every `FORK`:
- `modelAttributes` / `modelAttributesKnown: false` — the fork's **own** setup (no inheritance, see above);
- `legacyFacetCondition: true`, `runsOnlyIfFacet: <type>?`, `facetPresent: <bool>?` when the fork carries
  `ModuleFacetPresentLegacyForkCondition`; with `facetPresent: false` the branch never runs for this model, so `output`
  and `sharesMainOutput` are left out and a note says so;
- `output` — the same object as the top level, resolved from the fork's own attributes;
- `sharesMainOutput: true` when its `root` equals the main branch's `root` (a rebuild cleans and rewrites that root, and
  same-named files overwrite each other).

`targetFacetApplied: false` with `targetFacetIgnoredBecause`:
- `TESTS_MODEL` — a `@tests` model with a `tests` facet always writes there;
- `NO_SUCH_FACET` — the module has no facet of that type;
- `NOT_A_GENERATION_TARGET` — the facet exists but takes no output (e.g. `generator`).

Warnings (envelope `warnings`, each distinct text once; a step is named by its path, e.g. `steps[3].branch[1]`, 1-based
like `index`):
- a branch (or the main branch) whose `output.root` is null: "make writes none of the files of the FORK at <path>: facet
  <facet> has no output location for <model> (`tests` serves only `@tests` models)";
- `targetFacetApplied: false`: "the FORK at <path> (or the main plan) asks for targetFacet <value>, but make writes to
  <facet> (<reason>)";
- a main plan whose `targetFacet` moves the output away from the facet make would pick without it: "the main plan routes
  <model>'s output to <facet> (<location>): Java there is not compiled; other models' cross-model lookups still read its
  checkpoints from <GenerationTargetFacet.find location>".

Notes (`detail: "full"` only; compact mode returns before `notes`): `output` is resolved now from the module's facets, as
make resolves it (an alternate make output dir redirects it); `sharesMainOutput` does not know which file names a branch
writes; a branch whose legacy facet condition fails never runs.

## Code changes

1. `common/GenerationOps.kt`
   - `modelAttributesOf(configure: (SModel) -> Unit): Map<String, String>?` — the probe (`null` = unknown).
   - `outputOf(model, targetFacet: String?): JsonObject` — the facet choice above, `root` from `getOutputRoot`,
     `location` from `getOutputLocation`, the `targetFacetApplied` / reason fields.
   - `legacyFacetCondition(fork)` — the reflective read.
   - `stepsJson(steps, modelLongName, compact, forkDetails: ((Fork, path: String) -> JsonObject?)? = null)`: the pure
     rendering stays model-free; `renderPlan` passes a callback that adds `modelAttributes`, `legacyFacetCondition` /
     `runsOnlyIfFacet` / `facetPresent`, `output`, `sharesMainOutput`, and collects warnings and the note flags.
   - top-level `modelAttributes` / `output` in `renderPlan`, before the `if (compact) return`.
2. `MPSGenerationMcpToolset.kt` — the PLAN description: the new top-level fields, the FORK fields, and the
   "`warnings` reports …" sentence extended with the three new warnings.
3. Skills (blueprint, then both catalogs, then `classes/` for the running plugin):
   - `mps-aspect-generation-plan/references/model-attributes.md`: replace "`PLAN` does not show model attributes; check
     the routing by the files…" with reading `modelAttributes` / `output` / `targetFacetApplied` / `sharesMainOutput`,
     keeping the file check as the final proof; state that a branch inherits no attributes (from the main plan or a
     parent branch);
   - `verification-and-discovery.md`: the `steps` bullet and the "PLAN does not show" sentence;
   - `composition-and-fork.md`: a contribution's `FORK` shows its `output`;
   - `SKILL.md` lifecycle step 4 (Verify): `output` on the main branch and each FORK.
4. Study: D253 → archive with the commit; S53's criteria stay frozen (a note that C can now also read `output`).

## Tests

- Unit (`unit/GenerationOpsStepsTest.kt`, pure):
  - `modelAttributesOf` on `Fork(branch, null, ModelSetup.withAttributes(mapOf("targetFacet" to "plaintext")))`,
    on `RigidGenerationPlan(identity, steps, ModelSetup.withAttributes(...))`, on a plan without setup (empty map), on a
    setup that calls `model.getName()` (null = unknown), on a setup with a null value (key absent);
  - `stepsJson` with a recording `forkDetails` sees each fork once with its path (`steps[2]`, `steps[2].branch[1]`), and
    a nested fork's attributes are its own (no inheritance from the outer fork).
- Integration (`integration/MPSGenerationMcpToolsetIntegrationTest.kt`, the facet-plan test pattern; a solution with
  facets `java`, `plaintext` (`root = ${module}/export_gen`) and `tests`; `GenPlanTestNodes` gets
  `initModelAttributesNode(value)` referencing `targetFacet`
  `r:342b977c-a485-4fdb-b891-66244eff644a(jetbrains.mps.generator.extensions.common)/6858096692490012950`, which
  resolves in the test environment, and `forkAsNode(gentarget)` if not present):
  1. main plan forking into: a branch with `targetFacet=plaintext` (FORK `modelAttributes`, `output.facet plaintext`,
     `root` ends with `export_gen`, no `sharesMainOutput`); a branch without attributes (`output.facet java`,
     `sharesMainOutput: true`); a branch with `targetFacet=tests` (`output.root null` + warning); a branch with
     `targetFacet=documentation` (`targetFacetApplied:false`, `NO_SUCH_FACET`, `output.facet java` + warning); a branch
     with `targetFacet=generator` after the plan is attached through the `generator` facet (`NOT_A_GENERATION_TARGET`);
     top-level `output.facet java`, `root` ends with `source_gen`, no top-level `modelAttributes`;
  2. a main plan with `InitModelAttributes targetFacet=plaintext` and one fork without attributes: top-level
     `modelAttributes`, `output.facet plaintext` and the main-plan warning; the branch `output.facet java`, `root`
     `source_gen`, `sharesMainOutput` false (no inheritance);
  3. a main plan that includes a plan with `targetFacet=plaintext`: top-level `modelAttributes` from the include;
  4. a fork with `gentarget plaintext` and an `InitModelAttributes targetFacet=java` on its branch plan:
     `modelAttributes.targetFacet java`, `legacyFacetCondition: true`, `runsOnlyIfFacet plaintext`, `facetPresent true`;
     the same with `gentarget documentation`: `facetPresent false`, no `output`;
  5. a `PlanContribution` on a second DevKit next to a DevKit main plan (the S53 shape; `contributionNode` exists):
     step 1 `FORK` with the contributed plan's `modelAttributes` and `output`;
  6. a `@tests` model in the solution with a branch `targetFacet=plaintext`: `targetFacetApplied:false`, `TESTS_MODEL`;
  7. the DEFAULT plan: top-level `output` only.
- Runs: the `McpToolsIntegrationTestSuite` run configuration with `MCP_TESTS` set to `MPSGenerationMcpToolsetIntegrationTest`
  plus the unit class, and `McpContractAndSkillsTestSuite` (tool description contract, `SkillCatalogReplicationTest`),
  per `.agents/quality-gates.md`; never from the gutter.

## Live check

After building the plugin and restarting MPS, on a fresh `recipes-xmodel` copy with S53's reference set-up (or the
rehearsal's `S53-opus-1` project): `PLAN` on the samples model shows the contribution `FORK` with
`modelAttributes.targetFacet plaintext` and `output.location …/mcp.study.kitchen/export_gen/mcp/study/kitchen/samples`;
removing the attribute shows `sharesMainOutput: true`; `tests` shows the null root and the warning.

## Risks

- A custom `ModelSetup` (none in MPS today) that touches other model API reads as `modelAttributesKnown: false`; one that
  no-ops behind its own `instanceof` check reads as `{}`. Both documented in the KDoc.
- The facet-choice replica and the reflective field read can drift from MPS; the KDoc cites both sources and the
  integration test pins every branch of the choice.

## Round-2 notes (settled; folded into the implementation)

- Test 4 sets the `Fork` step's own `gentarget` property (concept `0x2bf683196b12a3cbL`, property `0x33ac1343399331bdL`),
  not `ForkAs`.
- `NOT_A_GENERATION_TARGET` via the plan-carrying `generator` facet also asserts `output.facet java` and
  `sharesMainOutput: true`.
- Test 5 uses a solution without a `generator` facet (a facet plan shadows every DevKit plan).
- Test 6 asserts `facet tests` and `TESTS_MODEL`; the root only when the module has a descriptor file
  (`TestsFacetImpl.getTestsOutputPath`).
- `sharesMainOutput` compares non-null roots only.
- A legacy facet condition with a known facet is printable: no `conditionPrintable: false` and no fork-condition note
  for it.
- The null-value unit test builds a `java.util.HashMap<String, String?>`.
