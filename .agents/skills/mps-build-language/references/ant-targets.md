# Generated Ant Targets

What ends up in `build.xml`.

| Target | Plugin | Purpose |
|---|---|---|
| `build` / `clean` | common preset | Entry point (depends on `assemble`, **not** on `generate`) / delete this script's `build/tmp/<name>` and `build/artifacts/<name>` (with module tests or `run code` also the MPS's `build/config` and `build/system`); run `clean build` after changing a copy filter or the layout, because the generated `<copy>` tasks skip up-to-date files |
| `assemble` | common preset | Produce the `layout` under `build/artifacts` |
| `fetchDependencies` | common preset | Hook that `generate` and compilation depend on; prepares dependency artifacts (empty in simple scripts) |
| `compileJava` | java | Compile all Java modules; with `useMakeTask` its `java.compile.*` targets are skipped unless `-Dforce.java.compile=true` |
| `processResources` | java | Hook for resource processing |
| `classes` | java | Full compile + resources |
| `test` | java | Extension point for unit tests; with the `module-tests` plugin it also depends on `module-tests` |
| `module-tests` / `test.<aspect name>` | module-tests | Depends on `assemble`, then runs each `BuildAspect_MpsTestModules` in a headless MPS from `${artifacts.mps}`; reports go to the aspect's `reportsDir` (default: the base directory), which `clean` does not delete unless it lies under `build/tmp/<script name>` or `build/artifacts/<script name>`; see `references/tests-and-workflow/module-tests.md` |
| `check` | java | Tests + validation |
| `run-mps-code` / `run.<solution>` | mps-runner | `run code` steps: `run.<solution>` depends on `assemble` and runs the solution's `mpsMain` in a headless MPS from `${artifacts.mps}` (working directory: the base directory); `run-mps-code` depends on all of them, and `build` depends on `run-mps-code`; see `references/tests-and-workflow/run-code-from-solution.md` |
| `<task name>` | workflow | A `BwfTask` of a `workflow` aspect, with the `depends` its dependencies name; a `BwfTaskPart` adds subtasks and dependencies to an existing target such as `build` or `clean` |
| `generate` | mps | Generate all declared MPS modules (in chunk order) with the MPS at `mps_home`; rewrites the modules' `source_gen` in place; with `useMakeTask` one `<mps.make>` instead, which also compiles into `classes_gen` |
| `cleanSources` | mps | Delete generated code (except bootstrap deps) |
| `declare-mps-tasks` | mps | Helper: registers MPS Ant tasks |
| `makeDependents` | mps | Regenerate transitive deps then assemble |
| `buildDependents` | common preset | Build sibling scripts referenced through `BuildProjectDependency` without an artifacts location |
| (`gentest` task inside `test`) | mps (with `testGeneration=true`) | Runs Test.Generating + Test.Diffing per module |

## Generation Chunks

Generation happens in **chunks**: groups of MPS modules that can be generated together. Within a chunk, the generator is told *only* what the build script declared as dependencies — which is why wrong/missing `BuildMps_*ModuleDependency` entries cause "class not found" errors even if the original `.mpl` is correct.

## Typical Command Lines

Run from the base directory (`internalBaseDirectory`):

- `ant -f <fileName> -Dmps_home=<MPS> build` — compile and package what is already generated.
- `ant -f <fileName> -Dmps_home=<MPS> clean generate build` — regenerate with the target MPS first. This rewrites `source_gen`, which is often under version control.

Omit `-f` when `fileName` is empty (`build.xml`).
