# Build-Script Synchronization After Module Dependency Changes

The build scripts of MPS itself are `BuildProject` roots in the model `jetbrains.mps.ide.build` of the solution `jetbrains.mps.ide.build` (`plugins/mps-build/solutions/mpsBuild`). Every MPS module that ships or is tested is declared there, and each declaration repeats the dependencies of the module's descriptor. When a descriptor changes and the declaration does not, the build script is wrong even though the module itself checks clean, and the generated Ant scripts under `build/` are stale.

Load `mps-build-language` before editing a build script, and `mps-distribution-build` when a module or plugin is added to or removed from the distribution.

## When to run this

Pass `projectPath="<worktreePath>"` (`references/worktrees.md`) on every `mps_mcp_*` call below. Run this procedure after any change that affects module dependencies or test-module registration, whether made by you or by a tool on your behalf:

- a dependency, used language, used devkit, extended language, or runtime solution added to or removed from a module (`mps_mcp_module_dependency`, `mps_mcp_update_module`, or a model-level import that added a module dependency);
- a library jar or Java source root added to or removed from a module;
- a module or `@tests` model created, renamed, moved, or deleted, including a test module created for the fix.

Run it once after the dependency changes are complete and before the Phase 6 local validation gate (`references/local-tests.md`), and again if later changes touch dependencies.

## 1. Check the build model

```
mps_mcp_check_root_node_problems
  nodeReference: r:874d959d-e3b4-4d04-b931-ca849af130dd(jetbrains.mps.ide.build)
  perRoot: true
```

One call checks every build script. Read the rows with `errors > 0`. Warnings and `info` items that were there before your change (compare with the base when unsure) are not part of this task; do not fix them here.

The out-of-sync signature is an error on a module declaration (`BuildMps_Solution`, `BuildMps_Language`, `BuildMps_Generator`) reported by the rule `check_ModulesImport`:

```
Error: dependencies should be extracted into build script: <module name>
```

`<module name>` is the dependency that the descriptor has and the declaration lacks. The row's `node` is the module declaration and its `root` is the build script that declares it, for example the `mpsTesting` script for `jetbrains.mps.baseLanguage.unitTest.platform`. A module that is not declared in any build script produces no error here; see step 3.

## 2. Repair

**Preferred: Reload Modules From Disk.** The problem report carries no `quickFixes` entry for this error; the fix is the intention that `mps_mcp_list_node_intentions` lists on the module declaration, whose target is the enclosing `BuildProject`:

```
mps_mcp_apply_intention
  nodeReference: <the BuildProject root reported in step 1>
  intentionId:   jetbrains.mps.build.mps.intentions.ReloadModulesFromDisk_Intention
```

It re-reads the descriptors of all modules declared in that script and rewrites their dependencies. Then repeat step 1. When several interdependent modules changed, the first pass may leave the same kind of error on other modules: apply it again until the error count stops changing. Apply it to each build script that reported the error.

The intention reloads every module of the script, so it may also correct declarations that were already out of sync before your change. Do not revert those; tell the user which unrelated modules changed.

**Fallback: update the build script by hand** when the intention is unavailable, fails, or leaves the error in place. Add the missing dependency to the module declaration's `dependencies` as a `BuildMps_ExtractedModuleDependency` wrapping a dependency on the build-script declaration of the named module; remove entries for dependencies that the descriptor no longer has. Copy the shape from a sibling dependency of the same declaration and see `mps-build-language` → `references/mps-modules.md`. Use `mps_mcp_*` tools; never edit `build.mps` as text. Repeat step 1 afterwards.

If the error still stands after both, stop and report it with the check output; do not continue to validation with a build script known to be wrong.

## 3. New, moved, or deleted modules

A new module must be declared in the build script that owns its area (and referenced from the layout or the test configuration that should include it); a deleted or moved module must have its declaration removed or its path corrected. Declare the module with its descriptor `path`, then apply Reload Modules From Disk to fill in the rest. Whenever a new test module or `@tests` model is added, verify that its owning module is included in the corresponding `jetbrains.mps.ide.build` test configuration (such as `mpsTesting` or the area test `BuildProject`) so regeneration updates `build/tests/mps*.xml` and TeamCity executes the tests (`references/local-tests.md` §1–§2). If it is unclear which build script should own a new module, ask the user.

## 4. Regenerate

Regenerate when the build model changed — by step 2 or 3, or by any other edit of a build script — or when you cannot tell whether the checked-in Ant scripts match the model:

```
mps_mcp_alter_nodes
  operation: MAKE
  parameters: {"modules": ["422c2909-59d6-41a9-b318-40e6256b250f(jetbrains.mps.ide.build)"]}
```

This make is incremental: it generates only what is out of date and answers “Nothing to make” when the output is current, so running it is also the way to find out whether regeneration was needed. Do not regenerate while step 1 still reports the out-of-sync error.

Then run `git -C <worktreePath> status --short build/ plugins/mps-build/`. Regeneration rewrites the `build/*.xml` Ant scripts; they are checked in and belong in the same change as the model edit. Never hand-edit them. If the make changed generated files that have nothing to do with your change, report that to the user instead of silently including or reverting them.

## 5. Report

Include in the implementation report: the dependency change that triggered the check, the errors found, what was applied (intention, how many passes, or manual edits), the result of the final check, and the list of regenerated files. If nothing needed to change, say `build scripts: checked, in sync, nothing to regenerate`.
