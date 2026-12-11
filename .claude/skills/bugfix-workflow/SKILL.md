---
name: bugfix-workflow
description: Structured MPS bugfix workflow driven by a YouTrack issue ID — preflight checks, version and branch derivation, optional reproduction tests written before analysis, parallel problem analysis, independently reviewed solution and implementation cycles with test coverage of the fix, build-script synchronization, TeamCity feature-branch validation, and YouTrack updates.
---

# MPS Bugfix Workflow

Guide the bugfix from issue triage through validation. Follow the phases in order. Never implement before the user explicitly authorizes implementation.

The issue is the YouTrack ID (`MPS-NNNNN`) in the request text (`$ARGUMENTS` when the host substitutes it). Anything else in that text is the user's instructions for this run (a target release, “stay on this branch”, “no reproduction tests”). Such an instruction answers the question it covers: restate how you read it instead of asking that question, and ask only when it is ambiguous or conflicts with a safeguard of this skill. It never waives a gate it does not name: implementation authorization, commit, push, and YouTrack writes keep their own approval. Always-on project rules apply: `AGENTS.md` and `.agents/git.md`, `.agents/conventions.md`, `.agents/tools.md`, `.agents/workflow.md`, and `.agents/quality-gates.md`. This skill owns the bugfix sequence; those files remain authoritative for their topics.

**Required companion skills — load during Phase 0, before analysis:**

| Skill | Responsibility |
|---|---|
| `mps-mcp-workflow` | MPS MCP contract, project resolution, model editing and validation, and the index of MPS skills. Route to the relevant `mps-aspect-*` / `mps-language-*` skill if the fix touches one. |
| `teamcity-cli` | TeamCity CLI syntax used by mandatory final validation. |

If a required skill or MCP server is listed as installed but filtered/deferred, restore or enable the full capability before treating it as unavailable. Do not mistake a filtered toolset for a disconnected server. If it is not connected at all, ask the user to start/enable it. Never use `mps_mcp_initialize_project_for_agents` in this repository; it writes files.

## Critical Directives

- **No implementation without explicit user authorization.** Complete analysis, solution design, and the selected solution-review cycle first. Ask for authorization only after presenting the settled plan and review history. The only project files written earlier are the reproduction tests of Phase 2, and only when the user asked for them in Phase 0.5; that answer never covers production code.
- **Tests are the user's choice, made up front.** Phase 0.5 asks two separate questions: reproduction tests before analysis (Phase 2) and test cases covering the code changes (Phase 6). Do not create either kind without a “yes”, and never skip a requested kind silently: say what was left out and why.
- **Review by default for non-trivial bugs.** Ask the user at the beginning whether they want independent review. Recommend no review only for a clearly trivial issue; otherwise recommend review. Respect the user's choice and record it. Review cycles and reporting are in `references/review-cycles.md`.
- **Never skip Phase 0 preflight.** Surface each missing or filtered capability before relying on it; restore filtered MCP servers before declaring them unavailable.
- **Pass the local validation gate before review and before CI.** Complete diagnostics, regeneration, reproduction/fix tests (with fail-before-fix and TeamCity suite registration checks), focused neighboring local suites, and the `Local Validation Report` in `worktreePath` before entering Phase 7 review or requesting Phase 8 push (`references/local-tests.md`).
- **A fix is not done until TeamCity is green**, or every remaining failure is proven pre-existing on the base branch. Local validation is necessary before review and push, not sufficient to close the issue. The only other legal ending is an explicit `not validated — <reason>` verdict that includes the local validation summary and names what was and was not run. See Phase 8 and `references/teamcity-validation.md`.

## Phase 0 — Pre-flight Checks

Verify required inputs and tools before analysis. Load the two required companion skills above during this phase.

### 0.0 — Starting checkout and skill revision

This skill, its `references/*.md`, and the `.agents/*.md` rules are read from the working tree of the checkout the session started in (`startCheckout`). Another person or agent may switch that checkout during the run, and a fast-forward in `current-checkout` mode can change those files too. Record the state first:

```bash
git rev-parse --show-toplevel      # startCheckout
git rev-parse --abbrev-ref HEAD    # startBranch
git rev-parse HEAD                 # startHead; also skillCommit, the revision of the skill in use
git status --short -- .agents .claude/skills/bugfix-workflow
```

`skillDir` is the directory this `SKILL.md` was loaded from, relative to `startCheckout` (`.claude/skills/bugfix-workflow` or `.agents/skills/bugfix-workflow`). If the last command lists uncommitted edits to the skill or the rules, `skillCommit` does not hold what was loaded: tell the user now, and if `HEAD` moves later in that state, stop and ask which revision to continue with, because the fallback below cannot recover those edits.

At the start of every later phase, and whenever a cited reference is missing or does not contain what `SKILL.md` says it does, run `git -C <startCheckout> rev-parse --abbrev-ref HEAD` and `git -C <startCheckout> rev-parse HEAD` and compare them with the branch and `HEAD` you expect. The expected values start as `startBranch` / `startHead`; update them after every move you make yourself in `startCheckout` (branch creation, fast-forward, commit).

