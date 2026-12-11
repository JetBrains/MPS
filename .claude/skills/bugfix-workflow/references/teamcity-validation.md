# TeamCity Validation — Definitive Confirmation of Success

Local builds and locally run test suites are **necessary but not sufficient**. A bugfix is only
confirmed once the TeamCity build chain for the pushed branch is green, or every remaining failure
has been positively identified as pre-existing on the base branch.

- CLI mechanics: `teamcity-cli` skill
- Project IDs, prefix, branch-name translation, which job to start, what the composite aggregates:
  `.agents/tools.md`

---

## 1. Validation workflow

Before requesting push approval or starting a TeamCity personal build, confirm that the Phase 6/7 local validation gate (`references/local-tests.md`) has passed in `<worktreePath>` — zero `caused by my change` failures, the user's decision on any `caused by non-ticket commits` failure, verified CI suite registration for new tests, and an up-to-date `Local Validation Report`. Do not spend a 45–60 minute TeamCity chain on a change that has not cleared local checks.

Run the feature-branch chain checks once the validated candidate is published. If a push from `<worktreePath>` is needed, publish the approved commit (`git -C <worktreePath> push -u origin <branch>`). Pushing is an outward-facing action — get the user's go-ahead first (`.agents/git.md`), unless the Phase 7 answer already named the push of this commit.

If publication is still needed and that go-ahead is refused or deferred (or no approved commit exists to publish), do not push anyway and do not drop the gate silently: use §3 for partial signal when applicable, include the `Local Validation Report` summary, and close out with an explicit `CI: not validated — <reason>` verdict (`references/completion-comment.md`).

If the user pushed the branch themselves, reconcile history through `references/revision-drift.md` and check the published tree against the recorded Phase 6/7 changes, even if the remote SHA equals local `HEAD`. Observe its chain once the complete validated fix is present. Record the remote SHA and verify the selected chain's MPS revision, including relevant child builds, before using its result. Repeat this check at sign-off if the branch moved while CI was running.

### Step 1 — confirm authentication and locate the run

```bash
teamcity auth status
teamcity run list --project MPS_<ver>_FeatureBranches --branch "$TC_BRANCH" --limit 20
```

`$TC_BRANCH` is the git name with the numeric prefix stripped (`.agents/tools.md`). If nothing
appears after a few minutes: the VCS root polls every 120 s, so allow ~5 minutes. If still
nothing, verify the branch matches the prefix spec, then start the composite by hand as in
`.agents/tools.md` (`--no-push`).

Check that the run builds the published commit before watching it:
`teamcity run changes <compositeRunId> --no-files` lists the commits the run picked up, newest
first, and the first must be `candidateSHA`. The composite itself has no revision (and
`lastChanges` in `teamcity run view --json` can belong to another VCS root); for the full SHA, or
when the list is empty, read it from the `Binaries` child found with `teamcity run tree`:
`teamcity api "/app/rest/builds/id:<binariesRunId>?fields=revisions(revision(version,vcs-root-instance(name)))"`.

### Step 2 — watch until finished

```bash
teamcity run watch <compositeRunId> --quiet --timeout 90m
```

A chain takes 45–60 minutes. Prefer a background watch over blocking the session if the host
allows it. The timeout bounds the wait: if it expires while the build is still running, start
another bounded watch. Read the outcome from Step 3, not from the watch's exit status. Do not
report the task complete while a build is still running, and never predict a running build's
outcome.

### Step 3 — read the result

```bash
teamcity run view <compositeRunId>           # chain summary, test counts
teamcity run tree <compositeRunId>           # which children failed
```

`teamcity run list` truncates the JOB column, so the list alone will not tell you *which* job failed
— identify jobs from `run tree` / `run view`, not from `run list`.

