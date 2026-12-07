# Runtime Solutions

A **runtime solution** is a plain `Solution` that ships **the Java classes the *generated* programs call at run time** — the part of the implementation that is the *same* for every model the language generates. The code can be **MPS-authored BaseLanguage source** (MPS compiles it) or a **prebuilt JAR** you bundle (see *Delivering the stable part* below). The language declares it as a runtime module; every consumer of the language then depends on it transitively, so generated code links against it with no consumer-side import.

## Why — the stable part vs. the variable part of a generator

A generator's output has two parts:
- a **stable part** — code that does not change in reaction to the model being generated (engines, base classes, data structures, helper APIs). Provide it **once, in a runtime solution.** It is not a template.
- a **variable part** — code whose shape *is* driven by the model. This is the **generator templates + macros**, which react to the input and emit different output.

Idiomatic split: **keep the stable part out of the templates** and generate thin code that *calls into* the runtime solution — rather than regenerating the engine inline for every program, or generating one fat artifact that dispatches at run time on a generated constant (see the architecture ladder in `references/cookbook.md` in the `mps-aspect-generator` skill root after loading that companion skill from the same origin). Result: far less generated code, one place to fix bugs, and a runtime you can debug as ordinary Java.

## Worked example — Kaja / JavaKaja (`samples/robot_Kaja` in this repo)

`Kaja` is a DSL for driving a robot (`step`, `turn left`, `pick`, `drop`, `while wall in front ...`, routines). Its runtime solution is **`jetbrains.mps.samples.JavaKaja`**. (Language `jetbrains.mps.samples.Kaja` lives under `samples/robot_Kaja/languages/Kajak`; the solution under `samples/robot_Kaja/solutions/JavaKajak`.)

- **Stable part — `JavaKaja`**, model `JavaKaja.runtime` (uses only `jetbrains.mps.baseLanguage`):
  - `KajaFrame` — the robot world + Swing engine; the runtime API: `canMove()`, `moveKaja()`, `turnLeft()`, `pick()`, `drop()`, `pause()`, `reportError(...)`, sensing predicates.
  - `Cell`, `VisualCell`, `Direction` (an `EnumClass`) — supporting types.
- **Variable part — the `Kaja` generator** (`template/main@generator`): one `Reduction_MappingRule` per command (`reduce_Step`, `reduce_LeftTurn`, `reduce_Pick`, `reduce_While`, `reduce_RoutineDefinition`, ...). Each emits a small BaseLanguage fragment that calls the runtime. `reduce_Step`:

  ```java
  public class Foo extends KajaFrame {            // generated program subclasses the runtime engine
    protected void perform() {
      if (canMove()) { moveKaja(); pause(); }      // every call resolves to KajaFrame (the runtime solution)
      else { reportError("Oops, there's a wall in front of me..."); }
    }
  }
  ```

A whole Kaja program reduces to "a `KajaFrame` subclass whose `perform()` is a sequence of runtime calls." The robot logic itself is never generated.

## The links to wire

| Link | Where | Tool |
|---|---|---|
| Language → runtime solution | language `.mpl` `<runtime>` block (the **Runtime** tab) | *no dedicated MCP tool*: one Console command, `references/descriptor-console-edits.md` |
| Generator → runtime solution | implicit: a generator gets its language's runtime solutions as runtime dependencies once they are declared; an explicit generator `<dependency>` (scope `Default`) is harmless and needed only while the template is written before the declaration | `mps_mcp_module_dependency` when needed |
| Template model → runtime model | model import of the model that holds the runtime classes | `mps_mcp_model_dependency`, before writing template code that names the runtime classes |
| Generated code → runtime classes | inside templates (authoring) | — |

In Kaja (`samples/robot_Kaja/languages/Kajak/Kajak.mpl`): the language lists `JavaKaja` as a `<dependency>` inside its `<runtime>` block and declares `baseLanguage` as its `generate-into` target; the generator has `Default` dependencies on `JavaKaja` and `baseLanguage`.

> The serialized `.mpl` element is `<runtime>` (it holds `<dependency>` entries) — **not** `<runtimeModules>`. MPS's `mps_mcp_get_project_structure` *reports* the block under a `runtimeModules` JSON key, which is the field name, not the XML element.

## The Java facet on a runtime solution

A runtime solution must be a **Java module** — it carries the `java` facet so its classes land on the classpath of every consumer. JavaKaja is **source-authored**, so MPS compiles its models into `classes_gen`; its facet:

```xml
<facet type="java" compile="mps" classes="mps" ext="no">
  <classes generated="true" path="${module}/classes_gen" />
  <library location="${module}/images/kaja_images.jar" />   <!-- optional: bundle resources/jars -->
</facet>
```

