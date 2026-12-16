# Git conventions

The default remote is `origin` (`git@github.com:JetBrains/MPS-development.git`).

## Protected branch

`master` is the protected branch. Never push directly to `master`.
Release branches (e.g. `2025.1`, `2025.3`, etc.) - branches named with full release version names are protected. Never push directly to release branches.

## Branch naming

* `<MPS_VERSION>/<user_name>/<topic>`, for example `261/vaclav/MPS-39848-short-topic`.
* `user_name` is the current Git user name in lower case. Use the OS user name if the Git user name is not suitable.
* `MPS_VERSION` is derived from the MPS version number of the base: `2026.1` -> `261`, `2026.2` -> `262`, `2026.3` -> `263`. The last digit is only allowed to be `1`, `2`, or `3`.
  * Off a release branch, use that release's version.
  * Off `master`, use the version that [`master` represents](#branching).
  * Off a feature branch that already follows `<MPS_VERSION>/<user_name>/<topic>`, use the same `MPS_VERSION`.

## Branching

Branches named with a full release version, such as `2024.3`, are release branches of past or upcoming releases. The greatest numbered release branch represents the upcoming release. `master` represents the release after it. For example, if `2026.3` is the greatest numbered release branch, it is the upcoming release (`263/...`) and `master` is the follow-up version (`271/...`).

Do not derive the version of `master` from `build.txt`: the file on `master` can lag behind and still hold the number of the upcoming release. Confirm the `MPS_VERSION` prefix for `master` against TeamCity `mps.idea.platform.number` when the `teamcity` CLI is available (see [TeamCity](tools.md#teamcity)).

**Choose the base.** Before deriving a branch, check the current branch and recent local and remote release branches. If the task is tied to a YouTrack fix version or a user-named release branch, use that release as the base. Otherwise use the greatest numbered release branch (the upcoming release) unless the user says otherwise.

**Stay or branch.** If the current branch already follows `<MPS_VERSION>/<user_name>/<topic>` and the task is a continuation of that work, stay on it. Create a new branch only when the user asks or when the task clearly requires isolating a new change.

**Create the branch** without checking the base out: `git fetch origin <base>` then
`git checkout -b <MPS_VERSION>/<user_name>/<topic> origin/<base>`. A plain `git checkout <base>`
fails whenever a sibling worktree already holds that branch (`git worktree list`), which is the
normal state of this repository.

If the current HEAD already carries commits you must build on (a topic branch ahead of the
release), branch off HEAD instead — `git checkout -b <name>` with no base — and record the actual
base commit, because fetching or checking the release branch out would discard that work.

## Git worktrees

Do not create a new Git worktree for ad-hoc branch work unless the user asks for one.

Structured workflows such as `bugfix-workflow` are an exception: after confirming the target release, they inspect `git worktree list`, prefer reusing an existing clean worktree whose `HEAD` matches the fetched target release base (or holds unmerged work for the ticket), and may propose creating an isolated bugfix worktree when switching branches in place would disturb another release, uncommitted changes, or an active IDE session. Always confirm the worktree path with the user before running `git worktree add`, and ask at completion before removing a temporary worktree created for the task.

## Commit format

* **Subject line:** `<Area> - <summary>`, where `<Area>` is a short component/topic tag and `<summary>`
  briefly describes the change. Examples: `MPSCLI - create build script`, `MPSCLI - Switch to Gson`,
  `MPSCLI - fix tests`. Keep the subject to a single concise line.
  The form `<area>: <summary>` is also accepted where recent history for the path uses it, for
  example `mcp-tools: defect D129`. Use one separator per subject, never both.
* **Issue-driven commits:** when the commit fixes a ticket, put the ID in the subject after the
  area — `<Area> - <MPS-NNNNN> <summary>` (or `<area>: <MPS-NNNNN> <summary>`); the branch name is not preserved after a squash/merge.
  Only commits that actually implement the fix carry the ID; leave it off refactorings, cleanups,
  and unrelated drive-by changes that happen to sit on the same branch.
  Pick `<Area>` from recent history for the path you touched (`git log --oneline -20 -- <path>`);
  if that history shows no consistent tag, use the top-level directory or subsystem name rather
  than coining a new one.
* **Body (optional):** after a blank line, explain the *what/why* — bullet points are fine for
  multi-part changes. Wrap prose at a sensible width.
* **Trailers last:** any trailers (`Co-Authored-By`, issue/MR references, etc.) go in a final,
  separate paragraph after a blank line, not mixed into the body.

## AI co-authorship

Every commit produced with AI assistance must include this trailer:

`Co-Authored-By: <identity of the AI agent>`

Use the identity of the agent that produced the commit, e.g. `Co-Authored-By: Codex
<codex@openai.com>`, `Co-Authored-By: Junie <junie@jetbrains.com>`, or `Co-Authored-By: Claude
<noreply@anthropic.com>`. Do not invent an address for an agent already listed here. The name may
include the model, for example `Claude Opus 5.5 <noreply@anthropic.com>`.

## Pushing

* Feature branches following the `<MPS_VERSION>/<user_name>/<...>` pattern are pushed to `origin`;
  set the upstream on first push with `git push -u origin <branch>`.
* Ask before the first push of a new branch — it publishes work. Reuse that approval for later
  pushes of the same branch unless the user says otherwise.
* Never push to the protected `master` or release branches (see above).

## Commit hygiene

- One logical change per commit.
- Amend only the last commit and only if it has not been pushed.
- After a PR is under review: add new commits; never amend or rebase pushed history.
- Keep the branch up to date by merging its **base** (`git merge origin/<base>`), not by rebasing.
  For work off `master`, merge `origin/master`. For work off a release branch, merge that release —
  never merge `origin/master` into a release-based branch.
- If a force-push is unavoidable, use `--force-with-lease`. Do not force-push to rewrite CI history
  or to make a build look green.
