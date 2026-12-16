## 3. Mandatory Phase 6 pre-review gate checklist

Run narrowest-to-broadest before Phase 7 (and re-run affected steps 1–4 after any Phase 7 or Phase 8 edit):

1. **Diagnostics & generation**: `get_file_problems` + `build_project` for JVM edits; `mps_mcp_check_root_node_problems` + `MAKE` (when `source_gen` changes) + `mps_mcp_read_ide_log` (`minLevel="WARN"`) for MPS edits; `references/build-script-sync.md` for dependency/module edits; for `.iml` or project-library edits, the Build script row of `.agents/architecture/dependencies.md`.
2. **Phase 2 reproduction tests**: re-run and confirm green unchanged.
3. **Phase 6 fix tests**: run all new/updated tests, verify fail-before-fix where practical, and verify CI registration (recording per-change skip reasons when omitted).
4. **Focused neighboring local suite(s)**: run the smallest covering configuration/suite, plus `CoreTestSuite` when a dependency of an MPS module under `core/`, `editor/`, `languages/`, `workbench/` or `plugins/` changed and, when relevant, headless or plugin-absent operation (`get_run_configurations` and `.agents/quality-gates.md`; for Ant scripts, read verdicts from fresh `TEST-*.xml` reports, never exit status).
5. **Classify every failure**: enter Phase 7 only with zero `caused by my change` failures and the user's decision on every `caused by non-ticket commits` failure (`references/local-tests/4-classifying-local-test-failures.md`).
