## 5. Local Validation Report template

Include in Phase 6, pass verbatim to the Phase 7 reviewer (`references/review-cycles.md`), and cite before Phase 8 push (or with `not validated — <reason>` if push is declined):

```text
Local validation — checkout `<worktreePath>` (branch `<branch>`, release base `<baseCommit>`, analyzed `<analysisCommit>`, JDK 25)
- Diagnostics & generation: <IDEA get_file_problems / mps_mcp_check_root_node_problems / MAKE / IDE log WARN+ check>
- Build-script sync: <not needed | checked, in sync | repaired & regenerated: files>
- Runner provenance & Ant XML: <IDEA JUnit on worktree classes | isolated live MPS on worktree classes | Ant with fresh mps_home + fresh TEST-*.xml (<files>: tests=N, failures=0, errors=0, verified <testcase>) | N/A>
- Reproduction tests (Phase 2): <passed (<names>) | declined | not feasible>
- Fix test cases (Phase 6): <passed (<names>); fail-before-fix: verified / not practical (<reason>) | skipped (<per-change reason>) | declined>
- Dependency review: <no dependency change | declarations changed; “Review the change” steps 1–5 results; step 6: CoreTestSuite / headless / plugin-absent checks run, or why skipped>
- CI suite registration: <verified in <suite or build/tests/mps*.xml> | N/A>
- Neighboring local suites: <configurations/commands run -> pass/fail counts; for a whole-suite run, failing names compared with the baseline: <N> new, <M> no longer failing>
- History reconciliation: <unchanged | old/new HEAD and remote SHA; non-ticket commits, patch equivalence, and checks repeated/retained per references/revision-drift.md>
- IDE-written files left out of the diff: <paths | none>
- Plan files left out of the diff: <paths under .agents/plans/ | none>
- Remaining local issues: <none | pre-existing on release base <baseCommit> (<evidence>) | caused by non-ticket commits <SHAs> (<evidence; user's decision>) | launch limitation (<details>)>
```
