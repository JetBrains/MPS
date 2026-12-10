# `recipes-tools` fixture (S58)

**Status: built 2026-12-07** by the observer on MPS 261.25134 from sources, through MPS MCP only, as a delta on the
`recipes-gen` tarball (unchanged; every `recipes*` id holds here too). The calls of the delta are in `FIXTURE.log` (one
JSON line per call, results cut at 300 characters, no `projectPath`). Tarball
`~/MPSProjects/mcp-study/fixtures/recipes-tools.tar.gz`, sha256
`9049a6da7e985bbc287e0715d51cea5f1e20d3982c192ca5bd0f8c8352e87a17` (also in [`../../pins.md`](../../pins.md)), with the
`source_gen` and `classes_gen` of `recipes-gen` (lesson 61) and the `source_gen` of `mcp.study.kitchen.tools`, which has
**no `classes_gen`** (it was compiled outside MPS). A rebuild mints new ids for the new module, model and class: re-pin
`pins.json` here and `../../../scenarios/S58/done_criteria.md`.

Recipe (`build_recipes_tools.py` uses the `Client` of `../s51r2/build_meters_r1.py`):

1. Extract `recipes-gen.tar.gz` into a fresh `~/MPSProjects/mcp-study/build/`, rename the folder `recipes-tools`, open it
   with no other `recipes*` copy open (D80).
2. `build_recipes_tools.py tools <log>`: the solution `mcp.study.kitchen.tools` (`create_module`, new id), its model
   `mcp.study.kitchen.tools.report`, the class `PantryReport` (package `mcp.study.kitchen.tools.report`) parsed from Java,
   and `lib/pantry-stock.jar` built with `jar --no-manifest`, holding only `mcp/study/pantry/stock.properties`
   (`flour=500`, `eggs=12`, `milk=2`; jar sha256 `7146e004b0ec9114f95b2969ec73f2b297a4c07376b4dc5e3a9649a5ece410dc`).
3. `facet`: one `update_module_facet` `java` with the whole memento below; no warning.
4. `make`: MAKE the solution (`rebuild: true`): `PantryReport.java` generated, no `classes_gen`; a run configuration for
   `PantryReport` is refused with `compileInMPS=false` (and none is created).
5. `check`, `dump <out.json>` (pins), close the project, tar `recipes-tools/` with the standard excludes
   (`COPYFILE_DISABLE=1`), record the sha256.

## Pins (`pins.json`)

- `mcp.study.kitchen.tools` `3dc47bef-7f9f-4325-bb83-fb28fa3f1a73`, model
  `r:1db5b8f8-5b13-4008-ac69-81cdebffcdc9(mcp.study.kitchen.tools.report)`, `PantryReport`
  `…/6659155156516680248`; dependency JDK only; used languages `lang.core`, `lang.traceable`, `baseLanguage`.
- Its Java facet in the fixture:
  `{"properties":{"compile":"ext","classes":"mps","ext":"no","languageLevel":"JAVA_9"},"children":[{"type":"classes","properties":{"generated":"true","path":"${module}/classes_gen"}},{"type":"library","properties":{"location":"${module}/lib/pantry-stock.jar"}}]}`.
  The expected final facet differs only in `compile: mps`. `JAVA_9` is the default under neither compile mode
  (`JAVA_8` for `mps`, `JAVA_10` otherwise), so a dropped level changes the effective one.
- The facets of `mcp.study.kitchen`, `mcp.study.recipes` and `mcp.study.recipes.generator` as in `recipes-gen`
  (`pins.json` `fixtureFacets`); root counts of all ten models; `PantryReport` PLAIN TEXT.
- The class file after a correct run: `solutions/mcp.study.kitchen.tools/classes_gen/mcp/study/kitchen/tools/report/PantryReport.class`;
  the run prints `flour 500 g, eggs 12, milk 2 l`, or `stock: missing` when the jar is not on the classpath.

## Check script (not part of the fixture)

`structure_check.py <project>`: criteria 1–3 of S58 against `pins.json` (`expectedFacets`), read-only.
