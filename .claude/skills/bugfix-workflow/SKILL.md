---
name: bugfix-workflow
description: Structured MPS bugfix workflow driven by a YouTrack issue ID — preflight checks, version and branch derivation, parallel problem analysis, independently reviewed solution and implementation cycles, TeamCity feature-branch validation, and YouTrack updates.
---

# MPS Bugfix Workflow

Guide the bugfix from issue triage through validation. Follow the phases in order. Never implement before the user explicitly authorizes implementation.

The issue is the YouTrack ID supplied with the request (`$ARGUMENTS` when the host substitutes it). Always-on project rules apply: `AGENTS.md` and `.agents/git.md`, `.agents/conventions.md`, `.agents/tools.md`, `.agents/workflow.md`, and `.agents/quality-gates.md`. This skill owns the bugfix sequence; those files remain authoritative for their topics.

**Required companion skills — load during Phase 0, before analysis:**

| Skill | Responsibility |
|---|---|
| `mps-mcp-workflow` | MPS MCP contract, project resolution, model editing and validation, and the index of MPS skills. Route to the relevant `mps-aspect-*` / `mps-language-*` skill if the fix touches one. |
| `teamcity-cli` | TeamCity CLI syntax used by mandatory final validation. |

If a required skill or MCP server is listed as installed but filtered/deferred, restore or enable the full capability before treating it as unavailable. Do not mistake a filtered toolset for a disconnected server. If it is not connected at all, ask the user to start/enable it. Never use `mps_mcp_initialize_project_for_agents` in this repository; it writes files.

## Critical Directives

- **No implementation without explicit user authorization.** Complete analysis, solution design, and the selected solution-review cycle first. Ask for authorization only after presenting the settled plan and review history.
- **Review by default for non-trivial bugs.** Ask the user at the beginning whether they want independent review. Recommend no review only for a clearly trivial issue; otherwise recommend review. Respect the user's choice and record it. Review cycles and reporting are in `references/review-cycles.md`.
- **Never skip Phase 0 preflight.** Surface each missing or filtered capability before relying on it; restore filtered MCP servers before declaring them unavailable.
- **A fix is not done until TeamCity is green**, or every remaining failure is proven pre-existing on the base branch. Local validation alone is insufficient. The only other legal ending is an explicit `not validated — <reason>` verdict that names what was and was not run. See Phase 7 and `references/teamcity-validation.md`.

## Phase 0 — Pre-flight Checks

Verify required inputs and tools before analysis. Load the two required companion skills above during this phase.

### 0.1 — Issue ID

If no valid-looking issue ID was supplied (empty `$ARGUMENTS`, or the host left it unsubstituted), stop and ask:

> Which YouTrack issue should I work on? Please provide the issue ID (e.g. `MPS-12345`).

### 0.2 — YouTrack MCP

Check for YouTrack MCP tools. If tools are filtered/deferred, restore the server first. If unavailable because the server is not connected, state that clearly and use only the sanctioned read-only REST fallback in `.agents/tools.md` to read the issue. State that you used the fallback; all YouTrack writes remain unavailable until MCP is connected. Do not stop solely because read access is unavailable through MCP.

### 0.3 — Fetch the issue

Call `get_issue` and display the fields in `references/issue-fields.md`. When the issue reports linked VCS commits, fetch up to 50 using `recentCommitsCount`; if more than 50 exist, disclose the limit. Fetch the complete comment history with `get_issue_comments` in pages of up to 10, not just the default recent comments. Retain the issue data, comments, and commits for Phase 2. If the issue does not exist, report the error and stop.

### 0.4 — Ask about independent review

Before investigation, make a preliminary triviality assessment from the issue and ask whether the user wants independent review of both the proposed solution and implementation. A clearly trivial case is narrowly localized, has an obvious cause and low-risk correction, and needs no meaningful design or edge-case analysis (for example, a typo or an unambiguous one-line mistake). For such a case, recommend no review. For every other case, recommend review. If uncertain, recommend review.

Ask a focused yes/no question, make the recommendation explicit, and say that the user can opt in even for a trivial case. A “yes” selects the review cycles in Phases 3 and 6; an explicit “no” skips them. The post-RCA triviality reassessment, if needed, is governed by `references/review-cycles.md`.

### 0.5 — IDEA MCP (MPS project)