| Attr | Value | Meaning (`JavaModuleFacet`) |
|---|---|---|
| `compile` | `mps` | MPS compiles the module's Java/Kotlin into `classes_gen`. (`ext` = expect externally-compiled classes; `off` = not compiled, sandbox only.) |
| `classes` | `mps` | MPS-managed classloader; classes reloaded when the module changes. (`provided` = classloader supplied by the module's origin, e.g. a bundled jar.) |
| `ext` | `no` | `LoadExtensions.NotAvailable` — the module is **not** an MPS IDE extension/plugin. The source comment notes this is the setting "for ... language runtime solution." A *language* uses `ext="yes"`; a runtime solution does not — regardless of delivery shape. |

For a **source-authored** solution these are exactly the defaults of a freshly created `Solution`'s `java` facet (`Compile.MPS` / `LoadClasses.ManagedByMPS` / `LoadExtensions.NotAvailable`), so you normally **don't touch them** — just ensure the solution has the facet (every `mps_mcp_create_module` solution does) and that `classes_gen` is the output. The optional `<library>` child bundles extra jars/resources on the classpath (Kaja bundles its robot images). A **JAR-backed** solution uses different values — see below.

## Delivering the stable part: MPS source or a JAR

The stable part can come two ways:

- **MPS-authored source** (the default; JavaKaja): write BaseLanguage `ClassConcept`s in a normal model; MPS compiles them into `classes_gen`. Facet `compile="mps" classes="mps" ext="no"`.
- **Prebuilt JAR** (e.g. `jetbrains.mps.lang.behavior.runtime`, `jetbrains.mps.java.stub`): ship the `.jar` instead of authoring source. It takes **two coordinated declarations**:
  - a **`java_classes` model root** over the jar — exposes its classes as read-only **stub models**, so templates and generated code can *name* them (resolve references):
    ```xml
    <models>
      <modelRoot type="java_classes">
        <sourceRoot path="${mps_home}/lib/mps-behavior-runtime.jar" />
      </modelRoot>
    </models>
    ```
  - a facet **`<library>`** entry for the same jar — puts it on the compile/runtime **classpath**. For this shape the facet is `compile="ext"` (externally compiled — MPS won't compile it) and `classes="provided"` (classes come from the module/library, not an MPS classloader over `classes_gen`); `ext="no"` as always:
    ```xml
    <facet type="java" compile="ext" classes="provided" ext="no">
      <library location="${mps_home}/lib/mps-behavior-runtime.jar" />
    </facet>
    ```

A facet `<library>` **alone** only adds the jar to the classpath; to *reference* the jar's classes inside MPS you also need the `java_classes` model root. The two shapes can be combined (JavaKaja = source classes + a resource-jar `<library>`).

> A facet `<library>` entry is a `library` child of the Java facet's settings: add it with `mps_mcp_update_module_facet(facetType: "java")`, sending the facet's **whole** current settings plus the new child (`{"type": "library", "properties": {"location": "${module}/lib/x.jar"}}`), because the settings replace the facet's saved state — see `references/module-facet-settings.md` in the `mps-mcp-workflow` skill root after loading that companion skill from the same origin. **No MCP tool** authors `java_classes` model roots: use the MPS UI (Module Properties → **Common**), or hand-edit the descriptor and rebuild when the user allows descriptor edits.

## How to create / wire one

- **New language:** `mps_mcp_create_module(type="language", name="...", withRuntime=true)` creates the runtime solution alongside the language and registers it on the language. (`withSandbox` / `withGenerator` are the siblings.)
- **Existing language / stand-alone:** `mps_mcp_create_module(type="solution", ...)` → the solution already has the correct default `java` facet; put your hand-written `ClassConcept`s in a normal model (`mps_mcp_parse_java_and_insert`, `featureKind: "CLASS"`, with a `package` line so `packageName` is set), or, for a JAR, add a `java_classes` model root (no MCP tool) + facet `<library>` (`mps_mcp_update_module_facet`) as above. Then **register it in the language's `<runtime>` block**. There is **no MCP tool** for that (as for `accessoryModels`). Run the Console command in `references/descriptor-console-edits.md`: it adds the entry through `LanguageDescriptor.getRuntimeModules()`, re-deploys the language at once and saves the `.mpl`. Do not hand-edit the `.mpl` unless the user allows descriptor edits. In the file, each entry is a module `<dependency>`, e.g. (from `Kajak.mpl`):

  ```xml
  <runtime>
    <dependency reexport="false">5004e7d9-a353-4cb0-960a-68fc804bd95d(jetbrains.mps.samples.JavaKaja)</dependency>
  </runtime>
  ```

  Finally import the runtime model into the template model (`mps_mcp_model_dependency`). The generator needs no dependency of its own on a declared runtime solution: it gets the language's runtime solutions implicitly.

## What proves the declaration (and what does not)

A make of a consumer, and running its generated code in MPS, pass **without** the `<runtime>` entry as long as the generated code names the runtime classes. MPS records the generated code's own dependencies in `source_gen.caches/<model path>/dependencies` (`kind="dp"`), and the compile classpath and the module class loader use them. The declaration adds `kind="rt"`. Deployed and packaged modules, build scripts and consumers not generated yet depend on that entry. So "the consumer compiles" is no proof. Check `runtimeModules` of the language in `mps_mcp_get_project_structure(startingPoint=<language>, includeDependencies=true)`, and, in a generated consumer, `kind="rt+dp"` for the runtime solution in that `dependencies` file. Never add a dependency from the consumer to the runtime solution to make it work: the point of a runtime solution is that users of the language need none.

> **`scope="Runtime"` is NOT how you declare a runtime solution.** `mps_mcp_module_dependency(scope="Runtime")` writes a `<dependency>` into the module's regular `<dependencies>` (the `RUNTIME` dependency scope); the language's runtime solutions live in the separate `<runtime>` block. Both use `<dependency>` entries — the difference is the enclosing element. Don't confuse the two.

## When you do NOT need one

If the generated code only uses the target language's own library (plain `java.*`, or the target DSL's runtime), there's nothing to ship — just depend on that library from the generator. Reach for a runtime solution when **you** own non-trivial, model-independent code that generated programs should call.
