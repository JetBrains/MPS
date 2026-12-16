# Domain vocabulary and relationships

[Architecture index](README.md) · [Platform](platform.md) · [Language families](languages.md)

## What contains what?

```text
Project --selects--> modules <--registered in-- repository
Module --owns--> models --contain--> root nodes
Node --owns through containment links--> child nodes
Node --points through reference links--> target nodes
Node --is an instance of--> concept --belongs to--> language
Language module --owns--> aspect models --describe--> concepts and rules
Generator module --owns--> template models --transform--> program models
```

A **model** is a forest of abstract syntax trees (ASTs). Following parent links from any attached child leads to exactly one root. Following references can cross roots and models, revisit a node or encounter a missing target. Traverse containment for a subtree, references for dependencies and incoming references for usages.

| Term or alias | Meaning and consequence |
| --- | --- |
| Repository, `SRepository` | Lookup and model access context. A project can resolve modules beyond those listed in its project view. |
| Module, `SModule` | Unit of dependencies, model roots and facets. IDEA's build modules and MPS modules have separate definitions. Matching directory names do not establish identity. |
| Solution | MPS module for programs or libraries. A sandbox, test host, runtime library and plugin solution can all be solutions with different dependencies and facets. |
| Language module | Owns the definition of a domain-specific language (DSL). `SLanguage` represents the language in the runtime API. A language can have several generators. |
| Generator | Module that defines transformations. The word also refers to the [engine](generation.md) running them. A generator may be standalone. |
| DevKit | Reusable bundle of exported languages, solutions and extended DevKits. [core/devkits](../../core/devkits/) includes `jetbrains.mps.devkit.language-design` and aspect-specific bundles. The IDE's [DevKit plugin](services.md) supplies tools. |
| Module facet | Capability or settings attached to a module, such as Java compilation or tests. A Make facet groups build targets. |
| Model root, `ModelRoot` | Module configuration and implementation for discovering models from a source. A **root node** is a top-level program element inside one of those models. |
| Model, `SModel` | Named unit of storage, imports and generation. Its **stereotype** distinguishes uses such as `@tests`, `@generator` or `@genplan`. Keep this suffix in lookups. |
| Virtual folder / virtual package | A virtual folder groups modules in a project. A virtual package groups root nodes in a model. Neither changes containment or disk paths. In MCP root search results, `virtualFolder` reports the root node's virtual package. |
| Aspect | A perspective on a language, often a model named `<language>.editor` or `<language>.typesystem`. The aspect model itself uses a language such as `jetbrains.mps.lang.editor`. |
| Descriptor | Context matters. A module descriptor records configuration. A runtime aspect descriptor exposes compiled definitions. A `@descriptor` model provides a model representation of module information. |

## What describes a node?

A declaration is itself a node. For example, `ClassConcept` is declared in `jetbrains.mps.baseLanguage.structure` by an instance of `ConceptDeclaration`. That declaration describes the concept whose instances are individual classes. `ConceptDeclaration` in turn is defined in `jetbrains.mps.lang.structure.structure`. This distinction determines whether to find instances of a concept or usages of its declaration.

| Vocabulary | Relation to the instance |
| --- | --- |
| Concept, abstract concept, interface concept | A concrete node has one concept. A concept can extend a superconcept and implement interfaces. Inherited features also apply. Rootability permits top-level use. Abstract declarations cannot supply concrete instances. |
| Property, `SProperty` | Named scalar value with a data type, for example a string, boolean or enumeration. A property's default and the explicit value stored on the node may differ in representation. |
| Link, role, aggregation | A link declares a feature, its role names the slot. A containment link owns children of a permitted concept with a cardinality such as optional, mandatory or repeated. A reference link associates a target without taking ownership. |
| Attribute | Annotation attached to a node or feature, itself modeled as a node. Editors and transformations can give it special treatment. |
| Name, alias, presentation | A name can be a node property. A concept alias supplies notation such as a keyword. A presentation is the text computed for a particular context, for example a completion item. None guarantees uniqueness. |
| Concept vs inferred type | The concept of a numeric expression describes its syntax. Its type is a result computed by the [typesystem](semantics.md), itself often a node. |
| Cell vs node | A cell renders or edits part of a projection. A node can produce many cells. A reference cell can display a property of another node. See [editor](editor.md). |