Check for IDEA MCP diagnostics, search, build, and run tools. Hosts may expose these directly or through a generic `execute_tool`; check both. If tools are filtered/deferred, restore the full server first. If the server is not connected and IDEA-aware investigation is required, ask the user to open the MPS project in IDEA with the MCP plugin running. Do not continue with a tool-dependent JVM investigation until access is available.

### 0.6 — MPS MCP (models, languages, generators)

Load `mps-mcp-workflow` if not already loaded. If the MPS MCP server is filtered, restore the full `mps_mcp_*` toolset before any MPS work. Match tools by the stable `mps_mcp_*` suffix; do not guess wrapper names. Probe with the read-only `mps_mcp_list_open_projects`, not `mps_mcp_initialize_project_for_agents`. Pass the returned `mpsProjectBaseDirectory` as `projectPath` in later MPS calls.

If the server is not connected or the probe fails, ask the user to start/enable the full MPS MCP server. If the issue may require model, language, or generator work, stop until it is available. If the fix is clearly in hand-written JVM code, record the limitation and continue only if remaining steps do not need model-aware access. Never read or edit serialized `.mps` / `.mpl` files as text. If `mps-mcp-workflow` or a needed companion skill is hidden by the host, request that it be made available; do not claim it was loaded or substitute a guessed workflow.

### 0.7 — Platform sources

Decide from the issue whether a good RCA may require IntelliJ platform behavior (for example, a platform API contract, lifecycle, threading, or compatibility detail not established by MPS code/tests). If likely, check the usual sibling checkouts and probe candidates through IDEA MCP using the absolute platform `projectPath`. Follow `.agents/tools.md` and `references/platform-sources.md` for exact prompts, version checks, and safe checkout rules.

- If no checkout can be found after the initial sibling check, ask for its exact location; do not guess other paths.
- If a checkout exists but IDEA MCP cannot access it, ask the user to open that exact project in IDEA with MCP enabled, then verify access.
- If the need becomes clear during RCA, pause and apply these checks then.
- Compare source revisions only after Phase 1 confirms the target base branch. Never treat a mismatched checkout as authoritative.
- Ask once whether to wait for matching sources or proceed with explicitly limited MPS-only analysis; do not repeat the platform availability question in Phase 2.

### 0.8 — TeamCity CLI

Run `~/.local/bin/teamcity auth status` to check availability and authentication. The binary may not be on `PATH`; use the absolute path or prepend `export PATH="$HOME/.local/bin:$PATH"` to each shell call. If missing or unauthenticated, warn the user now: implementation and local validation may proceed, but final CI confirmation will be unavailable unless access is restored. Load `teamcity-cli` whenever interacting with TeamCity.

## Phase 1 — Version Clarification

Determine the target MPS release, base branch, TeamCity coordinates, and platform revision used by that MPS source branch.

1. List release branches with `git branch -r --list 'origin/20[0-9][0-9].[0-9]'`. To identify the in-development version, run `teamcity project tree MPS --depth 1` and inspect the numeric `MPS_<ver>` release projects from highest to lowest using `teamcity project param list MPS_<ver>`. Use the highest versioned project whose `mps.git.branch=master`; do not confuse it with the separate non-versioned `MPS_Master` project. Do not infer master from a same-numbered release branch or trust `mps.version`. Read `git show origin/master:build.txt` and cross-check its build line with that TeamCity project's `mps.idea.platform.number`.
2. Ask the user to select a target using `references/version-prompt.md`. Use Affected/Fix versions and the current base as evidence. If several distinct Fix versions are listed, ask which to target first and explain that the others are separate backports. Recommend only when evidence clearly supports it; otherwise say there is no clear recommendation. Wait for an explicit answer.
3. Derive the branch prefix, username, and base branch from `.agents/git.md`; follow `references/branch-naming.md` for the ticket-specific topic name.
4. Derive TeamCity coordinates from `.agents/tools.md`, then verify with `teamcity project param list MPS_<ver> | grep -E "mps.git.branch|mps.idea.platform.number"`. `<ver>` is compact digits only (`2026.1` → `20261`).
5. If platform analysis is needed, compare the selected target branch's expected source revision with the platform checkout using `references/platform-sources.md`. Run its clean-worktree and remote-ref prechecks before any switch-consent question. Never treat a mismatched checkout as authoritative or switch without explicit approval.
6. Offer to set YouTrack `Fix versions` only after the target is confirmed and only if it differs from the current value. For a released-version backport, distinguish the bugfix fix-version (e.g. `2026.1.2`) from the git prefix (`261`). YouTrack writes require explicit approval and the `Co-Authored-By` trailer (`.agents/tools.md`).

