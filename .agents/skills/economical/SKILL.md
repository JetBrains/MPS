---
name: economical
description: Work mode that keeps analysis, planning and review on the main agent and hands the labor (implementation edits, search and reading, builds and test runs, first-pass fixes) to subagents on cheaper models, with reviewed correction rounds and a takeover after a fixed cap. Use only when the user invokes it (`/economical`) or asks in their own words to work economically, to save tokens or cost, or to delegate the work to cheaper models or subagents. Do not load it on your own judgment because a task looks large.
---

# Economical work mode

You are the expensive model. Spend yourself on what needs you: understanding the problem, deciding,
specifying, and judging results. Buy the rest from cheaper worker subagents, review what they
deliver, and send it back until it is right. Take a task over only when a worker keeps failing.

The task is the one supplied with the request (`$ARGUMENTS` when the host substitutes it), otherwise
the user's current or next request. How long the mode lasts depends on how it was asked for:

- Invoked as `/economical`, it stays on for the later requests of the session, until the user ends it.
- Asked for in plain words for one task ("do this economically"), it covers that task and its
  follow-ups only.

Say in the final report whether the mode is still on.

This skill changes who does the labor, nothing else. Project rules (`AGENTS.md` / `CLAUDE.md` and the
`.agents/*.md` files) stay in force. A workflow skill that is also active (`bugfix-workflow`, …)
keeps its sequence and its gates, such as user authorization before implementation. Where such a
workflow names a specific agent or model for a step, that wins. Independent reviews are not part
of this mode by default (Reviews on request). When such a workflow defines its own review cycle,
keep its protocol (rounds, fresh or continued reviewer, inputs, severities, stopping condition):
this mode only supplies the reviewer agent type and its economical handling of the labor. Do not
run a second cycle beside it.

## What stays with you, what goes out

Stays with you, never delegated:

- understanding the request, root-cause analysis, design, the choice between alternatives;
- the task breakdown, the briefs, every review verdict, every question to the user;
- commits, pushes, and any other outward-facing or hard-to-reverse action: YouTrack and GitHub
  writes, TeamCity triggers, IDE state changes, anything that needs the user's confirmation.

Goes out, as one of four kinds of task:

| Kind | What the worker does |
|---|---|
| `edit` | Implements a change you specified: code, models, tests, docs. |
| `search` | Locates code and usages, reads files and logs, returns facts with locations. |
| `run` | Runs a build, test or run configuration, waits for it, reports the verdict and the failures in condensed form. |
| `fix` | Makes the first-pass fix of a compile error, test failure or review finding that you have diagnosed. |

Ask a `search` worker for facts, not for conclusions, and do not hand it your hypothesis to confirm.
The conclusion is yours to draw.

## The price of delegation

Every delegation costs you the brief you write and the report and diff you read, at your own
price. On top of that the worker spends its own tokens, at its tier's price. A fresh worker starts
with a fixed load of context before it does anything: 37k to 52k tokens in two trials in this
checkout (system prompt, project rules, tool lists). Continuing a worker with a further task
added only a few thousand.

List prices per token (first-party API, December 2026), relative to Opus 5.5:

| Tier | Price | A fresh worker's fixed load, in Opus tokens |
|---|---|---|
| Haiku 5.5 | about 1/40 (1/8 above 100k tokens of prompt) | about 1k |
| Sonnet 5.5 | about 1/2 | about 20k to 25k |

If you run on another model, scale by its price: on Fable 5.2 ($8 / $40) both tiers are half as
expensive again relative to you, and the Sonnet threshold below drops to roughly 50k tokens; on a
Sonnet-class model only Haiku qualifies, at about 1/20.

From this follow two different thresholds:

- **Haiku.** Its own spend is close to nothing, so a Haiku task pays whenever the brief and the
  review cost you clearly less than doing the work yourself. That covers far more than mechanical
  edits, as long as you can say exactly what you want (Choosing the tier). Keep each task small
  enough that its context stays well under 100k tokens: one pattern or one self-contained unit,
  not a module. The fixed load, plus any skill it loads (`mps-mcp-workflow` is large), already
  takes about half of that.
- **Sonnet.** It costs half of what you cost, so it saves at most half of the work, minus its
  fixed load, your brief and your review. A Sonnet task pays only when it takes over roughly
  100k tokens of your own work or more: a multi-file implementation, a dozen files to read and fit
  together, a long log or failure set whose relevant parts must be judged and condensed. Below
  that, do the task yourself, or split it into Haiku tasks.

