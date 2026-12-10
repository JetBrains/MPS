# `recipes-xmodel` fixture (S53)

**Status: built 2026-12-06** (sha256 `3740034f492fe88518114d218856968ac68f7db53d04472185d0e1636b0e5a20`, pinned in
[`../../pins.md`](../../pins.md)). The design is `~/MPSProjects/mcp-study/notes/g15-crossmodel-proposal.md` §2; the walk
that shaped it is §3 there. The fixture is built through MPS MCP only, by `build_recipes_xmodel.py` (next to this
file), which reuses the client of `../s51r2/build_meters_r1.py` and logs every call to `FIXTURE.log`.

`recipes-xmodel` is `recipes-gen` (S18/S19/S22/S50) with a generator that is ready for cross-model use and nothing
broken:
- the mapping label `recipeClass` (Recipe → ClassConcept) in `main`, set on the `map Recipe` root rule;
- a root template `CookbookMenu` (package `mcp.study.generated`, `$PROPERTY$` name = `node.name + "Menu"`) whose
  `recipes()` returns `new Class<?>[]{ $LOOP$[node.recipes] $REF$[Object].class }`, the `$REF$` being
  `genContext.get output recipeClass for (node.recipe)`, and a root rule `map Cookbook` → `CookbookMenu`;
- the samples Cookbook `Weeknight Basics` renamed `WeeknightBasics` (a name with a space is no Java identifier);
- the kitchen made with the default plan: `source_gen/mcp/study/generated/` holds `Crepes.java` (`PORTIONS = 4`),
  `Omelette.java` (1), `Pancakes.java` (2) and `WeeknightBasicsMenu.java`
  (`return new Class<?>[]{Crepes.class, Pancakes.class, Omelette.class};`); no checkpoint file under `solutions/`,
  no `export_gen`.

The new node ids are pinned in `../../../scenarios/S53/done_criteria.md`; the printouts of the generator, structure
and samples models are in `~/MPSProjects/mcp-study/notes/g15-fixture-dump.json`. Every `recipes*` module and model id
is kept, so never open it next to another `recipes*` copy (D80).

## Recipe

The `generator` and `samples` steps are not idempotent: after a failure close the project, **restart MPS first**, and
only then unpack a fresh copy. (Unpacking before the restart let MPS save the closed copy's in-memory model over the
fresh files once, leaving a second `recipeClass` label.) `make`, `check` and `dump` may be repeated.

1. Check `shasum -a 256 ~/MPSProjects/mcp-study/fixtures/recipes-gen.tar.gz` against its pin (`e9fd6258…`).
2. `scripts/mps_control.sh restart ~/MPSProjects/mcp-study/workspace/harness`, then

   ```
   rm -rf ~/MPSProjects/mcp-study/build/recipes-xmodel && mkdir -p ~/MPSProjects/mcp-study/build/recipes-xmodel
   tar -xzf ~/MPSProjects/mcp-study/fixtures/recipes-gen.tar.gz -C ~/MPSProjects/mcp-study/build/recipes-xmodel --strip-components=1
   scripts/mps_control.sh open ~/MPSProjects/mcp-study/build/recipes-xmodel
   ```

   Besides it only the study `harness` and projects outside `~/MPSProjects/mcp-study/` may be open; `alone()` refuses
   anything else.
3. Export `MPS_MCP_URL` (`scripts/mps_control.sh url`), move an old `FIXTURE.log` aside, and run in order:
   `build_recipes_xmodel.py generator FIXTURE.log`, `samples`, `make`, `check`, then
   `dump FIXTURE.log ~/MPSProjects/mcp-study/notes/g15-fixture-dump.json`.
   - `generator` writes the label, the template and its macros, and the rule, then checks the generator model clean
     and its printout (one label, the two `Cookbook` references, one lookup) and that `map Recipe` carries the label.
   - `make` MAKEs the language, the generator and `mcp.study.kitchen` with `rebuild: true`, checks the four Java files
     and that no checkpoint index or `export_gen` exists under `solutions/` (the language's own aspect models carry
     MPS's checkpoints; they are not counted), and drops the transient models.
   - `check` repeats the generator check, checks the three modules clean (perRoot), and that `PLAN` on the samples
     model is `DEFAULT`.
4. `mps_mcp_close_project`, then

   ```
   cd ~/MPSProjects/mcp-study/build && tar -czf ~/MPSProjects/mcp-study/fixtures/recipes-xmodel.tar.gz recipes-xmodel
   ```

   with `classes_gen` and `source_gen` included, and no `.agents`, `.claude`, `AGENTS.md` or `CLAUDE.md` (the run
   installs the catalog). Record the sha256 in `../../pins.md` and re-pin `S53/done_criteria.md`: the template's
   node ids are minted on every build.

The 2026-12-06 build needed two fixes to the builder on the way (batch triplets as real arrays; the printout checks
skip the `#` header lines and the language's own checkpoints); the logged build is the third attempt, from a fresh
copy after a restart, with `generator` re-verified read-only after its check was corrected (`FIXTURE.log`).
