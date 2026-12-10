# Local Test Execution, Suite Registration, and Pre-Review Gate

Complete this local gate at the end of Phase 6 inside `worktreePath` (`references/worktrees.md`), before Phase 7 code review and before Phase 8 push or personal builds. TeamCity remains mandatory for final sign-off (`references/teamcity-validation.md`).

For documentation-, comment-, or prose-only changes, state that no build or test gate applies (`.agents/quality-gates.md`) rather than running an unrelated suite.

One file per section, each self-contained. Read only the files for your job, and when you need more than one, Read them all in one parallel batch.

| Section | File |
|---|---|
| 1. Local test routing matrix | `references/local-tests/1-local-test-routing-matrix.md` |
| 2. Fail-before-fix and CI registration checks | `references/local-tests/2-fail-before-fix-and-ci.md` |
| 3. Mandatory Phase 6 pre-review gate checklist | `references/local-tests/3-mandatory-phase-6-pre-review.md` |
| 4. Classifying local test failures | `references/local-tests/4-classifying-local-test-failures.md` |
| 5. Local Validation Report template | `references/local-tests/5-local-validation-report-template.md` |
