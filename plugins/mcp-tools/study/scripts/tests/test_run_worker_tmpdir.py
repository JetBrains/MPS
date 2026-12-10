"""run_worker.sh gives every worker its own TMPDIR (study defect A26); no MPS is contacted."""
from __future__ import annotations

import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

import test_check_open_projects as gate  # noqa: E402  (tests/ is on sys.path under discover)

SCRIPTS = Path(__file__).resolve().parents[1]

# The fake worker records the TMPDIR it was given and leaves a file in it, as a real worker would.
FAKE_WORKER = """#!/bin/sh
printf '%%s' "$TMPDIR" > %s
printf blueprint > "$TMPDIR/bp.json"
"""


class RunWorkerTmpdirTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.root = Path(os.path.realpath(self.temp_dir.name))
        self.study = self.root / "study"
        scripts = self.study / "scripts"
        scripts.mkdir(parents=True)
        shutil.copy2(SCRIPTS / "run_worker.sh", scripts / "run_worker.sh")
        shutil.copy2(SCRIPTS / "check_open_projects.py", scripts / "check_open_projects.py")
        (scripts / "tools_inventory.py").write_text(gate.FAKE_TOOLS_INVENTORY)
        (scripts / "check_user_agents.py").write_text("raise SystemExit(0)\n")
        (scripts / "project_reuse.py").write_text("raise SystemExit(0)\n")
        (scripts / "worker_mcp_config.py").write_text("print('/dev/null')\n")
        (scripts / "install_skills.py").write_text(gate.FAKE_INSTALL % str(self.root / "installer-invoked"))
        prompt = self.study / "scenarios" / "S18" / "worker_prompt.md"
        prompt.parent.mkdir(parents=True)
        prompt.write_text("stop")
        self.bin = self.root / "bin"
        self.bin.mkdir()
        self.seen_tmpdir = self.root / "worker-tmpdir"
        for cli in ("claude", "junie"):
            exe = self.bin / cli
            exe.write_text(FAKE_WORKER % self.seen_tmpdir)
            exe.chmod(0o755)
        self.project = self.root / "workspace" / "S18-sonnet-1"
        (self.project / ".mps").mkdir(parents=True)
        (self.project / ".mps" / "modules.xml").write_text(gate.EMPTY_MODULES_XML)
        self.listing = self.root / "listing.json"
        self.listing.write_text(gate.envelope(gate.record(self.project)))
        self.observer_tmp = self.root / "observer-tmp"
        self.observer_tmp.mkdir()
        self.runs = self.root / "runs"
        self.expected = self.observer_tmp / "mcp-study" / "S18-sonnet-1"

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def run_worker(self, harness: str = "claude", tmpdir: str | None = None) -> subprocess.CompletedProcess:
        env = os.environ.copy()
        for key in ("SKIP_SKILL_INSTALL", "ALLOW_SIBLING_PROJECTS", "MCP_CONFIG", "DISALLOWED_TOOLS"):
            env.pop(key, None)
        env.update({"STUDY": str(self.study), "RUNS": str(self.runs), "HOME": str(self.root),
                    "PATH": f"{self.bin}:{env['PATH']}", "MPS_MCP_URL": "http://fake/stream",
                    "WORKER_HARNESS": harness, "EFFORT": "low",
                    "TMPDIR": tmpdir if tmpdir is not None else str(self.observer_tmp),
                    "FAKE_LISTING": str(self.listing), "FAKE_CALLS": str(self.root / "calls.jsonl")})
        return subprocess.run(
            ["bash", str(self.study / "scripts" / "run_worker.sh"), "S18", "sonnet", "1", str(self.project)],
            env=env, text=True, capture_output=True, check=False,
        )

    def meta(self) -> dict:
        return json.loads((self.runs / "S18-sonnet-1.meta.json").read_text())

    def assert_isolated(self, result: subprocess.CompletedProcess) -> None:
        self.assertEqual(0, result.returncode, result)
        self.assertEqual(str(self.expected), self.seen_tmpdir.read_text())
        self.assertEqual(str(self.expected), self.meta()["workerTmpdir"])
        self.assertEqual("blueprint", (self.expected / "bp.json").read_text())  # left in place
        self.assertFalse((self.observer_tmp / "bp.json").exists())
        self.assertEqual(str(self.expected), json.loads(result.stdout.strip().splitlines()[-1])["workerTmpdir"])
        self.assertIn(f"{self.expected} — after the evaluation move it to {self.runs}/S18-sonnet-1-worker-tmp/",
                      result.stderr)

    def test_claude_worker_gets_a_fresh_per_run_tmpdir(self) -> None:
        self.assert_isolated(self.run_worker("claude"))

    def test_junie_worker_gets_the_same_per_run_tmpdir(self) -> None:
        self.assert_isolated(self.run_worker("junie"))

    def test_a_trailing_slash_on_the_observer_tmpdir_is_not_doubled(self) -> None:
        self.assert_isolated(self.run_worker(tmpdir=f"{self.observer_tmp}/"))

    def test_several_trailing_slashes_on_the_observer_tmpdir_are_all_stripped(self) -> None:
        self.assert_isolated(self.run_worker(tmpdir=f"{self.observer_tmp}//"))

    def test_an_existing_folder_refuses_the_run_before_any_side_effect(self) -> None:
        self.expected.mkdir(parents=True)
        (self.expected / "leftover.json").write_text("{}")
        result = self.run_worker()
        self.assertEqual(2, result.returncode, result)
        self.assertIn(f"worker temp folder already exists: {self.expected}", result.stderr)
        self.assertFalse(self.runs.exists())
        self.assertFalse(self.seen_tmpdir.exists())
        self.assertFalse((self.root / "installer-invoked").exists())
        self.assertEqual("{}", (self.expected / "leftover.json").read_text())

    def test_a_refused_gate_creates_no_folder(self) -> None:
        source = self.root / "src" / "other"
        (source / ".mps").mkdir(parents=True)
        (source / ".mps" / "modules.xml").write_text(gate.TWO_MODULES_XML)
        self.listing.write_text(gate.envelope(gate.record(self.project), gate.record(source)))
        result = self.run_worker()
        self.assertEqual(3, result.returncode, result)
        self.assertFalse(self.expected.exists())
        self.assertFalse(self.seen_tmpdir.exists())


if __name__ == "__main__":
    unittest.main()