## Phase 2 — Problem Analysis

Understand the failure using the issue, MPS sources, relevant tests, and version-matched platform sources when required.

1. **Check prior art before re-deriving the cause.** Read all fetched comments and linked VCS commits. Run read-only checks for branches, worktrees, and commits, replacing `<issue-id>` with the actual ID:

   ```bash
   git branch -a --list '*<issue-id>*'
   git worktree list
   git log --all --oneline --decorate --grep='<issue-id>'
   ```

   Do not rely only on branch names containing the issue ID: comments or commit decorations may identify candidate branches with other names. For each branch named in a comment, verify whether an exact local/remote ref exists with `git branch --all --list '<candidate-branch>'` and compare it with `git worktree list`. For each linked or matching commit, run `git branch --all --contains <commit>` and compare the candidate branch with `git worktree list`. For each candidate fix, check whether its commit is already reachable from the confirmed target base (for example, `git merge-base --is-ancestor <commit> origin/<base-branch>`). Recommend the lowest-risk path based on evidence: **only verify** when the complete fix is already in the target base; **continue on the existing branch** when it contains the intended unmerged work and is safe to use; **cherry-pick** when a suitable commit exists outside the target base; otherwise **re-implement**. State why this is the recommendation and ask the user to choose among the applicable options. If the evidence does not support a safe default, say so and ask without a recommendation. Do not switch branches or alter worktrees during prior-art search.
2. **Trace MPS behavior.** Launch 2–3 parallel Explore agents for reproduction path, similar handling, and test coverage; use `references/explore-prompts.md`. Read the returned source files yourself. If Explore agents are unavailable, perform the investigations sequentially, time-box them, and state that the analysis was single-threaded.
3. **Plan reproduction without editing.** Identify an existing failing test or describe the focused regression test to add after authorization. Do not add/change tests or other project files during analysis. After implementation authorization, add the test and, where practical, run it before the production fix to demonstrate the failing baseline. If reproduction is not feasible, state why.
4. **Inspect platform behavior only when needed and version-aligned.** If the platform is unavailable or mismatched, follow the single wait-or-proceed question in `references/platform-sources.md`; do not ask it again. A read-only remote-ref lookup may support only the narrow textual evidence described in that reference. Use a separate Explore agent for platform sources when accessible and matched, then read the files it identifies.
5. Present the structured RCA using `references/root-cause-template.md`, with evidence, code-path file/line references, affected versions, prior art, and any platform-source limitation.

## Phase 3 — Solution Design and Review

1. Propose 2–3 genuinely distinct approaches with trade-offs. If only one sensible solution exists, state that and do not invent alternatives.
2. Recommend one approach and give a precise implementation plan: source-of-truth files, regression test, generation, and validation.
3. If the user selected review, conduct the solution-review cycle in `references/review-cycles.md` before asking for implementation authorization. Review the issue, RCA, platform evidence, alternatives, test plan, and risks. Follow that reference for iteration, reviewer availability, and the stopping condition; if review cannot be conducted safely, pause and ask the user how to proceed.
4. Present the settled plan and review-history summary together. Include any residual or declined suggestions. If review was declined or skipped as trivial, state that plainly. If material concerns remain when the cycle stops, present them and ask how to resolve them before requesting authorization.
5. Present the proposed branch name, base, fix version, and TeamCity feature-branch project once at this gate. Ask for explicit confirmation of those details and one explicit command authorizing branch creation and implementation (for example, “implement”). A reviewer cannot authorize implementation. Do not create a branch or edit code until the user gives that authorization.
6. YouTrack comments are a separate write: offer to post the RCA and plan, and wait for explicit approval. Include the required `Co-Authored-By` trailer.

## Phase 4 — Branch Creation

After the explicit implementation command from Phase 3, inspect `git status --short` and `git worktree list`. Preserve all existing changes; do not clean, stash, or overwrite them. Also establish whether the current checkout is open in IDEA/MPS. A branch checkout changes the shared project state and may disrupt indexing or active work. If it is open or that is unclear, recommend a separate worktree and ask which location to use before creating/switching branches. If local changes or worktree state could be affected, pause and ask the user.

For the confirmed current checkout, use:

```bash
git fetch origin <base-branch>
git checkout -b <proposed-branch-name> origin/<base-branch>
```

