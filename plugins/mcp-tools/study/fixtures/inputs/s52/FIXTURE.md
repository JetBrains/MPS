# `meters-r2` fixture (S52)

**Status: built 2026-12-06** (pinned below; a prototype was built and walked first). The design is in
`~/MPSProjects/mcp-study/notes/g29-release3-proposal.md` §4, and the walk results are in §13. The fixture is built
through MPS MCP only, by `build_meters_r2.py` (next to this file). That script reuses the client and helpers of
`../s51r2/build_meters_r1.py` and logs every call to `FIXTURE.log`.

`meters-r2` is the `meters-r1` tarball (`../s51r2/FIXTURE.md`) with three things added:
- S51 revision 2's reference solution (release 2);
- a customer solution **inside the project**, left on release 1;
- release 2's `MigrationTestCase`.

It is a single tarball. The customer lives in the project, so there is no id pair to keep together. Every `meters-r1`
id is kept; the ids release 2 mints are pinned below.

The steps create and rename things, so they are not idempotent. Every step stops with a non-zero exit when its own
check fails. After a failure, close the project and start again from step 1. Only `check`, `order` and `dump` are
read-only and safe to repeat.

1. **Unpack and open.** Check `shasum -a 256 ~/MPSProjects/mcp-study/fixtures/meters-r1.tar.gz` against its pin in
   [`../../pins.md`](../../pins.md) (`e75636b1…`). Then:

   ```
   rm -rf ~/MPSProjects/mcp-study/build/meters-r2 && mkdir -p ~/MPSProjects/mcp-study/build/meters-r2
   tar -xzf ~/MPSProjects/mcp-study/fixtures/meters-r1.tar.gz -C ~/MPSProjects/mcp-study/build/meters-r2 --strip-components=1
   ```

   **Restart MPS** with `scripts/mps_control.sh restart <harness>`, then `open` the copy. D80: a same-id copy opened
   earlier in this MPS keeps serving a stale runtime until the next MAKE. Besides `meters-r2`, only the study
   `harness` and projects outside `~/MPSProjects/mcp-study/` may be open; `alone()` refuses anything else.
2. **Prepare the session.**
   - Export `MPS_MCP_URL` with the URL that `scripts/mps_control.sh url` prints. The builder's default port is not the
     running one.
   - Move an old `FIXTURE.log` aside, because the client appends to it.
3. **`order`** (stable ids): billing's lowest bucket (versions 0..2) is below the meters one (versions 0..5).
4. **`customer`** creates solution `mcp.study.meters.customer` with model `mcp.study.meters.customer.sites`. The
   nodes are written in release 1's shape:
   - site `Old Town`, `location="9 Old Lane"`;
   - `P-9`: `reading` 610 on `PowerMeter`, phases 1, tariff FLAT;
   - `P-10`: reading 5, phases 1, DAY;
   - `P-11`: reading 7, phases 1, no tariff;
   - bill `B-9`: rate 25, meter P-9.

   The step checks the printout, then the stamps meters 1 / billing 0. A module created in the languages' own project
   gets them at creation. Only if it did not, an `APPLY` scoped to the customer writes them; that `APPLY` must apply
   nothing, end `FINISHED` or `NOTHING_TO_DO`, and plan no stale runtime (`planned.runtimeProblems`).
5. **`release2`** writes S51 revision 2's reference solution, checking each part as it goes:
   - **Reading.** `PowerMeter.reading` and `WaterMeter.reading` are deprecated (build `2.0`, comment
     `use Meter.reading`) and renamed `reading_old`. `Meter.reading: integer` and `Bill.opening: integer` are added,
     then a MAKE.
   - **Editors.** The two `reading` editor cells are re-pointed to `Meter.reading` (exactly two). An `opening:` cell
     pair goes into the Bill editor. MAKE.
   - **`PullUpReading`.** A `PureMigrationScript` with `fromVersion` 1 and two `MoveProperty` parts
     `reading_old` → `Meter.reading`. The ids are not set, as an agent writes it.
   - **`FillOpening`.** A new model `mcp.study.meters.billing.migration` (imports: both structures and
     `mcp.study.meters.migration`) holds a `MigrationScript` with `fromVersion` 0. Its body is
     `foreach bill in model.nodes(Bill) { bill.opening = bill.meter.reading; }`, and it is `execute after`
     `PullUpReading`.
   - **`MoveAddress`.** It is repaired ("Add Ids", then `MakeUndirect` on `fromNode`), and `Site.address_old` is deleted.
   - **`Device`.** An abstract `Device {serial: string}` (short description `anything with a serial number`) becomes
     `Meter`'s superconcept.
   - **`DiscontinueFlat`.** A `MigrationScript` with `fromVersion` 2 and the body
     `foreach pm in model.nodes(PowerMeter) { if (pm.tariff.is(FLAT)) pm.tariff = Tariff.NIGHT; }`, `FLAT` typed.
   - **Build.** `SYNC_VERSION` (meters 3, billing 1), then MAKE. After it, `Meter` inherits `Device.serial`, and both
     migration models have 0 errors.
6. **`apply2`** refuses a sandbox whose stamps are not 1 / 0. It then runs an `APPLY` scoped to the sandbox, which must apply exactly billing 0, meters 1 and meters 2. The
   stamps afterwards are sandbox 3 / 1, with the customer still at 1 / 0. Then it sets the serials: P-1 `sn-1`,
   W-1 `sn-2`. The checked sandbox:
   - readings P-1 1200, W-1 340, P-2 75, W-2 18, with no `reading_old`;
   - tariffs P-1 NIGHT, P-2 DAY;
   - openings 1200 / 340 / 75.
