## 1. Prior-art check, checkout selection, and pinning `baseCommit` & `analysisCommit` (Phase 1)

Run read-only discovery once (do not repeat it in Phase 2 or Phase 3), right after target confirmation or earlier for each candidate base when that informs the target question:

```bash
git fetch origin <base-branch>
git rev-parse origin/<base-branch>
git branch -a --list '*<issue-id>*'
git worktree list
git log --all --oneline --decorate --grep='<issue-id>'
```

Check comment-named branches with `git branch --all --list '<candidate-branch>'` against `git worktree list`. For each linked or matching commit, check `git branch --all --contains <commit>`, `git worktree list`, and `git merge-base --is-ancestor <commit> origin/<base-branch>`.

When prior art exists, recommend the lowest-risk option with evidence and ask the user to choose:

- **only verify** — the complete fix is already an ancestor of `origin/<base-branch>`;
- **continue on the existing branch** — unmerged work for this ticket exists and is safe to continue;
- **cherry-pick** — a suitable commit exists on another branch outside `origin/<base-branch>`;
- **re-implement** — no usable fix exists for the target base.

Present facts without a recommendation when evidence is inconclusive. Never switch branches or alter worktrees during discovery.

Keep the pinned SHAs distinct whenever continuing a branch:

- **`baseCommit` (target-release baseline)** — the target-release commit from which the ticket's change set diverges: `git rev-parse origin/<base-branch>` for fresh work (**cherry-pick** / **re-implement**), or `git merge-base <analysisCommit> origin/<base-branch>` when **continuing an existing ticket branch**. Use `baseCommit` for proving a failure is `pre-existing on base` and, through `reviewBase`, for complete-change review (`git -C <worktreePath> diff <reviewBase> --`). **Never** set `baseCommit` to a continued ticket branch's `HEAD` (that hides prior ticket commits from review and misclassifies their regressions as pre-existing).
- **`analysisCommit` (pinned Phase 2/3 & branch-start revision)** — the exact commit inspected in Phase 2/3 and started from in Phase 5: equals `baseCommit` for fresh work, or the continued ticket branch tip (`git rev-parse <ticket-branch>`) when continuing prior work (`<baseCommit>..<analysisCommit>` holds earlier ticket commits inspected in Phase 3 and included in Phase 7's diff; on a user-selected topic branch it holds the `nonTicketCommits`, which stay out of that diff).
- **`reviewBase` (start of the reviewed ticket diff)** — `baseCommit`, so that a continued ticket branch is reviewed whole; on a user-selected topic branch with `nonTicketCommits` it is `analysisCommit`, so that the user's other work is listed for the reviewer, not put under review. It never replaces `baseCommit` as the failure baseline.

Before selecting, repeat the Phase 0.0 check of the starting checkout. If its branch or `HEAD` differs from the expected values, someone else is working there: skip option 3, never write to `startCheckout`, and say so in the question below.

**User-selected checkout.** When the user names the checkout or branch to work in (“stay on this branch”, “use `<path>`”), that replaces the order below; propose another checkout only when a check here fails.

- Record `worktreePath` (`current-checkout` for `$PWD`, otherwise `existing-worktree`), `analysisCommit = git -C <path> rev-parse HEAD`, and `baseCommit = git -C <path> merge-base <analysisCommit> origin/<base-branch>`.
- **Its branch decides what else happens.** A branch of this ticket is continued as in option 1. Another topic branch (`<prefix>/<user>/<topic>`) becomes the work branch, and no ticket branch is created (`references/branch-naming.md`). Its prefix must be the target's, since TeamCity builds no other: if it differs, say so and ask. If its `<user>` segment is not the current Git user's (`.agents/git.md`), it is someone else's branch: say so and ask before using it as the work branch, and ask for the push there separately — a combined commit-and-push approval (Phase 7) does not cover it. The commits in `<baseCommit>..<analysisCommit>` are non-ticket commits: list them once (`git -C <path> log --oneline <baseCommit>..<analysisCommit>`), record them as `nonTicketCommits` with `reviewBase = analysisCommit`, and name them in the Phase 1 statement, the RCA, the Phase 4 gate, and the reports (`references/revision-drift.md`); a test failure that comes from them has its own class in `references/local-tests/4-classifying-local-test-failures.md`. On `master` or a release branch the instruction settles the checkout only: those branches are never pushed (`.agents/git.md`), so propose the ticket branch in the question below.
- Local changes are judged as in option 3. If the Phase 0.0 check finds the checkout moved by someone else, the instruction and that safeguard conflict: ask.
- The instruction is the checkout confirmation. In place of the “Confirm once” question, state path, kind, branch, pinned commits, `nonTicketCommits`, and unrelated local paths, and ask only what it left open.

Select `worktreePath`, `worktreeKind`, `baseCommit`, and `analysisCommit` in this order:

1. **Existing ticket worktree (`existing-worktree`).** Only when continuing an unmerged prior-art branch for *this* ticket. If `git worktree list` holds that branch, inspect `git -C <path> status --short`, recommend reusing `<path>`, pin `analysisCommit = git -C <path> rev-parse HEAD`, and pin `baseCommit = git -C <path> merge-base <analysisCommit> origin/<base-branch>`.
2. **Existing clean release worktree (`existing-worktree`).** When `$PWD` tracks another release, has local edits beyond those option 3 allows, or holds active work, check `git worktree list` for a sibling worktree on `<base-branch>` with `git -C <path> status --short` empty. **Never** treat an unrelated `<prefix>/*` feature branch as a release worktree. Compare `git -C <path> rev-parse HEAD` with `origin/<base-branch>`:
   - If `HEAD` equals `origin/<base-branch>`, reuse `<path>` and pin `baseCommit = analysisCommit` to that SHA.
   - If `HEAD` is behind `origin/<base-branch>` or on another commit, never run Phase 3 against that stale/unrelated `HEAD`: propose to fast-forward/detach that clean worktree to `origin/<base-branch>` before Phase 3 (when safe for open IDEs; the consent is part of the single question below), or fall through to option 4.
3. **Current checkout (`current-checkout`).** Use `$PWD` in place only when `git status --short` is clean or lists only paths that are not the ticket's (recorded IDE-written files, untracked implementation plans under `.agents/plans/`, and paths the user confirms as unrelated in the single question below, where you show them), its branch and `HEAD` match the expected values of Phase 0.0, and switching/working there will not disturb active IDE work: if `$PWD` is on `<base-branch>` aligned to `origin/<base-branch>` (a fast-forward when behind needs the consent given in the single question below), pin `baseCommit = analysisCommit` to that SHA; if `$PWD` already holds the continued ticket branch, pin `analysisCommit = git rev-parse HEAD` and `baseCommit = git merge-base <analysisCommit> origin/<base-branch>`.
4. **New isolated bugfix worktree (`temporary-worktree`).** Otherwise recommend a dedicated sibling path (e.g. `../<repo-name>-<issue-id>`). Pin `baseCommit = analysisCommit = git rev-parse origin/<base-branch>` for fresh work, or `analysisCommit = git rev-parse <ticket-branch-ref>` and `baseCommit = git merge-base <analysisCommit> origin/<base-branch>` when continuing an unmerged ticket branch not checked out elsewhere.

**Confirm once.** Whichever option applies, ask a single question that shows `worktreePath`, `worktreeKind`, and the proposed or existing ticket branch name (`references/branch-naming.md`). Say in the question what a “yes” permits: creating the worktree at that path, or, for an existing checkout, fast-forwarding or detaching it when it is behind and switching it to the ticket branch; and, when reproduction tests were requested, that branch and the test files. It permits no production code, which stays behind the Phase 4 command. When discovery was done before the target question and the proposal is the same for every target on offer (or is stated per target), this question and the target question may share one dialog; keep them apart when prior art needs a decision first. When Phase 2 was declined and the worktree is new, offer in the same question to create it now, detached, for the analysis, or at implementation time. This is the only confirmation of the checkout and branch: Phase 2 step 2 and the Phase 4 gate present them as settled and ask again only when one of them changed.

**Materializing the worktree and preventing Phase 3 -> Phase 5 drift:**

- Defer creating the ticket branch (`git checkout -b` / `git worktree add -b`) until the first write gate: Phase 2 step 2 or Phase 5.
- When `worktreeKind = temporary-worktree` and Phase 2 was declined, follow the user's choice from the question above: create `<worktreePath>` now on detached `analysisCommit` (`git worktree add --detach <worktreePath> <analysisCommit>`) for Phase 3 inspection, promoting it in Phase 5 (`git -C <worktreePath> checkout -b <proposed-branch-name> <analysisCommit>`, or checking out the continued ticket branch at `<analysisCommit>`). If deferred until Phase 5, read target sources strictly from `<analysisCommit>` (`git show <analysisCommit>:<path>`, `git grep ... <analysisCommit>` — plus `git diff <baseCommit>..<analysisCommit> --` when continuing a branch), never `$PWD`, and state that limitation.
- **Start Phase 2/5 from `analysisCommit`, keep `baseCommit` on the release baseline, and revalidate on drift.** Use `references/revision-drift.md` for the expected-HEAD record, initial non-ticket commit inventory, and reconciliation after any later history change, including changes made outside the workflow.
