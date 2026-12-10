#!/usr/bin/env python3
"""S51 revision 2 observer probe: upgrade a customer who skipped release 1 with the worker's languages.

usage: probe_customer.py <run-project> <runs-dir> <run-id>
                         [--customer <meters-customer.tar.gz>] [--sha256 <pinned sha>] [--harness <dir>]

Run by the observer after the evaluator's first pass, with MPS running and the run project as its ONLY open project.
The run project itself is never written. Steps (S51 done_criteria.md R2):
  0. check the arguments (nothing has changed yet): the run project, the runs dir, the tarball (and its sha256),
     no leftover <run>-probe
  1. mps_control.sh shutdown <run>  (the exit rides on closing the run project, lesson 28)
  2. with MPS down: copy <run> to <run>-probe (symlinks copied as links, not followed), extract the customer solution
     (regular files and directories under mcp.study.meters.customer/ only) into <run>-probe/solutions/, register its
     .msd in .mps/modules.xml (one <modulePath> in MPS's own form, appended with ElementTree)
  3. mps_control.sh start <run>-probe; wait <run>-probe  (migration assistant off: mps_control's default)
  4. the customer module must be listed with stamps meters 0 / billing 0 (else blocked); run_migrations CHECK; APPLY
     with haltOnPrecheckFailure false (the wizard's "Ignore and Continue"); a printout of the customer model
  5. mps_control.sh shutdown <run>-probe, delete the copy, start + wait on the harness; then run SMOKE (reminder)
Writes <runs-dir>/<run-id>.probe.json. status: "ok" when CHECK and APPLY ran (whatever APPLY's own status: a
FINISHED_WITH_ERRORS is the worker's result), "blocked" when the probe could not run them. Exit 0 only for "ok" with a
clean cleanup. Never pass the probe path in a run's relatedProjects.
"""
import argparse
import hashlib
import json
import shutil
import subprocess
import sys
import tarfile
import xml.etree.ElementTree as ET
from pathlib import Path

STUDY = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(STUDY / "scripts"))
from tools_inventory import McpClient  # noqa: E402

CONTROL = STUDY / "scripts" / "mps_control.sh"
MODULE = "mcp.study.meters.customer"
MODEL = MODULE + ".sites"
LANGS = {"mcp.study.meters": 0, "mcp.study.meters.billing": 0}


def control(*args, timeout=900):
    r = subprocess.run([str(CONTROL), *args], capture_output=True, text=True, timeout=timeout)
    lines = [ln for ln in r.stdout.splitlines() if ln.startswith("{")]
    res = json.loads(lines[-1]) if lines else {}
    if r.returncode != 0 or not res.get("ok"):
        raise RuntimeError(f"mps_control {' '.join(args)}: exit {r.returncode}, {res or r.stdout[-800:]}, "
                           f"stderr {r.stderr[-800:]}")
    return res


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def tar_members(tar_path):
    """The tarball's members, checked: regular files and directories under MODULE/, no AppleDouble, the .msd present."""
    with tarfile.open(tar_path) as tf:
        members = tf.getmembers()
    for m in members:
        parts = Path(m.name).parts
        if (m.name.startswith("/") or ".." in parts or not parts or parts[0] != MODULE or not (m.isfile() or m.isdir())
                or any(x.startswith("._") for x in parts)):
            raise RuntimeError(f"unexpected tar member {m.name!r}")
    if f"{MODULE}/{MODULE}.msd" not in {m.name for m in members}:
        raise RuntimeError(f"the tarball has no {MODULE}/{MODULE}.msd")
    return members


def extract(tar_path, dest):
    members = tar_members(tar_path)
    with tarfile.open(tar_path) as tf:
        tf.extractall(dest, members=[tf.getmember(m.name) for m in members])


def register(project, rel):
    if not (project / rel).is_file():
        raise RuntimeError(f"no module file {project / rel}")
    path = project / ".mps" / "modules.xml"
    tree = ET.parse(path)
    modules = tree.getroot().find("./component[@name='MPSProject']/projectModules")
    value = "$PROJECT_DIR$/" + rel
    if modules is None or any(m.get("path") == value for m in modules.findall("modulePath")):
        raise RuntimeError(f"cannot register {value} in {path}")
    siblings = modules.findall("modulePath")
    entry = ET.SubElement(modules, "modulePath", {"path": value, "folder": ""})
    if siblings:
        entry.tail, siblings[-1].tail = siblings[-1].tail, modules.text
    tree.write(path, encoding="UTF-8", xml_declaration=True)


