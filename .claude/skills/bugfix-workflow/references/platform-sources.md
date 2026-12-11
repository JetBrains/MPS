# IntelliJ Platform Sources

Use platform sources only when the root cause or a safe fix may depend on platform behavior, such as a platform API contract, implementation, lifecycle, threading, or compatibility detail that cannot be established from the MPS code and tests alone. If uncertain, explain why and ask whether platform analysis is needed; do not block an MPS-only path without reason.

## Bundled sources first

The dependency bootstrap (`ant platform`, `references/worktrees.md` §2) unpacks the platform archive, which carries the sources of the platform build MPS compiles against as `<checkout>/lib/src/platform-sources.zip` and that build's number as `lib/build.txt`, and the IDEA project attaches that zip to its platform libraries. No platform checkout, second IDEA project, or Git state is involved, so use it before anything below.

```bash
cat <checkout>/lib/build.txt     # MPS-<platform build>, e.g. MPS-263.8311.764
git -C <worktreePath> show <analysisCommit>:build/version.properties | grep -E '^mps\.(idea\.platform\.number|platform\.build)='
```

The zip is version-matched when `lib/build.txt` equals `MPS-` plus `mps.platform.build` with `${mps.idea.platform.number}` filled in. If `mps.platform.build` is a `latest.*` selector, only the `mps.idea.platform.number` prefix can be compared: say that the build number is unverified. `<checkout>` is `<worktreePath>`; a zip from another checkout counts only if it passes the same comparison.

Locate a class with IDEA MCP on the MPS project — `search_symbol(q="<ClassName>", include_external=true, projectPath="<checkout>")` returns `lib/src/platform-sources.zip!/<path>` with line ranges — or with `unzip -l <zip> | grep <ClassName>`, and read it with `unzip -p <zip> <path>`. For an Explore agent, extract the packages in question into a new directory outside the repository (`unzip -q <zip> '<package path>/*' -d "$(mktemp -d)"`) and pass that path. Cite such evidence as `platform-sources.zip!/<path>:<lines>` together with the build from `lib/build.txt`.

A matched zip is version-matched platform source for Phase 3, and the wait-or-proceed question does not arise. Go on to a platform checkout, as described in the rest of this file, only when the zip is missing or mismatched, lacks the code in question, or the question needs history (`git log`, blame) or a usage search across the platform.

## Locate and verify access

First check only likely sibling checkouts, for example:

```bash
for path in ../intellij-community ../intellij ../idea; do
  if test -d "$path"; then printf '%s\n' "$path"; fi
done
```

If no checkout is found, ask: **“Platform sources seem necessary for this investigation, but I couldn't find a checkout among the usual sibling directories. What is their exact path?”** Do not guess other paths. If a candidate exists, probe it using IDEA MCP with the candidate's absolute path as `projectPath`, for example `search_symbol(q="com.intellij.openapi.project.Project", projectPath="<platform-path>")`. Distinguish an MCP/project-access error from a symbol-not-found result; if the candidate is not open in IDEA, ask: **“I found platform sources at `<platform-path>`, but they are not available through IDEA MCP. Please open that exact project in IDEA with the MCP plugin enabled.”** Then retry the same probe. A path on disk alone does not establish IDEA MCP access.

If the platform need becomes clear during RCA, pause and perform these same location and access checks. If no version-matched source can be made available, ask once whether to wait or proceed with explicitly limited MPS-only analysis. Do not repeat this question in Phase 3.

## Check version alignment

After the target MPS base branch is confirmed, read its expected platform source revision, not an unrelated local file:

```bash
git show origin/<base-branch>:build/version.properties | grep -E '^mps\.idea\.platform\.number='
```

Use the concrete `mps.idea.platform.number` value (for example `261.27258`) as the expected source branch/build. This repository property is the full platform build; the TeamCity project parameter of the same name holds only the three-digit branch prefix (`261`) and says nothing about the platform revision. Do not treat `idea.platform.version` as source revision evidence. Treat `idea.commit` as usable only when it is a concrete resolved value; if it literally contains a template such as `${mps.idea.platform.number}`, it is not a revision and must not be reported as one.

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

