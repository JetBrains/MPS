# Independent Review Cycles

Use this protocol when the user selected independent review. It applies before implementation (solution review) and after implementation (code review). A review is not user authorization to implement, commit, push, or write to YouTrack.

## Cycle protocol

1. Use a fresh, read-only reviewer subagent for each round. The reviewer must not edit files or approve actions on the user's behalf.
2. Give the reviewer the issue summary and description, relevant evidence and RCA, target/base/platform-version facts, and the complete proposal or change appropriate to that cycle. For solution review include alternatives, the recommended plan, test plan, and risks. For code review include the full diff from the recorded base commit (`git diff <base-commit> --`), every untracked file's full content, local inspection/test results, the reproduction baseline, the decision on test cases with its reasons, the build-script check result, and the applicable `.agents/workflow.md` Reviews and `.agents/conventions.md` rules. If the reviewer cannot access the checkout, pass the diff and relevant file contents inline; never imply they inspected material they did not receive.
3. Ask for findings ordered by severity, with file/line evidence, behavioral risk, and a concrete recommendation. Ask the reviewer to distinguish defects from optional improvements and explicitly report when there are no material findings. For each later round, give a fresh reviewer the revised proposal/diff, all prior findings, and what changed or why each finding was declined.
4. Address all blocker and major findings and material correctness gaps. After code changes, rerun relevant local inspections/tests before asking for a fresh review of the revised diff.
5. Severity: **blocker** means the proposal/change is unsafe, cannot be implemented or validated as intended, or violates a required gate; **major** means a likely correctness, regression, compatibility, or source-of-truth defect; **minor** means a non-blocking improvement or low-risk concern. **Material findings** are blockers or majors. Stop when no material finding remains and any minor suggestions are incorporated or clearly disclosed.
6. Cap each cycle at 3 rounds. If material concerns remain, show them to the user and ask how to proceed; do not present the work as settled or request the next authorization gate until the user resolves them.
7. If independent reviewer subagents cannot be spawned, perform a separate self-review pass only if the workflow permits continuing, and label it **not independent**. Do not claim that a reviewer round occurred. If no safe self-review fallback is available, pause and ask the user how to proceed.

Phase 0.4 in `SKILL.md` owns the initial review-mode question and preliminary recommendation. Do not ask that question again here. If the RCA changes the triviality classification, explain the evidence and ask once whether the user wants to change the review choice; honor an explicit request to review even for a trivial issue.

## Solution-review prompt

> Independently review the proposed fix for `<issue-id>` before implementation. Inputs: the issue summary/description, relevant comments or linked-commit context, evidence-based RCA, target MPS version and base branch, platform revision evidence/limitations, alternatives and trade-offs, proposed implementation files, the reproduction-test results (or why there are none), and the test and validation plan, including any test cases the plan leaves out and why. Challenge whether the chosen approach addresses the reported behavior and belongs in the correct source-of-truth layer. Check behavioral risk, edge cases, API compatibility, test coverage, platform alignment, and whether the plan is minimal and implementable. Distinguish defects from optional improvements. Return findings ordered blocker/major/minor with concrete file/line or evidence references and recommendations, or explicitly say “no material findings.” Do not edit files or authorize implementation.

## Implementation-review prompt

> Independently review the complete proposed change for `<issue-id>`. Inputs: the issue summary/description, RCA, target/base/platform-version evidence, complete diff from the recorded base commit, full contents of untracked files, test/inspection results, and the applicable `.agents/workflow.md` Reviews and `.agents/conventions.md` requirements. Start by checking whether the diff plausibly changes the reported behavior and whether the tests would have failed before the fix. Judge whether the test cases cover the code changes and whether each stated reason for leaving a test out (trivial fix; test complicated to create, run, or integrate) holds. If module dependencies changed, check that the build scripts were synchronized and the regenerated `build/*.xml` files are in the diff. Then assess correctness, behavioral risks, source-of-truth layer, edge cases, regressions, API compatibility, generated-source drift, test quality, and validation gaps. Distinguish defects from optional improvements. Return findings ordered blocker/major/minor with evidence and concrete recommendations, or explicitly say “no material findings.” Do not edit files or approve commit/push.

For a non-trivial code correction made in response to CI, run a focused fresh review of the additional diff before the next push.

## User-facing history

Present the solution-review history with the proposed plan before the implementation authorization request in Phase 4. Present the implementation-review history before the commit decision in Phase 7; carry that status into the separate push-approval request in Phase 8, updating it only if a later review changed the findings. Include the number of rounds, material findings, how each was addressed, remaining or declined suggestions, validation risks, and whether the review was independent. Preserve material disagreements.

Use this concise format:

```text
Review history: <N> rounds; <independent subagent review | non-independent self-review | declined | not applicable>.
- Findings: <material findings or none>
- Changes: <what changed in response>
- Remaining: <unresolved/declined suggestions and risk, or none>
- Validation risks: <what remains unverified, or none>
```
