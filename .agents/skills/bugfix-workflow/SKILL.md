---
name: bugfix-workflow
description: Structured MPS bugfix workflow driven by a YouTrack issue ID — preflight checks, version and branch derivation, optional reproduction tests written before analysis, parallel problem analysis, independently reviewed solution and implementation cycles with test coverage of the fix, build-script synchronization, TeamCity feature-branch validation, and YouTrack updates.
---

# MPS Bugfix Workflow

Follow the phases in order for the supplied YouTrack ID (`$ARGUMENTS` when substituted). [Repository rules](../../../AGENTS.md) apply throughout. Before explicit implementation approval in Phase 4, the only project edits allowed are the reproduction tests and fixtures approved for Phase 2.

## Phase 0 — Pre-flight Checks

Complete preflight before analysis. Load `mps-mcp-workflow` and `teamcity-cli`. Report missing capabilities and restore filtered or deferred tools before treating them as unavailable. Follow the [tool policy](../../../.agents/tools.md) for server discovery, project selection and access limits. If a required skill is hidden, ask the user to enable it.

### 0.1 — Issue ID

If no valid-looking issue ID was supplied (empty `$ARGUMENTS`, or the host left it unsubstituted), stop and ask:

> Which YouTrack issue should I work on? Please provide the issue ID (e.g. `MPS-12345`).

### 0.2 — YouTrack MCP