7. **`tests`** builds the migration test:
   - Solution `mcp.study.meters.tests`, model `@tests`, and `ReadingUpgrade`, migrations `PullUpReading` and
     `FillOpening`.
   - Inputs in release 1's shape: site `T` with `TP` (reading_old 500, phases 3) and `TW` (reading_old 20); bills
     `TB1` (rate 10 → TP) and `TB2` (rate 2 → TW).
   - The outputs come from `GenerateOutput`, run after the release's MAKE and before the test module's MAKE, and are checked: readings 500 / 20 and
     openings 500 / 20.
   - Then MAKE of the test module, and its stamps must be 3 / 1; the same stamp `APPLY` as in step 4 writes them if
     needed.
   - One run through a throwaway run configuration must give exit 0, with `test_ReadingUpgrade` finished and no
     failure.
8. **`check`**:
   - 0 errors and only deprecated-usage warnings in the sandbox, both languages, the customer and the tests.
   - The customer still holds release 1's data: `reading_old` 610 / 5 / 7, FLAT, no `reading`, `opening` or
     `serial` value.
   - `CHECK` lists the customer alone as pending, with the scripts **in this order**: meters 1, billing 0, meters 2.
     The order is what verifies the `execute after`.
9. **`dump FIXTURE.log ~/MPSProjects/mcp-study/build/meters-r2-dump.json`** for the pins. Then close `meters-r2` and
   tar it. Define `TAR_EXCLUDES` first, as in `../../../instructions/fixtures.md`:

   ```
   COPYFILE_DISABLE=1 tar -czf ~/MPSProjects/mcp-study/fixtures/meters-r2.tar.gz "${TAR_EXCLUDES[@]}" \
     -C ~/MPSProjects/mcp-study/build meters-r2
   ```

   This keeps `classes_gen`. Then:
   - `tar -tzf … | grep -E '\.agents/|\.claude/|AGENTS\.md|CLAUDE\.md|\.run/|runConfigurations|/\._'` must print nothing.
     This covers no agent doc surface, no shipped run configuration and no AppleDouble files.
   - Record the sha256 in [`../../pins.md`](../../pins.md) and add the `meters-r2` row to
     `../../../instructions/fixtures.md`.

## Pins

Built 2026-12-06 after an MPS restart. `FIXTURE.log` has 115 calls and 0 failed. The dump is
`~/MPSProjects/mcp-study/build/meters-r2-dump.json`. The sha256 `3801dbc5…` is in `../../pins.md`.

Every `meters-r1` pin of `../s51r2/FIXTURE.md` stands (module, model and node ids), except what release 2 changes:

| | reference / value |
|---|---|
| versions | meters `languageVersion` 3, billing 1; stamps: sandbox 3 / 1, tests 3 / 1, customer 1 / 0 |
| `PowerMeter.reading_old`, `WaterMeter.reading_old` | the old `reading` declarations, renamed and deprecated (`2.0`, `use Meter.reading`): `…structure/2967521613645115948`, `…/2967521613645115950` |
| `Meter.reading` | `…structure/7072586807549512315` (featureId `b07fa02e-…/2967521613645115942/7072586807549512315`) |
| `Bill.opening` | `r:a10c99ad-9edc-4e92-a938-31c6f75586f3(mcp.study.meters.billing.structure)/7072586807549512318` |
| `Device` / `Device.serial` | `…structure/7072586807549741684` / `…/7072586807549741685` (abstract; `Meter` extends it) |
| `mcp.study.meters.migration` | `MoveAddress` `…/4478311653426256865` (repaired: `ReflectionNodeReference` + ids); `PullUpReading` `…/7072586807549740530` (`fromVersion` 1, ids not set); `DiscontinueFlat` `…/7072586807549741690` (`fromVersion` 2, typed `FLAT`) |
| `mcp.study.meters.billing.migration` | `r:5d61b1f0-a4b8-4d17-b3dd-e8b54a1e067b`; `FillOpening` `…/7072586807549740548` (`fromVersion` 0, `execute after` `PullUpReading`) |
| sandbox | P-1 1200 / 3 / NIGHT / `serial="sn-1"`, W-1 340 / `sn-2`, P-2 75 / 1 / DAY, W-2 18; B-1, B-2, B-3 openings 1200, 340, 75 |
| customer | module `48ae3fd0-ad33-421e-90e7-77bc6966c2fe(mcp.study.meters.customer)`, model `r:62e2d26d-c4cf-4d7a-9089-4d22cfb636af(mcp.study.meters.customer.sites)`: `Old Town` `…/7072586807549512292` (`location="9 Old Lane"`); P-9 `…/7072586807549512293` (`reading_old` 610, FLAT), P-10 `…/…294` (5, DAY), P-11 `…/…295` (7, unset), B-9 `…/…296` (rate 25 → P-9) |
| tests | module `718e740f-ec88-4e93-8d66-654efcc47765(mcp.study.meters.tests)`, model `r:004fa7fe-9e65-4813-b977-f176e1a9c56c(mcp.study.meters.tests@tests)`; `ReadingUpgrade` `…/7072586807549863440` (inputs TP 500 / TW 20 in `reading_old`, TB1 / TB2; outputs read 500 / 20, openings 500 / 20) |
| CHECK | pending: the customer only, with meters 1 (`PullUpReading`), billing 0 (`FillOpening`) and meters 2 (`DiscontinueFlat`), in that order |
