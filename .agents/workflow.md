# Editing and review

## Editing strategy

- Keep changes minimal — only touch what the task requires.
- Don't introduce new abstractions when existing patterns already solve the problem.
- Follow `.agents/conventions.md` for style, naming, module boundaries, and source of truth.
- When changing public behavior, update the nearest relevant documentation.

## Implementation plans

- When you make an explicit plan, prefer saving it as a Markdown file in [.agents/plans/](plans/). Update the existing plan when resuming work.
- Use the [plan template](plans/README.md). Keep the plan's state (`active`, `delayed` or `fixed`) and associated YouTrack issues current. Include issue IDs whenever possible. Work can proceed without an issue.
- Leave plan files out of commits unless the user asks to commit them. They are not ignored by Git, so stage files by path.
- Once implemented, mark the plan `fixed` and ask the user whether to delete the file or attach it to YouTrack for documentation. If there are multiple issues, confirm which should receive the attachment. If there are none, ask whether to delete the plan or which issue to use.
- Keep the file until the user chooses. Delete it only on request. For attachments, follow the [YouTrack permissions](tools.md#youtrack) and verify the upload.

## Merge conflicts

- Before resolving conflicts, inspect both versions and identify which side owns the behavior.
- Preserve user or upstream changes that are unrelated to the task.
- After resolving a conflict in MPS-generated or generated-adjacent code, check whether the real fix belongs in the MPS model or generator.
- Re-run the smallest validation that covers the conflicted area.

## Reviews

- Start with the change itself: which line changes the behavior that was reported, and which test would have failed without it. A clean, minimal diff that does not address the report is still a defect.
- For review requests, lead with concrete findings ordered by severity.
- Cite file and line references for each finding.
- Focus on bugs, regressions, missing tests, API compatibility, dependency boundaries, generated-source drift, and validation gaps.
- If the change touches `.iml` files, project libraries, plugin descriptors, MPS module or model dependencies or build scripts, apply [Review the change](architecture/dependencies.md#review-the-change).
- If no issues are found, say so and list any residual validation risk.
