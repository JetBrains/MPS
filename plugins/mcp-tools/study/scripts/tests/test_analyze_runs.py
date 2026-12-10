from __future__ import annotations

import csv
import importlib.util
import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


ANALYZER = Path(__file__).resolve().parents[1] / "analyze_runs.py"
_SPEC = importlib.util.spec_from_file_location("analyze_runs", ANALYZER)
assert _SPEC is not None and _SPEC.loader is not None
analyzer = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(analyzer)

SKILLS = "/project/.claude/skills"
# Round 13's transcripts (directory `runs-r14`, see docs/d50-skill-navigation-plan.md), outside the
# repository; the test that checks D50's hand-measured numbers skips when they are absent.
ROUND13_RUNS = Path(os.environ.get("MCP_STUDY_ROUND13_RUNS",
                                   Path.home() / "MPSProjects" / "mcp-study" / "runs-r14"))
# Rounds 16-18 (directories runs-r17..runs-r19), the A2 evidence; those tests skip when absent.
STUDY_RUNS = Path(os.environ.get("MCP_STUDY_RUNS_ROOT", Path.home() / "MPSProjects" / "mcp-study"))


def stamped(event: dict, timestamp: str | None) -> dict:
    """`event` with an ISO `timestamp`, as stream-json gives `assistant` and `user` events."""
    if timestamp is not None:
        event["timestamp"] = timestamp
    return event


def assistant(tool_id: str, name: str, *, child: bool = False, timestamp: str | None = None) -> dict:
    event = {
        "type": "assistant",
        "message": {"content": [{"type": "tool_use", "id": tool_id, "name": name, "input": {}}]},
    }
    if child:
        event["parent_tool_use_id"] = "parent-agent"
    return stamped(event, timestamp)


def result(tool_id: str, text: str, *, error: bool = False, timestamp: str | None = None) -> dict:
    return stamped({
        "type": "user",
        "message": {"content": [{"type": "tool_result", "tool_use_id": tool_id,
                                   "content": text, "is_error": error}]},
    }, timestamp)


def tool(tool_id: str, name: str, inp: dict, *, msg: str | None = None, usage: dict | None = None,
         session: str | None = None, timestamp: str | None = None) -> dict:
    """One tool_use block as stream-json emits it: one event per block, `msg` shared by a batch.
    `session` is the subagent's parent tool_use id (None: the main session)."""
    message = {"id": msg or f"msg-{tool_id}", "content": [{"type": "tool_use", "id": tool_id, "name": name,
                                                           "input": inp}]}
    if usage is not None:
        message["usage"] = usage
    event = {"type": "assistant", "message": message}
    if session is not None:
        event["parent_tool_use_id"] = session
    return stamped(event, timestamp)


def api_retry(delay_ms: int, status: int = 502) -> dict:
    """A `system/api_retry` event: no timestamp, no session (F1)."""
    return {"type": "system", "subtype": "api_retry", "attempt": 1, "max_retries": 10,
            "retry_delay_ms": delay_ms, "error_status": status, "error": "server_error",
            "session_id": "s", "uuid": f"retry-{delay_ms}"}


def tool_reference_result(tool_id: str, names: list[str]) -> dict:
    """A `ToolSearch` result: list content of `tool_reference` blocks, no text (F1)."""
    return {"type": "user", "message": {"content": [{"type": "tool_result", "tool_use_id": tool_id, "content": [
        {"type": "tool_reference", "tool_name": name} for name in names]}]}}


def user_text(text: str, *, synthetic: bool = True, session: str | None = None) -> dict:
    """A user event whose content is a text block, as the `Skill` tool injects a skill body (F1)."""
    event = {"type": "user", "message": {"role": "user", "content": [{"type": "text", "text": text}]}}
    if synthetic:
        event["isSynthetic"] = True
    event["parent_tool_use_id"] = session
    return event


def call(tool_id: str, name: str, inp: dict, text: str = "x" * 10, **kwargs) -> list[dict]:
    return [tool(tool_id, name, inp, **kwargs), result(tool_id, text)]


def bash(tool_id: str, command: str, text: str = "x" * 10, **kwargs) -> list[dict]:
    return call(tool_id, "Bash", {"command": command}, text, **kwargs)


def read(tool_id: str, path: str, text: str = "x" * 10, **kwargs) -> list[dict]:
    return call(tool_id, "Read", {"file_path": path}, text, **kwargs)


def batched(*batches: str) -> list[dict]:
    """One parallel batch per argument, one call per letter, the letter being the tool name:
    `batched("AAA", "ab")`. An upper-case letter is a failing call of the lower-case tool. Each call
    has 2 input chars ({}) and a 10-byte result."""
    events, n = [], 0
    for index, names in enumerate(batches):
        for letter in names:
            n += 1
            events += [tool(f"t{n}", letter.lower(), {}, msg=f"m{index}"),
                       result(f"t{n}", "x" * 10, error=letter.isupper())]
    return events


def compaction(pre_tokens: int, duration_ms: int) -> dict:
    return {"type": "system", "subtype": "compact_boundary",
            "compact_metadata": {"trigger": "auto", "pre_tokens": pre_tokens, "duration_ms": duration_ms}}


INIT = {"type": "system", "subtype": "init", "cwd": "/project"}


class AnalyzeRunsTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.runs = Path(self.temp_dir.name) / "runs"
        self.runs.mkdir()
        self.out = Path(self.temp_dir.name) / "out"

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def write_run(self, run_id: str, events: list[dict], server: list[dict] | None,
                  meta: dict | None = None) -> None:
        (self.runs / f"{run_id}-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in events))
        (self.runs / f"{run_id}.meta.json").write_text(json.dumps({"project": "/project", **(meta or {})}))
        if server is not None:
            (self.runs / f"{run_id}-server.jsonl").write_text(
                "".join(json.dumps(e) + "\n" for e in server)
            )

    def run_analyzer(self) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            [sys.executable, str(ANALYZER), str(self.runs), "--out", str(self.out)],
            text=True, capture_output=True, check=False,
        )

    def metrics(self) -> dict[str, str]:
        with (self.out / "metrics.csv").open(newline="") as stream:
            return next(csv.DictReader(stream))

    def test_rejections_surplus_delegation_and_persisted_warning(self) -> None:
        missing_project = "Unable to determine the target project for the current MCP tool call."
        missing_argument = "MCP tool call has been failed: No argument is passed for required parameter '…'"
        dispatched = '{"ok":false,"code":"INVALID_JSON","error":"bad"}'
        unknown = "MCP tool call has been failed: a different platform failure"
        events = [
            assistant("a", "mcp__server__mps_mcp_one"), result("a", "ok"),
            assistant("b", "mcp__server__mps_mcp_two"), result("b", missing_project, error=True),
            assistant("c", "mcp__server__mps_mcp_three"), result("c", missing_argument, error=True),
            assistant("d", "mcp__server__mps_mcp_four"), result("d", dispatched),
            assistant("e", "mcp__server__mps_mcp_five"), result("e", unknown, error=True),
            assistant("agent", "Agent"), result("agent", "mentions Agent in prose"),
            assistant("child-agent", "Agent", child=True), result("child-agent", "done"),
            assistant("bash", "Bash"), result("bash", "Agent Agent Agent"),
        ]
        server = [
            {"tool": "mps_mcp_one", "ok": True, "project": "/project"},
            # mps_mcp_three is the missing-argument call: the platform binds arguments inside the
            # dispatch, so the listener fires and the call IS logged.
            {"tool": "mps_mcp_three", "ok": False, "project": "/project"},
            {"tool": "mps_mcp_four", "ok": False, "project": "/project"},
            {"tool": "mps_mcp_five", "ok": False, "project": "/project"},
            {"tool": "mps_mcp_hidden", "ok": True, "project": "/project"},
            {"tool": "read_file", "ok": True, "project": "/project"},
        ]
        self.write_run("positive", events, server)

        completed = self.run_analyzer()

        self.assertEqual(0, completed.returncode, completed)
        self.assertTrue(json.loads(completed.stdout)["ok"])
        row = self.metrics()
        self.assertEqual("5", row["mps_calls"])
        self.assertEqual("1", row["pre_dispatch_rejections"])   # only the project-resolution one
        self.assertEqual("1", row["arg_validation_errors"])     # dispatched, so not subtracted
        self.assertEqual("4", row["expected_server_mps_calls"])
        self.assertEqual("5", row["server_mps_calls"])
        self.assertEqual("1", row["server_call_surplus"])       # mps_mcp_hidden, the delegated call
        self.assertEqual("1", row["agent_calls"])
        self.assertEqual(1, completed.stderr.count("WARNING:"), completed.stderr)
        self.assertIn("5 server MPS calls - (5 transcript MPS calls - 1 pre-dispatch rejections) = 1", completed.stderr)
        errors = json.loads((self.out / "errors.json").read_text())
        self.assertIn("server calls absent from the parent transcript", errors["positive"]["server_call_surplus_warning"])
        self.assertIn("## Measurement-integrity warnings", (self.out / "hotspots.md").read_text())

    def test_zero_and_missing_server_evidence_do_not_warn_but_negative_does(self) -> None:
        """A negative surplus means the slice is missing calls the transcript shows: an evidence
        gap, warned about since the lifecycle change. Zero and absent evidence stay silent."""
        events = [assistant("a", "mcp__server__mps_mcp_one"), result("a", "ok")]
        self.write_run("zero", events, [{"tool": "mps_mcp_one", "ok": True, "project": "/project"}])
        self.write_run("negative", events, [{"tool": "read_file", "ok": True, "project": "/project"}])
        self.write_run("missing", events, None)
        self.write_run("empty", events, [])

        completed = self.run_analyzer()

        self.assertEqual(0, completed.returncode, completed)
        self.assertEqual(1, completed.stderr.count("WARNING:"), completed.stderr)
        self.assertIn("MISSING from the slice", completed.stderr)
        with (self.out / "metrics.csv").open(newline="") as stream:
            rows = {row["run"]: row for row in csv.DictReader(stream)}
        self.assertEqual("0", rows["zero"]["server_call_surplus"])
        self.assertEqual("-1", rows["negative"]["server_call_surplus"])
        self.assertEqual("", rows["missing"]["server_call_surplus"])
        self.assertEqual("", rows["empty"]["server_call_surplus"])
        errors = json.loads((self.out / "errors.json").read_text())
        self.assertIsNotNone(errors["negative"]["server_call_surplus_warning"])
        self.assertTrue(all(errors[rid]["server_call_surplus_warning"] is None
                            for rid in ("zero", "missing", "empty")))


    def test_a_tool_authored_missing_parameter_rejection_counts_as_arg_validation(self) -> None:
        """D43 moved the rejection from the platform binder into the tool body. The column must
        count the new envelope, or round 10 would show the hotspot vanishing by relabelling."""
        rejection = ('{"ok":false,"error":"moduleName is required. Retry with moduleName set to …",'
                     '"code":"INVALID_REQUEST","details":{"missingParameters":["moduleName"]}}')
        events = [
            assistant("a", "mcp__server__mps_mcp_create_model"), result("a", rejection),
            assistant("b", "mcp__server__mps_mcp_create_model"), result("b", '{"ok":true}'),
        ]
        server = [
            {"tool": "mps_mcp_create_model", "ok": False, "code": "INVALID_REQUEST", "project": "/project"},
            {"tool": "mps_mcp_create_model", "ok": True, "project": "/project"},
        ]
        self.write_run("S2-sonnet-1", events, server, meta={"scenario": "S2"})

        completed = self.run_analyzer()

        self.assertEqual(0, completed.returncode, completed)
        row = self.metrics()
        self.assertEqual("1", row["arg_validation_errors"])
        self.assertEqual("0", row["pre_dispatch_rejections"])
        self.assertEqual("0", row["server_call_surplus"])

    def test_a_missing_required_parameter_is_dispatched_and_does_not_fabricate_a_surplus(self) -> None:
        """Round 8's false positive: one omitted required parameter per run (S1:109 modelReference,
        S2:75 moduleName) was counted as a pre-dispatch rejection, so `expected_server_mps_calls`
        came out one short of a complete, correct server slice and every run warned."""
        missing_argument = ("MCP tool call has been failed: "
                            "No argument is passed for required parameter 'modelReference'")
        events = [
            assistant("a", "mcp__server__mps_mcp_insert_root_node_from_json"),
            result("a", missing_argument, error=True),
            assistant("b", "mcp__server__mps_mcp_insert_root_node_from_json"), result("b", '{"ok":true}'),
        ]
        server = [
            {"tool": "mps_mcp_insert_root_node_from_json", "ok": False, "threw": True,
             "error": "IllegalStateException: No argument is passed for required parameter "
                      "'modelReference'", "project": "/project"},
            {"tool": "mps_mcp_insert_root_node_from_json", "ok": True, "project": "/project"},
        ]
        self.write_run("S1-sonnet-1", events, server, meta={"scenario": "S1"})

        completed = self.run_analyzer()

        self.assertEqual(0, completed.returncode, completed)
        row = self.metrics()
        self.assertEqual("0", row["pre_dispatch_rejections"])
        self.assertEqual("1", row["arg_validation_errors"])
        self.assertEqual("2", row["expected_server_mps_calls"])
        self.assertEqual("0", row["server_call_surplus"])
        self.assertEqual("", completed.stderr)

    def test_lifecycle_columns_count_welcome_rejections_closes_and_modals(self) -> None:
        welcome = ('Unable to determine the target project for the current MCP tool call.\n'
                   '  | Currently open projects: {"projects":[]}')
        listed = ('Unable to determine the target project for the current MCP tool call.\n'
                  '  | Currently open projects: {"projects":[{"basePath":"/project"}]}')
        blocked = '{"ok":false,"code":"MODAL_BLOCKED","error":"a modal dialog is open"}'
        events = [
            assistant("a", "mcp__server__mps_mcp_close_project"), result("a", '{"ok":true}'),
            assistant("b", "mcp__server__mps_mcp_list_open_projects"), result("b", welcome, error=True),
            assistant("c", "mcp__server__mps_mcp_list_open_projects"), result("c", listed, error=True),
            assistant("d", "mcp__server__mps_mcp_close_project"), result("d", blocked, error=True),
        ]
        self.write_run("S10-opus-1", events, None, meta={"scenario": "S10"})

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual("1", row["welcome_rejections"])   # only the empty listing counts
        self.assertEqual("2", row["pre_dispatch_rejections"])
        self.assertEqual("2", row["close_project_calls"])
        self.assertEqual("1", row["modal_blocked"])

    def test_modal_blocked_counts_only_the_error_envelope_not_a_doc_that_names_the_code(self) -> None:
        doc = ("If the wizard was already open before that, APPLY answers `MODAL_BLOCKED` without writing "
               'anything. Example: {"ok":false,"code":"MODAL_BLOCKED"}')
        blocked = '{"ok":false,"error":"a modal dialog is open","code":"MODAL_BLOCKED","details":{"timeoutMs":20000}}'
        events = [
            assistant("a", "Bash"), result("a", doc),
            assistant("b", "mcp__server__mps_mcp_print_node"), result("b", json.dumps({"ok": True, "data": doc})),
            # an error without the envelope's code field does not count either
            assistant("c", "mcp__server__mps_mcp_print_node"),
            result("c", "MCP error: a modal dialog is open (MODAL_BLOCKED)", error=True),
            assistant("d", "mcp__server__mps_mcp_run_migrations"), result("d", blocked),
        ]
        self.write_run("S4-opus-1", events, None, meta={"scenario": "S4"})

        self.assertEqual(0, self.run_analyzer().returncode)
        self.assertEqual("1", self.metrics()["modal_blocked"])

    def test_unexpanded_tmpdir_columns_count_mps_arguments_and_their_errors(self) -> None:
        # r51 S38b-sonnet-1: the server expands `$TMPDIR/...` with its own TMPDIR, the parent of the
        # worker's per-run folder, so the file is not found there
        missing = '{"ok":false,"error":"json: not an existing file: /var/folders/T/bp.json"}'
        events = [
            *call("a", "mcp__server__mps_mcp_insert_root_node_from_json", {"json": "$TMPDIR/bp.json"}, missing),
            # nested values count; one call with two such arguments is one call, two arguments
            *call("b", "mcp__server__mps_mcp_update_node",
                  {"operations": [{"childJson": "${TMPDIR}/c.json"}, {"childJson": " %TEMP%\\d.json"}]},
                  '{"ok":true}'),
            *call("c", "mcp__server__mps_mcp_insert_root_node_from_json", {"json": "${TMPDIR:-/tmp}/e.json"},
                  missing),
            # not counted: an expanded path, a variable inside the value, a longer name, a non-MPS tool
            *call("d", "mcp__server__mps_mcp_insert_root_node_from_json", {"json": "/var/folders/T/bp.json"}),
            *call("e", "mcp__server__mps_mcp_print_node", {"nodeReference": "x $TMPDIR/y"}),
            *call("f", "mcp__server__mps_mcp_print_node", {"nodeReference": "$TMPDIRS/y"}),
            *bash("g", "$TMPDIR/run.sh"),
        ]
        self.write_run("S38b-sonnet-1", events, None, meta={"scenario": "S38b"})

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual("4", row["unexpanded_tmpdir_args"])
        self.assertEqual("3", row["unexpanded_tmpdir_calls"])
        self.assertEqual("2", row["unexpanded_tmpdir_errors"])

    def test_unexpanded_tmpdir_args_matches_only_a_leading_variable(self) -> None:
        count = analyzer.unexpanded_tmpdir_args
        self.assertEqual(1, count("$TMPDIR"))
        self.assertEqual(1, count("%temp%\\x.json"))
        self.assertEqual(1, count("$TMP/x.json"))
        self.assertEqual(1, count("${TEMP}/x.json"))
        self.assertEqual(1, count("%TMPDIR%/x.json"))
        self.assertEqual(0, count("$TMPX/x.json"))
        self.assertEqual(0, count("TMPDIR/x.json"))
        self.assertEqual(0, count({"a": 1, "b": None, "c": [True, "/tmp/x"]}))
        self.assertEqual(2, count({"a": ["$TMPDIR/x", {"b": "${TMPDIR}/y"}]}))

    def test_assignability_columns_count_hints_and_calls_until_the_same_tool_kind_succeeds(self) -> None:
        """D51/D52: a recovery window ends at the next ok call of the same tool and operation/kind, a
        rejection inside it is not counted again, and one fixed through another operation is unrecovered."""
        hinted = ('{"ok":false,"error":"Failed to instantiate node from JSON: Concept assignability error at '
                  'JSON path \'$\'","code":"INVALID_REQUEST","details":{"wrapperCandidates":[],"wrapperCandidatesTotal":1}}')
        plain = ('{"ok":false,"data":[{"ok":false,"error":"Concept assignability error at JSON path '
                 '\'targetNodeReference\'","code":"INVALID_REFERENCE"}]}')
        add_child = {"operation": "ADD", "kind": "CHILD"}
        events = [
            *call("a", "mcp__server__mps_mcp_update_node", add_child, hinted),
            *call("b", "mcp__server__mps_mcp_get_concept_details", {}),
            *call("c", "mcp__server__mps_mcp_update_node", add_child, hinted),
            *call("d", "mcp__server__mps_mcp_update_node", {"operation": "SET", "kind": "CHILD"}),
            *call("e", "mcp__server__mps_mcp_update_node", add_child, '{"ok":true,"data":{}}'),
            *call("f", "mcp__server__mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE"}, plain),
            *read("g", f"{SKILLS}/mps-console/references/mcp-insertion.md", "Concept assignability error … 'Make'"),
        ]
        self.write_run("S6-sonnet-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual("3", row["assignability_errors"])  # a skill file quoting the message is no rejection
        self.assertEqual("2", row["assignability_hinted"])
        self.assertEqual("3", row["assignability_recovery_calls"])  # b, c and d, between a and e
        self.assertEqual("1", row["assignability_unrecovered"])

    def test_related_projects_keep_the_target_projects_server_lines(self) -> None:
        """A lifecycle run drives `<project>-target`; without relatedProjects the project filter
        would discard its whole server slice."""
        events = [assistant("a", "mcp__server__mps_mcp_one"), result("a", "ok"),
                  assistant("b", "mcp__server__mps_mcp_two"), result("b", "ok")]
        server = [{"tool": "mps_mcp_one", "ok": True, "project": "/project"},
                  {"tool": "mps_mcp_two", "ok": True, "project": "/project-target"},
                  {"tool": "mps_mcp_elsewhere", "ok": True, "project": "/other"}]
        self.write_run("S10-opus-2", events, server,
                       meta={"scenario": "S10", "relatedProjects": ["/project-target"]})
        self.write_run("S1-opus-1", events, server, meta={"scenario": "S1"})

        self.assertEqual(0, self.run_analyzer().returncode)
        with (self.out / "metrics.csv").open(newline="") as stream:
            rows = {row["run"]: row for row in csv.DictReader(stream)}
        self.assertEqual("2", rows["S10-opus-2"]["server_mps_calls"])
        self.assertEqual("1", rows["S1-opus-1"]["server_mps_calls"])

    def test_lifecycle_runs_are_exempt_from_the_surplus_warning_in_both_directions(self) -> None:
        events = [assistant("a", "mcp__server__mps_mcp_one"), result("a", "ok"),
                  assistant("b", "mcp__server__mps_mcp_two"), result("b", "ok")]
        self.write_run("S10-opus-3", events,
                       [{"tool": "read_file", "ok": True, "project": "/project"}],
                       meta={"scenario": "S10"})                      # surplus -2
        self.write_run("S10-opus-4", events,
                       [{"tool": "mps_mcp_one", "ok": True, "project": "/project"},
                        {"tool": "mps_mcp_two", "ok": True, "project": "/project"},
                        {"tool": "mps_mcp_three", "ok": True, "project": "/project"}],
                       meta={"scenario": "S10"})                      # surplus +1

        completed = self.run_analyzer()

        self.assertEqual(0, completed.returncode, completed)
        self.assertEqual("", completed.stderr)
        errors = json.loads((self.out / "errors.json").read_text())
        self.assertTrue(all(entry["server_call_surplus_warning"] is None for entry in errors.values()))

    def test_a_persisted_cd_counts_relative_skill_reads_until_the_harness_resets_the_cwd(self) -> None:
        """Opus in round 13: `cd <skills>/…/references && cat a.md`, then `cat b.md` in a later call.
        SKILL_DIR_RE alone saw 16 of 20 navigation calls."""
        refs = f"{SKILLS}/mps-aspect-constraints/references"
        events = [INIT,
                  *bash("a", f"cd {refs} && cat concept-roots.md", "a" * 100),
                  *bash("b", "cat scope-helpers.md; grep -n -i ListScope -r . | head", "b" * 50),
                  *bash("c", "python3 -c \"print(open('/tmp/mps-node-1.json').read())\""),
                  *bash("d", "mkdir -p /tmp/r && cd /tmp/r && cat > gen.py <<'EOF'\ncat scope-helpers.md\nEOF",
                        "written\nShell cwd was reset to /project"),
                  *bash("e", "cat scope-helpers.md"),
                  *bash("f", f"(cd {refs} && ls) ; cat notes.md")]
        self.write_run("S1-opus-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual("3", row["skill_reads"])            # a, b, f; not c (no skill path), d, e (reset)
        self.assertEqual("160", row["skill_read_bytes"])     # a + b + f
        self.assertEqual("1", row["skill_greps_skill"])      # `grep -r .` inside references/
        navigation = json.loads((self.out / "navigation.json").read_text())["S1-opus-1"]
        self.assertEqual([1, 2, 6], [c["step"] for c in navigation["calls"]])
        self.assertEqual([{"kind": "read", "path": "mps-aspect-constraints/references/scope-helpers.md", "whole": True},
                          {"kind": "grep", "path": "mps-aspect-constraints/references", "whole": False}],
                         navigation["calls"][1]["accesses"])

    def test_cache_read_comes_from_the_result_event_and_keeps_the_event_sum_for_continuity(self) -> None:
        """Stream-json repeats one message's usage on each of its content blocks (D50 E6)."""
        usage = {"cache_read_input_tokens": 100}
        events = [tool("a", "Bash", {"command": "true"}, msg="m1", usage=usage), result("a", "ok"),
                  tool("b", "Bash", {"command": "true"}, msg="m1", usage=usage), result("b", "ok"),
                  tool("c", "Bash", {"command": "true"}, msg="m2", usage=usage), result("c", "ok")]
        self.write_run("with-result", [*events, {"type": "result", "num_turns": 2,
                                                  "usage": {"cache_read_input_tokens": 200}}], None)
        self.write_run("killed", events, None)
        # A resumed run has one result per query; result usage leaves out subagent messages.
        child = tool("d", "Read", {"file_path": "/tmp/x"}, msg="m3", usage={"cache_read_input_tokens": 50})
        child["parent_tool_use_id"] = "agent"
        self.write_run("resumed-with-subagent", [*events, child, child, result("d", "ok"),
                                                 {"type": "result", "num_turns": 2,
                                                  "usage": {"cache_read_input_tokens": 200}},
                                                 {"type": "result", "num_turns": 1,
                                                  "usage": {"cache_read_input_tokens": 70}}], None)

        self.assertEqual(0, self.run_analyzer().returncode)
        with (self.out / "metrics.csv").open(newline="") as stream:
            rows = {row["run"]: row for row in csv.DictReader(stream)}
        self.assertEqual(("200", "300"), (rows["with-result"]["cache_read"], rows["with-result"]["cache_read_events"]))
        self.assertEqual(("200", "300"), (rows["killed"]["cache_read"], rows["killed"]["cache_read_events"]))
        self.assertEqual(("320", "400"), (rows["resumed-with-subagent"]["cache_read"],
                                          rows["resumed-with-subagent"]["cache_read_events"]))

    def test_every_token_column_comes_from_the_result_events_and_keeps_its_event_sum(self) -> None:
        usage = {"input_tokens": 3, "output_tokens": 2, "cache_read_input_tokens": 100,
                 "cache_creation_input_tokens": 40}
        events = [tool("a", "Bash", {"command": "true"}, msg="m1", usage=usage), result("a", "ok"),
                  tool("b", "Bash", {"command": "true"}, msg="m1", usage=usage), result("b", "ok"),
                  {"type": "result", "num_turns": 1,
                   "usage": {"input_tokens": 3, "output_tokens": 70, "cache_read_input_tokens": 100,
                             "cache_creation_input_tokens": 40}}]
        self.write_run("S1-opus-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual(("3", "70", "100", "40"),
                         tuple(row[k] for k in ("input_tokens", "output_tokens", "cache_read", "cache_write")))
        self.assertEqual(("6", "4", "200", "80"), tuple(row[f"{k}_events"] for k in
                                                        ("input_tokens", "output_tokens", "cache_read", "cache_write")))

    def test_rereads_are_whole_file_and_flag_the_ones_that_straddle_a_compaction(self) -> None:
        refs = f"{SKILLS}/mps-aspect-constraints/references"
        events = [INIT,
                  *read("a", f"{refs}/concept-roots.md"),
                  *call("b", "Read", {"file_path": f"{refs}/scope-helpers.md", "offset": 1, "limit": 20}),
                  *read("c", f"{refs}/inherited-scope.md"),
                  *read("d", f"{refs}/inherited-scope.md"),                      # re-read, no compaction
                  compaction(167108, 167177),
                  *bash("e", f'cat "{refs}/concept-roots.md"'),                 # re-read across the compaction
                  *read("f", f"{refs}/scope-helpers.md"),                        # first whole read
                  *bash("g", f'sed -n 1,40p "{refs}/concept-roots.md"'),        # partial: not a re-read
                  compaction(168397, 131272)]
        self.write_run("S1-sonnet-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual(("2", "1"), (row["rereads"], row["rereads_after_compaction"]))
        self.assertEqual(("2", "298", "4"), (row["compactions"], row["compaction_s"], row["first_compaction_step"]))
        navigation = json.loads((self.out / "navigation.json").read_text())["S1-sonnet-1"]
        self.assertEqual([{"step": 4, "trigger": "auto", "pre_tokens": 167108, "seconds": 167},
                          {"step": 7, "trigger": "auto", "pre_tokens": 168397, "seconds": 131}],
                         navigation["compactions"])
        self.assertEqual([(4, [3], False), (5, [1], True)],
                         [(r["step"], r["previous_steps"], r["after_compaction"]) for r in navigation["rereads"]])

    def test_index_hops_and_grep_scopes(self) -> None:
        ts = f"{SKILLS}/mps-aspect-typesystem/references"
        events = [INIT,
                  *read("a", f"{ts}/json-blueprints.md", msg="m1"),
                  *read("b", f"{ts}/json-blueprints/body-level-wrapper.md", msg="m2"),    # hop
                  *bash("c", f"cd {ts} && cat messages.md messages/one.md"),               # one call: no hop
                  *read("d", f"{ts}/checking.md", msg="m4"),
                  *read("e", f"{ts}/other.md", msg="m5"),
                  *read("f", f"{ts}/checking/rule.md", msg="m6"),                          # two messages later
                  *bash("g", f'grep -rn "ancestor<" "{SKILLS}/" 2>/dev/null | head -30'),
                  *bash("h", f'grep -rln forNamedElements "{SKILLS}/mps-aspect-constraints/references/"'),
                  *bash("i", f"grep -rl anchor {SKILLS}/mps-mcp-workflow/references/ {SKILLS}/mps-node-editing/"),
                  *bash("j", f'grep -n -A15 anchor "{SKILLS}/mps-node-editing/references/json-format.md"'),
                  *bash("k", f"grep -rn x {SKILLS}/*/references/**/*.md"),
                  *call("l", "Grep", {"pattern": "x", "path": f"{SKILLS}/mps-aspect-editor"}),
                  *bash("m", f"sed -n 1,20p {ts}/checking.md | grep -v '^$'")]           # a filter, not a search
        self.write_run("S1-sonnet-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        row = self.metrics()
        self.assertEqual("1", row["index_hops"])
        self.assertEqual(("2", "3", "1"),
                         (row["skill_greps_catalog"], row["skill_greps_skill"], row["skill_greps_file"]))
        navigation = json.loads((self.out / "navigation.json").read_text())["S1-sonnet-1"]
        self.assertEqual([{"index_step": 1, "index": "mps-aspect-typesystem/references/json-blueprints.md",
                           "section_steps": [2]}], navigation["index_hops"])

    def test_phases_start_at_an_aspects_first_access_and_attribute_companion_reads_by_time(self) -> None:
        c = f"{SKILLS}/mps-aspect-constraints/references"
        events = [INIT,
                  *call("a", "Skill", {"skill": "mps-mcp-workflow"}),
                  *bash("b", f"cat {SKILLS}/MPS_MCP_SKILL_VERSION.txt"),
                  *call("c", "Skill", {"skill": "mps-aspect-constraints"}),
                  *read("d", f"{c}/concept-roots.md", "d" * 1000, msg="m1"),
                  *read("e", f"{c}/scope-helpers.md", "e" * 500, msg="m1"),
                  *call("f", "mcp__server__mps_mcp_get_concept_details", {}),
                  *read("g", f"{SKILLS}/mps-model-manipulation/references/node-equality.md", "g" * 100),
                  *call("h", "Skill", {"skill": "mps-aspect-typesystem"}),
                  *read("i", f"{SKILLS}/mps-aspect-typesystem/references/checking.md"),
                  *read("j", f"{c}/concept-roots.md"),              # revisit: still a constraints call
                  *read("k", f"{SKILLS}/mps-model-manipulation/references/closures.md"),
                  *bash("l", f"find {SKILLS}/mps-aspect-behavior -type f | sort")]    # a bare skill dir opens a phase
        self.write_run("S1-sonnet-1", events, None)

        self.assertEqual(0, self.run_analyzer().returncode)
        with (self.out / "phases.csv").open(newline="") as stream:
            phases = {row["phase"]: row for row in csv.DictReader(stream)}
        pick = ("span_start", "span_end", "skill_calls", "skill_loads", "msgs", "skill_bytes", "rereads", "files")
        self.assertEqual(["(pre)", "mps-aspect-constraints", "mps-aspect-typesystem", "mps-aspect-behavior"],
                         list(phases))
        self.assertEqual(("1", "2", "1", "1", "1", "10", "0", "1"), tuple(phases["(pre)"][k] for k in pick))
        self.assertEqual(("3", "7", "4", "1", "3", "1610", "1", "3"),
                         tuple(phases["mps-aspect-constraints"][k] for k in pick))
        self.assertEqual(("8", "11", "2", "1", "2", "20", "0", "2"),
                         tuple(phases["mps-aspect-typesystem"][k] for k in pick))
        self.assertEqual(("12", "12", "1", "0"), tuple(phases["mps-aspect-behavior"][k] for k in pick[:4]))
        row = self.metrics()
        self.assertEqual(("8", "7", "3"), (row["skill_reads"], row["skill_msgs"], row["skill_loads"]))


class BashAccessesTest(unittest.TestCase):
    def test_shell_variables_and_for_loops_are_expanded(self) -> None:
        """Round 11 S6: `BASE=…; for f in …; do cat "$BASE/$f"; done` read four files per call."""
        command = (f'BASE="{SKILLS}/mps-aspect-generator/references"; '
                   'for f in concept-fqns.md macro-catalog.md; do echo "=== $f ==="; cat "$BASE/$f"; echo; done; '
                   'grep -rn "namespace" "$BASE"/*.md | head -50')
        accesses, cwd = analyzer.bash_accesses(command, "/project")
        self.assertEqual([("read", "mps-aspect-generator/references/concept-fqns.md", True),
                          ("read", "mps-aspect-generator/references/macro-catalog.md", True),
                          ("grep", "mps-aspect-generator/references/*.md", False)], accesses)
        self.assertEqual("/project", cwd)

    def test_pipelines_redirections_heredocs_and_scripts(self) -> None:
        skill = f"{SKILLS}/mps-aspect-editor"
        self.assertEqual(
            ([("read", "mps-aspect-editor/references/stylesheet-values.md", False)], skill),
            analyzer.bash_accesses("cat references/stylesheet-values.md | head -80 2>/dev/null", skill))
        self.assertEqual(([], "/tmp"), analyzer.bash_accesses(
            "cd /tmp && cat > x.json <<'EOF'\n{\"p\": \"references/a.md\"}\nEOF", skill))
        self.assertEqual(([("script", "mps-mcp-workflow/scripts/mps_dump.py", False)], "/project"),
                         analyzer.bash_accesses(f'python3 "{SKILLS}/mps-mcp-workflow/scripts/mps_dump.py" '
                                                'shape /tmp/mps-node-1.json | head -100', "/project"))
        self.assertEqual(([("list", "", False), ("list", "", False)], "/project"),
                         analyzer.bash_accesses("ls .claude/skills .agents/skills", "/project"))

    def test_unknown_variables_comments_continuations_and_here_strings(self) -> None:
        refs = f"{SKILLS}/mps-aspect-constraints/references"
        # Round 2 opus: a blueprint path under an unknown $TMPDIR, written while cwd is in the skills.
        self.assertEqual(([], refs), analyzer.bash_accesses(
            'f="$TMPDIR/x.json"; cat > "$f" <<\'JSON\'\n{}\nJSON\necho "$f"; head -3 "$f"', refs))
        self.assertEqual(([("grep", "mps-aspect-constraints/references", False)], "/project"),
                         analyzer.bash_accesses(f"# it's the index\ngrep -rn x \\\n  {refs}", "/project"))
        self.assertEqual(([("read", "mps-aspect-constraints/references/a.md", True)], "/project"),
                         analyzer.bash_accesses(f"python3 - <<< 'print(1 << 2)'; cat {refs}/a.md", "/project"))
        self.assertEqual(([("other", "mps-aspect-constraints/references/a.md", False)], "/project"),
                         analyzer.bash_accesses(f"echo x | tee {refs}/a.md", "/project"))


class BatchesTest(unittest.TestCase):
    """A2: a parallel batch is one turn, for chains, retries and temp-file re-reads."""

    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.runs = Path(self.temp_dir.name)

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def analyse(self, events: list[dict]):
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in events))
        return analyzer.analyse_run("r", self.runs)

    def chains(self, events: list[dict]) -> dict:
        return {gram: (e["count"], e["parallel"]) for gram, e in self.analyse(events)[2].items()}

    def test_a_repeated_key_across_two_batches_is_one_bigram(self) -> None:
        _, _, chains, *_ = self.analyse(batched("aaa", "aaa"))
        self.assertEqual((1, 4, 72, ["r:1-6"]), tuple(chains["a -> a"][k] for k in ("count", "parallel", "chars", "examples")))
        self.assertEqual((0, 2), (chains["a -> a -> a"]["count"], chains["a -> a -> a"]["parallel"]))

    def test_a_parallel_only_chain_is_reported_not_dropped(self) -> None:
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in batched("aaaa", "b")))
        out = self.runs / "out"
        completed = subprocess.run([sys.executable, str(ANALYZER), str(self.runs), "--out", str(out)],
                                   text=True, capture_output=True, check=False)
        self.assertEqual(0, completed.returncode, completed)
        chains = {c["chain"]: c for c in json.loads((out / "chains.json").read_text())}
        self.assertEqual((0, 3, None), tuple(chains["a -> a"][k] for k in ("count", "parallel", "avg_chars")))
        self.assertNotIn("a -> b", chains)          # count 1, parallel 0: below the default minimum 3
        self.assertIn("| `a -> a` | 0 | 3 |  |", (out / "hotspots.md").read_text())

    def test_a_trigram_needs_three_batches(self) -> None:
        chains = self.chains(batched("a", "bb", "c"))
        self.assertEqual((1, 0), chains["a -> b -> c"])
        self.assertEqual({"a -> b": (1, 0), "b -> c": (1, 0), "b -> b": (0, 1)},
                         {g: chains[g] for g in ("a -> b", "b -> c", "b -> b")})

    def test_a_mixed_batch_links_its_last_key_to_the_next_batch(self) -> None:
        chains = self.chains(batched("ab", "c"))
        self.assertEqual((1, 0), chains["b -> c"])
        self.assertEqual((0, 1), chains["a -> b"])
        self.assertEqual((0, 0), chains.get("a -> b -> c", (0, 0)))
        self.assertNotIn("a -> c", chains)
        self.assertEqual((1, 0), self.chains(batched("ba", "c"))["a -> c"])

    def test_an_error_batch_is_one_retry_per_tool(self) -> None:
        metrics, _, _, retries, *_ = self.analyse(batched("AAA", "a"))
        self.assertEqual([(1, 4, "a")], retries)
        self.assertEqual(1, metrics["retries"])

    def test_a_retry_in_a_mixed_batch_counts_and_one_three_batches_later_does_not(self) -> None:
        self.assertEqual([(1, 3, "a")], self.analyse(batched("A", "ba"))[3])
        self.assertEqual([], self.analyse(batched("A", "b", "c", "a"))[3])
        self.assertEqual(0, self.analyse(batched("ab", "ab"))[0]["retries"])

    def test_junie_events_without_a_message_id_keep_the_per_call_rules(self) -> None:
        """normalize_transcript.py gives every Junie tool its own message without an id."""
        events = [assistant("1", "a"), result("1", "e", error=True),
                  assistant("2", "a"), result("2", "e", error=True),
                  assistant("3", "b"), result("3", "ok"),
                  assistant("4", "a"), result("4", "ok")]
        metrics, calls, chains, retries, *_ = self.analyse(events)
        self.assertEqual([(1, 2, "a"), (2, 4, "a")], retries)       # the old within-two-calls rule
        self.assertEqual([0, 1, 2, 3], [c["batch"] for c in calls])
        self.assertEqual({"a -> a": (1, 0), "a -> b": (1, 0), "b -> a": (1, 0), "a -> a -> b": (1, 0),
                          "a -> b -> a": (1, 0)},
                         {g: (e["count"], e["parallel"]) for g, e in chains.items()})

    def test_a_child_batch_split_by_a_parent_call_is_still_one_batch(self) -> None:
        """runs/S1-sonnet-1: child steps 76 and 78 share a message id around a parent Read at 77."""
        events = [tool("1", "x", {}, msg="c1", session="agent"), tool("2", "p", {}, msg="p1"),
                  tool("3", "x", {}, msg="c1", session="agent"), tool("4", "y", {}, msg="c2", session="agent"),
                  result("1", "e", error=True), result("2", "ok"), result("3", "e", error=True), result("4", "ok")]
        _, calls, chains, retries, *_ = self.analyse(events)
        self.assertEqual(calls[0]["batch"], calls[2]["batch"])
        self.assertNotEqual(calls[0]["batch"], calls[1]["batch"])
        self.assertEqual({"x -> x": (0, 1), "x -> y": (1, 0)},
                         {g: (e["count"], e["parallel"]) for g, e in chains.items()})
        self.assertEqual([], retries)       # y is another tool; the parent call is another session

    def test_a_temp_file_touched_again_after_a_compaction_is_a_temp_reread(self) -> None:
        script = "python3 - <<'PY'\nimport json\nprint(json.load(open(\"/T/mps-node-1.json\"))['ok'])\nPY"
        events = [INIT,
                  *read("a", "/T/mps-node-1.json", "a" * 30),
                  *read("b", "/T/mps-node-1.json"),                        # before the compaction: no
                  compaction(160000, 60000),
                  *bash("c", script, "c" * 42),                            # heredoc body: counted
                  *read("d", "/T/mps-node-2.json"),                        # first touched after: no
                  *bash("e", "cat /T/mps-mcp-result-7.txt")]               # not a keyed temp file
        metrics, *_, navigation = self.analyse(events)
        self.assertEqual((1, 42), (metrics["temp_rereads_after_compaction"],
                                   metrics["temp_reread_bytes_after_compaction"]))
        self.assertEqual([{"step": 3, "paths": ["mps-node-1.json"], "previous_steps": [1], "bytes": 42}],
                         navigation["temp_rereads"])
        self.assertEqual((0, 0), (metrics["rereads"], metrics["rereads_after_compaction"]))   # skill-only

    def test_temp_paths_match_whole_basenames_in_read_and_raw_bash_text(self) -> None:
        self.assertEqual({"mps-node-12.json"}, analyzer.temp_paths({"name": "Read", "input": {"file_path": "/T/mps-node-12.json"}}))
        self.assertEqual({"mps-node-1.json", "mps-node-2.json"}, analyzer.temp_paths(
            {"name": "Bash", "input": {"command": "python3 -c \"import json;json.load(open('/T/mps-node-1.json'))\" "
                                                  "&& cat /T/mps-node-2.json /T/mps-node-1.json"}}))
        self.assertEqual(set(), analyzer.temp_paths({"name": "Grep", "input": {"path": "/T/mps-node-1.json"}}))