For a separately confirmed worktree, create the ticket branch from the confirmed remote base with the user-approved path:

```bash
git worktree add -b <proposed-branch-name> <approved-worktree-path> origin/<base-branch>
```

Do not check out the base branch first; a sibling worktree may already hold it. If the user explicitly chose current `HEAD` as base, create from current `HEAD` and record its exact commit for later diff and baseline comparisons. The Phase 3 authorization permits branch creation and implementation only in the confirmed location; it does not permit touching unrelated changes.

## Phase 5 — Implementation

Begin only after Phase 3 authorization and successful Phase 4 branch creation. Follow `AGENTS.md` and always-on `.agents/*.md` rules. Do not commit unless the user or repository rules explicitly require it and the commit is explicitly approved in Phase 6.

Decide the source of truth before editing:

| Fix belongs in | Edit with | Validate with |
|---|---|---|
| Hand-written Java/Kotlin | IDEA MCP | IDEA diagnostics, then nearest relevant test or build |
| MPS model, language aspect, or generator | `mps_mcp_*`; load the specific MPS skill before editing | Check every touched root with `mps_mcp_check_root_node_problems`, then regenerate/build affected downstream code as needed |
| Generated `source_gen` output | Do not edit; fix its model or generator | Regenerate and validate generated output |

`source_gen` is checked in. When model/generator changes alter it, regenerate and commit generated output together with the source change, following `.agents/conventions.md`. Add/update the planned regression test and, where practical, verify it fails before the production fix. Follow `.agents/quality-gates.md` for JDK, test/build commands, run configurations, and MPS validation; prefer the narrowest meaningful gate.

## Phase 6 — Implementation Review and Commit Decision

After local implementation and validation, run the selected implementation-review cycle in `references/review-cycles.md`. The reviewer must receive the complete diff from the recorded base commit, full untracked file contents, and validation results. Start by checking whether the diff plausibly changes the reported behavior and whether the regression test would have failed before the fix. Follow that reference for iteration, reviewer availability, and the stopping condition; rerun relevant local validation after changes.

Present the review history, unresolved/declined findings, and residual validation risks to the user before requesting any commit or push approval. Do not proceed while material findings remain unresolved without the user's explicit direction. If review was declined or skipped as trivial, report that.

If a commit is needed, show the exact staged file set and proposed commit message, then obtain explicit approval before committing. If the user does not approve or no commit is needed, do not commit. A commit approval is not push approval. Any non-trivial code changes made in response to CI failures require a focused fresh review before the next push/revalidation.

## Phase 7 — TeamCity Validation

This phase is mandatory to claim success. Read `references/teamcity-validation.md` before starting; it owns the detailed procedure, failure classification, and report template. Project IDs, branch translation, jobs, push safety, and TeamCity hazards are in `.agents/tools.md`; CLI syntax is in `teamcity-cli`.

Obtain explicit approval before pushing. If no approved commit exists, do not push; offer the personal pre-push build described in the reference if it can validate the current change, otherwise explain why validation cannot start and close with `not validated — no approved commit`. If push is declined/deferred, do not push; offer the personal pre-push build described in the reference and close with `not validated — push declined`. Locate and watch the feature-branch chain to completion, classify every failure with evidence, and report using the reference template. Do not claim completion while CI is running, and do not disable/mute/skip/delete tests or force-push. Only a green composite, or remaining failures proven pre-existing on the base, is successful validation.

## Phase 8 — Completion

After TeamCity confirms the fix, prepare the completion-comment draft from `references/completion-comment.md` and show it to the user. Then ask explicitly:

> TeamCity validation is complete for `<branch>`: `<result and run link>`. Do you agree the issue is resolved, and may I post the completion comment above?

Only after explicit approval, post the prepared comment. Remind the user about PR/code review, issue state, and any required backports; each backport requires validation on its own feature-branch project.

## Reference Index

- `references/issue-fields.md` — issue fields, comment and commit fetching.
- `references/platform-sources.md` — source availability, version alignment, and approved checkout procedure.
- `references/version-prompt.md` — target-release clarification prompt.
- `references/branch-naming.md` — ticket branch form and version metadata.
- `references/explore-prompts.md` — parallel analysis prompts.
- `references/root-cause-template.md` — structured RCA.
- `references/review-cycles.md` — design/code review iteration protocol and user summary.
- `references/teamcity-validation.md` — CI procedure, evidence, and report template.
- `references/completion-comment.md` — YouTrack closing-comment template.
