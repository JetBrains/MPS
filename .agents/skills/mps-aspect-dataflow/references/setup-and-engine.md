# Dataflow Setup and Engine Invocation

## Language and Module Setup

- Used language in the dataflow model: `jetbrains.mps.lang.dataFlow` (`l:7fa12e9c-b949-4976-b4fa-19accbc320b4`)
- Model lives in a dedicated model (e.g., `<language>.dataFlow`) inside the language solution
- The body uses BL constructs — `jetbrains.mps.baseLanguage` must also be a used language (usually already a transitive dependency)

## How MPS Invokes Builders

1. Looks up the `DataFlowBuilderDeclaration` for the node's concept.
2. Calls the builder body with `node` bound to the AST node.
3. Collects emitted instructions to build a control-flow graph.
4. Analyses the graph for unreachable code, uninitialised reads, etc.

Step 1 walks the concept itself and then, breadth first, its super-concepts and interfaces, and takes the first one that has a builder for the current builder mode (`MPSProgramBuilder.doBuild`; a builder whose `modes` do not match is skipped, and a builder with no `modes` is used when no builder of that concept matches the mode). If none has, the node emits nothing and its children are not visited at all; there is no fallback that delegates to the children. `mps_mcp_query_dataflow` `PRINT_PROGRAM` on the enclosing method shows it: no instruction has a `source` inside that node.
