# Phase 1 — Version-Clarification Prompt

Take the in-development version from TeamCity project metadata, not from `mps.version`. Run `teamcity project tree MPS --depth 1` to find numeric `MPS_<ver>` release projects, then inspect them from highest to lowest with `teamcity project param list MPS_<ver>`. Use the highest versioned project whose `mps.git.branch=master`; do not confuse it with the separate non-versioned `MPS_Master` project. A version can be represented by both a release branch and `master`; `mps.git.branch` identifies the source branch tracked by each TeamCity project. TeamCity `mps.idea.platform.number` is the three-digit branch prefix (`262`). Use `git show origin/master:build.txt` (e.g. `262.9437.SNAPSHOT` → `262`) only as a cross-check of that prefix: it can lag behind and still hold the number of the upcoming release ([branching rules](../../../../.agents/git.md#branching)). On a mismatch, show both values and use the TeamCity number. Without TeamCity, derive the version of `master` from those branching rules, not from `build.txt`, and mark it unverified.

TeamCity outranks the [branching rules](../../../../.agents/git.md#branching) about which release `master` holds. Right after a release branch is cut, `origin/<version>` exists while `MPS_<ver>` still tracks `master` and no project for the following release exists yet. In that state, add the base question to the prompt below. `git rev-list --left-right --count origin/<version>...origin/master` prints two numbers: commits only on the release branch, then commits only on `master`.

Use the issue's Affected/Fix versions and current project branch as evidence, not as implicit authorization. If multiple Fix versions name different releases, ask which one to target first; state that the others would be separate backports and do not silently choose one. Recommend a target only when the issue metadata and current branch support it clearly; explain the basis. If the evidence conflicts or is insufficient, make no recommendation and ask the user to choose.

> **Which MPS version should this fix target?**
>
> Available release branches: _[list them]_
> Master branch (in-development): _[version and `mps.git.branch` from the highest TeamCity MPS project mapped to `master`]_
> Base for `<version>` _[only in the transitional state]_: `origin/<version>` (N commits of its own) or `origin/master` (M commits of its own)?
> Issue metadata: _[Affected versions and all Fix versions]_
> Recommendation: _[version and reason, or “no clear recommendation”]_
>
> Please confirm one target. If several Fix versions are listed, which should be fixed first? I will treat the others as separate backports requiring their own validation.

Wait for the user's explicit answer; a target named in the request is that answer when it is unambiguous. Inspect prior art right after the target version is confirmed, or earlier for each candidate base when that informs this question (`SKILL.md` Phase 1 step 5). Then resolve the target checkout / worktree, and pin both the target-release `baseCommit` and `analysisCommit` (`references/worktrees.md`) so Phase 2 reproduction tests, Phase 3 RCA, Phase 5 branch preparation, and Phase 7 complete-change review all operate on clear revisions and, for `mps_mcp_*` work, an isolated MPS instance. Do not ask for target confirmation again in `references/branch-naming.md`. Confirm the target checkout and the branch name once, in a single Phase 1 question (`references/worktrees.md` §1) that may share a dialog with the target question when the proposal does not depend on the answer, and present branch, target worktree, pinned commits, and fix-version details together at the Phase 4 authorization gate, where the target, the checkout, and the branch count as already settled.