- **`HEAD` differs from `skillCommit`** (whoever moved it): read the skill and the rules from the recorded revision, not from the working tree: `git -C <startCheckout> show <skillCommit>:<skillDir>/SKILL.md`, `…:<skillDir>/references/<file>`, `…:.agents/<file>`. Never continue on a mix of two skill revisions.
- **Branch or `HEAD` differs from the expected values:** if the user reports changing history in the selected ticket checkout, reconcile it through `references/revision-drift.md` before continuing. Otherwise treat the checkout as concurrently used: tell the user and never write to `startCheckout`; before target selection, rule out `current-checkout` and recommend a `temporary-worktree` (`references/worktrees.md` §1); if the user asked to stay in this checkout, say that the two conflict and ask. If `worktreeKind` is already `current-checkout`, stop editing and ask how to proceed.

### 0.1 — Issue ID

If the request holds no valid-looking issue ID (nothing was supplied, or the host left the placeholder unsubstituted), stop and ask:

> Which YouTrack issue should I work on? Please provide the issue ID (e.g. `MPS-12345`).

### 0.2 — YouTrack MCP

Check for YouTrack MCP tools. If tools are filtered/deferred, restore the server first. If unavailable because the server is not connected, state that clearly and use only the sanctioned read-only REST fallback in `.agents/tools.md` to read the issue. State that you used the fallback; all YouTrack writes remain unavailable until MCP is connected. Do not stop solely because read access is unavailable through MCP.

### 0.3 — Fetch the issue

Call `get_issue` with `recentCommentsCount: 0` (the comments come from `get_issue_comments` below) and display the fields in `references/issue-fields.md`. When the issue reports linked VCS commits, fetch up to 50 using `recentCommitsCount`; if more than 50 exist, disclose the limit. Fetch the complete comment history with `get_issue_comments` in pages of up to 10, not just the default recent comments. Use the complete history for the Phase 1 prior-art search and retain it for Phase 3. If the issue does not exist, report the error and stop.

### 0.4 — Ask about independent review

Before investigation, make a preliminary triviality assessment from the issue and ask whether the user wants independent review of both the proposed solution and implementation. A clearly trivial case is narrowly localized, has an obvious cause and low-risk correction, and needs no meaningful design or edge-case analysis (for example, a typo or an unambiguous one-line mistake). For such a case, recommend no review. For every other case, recommend review. If uncertain, recommend review.

Ask a focused yes/no question, make the recommendation explicit, and say that the user can opt in even for a trivial case. A “yes” selects the review cycles in Phases 4 and 7; an explicit “no” skips them. The post-RCA triviality reassessment, if needed, is governed by `references/review-cycles.md`.

### 0.5 — Ask about tests

Ask two separate yes/no questions now, together with the review question, so that the user decides before any work is done. Record both answers; they hold for the whole workflow unless the user changes them.

1. **Reproduction tests (Phase 2).** “Should I first create a set of tests that reproduce the reported problem, before analysing it?” Attach a concrete **preliminary** proposal of where the tests would go: the module and the test model or source root, the kind of test (a JUnit class in a Java/Kotlin test module, an IDE-level test in `PlatformTestSuite` — a `ModuleInProjectTest` subclass, or an `EnvironmentAware` class when the test lives outside `testbench/tests` — or a `NodesTestCase` / `EditorTestCase` / `GeneratorTest` / `MigrationTestCase` in an MPS `@tests` model), the suite or run configuration that would execute it locally and in TeamCity, and whether an existing test class or root would be extended. Base the proposal on a short read-only look in the starting checkout for tests nearest to the subsystem named in the issue; this is not the RCA, so keep it to a handful of lookups, including which suite registers the neighbouring tests (`grep -n '<package or class>' testbench/tests/jetbrains/mps/testsuites/*.java`). Before naming a kind, check it against the harness limits in `references/reproduction-tests.md`: an `@tests` root cannot reach file editors or `DataManager`, so a bug in an action, file editor, or tool window needs the `PlatformTestSuite` route. Because Phase 1 may select a different target release or worktree, treat this location as preliminary and re-verify it against the resolved `worktreePath` at the start of Phase 2 (or Phase 4 if Phase 2 is declined). The user may name another location.
2. **Test cases for the fix (Phase 6).** “Should the implementation include test cases covering the code changes?” Explain that, even after a “yes”, you may leave tests out when the fix is trivial or when a test would be complicated to create, run, or integrate, and that you will report any such decision.

Recommend “yes” to both unless the issue is clearly trivial in the sense of 0.4 or evidently cannot be reproduced in a test (for example, it depends on a specific machine or external service); state the recommendation and its reason.

### 0.6 — IDEA MCP (MPS project)

Check for IDEA MCP diagnostics, search, build, and run tools against the starting checkout. Hosts may expose these directly or through a generic `execute_tool`; check both. If tools are filtered/deferred, restore the full server first. If the server is not connected and IDEA-aware investigation is required, ask the user to open the MPS project in IDEA with the MCP plugin running. Do not continue with a tool-dependent JVM investigation until access is available. If Phase 1 later selects a different `worktreePath`, re-probe IDEA MCP and re-bind `projectPath` to `<worktreePath>` (`references/worktrees.md`).

### 0.7 — MPS MCP (models, languages, generators)

Load `mps-mcp-workflow` if not already loaded. If the MPS MCP server is filtered, restore the full `mps_mcp_*` toolset before any MPS work. Match tools by the stable `mps_mcp_*` suffix; do not guess wrapper names. Probe with the read-only `mps_mcp_list_open_projects`, not `mps_mcp_initialize_project_for_agents`. Pass the returned `mpsProjectBaseDirectory` as `projectPath` in later MPS calls. Because two worktrees of this repository share identical `SModuleId`s and `MPSModuleRepository.registerModule()` reuses an already-loaded `SModule` in the same MPS instance, `projectPath` alone does **not** isolate two MPS worktrees: if Phase 1 selects a different `worktreePath` and the work there uses `mps_mcp_*` or a live MPS run, require closing the original checkout or using a separate MPS instance and verify loaded module descriptor paths under `<worktreePath>` (`references/worktrees.md` §3).

