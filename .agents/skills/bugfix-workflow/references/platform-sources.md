# IntelliJ Platform Sources

Use platform sources only when the root cause or a safe fix may depend on platform behavior, such as a platform API contract, implementation, lifecycle, threading, or compatibility detail that cannot be established from the MPS code and tests alone. If uncertain, explain why and ask whether platform analysis is needed; do not block an MPS-only path without reason.

## Locate and verify access

First check only likely sibling checkouts, for example:

```bash
for path in ../intellij-community ../intellij ../idea; do
  if test -d "$path"; then printf '%s\n' "$path"; fi
done
```

If no checkout is found, ask: **“Platform sources seem necessary for this investigation, but I couldn't find a checkout among the usual sibling directories. What is their exact path?”** Do not guess other paths. If a candidate exists, probe it using IDEA MCP with the candidate's absolute path as `projectPath`, for example `search_symbol(q="com.intellij.openapi.project.Project", projectPath="<platform-path>")`. Distinguish an MCP/project-access error from a symbol-not-found result; if the candidate is not open in IDEA, ask: **“I found platform sources at `<platform-path>`, but they are not available through IDEA MCP. Please open that exact project in IDEA with the MCP plugin enabled.”** Then retry the same probe. A path on disk alone does not establish IDEA MCP access.

If the platform need becomes clear during RCA, pause and perform these same location and access checks. If no version-matched source can be made available, ask once whether to wait or proceed with explicitly limited MPS-only analysis. Do not repeat this question in Phase 2.

## Check version alignment

After the target MPS base branch is confirmed, read its expected platform source revision, not an unrelated local file:

```bash
git show origin/<base-branch>:build/version.properties | grep -E '^mps\.idea\.platform\.number='
```

Use the concrete `mps.idea.platform.number` value (for example `261.27258`) as the expected source branch/build. Do not treat `idea.platform.version` as source revision evidence. Treat `idea.commit` as usable only when it is a concrete resolved value; if it literally contains a template such as `${mps.idea.platform.number}`, it is not a revision and must not be reported as one.

In the platform checkout, read both the active branch and the checked-out build metadata:

```bash
git -C <platform-path> rev-parse --abbrev-ref HEAD
git -C <platform-path> show HEAD:build.txt
```

The expected match is branch `<number>` and `build.txt` `<number>.SNAPSHOT` (or the same `<number>` build with a documented suffix). If detached, inspect `git -C <platform-path> branch -r --contains HEAD` and the commit's `build.txt`. Report expected and actual as separate values; define `<actual>` as the branch/ref plus exact `build.txt` value, not one or the other. If they do not match, do not draw platform conclusions from the checkout.

## Safe prechecks and checkout consent

Before asking to switch a mismatched checkout, run read-only prechecks:

```bash
git -C <platform-path> status --short
git -C <platform-path> branch -r --list 'origin/<number>'
git -C <platform-path> rev-parse --verify refs/remotes/origin/<number>
git -C <platform-path> ls-remote --heads origin <number>
```

The final command checks the current remote without updating local refs. Compare the local tracking-ref SHA from `rev-parse` with the remote SHA from `ls-remote`; a local ref that is absent or differs from the remote is not current evidence. Report whether the checkout is dirty, whether the local ref matches the remote, and whether the branch currently exists on `origin`. If the checkout is dirty, do not offer a switch as an immediate action; report the exact status and ask the user how to proceed. Never stash, discard, or overwrite platform changes.

If the checkout is clean and the remote branch exists, ask once:

> The MPS target expects platform revision `<number>`. The available checkout is `<branch/ref>`, with `build.txt` `<build-value>`. The checkout is clean; `origin/<number>` is <current locally | missing or stale locally, but present on the remote>. Should I <switch to the current local ref | fetch the current `origin/<number>` and switch to it> in `<platform-path>`? IDEA may reindex the project if it is open.

Only after an explicit yes may you fetch when needed and switch (use `git switch --detach origin/<number>` for the current local ref). Then recheck `HEAD`, branch containment, and `build.txt`. If the remote branch does not exist, stop and ask how to proceed; do not invent a revision. If the user declines, follow their answer; otherwise offer waiting for matching sources or proceeding with MPS-only analysis, as a single question.

A user-approved read-only fallback may use:

```bash
git -C <platform-path> show origin/<number>:<path>
git -C <platform-path> grep <pattern> origin/<number> -- <path>
```

This is authoritative textual evidence only for the exact path/revision and lines shown; cite the ref and path. It does not prove IDEA indexing, permit broad semantic conclusions, or replace IDEA MCP navigation when callers/usages or project context matter. Use `origin/<number>` only when the local ref was verified to match the remote. If it is absent or stale and the user declined fetching, do not run a failing `git show`/`git grep`; state that no version-matched source lookup is available, then ask once whether to wait or proceed with MPS-only analysis. Label any successful lookup clearly as read-only textual evidence. Never modify, compile, or run platform sources.