class ApiRetriesTest(unittest.TestCase):
    """A5: `system/api_retry` counts, delays and the timestamp gap around each retry cluster."""

    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.runs = Path(self.temp_dir.name)

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def analyse(self, events: list[dict]):
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in events))
        metrics, *_, clusters, _ = analyzer.analyse_run("r", self.runs)
        return {k: metrics[k] for k in ("api_retries", "api_stall_s", "api_retry_delay_s")}, clusters

    def test_a_cluster_stalls_from_the_last_timestamp_before_to_the_first_after(self) -> None:
        metrics, clusters = self.analyse([
            tool("a", "x", {}, timestamp="2026-09-26T06:29:00.000Z"),
            result("a", "ok", timestamp="2026-09-26T06:29:10.000Z"),
            api_retry(500), {"type": "system", "subtype": "thinking_tokens"}, api_retry(1000, 529),
            tool("b", "y", {}, timestamp="2026-09-26T06:30:30.000Z"), result("b", "ok")])
        # 1.5 s of declared backoff rounds to 2 (round half to even); the stall is 80 s.
        self.assertEqual({"api_retries": 2, "api_stall_s": 80, "api_retry_delay_s": 2}, metrics)
        self.assertEqual([{"before_step": 2, "retries": 2, "stall_s": 80.0, "statuses": [502, 529]}], clusters)

    def test_a_timestamped_event_between_retries_splits_the_cluster(self) -> None:
        metrics, clusters = self.analyse([
            result("0", "ok", timestamp="2026-09-26T06:00:00Z"), api_retry(500),
            {"type": "assistant", "timestamp": "2026-09-26T06:00:30Z",
             "message": {"id": "m", "content": [{"type": "text", "text": "thinking"}]}},
            api_retry(500),
            tool("a", "x", {}, timestamp="2026-09-26T06:01:00Z"), result("a", "ok")])
        self.assertEqual({"api_retries": 2, "api_stall_s": 60, "api_retry_delay_s": 1}, metrics)
        self.assertEqual([(1, 1, 30.0), (1, 1, 30.0)],
                         [(c["before_step"], c["retries"], c["stall_s"]) for c in clusters])

    def test_without_timestamps_retries_count_and_stalls_are_zero(self) -> None:
        """Junie: normalize_transcript.py copies a timestamp only where the native event had one."""
        metrics, clusters = self.analyse([
            *call("a", "x", {}), api_retry(2500), api_retry(1000), *call("b", "y", {}), api_retry(100)])
        self.assertEqual({"api_retries": 3, "api_stall_s": 0, "api_retry_delay_s": 4}, metrics)
        # A tool call separates clusters even without timestamps; the last one precedes no call.
        self.assertEqual([(2, 2, 0), (None, 1, 0)], [(c["before_step"], c["retries"], c["stall_s"]) for c in clusters])

    def test_a_cluster_with_a_timestamp_on_one_side_only_contributes_nothing(self) -> None:
        metrics, _ = self.analyse([
            api_retry(500), tool("a", "x", {}, timestamp="2026-09-26T06:00:00Z"),
            result("a", "ok", timestamp="2026-09-26T06:00:05Z"), api_retry(500)])
        self.assertEqual({"api_retries": 2, "api_stall_s": 0, "api_retry_delay_s": 1}, metrics)

    def test_an_untimestamped_turn_between_clusters_counts_no_gap_twice(self) -> None:
        metrics, clusters = self.analyse([
            result("0", "ok", timestamp="2026-09-26T06:00:00Z"), api_retry(500),
            *call("a", "x", {}), api_retry(500),
            tool("b", "y", {}, timestamp="2026-09-26T06:01:00Z"), result("b", "ok")])
        self.assertEqual({"api_retries": 2, "api_stall_s": 0, "api_retry_delay_s": 1}, metrics)
        self.assertEqual([(1, 1, 0), (2, 1, 0)],
                         [(c["before_step"], c["retries"], c["stall_s"]) for c in clusters])

    def test_the_columns_and_clusters_reach_metrics_csv_and_errors_json(self) -> None:
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in [
            result("0", "ok", timestamp="2026-09-26T06:00:00Z"), api_retry(700),
            *call("a", "x", {}, timestamp="2026-09-26T06:00:42Z")]))
        out = self.runs / "out"
        completed = subprocess.run([sys.executable, str(ANALYZER), str(self.runs), "--out", str(out)],
                                   text=True, capture_output=True, check=False)
        self.assertEqual(0, completed.returncode, completed)
        with (out / "metrics.csv").open(newline="") as stream:
            row = next(csv.DictReader(stream))
        self.assertEqual(("1", "42", "1"), (row["api_retries"], row["api_stall_s"], row["api_retry_delay_s"]))
        self.assertEqual([{"before_step": 1, "retries": 1, "stall_s": 42.0, "statuses": [502]}],
                         json.loads((out / "errors.json").read_text())["r"]["api_retry_clusters"])


