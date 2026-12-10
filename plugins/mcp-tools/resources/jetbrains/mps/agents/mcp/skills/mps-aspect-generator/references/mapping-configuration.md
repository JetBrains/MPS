# MappingConfiguration: rule roles, attributes in the output, conditional configurations

Read this when: adding a rule to a `MappingConfiguration` and choosing its role, deciding `keepSourceRoot`, keeping a language's annotations (attribute concepts) out of the generated models with a `DropAttributeRule`, or making a whole mapping configuration apply only to some input models through its `condition`.

## Child roles

The **`MappingConfiguration`** is the generator's top-level root. It hosts the rule lists:

| Child role | Rule concept | When to use |
|---|---|---|
| `rootMappingRule` | `Root_MappingRule` | Map a source root node to a fresh target root node |
| `reductionMappingRule` | `Reduction_MappingRule` | Replace any occurrence of a source node pattern with a template |
| `weavingMappingRule` | `Weaving_MappingRule` | Inject generated nodes into an existing target node |
| `patternReductionRule` | `PatternReduction_MappingRule` | Advanced — match by pattern rather than concept |
| `createRootRule` | `CreateRootRule` | Produce a brand-new root with no input (ref `templateNode` → the root template, optional `conditionFunction`, ref `label`); the template has no `node`, so its loops start from `genContext.inputModel.roots(C)` |
| `dropRootRule` | `DropRootRule` | Exclude a source root from the output |
| `dropAttrubuteRule` | `DropAttributeRule` | Keep the attributes of one concept (ref `applicableConcept`, `applyToSubConcepts`, optional `condition`) from being copied into the output; attributes of input nodes are copied by default (below). The role keeps MPS's historical typo "Attrubute" |
| `referenceReductionRule` | `ReferenceReductionRule` | Rewrite references without rewriting node |
| `preMappingScript` / `postMappingScript` | `MappingScriptReference` | Scripts run before/after the templates |
| `mappingLabel` | `MappingLabelDeclaration` | Declare labels used for cross-referencing generated nodes |
| `condition` | `MappingConfiguration_Condition` | Apply the whole configuration only when this returns true (below) |
| `generationParameters` | `GeneratorParameterReference` | Parameters the configuration reads. Their values come from the make's `GenerationParametersProvider`, which make facets fill in `Generate.configure`; `mps_mcp_alter_nodes` MAKE adds none of its own, and a parameter no facet sets reads `null` (there is no default) |

Each rule has an `applicableConcept` (or a pattern) and either:

- a `template` reference pointing to a standalone `TemplateDeclaration`, **or**
- for `Root_MappingRule`, a `template` reference pointing to any target-language root node (e.g. a BaseLanguage `ClassConcept`) decorated with a `RootTemplateAnnotation`, which marks that root as a template, **or**
- for `Reduction_MappingRule`, an inline `ruleConsequence` child of concept `InlineTemplateWithContext_RuleConsequence` (or `InlineTemplate_RuleConsequence`) carrying the replacement subtree directly — no separate `TemplateDeclaration` needed. Prefer the inline form for small, one-off reductions.

> A `RootTemplateAnnotation` only *marks* the root as a template — it does not by itself register a mapping. The annotated root must be referenced by a `Root_MappingRule.template`; otherwise MAKE succeeds but emits nothing for that root.

### `Root_MappingRule.keepSourceRoot`

This property is typed `Options_DefaultTrue` with enum literals `default_`/`true_`, but the type name is misleading: the **default literal is `default_`, which behaves as `false`**. Only the explicit `true_` literal keeps the source root.

- `default_` (i.e. `keepSourceRoot = false`) — the source root is **consumed**: it is excluded from the copy-roots phase and the rule's output **replaces** it. This is what you almost always want for a root-to-root mapping that transforms one document into another (e.g. replacing a `StateChart` root with an `<scxml>` document). Getting this wrong leaves a stray, un-generatable copy of the source root in the output.
- `true_` (`keepSourceRoot = true`) — the source root **persists**: in addition to the rule's output, the source root is copied into the output and may be matched by other rules.

Subtlety: if the rule body dismisses itself via `DismissTopMappingRuleException`, a consumed root is restored by copying, so dismissal does not leave the output short a root.

An input root that no `Root_MappingRule` consumes (none applies, or `keepSourceRoot`) is copied into the output unless a `DropRootRule` matches it — add one (with the opposite condition) for roots that must produce nothing.

## Attributes of input nodes reach the output: `DropAttributeRule`

An attribute (annotation) on an input node is copied onto the output nodes of the reduction or root mapping rule
applied to that node, and it rides along with nodes the generator copies. A language's own annotation, such as a
review comment attached to an expression, is therefore carried from step to step and normally reaches the final
transient model, attached to the output node; an enclosing template that does not copy the node drops it.
TextGen skips an attribute concept that has no TextGen of its own, so the generated text does not change and the make
reports nothing; only the step models show it (`references/debugging-misgeneration.md`). A reference inside the
copied attribute is redirected like any copied reference: to the output of its target, even when that output is of
another kind (a comment that pointed at a `State` then points at the class generated from that state).

To keep an attribute out of the output, add a `DropAttributeRule` to the `MappingConfiguration` of a generator that
runs in the step where the annotated nodes are first transformed:

```json
{ "concept": "jetbrains.mps.lang.generator.structure.DropAttributeRule",
  "references": [ { "role": "applicableConcept",
                    "target": "r:<structureModelUUID>(<lang>.structure)/<conceptDeclarationNodeId>" } ] }
```

`applyToSubConcepts` (default false) extends it to subconcepts; the optional `condition`
(`DropAttributeRule_Condition`) gets `node` (the attribute) and `genContext`. The attribute then stays only in the
input copy (`@0`). A reduction rule on the attribute concept with an `AbandonInput_RuleConsequence` is not
equivalent: the copied attribute reaches the step's first output model, and the rule removes it only in an extra
micro-step.

## A mapping configuration that applies only to some models: `condition`

A `MappingConfiguration` with a `condition` (`MappingConfiguration_Condition`, `boolean`, parameter `genContext`
only) is used only for input models for which it returns true. MPS evaluates it once per major step (not per
micro-step), on the step's input model, before the step's scripts and rules run; a false answer drops all the
configuration's rules and scripts for that step. The drop shows only as an info-level log line ("drop mapping
configurations (not applicable)"); `mps_mcp_generation` `PLAN` still lists the configuration, because the static plan
holds every candidate. Test the model with `genContext.inputModel` or `genContext.originalInputModel`: `.name` (smodel
`Model_GetLongNameOperation`) is the original model's long name in both, without the transient `@…` stereotype, e.g.
`genContext.inputModel.name.endsWith(".legacy")`. Configurations of one generator share its mapping labels, so a rule
in the conditional configuration can read a label that another configuration writes, in the same step. Put an
optional feature of a generator in such a configuration rather than repeating the test in each rule's
`conditionFunction`.