## From editor notation to a declaration

These aliases come from structure models in the live project. Use the concept name to search generated code or query declarations. The last column names the defining language after the `jetbrains.mps.` prefix. For example, the definition of “Checking Rule” is in `jetbrains.mps.lang.typesystem.structure`. To find a particular check on a class, look in the consumer language's `.typesystem` aspect.

| Displayed alias | Concept | Defining language |
| --- | --- | --- |
| Concept / Interface Concept | `ConceptDeclaration` / `InterfaceConceptDeclaration` | [lang.structure](languages.md) |
| Concept Behavior | `ConceptBehavior` | [lang.behavior](semantics.md) |
| Node Factories / Paste Wrappers | `NodeFactories` / `PasteWrappers` | [lang.actions](editor.md) |
| default search scope | `NodeDefaultSearchScope` | [lang.constraints](semantics.md) |
| Checking Rule / Inference Rule | `NonTypesystemRule` / `InferenceRule` | [lang.typesystem](semantics.md) |
| `typeof` / `:==:` / `:<=:` | `TypeOfExpression` / `CreateEquationStatement` / `CreateLessThanInequationStatement` | [lang.typesystem](semantics.md) |
| Data Flow Builder | `DataFlowBuilderDeclaration` | [lang.dataFlow](semantics.md) |
| Finder / add result | `FinderDeclaration` / `ResultStatement` | [lang.findUsages](services.md) |
| Tool / Group | `ToolDeclaration` / `ActionGroupDeclaration` | [lang.plugin](services.md) |
| mapping configuration / create root | `MappingConfiguration` / `CreateRootRule` | [lang.generator](generation.md) |
| `$COPY_SRC$` / `$MAP_SRC$` | `CopySrcNodeMacro` / `MapSrcNodeMacro` | [lang.generator](generation.md) |
| persist/synchronize checkpoint | `Checkpoint` | [lang.generator.plan](generation.md) |
| Concept Text Gen | `ConceptTextGenDeclaration` | [lang.textGen](generation.md) |
| has error / has type | `NodeErrorCheckOperation` / `NodeTypeCheckOperation` | [lang.test](testing.md) |

Aliases can repeat. For example, several languages expose a parameter as `node`. Resolve it in the enclosing expression or rule before using the concept in a query.

## Identity and lookup

* A live `SNode` belongs to a particular model state. Keep an `SNodeReference` across reloads or deferred work and resolve it under model access. It identifies a node by model reference and node ID. A move across models can change that address. An `SReference` is the actual outgoing edge at a role.
* A concept reference identifies the language concept. Its declaration's **source node reference** identifies a node in a structure model. Use the former for instance searches and the latter for searches for references to the declaration. In MCP output, `c:` denotes a concept. A node reference includes a model reference and a node ID.
* A qualified name is often enough to navigate. Use the persistent reference to disambiguate. For example, `jetbrains.mps.ide.build` names both a solution and a model. MCP resolves a plain model name before a module name. A shorthand like `j.m.l.core` usually expands to `jetbrains.mps.lang.core`. Verify the expansion.

## Which dependency is missing?

| Desired effect | Relationship to inspect |
| --- | --- |
| Store nodes using language L | Consumer model uses L directly or via a DevKit. |
| Refer to a declaration in another model | Consumer imports that model, its module can see the provider, and the reference scope admits the declaration. |
| Use foreign concepts in a language definition | Check the language extension relationship and the aspect model's languages and imports. Concept inheritance is a separate decision. |
| Supply common declarations to users of L | L exposes an accessory model, for example a library of predefined values. |
| Call helpers from generated code | L declares runtime solutions and the relevant [dependency closure](platform.md) reaches their classes. |
| Make an IDE command appear | Check [plugin registration and activation](services.md), action group membership and action context. |

The [Open API](../../core/openapi/source/org/jetbrains/mps/openapi/) defines the JVM contracts. See also [model dependencies and accessories](../skills/mps-aspect-accessories/SKILL.md) and [reference formats](../skills/mps-mcp-workflow/references/reference-formats.md).