For each failed child (the composite's own log is empty):

```bash
teamcity run tests <childRunId> --failed
teamcity run log  <childRunId> --failed --raw > /tmp/tc-<childRunId>.log
```

Remember the chain fails bottom-up: the **deepest** failed dependency is the root cause. A failed
`Extensions` will drag `Test Mbeddr Build` and the composite down with it.

### Step 4 — classify every failure

Classify each failure with evidence; unresolved cases remain `not validated`:

1. **Caused by the branch delta** (the local gate's `caused by my change`) → fix it, push,
   and re-validate. This includes non-ticket commits, whether recorded as `nonTicketCommits`
   in Phase 1 or introduced by a history change; report any correction outside the
   authorized scope before implementing it. If the user chooses to carry such a failure
   instead, the verdict is `not validated — <failure> caused by non-ticket commits <SHAs>`.
2. **Pre-existing on the base branch** → prove it (§2), then report it as out of scope.
3. **Infrastructure / flaky** → prove it (§2), then report it. Do not paper over it.

Never assume a bucket. Never dismiss a failure as "unrelated" without the evidence from §2.

### Step 5 — iterate

After pushing a fix, a new chain is triggered. Re-run steps 1–4 against the **new** run ID.
Cap at 3 fix attempts; if the same failure survives three distinct fixes, stop and report to the
user with the diagnosis rather than continuing to churn.

---

## 2. Proving a failure is pre-existing

The baseline is the pinned target-release `<baseCommit>`, not the TeamCity project's default
branch or a similar build number. During a release transition, `MPS_<ver>` can still have
`mps.git.branch=master` while the fix targets `origin/<version>`. Record both branch names.

**Accepted proof:**

- Reproduce the same test failure (message / stack trace, not just test name) locally on
  `<baseCommit>` with comparable dependencies and harness; follow `references/local-tests.md`
  §1 and §4 for runner provenance and warm-suite baseline requirements.
- Or find the same failure in the equivalent CI job at `<baseCommit>`, without ticket changes, with comparable build
  parameters, dependency revisions, and artifacts.
- A CI build at a descendant of `<baseCommit>` without the ticket changes can count only after verifying ancestry and
  showing that the intervening changes cannot explain the failure: inspect changes to the failing
  code path, tests, harness, dependencies, and build configuration. Ancestry alone is insufficient:
  the failure may have been introduced after the release diverged. If this cannot be established,
  reproduce on `<baseCommit>` or leave the classification unproven.

Record the baseline run/commit, the failing signature, and why its environment and code are
comparable. Evidence only from a different branch or revision without these checks is supporting
context, not proof. A failure introduced by a non-ticket commit above `<baseCommit>` is part of
the branch delta (`references/revision-drift.md`).

**a) Inspect the equivalent Distribution job, checking its actual revision.** Feature-branch
jobs have `Distribution` twins with the same suffix:

```bash
teamcity run list --job MPS_<ver>_Distribution_TestsFromIdeaProject --limit 10
teamcity run view <baselineRunId>
teamcity run tests <baselineRunId> --failed
```

Read the job's actual MPS VCS revision and dependency provenance, not just the current project
parameter: historical runs may predate a branch remapping. Apply the accepted-proof criteria
above even when the displayed branch matches `<base-branch>`.

The following checks help find evidence; they do not independently establish the release baseline.

**b) Ask TeamCity what is currently failing project-wide.**

```bash
teamcity api "/app/rest/testOccurrences?locator=affectedProject:(id:MPS_<ver>),currentlyFailing:true,count:50&fields=count,testOccurrence(name,build(id,buildTypeId,branchName))"
```

Check `build.branchName`, then inspect that run's actual revision and failure signature against
the accepted-proof criteria above. A currently failing entry alone does not date the failure.

**c) Check mutes and investigations** for diagnostic history, not proof that the failure exists
on `<baseCommit>`:

```bash
teamcity api "/app/rest/mutes?locator=affectedProject:(id:MPS_<ver>),count:50&fields=count,mute(id,assignment(text),target(tests(test(name))))"
teamcity api "/app/rest/investigations?locator=affectedProject:(id:MPS_<ver>),count:20&fields=count,investigation(id,state,assignee(username),target(tests(test(name))))"
```