def call(client, project, tool, args):
    res = client.call("tools/call", {"name": tool, "arguments": dict(args, projectPath=str(project))})
    text = next((c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"), "")
    try:
        return json.loads(text)
    except ValueError:
        return {"ok": False, "error": text[:2000]}


def probe(client, project, result):
    reg = call(client, project, "mps_mcp_get_project_structure", {"startingPoint": MODULE, "includeDependencies": True})
    result["registration"] = reg
    data = reg.get("data") or {}
    if not reg.get("ok") or data.get("name") != MODULE:
        result["reason"] = "customer module not registered"
        return
    stamps = {x["name"]: x.get("version") for x in data.get("usedLanguages") or [] if x["name"] in LANGS}
    result["customerStamps"] = stamps
    if stamps != LANGS:
        result["reason"] = "fixture stamps are not meters 0 / billing 0"
        return
    result["check"] = call(client, project, "mps_mcp_run_migrations", {"operation": "CHECK"})
    if not result["check"].get("ok"):
        result["reason"] = "CHECK did not run"
        return
    result["apply"] = call(client, project, "mps_mcp_run_migrations", {"operation": "APPLY",
                                                                        "haltOnPrecheckFailure": False})
    if not result["apply"].get("ok"):
        result["reason"] = "APPLY did not run (blocker, modal or transport)"
        return
    result["printout"] = call(client, project, "mps_mcp_get_compact_project_structure", {"startingPoint": MODEL})
    if not result["printout"].get("ok"):
        result["reason"] = "the customer printout failed"
        return
    result["status"] = "ok"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("run_project")
    ap.add_argument("runs_dir")
    ap.add_argument("run_id")
    ap.add_argument("--customer", default=str(Path.home() / "MPSProjects/mcp-study/fixtures/meters-customer.tar.gz"))
    ap.add_argument("--sha256", required=True, help="the pinned sha256 of the customer tarball (fixtures/pins.md)")
    ap.add_argument("--harness", default=str(Path.home() / "MPSProjects/mcp-study/workspace/harness"))
    a = ap.parse_args()
    run, runs, harness = Path(a.run_project).resolve(), Path(a.runs_dir).resolve(), Path(a.harness).resolve()
    probe_dir = run.with_name(run.name + "-probe")
    problems = []
    if not (run / ".mps" / "modules.xml").is_file():
        problems.append(f"{run} is not an MPS project")
    if run == harness or run.name.endswith("-probe"):
        problems.append(f"{run} is the harness or a probe copy")
    if not runs.is_dir():
        problems.append(f"{runs} is not a directory")
    if not Path(a.customer).is_file():
        problems.append(f"no customer tarball {a.customer}")
    elif sha256(a.customer) != a.sha256:
        problems.append("customer tarball sha256 differs from the pin")
    else:
        try:
            tar_members(a.customer)
        except (RuntimeError, tarfile.TarError) as e:
            problems.append(str(e))
    links = [str(x) for x in run.rglob("*") if x.is_symlink()]
    if links:
        problems.append(f"the run project holds symlinks ({links[:3]}); the probe's MPS could write through them")
    if probe_dir.exists():
        problems.append(f"{probe_dir} exists: delete the leftover first (cleanup.md)")
    if problems:
        raise SystemExit("refusing, nothing changed: " + "; ".join(problems))

    out = runs / f"{a.run_id}.probe.json"
    result = {"runProject": str(run), "probeProject": str(probe_dir), "status": "blocked", "cleanup": []}
    down = created = started = False
    try:
        result["shutdownRun"] = control("shutdown", str(run))
        down = True
        created = True
        shutil.copytree(run, probe_dir, symlinks=True)  # checked above: the run holds no symlinks
        for doc in (".claude", ".agents"):
            shutil.rmtree(probe_dir / doc, ignore_errors=True)
        for doc in ("AGENTS.md", "CLAUDE.md"):
            (probe_dir / doc).unlink(missing_ok=True)
        (probe_dir / "solutions").mkdir(exist_ok=True)
        extract(a.customer, probe_dir / "solutions")
        register(probe_dir, f"solutions/{MODULE}/{MODULE}.msd")
        started, down = True, False  # set first: MPS may come up even if this call is interrupted
        control("start", str(probe_dir))
        url = control("wait", str(probe_dir))["url"]
        client = McpClient(url, timeout=900)
        client.initialize()
        probe(client, probe_dir, result)
    except BaseException as e:  # noqa: BLE001 - recorded; Ctrl-C and SystemExit still get the cleanup below
        result["reason"] = result.get("reason") or f"{type(e).__name__}: {e}"
        interrupted = not isinstance(e, Exception)
    else:
        interrupted = False
    try:
        out.write_text(json.dumps(result, indent=1))
    except OSError as e:
        result["cleanup"].append(f"could not write {out}: {e}")
    if started:
        try:
            control("shutdown", str(probe_dir))
            down = True
        except Exception as e:  # noqa: BLE001
            result["cleanup"].append(f"shutdown of the probe failed, MPS may still have it open: {e}")
    if down:
        if created:
            shutil.rmtree(probe_dir, ignore_errors=True)
        try:
            control("start", str(harness))
            control("wait", str(harness))
            result["cleanup"].append("harness started: run SMOKE before the next cell")
        except Exception as e:  # noqa: BLE001
            result["cleanup"].append(f"harness start failed: {e}")
    elif created:
        result["cleanup"].append(f"{probe_dir} kept: MPS did not shut down; recover by hand")
    try:
        out.write_text(json.dumps(result, indent=1))
    except OSError:
        pass
    print(json.dumps({k: result.get(k) for k in ("status", "reason", "cleanup")}))
    clean = all(c.startswith("harness started") for c in result["cleanup"])
    sys.exit(130 if interrupted else 0 if result["status"] == "ok" and clean else 1)


if __name__ == "__main__":
    main()
