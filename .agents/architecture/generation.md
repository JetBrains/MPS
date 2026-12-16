# Generation, TextGen and Make

[Architecture index](README.md) · [Language definitions](languages.md) · [Distribution build](build.md) · [Testing](testing.md)

**Make** coordinates work. **Generation** transforms models. **TextGen** emits file content. **Compilation** turns supported source files into classes. A request may use only some of these stages. Find the first incorrect intermediate result before choosing an owner.

## Model to model

A language's generator module owns models with names such as `jetbrains.mps.samples.fincalculator.generator.template.main@generator`. Their roots combine constructs of the [generator language](../../languages/languageDesign/generator/languages/templateLanguage/) with nodes of the target language. For example, the [calculator template](README.md#follow-one-real-program) is a BaseLanguage class containing generator instructions.

| Term | What it controls |
| --- | --- |
| Mapping configuration | A group of rules, labels and scripts considered together for activation and ordering. A generator can contribute several configurations. |
| Root mapping, create and drop rules | Map an input root to an output template, introduce a new root or remove a root from the output. Check the applicable concept, inheritance setting and condition. |
| Reduction and weaving | A reduction replaces a matching input during transformation. Weaving inserts content into an output context. For a misplaced member inspect how that context is found. |
| Template, fragment and macro | A template describes output structure. A fragment identifies the part to emit. Macros compute properties, references, conditional structure, repeated output or nested transformations. |
| Mapping label | Relates input to generated output so another rule can find the intended result. For a broken generated reference, inspect which output was registered for which input and when it became available. |
| Transient model | An intermediate program state produced during generation. Keeping transients for inspection lets an author compare successive steps. They are derived data. |
| Generation trace | Provenance of transformations between input and output nodes. Use it to locate the rule responsible for an unexpected node. File positions come from a later stage. |

[GenerationFacade](../../core/generator/source/jetbrains/mps/generator/GenerationFacade.java) accepts models or tasks, options and listeners. Follow [GenerationController, GenerationSession and TemplateGenerator](../../core/generator/source/jetbrains/mps/generator/impl/) for coordination, processing of a model and template application. `TransientModelsProvider` exposes intermediate models. `ModelGenerationStatusManager` and generation dependencies help determine whether output is current. A failure confined to incremental runs warrants comparing recorded dependencies with the changed input.

## Ordering across generators

The default planner combines applicable mappings and priority constraints. The [plan implementation](../../core/generator/source/jetbrains/mps/generator/impl/plan/) includes `GenerationPartitioner`. A priority conflict involves configuration ordering. A correct order with an absent output suggests inactive rules or a failed condition.

An explicit [generation plan](../../languages/languageDesign/generator/languages/plan/) expresses steps in a `@genplan` model. A DevKit or a solution's custom generation facet points to the model. The first `Plan` root is the entry point. `Transform` and `ApplyGenerators` select work, `IncludePlan` reuses steps, `Fork` branches the transformation and `PlanContribution` extends a plan. Matching checkpoints allow cooperating models to recover intermediate identities and mappings. Verify both plans when a reference crosses model boundaries.

For ordering see `GenPlanTest` and `CheckpointModelTest` in [generator tests](../../core/generator/test/). Compare [crossModelGeneration](../../samples/crossModelGeneration/), [multiTarget](../../samples/multiTarget/) and the compiled and interpreted call-site plans in `jetbrains.mps.generator.tests`.

## Model to files

[lang.textGen](../../languages/languageDesign/textGen/) defines `ConceptTextGenDeclaration` and `LanguageTextGenDeclaration`. Concept rules append text, emit child content and manage indentation. The [text engine](../../core/textgen/) organizes text units, runs them through `TextGeneratorEngine` and returns `TextGenResult`. Check the final target model first. A correct BL class with invalid Java punctuation points to `jetbrains.mps.baseLanguage.textGen` or the buffer. A class already missing a method points upstream.

[Debug information](../../core/debuginfo/) associates generated files and positions with nodes. `DebugInfoBuilder` participates in text generation and `TraceInfoProvider` exposes mappings for navigation and debugging. If the file is correct but stepping lands on a different node, compare the trace with the current output. Check [traceInfo tests](../../testbench/testsolutions/traceInfo.test/), [text buffers](../../core/textgen/test/) and [output folder fixtures](../../testbench/modules/textgen.folders/).

## Make orchestration

[Make languages](../../languages/languageDesign/make/) define facets, scripts and targets. A **resource** is an input or intermediate result passed between targets. A **Make facet** contributes related targets to a script. A **session** carries one request's configuration and execution context.

1. [mps-make](../../plugins/mps-make/) owns IDE actions in `jetbrains.mps.ide.make.actions` and transient model notifications. Other entry points include [Ant and JPS](build.md).
2. [core/make-runtime](../../core/make-runtime/) mixes MPS solutions and JVM source. Model `jetbrains.mps.make` in solution `jetbrains.mps.make.runtime` declares `IMakeService` and `MakeSession`. `jetbrains.mps.make.script` contains `ScriptBuilder`. Solution `jetbrains.mps.make` contributes service and facet configuration.
3. A script can coordinate generation, text output, compilation and class reloading. For compilation inspect `ModuleMaker`, `JavaCompilerImpl`, Kotlin compiler runners and the module's Java facet. For missing dependencies inspect the [compile and execution closures](platform.md).
4. When editing a language, rebuild the owning module and verify the deployed runtime before checking a consumer. For an IDE-only problem compare `TestMakeOnRealProject` with [Make language tests](../../testbench/testsolutions/make.test/) and the caller's selected targets.

See [generator authoring](../skills/mps-aspect-generator/SKILL.md), [plans and checkpoints](../skills/mps-aspect-generation-plan/SKILL.md) and [TextGen](../skills/mps-aspect-textgen/SKILL.md).