If the server is not connected or the probe fails, ask the user to start/enable the full MPS MCP server. If the issue may require model, language, or generator work, stop until it is available. If the fix is clearly in hand-written JVM code, record the limitation and continue only if remaining steps do not need model-aware access. Never read or edit serialized `.mps` / `.mpl` files as text. If `mps-mcp-workflow` or a needed companion skill is hidden by the host, request that it be made available; do not claim it was loaded or substitute a guessed workflow.

### 0.8 — Platform sources

Decide from the issue whether a good RCA may require IntelliJ platform behavior (for example, a platform API contract, lifecycle, threading, or compatibility detail not established by MPS code/tests, or a report that MPS should behave like a platform feature such as the project view). The bundled `lib/src/platform-sources.zip` is the first source and needs no question, only the alignment check in `references/platform-sources.md` once the target is known. Only when it cannot serve (missing, mismatched, or history or a platform-wide usage search is needed), check the usual sibling checkouts and probe candidates through IDEA MCP using the absolute platform `projectPath`. Follow `.agents/tools.md` and `references/platform-sources.md` for exact prompts, version checks, and safe checkout rules.

For a platform checkout:

- If no checkout can be found after the initial sibling check, ask for its exact location; do not guess other paths.
- If a checkout exists but IDEA MCP cannot access it, ask the user to open that exact project in IDEA with MCP enabled, then verify access.
- If the need becomes clear during RCA, pause and apply these checks then.
- Compare source revisions only after Phase 1 confirms the target base branch. Never treat a mismatched checkout as authoritative.
- Ask once whether to wait for matching sources or proceed with explicitly limited MPS-only analysis; do not repeat the platform availability question in Phase 3.

### 0.9 — TeamCity CLI

Run `~/.local/bin/teamcity auth status` to check availability and authentication. The binary may not be on `PATH`; use the absolute path or prepend `export PATH="$HOME/.local/bin:$PATH"` to each shell call. If missing or unauthenticated, warn the user now: implementation and local validation may proceed, but final CI confirmation will be unavailable unless access is restored. Load `teamcity-cli` whenever interacting with TeamCity.

## Phase 1 — Version Clarification and Target Checkout Resolution

Determine the target MPS release, base branch, TeamCity coordinates, prior art, target checkout (`worktreePath`), and platform revision used by that MPS source branch.

