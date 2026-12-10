## 5. Temporary worktree cleanup (Phase 9)

Clean up only worktrees created for this issue (`worktreeKind = temporary-worktree`); never offer to remove `current-checkout` or `existing-worktree`.

1. Verify `git -C <worktreePath> status --short` is clean apart from the recorded `ideWrittenFiles` and that the branch is pushed (or user-acknowledged). If other uncommitted or unpushed work remains, report it and leave `<worktreePath>` in place.
2. Ask whether to keep `<worktreePath>` or remove it now, reminding the user to close it in IDEA and MPS first.
3. Only after explicit approval, run `git worktree remove <worktreePath>` and `git worktree prune` (never `--force` unless the remaining IDE-written files and untracked IDE leftovers are listed and explicitly approved).