MPS = "mcp__mps-mcp-server__"


class A7Test(unittest.TestCase):
    """A7: MPS calls on a schema no `ToolSearch` had loaded, and the bytes the `Skill` tool injects."""

    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.runs = Path(self.temp_dir.name)

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def analyse(self, events: list[dict]):
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in events))
        return analyzer.analyse_run("r", self.runs)

    def unloaded(self, events: list[dict]) -> tuple:
        metrics = self.analyse(events)[0]
        return metrics["unloaded_schema_calls"], metrics["unloaded_schema_errors"]

    @staticmethod
    def search(tool_id: str, names: list[str], *, query: str = "select:x", msg: str | None = None,
               session: str | None = None) -> list[dict]:
        return [tool(tool_id, "ToolSearch", {"query": query}, msg=msg, session=session),
                tool_reference_result(tool_id, names)]

    def test_a_call_on_a_schema_never_returned_is_unloaded_and_its_error_counts(self) -> None:
        events = [*self.search("s", [f"{MPS}mps_mcp_a"], msg="m0"),
                  *call("1", f"{MPS}mps_mcp_a", {}, msg="m1"),
                  tool("2", f"{MPS}mps_mcp_b", {}, msg="m2"), result("2", "rejected", error=True),
                  *call("3", "Read", {"file_path": "/x"}, msg="m3")]
        self.assertEqual((1, 1), self.unloaded(events))

    def test_a_call_in_the_same_batch_as_its_tool_search_is_unloaded(self) -> None:
        events = [tool("s", "ToolSearch", {"query": "select:mps_mcp_a"}, msg="m0"),
                  tool("1", f"{MPS}mps_mcp_a", {}, msg="m0"),
                  tool_reference_result("s", [f"{MPS}mps_mcp_a"]), result("1", "ok"),
                  *call("2", f"{MPS}mps_mcp_a", {}, msg="m1")]
        self.assertEqual((1, 0), self.unloaded(events))

    def test_without_any_tool_search_both_columns_are_empty(self) -> None:
        events = [*call("1", f"{MPS}mps_mcp_a", {}), tool("2", f"{MPS}mps_mcp_b", {}), result("2", "e", error=True)]
        self.assertEqual((None, None), self.unloaded(events))
        out = self.runs / "out"
        completed = subprocess.run([sys.executable, str(ANALYZER), str(self.runs), "--out", str(out)],
                                   text=True, capture_output=True, check=False)
        self.assertEqual(0, completed.returncode, completed)
        with (out / "metrics.csv").open(newline="") as stream:
            row = next(csv.DictReader(stream))
        self.assertEqual(("", ""), (row["unloaded_schema_calls"], row["unloaded_schema_errors"]))

    def test_a_select_query_loads_its_names_when_the_result_is_empty(self) -> None:
        """Both spellings of F1: a bare name in the query, a prefixed one in the call."""
        events = [*self.search("s", [], query=f"select:mps_mcp_c, {MPS}mps_mcp_d", msg="m0"),
                  *call("1", f"{MPS}mps_mcp_c", {}, msg="m1"),
                  *call("2", f"{MPS}mps_mcp_d", {}, msg="m2")]
        self.assertEqual((0, 0), self.unloaded(events))

    def test_a_subagent_starts_with_an_empty_loaded_set_and_a_compaction_unloads_nothing(self) -> None:
        events = [*self.search("s", [f"{MPS}mps_mcp_a"], msg="m0"),
                  compaction(160000, 60000),
                  *call("1", f"{MPS}mps_mcp_a", {}, msg="m1"),
                  *call("2", f"{MPS}mps_mcp_a", {}, msg="c1", session="agent")]
        _, calls, *_ = self.analyse(events)
        self.assertEqual([False, False, True], [c.get("unloaded_schema") for c in calls])

    def test_tools_json_counts_unloaded_calls_per_tool(self) -> None:
        (self.runs / "r-worker.jsonl").write_text("".join(json.dumps(e) + "\n" for e in [
            *self.search("s", [f"{MPS}mps_mcp_a"], msg="m0"),
            *call("1", f"{MPS}mps_mcp_a", {}, msg="m1"),
            *call("2", f"{MPS}mps_mcp_b", {}, msg="m2"),
            *call("3", f"{MPS}mps_mcp_b", {}, msg="m3")]))
        out = self.runs / "out"
        completed = subprocess.run([sys.executable, str(ANALYZER), str(self.runs), "--out", str(out)],
                                   text=True, capture_output=True, check=False)
        self.assertEqual(0, completed.returncode, completed)
        tools = json.loads((out / "tools.json").read_text())
        self.assertEqual({"mps_mcp_a": (1, 0), "mps_mcp_b": (2, 2)},
                         {t: (tools[t]["calls"], tools[t]["unloaded_calls"]) for t in ("mps_mcp_a", "mps_mcp_b")})

    def test_the_skill_injection_after_a_skill_result_is_counted(self) -> None:
        body = "Base directory for this skill: /p/.claude/skills/mps-mcp-workflow\n\n# "
        body += "x" * (2000 - len(body))
        events = [INIT, *call("a", "Skill", {"skill": "mps-mcp-workflow"}, "Launching skill: mps-mcp-workflow"),
                  user_text(body), *call("b", "Bash", {"command": "true"})]
        metrics, calls, *_, navigation = self.analyse(events)
        self.assertEqual(33, calls[0]["result_bytes"])       # "Launching skill: …" only
        self.assertEqual((2000, 0), (metrics["skill_tool_bytes"], metrics["skill_read_bytes"]))
        self.assertEqual([{"step": 1, "skill": "mps-mcp-workflow", "session": None, "bytes": 2000}],
                         navigation["loads"])

    def test_only_a_synthetic_skill_text_before_the_next_assistant_event_counts(self) -> None:
        body = "Base directory for this skill: /p/skills/s\n\n# s"
        launched = "Launching skill: s"
        cases = {
            "not synthetic": [*call("a", "Skill", {"skill": "s"}, launched), user_text(body, synthetic=False)],
            "compaction summary": [*call("a", "Skill", {"skill": "s"}, launched),
                                   user_text("This session is being continued from a previous conversation")],
            "after the next assistant event": [*call("a", "Skill", {"skill": "s"}, launched),
                                               *call("b", "Bash", {"command": "true"}), user_text(body)],
            "another session": [*call("a", "Skill", {"skill": "s"}, launched), user_text(body, session="agent")],
        }
        for name, events in cases.items():
            with self.subTest(name):
                metrics, *_, navigation = self.analyse(events)
                self.assertEqual(0, metrics["skill_tool_bytes"])
                self.assertEqual([0], [load["bytes"] for load in navigation["loads"]])

    def test_two_skill_loads_in_one_batch_each_get_their_injection(self) -> None:
        one, two = "Base directory for this skill: /s/one", "Base directory for this skill: /s/two!"
        events = [tool("a", "Skill", {"skill": "one"}, msg="m0"), result("a", "Launching skill: one"),
                  user_text(one), tool("b", "Skill", {"skill": "two"}, msg="m0"),
                  result("b", "Launching skill: two"), user_text(two)]
        metrics, *_, navigation = self.analyse(events)
        self.assertEqual([len(one), len(two)], [load["bytes"] for load in navigation["loads"]])
        self.assertEqual(len(one) + len(two), metrics["skill_tool_bytes"])


