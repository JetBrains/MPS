# Checkpoints and Cross-Model Reference Resolution

A checkpoint records the state of a model's generation at one point of its plan: the transient model and the mapping labels filled so far. While another model generates, a label lookup for an input node of the first model reads that record. This is how a reference from one model resolves to what another model generated (cross-model generation).

## `CheckpointSpecification` subtypes (child role `cpSpec` of `Checkpoint`)

| Concept | Description |
|---|---|
| `InPlaceCheckpointSpec` | Declares a new checkpoint inline; has a `name` property |
| `DeclaredCheckpointSpec` | References a `CheckpointDeclaration` step declared elsewhere; has a `cpDecl` reference |
| `InPlaceCheckpointRefSpec` | References another `Checkpoint` step (one with an `InPlaceCheckpointSpec`) by its node ref; has a `checkpoint` reference |

A checkpoint's identity is the name of the `Plan` root that **declares** it plus the checkpoint name: the plan holding the `InPlaceCheckpointSpec` or the `CheckpointDeclaration`, also when the steps reach a model through `IncludePlan`. Two different plans therefore share a checkpoint only through `DeclaredCheckpointSpec` / `InPlaceCheckpointRefSpec` pointing at one declaration (or by accident, when two plans have the same name).

## `CheckpointDeclaration` step

A pure declaration with a `name`. It does not persist state; it is a shared label that other plans use via `DeclaredCheckpointSpec`. Keep declarations in a shared plan and reference them from others.

## `CheckpointSynchronization` step

Contains a `checkpoint` child (a `CheckpointSpecification`). A checkpoint step that persists nothing: it only marks the point whose identity the lookups of the step **before** it use. Use it in a plan that reads another plan's checkpoint without producing one of its own.

## How a cross-model lookup is resolved

When a template asks `genContext.get output <label> for (<input>)` (or `get copied output for`, or `get output <label>` with a `forModel`) and the input node lies in **another model**, MPS:

1. takes the **next checkpoint after the step that is running** in the current model's plan (persisted or synchronization only);
2. looks up the other model's record of that same checkpoint identity — in the shared `checkpoints` module (filled by this or an earlier make, until transient models are dropped), else loaded from the persisted checkpoint in the other module's output folder (`source_gen/<model path>/`; a deployed module: from its jar). The persisted file is read only when the `checkpoints` module holds no checkpoint of that model at all, so a stale in-memory one (another plan or checkpoint name) hides it: drop transient models after renaming a plan or a checkpoint. The copy in `classes_gen` is not read;
3. answers from the labels recorded in that checkpoint; with no next checkpoint, or no record of it for the other model, the answer is `null`.

A persisted checkpoint records the labels of the **one** `Transform` / `ApplyGenerators` step directly before it (all of that step's generators, also when MPS splits it into several minor steps); labels of earlier steps are not kept.

So:
- in the producing model's plan the checkpoint must come **directly after** the step whose rules write the label: `transform Foo; transform baseLanguage; checkpoint` records only BaseLanguage's labels, and the lookups find nothing;
- in the consuming model's plan the checkpoint must come **after** the step whose rules read the label, as the next checkpoint; the reading step may be the same step as the writing one (one plan for both models). A checkpoint **before** the reading step does not help;
- both models need plans that reach the same checkpoint identity: the simplest is one plan attached to both models (one DevKit both use, or the same plan model on both modules' facets);
- the producing model must have been generated with that plan already, in the same make (make orders modules by their dependencies; the consuming module depends on the producing one anyway, since its generated code uses the other's classes) or an earlier one. Making only the consuming module works only when the producer's checkpoint is still in the `checkpoints` module or persisted in its `source_gen`.

A `null` answer in a `$REF$` shows up at textgen, not where the lookup ran: `textgen error: 'Target node is null for reference to <role> …; resolve info <template target>'` and a compile error in the generated file. When a model's own references resolve and only those into another model fail, check the plan (`mps_mcp_generation` `PLAN` on both models: the same `CHECKPOINT` after the step whose rules do the lookup).

## Pattern for cross-model generation

```
Plan P, attached to both models (models A and B use one DevKit that carries P):
  transform language Foo          ← A's rules write label L; B's rules read L for A's nodes
  checkpoint "after_foo"          ← InPlaceCheckpointSpec; the reads above resolve against A's "after_foo"
  transform language jetbrains.mps.baseLanguage

Two plans instead of one:
  Plan A:  transform Foo; checkpoint "after_foo"; transform baseLanguage
  Plan B:  transform Bar (reads L for A's nodes)
           synchronize with checkpoint → A's "after_foo" (InPlaceCheckpointRefSpec or DeclaredCheckpointSpec)
           transform baseLanguage
```

In generator templates, use:
- `genContext.get output <label> for (<input>)` — for nodes generated through reduction/root mapping rules
- `genContext.get output <label>` with `forModel` — for nodes generated through conditional root mapping rules

## Persisted checkpoints

A make persists each checkpoint next to the generated sources of the model's module, as `source_gen/<model path>/<plan>-<checkpoint>.mps` lower-cased plus a `checkpoints` index file (plan `the plan`, checkpoint `after_entities`, model `a.b.c` → `source_gen/a/b/c/` + a lower-cased `<plan>-<checkpoint>.mps` file name); the module's compile copies both into `classes_gen/<model path>/` (a resource copy; lookups do not read it), and a fork branch routed to another output folder (`references/model-attributes.md`) gets a copy there too. Check that the file exists, never read it as text; a file left by an earlier make (also one that failed later, at compile) is not evidence that the current plan ran: `PLAN` is. A plan whose only checkpoint is a `CheckpointSynchronization` persists no file for its models. A checkpoint is identified by plan name + checkpoint name, so renaming either writes a new checkpoint and leaves models that resolved labels against the old one stale until the producing models are rebuilt. In MPS the checkpoint model lives in the shared `checkpoints` module (one for all open projects) as `<model>@<checkpoint name>`, lower-cased with non-alphanumerics as `_` (e.g. `foo.structure@descriptorclasses`); `mps_mcp_generation` `PLAN` gives it as the CHECKPOINT step's `checkpointModelName` (when `persisted: true`) and `TRANSIENT_MODELS` lists it under `checkpoints` with its `reference`. A debug root inside each checkpoint lists mapping label names with pointers to the stored input and output nodes.