**d) Compare against another feature branch.** The same numeric prefix does not prove a shared
base, and another branch can introduce its own regressions. Use it only under the accepted-proof
criteria above:

```bash
teamcity run list --project MPS_<ver>_FeatureBranches --limit 30
```

**e) Check whether the failing job builds an external repository.** `Extensions` and
`Test Mbeddr Build` check out `mps-extensions` / `mbeddr` at branches pinned by project
parameters (`mps.extensions.git.branch`, `mbeddr.git.branch`). Inspect their actual revisions
and consumed MPS artifacts: a downstream failure can still be caused by this fix:

```bash
teamcity project param list MPS_<ver>_FeatureBranches | grep git.branch
```

A pinned branch may itself be somebody's work-in-progress (other pins such as
`iets3.git.branch` can look the same even when there is no matching job in this project).
Report the pin and signature, but do not infer that the failure is pre-existing merely because
the failing code lives in an external repository.

**f) Suspect flakiness only with evidence.** For diagnosis, re-run the single failing job first:

```bash
teamcity run start MPS_<ver>_FeatureBranches_<Job> --branch "$TC_BRANCH" --no-push
```

Passing on a re-run of identical sources and dependencies is evidence of flakiness; a single
green re-run of a test that fails deterministically elsewhere is not. Record both runs. A green
child re-run alone does not satisfy the full-chain gate: unless every remaining composite failure
has accepted pre-existing proof, obtain a green composite at the validated SHA or report
`not validated — infrastructure / flaky failure remains`.

---

## 3. Pre-push validation (and the fallback when the push is declined)

After the local validation gate (`references/local-tests.md`) passes, you can get CI signal without publishing a branch by running a personal build from `<worktreePath>` with uncommitted or local changes:

```bash
cd <worktreePath> && teamcity run start MPS_<ver>_FeatureBranches_TestBinaries --local-changes --personal --no-push
```

Useful for a quick check of one test job (for example when a suite could not be run locally). It does not replace the full chain on the pushed branch; when closing without a pushed-branch chain, present both the `Local Validation Report` and any personal-build result alongside `CI: not validated — <reason>`.

---

## 4. Hazards

Most TeamCity hazards (auto-push, `--no-push`, empty composite logs, do not touch `Distribution`)
are in `.agents/tools.md`. Additional rules for this phase:

- **Never disable, mute, skip, or delete a failing test** to make a build green, and never
  force-push (stricter than `.agents/git.md`).
- **`--local-changes` ignores Kotlin DSL / `.teamcity/` changes.**
- **Report faithfully.** If any failure remains, say so with the run URL, the job, the test
  names, and the bucket you assigned it to. "All tests pass in TeamCity" may only be stated
  when the composite run is green. When all remaining failures have accepted proof, say
  "validated except for proven pre-existing failures" and attach the evidence; otherwise report
  `not validated — <reason>`. Do not describe a failed composite as green.

---

## 5. Report template

Present this to the user at the end of the validation phase:

```
**TeamCity validation** — branch `<prefix>/<user>/<desc>` → TC branch `<user>/<desc>`
Project: MPS_<ver>_FeatureBranches
Validated MPS SHA: <published SHA>
Release baseline: <base-branch> @ <baseCommit>; Distribution default: <mps.git.branch>
History reconciliation: <none | non-ticket SHAs, purpose, CI impact, patch equivalence, checks repeated/retained>
Chain: <compositeRunId> — <SUCCESS | FAILURE> (<web URL>)

| Job | Status | Notes |
|---|---|---|
| Binaries | ✓ | |
| Test Binaries | ✓ | |
| Tests from IDEA Project | ✗ | 1 failed: <test> — pre-existing: <baseline SHA / run ID and comparison evidence> |
| Extensions | ✗ | same failure proven on <baseCommit> with <dependency revisions> |

**Verdict**: <green / validated except for proven pre-existing failures / not validated — reason>
**Evidence for pre-existing failures**: <baseline run IDs and SHAs or local base-run logs; matching signatures, ancestry/intervening-delta checks where needed, dependency/environment comparison>
```