1. List release branches with `git branch -r --list 'origin/20[0-9][0-9].[0-9]'`. To identify the in-development version, run `teamcity project tree MPS --depth 1` and inspect the numeric `MPS_<ver>` release projects from highest to lowest using `teamcity project param list MPS_<ver>`. Use the highest versioned project whose `mps.git.branch=master`; do not confuse it with the separate non-versioned `MPS_Master` project. Do not infer master from a same-numbered release branch or trust `mps.version`. Read `git show origin/master:build.txt` and check that its build line starts with that TeamCity project's `mps.idea.platform.number`; if it does not, stop and report both values to the user. On TeamCity this parameter is the three-digit branch prefix (`263`); the property of the same name in the repository's `build/version.properties` is the full platform build (`263.8311`) and serves only platform-source alignment (`references/platform-sources.md`).
2. Ask the user to select a target using `references/version-prompt.md`. Use Affected/Fix versions and the current base as evidence. If several distinct Fix versions are listed, ask which to target first and explain that the others are separate backports. Recommend only when evidence clearly supports it; otherwise say there is no clear recommendation. Wait for an explicit answer. A target release named in the request is that answer when it is unambiguous; in the transitional state of step 3, ask only for the base.
3. Take the base branch and the branch prefix from the `MPS_<ver>` TeamCity project of the confirmed target (`mps.git.branch`, `mps.idea.platform.number`): TeamCity is authoritative for which version a branch holds. When TeamCity is unavailable, take the prefix from the first three digits of `git show origin/<base-branch>:build.txt` and say that it is unverified; use the `.agents/git.md` rule of thumb about which release `master` holds only if `build.txt` cannot be read. Without TeamCity the base branch is `origin/<version>` if it exists, else `origin/master`. Take the username and branch form from `.agents/git.md`, and follow `references/branch-naming.md` for the ticket-specific topic name. **Transitional state:** when `origin/<version>` exists but `MPS_<ver>` still maps that version to `master` (the release branch was cut and TeamCity not yet remapped), the `<prefix>/*` feature-branch spec matches a branch from either base, so the base is the user's choice. The step 2 prompt asks for it (`references/version-prompt.md`); use that answer and ask here only if it was left open.
4. Derive TeamCity coordinates from `.agents/tools.md`, then verify with `teamcity project param list MPS_<ver> | grep -E "mps.git.branch|mps.idea.platform.number"`. `<ver>` is compact digits only (`2026.1` → `20261`).
5. **Resolve prior art, select the target checkout, and pin `baseCommit` & `analysisCommit` (`references/worktrees.md`).** Run the read-only prior-art and worktree checks once (`git fetch origin <base-branch>`, `git rev-parse origin/<base-branch>`, `git branch -a --list '*<issue-id>*'`, `git worktree list`, `git log --all --oneline --decorate --grep='<issue-id>'`, plus comment-named branches and commit containment/ancestry against `origin/<base-branch>`): right after target confirmation, or earlier for each candidate base when that informs the step 2 question.
   - If prior art exists, recommend **only verify**, **continue on the existing branch**, **cherry-pick**, or **re-implement** with evidence and ask the user to choose.
   - A checkout or branch named by the user is used as given (`references/worktrees.md` §1, “User-selected checkout”). Otherwise select `worktreePath`, `worktreeKind` (`current-checkout`, `existing-worktree`, or `temporary-worktree`), target-release `baseCommit`, and pinned `analysisCommit` following `references/worktrees.md` §1: reuse an unmerged prior-art worktree only for *this* ticket (pinning `analysisCommit = HEAD` and `baseCommit = git merge-base <analysisCommit> origin/<base-branch>` so earlier ticket commits remain part of the reviewed diff and failure baseline), or reuse a clean sibling release worktree only when its `HEAD` matches `origin/<base-branch>` (`baseCommit = analysisCommit = origin/<base-branch>`; never treat an unrelated `<prefix>/*` feature branch or a stale `HEAD` as matching `<base-branch>` without aligning it first). Otherwise propose a dedicated `temporary-worktree`.
   - **Confirm the checkout once.** Ask one question that shows `worktreePath`, `worktreeKind`, and the proposed (or existing ticket) branch name from step 3, and that says what a “yes” permits (`references/worktrees.md` §1, “Confirm once”): creating the worktree, or fast-forwarding and switching an existing checkout, plus the branch and reproduction test files when Phase 2 was requested; never production code. When Phase 2 was declined and the worktree is new, put the choice “create it now, detached, for the analysis, or at implementation time” into the same question. When discovery is already done and the checkout proposal is the same for every target on offer (or is stated per target), ask the step 2 target question and this confirmation in one dialog; keep them apart when prior art needs a decision first. Phase 2 step 2 and the Phase 4 gate show these as confirmed and ask again only about what changed since.
   - Record `worktreePath`, `worktreeKind`, `baseRef`, `baseCommit`, `analysisCommit`, `reviewBase`, and `nonTicketCommits`. Whenever `worktreePath` already exists on disk and differs from the Phase 0 checkout (or when the user chose, in the question above, to materialize a detached `temporary-worktree` at `<analysisCommit>` now for Phase 3 RCA), run the dependency readiness check, re-bind IDEA MCP, and, when the next phase uses `mps_mcp_*` or a live MPS run, enforce MPS instance isolation + loaded module path verification (`references/worktrees.md` §2–§3). Defer creating the ticket branch (`git checkout -b` / `git worktree add -b`) until the first write gate (Phase 2 or Phase 5).
6. If platform analysis is needed, check the bundled zip against the target first (`references/platform-sources.md`, “Bundled sources first”). If a platform checkout is needed instead, compare the selected target branch's expected source revision with it using the same reference. Run its clean-worktree and remote-ref prechecks before any switch-consent question. Never treat a mismatched checkout as authoritative or switch without explicit approval.
7. Offer to set YouTrack `Fix versions` only after the target is confirmed and only if it differs from the current value. For a released-version backport, distinguish the bugfix fix-version (e.g. `2026.1.2`) from the git prefix (`261`). YouTrack writes require explicit approval and the `Co-Authored-By` trailer (`.agents/tools.md`).

## Phase 2 — Reproduction Tests

A separate step that comes before the analysis. Run it only when the user answered “yes” to the first question of Phase 0.5; otherwise record `reproduction tests: declined` and continue with Phase 3. Details, outcomes, and the report format are in `references/reproduction-tests.md`; local test runners and suite rules are in `references/local-tests.md`.

1. **Scope and location re-verification.** Re-verify the preliminary Phase 0.5 test location, test kind (harness limits in `references/reproduction-tests.md`), local runner, and TeamCity suite registration against the resolved `worktreePath`. Write test code and test fixtures only inside `<worktreePath>`, in the confirmed location. Do not change production code, and do not look for the root cause yet: the tests encode the symptom as reported (steps, stack trace, attached models or samples), not a hypothesis about the cause.
2. **Prepare the branch and worktree.** Using the `worktreePath`, `worktreeKind`, `baseCommit`, `analysisCommit`, and prior-art decision from Phase 1, state the branch name, target-release `baseCommit`, starting `analysisCommit`, target checkout (`worktreePath`), and verified test location, then create or verify the ticket branch at `<analysisCommit>` in `<worktreePath>` following Phase 5 (a user-selected work branch is only verified, Phase 5 item 1) while keeping `baseCommit` pinned to the target-release baseline. The Phase 1 confirmation of the checkout and branch together with the Phase 0.5 “yes” authorizes this step; do not ask again. Ask only if the re-verified test location or kind differs from the Phase 0.5 proposal, or the path or branch changed, and then put every change into one question. Complete the `references/worktrees.md` §2–§3 checks (gitignored dependencies, IDE-written files, IDEA `projectPath`, and, only when the tests need `mps_mcp_*` or a live MPS run, MPS instance isolation + loaded module `descriptorFile` verification under `<worktreePath>`) before editing models, compiling, or running tests. This authorization covers the branch/worktree and the reproduction test files only.
3. **Write the smallest set of tests that reproduces the report**, following the existing test structure of that module inside `<worktreePath>`. For an `@tests` model load `mps-tests`; to run a root from MPS use `mps-run-configurations`. If a new test module or a new module dependency is needed, apply `references/build-script-sync.md`. Do not change a suite's shared environment (plugins, libraries, VM options) for one test (`references/local-tests.md`, “Whole-suite runs”).
4. **Run the tests and record the baseline.** Execute the tests via the narrowest runner in `references/local-tests.md` (confirming JDK 25, no concurrent `JUnitStarter` JVM, `mps_mcp_read_ide_log` after live MPS runs, `ModuleInProjectTest` handling, and for Ant runs both `mps_home` provenance matching `<analysisCommit>` and fresh `TEST-*.xml` report inspection — since `haltonfailure="false"` exits `0` even when assertions fail). A reproduction test must fail, and for the reported reason. Keep the failure output: it is evidence for the RCA and the baseline that the fix must turn green. When the test runs only as part of a whole suite, also keep that run's list of failing test names; classify them using the release-baseline and warm-run requirements in `references/local-tests.md` §1 and §4.
5. **Report to the user** before starting the analysis: the tests created, where, how they were run, and the outcome — reproduced, not reproduced, or not feasible — as described in `references/reproduction-tests.md`. If the problem was not reproduced or a test is not feasible, say why and ask whether to refine the tests, continue the analysis without them, or stop.

