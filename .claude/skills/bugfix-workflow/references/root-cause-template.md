# Root Cause Analysis Template

Present to the user:

```
## Root Cause Analysis — <issue ID>

### Problem Summary
<1–2 sentence description of what goes wrong and why>

### Code Path
<Numbered list of the key steps, with file:line references>

### Root Cause
<What exactly causes the failure — a missing null check, wrong assumption,
 API misuse, race condition, platform behaviour change, etc.>

### Platform Involvement
<Is a platform API behaving unexpectedly? A platform change relevant? Or is
 it entirely within MPS code? State the platform revision checked, or explain why
 platform sources were unavailable/not needed.>

### Evidence and Confidence
<Target-release baseline (`<baseRef>` @ `<baseCommit>`) and pinned analysis revision (`<analysisCommit>` in `<worktreePath>`; include `<baseCommit>..<analysisCommit>` summary when continuing a ticket branch, or the `nonTicketCommits` of a user-selected branch), reproduction/test result, source evidence, and any remaining uncertainty>

### Affected Versions
<Which versions are likely affected and why>
```