Check YouTrack MCP access. If disconnected, use the [read-only fallback](../../../.agents/tools.md#youtrack) and disclose its limits. Continue with available evidence. Writes require MCP.

### 0.3 — Fetch the issue

Use `get_issue` and follow [issue fields](references/issue-fields.md) for the report, full comment history and linked commits. Stop and report the error if the issue does not exist.

Use the [architecture index](../../../.agents/architecture/README.md) to find a candidate owner by [YouTrack subsystem](../../../.agents/architecture/README.md#youtrack-terminology) or reported symptom. Resolve ambiguous terms with the [domain vocabulary](../../../.agents/architecture/ontology.md). Use these leads for test placement and tool checks. Defer root cause analysis to Phase 3.

### 0.4 — Ask about independent review

Before investigation, make a preliminary triviality assessment from the issue and ask whether the user wants independent review of both the proposed solution and implementation. A clearly trivial case is narrowly localized, has an obvious cause and low-risk correction, and needs no meaningful design or edge-case analysis (for example, a typo or an unambiguous one-line mistake). For such a case, recommend no review. For every other case, recommend review. If uncertain, recommend review.

Ask a focused yes/no question, make the recommendation explicit, and say that the user can opt in even for a trivial case. A “yes” selects the review cycles in Phases 4 and 7; an explicit “no” skips them. The post-RCA triviality reassessment, if needed, is governed by [review cycles](references/review-cycles.md).

### 0.5 — Ask about tests

Ask two separate yes/no questions now, together with the review question, so that the user decides before any work is done. Record both answers. Create each kind of test only with an explicit yes. Report any requested tests you omit and explain why.

1. **Reproduction tests (Phase 2).** Ask whether to reproduce the report with tests before analysis. Use the [testing guide](../../../.agents/architecture/testing.md) and a few read-only lookups to [propose a location and runner](references/reproduction-tests.md#proposing-the-location-phase-05). Let the user choose another location. If uncertain, give the best candidate and confirm it at the start of Phase 2.
2. **Test cases for the fix (Phase 6).** “Should the implementation include test cases covering the code changes?” Explain that, even after a “yes”, you may leave tests out when the fix is trivial or when a test would be complicated to create, run, or integrate, and that you will report any such decision.

Recommend “yes” to both unless the issue is clearly trivial in the sense of 0.4 or evidently cannot be reproduced in a test (for example, it depends on a specific machine or external service); state the recommendation and its reason.

### 0.6 — IDEA MCP (MPS project)

Check IDEA diagnostics, search, build and run tools. If disconnected, ask the user to open the MPS project in IDEA with MCP enabled before any investigation that requires IDEA.

### 0.7 — MPS MCP (models, languages, generators)

Probe with `mps_mcp_list_open_projects` under the [MPS access rules](../../../.agents/tools.md#jetbrains-mps-mps_mcp_). If the probe fails, resolve access before investigating a possible model, language or generator issue. For a clearly hand-written JVM fix, record the limitation and continue only where model access is unnecessary.

### 0.8 — Platform sources

If the issue may depend on IntelliJ Platform behavior, follow [platform source discovery](references/platform-sources.md#locate-and-verify-access) now or as soon as the need arises. Check revision alignment only after Phase 1 confirms the base.

### 0.9 — TeamCity CLI

Run `~/.local/bin/teamcity auth status` to check availability and authentication. The binary may not be on `PATH`; use the absolute path or prepend `export PATH="$HOME/.local/bin:$PATH"` to each shell call. If missing or unauthenticated, warn the user now: implementation and local validation may proceed, but final CI confirmation will be unavailable unless access is restored. Load `teamcity-cli` whenever interacting with TeamCity.

## Phase 1 — Version Clarification

Determine the target MPS release, base branch, TeamCity coordinates, and platform revision used by that MPS source branch.

1. List release branches with `git branch -r --list 'origin/20[0-9][0-9].[0-9]'`. To identify the in-development version, run `teamcity project tree MPS --depth 1` and inspect the numeric `MPS_<ver>` release projects from highest to lowest using `teamcity project param list MPS_<ver>`. Use the highest versioned project whose `mps.git.branch=master`; do not confuse it with the separate non-versioned `MPS_Master` project. Do not infer master from a same-numbered release branch or trust `mps.version`. Read `git show origin/master:build.txt` and cross-check its build line with that TeamCity project's `mps.idea.platform.number`.
2. Ask the user to select a target using [version prompt](references/version-prompt.md). Use Affected/Fix versions and the current base as evidence. If several distinct Fix versions are listed, ask which to target first and explain that the others are separate backports. Recommend only when evidence clearly supports it; otherwise say there is no clear recommendation. Wait for an explicit answer.
3. Derive the branch prefix, username, and base branch from [Git conventions](../../../.agents/git.md); follow [branch naming](references/branch-naming.md) for the ticket-specific topic name.
4. Derive TeamCity coordinates from the [TeamCity rules](../../../.agents/tools.md#teamcity), then verify with `teamcity project param list MPS_<ver> | grep -E "mps.git.branch|mps.idea.platform.number"`. `<ver>` is compact digits only (`2026.1` → `20261`).
5. If platform analysis is needed, compare the selected target branch's expected source revision with the platform checkout using [platform sources](references/platform-sources.md). Run its clean-worktree and remote-ref prechecks before any switch-consent question. Never treat a mismatched checkout as authoritative or switch without explicit approval.
6. Offer to set YouTrack `Fix versions` only after the target is confirmed and only if it differs from the current value. For a released-version backport, distinguish the bugfix fix-version (e.g. `2026.1.2`) from the git prefix (`261`). YouTrack writes require explicit approval and the `Co-Authored-By` trailer ([YouTrack rules](../../../.agents/tools.md#youtrack)).

## Phase 2 — Reproduction Tests

A separate step that comes before the analysis. Run it only when the user answered “yes” to the first question of Phase 0.5; otherwise record `reproduction tests: declined` and continue with Phase 3. Details, outcomes, and the report format are in [reproduction tests](references/reproduction-tests.md).

1. **Scope.** Write test code and test fixtures only, in the location agreed in Phase 0.5. Do not change production code, and do not look for the root cause yet: the tests encode the symptom as reported (steps, stack trace, attached models or samples), not a hypothesis about the cause.
2. **Decide where the work happens.** Run the prior-art check of Phase 3 step 1 now, since it decides which branch the work belongs on; do not repeat it in Phase 3. Then present the branch name, base, and location and create the ticket branch following Phase 5. The user's confirmation here covers the branch and the test files only.
3. **Write the smallest set of tests that reproduces the report**, following the existing test structure of that module. For an `@tests` model load `mps-tests`; to run a root from MPS use `mps-run-configurations`. If a new test module or a new module dependency is needed, apply [build script synchronization](references/build-script-sync.md).
4. **Run the tests and record the baseline.** A reproduction test must fail, and for the reported reason. Keep the failure output: it is evidence for the RCA and the baseline that the fix must turn green.
5. **Report to the user** before starting the analysis: the tests created, where, how they were run, and the outcome — reproduced, not reproduced, or not feasible — as described in the reference. If the problem was not reproduced or a test is not feasible, say why and ask whether to refine the tests, continue the analysis without them, or stop.

Leave the failing tests in place, uncommitted and not disabled or ignored; they become part of the regression tests in Phase 6. Never push a branch whose only content is failing tests.

## Phase 3 — Problem Analysis

Understand the failure using the issue, MPS sources, relevant tests, and version-matched platform sources when required.

1. **Check prior art before re-deriving the cause.** (Already done if Phase 2 ran; reuse that result.) Read all fetched comments and linked VCS commits. Run read-only checks for branches, worktrees, and commits, replacing `<issue-id>` with the actual ID:

   ```bash
   git branch -a --list '*<issue-id>*'
   git worktree list
   git log --all --oneline --decorate --grep='<issue-id>'
   ```

   Do not rely only on branch names containing the issue ID: comments or commit decorations may identify candidate branches with other names. For each branch named in a comment, verify whether an exact local/remote ref exists with `git branch --all --list '<candidate-branch>'` and compare it with `git worktree list`. For each linked or matching commit, run `git branch --all --contains <commit>` and compare the candidate branch with `git worktree list`. For each candidate fix, check whether its commit is already reachable from the confirmed target base (for example, `git merge-base --is-ancestor <commit> origin/<base-branch>`). Recommend the lowest-risk path based on evidence: **only verify** when the complete fix is already in the target base; **continue on the existing branch** when it contains the intended unmerged work and is safe to use; **cherry-pick** when a suitable commit exists outside the target base; otherwise **re-implement**. State why this is the recommendation and ask the user to choose among the applicable options. If the evidence does not support a safe default, say so and ask without a recommendation. Do not switch branches or alter worktrees during prior-art search.
2. **Trace MPS behavior.** Follow the [parallel investigation prompts](references/explore-prompts.md), including their sequential fallback. Give the Explore agents the candidate owner and the architecture section identified in Phase 0.3. The architecture index describes MPS 2026.1. Verify the actual path on the target revision, including the [source of truth](../../../.agents/architecture/README.md#find-the-source-of-truth) behind generated code or a visible symptom.
3. **Use or plan the reproduction.** If Phase 2 produced reproduction tests, use their failure output as evidence and trace the cause from the failing path; adjust those tests only when the analysis shows that they assert the wrong thing, and say so. If Phase 2 was declined or did not reproduce the problem, identify an existing failing test or describe how the problem can be observed, and state plainly when it has not been reproduced. Apart from the Phase 2 tests, do not add or change tests or other project files during analysis.
4. **Inspect platform behavior only when needed and version-aligned.** If the platform is unavailable or mismatched, follow the single wait-or-proceed question in [platform sources](references/platform-sources.md); do not ask it again. A read-only remote-ref lookup may support only the narrow textual evidence described in that reference. Use a separate Explore agent for platform sources when accessible and matched, then read the files it identifies.
5. Present the structured RCA using [root cause template](references/root-cause-template.md), with evidence, code-path file/line references, affected versions, prior art, and any platform-source limitation.

## Phase 4 — Solution Design and Review

1. Propose 2–3 genuinely distinct approaches with trade-offs. If only one sensible solution exists, state that and do not invent alternatives.
2. Recommend one approach and give a precise implementation plan: source-of-truth files, tests, generation, and validation. For tests, follow the Phase 0.5 answers: name the Phase 2 reproduction tests that the fix must turn green, and, if the user asked for test cases covering the fix, list the cases planned and their location, or say now that you expect to leave them out and why (Phase 6 conditions). Say whether the plan changes module dependencies, which triggers [build script synchronization](references/build-script-sync.md).
3. If the user selected review, conduct the solution-review cycle in the [review protocol](references/review-cycles.md) before asking for implementation authorization. Review the issue, RCA, platform evidence, alternatives, test plan, and risks. Follow that reference for iteration, reviewer availability, and the stopping condition; if review cannot be conducted safely, pause and ask the user how to proceed.
4. Present the settled plan and review-history summary together. Include any residual or declined suggestions. If review was declined or skipped as trivial, state that plainly. If material concerns remain when the cycle stops, present them and ask how to resolve them before requesting authorization.
5. Present the proposed branch name, base, fix version, and TeamCity feature-branch project once at this gate; if the branch was already created in Phase 2, present it as existing. Ask for explicit confirmation of those details and one explicit command authorizing branch creation and implementation (for example, “implement”). A reviewer cannot authorize implementation. Do not create a branch or edit code until the user gives that authorization.
6. YouTrack comments are a separate write: offer to post the RCA and plan, and wait for explicit approval. Include the required `Co-Authored-By` trailer.

## Phase 5 — Branch Creation

If the ticket branch was already created in Phase 2, verify that it is checked out in the confirmed location and that the reproduction tests are still present, then continue with Phase 6. Otherwise, after the explicit implementation command from Phase 4 (or, for reproduction tests, the confirmation in Phase 2 step 2), inspect `git status --short` and `git worktree list`. Preserve all existing changes; do not clean, stash, or overwrite them. Also establish whether the current checkout is open in IDEA/MPS. A branch checkout changes the shared project state and may disrupt indexing or active work. If it is open or that is unclear, recommend a separate worktree and ask which location to use before creating/switching branches. If local changes or worktree state could be affected, pause and ask the user.

For the confirmed current checkout, use:

```bash
git fetch origin <base-branch>
git checkout -b <proposed-branch-name> origin/<base-branch>
```

For a separately confirmed worktree, create the ticket branch from the confirmed remote base with the user-approved path:

```bash
git worktree add -b <proposed-branch-name> <approved-worktree-path> origin/<base-branch>
```

Do not check out the base branch first; a sibling worktree may already hold it. If the user explicitly chose current `HEAD` as base, create from current `HEAD` and record its exact commit for later diff and baseline comparisons. The Phase 4 authorization permits branch creation and implementation only in the confirmed location; it does not permit touching unrelated changes.

## Phase 6 — Implementation

Begin only after Phase 4 authorization and Phase 5 branch verification. Edit the owner verified in Phase 3. Follow the [source and regeneration rules](../../../.agents/conventions.md#generated-code) and [local quality gates](../../../.agents/quality-gates.md). Include changed generated sources with the owning change. Commit only if requested or required and explicitly approved in Phase 7.

### Tests

Test work is part of implementation, not a follow-up.

- **Reproduction tests from Phase 2** must pass after the fix, unchanged in what they assert. If one still fails, the fix is incomplete or the test was wrong; resolve that and report which.
- **Test cases covering the code changes** — only if the user answered “yes” to the second question of Phase 0.5. Cover what the change altered: each changed branch or rule, the boundary cases the fix introduces, and behavior next to the change that must stay as it was. Put them where the existing tests of that code live, and register them in the suite that TeamCity runs. Where practical, confirm that a new test fails without the production change.
- **You may decide not to add test cases** when (a) the fix is trivial — a change whose correctness is evident from the diff and which the existing or reproduction tests already exercise — or (b) the test would be complicated to create, run, or integrate: for example, it needs a new test module or harness, an environment that the suites do not provide, UI or timing that cannot be made deterministic, or a runtime out of proportion to the fix. Decide per change, not for the whole fix: cover the parts that are easy to cover.
- **Always tell the user about that decision.** State which changes have no test, which of the two reasons applies and the concrete obstacle, and what guards the behavior instead (reproduction tests, existing tests, manual check). Give this in the implementation report before Phase 7; do not leave it for the user to discover in the diff. The user may ask for the tests anyway.
- If the user declined test cases in Phase 0.5, add none, and note `test cases: declined by user` in the report.

### Module dependency changes

After any change that affects module dependencies — a dependency, used language or devkit, extended language, or runtime solution added to or removed from a module; a library jar on a module; a new, renamed, moved, or deleted module, including a test module created for this fix — synchronize the build scripts of the `jetbrains.mps.ide.build` solution before validating. Follow [build script synchronization](references/build-script-sync.md) to check the build model, repair any mismatches and regenerate changed build scripts. Report what you checked, what you applied and which generated files changed.

## Phase 7 — Implementation Review and Commit Decision

After local implementation and validation, run the selected implementation-review cycle in the [review protocol](references/review-cycles.md). The reviewer must receive the complete diff from the recorded base commit, full untracked file contents, and validation results. Start by checking whether the diff plausibly changes the reported behavior and whether the tests would have failed before the fix; include the reproduction baseline from Phase 2, the decision on test cases with its reasons, and the build-script check. Follow that reference for iteration, reviewer availability, and the stopping condition; rerun relevant local validation after changes.

Present the review history, unresolved/declined findings, and residual validation risks to the user before requesting any commit or push approval. Do not proceed while material findings remain unresolved without the user's explicit direction. If review was declined or skipped as trivial, report that.

If a commit is needed, show the exact staged file set and proposed commit message, then obtain explicit approval before committing. If the user does not approve or no commit is needed, do not commit. A commit approval is not push approval. Any non-trivial code changes made in response to CI failures require a focused fresh review before the next push/revalidation.

## Phase 8 — TeamCity Validation

This phase is mandatory to claim success. Read [TeamCity validation](references/teamcity-validation.md) before starting; it owns the detailed procedure, failure classification, and report template. Project IDs, branch translation, jobs, push safety, and TeamCity hazards are in the [TeamCity rules](../../../.agents/tools.md#teamcity); CLI syntax is in `teamcity-cli`.

Obtain explicit approval before pushing. If no approved commit exists, do not push; offer the personal pre-push build described in the reference if it can validate the current change, otherwise explain why validation cannot start and close with `not validated — no approved commit`. If push is declined/deferred, do not push; offer the personal pre-push build described in the reference and close with `not validated — push declined`. Locate and watch the feature-branch chain to completion, classify every failure with evidence, and report using the reference template. Do not claim completion while CI is running, and do not disable/mute/skip/delete tests or force-push. Only a green composite, or remaining failures proven pre-existing on the base, is successful validation.

## Phase 9 — Completion

Proceed only after TeamCity confirms the fix under the Phase 8 criteria. For a `not validated` verdict, report what remains unverified and stop before requesting resolution, posting a comment or starting issue closure.

1. Show the TeamCity result and run link for the branch. Ask whether the user agrees the issue is resolved. If they disagree, address their concerns before continuing.
2. Show the [completion comment](references/completion-comment.md) and ask “May I post this comment to YouTrack?” Post only with explicit approval. This approval covers only the comment.
3. After the comment decision, if the issue is ready to close, follow the [issue closure checklist](../../../.agents/tools.md#issue-closure). Obtain the required approvals for any field changes or documentation issue. Change the issue state only on explicit request.
4. Remind the user about code review, issue state and any backports. Validate each backport on its own TeamCity feature-branch project.
