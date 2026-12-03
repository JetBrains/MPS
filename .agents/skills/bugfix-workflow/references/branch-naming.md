# Branch Naming — Bugfix Topic Form

Git prefix, username, and base branch come from `.agents/git.md`. TeamCity coordinates come from `.agents/tools.md`. After the user explicitly selects the target version, fill in this ticket-specific table for the Phase 3 authorization gate:

| Field | Value |
|---|---|
| **Target MPS version** | e.g. `2025.1` or `2026.1` |
| **Base branch** | from `.agents/git.md` / TeamCity `mps.git.branch` |
| **Branch version prefix** | from TeamCity `mps.idea.platform.number` |
| **Git username** | from `.agents/git.md` |
| **Proposed branch name** | `<prefix>/<username>/MPS-NNNNN-short-description` |
| **YouTrack fix version** | exact confirmed fix version, e.g. `2025.1.x` or `2026.1` |
| **TeamCity feature-branch project** | `MPS_<ver>_FeatureBranches` |

The topic segment is `MPS-NNNNN-short-description` — the issue ID makes this a bugfix branch. Derive `short-description` from the issue summary: 2–5 lowercase ASCII words joined by `-`, whole branch name under about 60 characters. If the git username contains spaces or non-ASCII characters, use its first token in lower case (`Jane Doe` → `jane`) and cross-check it against that person's existing branches with `git branch -r`.

A branch that does not start with the correct prefix never gets built: TeamCity's feature-branch VCS spec is `+:refs/heads/<prefix>/*` (see `.agents/tools.md`). Present the proposed branch name, base, fix version, and TeamCity project once at the Phase 3 gate; obtain explicit confirmation and implementation authorization there rather than asking a separate branch-name confirmation question.
