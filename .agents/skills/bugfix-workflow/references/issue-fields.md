# Issue Fields to Extract

After `get_issue`, display:

- **Summary** and **Description**
- **Type**, **State**, **Priority**, and **Subsystem** (when available)
- **Current Fix Version(s)** and **Affected Version(s)** (when present)
- **Assignee** and **Reporter**
- **Attachments** and **linked issues**; inspect attachments if relevant
- **Linked VCS commit count** (`commitsCount`); request linked commits with `recentCommitsCount` up to the tool's 50-commit limit, and disclose if the count exceeds that limit
- **Comment count** and relevant comments; fetch all comments with `get_issue_comments` in pages of up to 10 before Phase 3 prior-art analysis
- Any fixed-build metadata or earlier “fixed” comments that may affect the task

Retain raw issue data. Phase 3 owns the prior-art search across comments, commits, branches, and worktrees; do not duplicate that investigation here. Do not treat the default five recent comments as a complete history when the issue reports more comments.
