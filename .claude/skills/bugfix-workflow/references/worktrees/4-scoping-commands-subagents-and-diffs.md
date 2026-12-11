## 4. Scoping commands, subagents, and diffs

- Run all Git commands as `git -C <worktreePath> ...` (`status`, `rev-parse`, `checkout`, `diff <reviewBase> --`, `add`, `commit`, `push`).
- Read and edit files using paths rooted at `<worktreePath>`, never relative to `$PWD`.
- Pass `<worktreePath>` and `<analysisCommit>` / `<baseCommit>` explicitly to Phase 3 Explore subagents (`references/explore-prompts.md`) and Phase 4 / Phase 7 reviewers (`references/review-cycles.md`), who also get `<reviewBase>` and any `nonTicketCommits`.
