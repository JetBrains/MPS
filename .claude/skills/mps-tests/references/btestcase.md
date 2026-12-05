# `BTestCase` (Plain JUnit)

For testing hand-written runtime/library code (a runtime solution's helper class, for instance), write a `BTestCase` root. `BTestCase` is a rootable concept that extends BaseLanguage's `ClassConcept`; it is not an annotation on a class. Its `testCaseName` names the test (the root, and the generated JUnit class, are named `<testCaseName>_Test`), and its `testMethodList` (`TestMethodList`) holds the `TestMethod`s. Each `TestMethod` has a `methodName` (the generated JUnit method is `test_<methodName>`), a `returnType` (`VoidType`) and a `body`. `beforeTest` / `afterTest` are the `@Before` / `@After` methods. Ordinary members (fields, helper methods) go into the inherited `ClassConcept` roles.

The test model imports the model of the class under test (`mps_mcp_model_dependency`, which also adds the module dependency). Insert the root with `mps_mcp_insert_root_node_from_json`; it adds `jetbrains.mps.baseLanguage.unitTest` and `jetbrains.mps.baseLanguage` as used languages.

```json
{"concept": "jetbrains.mps.baseLanguage.unitTest.structure.BTestCase",
 "properties": [{"name": "testCaseName", "value": "Prices"}],
 "children": [{"role": "testMethodList", "nodes": [{"concept": "jetbrains.mps.baseLanguage.unitTest.structure.TestMethodList",
   "children": [{"role": "testMethod", "nodes": [{"concept": "jetbrains.mps.baseLanguage.unitTest.structure.TestMethod",
     "properties": [{"name": "methodName", "value": "wholeEuros"}],
     "children": [
       {"role": "returnType", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.VoidType"}]},
       {"role": "body", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.StatementList", "children": [{"role": "statement", "nodes": [
         {"concept": "jetbrains.mps.baseLanguage.unitTest.structure.AssertEquals", "children": [
           {"role": "expected", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.StringLiteral", "properties": [{"name": "value", "value": "2.00 EUR"}]}]},
           {"role": "actual", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.StaticMethodCall",
             "references": [{"role": "classConcept", "target": "<class ref>"}, {"role": "baseMethodDeclaration", "target": "<method ref>"}],
             "children": [{"role": "actualArgument", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant", "properties": [{"name": "value", "value": "200"}]}]}]}]}]}]}]}]}]}]}]}]}]}
```

The nesting is deep: generate the blueprint with `mps-node-editing`'s `scripts/blueprint.py` rather than writing it by hand. Run it like any test model: make the test solution, `mps_mcp_create_run_configuration(modelReference=<test model>)`, then execute the configuration (`mps-run-configurations`). The output lists `test_<methodName>` per method, and a passing run exits with code 0.

## Assertion concepts

All live in `jetbrains.mps.baseLanguage.unitTest.structure`:

- `AssertTrue`, `AssertFalse`
- `AssertEquals`, `AssertSame`
- `AssertIsNull`, `AssertIsNotNull`
- `AssertThrows`
- `Fail`, `Message`

## Examples

In the MPS sources, the models of the solution under `testbench/testsolutions/collections_unittest/` (read them with `mps_mcp_get_compact_project_structure`, never as `.mps` text).

These tests run as ordinary JUnit; they do **not** need a `@tests` model stereotype, but most projects keep them in one for consistency.

- **No live `SNode` / repository platform singletons.** `BTestCase` runs plain JUnit without bootstrapping MPS repository or `NodeIdentityComponent` singletons, so `new node<C>()` or live model manipulation throws `NullPointerException` — use `NodesTestCase` whenever a test creates or inspects `SNode`s.
- **Author assertions as `unitTest` nodes, not `org.junit.Assert.*` Java calls.** `mps_mcp_parse_java_and_insert` leaves bare or qualified `org.junit.Assert.assertTrue(...)` calls unresolved in `@tests` bodies unless JUnit stubs are manually imported; insert `AssertTrue` / `AssertFalse` / `AssertEquals` / `Fail` blueprints instead.

## Concept summary

| Concept | Purpose |
|---|---|
| `BTestCase` | Root concept (extends `ClassConcept`) for a JUnit test class `<testCaseName>_Test`; `testMethodList` holds the tests |
| `TestMethodList` | The `testMethodList` child of a `BTestCase` |
| `TestMethod` | `@Test`-equivalent method |
| `BeforeTest` | `@Before` setup |
| `AssertTrue` / `AssertFalse` | Boolean assertions |
| `AssertEquals` / `AssertSame` | Equality assertions (with optional `Message`) |
| `AssertIsNull` / `AssertIsNotNull` | Nullability assertions |
| `AssertThrows` | Expected-exception block |
| `Fail` | Unconditional failure |

Language id: `jetbrains.mps.baseLanguage.unitTest` → `f61473f9-130f-42f6-b98d-6c438812c2f6`.
