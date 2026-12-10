# Generator and Migration Tests

## Generator tests

Generator output is tested with a `GeneratorTest` root of `jetbrains.mps.lang.test.generator`, not with
a `NodesTestCase`: see `references/generator-test.md`.

`assertNodesMatch` (`AssertMatch`) in a `NodesTestCase` compares two nodes the test already has. Use it
for a generator *utility* called directly, e.g. `QuotationConverterTest` in
`testbench/testsolutions/quotation.test/models/generationTest@tests.mps` (MPS source repository)
compares `QuotationConverter.convert(input)` with an expected snippet. It does not run a generation.

## `MigrationTestCase`

Migration scripts are tested with a `MigrationTestCase` root: inputs in the old shape, the scripts to run in order,
and the expected outputs. The verified recipe (blueprint, the "Generate Output from Input" intention, running it, and
the trap of an upgrade that migrates the test's own inputs) is `references/migration-test-case.md`.