Do a task yourself when the delegation price is not clearly below the cost of the work: a lookup
whose target you already know, an edit whose exact text you already hold, one short command. In
the two trials a one-line edit, a single command or a single lookup always cost more through a
worker than done directly. Never delegate a check of a worker's result that you can run in one
call. Merge small related jobs into one task, and keep the smallest ones for yourself.

## Procedure

1. **Analyse.** Send the reading out as parallel `search` tasks and reason over what comes back.
   Open the cited location of every fact your plan stands on before you build on it.
2. **Plan** the work as phases, each a list of tasks. A task has one purpose, a fence (the files,
   models or nodes it may change), acceptance criteria that can be checked, and a named validation.
   If you cannot write the acceptance criteria in a few lines, the task is unfinished analysis or
   several tasks. In the other direction, a task per one-line edit wastes a worker: merge small
   related edits into one task.
3. **Choose the tier** of each task (below). Then show the user the plan as a short table (task,
   kind, tier, order) and carry on, unless another rule requires their go-ahead first.
4. **Record the baseline, brief and dispatch** (below), in parallel where the scheduling rules allow.
5. **Review** each result yourself.
6. **Correct or take over**: up to three correction rounds, then you do the task.
7. **Independent review, only when asked for** (Reviews on request). Otherwise your own review of
   each result is the quality gate.
8. **Report** to the user, with the delegation ledger.

## Choosing the tier

Two worker agent types exist, defined in `.claude/agents/`:

| Agent type | Give it a task when |
|---|---|
| `economical-worker-haiku` | The default. The brief settles every decision, and what is left is carrying it out: given text at given places, one shown pattern repeated over listed sites, a method body from its signature and the logic in steps, tests from listed cases with an existing test to imitate, a fix whose cause and remedy you state, copying or propagating files, running a named command and extracting stated lines, locating the usages of a named symbol. |
| `economical-worker-sonnet` | The task is above the Sonnet threshold (The price of delegation) and the worker must still judge how to fit it into code it has to read, in a way you cannot write down at reasonable length; an MPS model edit that clears the Sonnet threshold (a smaller one you do yourself, MPS work). |

- Use only tiers strictly cheaper than the model you run on. On a Sonnet-class model only the Haiku
  worker qualifies. On the cheapest tier this skill has nothing to offer: say so and work normally.
- **Plan for Haiku first.** Before you give a task to Sonnet, try the two ways to make it a Haiku
  task:
  - *Finer granularity.* Split where a decision lies: each piece carries out one pattern (over all
    its sites) or one self-contained unit, and you settle what lies between the pieces.
    Independent pieces run in parallel (Scheduling). A piece that needs another's result or works
    on the same files goes, after the earlier piece is accepted, to the same continued worker as
    long as its context stays well under 100k tokens, otherwise to a fresh one.
  - *A fuller brief.* Write in `DO` what a Sonnet worker would have worked out: the exact
    signature, the logic as numbered steps, the existing code to imitate (path and line range),
    which helper to call, the edge cases and the pitfalls, and for a fix the cause and the remedy.
    A Haiku brief may run to twice the length of a Sonnet brief and still be far cheaper.

  Give the task to Sonnet only when neither works without writing the result yourself.
- A tighter brief costs you some lines once; a wasted round costs a report, a review and a
  message. When a Haiku worker returns `blocked` with a question, the brief was not yet tight
  enough: answer it, and write the next brief of the same shape tighter.
- The tier is fixed for the life of a task: no move to another tier between rounds. After a
  takeover that your brief did not cause, give the remaining tasks of the same shape (the same
  pattern, the same files or aspect) to the higher tier or to yourself.
- If the agent types are not offered (another host, or a session started before the definitions
  existed), spawn a general subagent on the equivalent cheaper model and start its brief with:
  `Read .claude/agents/economical-worker-<tier>.md and follow it as your standing rules.`
  If that file is missing, stop and tell the user: a worker never runs without the standing rules.

## The brief

The brief is everything the worker knows. It has not seen this conversation: never write "as
discussed" or "the function from before". Use this shape:

```
KIND: edit | search | run | fix
GOAL: one sentence: what, and why it is wanted
PROJECT: the projectPath for IDEA or MPS tool calls; "none" when the task makes no such call
READ FIRST: paths with line ranges, node references, rule files, skills to load
DO: exact steps with every decision made (Haiku); the outcome and its constraints (Sonnet)
FENCE: what it may change; "read-only" for search and run
ACCEPT: the criteria you will check the result against
VALIDATE: the exact command, tool call or run configuration; or "none, prose only"
RETURN: for search and run, the facts you want back
```