def study_runs(directory: str, run_id: str) -> Path:
    return STUDY_RUNS / directory / f"{run_id}-worker.jsonl"


class StudyTranscriptsA2Test(unittest.TestCase):
    """A2's live figures (docs/a2-a8-study-harness-fixes-plan.md section 2)."""

    @unittest.skipUnless(study_runs("runs-r17", "S8-sonnet-1").exists(), "runs-r17 transcripts not found")
    def test_round16_s8_sonnet_temp_rereads_after_the_compaction(self) -> None:
        metrics = analyzer.analyse_run("S8-sonnet-1", STUDY_RUNS / "runs-r17")[0]
        self.assertGreaterEqual(metrics["temp_rereads_after_compaction"], 9)

    @unittest.skipUnless(study_runs("runs-r19", "S8-sonnet-1").exists(), "runs-r19 transcripts not found")
    def test_round18_s8_sonnet_rejected_batch_is_one_retry(self) -> None:
        self.assertEqual(2, analyzer.analyse_run("S8-sonnet-1", STUDY_RUNS / "runs-r19")[0]["retries"])

    @unittest.skipUnless(study_runs("runs-r18", "S1-sonnet-1").exists(), "runs-r18 transcripts not found")
    def test_round17_s1_sonnet_retries(self) -> None:
        self.assertEqual(5, analyzer.analyse_run("S1-sonnet-1", STUDY_RUNS / "runs-r18")[0]["retries"])