Leave the failing tests in place inside `<worktreePath>`, uncommitted and not disabled or ignored; they become part of the regression tests in Phase 6. Never push a branch whose only content is failing tests.

## Phase 3 — Problem Analysis

Understand the failure using the issue, MPS sources at the pinned `analysisCommit` in `worktreePath`, relevant tests, and version-matched platform sources when required. Confirm `git -C <worktreePath> rev-parse HEAD` equals `analysisCommit` before inspecting files on disk, and run all Git commands (`git -C <worktreePath> ...`), file reads, and MCP calls (`projectPath="<worktreePath>"`, with MPS isolation verified per `references/worktrees.md` §3 before any `mps_mcp_*` call) against `<worktreePath>`. When continuing an existing ticket branch (`analysisCommit != baseCommit`), also inspect `git -C <worktreePath> log --oneline <baseCommit>..<analysisCommit>` and `git -C <worktreePath> diff <baseCommit>..<analysisCommit> --` so the analysis accounts for existing ticket commits against the release baseline. If a `temporary-worktree` was deferred until Phase 5 rather than materialized for RCA, inspect target sources strictly from `<analysisCommit>` (`git show <analysisCommit>:<path>`, `git grep ... <analysisCommit>`, plus `git diff <baseCommit>..<analysisCommit> --` when continuing a branch) and state that limitation clearly.

1. **Apply the Phase 1 prior-art decision.** Reuse the prior-art and worktree check completed in Phase 1 step 5 without repeating discovery; revisit it only if code inspection reveals an earlier commit or related fix missed by issue metadata.
2. **Trace MPS behavior.** Launch 2–3 parallel Explore agents scoped to `<worktreePath>` for reproduction path, similar handling (or the reference behavior the issue points to), and test coverage; use `references/explore-prompts.md` and adapt its prompts to the issue. Read the returned source files under `<worktreePath>` yourself. If Explore agents are unavailable, perform the investigations sequentially, time-box them, and state that the analysis was single-threaded.
3. **Use or plan the reproduction.** If Phase 2 produced reproduction tests, use their failure output as evidence and trace the cause from the failing path; adjust those tests only when the analysis shows that they assert the wrong thing, and say so. If Phase 2 was declined or did not reproduce the problem, identify an existing failing test or describe how the problem can be observed, and state plainly when it has not been reproduced. Apart from the Phase 2 tests, do not add or change tests or other project files during analysis.
4. **Inspect platform behavior only when needed and version-aligned.** Use the bundled zip first (`references/platform-sources.md`). If the platform is unavailable or mismatched, follow the single wait-or-proceed question in `references/platform-sources.md`; do not ask it again. A read-only remote-ref lookup may support only the narrow textual evidence described in that reference. Use a separate Explore agent for platform sources when accessible and matched, then read the files it identifies.
5. Present the structured RCA using `references/root-cause-template.md`, with evidence, pinned `baseCommit` and `analysisCommit`, code-path file/line references, affected versions, prior art, and any target-checkout or platform-source limitation.

## Phase 4 — Solution Design and Review

1. Propose 2–3 genuinely distinct approaches with trade-offs. If only one sensible solution exists, state that and do not invent alternatives.
2. Recommend one approach and give a precise implementation plan: source-of-truth files under `worktreePath`, tests, generation, and validation. For tests, follow the Phase 0.5 answers: name the Phase 2 reproduction tests that the fix must turn green, and, if the user asked for test cases covering the fix, verify their target module, local runner, and TeamCity suite registration (`references/local-tests.md`) against `worktreePath` — or say now that you expect to leave them out and why (Phase 6 conditions). Say whether the plan changes module dependencies or test modules, which triggers `references/build-script-sync.md`.
3. If the user selected review, conduct the solution-review cycle in `references/review-cycles.md` before asking for implementation authorization. Review the issue, RCA, platform evidence, alternatives, test plan, and risks. Follow that reference for iteration, reviewer availability, and the stopping condition; if review cannot be conducted safely, pause and ask the user how to proceed.
4. Present the settled plan and review-history summary together. Include any residual or declined suggestions. If review was declined or skipped as trivial, state that plainly. If material concerns remain when the cycle stops, present them and ask how to resolve them before requesting authorization.
5. Present the proposed branch name, base branch, target-release `baseCommit` and pinned `analysisCommit` (with `reviewBase` and any `nonTicketCommits`), target checkout / worktree (`worktreePath`, `worktreeKind`, and readiness/isolation state), fix version, and TeamCity feature-branch project once at this gate using `references/branch-naming.md`; if the branch was already created in Phase 2 or is a continued ticket branch, present it as existing. Mark the details confirmed in Phase 1 as settled and ask for confirmation only of those that are new or changed, together with one explicit command authorizing branch/worktree preparation and implementation (for example, “implement”). A reviewer cannot authorize implementation. Do not create a branch or edit code until the user gives that authorization.
6. YouTrack comments are a separate write: offer to post the RCA and plan, and wait for explicit approval. Include the required `Co-Authored-By` trailer.