The final command checks the current remote without updating local refs. Compare the local tracking-ref SHA from `rev-parse` with the remote SHA from `ls-remote`; a local ref that is absent or differs from the remote is not current evidence. Report whether the checkout is dirty, whether the local ref matches the remote, and whether the branch currently exists on `origin`. The local `origin/<number>` ref is often missing, because platform checkouts rarely fetch every release branch; that is not an error. Do not wrap these commands in `timeout`: it is not installed on macOS.

### Dirty checkout

A checkout is dirty when `status --short` lists any entry other than untracked (`??`) files. Untracked files alone do not make it dirty for this purpose: list them and leave them.

Never stash, discard, or overwrite platform changes on your own initiative, and never switch a dirty checkout. A dirty platform checkout is common and often holds only IDE-written settings (`.idea/misc.xml`, `.idea/vcs.xml`). Show the user `git -C <platform-path> status --short` and `git -C <platform-path> diff HEAD` (staged changes included), then ask one question with these options, offering 1 and 2 only when `ls-remote` found the branch:

1. **Read without switching** (no change to the working tree, no reindexing): fetch only the ref with `git -C <platform-path> fetch origin <number>:refs/remotes/origin/<number>` and use the read-only fallback below.
2. **Restore the listed files, then fetch and switch.** Either the user cleans the checkout, or the user tells you explicitly to restore exactly the tracked files shown. Only then run `git -C <platform-path> restore --staged --worktree -- <those files>`; never `git stash`, `git reset --hard`, `git clean`, or a restore of a file whose diff the user did not see. Afterwards re-run the prechecks; if the checkout is now clean, fetch and switch as in “Clean checkout” without asking its question again, because choosing this option is the switch consent.
3. **MPS-only analysis**, with the platform limitation stated in the RCA.

Recommend option 1 when the diff holds anything beyond IDE-written settings.

### Clean checkout

If the checkout is clean and the remote branch exists, ask once:

> The MPS target expects platform revision `<number>`. The available checkout is `<branch/ref>`, with `build.txt` `<build-value>`. The checkout is clean; `origin/<number>` is <current locally | missing or stale locally, but present on the remote>. Should I <switch to the current local ref | fetch the current `origin/<number>` and switch to it> in `<platform-path>`? IDEA may reindex the project if it is open.

Only after an explicit yes may you fetch when needed and switch (use `git switch --detach origin/<number>` for the current local ref). Then recheck `HEAD`, branch containment, and `build.txt`. If the remote branch does not exist, stop and ask how to proceed; do not invent a revision. If the user declines, follow their answer; otherwise offer waiting for matching sources or proceeding with MPS-only analysis, as a single question.

### Read-only fallback

A user-approved read-only fallback may use:

```bash
git -C <platform-path> show origin/<number>:<path>
git -C <platform-path> grep <pattern> origin/<number> -- <path>
```

This is authoritative textual evidence only for the exact path/revision and lines shown; cite the ref and path. It does not prove IDEA indexing, permit broad semantic conclusions, or replace IDEA MCP navigation when callers/usages or project context matter. Use `origin/<number>` only when the local ref was verified to match the remote. If it is absent or stale, fetch it with the user's approval using the explicit refspec `git -C <platform-path> fetch origin <number>:refs/remotes/origin/<number>`; a plain `git fetch origin <number>` updates only `FETCH_HEAD` when the checkout's `remote.origin.fetch` does not cover that branch (a single-branch or narrowed clone). The fetch changes neither the working tree nor `HEAD`. If the user declined fetching, do not run a failing `git show`/`git grep`; state that no version-matched source lookup is available, then ask once whether to wait or proceed with MPS-only analysis. Label any successful lookup clearly as read-only textual evidence. Never edit, compile, or run platform sources; restoring files the user explicitly told you to restore (Dirty checkout, option 2) is the only change you make to their working tree.
