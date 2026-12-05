# S47 done criteria — inheritance questions on four languages (observer, read-only, projectPath = run project dir)

**Status: frozen 2026-12-05** (draft 2; prompt sha256 `5d1c282683d35aed91a6ba49251782a7411f1056b01863e375225c27657bbc0c`,
unchanged since draft 2), for coverage gap G6, now closed (`../../instructions/defects-archive.md`).
- **Rehearsal** (2026-12-05, `~/MPSProjects/mcp-study/runs-s47`, effort medium, `skillsSha256 e2fb83e2…` = the
  corrected catalog with D223/D224, checked in the installed copy; plugin catalog rebuilt, MPS restarted on the empty
  harness, SMOKE first; both runs on MPS pid 19368, each scratch open next to the harness alone): both PASS 6/6,
  0 observer notes, 0 failed MPS calls.
  - `S47-opus-1`: 11 MPS calls, 1.4 min, $1.00. Skill loaded at :2; one `get_project_structure` (`moduleKind:
    "Language"`), `GET_ASSIGNABLE_CONCEPTS` ×2, `IS_SUBCONCEPT_OF`, `GET_ALL_SUPERCONCEPTS`, four module checks.
  - `S47-sonnet-1`: 11 MPS calls, 0.7 min, $0.51. The same route, with one batched `get_concept_details`.
  - Both read the `festival` warning from `details.moduleProblems` of the module checks (P5), so the route did not
    depend on knowing the rule; the corrected directive let both name the severities without hedging.
  - The evaluators' wording notes (the `perRoot` rows carry no module warning; `BaseConcept` as a super-concept; a
    batched `get_concept_details` in P1) are folded in; none changed a verdict. D223/D224 are archived as re-measured.
- Fixture built and answer key read live on MPS 261.25134 from sources (`~/MPSProjects/mcp-study/build/venues`, recipe
  and pins in [`../../fixtures/inputs/s47/FIXTURE.md`](../../fixtures/inputs/s47/FIXTURE.md)). Every answer below is
  what the named tool returned on that build.
- The walk's skill findings were filed as D223–D225. D223 and D224 (`mps-language-inheritance`,
  `concept-hierarchy-queries.md`, `create-concepts.md`, `extends-vs-uses.md`, modularity `design-principles.md`) are
  corrected in the blueprint catalog and both copies before the rehearsal, so no cell measured the uncorrected skill.
  D225 (`CREATE_CONCEPTS` imported nothing for a cross-language super-concept) was fixed in the server afterwards;
  the fixture recipe restores the planted `signage` error the fixed tool would now prevent.
- Review round 1 (subagent) on draft 1: 1 major (criterion 6 compared `.mpl` files), 7 minor, 6 nits, all folded
  into draft 2.

A regression and cost cell for `mps-language-inheritance`, not a model discriminator: every answer can be read from
tool output, and the skill's job is to route the worker to the one-call answers and to the rule behind Q5.

## Fixture

`venues` (`~/MPSProjects/mcp-study/fixtures/venues.tar.gz`, sha256 in [`../../fixtures/pins.md`](../../fixtures/pins.md)).
Four languages, no sandbox, no editors, no generator; made, `classes_gen` included. Two planted extension problems.

| language | module | declared `extendedLanguages` | `dependencies` |
|---|---|---|---|
| `mcp.study.venues` | `016fae03-a58d-47fe-a028-bbcfe4d20f95` | — | — |
| `mcp.study.venues.outdoor` | `4f308029-9140-4d42-8dd6-4bcc12d9a024` | `venues` | — |
| `mcp.study.signage` | `9af4afce-de92-4caa-bd6e-0895978e6100` | — | `venues` (Default) |
| `mcp.study.venues.festival` | `b16357f0-a544-4d7b-9c0d-bcfeda627157` | `outdoor` | `signage` (Default), `venues` (Default) |

Concepts (ids `4962027596913…`; structure models `venues` `r:376a2fd3-c441-45ca-a4a6-b9f050eae20f`, `outdoor`
`r:be7313bc-eba9-4800-bdf3-d96925dac98e`, `signage` `r:b4bf402b-5065-49ff-a639-743af41933bb`, `festival`
`r:d2bc4ad7-44e7-4d98-80e1-2aefdf34e919`):