## Phase 5 — Branch and Worktree Preparation

Prepare or verify the ticket branch inside the confirmed `worktreePath` starting from the pinned `analysisCommit`, while keeping `baseCommit` pinned to the target-release baseline (`references/worktrees.md`). Preserve all existing changes in every checkout; never clean, stash, or overwrite them.

1. **User-selected work branch.** If Phase 1 recorded one (`references/worktrees.md` §1), create nothing: verify the branch name, that `git -C <worktreePath> rev-parse HEAD` equals `<analysisCommit>` (with any Phase 2 reproduction tests still in the working tree), and that `<baseCommit>` equals `git -C <worktreePath> merge-base HEAD origin/<base-branch>`. Items 2–4 do not apply.
2. **Existing Phase 2 or prior-art ticket branch.** If the ticket branch is already checked out in `<worktreePath>`, verify `git -C <worktreePath> rev-parse --abbrev-ref HEAD`, confirm `git -C <worktreePath> rev-parse HEAD` equals `<analysisCommit>`, confirm any Phase 2 reproduction tests are still present, and verify `<baseCommit>` equals `git -C <worktreePath> merge-base HEAD origin/<base-branch>` (never overwrite `<baseCommit>` with `<analysisCommit>` when continuing a ticket branch).
3. **Existing checkout or worktree (`current-checkout`, `existing-worktree`, or detached `temporary-worktree` from Phase 1).** After the explicit implementation command from Phase 4 (or, for Phase 2, the Phase 1 checkout confirmation), inspect `git -C <worktreePath> status --short`. Files recorded as IDE-written (`references/worktrees.md` §2) are expected. If other unexpected local changes or active IDE state could be affected, pause and ask the user. Otherwise create the ticket branch from `<analysisCommit>` (or check out the continued ticket branch at `<analysisCommit>`) without checking out `<base-branch>` first:

   ```bash
   git -C <worktreePath> checkout -b <proposed-branch-name> <analysisCommit>
   ```

4. **New isolated bugfix worktree (`temporary-worktree` not yet on disk).** Create the worktree on the ticket branch from `<analysisCommit>` (or on the continued ticket branch at `<analysisCommit>`) at the user-approved `<worktreePath>`:

   ```bash
   git worktree add -b <proposed-branch-name> <worktreePath> <analysisCommit>
   ```

Do not check out `<base-branch>` first; a sibling worktree may already hold it. Keep `<baseCommit>` separate from `<analysisCommit>`: for a fresh branch `<baseCommit> = <analysisCommit>` (`origin/<base-branch>`), whereas for a continued ticket branch `<baseCommit> = git -C <worktreePath> merge-base <analysisCommit> origin/<base-branch>` so Phase 7 reviews all ticket commits and Phase 6 compares failures against the release baseline. **Revision-drift gate:** apply `references/revision-drift.md` whenever preparation differs from `<analysisCommit>` or history changes later, including a user-performed rebase onto a non-release branch or push outside the workflow.

Before starting Phase 6 edits, complete `references/worktrees.md` §2–§3 readiness and isolation checks on `<worktreePath>`: verify gitignored `/lib/` and platform plugin dependencies (offering user-approved `ant -f <worktreePath>/build/build.xml platform` or an IDEA build if missing), record the files the IDEs wrote on opening the worktree, verify IDEA MCP `projectPath="<worktreePath>"`, and for any MPS work ensure no other checkout of this repository is open in the same MPS instance and verify loaded module `descriptorFile` paths resolve under `<worktreePath>`.

## Phase 6 — Implementation and Local Validation Gate

Begin only after Phase 4 authorization and successful Phase 5 branch and worktree preparation. Operate strictly inside `worktreePath` (`git -C <worktreePath> ...`, `projectPath="<worktreePath>"` on every IDEA and MPS MCP call, and, for any MPS work, MPS single-checkout isolation and loaded module `descriptorFile` paths verified under `<worktreePath>`; see `references/worktrees.md` §3). Follow `AGENTS.md` and always-on `.agents/*.md` rules. Do not commit unless the user or repository rules explicitly require it and the commit is explicitly approved in Phase 7.

Decide the source of truth before editing:

