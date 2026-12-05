# `venues` fixture (S47)

**Status: built 2026-12-05.** Built through MPS MCP only by `build_venues.py` (next to this file; it needs the
`Logged` client of `~/MPSProjects/mcp-study/build/build_fixture.py`, so copy it into `build/` to rerun), every call logged to
`FIXTURE.log` (one JSON line per call, results cut at 300 characters). Fill *Pins* and record the sha256 in
[`../../pins.md`](../../pins.md). A rebuild mints new ids: re-pin here and in `../../../scenarios/S47/done_criteria.md`.

Start from a synthesized empty project `~/MPSProjects/mcp-study/build/venues`, opened alone.

1. `modules`: `mps_mcp_create_module` languages `mcp.study.venues`, `mcp.study.venues.outdoor`, `mcp.study.signage`,
   `mcp.study.venues.festival` (`<proj>/languages/<name>`, no sandbox, no generator). `mps_mcp_module_dependency`
   `ADD`: `outdoor → venues` scope `Extends`; `festival → outdoor` `Extends`; `signage → venues` `Default`;
   `festival → signage` `Default`. **No** `signage → venues` and **no** `festival → signage` extension: those are the
   two planted problems.
2. `concepts`: `mps_mcp_alter_structure` `CREATE_CONCEPTS` (`make: true`) per language, in this order:
   - venues: `Venue` (root, alias `venue`, INamedConcept; `spaces: Space[0..n]`, `entrances: Entrance[0..n]`),
     `Space` (abstract; INamedConcept, ICapacity), `Hall` and `Stage` (extend Space), `Entrance` (INamedConcept);
     interface `ICapacity` (`seats: integer`).
   - outdoor: `OpenAirSpace` (abstract, extends `mcp.study.venues.structure.Space`, implements IWeatherExposed),
     `Lawn`, `Tent` (`poles: integer`), both extend OpenAirSpace; interface `IWeatherExposed` (`rainPlan: string`).
   - signage: `Banner` (INamedConcept, ILit), `SignedEntrance` (extends `mcp.study.venues.structure.Entrance`;
     `sign: string`); interfaces `IPowered` (`watts: integer`), `ILit` (extends IPowered; `lumens: integer`).
   - festival: `Festival` (root, alias `festival`, extends `mcp.study.venues.structure.Venue`;
     `lighting: mcp.study.signage.structure.ILit[0..n]`), `Camp` (extends `mcp.study.venues.outdoor.structure.Tent`,
     implements `mcp.study.signage.structure.ILit`; `pitches: integer`).

   Since D225 was fixed (after this build), `CREATE_CONCEPTS` wires these itself: it imports the structure models and,
   for `SignedEntrance`, makes `signage` extend `venues` (`addedExtendedLanguages`), which removes the first planted
   problem. On a replay, restore it right after the signage call: `mps_mcp_module_dependency` `DELETE` `signage →
   venues` (it removes the extension and the Default dependency), then `ADD` `signage → venues` scope `Default`. The
   `festival → signage` extension is only warned about (`warnings`), so the second planted problem stays.
3. `imports`: this build ran before D225 was fixed, when `CREATE_CONCEPTS` imported nothing; on a replay the imports
   already exist and the calls report them as `alreadyPresent`. Keep the calls anyway: the `festival` one also gives
   `festival` the Default dependency on `venues` that the pins record. `mps_mcp_model_dependency` `ADD`:
   `outdoor.structure → venues.structure`; `signage.structure → venues.structure`; `festival.structure →
   venues.structure, outdoor.structure, signage.structure` (this adds the `festival → venues` Default dependency).
   Then `MAKE` all four modules with `rebuild: true`.
4. `check` / `dump`: module checks; expected state in `../../../scenarios/S47/done_criteria.md` (Fixture). `dump`
   saves the full outputs to a JSON file.
5. Close the project (`mps_mcp_close_project`), tar `venues/` with `classes_gen` and the standard excludes, verify no
   doc surface, record the sha256.

## Pins

Built 2026-12-05 by the observer on MPS 261.25134 from sources. Module and concept ids are the tables in
`../../../scenarios/S47/done_criteria.md` (Fixture).

- modules: `016fae03-a58d-47fe-a028-bbcfe4d20f95(mcp.study.venues)`, `4f308029-9140-4d42-8dd6-4bcc12d9a024(mcp.study.venues.outdoor)`,
  `9af4afce-de92-4caa-bd6e-0895978e6100(mcp.study.signage)`, `b16357f0-a544-4d7b-9c0d-bcfeda627157(mcp.study.venues.festival)`
- structure models: `r:376a2fd3-c441-45ca-a4a6-b9f050eae20f(mcp.study.venues.structure)`,
  `r:be7313bc-eba9-4800-bdf3-d96925dac98e(mcp.study.venues.outdoor.structure)`,
  `r:b4bf402b-5065-49ff-a639-743af41933bb(mcp.study.signage.structure)`,
  `r:d2bc4ad7-44e7-4d98-80e1-2aefdf34e919(mcp.study.venues.festival.structure)`
- `mps-sha256.txt` (next to this file): sha256 of the 20 `languages/*/models/*.mps` files of the tarred project, relative paths; the
  observer copies it next to each scratch as `<scratch>.mps-sha256.txt` for criterion 6.

Tarball sha256 `04c96057…` (full value in `../../pins.md`). The build directory, `venues-check.json` (full check outputs) and
`venues-preimport-check.txt` are archived at `~/MPSProjects/mcp-study/archive/fixtures/build-venues-2026-12-05/`.
