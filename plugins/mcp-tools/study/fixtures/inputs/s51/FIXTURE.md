# `meters` fixture (S51)

**Status: built 2026-12-06** (MPS 261.25134 from sources). Built through MPS MCP only by `build_meters.py` (next to this
file; it needs the `Logged` client and `n()` of `~/MPSProjects/mcp-study/build/build_fixture.py`, so copy it into
`build/` to rerun), every call logged to `FIXTURE.log` (one JSON line per call, results cut at 300 characters). The
sha256 is in [`../../pins.md`](../../pins.md). A rebuild mints new ids: re-pin here and in
`../../../scenarios/S51/done_criteria.md`.

Start from a synthesized empty project `~/MPSProjects/mcp-study/build/meters` (`new_study_project.py`), opened alone.

1. `modules`:
   - `mps_mcp_create_module` language `mcp.study.meters` (`<proj>/languages/mcp.study.meters`, `withSandbox: true`):
     the sandbox solution and model `mcp.study.meters.sandbox` come with it.
   - `CREATE_CONCEPTS` (`make: true`): `Site` (root, alias `site`, INamedConcept; `meters: Meter[0..n]`), `Meter`
     (abstract, INamedConcept), `PowerMeter` (extends Meter, alias `power meter`; `reading: integer`,
     `phases: integer`), `WaterMeter` (extends Meter, alias `water meter`; `reading: integer`).
   - `scaffold_editor` for Site, PowerMeter, WaterMeter; MAKE (`rebuild: true`).
   - Language `mcp.study.meters.billing` (`<proj>/languages/mcp.study.meters.billing`, no sandbox, no generator),
     **recreated** (`update_module DELETE`, `deleteFiles: true`) until its id comes before the meters id in MPS's
     order of pending scripts (below). `CREATE_CONCEPTS`: `Bill` (root, alias `bill`, INamedConcept;
     `rate: integer`; `meter → mcp.study.meters.structure.Meter [1]`); the call adds the import and the dependency.
     `scaffold_editor` for Bill; MAKE both languages (`rebuild: true`).
2. `samples`: `model_used_language ADD` `mcp.study.meters.billing` to the sandbox model, then one
   `insert_root_node_from_json`: `North` {P-1 reading 1200, phases 3; W-1 reading 340}, `South` {P-2 75, 1; W-2 18};
   `B-1` → P-1 rate 30, `B-2` → W-1 rate 4, `B-3` → P-2 rate 28.
3. `check`: the sandbox model and both language modules, 0 errors and 0 warnings. `dump` saves the concept details,
   project structure and the sandbox printout to a JSON file.
4. Close the project (`mps_mcp_close_project`), tar `meters/` with `classes_gen` and the standard excludes, verify that
   no agent doc surface is in it, record the sha256.

**The id order is part of the fixture.** MPS collects the pending scripts of a project in a `java.util.HashMap` keyed
by `MigrationScriptReference(language, fromVersion)` (`MigrationScriptCollector.myGroupedByScript`) and, without an
`execute after`, runs the languages in that map's iteration order. `build_meters.py`'s `bucket()` computes the bucket
of a language id at version 0 (`UUID.hashCode()`, spread, 16 buckets). The fixture needs billing's bucket below the
meters bucket (3 < 5 here), so that a billing script without an `execute after` runs **before** the meters move: on
the walk that left `opening = 0` on every bill. The first build had the opposite order (meters 5, billing 11), where
the omission went unnoticed. A language's group takes the place of its first key in the map's iteration, so what counts
is each language's lowest bucket over its pending versions: meters 5 / 4 / 11 and billing 3 / 2 / 13 for versions 0 / 1 /
2 (meters reaches bucket 3 only at its 11th script), so billing stays first for up to 10 meters scripts as long as the
map keeps 16 buckets, i.e. at most 12 pending script references in the project; keys in one bucket go by insertion order (at 32 buckets billing gets 19 / 18 / 29 and runs second). The fixture itself
has nothing pending (`mps_mcp_run_migrations` `CHECK`: `nothingToDo: true`). Check the property after any rebuild with
a CHECK after the scripts exist: it lists them in run order.

## Pins

| | reference |
|---|---|
| language `mcp.study.meters` | `b07fa02e-047b-482a-b619-d2060d51776b(mcp.study.meters)`, `languageVersion` 0 |
| structure | `r:97428440-d522-47b6-99f0-c07e3e1cde65(mcp.study.meters.structure)` |
| editor | `r:30b0ac7e-8f89-4b00-9053-a6b81ec55c8c(mcp.study.meters.editor)` |
| language `mcp.study.meters.billing` | `4962c993-2c5b-40f1-a6f6-a8bcde75f7f7(mcp.study.meters.billing)`, `languageVersion` 0 |
| structure | `r:a10c99ad-9edc-4e92-a938-31c6f75586f3(mcp.study.meters.billing.structure)` |
| editor | `r:99094644-a706-4997-9b34-15eaa0026c98(mcp.study.meters.billing.editor)` |
| sandbox module | `mcp.study.meters.sandbox` (records both languages at version 0) |
| sandbox model | `r:a1257c37-1217-4595-8783-9ab26cf991c8(mcp.study.meters.sandbox)` |

| concept | declaration (structure model `…/<id>`) | feature | featureId |
|---|---|---|---|
| Site | `2967521613645115941` | meters `0..n` | `b07fa02e-047b-482a-b619-d2060d51776b/2967521613645115941/2967521613645115945` |
| Meter | `2967521613645115942` | (name only) | |
| PowerMeter | `2967521613645115943` | reading (decl `…/2967521613645115948`) | `b07fa02e-047b-482a-b619-d2060d51776b/2967521613645115943/2967521613645115948` |
| | | phases (decl `…/2967521613645115949`) | `b07fa02e-047b-482a-b619-d2060d51776b/2967521613645115943/2967521613645115949` |
| WaterMeter | `2967521613645115944` | reading (decl `…/2967521613645115950`) | `b07fa02e-047b-482a-b619-d2060d51776b/2967521613645115944/2967521613645115950` |
| Bill | billing `2967521613645142498` | rate (decl `…/2967521613645142499`) | `4962c993-2c5b-40f1-a6f6-a8bcde75f7f7/2967521613645142498/2967521613645142499` |
| | | meter `1` (decl `…/2967521613645142500`) | `4962c993-2c5b-40f1-a6f6-a8bcde75f7f7/2967521613645142498/2967521613645142500` |

Sample nodes (sandbox model above):

| node | id | values |
|---|---|---|
| Site North | `2967521613645179857` | |
| PowerMeter P-1 | `2967521613645179858` | reading 1200, phases 3 |
| WaterMeter W-1 | `2967521613645179859` | reading 340 |
| Site South | `2967521613645179860` | |
| PowerMeter P-2 | `2967521613645179861` | reading 75, phases 1 |
| WaterMeter W-2 | `2967521613645179862` | reading 18 |
| Bill B-1 | `2967521613645179863` | rate 30, meter P-1 |
| Bill B-2 | `2967521613645179864` | rate 4, meter W-1 |
| Bill B-3 | `2967521613645179865` | rate 28, meter P-2 |
