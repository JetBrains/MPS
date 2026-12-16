# Tests and examples

[Architecture index](README.md) · [Build clients](build.md) · [Local quality gates](../quality-gates.md)

Select the smallest test that observes the failing boundary. The language of the test, the environment it runs in and the build that discovers it are independent choices.

## JVM suites

The [suite sources](../../testbench/tests/jetbrains/mps/testsuites/) show membership and setup. The [IDEA configurations](../../.idea/runConfigurations/) supply module classpaths, VM options and prerequisite artifacts.

| Suite or configuration | Environment and useful cases |
| --- | --- |
| `NoPlatformTestSuite` | Plain JUnit suite for isolated algorithms and utilities. Examples include generation planning, matcher behavior, styles and VFS paths. |
| `CoreTestSuite` | Initializes `MpsEnvironment` with test mode and Kotlin support. Covers class loading, module reload, compiler and Make behavior. |
| `PlatformTestSuite` | Initializes `IdeaEnvironment` for IntelliJ-dependent behavior including EDT execution, deployment, disk conflicts and VCS integration. |
| [EditorTestSuite](../../editor/editor-runtime/tests/jetbrains/mps/nodeEditor/EditorTestSuite.java) | Focused editor runtime tests for cells, traversal, menu actions and layout. Language-specific interaction belongs in a model test when it requires a real projection. |
| `CheckProjectStructure`, `AuditConstraints`, `AuditTypeSystem` | Project-wide checks. The [testbench solution](../../testbench/jetbrains.mps.testbench/) defines runners and audit suites. These complement a focused regression case. |
| [JpsMakeTestSuite](../../jps/jps-plugin/testSrc/jetbrains/mps/jps/make/tests/JpsMakeTestSuite.java) | Generation and build behavior under JPS. Use [JPS fixtures](../../testbench/jps/) and plugin test data. |

[core/tool/environment](../../core/tool/environment/) supplies reusable environment configuration and project strategies. `PushEnvironmentRunnerBuilder` passes an initialized environment to participating tests. [testbench/sources](../../testbench/sources/) contains hand-written helpers such as `TestModuleFactory`. A null environment in a test started alone can indicate missing suite setup. Inspect the runner before drawing a conclusion about production behavior.

## MPS model tests

[plugins/mps-testing](../../plugins/mps-testing/) defines test languages and support. Look for a test solution with a `tests` facet and a model whose full name ends in `@tests`. Keep the stereotype in MCP calls. Test roots generate executable tests, while input and expected models can live beside them. [mps-junit5](../../plugins/mps-junit5/) supplies libraries and stubs. [Execution configurations](../../plugins/execution-configurations/junit/) supply JUnit launching.

| Root concept | Observable behavior | Nearby examples |
| --- | --- | --- |
| `NodesTestCase` in `jetbrains.mps.lang.test` | Type, expected type, scope, error, warning or rule on specific nodes. Include a passing and failing context for a changed rule. | [Constraints](../../testbench/modules/testConstraints/) and [typesystem tests](../../testbench/testsolutions/typesystem.test/) |
| `EditorTestCase` | Start with a model and caret, perform actions or keystrokes, compare result tree and selection. | [Menu tests](../../testbench/testsolutions/editor.menus.tests/) and [editor test languages](../../languages.test/languageDesign/) |
| `GeneratorTest` in `jetbrains.mps.lang.test.generator` | Execute a transformation and match output against an expected model. A structural assertion on two existing nodes only tests the supplied trees. | [Generator fixtures](../../languages/languageDesign/generator/test/) and `jetbrains.mps.generator.tests` |
| `MigrationTestCase` | Upgrade input from an earlier language version, compare the expected result and check the migrated model. | [Migration tests](../../testbench/testsolutions/migration.test/) |
| `BTestCase` in `jetbrains.mps.baseLanguage.unitTest` | UnitTest Language models JUnit-style methods, setup and assertions against runtime or library code. | [BL unit tests](../../testbench/testsolutions/bl.unittest/) |

Use [testbench/modules](../../testbench/modules/) for cooperating test languages and solutions, [projects](../../testbench/projects/) for complete on-disk scenarios, [testsolutions](../../testbench/testsolutions/) for grouped suites and [ideatestsolutions](../../testbench/ideatestsolutions/) for IDE-specific cases. Also look under the feature itself, for example [diagram tests](../../plugins/mps-diagram-editor/test/) or [Build Language tests](../../plugins/mps-build/test/). Edit the test model through MPS MCP. Files in `test_gen`, `tests_gen` and `source_gen` may be generated from it.

## Discovery and execution

* **IDEA and MPS.** Use the existing IDEA suite for JVM tests and an MPS JUnit configuration targeting the test root or model for model tests. Follow [model tests](../skills/mps-tests/SKILL.md) and [run configurations](../skills/mps-run-configurations/SKILL.md). The [quality gates](../quality-gates.md) cover the local JDK, shared project locks, suite timeouts and log interpretation.
* **Distribution tests.** [build/test.xml](../../build/test.xml) unpacks artifacts and dispatches [test scripts](../../build/tests/). Look in `jetbrains.mps.ide.build.tests` for projects such as `mpsEditor` and `mpsTypesystem`. `jetbrains.mps.ide.build.tests.generatedTests` contains `mpsTestModules` and `mpsTestRefactoring`. If a test runs locally but is absent from CI, check discovery, suite membership and build inclusion independently.
* **MCP tools.** [McpToolsIntegrationTestSuite](../../plugins/mcp-tools/test/jetbrains/mps/agents/mcp/tools/integration/McpToolsIntegrationTestSuite.java) owns the environment for five groups covering contracts and skills, Java, languages, nodes and workspace operations. Register a test class in one group. Use `MCP_TESTS` on the suite for a focused local run. `SuiteRegistrationGuardTest` checks membership, `SkillCatalogReplicationTest` compares the two installed catalogs with the blueprint, and `SkillScriptsDriftTest` checks script contracts.

## Examples to start from

[Samples](../../samples/) are working examples of composition. [mps-samples](../../plugins/mps-samples/) handles opening and extracting them in the IDE. For a small language start with [the simplest language](../../samples/_theSimplestLanguage/). For a worked path through several aspects see [the calculator walkthrough](README.md#follow-one-real-program). Explore [generator_demo](../../samples/generator_demo/) for staged transformations, [customTestCases](../../samples/customTestCases/) for test extensions, [migrations](../../samples/migrations/) for evolution and [sampleFacet](../../samples/sampleFacet/) for module configuration. A similar sample helps identify the mechanism. A regression test should also assert the specific outcome that failed.
