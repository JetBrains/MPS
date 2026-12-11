# Git Worktree Selection, Revision Pinning, MPS Isolation, and Cleanup

Resolve the target checkout and pin the exact analysis revision right after target-version confirmation in Phase 1, before Phase 2 reproduction tests or Phase 3 root-cause analysis. Developers commonly keep sibling worktrees per release (`git worktree list`). Two worktrees of this repository retain identical `SModuleId`s, and `MPSModuleRepository.registerModule()` in one MPS process reuses an already-loaded `SModule` with that ID — so passing `projectPath` alone **does not** isolate two worktrees open in the same MPS instance.

Record this session state at the end of Phase 1:

```text
Target checkout:
- worktreePath: <absolute path>
- worktreeKind: current-checkout | existing-worktree | temporary-worktree
- baseRef: origin/<base-branch> | HEAD
- baseCommit: <exact 40-char target-release baseline SHA: failure baseline; also the review base unless nonTicketCommits exist>
- analysisCommit: <exact 40-char SHA inspected in Phase 2/3 & branch start before Phase 6 edits>
- reviewBase: <baseCommit | analysisCommit when nonTicketCommits is not empty: where the reviewed ticket diff starts>
- nonTicketCommits: <none | SHAs of baseCommit..analysisCommit on a user-selected topic branch>
- dependenciesReady: yes | bootstrapped via ant platform | pending user IDE build
- ideWrittenFiles: <paths the IDEs changed on opening the worktree | none>
- ideaProjectPath: <absolute path verified via IDEA MCP | unavailable>
- mpsProjectPath: <mpsProjectBaseDirectory from mps_mcp_list_open_projects | unavailable | not needed>
- mpsIsolation: <sole repo checkout in MPS instance + module descriptorFile under worktreePath | unavailable | not needed (JVM-only work)>
```

One file per section, each self-contained. Read only the files for your job, and when you need more than one, Read them all in one parallel batch.

| Section | File |
|---|---|
| 1. Prior-art check, checkout selection, and pinning `baseCommit` & `analysisCommit` (Phase 1) | `references/worktrees/1-prior-art-check-checkout-selection.md` |
| 2. Worktree readiness and dependency bootstrap | `references/worktrees/2-worktree-readiness-and-dependency-bootstrap.md` |
| 3. Mandatory IDE re-binding and MPS worktree isolation | `references/worktrees/3-mandatory-ide-re-binding-and.md` |
| 4. Scoping commands, subagents, and diffs | `references/worktrees/4-scoping-commands-subagents-and-diffs.md` |
| 5. Temporary worktree cleanup (Phase 9) | `references/worktrees/5-temporary-worktree-cleanup-phase-9.md` |
