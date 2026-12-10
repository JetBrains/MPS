# `meters-r1` and `meters-customer` fixtures (S51 revision 2)

**Status: built 2026-12-06** as the pinned pair below (MPS 261.25134 from sources; a prototype pair was built and
walked first, see `~/MPSProjects/mcp-study/notes/g13-close-proposal.md` §13). Built through MPS MCP only by `build_meters_r1.py` (next to
this file), every call logged to `FIXTURE.log`. The two tarballs are a **pair**: the customer solution works only with
the language ids of the `meters-r1` it was built against. Record both sha256s together in
[`../../pins.md`](../../pins.md). A rebuild of `meters` itself mints new ids: then rebuild both and re-pin here and in
`../../../scenarios/S51/done_criteria.md`.

`meters-r1` is derived from the `meters` tarball (`../s51/FIXTURE.md`) and keeps all of its ids: the frozen S51 pins
stand, except the meters `languageVersion` (1 here) and what release 1 adds.

1. `rm -rf ~/MPSProjects/mcp-study/build/meters-r1 && mkdir -p …/meters-r1 && tar -xzf …/fixtures/meters.tar.gz -C …/meters-r1
   --strip-components=1`, then open it **alone** (`mps_control.sh open`; close every other project first).
2. `python3 build_meters_r1.py guard FIXTURE.log`: the running MPS must open a second project in a new window
   (`confirmOpenNewProject2` = 0); otherwise set it first. Then `order`: billing's bucket below the meters one.
3. `v0`: the `Tariff` enum `{STANDARD (default), DAY, NIGHT, FLAT}`, `PowerMeter.tariff`, `Site.address: string`,
   MAKE, sandbox values (P-1 FLAT, P-2 DAY, North `1 North Road`, South `2 South Street`).
4. `python3 ../../../scripts/new_study_project.py --dir ~/MPSProjects/mcp-study/build/meters-customer`, open it next to
   meters-r1, then `customer`: solution `mcp.study.meters.customer`, model `mcp.study.meters.customer.sites` with site
   `Old Town` (address `9 Old Lane`, power meter `P-9` with the old `reading` 610 and tariff FLAT) and bill `B-9`
   (rate 25, meter P-9); an APPLY writes its stamps; the step checks meters 0 / billing 0.
5. Close `meters-customer` (`mps_mcp_close_project`), then `cd …/meters-customer/solutions && COPYFILE_DISABLE=1 tar
   -czf …/fixtures/meters-customer.tar.gz mcp.study.meters.customer` (the solution folder alone; no AppleDouble
   `._*` files, which the probe refuses).
6. `release1` (meters-r1 must be the only open project again): `Site.address` deprecated (`build 1.0`, comment
   `use location`) and renamed `address_old`, `Site.location: string`, a `location:` cell pair in the Site editor,
   `MoveAddress` (`PureMigrationScript`, `fromVersion` 0, one `MoveProperty` `address_old` → `location`, ids **not**
   set, as an agent writes it), SYNC_VERSION 1, MAKE, APPLY on the sandbox (stamp 1, addresses in `location`).
7. `check` (0 errors; only deprecated-usage warnings), `dump FIXTURE.log meters-r1-dump.json` for the pins.
8. Close meters-r1, tar `meters-r1/` (with `COPYFILE_DISABLE=1`) with `classes_gen` and the standard excludes (`../../../instructions/fixtures.md`),
   verify no agent doc surface, record both sha256s as a pair.

Every step stops with a non-zero exit when its own check fails; after a failure, close both projects in MPS, then start again from step 1
with `rm -rf …/build/meters-r1 …/build/meters-customer` (the steps rename and create things and are not idempotent, and
`new_study_project.py` refuses a non-empty directory).

## Pins

Built 2026-12-06 (`FIXTURE.log`, 0 failed calls; dump `~/MPSProjects/mcp-study/build/meters-r1-dump.json`). Sha256s
in `../../pins.md` as a pair: `meters-r1` `e75636b1…`, `meters-customer` `fae0d20c…`.

`meters-r1`: every `meters` pin of `../s51/FIXTURE.md` stands (same module, model and node ids), plus:

| | reference / value |
|---|---|
| `mcp.study.meters` | `languageVersion` 1; sandbox stamps meters 1, billing 0 |
| `mcp.study.meters.migration` | `r:bf270e21-1990-4c81-937d-5d65129a9e55`; `MoveAddress` `…/4478311653426256865` (`PureMigrationScript`, `fromVersion` 0, `fromNode` → `address_old`, `toNode` → `location`, `MoveProperty` with ids unset) |
| `Site.address_old` (deprecated `1.0`, `use location`) | decl `…structure/4478311653426197992`, featureId `b07fa02e-047b-482a-b619-d2060d51776b/2967521613645115941/4478311653426197992` |
| `Site.location` | decl `…structure/4478311653426234786`, featureId `…/2967521613645115941/4478311653426234786` |
| `PowerMeter.tariff` | decl `…structure/4478311653426197989`, featureId `…/2967521613645115943/4478311653426197989`; enum `Tariff {STANDARD (default), DAY, NIGHT, FLAT}` |
| sandbox | North `location="1 North Road"`, P-1 1200 / 3 / FLAT, W-1 340; South `location="2 South Street"`, P-2 75 / 1 / DAY, W-2 18; B-1 (P-1, 30), B-2 (W-1, 4), B-3 (P-2, 28) |

`meters-customer` (the folder `mcp.study.meters.customer/` alone): module `4be88935-2fcf-4710-89ce-26d4af63de50(mcp.study.meters.customer)`,
model `r:1b61d3f3-7f67-46b1-9c9d-f989deb37d52(mcp.study.meters.customer.sites)`, stamps meters 0, billing 0; `Old Town`
`…/4478311653426234770` (`address="9 Old Lane"`, `P-9` with the old `reading` 610, phases 1, tariff FLAT), `B-9` (rate 25,
meter P-9). Expected after the probe's upgrade: `location="9 Old Lane"`, no `address_old` value, P-9 `reading` 610 on
`Meter`, tariff NIGHT, `B-9.opening` 610.
