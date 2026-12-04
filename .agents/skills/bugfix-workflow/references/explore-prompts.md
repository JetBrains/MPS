# Phase 3 — Parallel Explore Agent Prompts

When independent Explore agents are available, launch 2–3 focused MPS investigations:

- **Reproduction path**: “Trace the path described in issue `<issue-id>` from entry point to failure. Return relevant files and line ranges, including assumptions and state transitions.”
- **Similar handling**: “Find analogous cases and existing error handling for issue `<issue-id>`. Return relevant files, line ranges, and the invariant or pattern they establish.”
- **Test coverage**: “Find tests covering this subsystem or path. Return test files, method names, and identify the smallest useful regression-test location.”

Read every source file returned and synthesize the findings; agent summaries are not a substitute for inspecting the code. The analysis itself does not add or edit tests: if the user asked for reproduction tests, they already exist from Phase 2 — give their location and failure output to the Explore agents; otherwise only identify and describe a possible test. Test cases covering the fix are written in Phase 6, after the Phase 4 authorization.

Only when platform behavior is needed and the platform source checkout has been version-matched using `platform-sources.md`, launch a separate Explore agent:

- “In the IntelliJ platform sources at `<absolute platform path>`, inspect the APIs/classes used by the MPS path above. Could platform behavior explain the symptom? Return evidence with file and line references; do not assume a different platform revision is representative.”

If the host cannot spawn Explore agents, perform the investigations sequentially, time-box them, and state that the analysis was single-threaded. This fallback is separate from the independent reviewer protocol; do not describe an Explore agent as a reviewer.
