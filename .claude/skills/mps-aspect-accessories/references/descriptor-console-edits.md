# Runtime Solutions and Accessory Models Through the Console

No MCP tool writes a language's **runtime solutions** (`.mpl` `<runtime>`) or its **accessory models**
(`<accessoryModels>`). `mps_mcp_module_dependency` and `mps_mcp_update_module` do not cover them, and
`mps_mcp_module_dependency(scope="Runtime")` writes an ordinary dependency instead. Do not hand-edit the `.mpl`
either. Run one MPS Console command that changes the language's module descriptor through the MPS API. The IDE's
Module Properties dialog does the same.

## Recipe

1. Read the references you need: `mps_mcp_get_project_structure(startingPoint=<language>, includeDependencies=true)`
   gives the language's `reference` (`<uuid>(<name>)`). Use the module `reference` of the runtime solution, or the
   model `reference` (`r:<uuid>(<name>)`) of the accessory model.
2. Import the API into the Console: `mps_mcp_model_dependency(modelReference="console", operation="ADD",
   targetModels=[...])` with the three stub models
   `6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)`,
   `6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project.structure.modules(MPS.Core/)` and
   `8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.persistence(MPS.OpenAPI/)`.
3. Insert the command with `mps_mcp_parse_java_and_insert`, `featureKind: "STATEMENTS"`, `insert.mode: "console"`.
   Use fully qualified names, so that no short name clashes with another class the Console sees; the imports of step 2
   are still needed for the parser to resolve them:

   ```java
   jetbrains.mps.smodel.Language lang = (jetbrains.mps.smodel.Language) org.jetbrains.mps.openapi.persistence.PersistenceFacade.getInstance()
       .createModuleReference("<language reference>").resolve(jetbrains.mps.smodel.MPSModuleRepository.getInstance());
   jetbrains.mps.project.structure.modules.LanguageDescriptor d = lang.getModuleDescriptor();
   d.getRuntimeModules().add(org.jetbrains.mps.openapi.persistence.PersistenceFacade.getInstance()
       .createModuleReference("<runtime solution reference>"));
   // an accessory model instead:
   // d.getAccessoryModels().add(org.jetbrains.mps.openapi.persistence.PersistenceFacade.getInstance()
   //     .createModelReference("<accessory model reference>"));
   lang.setModuleDescriptor(d);
   lang.save();
   ```

   The insert must report no `problems` with severity `error`. `remove(...)` on the same set undoes an entry.
4. `mps_mcp_run_console_command`. The command prints nothing, so there is no response to read.
5. Verify with `mps_mcp_get_project_structure(startingPoint=<language>, includeDependencies=true)`: `runtimeModules`
   or `accessoryModels` lists the new entry.

This is a one-off Console command, not model code that is kept. The `mps-model-manipulation` rule that a design-time
identity is an smodel literal (`module-reference/…/`, `model-ptr/…/`) is about stored code. Here the references
printed in step 1 are the literal values, and the Java parser cannot produce smodel literals.

## What the change does

- `setModuleDescriptor` re-deploys the language at once. Its runtime, which consumers' class loaders and compile
  classpaths read, lists the new runtime solution without a make. `save()` writes the `.mpl`, and the entry survives
  closing and reopening the project.
- A runtime solution still needs the template model's import of the runtime model (see
  `references/runtime-solutions.md`, "The links to wire"); the generator gets the runtime implicitly.
- An accessory model that uses its own language must be marked "do not generate" (`references/accessory-models.md`).