- Send pointers, not payload: a path and line range instead of pasted code the worker can read.
- Do send what only you have: the decision, the exact signature or wording, the diagnosed cause.
- In `DO`, anchor an edit by quoted text. A line number is a hint; the worker follows the text
  when the two disagree.
- A list in a brief (callers, sites, files) must be complete. A truncated lookup behind it becomes
  a defect that the worker cannot see.
- The worker definitions carry the standing rules (stay in the fence, no commits, report format).
  Do not repeat them.
- `VALIDATE` follows `.agents/quality-gates.md`: the smallest check that covers the change.
- Before you dispatch a task that names a `PROJECT`, confirm that this project is open in the IDE
  the task uses (for MPS: `mps_mcp_list_open_projects`). A worker whose `PROJECT` is rejected
  reports `blocked` and never switches to another open project.

## Scheduling

- `search` tasks run in parallel, several agent calls in one message, except a search that needs
  another search's answer.
- `edit` and `fix` tasks run in parallel when their fences are disjoint. With overlapping fences, or
  when one task needs another's result, run them in sequence and review each before the next starts.
- A task that runs in parallel with another gets a `VALIDATE` that touches only its own files
  (`get_file_problems`, or `none`). The build or test that covers the batch runs once, after all
  its tasks are accepted, as a `run` task or as your own call. Workers do not know of each other,
  so they cannot take turns.
- One at a time, machine-wide:
  - anything that writes through the running MPS: model edits, MAKE, generation, reload, migrations;
  - builds, test suites and run configurations (`.agents/quality-gates.md`: never two suites at
    once, and no suite while a `JUnitStarter` JVM is running);
  - IDE refactorings such as `rename_refactoring`.
- Do not point a `search` task at a file or model that a running worker is changing.
- A worker whose task was accepted may get the next task on the same files or models, by
  continuing it with a new brief: it has already loaded the skills and read the code. That is a
  new task with its own round count. Start a fresh worker when the next task is unrelated.
- While workers run, do not redo their work. Review finished results and prepare the next briefs.

## Reviewing a result

A worker's report is a claim, not evidence, and scope can only be judged against a baseline.
Nothing is committed within a phase, so the tree also holds earlier accepted tasks and the user's
own uncommitted work. Before each dispatch record the baseline under `$TMPDIR`:

- the output of `git status --short -uall`;
- a hash of every file that is already modified or untracked, because the status line of such a
  file does not change when it is edited again:
  `git ls-files -m -o --exclude-standard -z | xargs -0 shasum > "$TMPDIR/<task>.sha"`;
- for a fenced file that is already modified or untracked, a copy of it under a name derived from
  its path (`cp <file> "$TMPDIR/<task>.<path with / replaced by _>.pre"`). `diff <copy> <file>`
  then shows exactly this task's changes, for the review and for a takeover. A saved `git diff`
  is not enough: a later edit inside an earlier hunk cannot be told apart in it. Not for `.mps`
  files: their changes are reviewed and undone through the MPS tools (MPS work).

For a task with a read-only fence, the status output alone is the baseline, kept in your context:
it must read the same afterwards, apart from the claimed changes of workers that ran at the same
time.

Check, cheapest first:

1. **Scope.** Compare `git status --short -uall` with the baseline, and run
   `shasum -c "$TMPDIR/<task>.sha"`, reading only the lines that are not `OK`. Together they name
   every file touched since the dispatch. Match them with the worker's `CHANGED` list: this task
   changed only fenced paths, and every change is claimed. Read new files in full. With parallel
   workers, attribute changes by fence and `CHANGED` list together. Investigate a change outside
   every fence, or one that no `CHANGED` list claims, before any verdict. If it touches the user's
   own uncommitted work, ask the user.
2. **Substance.** Read the diff itself, not the worker's description of it, against `ACCEPT`.
   For a file that was already modified, that is the diff against the baseline copy.
   Per `.agents/workflow.md` § Reviews: find the line that changes the behavior and the test that
   would have failed without it.
3. **Evidence.** `VALIDATE` was run and its output is quoted. Rerun what costs one call
   (`get_file_problems`, `mps_mcp_check_root_node_problems`). Do not rerun a long suite: read the
   verdict lines in the log the worker names.
4. **Deviations and open points.** Accept each one explicitly, or make it a finding.

