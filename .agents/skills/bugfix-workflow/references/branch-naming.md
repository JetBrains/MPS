# Branch Naming — Bugfix Topic Form

The base branch and the git prefix come from the target's TeamCity project (`mps.git.branch`, `mps.idea.platform.number`; `SKILL.md` Phase 1 step 3), the username and branch form from `.agents/git.md`, and the TeamCity coordinates from `.agents/tools.md`. After the user explicitly selects the target version, fill in this ticket-specific table for the Phase 4 authorization gate:

| Field | Value |
|---|---|
| **Target MPS version** | e.g. `2025.1` or `2026.1` |
| **Base branch & pinned commits** | `<baseRef>` — release baseline `<baseCommit>` (failure baseline, and review base unless `nonTicketCommits` exist) and starting `<analysisCommit>` (`== <baseCommit>` for fresh branches, or prior ticket tip when continuing a branch; `references/worktrees.md`) |
| **Branch version prefix** | the three-digit TeamCity `mps.idea.platform.number` (e.g. `263`), not the full platform build of the same name in `build/version.properties` |
| **Git username** | from `.agents/git.md` |
| **Proposed branch name** | `<prefix>/<username>/MPS-NNNNN-short-description`, or the existing topic branch the user selected, unchanged (with its `nonTicketCommits`) |
| **Target checkout / worktree** | `<worktreePath>` (`current-checkout` \| `existing-worktree` \| `temporary-worktree`; dependency readiness and MPS isolation/module-path status from `references/worktrees.md`) |
| **YouTrack fix version** | exact confirmed fix version, e.g. `2025.1.x` or `2026.1` |
| **TeamCity feature-branch project** | `MPS_<ver>_FeatureBranches` |

The topic segment is `MPS-NNNNN-short-description` — the issue ID makes this a bugfix branch. Derive `short-description` from the issue summary: 2–5 lowercase ASCII words joined by `-`, whole branch name under about 60 characters. If the git username contains spaces or non-ASCII characters, use its first token in lower case (`Jane Doe` → `jane`) and cross-check it against that person's existing branches with `git branch -r`.

A topic branch the user selected (`references/worktrees.md` §1, “User-selected checkout”) is not renamed and no ticket branch is created; the ticket ID then appears only in the commit subject (`.agents/git.md`). The prefix rule below still applies.

A branch that does not start with the correct prefix never gets built: TeamCity's feature-branch VCS spec is `+:refs/heads/<prefix>/*` (see `.agents/tools.md`). The branch name is confirmed once, in the Phase 1 question that also confirms the target checkout (`references/worktrees.md` §1); do not ask a separate branch-name question. Phase 2 step 2 states the branch when reproduction tests create it early. The Phase 4 gate presents this whole table, marks what Phase 1 confirmed as settled, and asks for confirmation of the remaining or changed rows together with the implementation authorization.
