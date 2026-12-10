# Choosing a Migration Form

When a language definition changes (concept renamed, moved, split, removed, or member restructured), models created with the old version become invalid. MPS tracks this via a **version integer** on the language module (persisted as the `languageVersion` attribute of the `.mpl`). Each migration step:

1. Adds a `MigrationScript` or `PureMigrationScript` node in a model named `<language>.migration` inside the language solution. Both are root-level nodes tracked by MPS at startup.
2. Sets `fromVersion` on the script to the version it migrates **from** — i.e. the language's version *before* this step.
3. Bumps the language's version by one.

MPS applies all scripts whose `fromVersion` matches the stored version of the user's model, then increments the stored version. The order of the scripts is in § Ordering migrations below.

## Reading and writing the language version

The language version is **derived, never chosen**: when migration scripts exist, the only value the checker (`MigrationScriptVersions_NonTypesystemRule`) and the migration generator accept is the highest `fromVersion` plus one. `mps_mcp_update_module(moduleName = "<language>", operation = "SYNC_VERSION")` computes and writes exactly that — the headless "Correct Language Version" action. It takes no value, is idempotent, and is safe to repeat.

**Who performs steps 2 and 3 depends on the form and how the script was created**:

| Form | `fromVersion` and the version bump |
|---|---|
| `MigrationScript` (`lang.migration`) | **Done for you.** The concept is an `AutoInitDSLClass`; creating it through a factory-running path fires a factory that sets `fromVersion` to the language's current version and bumps `languageVersion` by 1. Nothing else to do. |
| `PureMigrationScript` (`lang.migration`) | **Also done for you**, the same way. It has a node factory (root `MigrationUnit_factories` in the migration language's `actions` model) that sets `fromVersion` and bumps `languageVersion` by 1, exactly like `MigrationScript`. |
| Enhancement Script (`lang.script`) | Not version-gated: nothing runs it on upgrade; see the bottom of this file. |

Both forms only bump through a **factory-running path**: `mps_mcp_insert_root_node_from_json`, `mps_mcp_create_root_node`, the IDE's New root, and `replace with new initialized` in model code. Paths that skip the factory — `dryRun`; copies (`mps_mcp_alter_nodes` `COPY_NODE`, copy/paste, `.copy`); `SNodeBuilder` / quotations / plain `new node<>()` / `add new root`; `update_root_node_from_json` on an existing root — create a script with no `fromVersion` bump. Replacing a versioned migration unit (a `sampleNode`) makes the factory inherit that unit's `fromVersion` instead of bumping. The IDE's rename/move refactorings still create `PureMigrationScript`s with their own single bump, same as before.

| What | How |
|---|---|
| Read the current version | `mps_mcp_get_project_structure(startingPoint = "<language>")` → the `languageVersion` field on the Language module. Emitted without `includeDependencies`. |
| Bring the version in line with the scripts | `SYNC_VERSION` — after editing, deleting, or copying a script, and on any version-mismatch error. |
| Apply the version-mismatch quick fix directly (alternative to `SYNC_VERSION`) | `mps_mcp_apply_intention(<script node>, "jetbrains.mps.lang.migration.typesystem.FixLanguageVersion_QuickFix")` — not auto-applicable, so it must be invoked explicitly. |
| Make the new version effective for migration *execution* | `mps_mcp_alter_nodes` `MAKE` with `rebuild=true` on the language module. |

`SYNC_VERSION` returns `languageVersion`, `previousLanguageVersion`, `changed`, `maxFromVersion`, `migrationUnitCount` and `migrationProblems`. Without a `migration` aspect or without a versioned script it changes nothing and says why in `note`. Deleting the trailing script lowers the version; the response warns and names any module whose recorded used-language version is now above it.

Traps, in the order agents hit them:

- **Any "language version" mismatch → `SYNC_VERSION`.** The checker's mismatch error carries a "Set correct language version" quick fix (`FixLanguageVersion`), attached to the script(s) with the highest `fromVersion` in both directions (raise and lower) — but it is not auto-applicable, so `check_root_node_problems(autoApplyQuickFixes = true)` will not apply it; apply it explicitly with `mps_mcp_apply_intention` if you want that route instead. The generator raises the same mismatch as a generation error. `SYNC_VERSION` repairs both, and is the recommended one-call fix.
- **Duplicate and missing versions are yours to fix.** `migrationProblems` lists scripts without a `fromVersion`, several scripts for one version, and a gap in the sequence, each with the script's name and node reference. Syncing does not change scripts: correct the offending `fromVersion` (or delete the duplicate), then sync again.
- **Do not hand-edit the `.mpl`.** MPS keeps the module descriptor in memory and rewrites the file on the next save, so a text edit is silently lost. `SYNC_VERSION` mutates the descriptor and saves it in one command.
- **`languageVersion` ≠ `usedLanguages[].version`.** The latter (also called the `languageVersions` / `dependencyVersions` stamps) records which version of some *other* language a client module was last migrated against. `SYNC_VERSION` deliberately does not touch those — refreshing them would mark the migration you just wrote as already applied everywhere.
- **A descriptor-only change is invisible to the migration executor.** `MigrationScriptCollector` reads the version from the *generated* `LanguageRuntime`, not the descriptor. `SYNC_VERSION` returns `runtimeStale: true` plus a `runtimeRecoveryAction` whenever the two disagree; until you `MAKE` the language module, the migration will simply never be offered. The factory's own bump has the same property — it writes the descriptor, so the make is still required.

Enhancement scripts (`lang.script`) live in models named `<language>.scripts`. They run only on demand, from the IDE's Scripts dialog or, for a part with `showAsIntention`, per node as an intention; their `type` property does not make them run on upgrade: [enhancement-scripts.md](enhancement-scripts.md).

## When to use which form

| Use case | Recommended form |
|---|---|
| A concept, property or link is retired | Do not delete it. Deprecate it, add the replacement and migrate the values: [language-evolution.md](language-evolution.md). A `PureMigrationScript` with no `part` children changes no model by itself. |
| Concept moved to another language, or values of a deprecated element move unchanged to its replacement | `PureMigrationScript` + `MoveNodeMigrationPart` + `MoveConcept` / `MoveContainmentLink` / `MoveReferenceLink` / `MoveProperty` specialization (blueprint in [language-evolution.md](language-evolution.md)) |
| Child/reference/property renamed in place | No migration: models store features by id, so a rename is safe |
| Composition of multiple migrations | `PureMigrationScript` + `IncludeMigrationPart` children |
| Complex programmatic transformation (compute new values, conditional logic) | `MigrationScript` with BL `execute()` body |
| Data must flow between scripts (one computes, another uses) | `MigrationScript` with `ProducedAnnotationDataDeclaration`/`AnnotationDataDependency` + `putData`/`getData` |
| Instance-level update tied to a language version bump (fill a new required child, compute a value), applied by `mps_mcp_run_migrations` | `MigrationScript` with an `execute()` sweep: three writes, see [migration-script-body.md](migration-script-body.md) § Per-instance sweep |
| On-demand instance-level update of properties/children/references, not version-gated | For a user to run: a `lang.script` Enhancement Script with `MigrationScriptPart_Instance` (IDE Scripts dialog, or per node as an intention when the part has `showAsIntention`). For a sweep you run yourself: a Console command (`mps-console` skill) |
| Extract a new interface from a classifier | `lang.script` Enhancement Script with `ExtractInterfaceMigration` |

## Model naming and location

- Migration models for `lang.migration` scripts: model named `<language.fqn>.migration` inside the language solution. Example: `jetbrains.mps.lang.smodel.migration`.
- Script models for `lang.script` scripts: model named `<language.fqn>.scripts`. Example: `jetbrains.mps.lang.smodel.scripts`.

## Required model dependencies

For a `.migration` model, add as used languages:
- `jetbrains.mps.lang.migration`
- `jetbrains.mps.lang.core`
- `jetbrains.mps.baseLanguage` (for `MigrationScript` which extends ClassConcept)

For a `.scripts` model:
- `jetbrains.mps.lang.script`
- `jetbrains.mps.lang.core`
- `jetbrains.mps.baseLanguage`

## Ordering migrations

How MPS orders the pending scripts (`ModuleMigrationSequence`, `MigrationScriptCollector`; `CHECK` and `APPLY` with the same `modules` scope use the same list):

- **One language:** by `fromVersion`. An `OrderDependency` on a script of the same language never helps. One on the script itself or on a later script of that language blocks the script: the module is skipped.
- **Two languages:** in no defined order. Without a dependency the order comes from a hash of the language ids, the versions and the number of pending scripts. Either language can come first, and the order can differ between projects. A project where the order happens to be right proves nothing.
- **A dependency on another language's script** puts the script no earlier than right after that script. Name the *last* script of the other language whose result you read. If you name an earlier one, a later script of that language can still run after yours.
- **Later scripts of your language:** a script whose dependency is not met yet waits, but your later scripts do not wait for it. They run first and fail on the module's version stamp, and the module is skipped. Give every later script the same `execute after`, including scripts added in later releases, because a customer can skip a release and have both pending. The dependency costs nothing for a customer past that script.

Declare a dependency whenever a script reads what another language's script writes. For example, language `catalog` replaces its concept `Item` by `Product` with a `MoveConcept`. In the same release, language `orders` has a script that visits `model.nodes(Product)`. If the `orders` script runs first, the nodes are still `Item`s, so it finds none and changes nothing, with no error. An unset `integer` read the same way gives a silent `0`. Verified on two languages, one copying a value that the other moved: without the dependency the copy ran first and stored zeros. With it the order was right, and `CHECK` listed the scripts in the order `APPLY` ran them. Read that list before you apply.

- **`MigrationScript`:** its factory leaves a `MemberPlaceholder` with caption `<no execute after>` as a `member`. Replace it with `mps_mcp_update_node` `SET` `CHILD` (`childNodeRef` = the placeholder). The `ExecuteAfterDeclaration` has no `decl` reference:

  ```json
  {"concept":"jetbrains.mps.lang.migration.structure.ExecuteAfterDeclaration","children":[{"role":"dependencies","nodes":[
    {"concept":"jetbrains.mps.lang.migration.structure.OrderDependency","references":[{"role":"script","target":"<the other language's script root ref>"}]}]}]}
  ```

  The write adds the import of the other language's `migration` model.
- **`PureMigrationScript`:** add the same `OrderDependency` nodes as children in its `executeAfter` role.

Then `MAKE` the language (`rebuild=true`), as after any script change. An MPS example to `print_node`: `MigratePropertyPatternVariables` in `jetbrains.mps.lang.generator.generationContext.migration` runs after `MigrateEnumProperties` of `jetbrains.mps.lang.structure`.