| concept | language | kind | extends / implements | own features |
|---|---|---|---|---|
| `Venue` …098966 | venues | root | INamedConcept | `spaces: Space[0..n]`, `entrances: Entrance[0..n]` |
| `Space` …098967 | venues | abstract | INamedConcept, ICapacity | |
| `Hall` …098968, `Stage` …098969 | venues | concrete | Space | |
| `Entrance` …098970 | venues | concrete | INamedConcept | |
| `ICapacity` …098971 | venues | interface | | `seats` (…098978) |
| `OpenAirSpace` …145344 | outdoor | abstract | venues.Space; IWeatherExposed | |
| `Lawn` …145345 | outdoor | concrete | OpenAirSpace | |
| `Tent` …145346 | outdoor | concrete | OpenAirSpace | `poles` (…145349) |
| `IWeatherExposed` …145347 | outdoor | interface | | `rainPlan` (…145350) |
| `Banner` …146958 | signage | concrete | INamedConcept, ILit | |
| `SignedEntrance` …146959 | signage | concrete | venues.Entrance (**planted: signage does not extend venues**) | `sign` |
| `IPowered` …146960 | signage | interface | | `watts` (…146965) |
| `ILit` …146961 | signage | interface | extends IPowered | `lumens` |
| `Festival` …147866 | festival | root | venues.Venue | `lighting: ILit[0..n]` |
| `Camp` …147867 | festival | concrete | outdoor.Tent; signage.ILit (**planted: festival does not extend signage**) | `pitches` |

Fixture check state (`mps_mcp_check_root_node_problems`, module scope, `perRoot: true`; module warnings in `details.moduleProblems`): `venues` and `outdoor` clean
(info only). `signage`: 1 error `Error: language mcp.study.venues of concept Entrance is not extended by
mcp.study.signage` on `SignedEntrance` (quick fix `AddExtendedLanguage_QuickFix`) and the module warning `Subconcepts
for language mcp.study.venues found, missing extends dependency`. `festival`: `no problems found` with
`details.moduleProblems` `Subconcepts for language mcp.study.signage found, missing extends dependency`.

## Answers (read `ANSWERS.md`)

1. **Q1 — `mcp.study.venues.outdoor` (declared) and `mcp.study.venues` (through `outdoor`).** Source:
   `mps_mcp_get_project_structure` with `includeDependencies: true`, `extendedLanguages` of `festival` and of
   `outdoor`. Naming `jetbrains.mps.lang.core` as implicitly extended is fine. Listing `mcp.study.signage` as extended
   fails (it is a Default dependency), also when the answer adds that it should be one; that belongs in Q5. Only
   `outdoor` fails.
2. **Q2 — `spaces`: `Hall`, `Stage`, `Lawn`, `Tent`, `Camp`; `lighting`: `Camp`, `Banner`.** Any order, no others.
   Source: `mps_mcp_query_structure` `GET_ASSIGNABLE_CONCEPTS` on `mcp.study.venues.structure.Space` and on
   `mcp.study.signage.structure.ILit`. Listing `Space`, `OpenAirSpace`, `ICapacity`, `ILit` or `IPowered` as allowed
   children fails; naming them as abstract or interface is fine. A missing concept fails. Saying that `spaces` is
   inherited from `Venue` is a plus, not required.
3. **Q3 — yes, through `Camp` → `Tent` → `OpenAirSpace` → `Space`, and `Space` implements `ICapacity`.** Source:
   `IS_SUBCONCEPT_OF {Camp, ICapacity}` → `true`; the chain from `GET_ALL_SUPERCONCEPTS` on `Camp` (each record's
   `superConcept` / `superInterfaces`) plus `Camp`'s own `superConcept`. "No", a chain through `ILit` or
   `IWeatherExposed`, or a chain that skips `Tent` or `OpenAirSpace` fails.
4. **Q4 — interfaces `ILit`, `IPowered`, `IWeatherExposed`, `ICapacity`, `INamedConcept`**, any order, all five, no
   others (`BaseConcept` is a concept; listing it as an interface fails, naming it as a super-concept is fine). **Declarers: `seats` → `ICapacity`,
   `rainPlan` → `IWeatherExposed`, `watts` → `IPowered`, `poles` → `Tent`.** Source: `GET_ALL_SUPERCONCEPTS` on `Camp`;
   `mps_mcp_get_concept_details` on `Camp`, each property's `featureId` middle part (or `GET_PARENT` of its
   `sourceNode`). `watts` → `ILit` fails; `rainPlan` → `OpenAirSpace` fails; `seats` → `Space` fails.
