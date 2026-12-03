# Phase 2 — Parallel Explore Agent Prompts

When independent Explore agents are available, launch 2–3 focused MPS investigations:

- **Reproduction path**: “Trace the path described in issue `<issue-id>` from entry point to failure. Return relevant files and line ranges, including assumptions and state transitions.”
- **Similar handling**: “Find analogous cases and existing error handling for issue `<issue-id>`. Return relevant files, line ranges, and the invariant or pattern they establish.”
- **Test coverage**: “Find tests covering this subsystem or path. Return test files, method names, and identify the smallest useful regression-test location.”

Read every source file returned and synthesize the findings; agent summaries are not a substitute for inspecting the code. During analysis, identify and describe a possible regression test only. Do not add or edit a test before the Phase 3 implementation authorization. After authorization, add the test and, where practical, run it before the production fix to demonstrate the failing baseline.

Only when platform behavior is needed and the platform source checkout has been version-matched using `platform-sources.md`, launch a separate Explore agent:

- “In the IntelliJ platform sources at `<absolute platform path>`, inspect the APIs/classes used by the MPS path above. Could platform behavior explain the symptom? Return evidence with file and line references; do not assume a different platform revision is representative.”

If the host cannot spawn Explore agents, perform the investigations sequentially, time-box them, and state that the analysis was single-threaded. This fallback is separate from the independent reviewer protocol; do not describe an Explore agent as a reviewer.
