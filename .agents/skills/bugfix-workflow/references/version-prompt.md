# Phase 1 — Version-Clarification Prompt

Read the in-development version from `git show origin/master:build.txt` (e.g. `262.9437.SNAPSHOT` → `2026.2`). Confirm it against TeamCity project metadata, not `mps.version`. Run `teamcity project tree MPS --depth 1` to find numeric `MPS_<ver>` release projects, then inspect them from highest to lowest with `teamcity project param list MPS_<ver>`. Use the highest versioned project whose `mps.git.branch=master`; do not confuse it with the separate non-versioned `MPS_Master` project. A version can be represented by both a release branch and `master`; `mps.git.branch` identifies the source branch tracked by each TeamCity project.

Use the issue's Affected/Fix versions and current project branch as evidence, not as implicit authorization. If multiple Fix versions name different releases, ask which one to target first; state that the others would be separate backports and do not silently choose one. Recommend a target only when the issue metadata and current branch support it clearly; explain the basis. If the evidence conflicts or is insufficient, make no recommendation and ask the user to choose.

> **Which MPS version should this fix target?**
>
> Available release branches: _[list them]_
> Master branch (in-development): _[version and `mps.git.branch` from the highest TeamCity MPS project mapped to `master`]_
> Issue metadata: _[Affected versions and all Fix versions]_
> Recommendation: _[version and reason, or “no clear recommendation”]_
>
> Please confirm one target. If several Fix versions are listed, which should be fixed first? I will treat the others as separate backports requiring their own validation.

Wait for the user's explicit answer. Do not ask for target confirmation again in the branch-naming reference; present branch/base/fix-version details together at the Phase 3 authorization gate.