| Fix belongs in | Edit with | Validate with |
|---|---|---|
| Hand-written Java/Kotlin | IDEA MCP (`projectPath="<worktreePath>"`) | IDEA `get_file_problems`, module build, then local test gate |
| MPS model, language aspect, or generator | `mps_mcp_*` (`projectPath="<worktreePath>"`); load the specific MPS skill before editing | Check every touched root with `mps_mcp_check_root_node_problems`, regenerate/build affected downstream code, check `mps_mcp_read_ide_log` (`minLevel="WARN"`), then local test gate |
| Generated `source_gen` output | Do not edit; fix its model or generator | Regenerate and validate generated output |

`source_gen` is checked in. When model/generator changes alter it, regenerate and commit generated output together with the source change, following `.agents/conventions.md`. Follow `.agents/quality-gates.md` and `references/local-tests.md` for JDK 25, test/build runners, single-JVM concurrency, and MPS validation; prefer the narrowest meaningful gate.

### Tests

Test work is part of implementation, not a follow-up. Follow `references/local-tests.md` for runner routing, fail-before-fix checks, and CI suite registration:

- **Reproduction tests from Phase 2** must pass after the fix, unchanged in what they assert. If one still fails, the fix is incomplete or the test was wrong; resolve that and report which.
- **Test cases covering the code changes** — only if the user answered “yes” to the second question of Phase 0.5. Cover what the change altered: each changed branch or rule, the boundary cases the fix introduces, and behavior next to the change that must stay as it was. Put them where the existing tests of that code live inside `<worktreePath>`, and verify they are registered in a suite or `build/tests/mps*.xml` script that TeamCity runs (`references/local-tests.md` §1–§2). Where practical, confirm that each new test fails without the production change.
- **You may decide not to add test cases** when (a) the fix is trivial — a change whose correctness is evident from the diff and which the existing or reproduction tests already exercise — or (b) the test would be complicated to create, run, or integrate: for example, it needs a new test module or harness, an environment that the suites do not provide, UI or timing that cannot be made deterministic, or a runtime out of proportion to the fix. Decide per change, not for the whole fix: cover the parts that are easy to cover.
- **Always tell the user about that decision.** State which changes have no test, which of the two reasons applies and the concrete obstacle, and what guards the behavior instead (reproduction tests, existing tests, manual check). Give this in the implementation report before Phase 7; do not leave it for the user to discover in the diff. The user may ask for the tests anyway.
- If the user declined test cases in Phase 0.5, add none, and note `test cases: declined by user` in the report.

### Module dependency changes

After any change that affects module dependencies — a dependency, used language or devkit, extended language, or runtime solution added to or removed from a module; a library jar on a module; a new, renamed, moved, or deleted module or `@tests` model, including a test module created for this fix — synchronize the build scripts of the `jetbrains.mps.ide.build` solution before running the local test gate. Follow `references/build-script-sync.md`:

1. Check the `jetbrains.mps.ide.build` model. An error such as `Error: dependencies should be extracted into build script: <module>` means that a module declaration no longer matches its descriptor. Apply **Reload Modules From Disk** on the reported build script; if that does not clear the error, update the build script by hand.
2. Regenerate the solution when its model changed, and include the regenerated `build/*.xml` files in the change.

Report the outcome with the other validation results: what was checked, what was applied, and which generated files changed.

### Local Validation Gate

Before entering Phase 7 review, complete the mandatory pre-review gate in `references/local-tests.md` §3–§5 inside `<worktreePath>`:

1. Verify file/model diagnostics (`get_file_problems`, `mps_mcp_check_root_node_problems`), generated `source_gen` and `build/*.xml` sync, and `mps_mcp_read_ide_log` (`minLevel="WARN"`) after live MPS runs.
2. Confirm Phase 2 reproduction tests turn green unchanged (when created).
3. Confirm Phase 6 fix test cases pass, fail without the fix where practical, and are registered in a TeamCity suite or `build/tests/mps*.xml` script.
4. Run the narrowest existing local suite(s) covering the modified subsystem (observing JDK 25, single-JVM `JUnitStarter`, >60s `waitForExit=false` monitoring, the Ant `mps_home` binary-provenance rule, and fresh `TEST-*.xml` report inspection rather than Ant exit status) and classify every failure against the target-release `<baseCommit>` with evidence (`caused by my change`, `caused by non-ticket commits`, `pre-existing on base`, or `environment / launch limitation`). Fix any regression introduced since `<baseCommit>` before proceeding; for one that comes from recorded `nonTicketCommits`, ask first (`references/local-tests.md` §4).
5. Record the tested tree or retain the full ticket diff from `reviewBase` and the contents of new files, including untracked tests. Identify any IDE-written exclusions. Present the structured `Local Validation Report` (`references/local-tests.md` §5) with the implementation summary.

## Phase 7 — Implementation Review and Commit Decision

After completing the Phase 6 local validation gate, run the selected implementation-review cycle in `references/review-cycles.md`, using its input list and implementation-review prompt. Supply the complete diff from `<reviewBase>` (the target-release `<baseCommit>` unless Phase 1 recorded `nonTicketCommits`, which you then list for the reviewer), untracked file contents, the named IDE-written exclusions, and the current `Local Validation Report`, including any history reconciliation under `references/revision-drift.md`. The reference owns the review checks, iteration, reviewer availability, and stopping conditions. After review-requested code or test edits, re-run affected local checks and refresh the recorded changes and report before the next round.

Present the review history, updated `Local Validation Report`, unresolved/declined findings, and residual validation risks to the user before requesting any commit or push approval. Do not proceed while material findings remain unresolved without the user's explicit direction. If review was declined or skipped as trivial, report that.

