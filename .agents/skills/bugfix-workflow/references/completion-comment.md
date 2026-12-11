# Phase 9 — YouTrack Completion Comment

Before asking for approval, prepare and show the proposed comment using this template. Post it via `add_issue_comment` only after the user agrees the issue is resolved and explicitly approves this draft:

```text
Fixed in branch `<branch-name>` (targeting <MPS version>).

**Root cause**: <one sentence>
**Fix**: <one sentence describing what changed>
**Files changed**: <comma-separated key files>
**CI**: TeamCity <compositeRunId> at <validated SHA> — <SUCCESS | FAILURE with only proven pre-existing failures> (<web URL>)
**Review**: <independent review completed / declined / not applicable; brief outcome>

Co-Authored-By: <identity of the AI agent>
```

The `CI` line is mandatory: it records validation. If failures remained, name them and explain why they are pre-existing (see `references/teamcity-validation.md` §2). If TeamCity could not be used, or a failure remained that is not proven pre-existing (for example one the user chose to carry as `caused by non-ticket commits`; name it and the SHAs), write `**CI**: not validated — <reason> (local validation: <brief summary from Local Validation Report>)` rather than omitting the line.

If the issue already had Fix versions, Fixed in builds, or an earlier “fixed” comment at the start (see `references/issue-fields.md`), qualify this comment as an **additional fix**, a **backport**, or a **verification**. Never post a second unqualified “fixed” comment.

For an additional fix or backport, use this opening instead:

```text
Additional fix for <short issue symptom> in branch `<branch-name>` (targeting <MPS version>).
```

When Phase 1 recorded `nonTicketCommits` or history reconciliation found non-ticket commits, include their SHAs, purpose, CI impact, and the patch-equivalence / revalidation summary from `references/revision-drift.md`; carry the same disclosure into any PR description.

The `Review` line is optional; summarize only if useful. The full review history must already have been presented to the user during Phases 4 and 7. The `Co-Authored-By` trailer is required for YouTrack comments (see `.agents/tools.md`).

Remind the user to:
- Open a PR / code review
- Update the YouTrack issue state if needed (e.g. mark as Fixed)
- Backport to other affected versions if required — each backport branch needs its own TeamCity validation in that version's feature-branch project

### Temporary worktree cleanup

If a dedicated worktree was created specifically for this issue (`worktreeKind = temporary-worktree` in `references/worktrees.md`), check `git -C <worktreePath> status --short` and verify commits are pushed (or user-acknowledged), remind the user to close `<worktreePath>` in IntelliJ IDEA and JetBrains MPS first if open, and ask explicitly whether to keep `<worktreePath>` on disk or remove it (`git worktree remove <worktreePath>`). Leave `current-checkout` and pre-existing release worktrees (`existing-worktree`) untouched.