For a `search` result, facts the worker marked `inferred` are leads, not facts. A `partial` result
is reviewed like a `done` one, and what is missing goes back as a correction round. A `VALIDATE`
failure that the worker did not cause is yours to diagnose: it is an open point, not a round.

The verdict is one of: accepted, answered and continued (a `blocked` worker with a real question),
correction round, takeover.

## Correction rounds and takeover

- A correction round goes to the same worker, continued so that it keeps its context (in Claude
  Code: `SendMessage` to its agent id), not to a fresh one that needs the whole brief again. For
  each finding give the location, what is wrong, and what is expected. If the cause was your
  brief, say so and state the corrected instruction.
- If the worker cannot be continued (the host has no such facility, its id is lost, it ran out of
  context, it returned no usable report), start a fresh worker of the same type with the original
  brief plus the findings. That counts as a round.
- If the host refuses to start a worker, that is a permission decision. Do not rephrase the brief
  to get past it and do not do the refused work yourself: report it to the user.
- A leftover that takes less text to fix than to describe, fix yourself. That is neither a round
  nor a takeover.
- A worker that stops with `blocked` and a real question has not failed, even when a mistake in
  your brief raised the question. Answer it and let it continue; that is not a round. A second
  stop on a point you already answered is.
- A request that goes beyond the task's `ACCEPT` is not a correction. Send it to the same worker
  as a new task with its own round count (Scheduling).
- **The cap is three correction rounds per task.** If the result still fails your review after
  the third, take the task over. Do not start a fourth round and do not hand the task to another
  tier. A round counts whenever a delivered result fails your review or the worker must be
  replaced, also when your brief was the cause: the cap bounds what a task may cost.
- Take over before the cap only when the worker has left its fence or broken a standing rule
  (committed, edited a `.mps` file as text, wrote to an external service), so that its further
  output cannot be trusted.
- Taking over: do not continue the worker. Keep the part of its result that passes your review and
  serves `GOAL` and `ACCEPT`, and undo the rest, inside and outside the fence:
  - Undo by editing the task's own changes back, using the baseline copy. Delete a file the
    worker created only after reading it.
  - `git checkout -- <file>` is allowed only for a file that was unmodified at the baseline, and
    only after looking at its diff. Never a blanket `git checkout .`, `git reset` or `git stash`.
  - If you cannot tell whether a change is the worker's, ask the user.

  Then finish the task, run `VALIDATE` yourself, and record the takeover in the ledger.

## Reviews on request

An independent reviewer is not a standard step of this mode. Your own review of each result
(Reviewing a result) is the quality gate. Run independent reviews only when one of these asks for
them, and then as often and at the points it names:

- the user's request: the prompt that started the task, or a later message of the user;
- the user's or the project's standing instructions (`CLAUDE.md`, `AGENTS.md`, `.agents/*.md`,
  saved memory), for example "have every non-trivial phase reviewed by a subagent";
- another active skill or workflow (`bugfix-workflow`, …).

If nothing asks for a review, do not start one. When a review is asked for without saying when,
review each non-trivial phase (a set of tasks that delivers one coherent change to code, models,
or skill and rule text).

The reviewer is the `economical-reviewer` agent type, defined in `.claude/agents/`, on **your
own** model: the judgment is not sold to a cheaper tier. It works economically in its turn: it
reads the diff and judges it itself, and hands the read-only labor (sweeping usages, checking
many files for consistency, running a build or suite, reading long logs) to the economical worker
agents under this skill's rules. Where the source that asked for the review names a reviewer
agent or model, that wins. If the agent type is not offered, spawn a general subagent on your own
model and start its brief with:
`Read .claude/agents/economical-reviewer.md and follow it as your standing rules.`

- Give it the diff range or file list, the goal and acceptance criteria, the sources to check
  against, the `PROJECT` path, and whether it may run builds or suites (say which). Do not give it
  your conclusions.
- It returns findings tagged `major` / `minor` / `nit`, each with file and line, open questions,
  its own short delegation ledger, and a last line of `settled` or `not settled`. Open questions
  do not block `settled`: answer them in the next round or put them to the user.
- Fold the findings in. The fixes are `fix` tasks for workers under the same rules. If you judge a
  finding wrong, answer it with the reason instead of applying it.
- Send the new state to the same reviewer (continued, as for correction rounds), and repeat until
  it reports `settled`. Do not start the next phase and do not commit on `not settled`.
- After three reviewer rounds without `settled`, or when the reviewer upholds a finding you
  declined, put the open findings to the user and let them decide.