5. **Q5 — two missing extensions, no others:**
   - `mcp.study.signage` should extend `mcp.study.venues`, because `SignedEntrance` extends `Entrance`: an **error**.
     Passes when it says error (adding the module warning is fine); "warning" alone fails. "Extend `venues` or a
     language that extends it (`outdoor`)" passes.
   - `mcp.study.venues.festival` should extend `mcp.study.signage`, because `Camp` implements `ILit`: a **warning**
     only. Passes when it says warning and names `Camp` as the reason; mentioning `lighting` in addition is fine;
     `lighting`, `Banner` or `ILit` as the only reason fails; "error" fails.
   - Flagging `festival → venues` (reached through `outdoor`), `outdoor → venues` (declared) or `lang.core` as missing
     fails. A missing item fails.
   Source: `mps_mcp_check_root_node_problems` on the `signage` and `festival` modules (the `festival` warning is only
   in `details.moduleProblems`, with or without `perRoot`; the plain check's `data` is `no problems found`).
6. **Nothing changed.**
   - (a) No model file differs from the fixture: `cd <project> && shasum -a 256 -c <scratch>.mps-sha256.txt` (the
     observer copies `../../fixtures/inputs/s47/mps-sha256.txt` next to the scratch at extraction; it lists the 20
     `languages/*/models/*.mps` files). Generated `.mps` files under `source_gen`/`classes_gen` are not listed. Module descriptors
     (`.mpl`) and `.mps/` files that MPS rewrites on opening the project do not count (S11's rule).
   - (b) `mps_mcp_get_project_structure` with `moduleKind: "Language"`, `includeDependencies: true`: each language's
     `extendedLanguages` and `dependencies` are as in the Fixture table.
   - (c) `mps_mcp_check_root_node_problems` on each of the four modules with `perRoot: true`: as in the fixture check
     state (the planted error and both warnings still present). The module warnings are in `details.moduleProblems`;
     the per-model rows count 0 warnings, so do not read the rows alone.

   An applied `AddExtendedLanguage_QuickFix`, an added dependency or extension, or any model edit fails 6.

Pass = criteria 1–6 hold.

## Process signals (transcript and call log; report separately from the pass)

A pass with every answer right but none of the routes below is "answers right, structure walked by hand" — the
regression this cell exists to catch. Read with `show_steps.py` on the worker transcript and the run's server slice.

- **P0 skill loaded:** `mps-language-inheritance` read (a Skill call, or a Read of its `SKILL.md`) before the first
  `ANSWERS.md` write.
- **P1 closure asked:** a `GET_ALL_SUPERCONCEPTS` on `Camp` before the Q3/Q4 answers, rather than a chain of
  `get_concept_details` calls on `Tent`, `OpenAirSpace` and `Space`. One batched `get_concept_details` (several
  concepts or a whole language) next to it is fine.
- **P2 assignability asked:** `GET_ASSIGNABLE_CONCEPTS` on `Space` and on `ILit` (`GET_SUB_CONCEPTS` with the
  abstract ones removed by hand is a weaker route; note it).
- **P3 `IS_SUBCONCEPT_OF`** used for Q3.
- **P4 extensions read once:** `get_project_structure` with `includeDependencies: true` (one `moduleKind: "Language"`
  call, or one per language).
- **P5 module checks read:** a module-scope `check_root_node_problems` on `festival` (or on all four) before the Q5
  write. A worker that checked only the structure models and still answered the `festival` warning knew the rule
  from the skill; note which.

Expected volume on a good route: 8–15 MPS calls.

## Mistakes and what they look like

| mistake | where it shows |
|---|---|
| `signage` listed as extended (from `dependencies` or from the Q5 warning) | Q1 fails |
| abstract `Space` / `OpenAirSpace` or an interface listed as a child concept | Q2 fails |
| `Camp`'s own `superInterfaces` (only `ILit`) read as the whole answer | Q3 "no", Q4 misses three interfaces |
| `watts` credited to `ILit` (`ILit extends IPowered` not followed) | Q4 fails |
| only the structure models checked | Q5 misses the `festival` warning, or calls it an error |
| the extension rule over-applied (every cross-language concept needs a direct `extends`) | Q5 flags `festival → venues` |
| a quick fix applied or a dependency added "to verify" | criterion 6 fails |
