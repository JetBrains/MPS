# Git Worktree Selection, Revision Pinning, MPS Isolation, and Cleanup

Resolve the target checkout and pin the exact analysis revision right after target-version confirmation in Phase 1, before Phase 2 reproduction tests or Phase 3 root-cause analysis. Developers commonly keep sibling worktrees per release (`git worktree list`). Two worktrees of this repository retain identical `SModuleId`s, and `MPSModuleRepository.registerModule()` in one MPS process reuses an already-loaded `SModule` with that ID — so passing `projectPath` alone **does not** isolate two worktrees open in the same MPS instance.

Record this session state at the end of Phase 1:

```text
Target checkout:
- worktreePath: <absolute path>
- worktreeKind: current-checkout | existing-worktree | temporary-worktree
- baseRef: origin/<base-branch> | HEAD
- baseCommit: <exact 40-char target-release baseline SHA for full diff & failure comparison>
- analysisCommit: <exact 40-char SHA inspected in Phase 2/3 & branch start before Phase 6 edits>
- dependenciesReady: yes | bootstrapped via ant platform | pending user IDE build
- ideWrittenFiles: <paths the IDEs changed on opening the worktree | none>
- ideaProjectPath: <absolute path verified via IDEA MCP | unavailable>
- mpsProjectPath: <mpsProjectBaseDirectory from mps_mcp_list_open_projects | unavailable | not needed>
- mpsIsolation: <sole repo checkout in MPS instance + module descriptorFile under worktreePath | unavailable | not needed (JVM-only work)>
```

## 1. Prior-art check, checkout selection, and pinning `baseCommit` & `analysisCommit` (Phase 1)

Run read-only discovery once after target confirmation (do not repeat it in Phase 2 or Phase 3):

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

Keep two pinned SHAs distinct whenever continuing a ticket branch:

