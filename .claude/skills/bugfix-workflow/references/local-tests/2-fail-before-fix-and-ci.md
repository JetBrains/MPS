## 2. Fail-before-fix and CI registration checks

- **Phase 2 reproduction tests**: their Phase 2 red baseline proves pre-fix failure; confirm they pass unchanged.
- **Phase 6 regression tests**: where practical, verify each new test fails without the production edit — either run it right before applying the edit, or (when `<worktreePath>` has no other local edits) briefly revert only your own session edit, observe the failure, and restore it (never `git stash`, `git reset`, or touch unedited files). If generation coupling, rebuild cost, or UI setup makes toggling impractical, state why.
- **TeamCity registration**: trace which suite, `Mcp*TestSuite` sub-suite, or `build/tests/mps*.xml` script runs each new test; wire in missing entries or run `references/build-script-sync.md` so regenerated `build/tests/mps*.xml` files enter the diff.
