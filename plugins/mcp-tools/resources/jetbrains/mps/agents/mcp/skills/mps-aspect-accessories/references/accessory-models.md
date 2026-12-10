# Accessory Models

An **accessory model** is a model that is logically part of the language and becomes available to *every consumer* of the language — without requiring a consumer-side import. Typical uses:

- Predefined constants / enum-like singletons (colors, units, platform types)
- Built-in library nodes (e.g. a standard library of operators)
- Named configurations the consumer should pick by reference, not rewrite

Declared in the `.mpl` under `accessoryModels` by model name. The consumer's editor and constraints can then resolve references to roots of that accessory model just as if they were imported.

## Creating one

1. Create a normal model in the language module: `mps_mcp_create_model(moduleName=<language>, modelName="<language>.<name>")`. A name that is not an aspect id gets no aspect defaults.
2. Insert its roots (`mps_mcp_insert_root_node_from_json`). Roots of the language's own concepts make the model use its own language.
3. **Mark it "do not generate"** when it uses its own language: `mps_mcp_update_model(modelReference=<model>, operation="SET_DO_NOT_GENERATE")`. Otherwise the module check of the language reports the error `Accessory model <name> uses language it's part of. Mark the model as 'do not generate' to avoid unnecessary bootstrap dependency` under `details.moduleProblems`.
4. Declare it in the language's `<accessoryModels>`. No MCP tool covers that (`mps_mcp_module_dependency` and `mps_mcp_update_module` do not). Run the Console command in `references/descriptor-console-edits.md` with `getAccessoryModels().add(...)`. Do not hand-edit the `.mpl` unless the user allows descriptor edits. In the file, each entry is:

```xml
<accessoryModels>
  <model modelUID="r:<model-uuid>(<model-name>)" />
</accessoryModels>
```

5. Verify with `mps_mcp_get_project_structure(startingPoint=<language>, includeDependencies=true)` (`accessoryModels`) and with `mps_mcp_check_root_node_problems` on the language module, `details.moduleProblems` included.

## Using it from a consumer

A model that uses the language sees the accessory model's roots in the default reference scope. A reference by name in a blueprint (`"target": "Meter"`) resolves there. Neither the IDE nor the MCP write tools add a model import of the accessory model or a module dependency on the language for it. Do not add them by hand: an import is redundant, and the point of an accessory model is that consumers need none. A check of the consumer model is clean without them.