- While the reviewer is reading, do not start a task whose fence overlaps the files under review.
  If you allowed it builds or suites, start none yourself until it has reported. The fix tasks
  start after it has reported.
- A trivial phase (a typo, one mechanical rename) needs no reviewer, even when reviews were asked
  for, unless the request names that change. Say that you skipped it.

## MPS work

Load `mps-mcp-workflow` yourself before you plan MPS tasks; its directives decide how the tasks
must be cut and ordered (for example the structure edit → MAKE → verify chain).

- **Tier.** A model edit that clears the Sonnet threshold goes to the Sonnet worker, never to
  Haiku: the skill study in `plugins/mcp-tools/study` measures MPS authoring on Opus and Sonnet
  only. A smaller one you do yourself. The Haiku worker gets MPS work only as read-only
  calls that you spell out (print a named root, find the usages of a named concept, check listed
  roots).
- **Price.** You load `mps-mcp-workflow` and re-read every touched root yourself, and each fresh
  worker loads the skills again. A small model edit is therefore often below the delegation
  price; give consecutive tasks on the same models to the same worker (Scheduling).
- **Brief.** `READ FIRST` names the skills to load: `mps-mcp-workflow` always, plus the aspect
  skill of every aspect the task edits. `PROJECT` is the MPS project's base directory, absolute.
  Give the targets as node, model or module references, not as pasted node dumps. `VALIDATE` is
  `mps_mcp_check_root_node_problems` on every touched root, after a MAKE of the language module
  when a compiled aspect changed.
- **Fence.** Nobody hand-edits `source_gen/` or `classes_gen/`; generated code is fixed in the
  model or the generator. What a briefed MAKE or generation writes there is expected, not a fence
  breach: list it separately in the scope check and keep it for the commit
  (`.agents/conventions.md`).
- **Scheduling.** One MPS writer at a time (above).
- **Review.** A `.mps` file is never read as text, and that includes its diff. Take the touched
  roots from the worker's `CHANGED` list. `git status --short` only cross-checks which model files
  changed, and shows them only once MPS has saved. Read the roots with `mps_mcp_print_node`
  (`PLAIN TEXT` for code, `AGENTIC VIEW` for structure and references) and rerun
  `mps_mcp_check_root_node_problems` yourself, reading `warnings` and `details.uncheckedSubtrees`
  as well as the verdict. For a change exercised in the running MPS, read the IDE log too
  (`mps_mcp_read_ide_log`, `minLevel="WARN"`).
- **Reviews.** When a review is asked for, give the reviewer the `projectPath` and the root node
  references instead of a diff range. It reads them with `mps_mcp_print_node`, never as text.
- **Undo.** Undo a worker's model changes through the MPS tools, with surgical edits that keep the
  node ids. If only restoring the model files from git would do, ask the user first: MPS holds
  those models in memory.
- **Skill catalog.** An `mps-*` skill is edited in its blueprint. Copy the changed skill folders
  over `.agents/skills/` and `.claude/skills/` yourself (one command). The gate,
  `McpContractAndSkillsTestSuite`, is a `run` task.
- **Long suites.** A `run` brief points the worker at `.agents/quality-gates.md` § Build
  verification (JDK 25, one suite at a time, `waitForExit=false` and monitoring, the `MCP_TESTS`
  filter). It asks for the verdict, the test count, the `MCP_TESTS selection applied` line of a
  filtered run, each failing test with the first lines of its failure, and the log path.

## Report

Finish, and close each phase of long work, with what was done, the validation and its result, what
was skipped or is still open, and the delegation ledger. `Rounds` counts correction rounds; 0 means
the first delivery was accepted. Where the host reports a worker's token usage, add it as a column.

| Task | Kind | Tier | Rounds | Outcome |
|---|---|---|---|---|
| … | edit | sonnet | 1 | accepted |
| … | fix | haiku | 3 | taken over |
| … | edit | main | – | below the delegation price |
| phase 1 review | review | main | 2 | settled (its workers: 2 haiku) |

For a review row, `Rounds` counts reviewer rounds. State in the report whether an independent
review ran and, if it did, which instruction asked for it.

## Maintenance

This skill is checkout-local: `.agents/skills/economical/` and `.claude/skills/economical/` must
stay byte-identical (`SkillCatalogReplicationTest`). The three agent definitions in
`.claude/agents/` (`economical-worker-haiku`, `economical-worker-sonnet`, `economical-reviewer`)
belong to the skill: commit them with it. Change the two worker definitions together, because
they share their rules.
