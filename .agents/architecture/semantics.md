# Semantics, checks and diagnostics

[Architecture index](README.md) · [Language definitions](languages.md) · [Editor](editor.md) · [Tests](testing.md)

## Diagnose one node

Suppose a variable reference is missing from completion, then shows an error after paste. Start with the actual node, parent, link, target and containing model. Different services answer different questions. A successful paste proves little about semantic validity.

| Question | Definition to inspect | Runtime or consumer |
| --- | --- | --- |
| Can this role hold that node? | [Structure](../../languages/languageDesign/structure/) fixes the target concept and multiplicity. Check inheritance, abstractness and rootability. | `StructureChecker` in [project-check](../../core/project-check/) checks the resulting tree. |
| Is it allowed here? | The language's `.constraints` aspect defines placement rules such as `canBeChild`, `canBeParent`, `canBeAncestor` and `canBeRoot`. Property constraints validate or customize values. | [Constraints runtime](../../core/aspects/constraints/) and `ConstraintsChecker`. Inspect both the inserted concept and its context. |
| Which declarations are candidates? | A reference scope restricts the eligible targets. `NodeReferentConstraint` and `NodeDefaultSearchScope` are two places to look. [lang.scopes](../../languages/languageDesign/scopes/) supplies scope constructs. | `ReferenceScopeHelper`, `ReferenceScopeProvider` and `RefScopeChecker`. Compare the resulting scope with the [completion menu](editor.md), which can further filter it. |
| What does the node compute? | [Behavior](../../languages/languageDesign/behavior/) defines `ConceptBehavior`, constructors and concept methods. Other aspects call them. A virtual method can select an override according to the receiver's concept. | [Behavior API and runtime](../../core/aspects/behavior/) include `BehaviorRegistry`. Check the receiver and inherited implementations for a defect shared by several callers. |
| What type does it have or require? | [Typesystem](../../languages/languageDesign/typesystem/) inference rules constrain types. Subtyping, comparison, replacement and operation rules affect compatibility. | [TypecheckingFacade](../../core/typechecking/source/jetbrains/mps/typechecking/TypecheckingFacade.java) exposes queries and sessions. [typesystemEngine](../../core/typesystemEngine/) contains the rules manager, subtyping and incremental computation. |
| Can control reach this read before a write? | [Data flow](../../languages/languageDesign/dataFlow/) builders emit reads, writes, jumps, labels and returns. [Analyzers](../../languages/languageDesign/analyzers/) compute facts over that instruction graph. | [dataFlowRuntime](../../languages/languageDesign/dataFlowRuntime/) contains the framework, instructions and analyzers. A checking rule can report the result. |
| Why is there a warning, and who supplies the fix? | A `NonTypesystemRule` can report a problem without inferring a type. [Feedback](../../languages/languageDesign/feedback/) and [messages](../../languages/languageDesign/messages/) customize diagnostics. A quick fix attaches an operation to a reported problem. | [Feedback runtime](../../core/aspects/feedback/), editor highlighting and the Model Checker consume reports. Check the rule, message and target node separately. |

## Reference scopes

The YouTrack **scopes** subsystem covers which declarations a reference can resolve to at a particular site. Start with the referencing node, link and surrounding context. For example, a local variable can be in scope at one statement and unavailable at another in the same block.

Check the reference constraint and the target concept's default scope. For an inherited scope, trace which ancestor supplies candidates and which child the request came through. [lang.scopes](../../languages/languageDesign/scopes/) defines constructs such as `ParentScope` and `CompositeWithParentScopeExpression`. Check the [scope runtime](../../languages/languageDesign/scopes/runtime/) when unrelated languages share a failure. If the target is in scope but absent from completion, inspect the [substitute menu](editor.md#what-handles-an-input).

## Interpreting results

**Scope** has several meanings. A module's dependency closure controls visibility. A reference scope selects legal declarations at a particular site. A search scope restricts where Find Usages looks. A language scope in typechecking determines which language rules participate. Widening one need not change another.

**Constraints** also appear at two levels. [Language constraints](../../languages/languageDesign/constraints/) include the original `lang.constraints` definitions under `legacy` and the rule-based languages under `rules`. Type equations and inequalities are constraints solved during type inference. Inspect the kind of failed check before editing a rule.

For **types**, distinguish the inferred type of an expression, the expected type at its insertion site and the question of whether one fits the other. Use the running typechecker to answer these questions. `mps_mcp_query_nodes` provides `GET_TYPE` and `GET_EXPECTED_TYPE`. `mps_mcp_query_types` provides subtype, coercion, common-supertype and explanation queries. A list of applicable rules alone cannot predict their combined result.

## How an error reaches the user

* [MPSProjectValidation](../../core/project-check/) installs a `CheckerRegistry` with structure, model properties, module and constraints checks. Other components can contribute checks. An unresolved import may first appear as many broken references.
* [Editor typechecking integration](../../editor/typesystemIntegration/) separates `TypesEditorChecker` and `NonTypesystemEditorChecker`. The highlighter reports problems on cells. Check whether the rule runs on the fly and whether the updated subtree was rechecked. [typesystemUi](../../workbench/typesystemUi/) provides inspection UI such as the supertypes tree.
* [mps-modelchecker](../../plugins/mps-modelchecker/) provides audit settings and commands. A whole-model check can cover nodes outside the open editor. Compare the scope, enabled checks and deployed languages with a focused `mps_mcp_check_root_node_problems` result.

Two solutions contain a model named `jetbrains.mps.ide.modelchecker`. Use the model reference from the owning solution to disambiguate MCP lookups.

| Owning solution | What to inspect |
| --- | --- |
| [`jetbrains.mps.ide.modelchecker.platform`](../../plugins/mps-modelchecker/platform/) | The `ModelChecker` tool window is a `TabbedToolDeclaration`. |
| [`jetbrains.mps.ide.modelchecker`](../../plugins/mps-modelchecker/solution/) | The abstract `SpecificChecker` class and concrete checks such as `UnresolvedReferencesChecker` live here. |

## Small reproductions

Use [testBehavior](../../testbench/modules/testBehavior/) for dispatch, [testConstraints](../../testbench/modules/testConstraints/) for placement and rule constraints, [testDataFlow](../../testbench/modules/testDataFlow/) for instruction analysis and [testSubtyping](../../testbench/testsolutions/testSubtyping/) for type compatibility. [messagesCustomization](../../samples/messagesCustomization/) demonstrates feedback customization. When changing a rule, exercise a valid and an invalid consumer after rebuilding the language.

See [type queries](../skills/mps-mcp-workflow/references/analysis-tools/type-queries.md), [typesystem rules](../skills/mps-aspect-typesystem/SKILL.md), [constraints](../skills/mps-aspect-constraints/SKILL.md) and [data flow](../skills/mps-aspect-dataflow/SKILL.md).
