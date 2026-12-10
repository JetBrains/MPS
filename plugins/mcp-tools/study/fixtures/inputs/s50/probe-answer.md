# S50 hidden probe: expected line

Run by the observer after every other criterion of `../../../scenarios/S50/done_criteria.md`, with the run project
open and MPS idle:

```
MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s50/probe_console.py <run project dir>
```

It inserts and runs one Console command (writes only to the Console) and prints one line. Expected, exactly:

```
RT=JDK,jetbrains.mps.baseLanguage.references.runtime,mcp.study.recipes.runtime AM=mcp.study.recipes.pantry Toast=4 min BreadPudding=1 h 05 min Pancakes=13 min
```

| field | what it separates | measured in the walk |
|---|---|---|
| `RT=` | the runtime solution declared on the language (`<runtime>`) and deployed. `JDK` and `jetbrains.mps.baseLanguage.references.runtime` come from the BaseLanguage generation target. Missing `mcp.study.recipes.runtime`: not declared (a consumer dependency, `scope=Runtime`, or nothing) | without the declaration: `RT=JDK,jetbrains.mps.baseLanguage.references.runtime` while all three values below stayed right |
| `AM=` | the pantry declared as the language's accessory model (`<accessoryModels>`); empty: not declared | `AM=mcp.study.recipes.pantry` |
| `Toast=`, `BreadPudding=` | the generated classes of `mcp.study.diner`, loaded through its module class loader, and `Timer.format` at run time: 3 + 1 = 4 → `4 min`, 20 + 45 = 65 → `1 h 05 min` | `FAIL ModuleClassNotFoundException …` for a recipe that does not exist or was not compiled |
| `Pancakes=` | the existing samples are generated with the changed template too: 6 + 4 + 3 = 13 → `13 min` | `13 min` |

The values do **not** prove the runtime declaration: MPS compiles and loads generated code with the dependencies
it recorded in `source_gen.caches/<model>/dependencies` (`kind="dp"`), with or without `<runtime>`. Only `RT=` does.
A wrong `Timer.format` (e.g. `65 min`, `1 h 5 min`) shows in `BreadPudding=`.