If a commit is needed, show the exact staged file set (`git -C <worktreePath> status --short`) and proposed commit message, leaving out the files recorded as IDE-written (`references/worktrees.md` §2) unless the user wants them included, then obtain explicit approval before committing in `<worktreePath>`. If the user does not approve or no commit is needed, do not commit. A commit approval is not push approval unless the answer names both (“commit and push”); you may ask for both in one question that names each action. A combined approval covers the push of exactly that commit, after the Phase 8 pre-push comparison; a push to a branch of another user always needs its own approval. Any non-trivial code changes made later in response to CI failures must re-pass the Phase 6 local validation gate and a focused fresh review before the next push.

## Phase 8 — TeamCity Validation

This phase is mandatory to claim success, and it starts only after the Phase 6/7 local validation gate is green (or every remaining local issue is classified with evidence as `pre-existing on base`, a documented `environment / launch limitation`, or a `caused by non-ticket commits` failure the user chose to carry, which rules out a green verdict until it is corrected). Read `references/teamcity-validation.md` before starting; it owns the detailed procedure, failure classification, and report template. Project IDs, branch translation, jobs, push safety, and TeamCity hazards are in `.agents/tools.md`; CLI syntax is in `teamcity-cli`.

Before pushing or accepting an existing publication, compare the Phase 6/7 changes with the pinned candidate as described in `references/revision-drift.md`, even when the remote tip equals local `HEAD`. Check staged, unstaged, and untracked ticket files against that record. If the candidate lacks any validated fix or test, return to the Phase 7 commit decision. Once the complete, reconciled candidate is published, locate its chain without another push request. For changes not yet published, obtain explicit approval before pushing (`git -C <worktreePath> push -u origin <branch>`), unless the Phase 7 answer already gave it for this commit. If no approved commit exists to publish, do not push; offer the personal pre-push build from `<worktreePath>` described in `references/teamcity-validation.md` §3 if it can validate the current change, otherwise explain why validation cannot start and close with `not validated — no approved commit` alongside the `Local Validation Report`. If publication is still needed but push is declined/deferred, do not push; offer the personal pre-push build and close with `not validated — push declined` alongside the `Local Validation Report`. Locate and watch the feature-branch chain to completion, classify every failure with evidence, and report using the reference template. Do not claim completion while CI is running, and do not disable/mute/skip/delete tests or force-push. Only a green composite, or remaining failures proven pre-existing on the base, is successful validation.

## Phase 9 — Completion

After TeamCity confirms the fix, prepare the completion-comment draft from `references/completion-comment.md` and show it to the user. Then ask explicitly:

> TeamCity validation is complete for `<branch>`: `<result and run link>`. Do you agree the issue is resolved, and may I post the completion comment above?

Only after explicit approval, post the prepared comment. Remind the user about PR/code review, issue state, and any required backports; each backport requires validation on its own feature-branch project.

Finally, if a temporary worktree was created for this issue (`worktreeKind = temporary-worktree`), follow `references/worktrees.md` §5: verify `git -C <worktreePath> status --short` is clean and commits are pushed (or user-acknowledged), remind the user to close `<worktreePath>` in IntelliJ IDEA and JetBrains MPS first if open, and ask for explicit approval before removing it with `git worktree remove <worktreePath>`. Never offer to delete `current-checkout` or a pre-existing release worktree (`existing-worktree`).

## Reference Index

- `references/issue-fields.md` — issue fields, comment and commit fetching.
- `references/platform-sources.md` — the bundled `lib/src/platform-sources.zip` and its version check; for a platform checkout: availability, version alignment, dirty-checkout options, and approved checkout procedure.
- `references/version-prompt.md` — target-release clarification prompt, including the release-branch-versus-`master` transitional state.
- `references/worktrees.md` — prior-art check, target worktree selection (including a checkout or branch the user selected), `baseCommit` / `analysisCommit` / `reviewBase` pinning, dependency bootstrap, IDE-written files, MPS instance/module-path isolation, and Phase 9 cleanup.
- `references/branch-naming.md` — ticket branch form, target worktree metadata, and Phase 4 gate table.
- `references/revision-drift.md` — reconciliation after history changes, patch equivalence, non-ticket commits, and validation of the published SHA.
- `references/reproduction-tests.md` — Phase 2 test kind and harness limits, placement, location re-verification, outcomes, and report.
- `references/explore-prompts.md` — worktree-scoped parallel analysis prompts.
- `references/build-script-sync.md` — checking, repairing, and regenerating `jetbrains.mps.ide.build` after module or test-module changes.
- `references/local-tests.md` — local test runner matrix, whole-suite runs (cost, by-name baseline, monitoring, shared environment), Ant `mps_home` provenance and fresh `TEST-*.xml` verdicts, fail-before-fix and CI suite registration checks, failure classification, and `Local Validation Report`.
- `references/root-cause-template.md` — structured RCA.
- `references/review-cycles.md` — design/code review iteration protocol and user summary.
- `references/teamcity-validation.md` — CI procedure, evidence, and report template.
- `references/completion-comment.md` — YouTrack closing-comment template and completion reminders.
- `scripts/wait-ij-suite.sh` — bounded waiter for an IDEA JUnit suite run (`execute_run_configuration` with `waitForExit=false`): exits on the last suite class's `testSuiteFinished`, on test-JVM exit, or on timeout; `--running` lists running test JVMs. Usage in `references/local-tests/1-local-test-routing-matrix.md`, “Whole-suite runs” item 3.
