# Phase 2 — Reproduction Tests

Reproduction tests show the reported problem before anyone explains it. They are written only when the user asked for them in Phase 0.5, and they are the only project files written before the Phase 4 implementation authorization.

## Proposing the location (Phase 0.5)

The proposal attached to the up-front question names:

- the module and the test model or source root, as a path the user can open;
- the kind of test: a JUnit class in a Java/Kotlin test module, or a `NodesTestCase`, `EditorTestCase`, `GeneratorTest`, or `MigrationTestCase` in an MPS `@tests` model;
- whether an existing test class or root is extended or a new one is created, and its proposed name;
- the suite or run configuration that executes it locally, and whether TeamCity will pick it up without further registration.

Prefer the test module that already covers the subsystem over a new one. Find it with a few read-only lookups (the tests next to the classes or language named in the issue, `get_run_configurations`); `.agents/quality-gates.md` describes the suites and their launch limits. A new test module is a last resort: it needs build-script registration (`build-script-sync.md`) and usually a TeamCity suite entry, so say that in the proposal.

## Writing the tests

- Encode the report, not a theory: the steps, input, and expected versus actual behavior from the issue, its comments, and its attachments. Use attached models or samples as fixtures where possible, reduced to what the problem needs.
- Keep the set small: one test per distinct reported symptom. Variations and edge cases belong to the test cases of Phase 6.
- Name the tests after the behavior and mention the issue ID where the surrounding tests do so.
- Follow the conventions of the surrounding tests. For `@tests` models load `mps-tests`; edit them with `mps_mcp_*` tools only.
- Touch no production code. If the problem cannot be reached without a production change (for example, a missing test hook), stop and report that instead of making the change.

## Running and classifying

Run the new tests with the narrowest gate from `.agents/quality-gates.md` and classify each:

| Outcome | Meaning | Next |
|---|---|---|
| Fails as reported | Reproduced: the failure matches the issue (same exception, same wrong result). | Keep the output as the baseline; continue with Phase 3. |
| Fails for another reason | The test is wrong or hits a different problem. | Correct the test. If it reveals a separate defect, tell the user; do not fold it into this fix without agreement. |
| Passes | Not reproduced on this base. | Check the target version and base, the environment in the report, and whether the issue is already fixed (prior art). Report and ask whether to refine, continue without reproduction, or stop. |
| Cannot be written or run | Not feasible: needs UI or timing that cannot be made deterministic, an external environment, or a harness that does not exist. | Stop after a reasonable attempt, explain the concrete obstacle, and ask how to proceed. |

A launch limitation described in `.agents/quality-gates.md` (for example the `myEnv`/`myProject` null signature) is not a reproduction; run the test through the right suite or ask the user to run it.

## Report

```text
Reproduction tests: <N> created in <location> | declined | not feasible
- Tests: <class or root names and what each asserts>
- Run: <suite / run configuration / command>
- Outcome: <reproduced | not reproduced | not feasible>, with the failure excerpt or the reason
- Open points: <uncertainties, separate defects noticed, or none>
```

## Afterwards

- The tests stay as written, failing, until the fix. Do not disable, ignore, or weaken them to get a green run, and do not commit or push them on their own.
- Phase 3 uses the failure output as evidence. Change a reproduction test during analysis only if it asserts the wrong thing, and say what changed and why.
- In Phase 6 the same tests must pass with the fix; they are reviewed together with it in Phase 7.