class StudyTranscriptsA5Test(unittest.TestCase):
    """A5's live figures (docs/a2-a8-study-harness-fixes-plan.md section 5)."""

    @unittest.skipUnless(study_runs("runs-r18", "S1-opus-1").exists(), "runs-r18 transcripts not found")
    def test_round17_s1_opus_api_retries_and_stalls(self) -> None:
        metrics, *_, clusters, _ = analyzer.analyse_run("S1-opus-1", STUDY_RUNS / "runs-r18")
        self.assertEqual((9, 21), (metrics["api_retries"], metrics["api_retry_delay_s"]))
        self.assertTrue(500 <= metrics["api_stall_s"] <= 540, metrics["api_stall_s"])
        self.assertEqual([4, 13, 14, 20], [c["before_step"] for c in clusters])
        self.assertEqual(9, sum(c["retries"] for c in clusters))


class StudyTranscriptsA7Test(unittest.TestCase):
    """A7's live figures (docs/a2-a8-study-harness-fixes-plan.md section 7)."""

    @unittest.skipUnless(study_runs("runs-r21", "S1-sonnet-1").exists(), "runs-r21 transcripts not found")
    def test_round20_s1_cells_make_no_unloaded_schema_calls(self) -> None:
        for run_id in ("S1-opus-1", "S1-sonnet-1"):
            with self.subTest(run_id):
                metrics = analyzer.analyse_run(run_id, STUDY_RUNS / "runs-r21")[0]
                self.assertEqual(0, metrics["unloaded_schema_calls"])

    @unittest.skipUnless(study_runs("runs-r19", "S8-sonnet-1").exists(), "runs-r19 transcripts not found")
    def test_round18_s8_sonnet_blind_calls(self) -> None:
        metrics = analyzer.analyse_run("S8-sonnet-1", STUDY_RUNS / "runs-r19")[0]
        self.assertEqual(26, metrics["unloaded_schema_calls"])

    @unittest.skipUnless(study_runs("runs-r19", "S5-sonnet-1").exists(), "runs-r19 transcripts not found")
    def test_round18_s5_sonnet_skill_tool_bytes(self) -> None:
        metrics = analyzer.analyse_run("S5-sonnet-1", STUDY_RUNS / "runs-r19")[0]
        self.assertEqual(22092, metrics["skill_tool_bytes"])