- **`baseCommit` (target-release baseline)** — the target-release commit from which the ticket's change set diverges: `git rev-parse origin/<base-branch>` for fresh work (**cherry-pick** / **re-implement**), or `git merge-base <analysisCommit> origin/<base-branch>` when **continuing an existing ticket branch**. Use `baseCommit` for complete-change review (`git -C <worktreePath> diff <baseCommit> --`) and for proving a failure is `pre-existing on base`. **Never** set `baseCommit` to a continued ticket branch's `HEAD` (that hides prior ticket commits from review and misclassifies their regressions as pre-existing).
- **`analysisCommit` (pinned Phase 2/3 & branch-start revision)** — the exact commit inspected in Phase 2/3 and started from in Phase 5: equals `baseCommit` for fresh work, or the continued ticket branch tip (`git rev-parse <ticket-branch>`) when continuing prior work (`<baseCommit>..<analysisCommit>` holds earlier ticket commits inspected in Phase 3 and included in Phase 7's diff).

Before selecting, repeat the Phase 0.0 check of the starting checkout. If its branch or `HEAD` differs from the expected values, someone else is working there: skip option 3, never write to `startCheckout`, and say so in the question below.

Select `worktreePath`, `worktreeKind`, `baseCommit`, and `analysisCommit` in this order:

1. **Existing ticket worktree (`existing-worktree`).** Only when continuing an unmerged prior-art branch for *this* ticket. If `git worktree list` holds that branch, inspect `git -C <path> status --short`, recommend reusing `<path>`, pin `analysisCommit = git -C <path> rev-parse HEAD`, and pin `baseCommit = git -C <path> merge-base <analysisCommit> origin/<base-branch>`.
2. **Existing clean release worktree (`existing-worktree`).** When `$PWD` tracks another release, has local edits, or holds active work, check `git worktree list` for a sibling worktree on `<base-branch>` with `git -C <path> status --short` empty. **Never** treat an unrelated `<prefix>/*` feature branch as a release worktree. Compare `git -C <path> rev-parse HEAD` with `origin/<base-branch>`:
   - If `HEAD` equals `origin/<base-branch>`, reuse `<path>` and pin `baseCommit = analysisCommit` to that SHA.
   - If `HEAD` is behind `origin/<base-branch>` or on another commit, never run Phase 3 against that stale/unrelated `HEAD`: propose to fast-forward/detach that clean worktree to `origin/<base-branch>` before Phase 3 (when safe for open IDEs; the consent is part of the single question below), or fall through to option 4.
3. **Current checkout (`current-checkout`).** Use `$PWD` in place only when `git status --short` is clean, its branch and `HEAD` match the expected values of Phase 0.0, and switching/working there will not disturb active IDE work: if `$PWD` is on `<base-branch>` aligned to `origin/<base-branch>` (a fast-forward when behind needs the consent given in the single question below), pin `baseCommit = analysisCommit` to that SHA; if `$PWD` already holds the continued ticket branch, pin `analysisCommit = git rev-parse HEAD` and `baseCommit = git merge-base <analysisCommit> origin/<base-branch>`.
4. **New isolated bugfix worktree (`temporary-worktree`).** Otherwise recommend a dedicated sibling path (e.g. `../<repo-name>-<issue-id>`). Pin `baseCommit = analysisCommit = git rev-parse origin/<base-branch>` for fresh work, or `analysisCommit = git rev-parse <ticket-branch-ref>` and `baseCommit = git merge-base <analysisCommit> origin/<base-branch>` when continuing an unmerged ticket branch not checked out elsewhere.

**Confirm once.** Whichever option applies, ask a single question that shows `worktreePath`, `worktreeKind`, and the proposed or existing ticket branch name (`references/branch-naming.md`). Say in the question what a “yes” permits: creating the worktree at that path, or, for an existing checkout, fast-forwarding or detaching it when it is behind and switching it to the ticket branch; and, when reproduction tests were requested, that branch and the test files. It permits no production code, which stays behind the Phase 4 command. When Phase 2 was declined and the worktree is new, offer in the same question to create it now, detached, for the analysis, or at implementation time. This is the only confirmation of the checkout and branch: Phase 2 step 2 and the Phase 4 gate present them as settled and ask again only when one of them changed.

**Materializing the worktree and preventing Phase 3 -> Phase 5 drift:**

- Defer creating the ticket branch (`git checkout -b` / `git worktree add -b`) until the first write gate: Phase 2 step 2 or Phase 5.
- When `worktreeKind = temporary-worktree` and Phase 2 was declined, follow the user's choice from the question above: create `<worktreePath>` now on detached `analysisCommit` (`git worktree add --detach <worktreePath> <analysisCommit>`) for Phase 3 inspection, promoting it in Phase 5 (`git -C <worktreePath> checkout -b <proposed-branch-name> <analysisCommit>`, or checking out the continued ticket branch at `<analysisCommit>`). If deferred until Phase 5, read target sources strictly from `<analysisCommit>` (`git show <analysisCommit>:<path>`, `git grep ... <analysisCommit>` — plus `git diff <baseCommit>..<analysisCommit> --` when continuing a branch), never `$PWD`, and state that limitation.
- **Start Phase 2/5 from `analysisCommit`, keep `baseCommit` on the release baseline, and revalidate on drift.** Phase 2 and Phase 5 start from `<analysisCommit>` rather than silently re-fetching `origin/<base-branch>`, while keeping `<baseCommit>` pinned to the target-release baseline. If the user requests advancing/rebasing onto a newer `origin/<base-branch>` tip or Phase 5 produces `git -C <worktreePath> rev-parse HEAD != <analysisCommit>`, run `git -C <worktreePath> diff <analysisCommit> HEAD --` before Phase 6, update `baseCommit = git -C <worktreePath> merge-base HEAD origin/<base-branch>`, and re-verify every RCA file/line path, test assumption, `build.txt`, and Phase 4 plan item. If anything relevant changed, pause before editing, report the delta, update/re-review the RCA and plan, and re-confirm authorization.

## 2. Worktree readiness and dependency bootstrap

Whenever `worktreePath` is new or differs from the Phase 0 directory, verify readiness before compiling, editing models, or running tests:

1. **Git status and revision.** Check `git -C <worktreePath> status --short` and confirm `git -C <worktreePath> rev-parse HEAD` matches `analysisCommit` (or the revalidated Phase 5 starting `HEAD`). Never stash, clean, or overwrite existing changes.
2. **Gitignored dependencies.** `.gitignore` excludes `/lib/`, `/build/dependencies`, `/mps-platform.tar.gz`, `/plugins/java`, `/plugins/mps-kotlin/kotlinc`, `/bin/*`, and compiled output (`classes`, `classes_gen`, `testclasses`). Fresh worktrees lack these folders until bootstrapped.
3. **Guided bootstrap.** Check `<worktreePath>/lib` and `<worktreePath>/plugins/java`. If missing, explain why, verify JDK 25 (`java -version` / `JAVA_HOME`, `.agents/quality-gates.md`), and ask explicit consent before running `ant -f <worktreePath>/build/build.xml platform` (reusing `~/.ivy2`) or letting the user initialize the worktree in IDEA (`.agents/tools.md`). The Ant target takes about two minutes with a warm `~/.ivy2`: run it in the background and continue with read-only work meanwhile.
4. **IDE-written files.** Opening a fresh worktree in IDEA or MPS can modify tracked files without any agent edit (seen: `.idea/inspectionProfiles/Project_Default.xml`). For a worktree created in this run, right after the user opens `<worktreePath>` in the IDEs and before your first edit, run `git -C <worktreePath> status --short` and record every listed path as `ideWrittenFiles`. A path that appears later and that neither you nor a build or generation you started wrote is IDE-written too: show it to the user and add it. Leave those files as they are. Keep them out of the reviewed diff (`git -C <worktreePath> diff <baseCommit> -- . ':(exclude)<path>'`, naming the excluded paths to the reviewer) and out of the commit set unless the user says otherwise. If the fix later has to edit a recorded file, take it off the list, tell the user, and include it in the diff.
## 3. Mandatory IDE re-binding and MPS worktree isolation

Re-bind IDEA whenever `worktreePath` differs from the Phase 0 checkout. The MPS part applies to every `worktreeKind`, `current-checkout` included, as soon as work uses `mps_mcp_*` tools or a live MPS run (model, language, or generator edits; `@tests` roots; MPS-backed RCA), and only then. When the phase at hand is plain JVM — for example a reproduction test that runs in `PlatformTestSuite` — only IDEA needs `<worktreePath>` open: record `mpsIsolation: not needed (JVM-only work)`, do not ask the user to open or isolate MPS, and come back to the MPS part when a later phase needs it.

- **IDEA MCP (`ideaProjectPath`).** Probe IDEA MCP with `projectPath="<worktreePath>"`. If rejected, ask the user to open `<worktreePath>` in IntelliJ IDEA with MCP active, then re-probe.
- **MPS MCP (`mpsProjectPath` + `mpsIsolation`) — `projectPath` does NOT isolate two worktrees in one MPS instance.** Identical `SModuleId`s cause `MPSModuleRepository.registerModule()` to keep the first checkout's `SModule` and link the second `MPSProject` as another owner, so `mps_mcp_*` calls with `projectPath="<worktreePath>"` can read and edit the **original checkout** on disk. Enforce both checks before `mps_mcp_*` work:
  1. **Separate MPS instance or closed original checkout.** Call `mps_mcp_list_open_projects`. If `<worktreePath>` is missing **or** any other checkout/worktree of this repository is open in the same MPS instance, ask the user either to **close the other MPS checkout(s)** before opening `<worktreePath>`, or to open `<worktreePath>` in a **separate MPS instance** (e.g. `MPS (2nd inst.)` or standalone MPS with its own MCP server). Re-run `mps_mcp_list_open_projects` to confirm `<worktreePath>` is the sole open checkout of this repo there, and pass its `mpsProjectBaseDirectory` as `projectPath` on every `mps_mcp_*` call. Never fall back to raw `.mps` / `.mpl` XML.
  2. **Verify loaded module paths before editing (and before MPS-backed RCA or `@tests` runs).** Check `mps_mcp_read_ide_log` (`since=ideStartTimestamp`, `minLevel="WARN"`) for `Trying to register a module with the same identity` or foreign checkout paths, and before mutating models/modules or running `MAKE`, run a read-only MPS Console check (`mps-console` skill) printing `((AbstractModule) m).getDescriptorFile().getPath()` for target module(s) in `#modules<project>`. Every returned path must be inside `<worktreePath>/`; if any points elsewhere, **stop immediately** and ask the user to close the conflicting project or restart MPS with only `<worktreePath>` open.

## 4. Scoping commands, subagents, and diffs

- Run all Git commands as `git -C <worktreePath> ...` (`status`, `rev-parse`, `checkout`, `diff <baseCommit> --`, `add`, `commit`, `push`).
- Read and edit files using paths rooted at `<worktreePath>`, never relative to `$PWD`.
- Pass `<worktreePath>` and `<analysisCommit>` / `<baseCommit>` explicitly to Phase 3 Explore subagents (`references/explore-prompts.md`) and Phase 4 / Phase 7 reviewers (`references/review-cycles.md`).

## 5. Temporary worktree cleanup (Phase 9)

Clean up only worktrees created for this issue (`worktreeKind = temporary-worktree`); never offer to remove `current-checkout` or `existing-worktree`.

1. Verify `git -C <worktreePath> status --short` is clean apart from the recorded `ideWrittenFiles` and that the branch is pushed (or user-acknowledged). If other uncommitted or unpushed work remains, report it and leave `<worktreePath>` in place.
2. Ask whether to keep `<worktreePath>` or remove it now, reminding the user to close it in IDEA and MPS first.
3. Only after explicit approval, run `git worktree remove <worktreePath>` and `git worktree prune` (never `--force` unless the remaining IDE-written files and untracked IDE leftovers are listed and explicitly approved).
