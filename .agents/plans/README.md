# Implementation plans

Use one Markdown file per plan with a descriptive name, saved in this directory. Start with this template. Leave plan files out of commits unless the user asks to commit them.

The state is one of:

- `active` — work is in progress or about to start.
- `delayed` — work is paused; say why in the plan.
- `fixed` — the plan is implemented.

List all related YouTrack IDs when available, or write `none`.

```markdown
# <Goal>

- **State** active
- **YouTrack** <issue IDs or none>

- [ ] <Implementation step>
- [ ] <How to verify the result>
```

After implementation, [ask the user about deletion or attachment](../workflow.md#implementation-plans).