@unittest.skipUnless((ROUND13_RUNS / "S1-sonnet-1-worker.jsonl").exists(),
                     f"round-13 transcripts not found at {ROUND13_RUNS} (set MCP_STUDY_ROUND13_RUNS)")
class Round13TranscriptsTest(unittest.TestCase):
    """The numbers D50 measured by hand from round 13 (docs/d50-skill-navigation-plan.md, M-0 verify)."""

    @classmethod
    def setUpClass(cls) -> None:
        cls.temp_dir = tempfile.TemporaryDirectory()
        out = Path(cls.temp_dir.name)
        completed = subprocess.run([sys.executable, str(ANALYZER), str(ROUND13_RUNS), "--out", str(out)],
                                   text=True, capture_output=True, check=False)
        assert completed.returncode == 0, completed
        with (out / "metrics.csv").open(newline="") as stream:
            cls.rows = {row["run"]: row for row in csv.DictReader(stream)}
        with (out / "phases.csv").open(newline="") as stream:
            cls.phases = {(row["run"], row["phase"]): row for row in csv.DictReader(stream)}
        cls.navigation = json.loads((out / "navigation.json").read_text())

    @classmethod
    def tearDownClass(cls) -> None:
        cls.temp_dir.cleanup()

    def test_opus_reads_through_a_persisted_cd_are_counted(self) -> None:
        self.assertEqual("20", self.rows["S1-opus-1"]["skill_reads"])
        self.assertEqual(("0", "3", "3"), tuple(self.rows["S1-opus-1"][f"skill_greps_{s}"]
                                                for s in ("catalog", "skill", "file")))

    def test_sonnet_compactions_rereads_and_cache_read(self) -> None:
        row, navigation = self.rows["S1-sonnet-1"], self.navigation["S1-sonnet-1"]
        self.assertEqual([59, 118], [k["step"] for k in navigation["compactions"]])
        self.assertEqual("298", row["compaction_s"])
        self.assertEqual([63, 65, 69, 70], [r["step"] for r in navigation["rereads"]])
        self.assertEqual("4", row["rereads_after_compaction"])
        self.assertEqual("13529835", row["cache_read"])
        self.assertEqual(("246", "70854", "388686"), (row["input_tokens"], row["output_tokens"], row["cache_write"]))
        self.assertEqual(("36", "30", "8"), (row["skill_reads"], row["skill_msgs"], row["skill_loads"]))

    def test_constraints_phase_matches_table_e2(self) -> None:
        pick = ("span_start", "span_end", "skill_calls", "skill_loads", "msgs", "skill_bytes",
                "grep_catalog", "grep_skill", "grep_file", "rereads", "files")
        self.assertEqual(("32", "81", "22", "2", "17", "118009", "1", "3", "1", "4", "14"),
                         tuple(self.phases[("S1-sonnet-1", "mps-aspect-constraints")][k] for k in pick))
        self.assertEqual(("45", "63", "7", "0", "7", "58017", "0", "2", "1", "0", "14"),
                         tuple(self.phases[("S1-opus-1", "mps-aspect-constraints")][k] for k in pick))


if __name__ == "__main__":
    unittest.main()
