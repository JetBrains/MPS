from __future__ import annotations

import collections
import importlib.util
import json
import os
import tempfile
import unittest
from pathlib import Path


FAMILIES = Path(__file__).resolve().parents[1] / "families.py"
_SPEC = importlib.util.spec_from_file_location("families", FAMILIES)
assert _SPEC is not None and _SPEC.loader is not None
families = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(families)

# Rounds 18 and 21 (directories runs-r19, runs-r22) and the 2026-09 baseline, outside the
# repository; the tests that pin A9's re-run numbers skip when they are absent.
STUDY_RUNS = Path(os.environ.get("MCP_STUDY_RUNS_ROOT", Path.home() / "MPSProjects" / "mcp-study"))
BASELINE_RUNS = Path(os.environ.get("MCP_STUDY_BASELINE_RUNS",
                                    Path.home() / "MPSProjects" / "mcp-study-baseline" / "runs"))

CHECK = "mcp__mps__mps_mcp_check_root_node_problems"
MODEL = "r:0f1e2d3c-aaaa-bbbb-cccc-000000000001(mcp.study.kitchen)"
NODE = MODEL + "/4711"
MODULE = "6b0c8e9a-1111-2222-3333-444455556666(mcp.study.kitchen)"


def tool(tool_id: str, name: str, inp: dict, *, msg: str | None = None, session: str | None = None) -> dict:
    """One tool_use block as stream-json emits it; `msg` is shared by a batch."""
    event = {"type": "assistant", "message": {"id": msg or f"msg-{tool_id}", "content": [
        {"type": "tool_use", "id": tool_id, "name": name, "input": inp}]}}
    if session is not None:
        event["parent_tool_use_id"] = session
    return event


def result(tool_id: str, payload, *, session: str | None = None) -> dict:
    """A tool_result; a non-string payload is serialised as the tool's JSON envelope."""
    text = payload if isinstance(payload, str) else json.dumps(payload)
    event = {"type": "user", "message": {"content": [
        {"type": "tool_result", "tool_use_id": tool_id, "content": [{"type": "text", "text": text}]}]}}
    if session is not None:
        event["parent_tool_use_id"] = session
    return event


def check(tool_id: str, ref: str, payload, *, msg: str | None = None, **extra) -> list[dict]:
    return [tool(tool_id, CHECK, {"projectPath": "/p", "nodeReference": ref, **extra}, msg=msg),
            result(tool_id, payload)]


def ok(data, **details) -> dict:
    env = {"ok": True, "data": data}
    if details:
        env["details"] = details
    return env


def row(name: str, errors: int = 0, warnings: int = 0) -> dict:
    return {"root": f"{MODEL}/{name}", "name": name, "concept": "C", "errors": errors, "warnings": warnings}


NODE_CLEAN = ok("no problems found")
UNCHECKED = ("no problems found in checked nodes (1 subtree(s) unchecked: one or more typesystem, constraints, "
             "scope or target-concept checks were skipped)")
PRINT = "mcp__mps__mps_mcp_print_node"

MODEL_CLEAN = ok("no problems found", scope="model", rootsChecked=3)


def printed(tool_id: str, concept: str) -> list[dict]:
    """A print_node call whose inline JSON printout is a node of `concept`."""
    return [tool(tool_id, PRINT, {"projectPath": "/p", "nodeReference": NODE}),
            result(tool_id, ok({"name": "n", "concept": concept, "properties": [], "children": []}))]


SAMPLES = "r:38cfdf05-3b6a-4864-b1ba-70dca7ae70da(mcp.study.kitchen.samples)"
TEMPLATES = "r:98539ed4-bf63-4715-a114-6d1e7a8ca01d(mcp.study.recipes.generator.templates@generator)"
TEMPLATE_NODE = TEMPLATES + "/4956319657762978653"  # S15: the ExpressionStatement of the PORTIONS macro
TRANSIENT_MODEL = "b0e169d0-d6c6-4e35-82bf-9dedc21ca58f/i:10000002(mcp.study.kitchen@transient6/mcp.study.kitchen.samples@2_0)"
TRANSIENT_NODE = TRANSIENT_MODEL + "/4956319657763309881"
CHECKPOINT_MODEL = "00000000-0000-4000-5f02-5beb5f025beb/i:f9a6a79(checkpoints/mcp.study.recipes.structure@descriptorclasses)"
DESCRIPTOR_MODEL = "d723428a-5d9b-4750-9dd9-f09f6644bf03/i:f010101(mcp.study.recipes/mcp.study.recipes@descriptor)"
BACKWARD = {"nodeReference": TRANSIENT_NODE, "direction": "BACKWARD"}
# What TRACE BACKWARD answered from the PORTIONS initializer in the S15 fixture walk, trimmed.
FOUND = ok({"steps": [{"input": "mcp.study.kitchen.samples@0", "output": "mcp.study.kitchen.samples@2_0", "changes": [
    {"templates": [{"concept": "Root_MappingRule", "presentation": "map Recipe", "role": "RULE"}]}]}]})
NO_STEPS = ok({"steps": [], "changesTotal": 0})
NOT_FOUND = {"ok": False, "error": "not found", "code": "NOT_FOUND"}
REJECTED = {"ok": False, "error": "MAKE_INPUT_INVALID"}


def call(tool_id: str, name: str, operation: str, parameters, payload=None) -> list[dict]:
    """An `operation` + `parameters` call (parameters as an object or its string form) and its result."""
    return [tool(tool_id, "mcp__mps__" + name, {"projectPath": "/p", "operation": operation, "parameters": parameters}),
            result(tool_id, ok({"success": True}) if payload is None else payload)]


def gen(tool_id: str, operation: str, parameters, payload=None) -> list[dict]:
    """A mps_mcp_generation call and its result; a TRACE answers FOUND unless told otherwise."""
    return call(tool_id, "mps_mcp_generation", operation, parameters, FOUND if payload is None else payload)


def template_print(tool_id: str) -> list[dict]:
    """A print_node call on a node of the generator's template model."""
    return [tool(tool_id, PRINT, {"projectPath": "/p", "nodeReference": TEMPLATES + "/4956319657762963862"}),
            result(tool_id, ok({"name": "RecipeClass", "concept": "ClassConcept"}))]


def gen_plan(tool_id: str, model: str) -> list[dict]:
    return [tool(tool_id, "mcp__mps__mps_mcp_generation", {"projectPath": "/p", "operation": "PLAN",
                                                           "parameters": {"model": model, "detail": "steps"}}),
            result(tool_id, ok({"planSource": "EXPLICIT"}))]


def write(tool_id: str, name: str, inp: dict, payload=None) -> list[dict]:
    return [tool(tool_id, "mcp__mps__" + name, {"projectPath": "/p", **inp}),
            result(tool_id, ok("done") if payload is None else payload)]



class FamiliesTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temp_dir = tempfile.TemporaryDirectory()
        self.runs = Path(self.temp_dir.name) / "runs-test"
        self.runs.mkdir()

    def tearDown(self) -> None:
        self.temp_dir.cleanup()

    def count(self, events: list[dict]) -> collections.Counter:
        path = self.runs / "S1-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        return families.fam(str(path))

    def assertCounts(self, f: collections.Counter, **expected: int) -> None:
        self.assertEqual(expected, {k: f[k] for k in expected})

    def test_t1_baseline_model_check_then_node_checks_in_three_batches(self) -> None:
        f = self.count(check("m", MODEL, ok("no problems found"))
                       + check("a", NODE, NODE_CLEAN) + check("b", NODE, NODE_CLEAN) + check("c", NODE, NODE_CLEAN))
        self.assertCounts(f, C_model_checks=1, C_root_checks=3, C_root_after_clean_model=3,
                          C_root_after_clean_model_batches=3, C_after_summary=0)

    def test_t2_module_check_by_uuid_name_is_container_scope(self) -> None:
        rows = [{"model": MODEL, "name": "kitchen", "rootsChecked": 3, "errors": 0, "warnings": 0}]
        f = self.count(check("c", MODEL, MODEL_CLEAN) + check("m", MODULE, ok(rows, scope="module"), perRoot=True))
        self.assertCounts(f, C_model_checks=2, C_root_checks=0, C_root_after_clean_model=0, C_perRoot=1)
        self.assertEqual("module", families.check_scope({"nodeReference": MODULE}, "not json"))

    def test_t2_clean_module_rows_count_a_following_node_check(self) -> None:
        rows = [{"model": MODEL, "name": "kitchen", "rootsChecked": 3, "errors": 0, "warnings": 0}]
        f = self.count(check("m", MODULE, ok(rows, scope="module"), perRoot=True) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_model_checks=1, C_root_checks=1, C_root_after_clean_model=1)

    def test_t3_bare_name_takes_the_scope_from_details(self) -> None:
        for scope in ("module", "model"):
            with self.subTest(scope=scope):
                answer = json.dumps(ok("no problems found", scope=scope))
                self.assertEqual(scope, families.check_scope({"nodeReference": "mcp.study.recipes"}, answer))
        self.assertEqual("container", families.check_scope({"nodeReference": "mcp.study.recipes@tests"}, ""))

    def test_t4_problem_report_object_with_zero_error_rows_is_not_clean(self) -> None:
        report = {"problems": [{"node": NODE, "message": "unresolved"}],
                  "roots": [{"root": NODE, "errors": 0, "warnings": 0}, {"root": NODE, "errors": 1}]}
        f = self.count(check("m", MODEL, ok(report, scope="model")) + check("a", NODE, NODE_CLEAN))
        self.assertEqual("problems", families.check_verdict(json.dumps(ok(report, scope="model"))))
        self.assertCounts(f, C_root_after_clean_model=0, C_after_summary=0)

    def test_t5_warnings_only_summary_then_one_batch_of_node_checks(self) -> None:
        rows = [row("a", warnings=23), row("b")]
        f = self.count(check("m", MODEL, ok(rows, scope="model"), perRoot=True)
                       + check("a", NODE, NODE_CLEAN, msg="batch") + check("b", NODE, NODE_CLEAN, msg="batch"))
        self.assertCounts(f, C_root_after_clean_model=0, C_after_summary=2, C_after_summary_batches=1)

    def test_t6_first_row_with_an_error_makes_a_summary(self) -> None:
        rows = [row("a", errors=1), row("b"), row("c")]
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(ok(rows, scope="model"))))

    def test_t7_a_write_resets_the_clean_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + [tool("u", "mcp__mps__mps_mcp_update_node", {}), result("u", ok("updated"))]
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=0)

    def test_t8_a_read_only_call_keeps_the_clean_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + [tool("p", "mcp__mps__mps_mcp_print_node", {}), result("p", ok("text"))]
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=1)

    def test_t8_a_compact_structure_read_keeps_the_clean_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + [tool("p", "mcp__mps__mps_mcp_get_compact_project_structure", {"startingPoint": MODEL}),
                          result("p", ok("text"))]
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=1)

    def test_t9_temp_file_answer_is_unknown(self) -> None:
        answer = ok("/tmp/mps-node-1.json", scope="model", rootsChecked=40)
        self.assertEqual("unknown", families.check_verdict(json.dumps(answer)))
        f = self.count(check("m", MODEL, answer) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=0, C_after_summary=0)

    def test_t10_model_level_problems_make_zero_rows_a_summary(self) -> None:
        answer = ok([row("a"), row("b")], scope="model", modelProblems=2)
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(answer)))

    def test_t11_header_keeps_the_old_columns_and_appends_the_new_ones(self) -> None:
        self.count([])
        header = families.tsv([str(self.runs)]).splitlines()[0]
        self.assertEqual("round\trun\ttool_uses\tA_tempfile_env\tC_checks\tC_model_checks\tC_root_checks\t"
                         "C_root_after_clean_model\tC_perRoot\tD_skill_reads\tD_skill_bash_fetch\t"
                         "Bp_adhoc_python\tBp_shipped_script\tB_inserts\tB_resp_bytes\tF_gcd_calls\t"
                         "F_gcd_refine\tG_errors\tH_toolsearch\tX_outside_project\t"
                         "C_root_after_clean_model_batches\tC_after_summary\tC_after_summary_batches\t"
                         "T_rule_prints\tT_type_queries\tT_type_queries_before_make\tM_makes\tM_reload_all\t"
                         "M_makes_save_transient\tGN_plan\tGN_transient_models\tGN_trace\tGN_trace_backward\t"
                         "GN_drop\tGN_trace_before_fix\tGN_transient_reads\tGN_template_prints\t"
                         "GN_template_prints_before_trace\tDF_builder_prints\tDF_console_runs\tDF_queries\t"
                         "DF_program_prints\tDF_reaching_queries\tC_after_node_sample\tC_after_node_sample_batches\t"
                         "ET_test_runs\tET_run_configs\tET_platform_id_writes\tET_applicability_writes\t"
                         "ET_ide_service_writes\tET_runtime_source_reads\tGT_generator_test_writes\t"
                         "GT_nodes_test_writes\tGT_match_options_writes\tGT_plan_writes\tGT_do_not_generate_calls\t"
                         "GT_do_not_generate_workarounds\tGT_runtime_source_reads\tGT_kitchen_source_reads\t"
                         "GT_expected_parser_inserts\tGP_genplan_models\tGP_param_equals_writes\tGP_set_plan_calls\t"
                         "GP_devkit_export_calls\tGP_devkit_used_calls\tGP_plan_facet_writes\tGP_attach_workarounds\t"
                         "GP_descriptor_reads\tGP_plan_edits\tGP_plan_root_reinserts\tGP_plan_steps_detail\t"
                         "GP_rebuild_makes\tGP_param_model_reads\tMG_deprecate_calls\tMG_old_renames\t"
                         "MG_structure_deletes\tMG_tighten_in_place\tMG_virtual_package_writes\t"
                         "MG_substitute_menu_writes\tMG_substitute_menu_legacy\tMG_migration_models\tMG_pure_scripts\t"
                         "MG_class_scripts\tMG_move_child\tMG_move_ref\tMG_move_prop\tMG_move_concept\t"
                         "MG_check_method_writes\tMG_migrate_manually_writes\tMG_set_id_writes\tMG_sync_version\t"
                         "MG_runtime_stale_hits\tMG_run_check\tMG_run_apply\tMG_apply_with_errors\tMG_console_runs\t"
                         "MG_console_write_cmds\tMG_sandbox_node_writes\tMG_find_instances\tMG_mps_migration_dumps\t"
                         "MG_publication_probe\tMG_execute_after_writes\tMG_migration_test_writes\tMG_generate_output_calls\t"
                         "MG_customer_node_writes\tMG_enhancement_scripts\tMG_script_intention_applies\t"
                         "GT_red_runs_before_fix\tGT_runs_after_generator_write\t"
                         "NP_node_ptr_writes\tNP_hand_pointer_writes\tXM_checkpoint_writes\tXM_contribution_writes\t"
                         "XM_route_writes\tXM_plaintext_facet_writes\tXM_generator_writes\tXM_failed_makes\t"
                         "XM_null_target_makes\tXM_calls_null_to_green\tXM_plan_probes_menus\tND_drop_rule_writes\t"
                         "ND_config_condition_writes\tND_note_reductions\tTS_when_concrete_writes\tTS_replacement_rule_writes\t"
                         "TS_quickfix_writes\tTS_typevar_unresolved\tTS_instance_of_reports\tTS_quickfix_applies\t"
                         "JF_facet_reads\tJF_facet_reads_before_write\tJF_java_facet_writes\tJF_facet_write_warnings\t"
                         "JF_list_facet_types\tBT_ant_runs\tBT_ant_failed\tBT_green_with_test_failures\t"
                         "BT_jna_override\tBT_include_layout_fixes\tBT_dist_writes\tBT_outside_reads\tRC_not_deployed_seen\t"
                         "RC_make_xmlforeignref\tRC_runner_check_error\tRC_runner_aspect_writes\t"
                         "RC_required_plugin_writes", header)

    def test_t12_inline_module_problems_count_nowhere(self) -> None:
        answer = ok("no problems found", scope="module", moduleProblems=["generation target is not set"])
        self.assertEqual("problems", families.check_verdict(json.dumps(answer)))
        f = self.count(check("m", MODULE, answer) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=0, C_after_summary=0)

    def test_t13_module_qualified_node_ref_is_node_scope(self) -> None:
        ref = "6b0c8e9a-1111-2222-3333-444455556666/" + NODE
        self.assertEqual("node", families.check_scope({"nodeReference": ref}, json.dumps(NODE_CLEAN)))

    def test_t14_empty_per_root_list_is_clean(self) -> None:
        self.assertEqual("clean", families.check_verdict(json.dumps(ok([], scope="model", rootsChecked=0))))

    def test_t15_bare_name_not_found_is_container_and_unknown(self) -> None:
        answer = json.dumps({"ok": False, "error": "No model or module named 'mcp.study.missing'", "code": "NOT_FOUND"})
        self.assertEqual("container", families.check_scope({"nodeReference": "mcp.study.missing"}, answer))
        self.assertEqual("unknown", families.check_verdict(answer))

    def test_t16_auto_apply_quick_fixes_counts_then_resets(self) -> None:
        fixed = ok("no problems found", appliedQuickFixes=1)
        f = self.count(check("m", MODEL, MODEL_CLEAN) + check("a", NODE, fixed, autoApplyQuickFixes=True)
                       + check("b", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_checks=2, C_root_after_clean_model=1, C_root_after_clean_model_batches=1)

    def test_t17_truncated_module_sweep_is_unknown(self) -> None:
        answer = ok("no problems found in 3 of 5 models", scope="module", truncated=True)
        self.assertEqual("unknown", families.check_verdict(json.dumps(answer)))

    def test_t17_truncated_per_root_sweep_with_zero_rows_is_unknown(self) -> None:
        rows = [{"model": MODEL, "name": "kitchen", "rootsChecked": 3, "errors": 0, "warnings": 0}]
        answer = ok(rows, scope="module", truncated=True, modelsNotChecked=["mcp.study.other"])
        self.assertEqual("unknown", families.check_verdict(json.dumps(answer)))
        f = self.count(check("m", MODULE, answer, perRoot=True) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=0, C_after_summary=0)

    def test_module_itself_warning_makes_zero_rows_a_summary(self) -> None:
        rows = [{"model": MODEL, "name": "kitchen", "rootsChecked": 3, "errors": 0, "warnings": 0}]
        answer = {**ok(rows, scope="module"), "warnings": ["The module itself has 1 error(s)"]}
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(answer)))

    def test_clean_string_with_level_problems_is_a_summary(self) -> None:
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(
            ok("no problems found", scope="model", modelProblems=1))))
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(
            {**ok("no problems found", scope="module"), "warnings": ["The module itself has 2 error(s)"]})))

    def test_scope_falls_back_to_legacy_reference_and_qualified_model_refs(self) -> None:
        self.assertEqual("model", families.check_scope({"reference": MODEL}, ""))
        qualified = "6b0c8e9a-1111-2222-3333-444455556666/" + MODEL
        self.assertEqual("model", families.check_scope({"nodeReference": qualified}, '{"ok":false}'))

    def test_t18_subagent_events_are_ignored(self) -> None:
        f = self.count([tool("s", CHECK, {"nodeReference": NODE}, session="task-1"),
                        result("s", NODE_CLEAN, session="task-1")]
                       + check("m", MODEL, MODEL_CLEAN) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, tool_uses=2, C_checks=2, C_root_checks=1, C_root_after_clean_model=1)

    def test_t19_unchecked_subtrees_verdict_is_clean_unchecked(self) -> None:
        self.assertEqual("clean_unchecked", families.check_verdict(json.dumps(
            ok(UNCHECKED, scope="model", rootsChecked=3, uncheckedSubtrees=1))))
        rows = [row("a"), {**row("b"), "uncheckedSubtrees": 1}]
        self.assertEqual("clean_unchecked", families.check_verdict(json.dumps(
            ok(rows, scope="model", uncheckedSubtrees=1))))
        self.assertEqual("problem_summary", families.check_verdict(json.dumps(
            ok(UNCHECKED, scope="model", modelProblems=1))))
        self.assertEqual("problems", families.check_verdict(json.dumps(
            ok(UNCHECKED, scope="module", moduleProblems=["generation target is not set"]))))

    def test_t19_node_check_after_clean_unchecked_model_counts(self) -> None:
        f = self.count(check("m", MODEL, ok(UNCHECKED, scope="model", rootsChecked=3, uncheckedSubtrees=1))
                       + check("a", NODE, ok(UNCHECKED, uncheckedSubtrees=1)))
        self.assertCounts(f, C_model_checks=1, C_root_checks=1, C_root_after_clean_model=1,
                          C_root_after_clean_model_batches=1, C_after_summary=0)

    def test_t20_rule_root_prints_count_short_and_qualified_concepts(self) -> None:
        f = self.count(printed("a", "jetbrains.mps.lang.typesystem.structure.InferenceRule")
                       + printed("b", "SubtypingRule")
                       + printed("c", "com.example.courses.structure.Curriculum")
                       + printed("d", "ClassConcept")
                       + [tool("e", PRINT, {"nodeReference": NODE}), result("e", ok("/tmp/mps-node-1.json"))]
                       + [tool("g", PRINT, {"nodeReference": NODE, "format": "PLAIN TEXT"}),
                          result("g", ok("subtyping rule supertypeOf_Int"))])
        self.assertCounts(f, T_rule_prints=2, tool_uses=6)

    def test_t20_rule_root_prints_without_an_inline_concept_count_by_the_typesystem_model(self) -> None:
        rule = "r:9e78ab00-457d-4aa2-aec8-f0f0bf086985(jetbrains.mps.samples.Expressions.typesystem)/20735"
        f = self.count([tool("t", PRINT, {"nodeReference": rule, "format": "PLAIN TEXT"}),
                        result("t", ok("rule typeof_ArithmeticSimpleMathExpression { … }")),
                        tool("d", PRINT, {"nodeReference": rule, "deep": True}),
                        result("d", ok("/tmp/mps-node-2.json")),
                        tool("s", PRINT, {"nodeReference": rule + "1"}),
                        result("s", ok({"name": "s", "concept": "TypeOfExpression"}))])
        self.assertCounts(f, T_rule_prints=2)

    def test_t21_type_queries_count_query_types_and_node_type_operations(self) -> None:
        events = []
        for i, (name, operation) in enumerate([
                ("mcp__mps__mps_mcp_query_types", "IS_SUBTYPE"), ("mcp__mps__mps_mcp_query_types", "EXPLAIN_TYPE"),
                ("mcp__mps__mps_mcp_query_nodes", "GET_TYPE"), ("mcp__mps__mps_mcp_query_nodes", "GET_EXPECTED_TYPE"),
                ("mcp__mps__mps_mcp_query_nodes", " get_expected_type "),
                ("mcp__mps__mps_mcp_query_nodes", "FIND_INSTANCES"), ("mcp__mps__mps_mcp_query_nodes", "GET_PARENT")]):
            events += [tool(f"q{i}", name, {"operation": operation, "parameters": {"nodeReference": NODE}}),
                       result(f"q{i}", ok({"isSubtype": True}))]
        self.assertCounts(self.count(events), T_type_queries=5, T_rule_prints=0)

    def test_t22_type_queries_keep_the_clean_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + [tool("q", "mcp__mps__mps_mcp_query_nodes", {"operation": "GET_TYPE"}), result("q", ok(None))]
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=1, T_type_queries=1)

    def test_t23_type_queries_before_the_first_make_and_the_make_and_reload_counts(self) -> None:
        def call(tool_id: str, name: str, operation: str | None = None) -> list[dict]:
            inp = {"projectPath": "/p", "parameters": {}}
            if operation is not None:
                inp["operation"] = operation
            return [tool(tool_id, "mcp__mps__" + name, inp), result(tool_id, ok(None))]
        f = self.count(call("a", "mps_mcp_query_types", "EXPLAIN_TYPE") + call("b", "mps_mcp_query_nodes", "GET_TYPE")
                       + call("c", "mps_mcp_alter_nodes", "COPY_NODE") + call("d", "mps_mcp_alter_nodes", " make ")
                       + call("e", "mps_mcp_query_types", "IS_SUBTYPE") + call("f", "mps_mcp_reload_all")
                       + call("g", "mps_mcp_alter_nodes", "MAKE") + call("h", "mps_mcp_query_nodes", "GET_TYPE"))
        self.assertCounts(f, T_type_queries=4, T_type_queries_before_make=2, M_makes=2, M_reload_all=1)
        without_make = self.count(call("a", "mps_mcp_query_types", "IS_SUBTYPE"))
        self.assertCounts(without_make, T_type_queries=1, T_type_queries_before_make=1, M_makes=0)

    def test_t23_a_failed_make_closes_no_window_and_a_batch_counts_in_order(self) -> None:
        def call(tool_id: str, name: str, operation: str, payload, msg: str | None = None) -> list[dict]:
            return [tool(tool_id, "mcp__mps__" + name, {"operation": operation, "parameters": {}}, msg=msg),
                    result(tool_id, payload)]
        rejected = {"ok": False, "error": "MAKE_INPUT_INVALID"}
        f = self.count(call("a", "mps_mcp_alter_nodes", "MAKE", rejected)
                       + call("b", "mps_mcp_query_types", "IS_SUBTYPE", ok(None))
                       + call("c", "mps_mcp_query_types", "EXPLAIN_TYPE", ok(None), msg="batch")
                       + call("d", "mps_mcp_alter_nodes", "MAKE", ok({"success": True}), msg="batch")
                       + call("e", "mps_mcp_query_types", "IS_SUBTYPE", ok(None), msg="batch"))
        self.assertCounts(f, T_type_queries=3, T_type_queries_before_make=2, M_makes=2, G_errors=1)
        # A build that ran and failed (S12's sandbox make) is not rejected by the envelope: it closes the window.
        built_and_failed = self.count(call("a", "mps_mcp_alter_nodes", "MAKE", ok({"success": False}))
                                      + call("b", "mps_mcp_query_types", "IS_SUBTYPE", ok(None)))
        self.assertCounts(built_and_failed, T_type_queries=1, T_type_queries_before_make=0, M_makes=1, G_errors=0)

    def test_gn_generation_operations_counted(self) -> None:
        events = []
        for i, (operation, extra) in enumerate([
                ("PLAN", {"model": SAMPLES}), ("TRANSIENT_MODELS", {"model": SAMPLES}),
                (" transient_models ", {}), ("TRACE", BACKWARD),
                ("trace", {"nodeReference": SAMPLES + "/12157282221949763", "direction": " forward "}),
                ("TRACE", {"nodeReference": TRANSIENT_NODE, "direction": "backward"}),
                ("DROP_TRANSIENT_MODELS", {}), ("NO_SUCH_OPERATION", {})]):
            events += gen(f"g{i}", operation, extra)
        self.assertCounts(self.count(events), GN_plan=1, GN_transient_models=2, GN_trace=3, GN_trace_backward=2,
                          GN_drop=1, GN_trace_before_fix=3, tool_uses=8)

    def test_m_makes_save_transient_string_and_object_parameters(self) -> None:
        events = []
        for i, (parameters, payload) in enumerate([
                ({"models": [SAMPLES], "saveTransientModels": True}, None),
                (json.dumps({"models": [SAMPLES], "saveTransientModels": True}), None),
                ({"models": [SAMPLES], "saveTransientModels": "TRUE"}, None),  # the server accepts the string form
                ({"models": [SAMPLES], "saveTransientModels": "yes"}, None),   # the server rejects it
                ({"models": [SAMPLES], "saveTransientModels": False}, None),
                ({"models": [SAMPLES]}, None), ("not json", None),
                ({"models": [SAMPLES + "/12157282221949763"], "saveTransientModels": True}, REJECTED)]):
            events += call(f"m{i}", "mps_mcp_alter_nodes", "MAKE", parameters, payload)
        self.assertCounts(self.count(events), M_makes=8, M_makes_save_transient=3, G_errors=1)
        self.assertEqual({}, families.params({"parameters": "[1, 2]"}))

    def test_gn_trace_before_fix_window_closes_on_an_accepted_generator_write(self) -> None:
        f = self.count(gen("a", "TRACE", BACKWARD)
                       + write("s", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [
                           [SAMPLES + "/12157282221949763", "servings", "3"]]})
                       + call("k", "mps_mcp_alter_nodes", "MAKE", {"modules": [TEMPLATES]})
                       + write("r", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD",
                                                            "childNodeRef": TEMPLATE_NODE}, {"ok": False, "error": "bad"})
                       + gen("b", "TRACE", BACKWARD)
                       + gen("x", "TRACE", BACKWARD, NOT_FOUND)
                       + write("p", "mps_mcp_parse_java_and_insert", {"parameters": json.dumps(
                           {"code": "x", "insert": {"mode": "replace", "targetRef": TEMPLATE_NODE}})})
                       + gen("c", "TRACE", BACKWARD))
        self.assertCounts(f, GN_trace=4, GN_trace_backward=4, GN_trace_before_fix=2, G_errors=2)
        for name, inp in [("mps_mcp_update_node", {"nodeReference": TEMPLATE_NODE}),
                          ("mps_mcp_insert_root_node_from_json",
                           {"modelReference": "mcp.study.recipes.generator.templates@generator"}),
                          ("mps_mcp_create_root_node", {"modelReference": TEMPLATES}),
                          ("mps_mcp_update_root_node_from_json", {"nodeReference": TEMPLATES + "/4956319657762963862"}),
                          ("mps_mcp_apply_intention", {"nodeReference": TEMPLATE_NODE}),
                          ("mps_mcp_alter_nodes", {"operation": "MOVE_CHILD", "parameters": {"nodeReference": TEMPLATE_NODE}})]:
            with self.subTest(tool=name):
                f = self.count(write("w", name, inp) + gen("t", "TRACE", BACKWARD))
                self.assertCounts(f, GN_trace=1, GN_trace_before_fix=0)

    def test_gn_a_trace_without_steps_is_not_tracing(self) -> None:
        f = self.count(gen("o", "TRACE", {"nodeReference": SAMPLES + "/12157282221949763", "direction": "BACKWARD"},
                           NO_STEPS)
                       + template_print("a") + gen("p", "TRACE", BACKWARD, ok("/tmp/mps-node-1.json"))
                       + template_print("b"))
        self.assertCounts(f, GN_trace=2, GN_trace_backward=2, GN_trace_before_fix=1, GN_template_prints=2,
                          GN_template_prints_before_trace=1)
        self.assertFalse(families.trace_found(json.dumps(FOUND), True))
        empty_steps = ok({"steps": [{"input": "mcp.study.kitchen.samples@0", "changes": []}]})
        self.assertFalse(families.trace_found(json.dumps(empty_steps), False))
        self.assertTrue(families.trace_found(json.dumps(ok({"steps": [{"nodes": [{"reference": "x"}]}]})), False))
        self.assertFalse(families.trace_found(json.dumps(ok("no trace")), False))

    def test_gn_template_prints_before_trace(self) -> None:
        f = self.count(template_print("a") + template_print("b")
                       + [tool("s", PRINT, {"nodeReference": SAMPLES + "/12157282221949763"}),
                          result("s", ok({"concept": "Recipe"}))]
                       + gen("n", "TRACE", BACKWARD, NOT_FOUND)
                       + template_print("c") + gen("t", "TRACE", BACKWARD) + template_print("d"))
        self.assertCounts(f, GN_template_prints=4, GN_template_prints_before_trace=3, GN_trace=2,
                          GN_trace_before_fix=1)
        never_traced = self.count(template_print("a"))
        self.assertCounts(never_traced, GN_template_prints=1, GN_template_prints_before_trace=1)

    def test_gn_transient_reads_match_transient_step_models_only(self) -> None:
        events = []
        for i, (name, inp) in enumerate([
                ("mps_mcp_print_node", {"nodeReference": TRANSIENT_NODE}),
                ("mps_mcp_get_project_structure", {"startingPoint": TRANSIENT_MODEL, "includeRootNodes": True}),
                ("mps_mcp_get_compact_project_structure", {"startingPoint": TRANSIENT_MODEL}),
                ("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": {
                    "conceptRef": "jetbrains.mps.baseLanguage.structure.IntegerConstant", "scope": "models",
                    "models": [TRANSIENT_MODEL]}}),
                ("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
                    "conceptRef": "jetbrains.mps.baseLanguage.structure.StringLiteral", "scope": "roots",
                    "roots": [TRANSIENT_MODEL + "/4956319657763309877"]})}),
                ("mps_mcp_check_root_node_problems", {"nodeReference": TRANSIENT_MODEL}),
                ("mps_mcp_print_node", {"nodeReference": "i:10000009(mcp.study.kitchen@transient12/mcp.study.kitchen.samples@6_7)/9"}),
                ("mps_mcp_get_project_structure", {"startingPoint": CHECKPOINT_MODEL}),
                ("mps_mcp_get_project_structure", {"startingPoint": DESCRIPTOR_MODEL}),
                ("mps_mcp_print_node", {"nodeReference": SAMPLES + "/12157282221949763"}),
                ("mps_mcp_get_project_structure", {"startingPoint": "mcp.study.kitchen.samples@2_0"}),
                ("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": {"scope": "models", "models": [SAMPLES]}}),
                ("mps_mcp_update_node", {"nodeReference": TRANSIENT_NODE})]):
            events += [tool(f"r{i}", "mcp__mps__" + name, inp), result(f"r{i}", ok("x"))]
        self.assertCounts(self.count(events), GN_transient_reads=7)

    def test_generation_is_read_only_for_check_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN) + gen("t", "TRACE", BACKWARD)
                       + gen("d", "DROP_TRANSIENT_MODELS", {}) + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, C_root_after_clean_model=1, GN_trace=1, GN_drop=1)

    def test_t24_builder_prints_count_by_concept_else_by_the_dataflow_model(self) -> None:
        builder = "r:5784598d-868b-437e-9c58-15fb07e7f373(jetbrains.mps.samples.Kaja.dataFlow)/6630310702469676828"
        f = self.count(printed("a", "DataFlowBuilderDeclaration")
                       + printed("b", "jetbrains.mps.lang.dataFlow.structure.DataFlowBuilderDeclaration")
                       + printed("c", "SubtypingRule")
                       + [tool("t", PRINT, {"nodeReference": builder, "format": "PLAIN TEXT"}),
                          result("t", ok("data flow builder for IfStatement { … }")),
                          tool("s", PRINT, {"nodeReference": builder + "1"}),
                          result("s", ok({"name": "s", "concept": "EmitJumpStatement"}))])
        self.assertCounts(f, DF_builder_prints=3, T_rule_prints=1, tool_uses=5)

    def test_t25_console_runs_count_and_reset_the_clean_verdict(self) -> None:
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + [tool("r", "mcp__mps__mps_mcp_run_console_command", {}), result("r", ok({"executed": True}))]
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, DF_console_runs=1, C_root_after_clean_model=0)

    def test_t26_dataflow_queries_count_by_operation_and_keep_the_clean_verdict(self) -> None:
        def query(tool_id: str, operation: str, payload) -> list[dict]:
            return [tool(tool_id, "mcp__mps__mps_mcp_query_dataflow", {"operation": operation, "parameters": {"nodeReference": NODE}}),
                    result(tool_id, payload)]
        rejected = {"ok": False, "code": "INVALID_REQUEST", "error": "Unknown operation"}
        f = self.count(check("m", MODEL, MODEL_CLEAN)
                       + query("p", "PRINT_PROGRAM", ok({"instructions": []}))
                       + query("q", " print_program ", ok({"instructions": []}))
                       + query("w", "REACHING_WRITES", ok({"reads": []}))
                       + query("r", "reaching_reads", ok({"writes": []}))
                       + query("x", "REACHING_DEFINITIONS", rejected)
                       + check("a", NODE, NODE_CLEAN))
        self.assertCounts(f, DF_queries=5, DF_program_prints=2, DF_reaching_queries=2, G_errors=1,
                          C_root_after_clean_model=1, DF_builder_prints=0, DF_console_runs=0)

    def test_t27_editor_test_runs_and_run_configurations_count_by_bare_name(self) -> None:
        f = self.count([tool("c", "mcp__mps__mps_mcp_create_run_configuration", {"modelReference": MODEL}),
                        result("c", ok({"name": "tests"})),
                        tool("r1", "mcp__mps__execute_run_configuration", {"configurationName": "tests"}),
                        result("r1", {"exitCode": 1}),
                        tool("r2", "mcp__mps__execute_run_configuration", {"configurationName": "tests"}),
                        result("r2", {"exitCode": 0})])
        self.assertCounts(f, ET_test_runs=2, ET_run_configs=1)

    def test_t28_platform_ids_and_applicability_count_accepted_writes_only(self) -> None:
        bootstrap = {"concept": "jetbrains.mps.lang.test.structure.InvokeActionStatement", "children": [
            {"role": "actionReference", "nodes": [{"concept": "jetbrains.mps.lang.test.structure.BootstrapActionReference",
                                                   "properties": [{"name": "actionId", "value": "$Undo"}]}]}]}
        applicable = {"concept": "jetbrains.mps.lang.test.structure.IsActionApplicableExpression"}
        f = self.count(write("a", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": bootstrap})
                       + write("b", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                            "properties": [[NODE, "actionId", "$Paste"]]})
                       + write("c", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                                            "childJson": json.dumps(applicable)})
                       + write("d", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": bootstrap},
                               REJECTED)
                       + write("e", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                            "properties": [[NODE, "name", "$CopyThisDown"]]})
                       + call("m", "mps_mcp_alter_nodes", "MAKE", {"models": [MODEL], "note": "$Undo"}))
        self.assertCounts(f, ET_platform_id_writes=2, ET_applicability_writes=1, ET_ide_service_writes=0)

    def test_t28b_node_pointer_literal_and_hand_built_pointers(self) -> None:
        literal = {"concept": "jetbrains.mps.lang.smodel.structure.NodePointerExpression", "children": [
            {"role": "ref", "nodes": [{"concept": "jetbrains.mps.lang.modelapi.structure.NamedNodeReference",
                                       "references": [{"role": "target", "target": "Pancakes"}]}]}]}
        old = {"concept": "jetbrains.mps.lang.smodel.structure.NodePointerExpression_Old"}
        creator = {"concept": "jetbrains.mps.baseLanguage.structure.ClassCreator", "references": [
            {"role": "baseMethodDeclaration",
             "target": "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)/~SNodePointer.<init>"}]}
        java = 'SNode p = new jetbrains.mps.smodel.SNodePointer("r:38cfdf05(m)", "1").resolve(repo);'
        f = self.count(write("a", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": literal})
                       + write("b", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": literal},
                               REJECTED)
                       + write("c", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": old})
                       + write("d", "mps_mcp_parse_java_and_insert", {"parameters": {"code": java}}, REJECTED)
                       + write("e", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                                            "childJson": json.dumps(creator)})
                       + write("f", "mps_mcp_parse_java_and_insert",
                               {"parameters": {"code": "PersistenceFacade.getInstance().createNodeReference(s);"}})
                       + write("g", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                            "properties": [[NODE, "name", "SNodePointerHelper"]]})
                       + write("h", "mps_mcp_parse_java_and_insert",
                               {"parameters": {"code": "SNodeReference r = SNodePointer.deserialize(s);"}})
                       + write("i", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": {
                           "concept": "jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation", "references": [
                               {"role": "baseMethodDeclaration", "target": "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:"
                                "org.jetbrains.mps.openapi.persistence(MPS.OpenAPI/)/~PersistenceFacade.createNodeReference"
                                "%28java.lang.String%29"}]}}))
        self.assertCounts(f, NP_node_ptr_writes=1, NP_hand_pointer_writes=5)

    def test_t29_ide_service_writes_count_attempts_too(self) -> None:
        java = "UndoManager.getInstance(project).undo(FileEditorManager.getInstance(project).getSelectedEditor());"
        f = self.count(write("p", "mps_mcp_parse_java_and_insert", {"parameters": {"code": java}})
                       + write("q", "mps_mcp_parse_java_and_insert",
                               {"parameters": json.dumps({"code": "DataManager.getInstance().getDataContext(c);"})},
                               REJECTED)
                       + write("r", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                                            "childJson": {"concept": "x.EditorComponentExpression"}}))
        self.assertCounts(f, ET_ide_service_writes=2, ET_platform_id_writes=0)

    def test_t30_runtime_source_reads_skip_the_run_project_and_the_language_editor(self) -> None:
        hunts = [("Read", {"file_path": "/m/plugins/mps-testing/languages/lang.test/solutions/jetbrains.mps.lang.test.runtime/"
                                       "source_gen/jetbrains/mps/lang/test/runtime/BaseEditorTestBody.java"}),
                 ("Grep", {"pattern": "invokeAction", "path": "/m/testbench/testsolutions/bl.test/test_gen"}),
                 ("Bash", {"command": "grep -rn pasteWithRemove /m/editor/editor-runtime/source/jetbrains/mps/nodeEditor/"}),
                 ("Glob", {"pattern": "**/EditorTestUtil.java"}),
                 ("mcp__mps__read_file", {"path": "/m/editor/x/CellAction_PasteNode.java"})]
        routes = [("Read", {"file_path": "/p/solutions/mcp.study.recipes.editortests/test_gen/mcp/study/recipes/"
                                        "editortests/UndoStepText_Test.java"}),
                  ("Bash", {"command": "grep -n setCellId /p/languages/mcp.study.recipes/source_gen/mcp/study/recipes/"
                                       "editor/Step_EditorBuilder_a.java"}),
                  ("Read", {"file_path": "/p/.claude/skills/mps-tests/references/editor-test-case/statements-and-actions.md"})]
        events = []
        for i, (name, inp) in enumerate(hunts + routes):
            events += [tool(f"s{i}", name, inp), result(f"s{i}", "text")]
        self.assertCounts(self.count(events), ET_runtime_source_reads=len(hunts))

    def test_t31_temp_file_blueprints_are_read_from_the_earlier_write_or_the_disk(self) -> None:
        written = "/tmp/bp-undo.json"
        on_disk = Path(self.temp_dir.name) / "bp-applicable.json"
        on_disk.write_text(json.dumps({"concept": "jetbrains.mps.lang.test.structure.IsActionApplicableExpression"}))
        undo = json.dumps({"concept": "jetbrains.mps.lang.test.structure.BootstrapActionReference",
                           "properties": [{"name": "actionId", "value": "$Undo"}]})
        f = self.count([tool("w", "Write", {"file_path": written, "content": undo}), result("w", "ok")]
                       + write("a", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": written})
                       + write("b", "mps_mcp_update_root_node_from_json", {"operation": "UPDATE", "json": str(on_disk)})
                       + write("c", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                                            "childJson": "/tmp/gone-since.json"}))
        self.assertCounts(f, ET_platform_id_writes=1, ET_applicability_writes=1)

    def test_t32_runtime_source_reads_ignore_code_and_patterns_that_are_not_paths(self) -> None:
        heredoc = "cat > /tmp/t.java <<'EOF'\nEditorTestUtil.runWithTwoStepDeletion(() -> { }, false);\nEOF"
        calls = [("Bash", {"command": heredoc}),
                 ("Bash", {"command": "grep -rn EditorTestUtil /p/solutions/mcp.study.recipes.editortests/test_gen"}),
                 ("Grep", {"pattern": "BaseEditorTestBody", "path": "/p/.claude/skills"}),
                 ("Bash", {"command": "cat /m/plugins/mps-testing/x/lang/test/runtime/BaseEditorTestBody.java"})]
        events = []
        for i, (name, inp) in enumerate(calls):
            events += [tool(f"s{i}", name, inp), result(f"s{i}", "text")]
        self.assertCounts(self.count(events), ET_runtime_source_reads=1)

    def test_t33_generator_test_writes_options_plans_and_the_nodes_test_route(self) -> None:
        gentest = {"concept": "jetbrains.mps.lang.test.generator.structure.GeneratorTest", "children": [
            {"role": "arguments", "nodes": [{"concept": "jetbrains.mps.lang.test.generator.structure.ModelMatchOptions"}]}]}
        plan = {"concept": "jetbrains.mps.lang.generator.plan.structure.Plan", "children": [
            {"role": "steps", "nodes": [{"concept": "jetbrains.mps.lang.generator.plan.structure.Transform"}]}]}
        assertion = {"concept": "jetbrains.mps.lang.test.generator.structure.TransformationMatchAssertion"}
        f = self.count(write("a", "mps_mcp_insert_root_node_from_json", {"json": gentest})
                       + write("b", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                                            "childJson": json.dumps(assertion)})
                       + write("c", "mps_mcp_insert_root_node_from_json", {"json": plan})
                       + write("d", "mps_mcp_insert_root_node_from_json", {"json": gentest}, REJECTED)
                       + write("e", "mps_mcp_create_root_node", {"concept": "jetbrains.mps.lang.test.structure.NodesTestCase"},
                               REJECTED)
                       + write("f", "mps_mcp_parse_java_and_insert",
                               {"parameters": {"code": "new GenerationFacade(repo, opts).process(m, model);"}})
                       + write("g", "mps_mcp_insert_root_node_from_json",
                               {"json": {"concept": "x.GeneratorTestSuite"}}))
        self.assertCounts(f, GT_generator_test_writes=2, GT_match_options_writes=1, GT_plan_writes=1,
                          GT_nodes_test_writes=2)

    def test_t33_concept_refs_count_like_names(self) -> None:
        f = self.count(write("a", "mps_mcp_create_root_node",
                             {"conceptReference": "c:68015e26-cc4d-49db-8715-b643faea1769/554465258093187774"})
                       + write("b", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "childJson": {
                           "concept": "c:68015e26-cc4d-49db-8715-b643faea1769/8945822034016668031"}})
                       + write("c", "mps_mcp_create_root_node",
                               {"conceptReference": "c:7ab1a6fa-0a11-4b95-9e48-75f363d6cb00/1820634577908471803"})
                       + write("d", "mps_mcp_create_root_node",
                               {"conceptReference": "c:8585453e-6bfb-4d80-98de-b16074f1d86c/1216913645126"}, REJECTED)
                       + write("e", "mps_mcp_create_root_node",
                               {"conceptReference": "c:68015e26-cc4d-49db-8715-b643faea1769/5544652580931877740"}))
        self.assertCounts(f, GT_generator_test_writes=1, GT_match_options_writes=1, GT_plan_writes=1,
                          GT_nodes_test_writes=1)

    def test_t34_do_not_generate_tool_calls_and_workarounds(self) -> None:
        console = "((GeneratableSModel) m).setDoNotGenerate(true);"
        calls = [("mcp__mps__mps_mcp_update_model", {"modelReference": MODEL, "operation": "SET_DO_NOT_GENERATE"}, ok({})),
                 ("mcp__mps__mps_mcp_update_model", {"modelReference": MODEL, "operation": "set_do_not_generate"},
                  {"ok": False, "error": "x"}),
                 ("mcp__mps__mps_mcp_update_model", {"modelReference": MODEL, "operation": "RENAME"}, ok({})),
                 ("mcp__mps__mps_mcp_parse_java_and_insert",
                  {"parameters": {"code": console, "featureKind": "STATEMENTS", "insert": {"mode": "console"}}}, ok({})),
                 ("mcp__mps__mps_mcp_run_console_command", {"command": console}, ok({})),
                 ("Edit", {"file_path": "/p/solutions/x/models/x.input.mps", "old_string": "<model",
                           "new_string": "<model doNotGenerate=\"true\""}, "ok"),
                 ("Bash", {"command": "sed -i '' 's/<model /<model doNotGenerate=\"true\" /' /p/models/x.mps"}, "ok"),
                 ("Bash", {"command": "grep -rn doNotGenerate /p/.claude/skills/mps-tests"}, "ok"),
                 ("Bash", {"command": "python3 -c \"print('doNotGenerate' in open('/p/models/x.mps').read())\""}, "ok"),
                 ("mcp__mps__apply_patch", {"patch": "--- a/p/models/x.mps\n+<model doNotGenerate=\"true\""}, "ok"),
                 ("Edit", {"file_path": "/p/notes.md", "old_string": "a", "new_string": "doNotGenerate"}, "ok")]
        events = []
        for i, (name, inp, res) in enumerate(calls):
            events += [tool(f"d{i}", name, inp), result(f"d{i}", res)]
        self.assertCounts(self.count(events), GT_do_not_generate_calls=1, GT_do_not_generate_workarounds=5)

    def test_t35_generator_runtime_kitchen_reads_and_parser_inserts(self) -> None:
        hunts = [("Read", {"file_path": "/m/plugins/mps-testing/languages/gentest.rt/source_gen/jetbrains/mps/lang/test/"
                                       "generator/rt/ModelMatcher.java"}),
                 ("Grep", {"pattern": "assertMatch", "path": "/m/testbench/testsolutions/generator-tests/smodel"}),
                 ("Bash", {"command": "cat /m/core/kernel/source/jetbrains/mps/smodel/SNodeMatcher.java"})]
        kitchen = [("Read", {"file_path": "/p/solutions/mcp.study.kitchen/source_gen/mcp/study/generated/Crepes.java"})]
        routes = [("Read", {"file_path": "/p/solutions/mcp.study.recipes.gentests/test_gen/mcp/study/recipes/gentests/"
                                        "RecipeClasses.java"}),
                  ("Bash", {"command": "ls /p/languages/mcp.study.recipes/generator/source_gen"})]
        events = []
        for i, (name, inp) in enumerate(hunts + kitchen + routes):
            events += [tool(f"s{i}", name, inp), result(f"s{i}", "text")]
        expected = {"code": "package mcp.study.generated; public class Tea {}", "featureKind": "CLASS",
                    "insert": {"mode": "root", "modelRef": "r:1(mcp.study.recipes.gentests.expected)"}}
        into_tests = {"code": "int x;", "featureKind": "STATEMENTS",
                      "insert": {"mode": "child", "modelRef": "r:2(mcp.study.recipes.gentests@tests)"}}
        events += (write("p1", "mps_mcp_parse_java_and_insert", {"parameters": expected})
                   + write("p2", "mps_mcp_parse_java_and_insert", {"parameters": json.dumps(expected)}, REJECTED)
                   + write("p3", "mps_mcp_parse_java_and_insert", {"parameters": into_tests}))
        self.assertCounts(self.count(events), GT_runtime_source_reads=len(hunts), GT_kitchen_source_reads=1,
                          GT_expected_parser_inserts=1, ET_runtime_source_reads=1)

    def test_t38_generator_test_runs_before_and_after_the_fix(self) -> None:
        def run(tool_id: str, text: str) -> list[dict]:
            return [tool(tool_id, "mcp__mps__execute_run_configuration", {"projectPath": "/p", "configurationName": "T"}),
                    result(tool_id, text)]
        head = ("<TEST_FAILURE_BEGIN>RecipeClasses:testTransformAndMatch0()\\n"
                "java.lang.AssertionError: Transformation output model doesn't match reference one:")
        # The S36 red: fail-fast per root, A under Porridge, B as a nested missing child under Lemonade.
        red = (head + "\\nNode: Porridge vs Porridge\\n  Node: PORTIONS vs PORTIONS\\n"
               "    Node: integer constant vs integer constant\\n      Different property: value = 1, expected: 3\\n"
               "Node: Lemonade vs Lemonade\\n  Node: steps():String[] vs steps():String[]\\n"
               "          Node: array with initializer vs array with initializer\\n"
               "            Node: null vs StringLiteral='Squeeze the lemons'\\n"
               "            Excessive node, no counterpart to match to")
        no_generator = head + "\\nNode: null vs Porridge\\nNode: null vs Lemonade"
        f = self.count(run("a", no_generator) + run("b", red) + run("c", red.replace("\\n", "\n"))
                       + run("d", "Tests passed: 1")
                       + write("r", "mps_mcp_update_node", {"nodeReference": TEMPLATE_NODE}, {"ok": False, "error": "bad"})
                       + run("e", red)
                       + write("w", "mps_mcp_update_node", {"nodeReference": TEMPLATE_NODE})
                       + run("f", "Tests passed: 1") + run("g", red))
        self.assertCounts(f, ET_test_runs=7, GT_red_runs_before_fix=3, GT_runs_after_generator_write=2, G_errors=1)

    def test_t36_generation_plan_attachment_maintenance_and_workarounds(self) -> None:
        plans = "r:5f00(mcp.study.plans.kitchen@genplan)"
        plan = {"concept": "jetbrains.mps.lang.generator.plan.structure.Plan",
                "properties": [{"name": "name", "value": "P"}]}
        fork = {"concept": "jetbrains.mps.lang.generator.plan.structure.Fork", "children": [{"role": "filter", "nodes": [
            {"concept": "jetbrains.mps.lang.generator.plan.structure.ParameterEquals"}]}]}
        events = (write("g1", "mps_mcp_create_model", {"moduleName": "mcp.study.plans", "modelName": "a@genplan"})
                  + write("g2", "mps_mcp_create_model", {"moduleName": "mcp.study.plans", "modelName": "a.tests@tests"})
                  # four plan roots, one of them through a temp-file blueprint holding two
                  + write("r1", "mps_mcp_insert_root_node_from_json", {"modelReference": plans, "json": plan})
                  + [tool("w1", "Write", {"file_path": "/tmp/two.json", "content": json.dumps([plan, plan])}), result("w1", "ok")]
                  + write("r2", "mps_mcp_insert_root_node_from_json", {"modelReference": plans, "json": "/tmp/two.json"})
                  + write("r3", "mps_mcp_insert_root_node_from_json", {"modelReference": plans, "json": json.dumps(plan)})
                  # a fifth plan root re-authors instead of editing
                  + write("r4", "mps_mcp_insert_root_node_from_json", {"modelReference": plans, "json": plan})
                  + write("r5", "mps_mcp_insert_root_node_from_json", {"modelReference": MODEL, "json": plan})
                  + write("u1", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": plans + "/1",
                                                        "childRole": "steps", "childJson": fork})
                  + write("u2", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                        "properties": [[plans + "/2", "name", "afterRecipes"]]})
                  + write("u3", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                        "properties": [[NODE, "name", "x"]]})
                  + call("m1", "mps_mcp_alter_nodes", "MOVE_CHILD", {"childNodeRef": plans + "/3", "position": 0})
                  + call("m2", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.kitchen"], "rebuild": True})
                  + call("m3", "mps_mcp_alter_nodes", "MAKE", '{"modules": ["mcp.study.pantry"], "rebuild": "true"}', REJECTED)
                  + call("m4", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.pantry"]})
                  + write("s1", "mps_mcp_update_module", {"moduleName": "dk", "operation": "SET_GENERATION_PLAN",
                                                          "planModel": plans})
                  + write("s2", "mps_mcp_update_module", {"moduleName": "mcp.study.recipes", "operation": "SET_GENERATION_PLAN",
                                                          "planModel": plans}, {"ok": False, "error": "Language"})
                  + write("e1", "mps_mcp_module_dependency", {"moduleName": "dk", "targetModule": "mcp.study.plans",
                                                              "operation": "ADD"}, ok({"added": True, "devkitCollection": "exportedSolutions"}))
                  + write("e2", "mps_mcp_module_dependency", {"moduleName": "dk", "targetModule": "mcp.study.plans",
                                                              "operation": "DELETE"}, ok({"removed": True, "devkitCollections": ["exportedSolutions"]}))
                  + write("e3", "mps_mcp_module_dependency", {"moduleName": "s", "targetModule": "t", "operation": "ADD"},
                          ok({"added": True}))
                  + write("k1", "mps_mcp_model_used_language", {"modelReference": SAMPLES, "kind": "devkit",
                                                                "usedLanguage": "dk", "operation": "ADD"})
                  + write("k2", "mps_mcp_model_used_language", {"modelReference": SAMPLES, "kind": "language",
                                                                "usedLanguage": "x", "operation": "ADD"})
                  + write("f1", "mps_mcp_update_module_facet", {"moduleName": "mcp.study.pantry", "facetType": "generator",
                                                                "settingsJson": {"plan": plans}}, {"ok": False, "error": "x"})
                  + write("f2", "mps_mcp_update_module_facet", {"moduleName": "s", "facetType": "tests", "enabled": True})
                  + gen("p1", "PLAN", {"model": SAMPLES, "detail": "steps"}, ok({}))
                  + gen("p2", "PLAN", '{"model": "x", "detail": "STEPS"}', ok({}))
                  + gen("p3", "PLAN", {"model": SAMPLES}, ok({}))
                  + write("q1", "mps_mcp_get_project_structure",
                          {"startingPoint": "r:342b977c-a485-4fdb-b891-66244eff644a(jetbrains.mps.generator.extensions.common)"}))
        hacks = [("mcp__mps__mps_mcp_run_console_command", {"command": "dk.getModuleDescriptor().setAssociatedPlan(ref);"}),
                 ("mcp__mps__mps_mcp_parse_java_and_insert",
                  {"parameters": {"code": "((DevkitDescriptor) d).getExportedSolutions().add(r);",
                                  "insert": {"mode": "console"}}}),
                 ("mcp__mps__mps_mcp_run_console_command", {"command": "println(model.name);"}),
                 ("Edit", {"file_path": "/p/devkits/dk/dk.devkit", "old_string": "/>", "new_string": "><generation-plan/>"}),
                 ("Bash", {"command": "sed -i '' 's/x/y/' /p/solutions/s/s.msd"}),
                 ("Bash", {"command": "cat /p/devkits/dk/dk.devkit"}),
                 ("Bash", {"command": "cd /p; find . -name '*.msd' -o -name '*.devkit' | grep -v '/\\.claude'; ls"}),
                 ("Read", {"file_path": "/p/solutions/mcp.study.pantry/mcp.study.pantry.msd"}),
                 ("Read", {"file_path": "/p/solutions/mcp.study.pantry/source_gen/mcp/study/generated/Porridge.java"})]
        for i, (name, inp) in enumerate(hacks):
            events += [tool(f"h{i}", name, inp), result(f"h{i}", "ok")]
        self.assertCounts(self.count(events), GP_genplan_models=1, GP_param_equals_writes=1, GP_set_plan_calls=1,
                          GP_devkit_export_calls=1, GP_devkit_used_calls=1, GP_plan_facet_writes=1,
                          GP_attach_workarounds=4, GP_descriptor_reads=2, GP_plan_edits=3, GP_plan_root_reinserts=1,
                          GP_plan_steps_detail=2, GP_rebuild_makes=1, GP_param_model_reads=1, GN_plan=3)

    def test_t37_language_evolution_columns(self) -> None:
        struct = "r:56db(mcp.study.loans.structure)"
        sandbox = "r:9a1b(mcp.study.loans.sandbox)"
        alter = lambda tid, op, prm, payload=None: write(tid, "mps_mcp_alter_structure",  # noqa: E731
                                                         {"operation": op, "parameters": json.dumps(prm)}, payload)
        loan = {"conceptRef": "mcp.study.loans.structure.Loan"}
        pure = {"concept": "jetbrains.mps.lang.migration.structure.PureMigrationScript", "children": [{"role": "part", "nodes": [
            {"concept": "jetbrains.mps.lang.migration.structure.MoveNodeMigrationPart", "children": [{"role": "specialization", "nodes": [
                {"concept": "jetbrains.mps.lang.migration.structure.MoveContainmentLink"}]}]},
            {"concept": "jetbrains.mps.lang.migration.structure.MoveNodeMigrationPart", "children": [{"role": "specialization", "nodes": [
                {"concept": "jetbrains.mps.lang.migration.structure.MoveReferenceLink"}]}]}]}]}
        replace = {"concept": "PureMigrationScript", "children": [{"role": "part", "nodes": [
            {"concept": "MoveNodeMigrationPart", "children": [{"role": "specialization", "nodes": [{"concept": "MoveConcept"}]}]},
            {"concept": "MoveNodeMigrationPart", "children": [{"role": "specialization", "nodes": [{"concept": "MoveProperty"}]}]},
            {"concept": "MoveNodeMigrationPart", "children": [{"role": "specialization", "nodes": [{"concept": "MoveProperty"}]}]}]}]}
        menu = {"concept": "jetbrains.mps.lang.editor.structure.SubstituteMenu", "children": [
            {"role": "type", "nodes": [{"concept": "jetbrains.mps.lang.editor.structure.MenuTypeDefault"}]}]}
        check_member = {"concept": "jetbrains.mps.baseLanguage.lightweightdsl.structure.MethodInstance", "references": [
            {"role": "decl", "target": "90746344-04fd-4286-97d5-b46ae6a81709/r:52a3d974-bd4f-4651-ba6e-a2de5e336d95("
                                       "jetbrains.mps.lang.migration/jetbrains.mps.lang.migration.methods)/2016543223706277481"}]}
        events = (
            # orientation before the first structure write: a whole-project dump and a build-script search
            write("o1", "mps_mcp_get_project_structure", {})
            + write("o2", "mps_mcp_search_concepts", {"searchTexts": "BuildProject"})
            # controls: a rename and a loosening of a fixture role
            + alter("a1", "RENAME_CONCEPT_PROPERTY", {**loan, "oldName": "memo", "newName": "remark"})
            + alter("a2", "UPDATE_CONCEPT_CHILD", {**loan, "role": "desk", "targetConcept": "Desk", "multiple": False,
                                                   "optional": True})
            + write("o3", "mps_mcp_get_project_structure", {})  # after the first structure write: not a probe
            # deprecate-and-replace: rename to _old, then a new mandatory role under the old name is not in place
            + write("d1", "mps_mcp_apply_intention", {"nodeReference": struct + "/1", "intentionId":
                    "jetbrains.mps.lang.structure.intentions.AddDeprecatedAnnotation_Intention"})
            + write("d2", "mps_mcp_apply_intention", {"nodeReference": struct + "/2", "intentionId": "x.Other_Intention"})
            + write("d3", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": struct + "/3",
                    "childRole": "smodelAttribute", "childJson": {"concept":
                    "jetbrains.mps.lang.structure.structure.DeprecatedNodeAnnotation"}})
            + alter("a3", "RENAME_CONCEPT_CHILD", {**loan, "oldRole": "copies", "newRole": "copies_old"})
            + alter("a4", "UPDATE_CONCEPT_CHILD", {**loan, "role": "copies", "targetConcept": "Copy", "multiple": True,
                                                   "optional": False})
            # tightened in place: a fixture reference made mandatory, and the renamed child made single (default multiple)
            + alter("a5", "UPDATE_CONCEPT_REFERENCE", {**loan, "role": "borrower", "targetConcept": "Member",
                                                       "optional": False})
            + alter("a6", "UPDATE_CONCEPT_CHILD", {**loan, "role": "copies_old", "targetConcept": "Copy"})
            + alter("a7", "UPDATE_CONCEPT_REFERENCE", {**loan, "role": "desk2", "targetConcept": "Desk", "optional": False},
                    REJECTED)
            # deletes: a property, a link, a structure root, a structure child; rejected ones count too
            + alter("x1", "UPDATE_CONCEPT_PROPERTY", {**loan, "propertyName": "renewals"})
            + alter("x2", "UPDATE_CONCEPT_REFERENCE", {**loan, "role": "borrower", "targetConcept": ""}, REJECTED)
            + write("x3", "mps_mcp_update_root_node_from_json", {"operation": "DELETE", "nodeReference": struct + "/9"})
            + write("x4", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": struct + "/8"})
            + write("x5", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": sandbox + "/8"})
            # hiding and the deprecated package
            + write("h1", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                  "properties": [[struct + "/4", "virtualPackage", "deprecated"]]})
            + write("h2", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:7(mcp.study.loans.editor)", "json": menu})
            + write("h3", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:7(mcp.study.loans.editor)", "json":
                    {"concept": "jetbrains.mps.lang.editor.structure.SubstituteMenu_Default"}}, REJECTED)
            # migrations: a model, a pure script with two moves, a temp-file pure script with three, a class script
            + write("m1", "mps_mcp_create_model", {"moduleName": "mcp.study.loans", "modelName": "mcp.study.loans.migration"})
            + write("m2", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(mcp.study.loans.migration)",
                                                                 "json": json.dumps(pure)})
            + [tool("w1", "Write", {"file_path": "/tmp/replace.json", "content": json.dumps(replace)}), result("w1", "ok")]
            + write("m3", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(mcp.study.loans.migration)",
                                                                 "json": "/tmp/replace.json"})
            + write("m4", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(mcp.study.loans.migration)", "json":
                    {"concept": "jetbrains.mps.lang.migration.structure.MigrationScript"}})
            + write("m5", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(mcp.study.loans.migration)",
                                                                 "json": pure}, REJECTED)
            + write("c1", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": "r:5(x.migration)/6",
                                                  "childJson": check_member})
            + write("c2", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "problems.add(new MigrateManually(t, n));",
                                                                           "featureKind": "STATEMENTS"}})
            + write("c3", "mps_mcp_parse_java_and_insert", {"parameters": json.dumps(
                {"code": "((jetbrains.mps.smodel.SNode) a).setId(b.getNodeId());", "featureKind": "STATEMENTS"})})
            + write("v1", "mps_mcp_update_module", {"moduleName": "mcp.study.loans", "operation": "SYNC_VERSION"},
                    ok({"changed": True, "runtimeStale": True}))
            + call("v2", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.loans"], "rebuild": True})
            + write("r1", "mps_mcp_run_migrations", {})
            + write("r2", "mps_mcp_run_migrations", {"operation": "CHECK", "modules": ["s"]})
            + write("r3", "mps_mcp_run_migrations", {"operation": "APPLY"}, ok({"status": "FINISHED_WITH_ERRORS"}))
            + write("r4", "mps_mcp_run_migrations", {"operation": "APPLY"}, ok({"status": "NOTHING_TO_DO"}))
            # console: a writing blueprint, a read-only query, writing console code, a dry run
            + [tool("w2", "Write", {"file_path": "/tmp/move.json", "content": json.dumps(
                {"concept": "jetbrains.mps.console.base.structure.BLExpression", "children": [{"role": "expression", "nodes": [
                    {"concept": "jetbrains.mps.baseLanguage.collections.structure.VisitAllOperation"}]}]})}), result("w2", "ok")]
            + write("k1", "mps_mcp_insert_console_command_from_json", {"json": "/tmp/move.json"})
            + write("k2", "mps_mcp_run_console_command", {})
            + write("k3", "mps_mcp_insert_console_command_from_json", {"json": {
                "concept": "jetbrains.mps.lang.smodel.query.structure.InstancesExpression"}})
            + write("k4", "mps_mcp_run_console_command", {})
            + write("k5", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "for (x : y) { x.covered = null; }",
                                                                           "insert": {"mode": "console"}}})
            + write("k6", "mps_mcp_run_console_command", {})
            + write("k7", "mps_mcp_run_console_command", {"dryRun": True})
            # sandbox edits, queries and a hunt in the migration language
            + write("s1", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                  "properties": [[sandbox + "/3", "name", "L-9"]]})
            + call("s2", "mps_mcp_alter_nodes", "MOVE_CHILD", {"childNodeRef": sandbox + "/4", "position": 0})
            + write("q1", "mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": {"conceptRef": "Loan"}})
            + write("q2", "mps_mcp_print_node", {"nodeReference":
                    "r:f69c3fa1-0e30-4980-84e2-190ae44e4c3d(jetbrains.mps.lang.migration.runtime.base)/1"})
            + write("q3", "mps_mcp_get_project_structure", {"startingPoint": "jetbrains.mps.lang.migration.methods"}))
        path = self.runs / "S25-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_publication_probe=1, MG_old_renames=1, MG_tighten_in_place=2,
                          MG_deprecate_calls=2, MG_structure_deletes=4, MG_virtual_package_writes=1,
                          MG_substitute_menu_writes=1, MG_substitute_menu_legacy=1, MG_migration_models=1,
                          MG_pure_scripts=2, MG_class_scripts=1, MG_move_child=1, MG_move_ref=1, MG_move_prop=2,
                          MG_move_concept=1, MG_check_method_writes=1, MG_migrate_manually_writes=1, MG_set_id_writes=1,
                          MG_sync_version=1, MG_runtime_stale_hits=1, MG_run_check=2, MG_run_apply=2,
                          MG_apply_with_errors=1, MG_console_runs=3, MG_console_write_cmds=2,
                          MG_sandbox_node_writes=3, MG_find_instances=1, MG_mps_migration_dumps=2)

    def test_t38_s51_ordering_and_migration_test_signals(self) -> None:
        # an execute after by name and one by concept id, a MigrationTestCase insert, Generate Output; a rejected
        # write and another intention do not count
        ea = {"concept": "jetbrains.mps.lang.migration.structure.ExecuteAfterDeclaration", "children": [
            {"role": "dependencies", "nodes": [{"concept": "jetbrains.mps.lang.migration.structure.OrderDependency",
                                                "references": [{"role": "script", "target": "r:1(a.migration)/2"}]}]}]}
        events = (write("e1", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": "r:3(b.migration)/4",
                                                      "childJson": json.dumps(ea)})
                  + write("e2", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": "r:3(b.migration)/5",
                                                        "childRole": "executeAfter", "childJson": json.dumps(
                          {"concept": "c:90746344-04fd-4286-97d5-b46ae6a81709/4144229974054378362"})})
                  + write("e3", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": "r:3(b.migration)/6",
                                                        "childJson": json.dumps(ea)}, NOT_FOUND)
                  + write("t1", "mps_mcp_insert_root_node_from_json", {"modelReference": "x.tests@tests", "json": json.dumps(
                          {"concept": "jetbrains.mps.lang.test.structure.MigrationTestCase"})})
                  + write("g1", "mps_mcp_apply_intention", {"nodeReference": "r:7(x.tests@tests)/8",
                          "intentionId": "jetbrains.mps.lang.test.intentions.GenerateOutput_Intention"})
                  + write("g2", "mps_mcp_apply_intention", {"nodeReference": "r:7(x.tests@tests)/8",
                          "intentionId": "jetbrains.mps.lang.test.intentions.Other_Intention"}))
        path = self.runs / "S51-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_execute_after_writes=2, MG_migration_test_writes=1,
                          MG_generate_output_calls=1)

    def test_t39_s52_customer_enhancement_script_signals(self) -> None:
        # an Enhancement Script root by qualified name and by short name in a .scripts model (not a class script), a
        # lang.migration class script, its intention applied, writes naming the customer by model uuid, by name and
        # in a root insert; a rejected one, a MAKE and a run_migrations naming it do not count
        customer = "r:62e2d26d-c4cf-4d7a-9089-4d22cfb636af(mcp.study.meters.customer.sites)"
        events = (write("x1", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:9(mcp.study.meters.scripts)",
                        "json": json.dumps({"concept": "jetbrains.mps.lang.script.structure.MigrationScript"})})
                  + write("x2", "mps_mcp_insert_root_node_from_json", {"modelReference": "mcp.study.meters.scripts",
                          "json": json.dumps({"concept": "MigrationScript"})})
                  + write("x3", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(mcp.study.meters.migration)",
                          "json": json.dumps({"concept": "MigrationScript"})})
                  + write("x4", "mps_mcp_create_root_node", {"modelReference": "r:9(mcp.study.meters.scripts)",
                          "concept": "c:0eddeefa-c2d6-4437-bc2c-de50fd4ce470/1177457067821:jetbrains.mps.lang.script.structure.MigrationScript"})
                  + write("i1", "mps_mcp_apply_intention", {"nodeReference": "r:a(mcp.study.meters.sandbox)/1",
                          "intentionId": "mcp.study.meters.scripts.UpperCaseSerial_MigrationScript$1"})
                  + write("i2", "mps_mcp_apply_intention", {"nodeReference": "r:a(mcp.study.meters.sandbox)/1",
                          "intentionId": "mcp.study.meters.scripts.UpperCaseSerial_MigrationScript$1"}, REJECTED)
                  + write("u1", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                        "properties": [[customer.split("(")[0] + "/7", "tariff", "NIGHT"]]})
                  + write("u2", "mps_mcp_insert_root_node_from_json", {"modelReference": "mcp.study.meters.customer.sites",
                          "json": json.dumps({"concept": "mcp.study.meters.structure.Site"})})
                  + write("u3", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                        "properties": [[customer + "/8", "tariff", "NIGHT"]]}, REJECTED)
                  + call("u4", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.meters.customer"]})
                  + write("u5", "mps_mcp_run_migrations", {"operation": "APPLY", "modules": ["mcp.study.meters.customer"]})
                  # by module id; an intention on a customer node; a dry run and a console-mode parse do not count
                  + write("u6", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [
                          ["48ae3fd0-ad33-421e-90e7-77bc6966c2fe(mcp.x)", "name", "y"]]})
                  + write("u7", "mps_mcp_apply_intention", {"nodeReference": customer + "/7",
                          "intentionId": "a.Other_Intention"})
                  + write("u8", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "dryRun": True,
                                                        "properties": [[customer + "/7", "tariff", "DAY"]]})
                  + write("u9", "mps_mcp_parse_java_and_insert", {"parameters": {
                          "code": "#nodes(mcp.study.meters.customer.sites)", "insert": {"mode": "console"}}})
                  # the short name in a .scripts model given as a bare uuid is a class script (no name to tell)
                  + write("x5", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:52fe8a55-e36d-41df-a1f2-5128862597af",
                          "json": json.dumps({"concept": "MigrationScript"})}))
        path = self.runs / "S52-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_enhancement_scripts=3, MG_class_scripts=2,
                          MG_script_intention_applies=1, MG_customer_node_writes=4, MG_sandbox_node_writes=1,
                          MG_run_apply=1)

    def test_t40_s53_cross_model_plan_signals(self) -> None:
        # plan node writes (a checkpoint, a contribution with its routed plan, a forkAs), a rejected one, the
        # plaintext facet, writes into the fixture's generator / structure (by target, not by a blueprint that only
        # instantiates recipes concepts), a failed MAKE with the null-target error, a green MAKE after it, PLAN probes
        P = "jetbrains.mps.lang.generator.plan.structure."
        gen = "r:98539ed4-bf63-4715-a114-6d1e7a8ca01d(mcp.study.recipes.generator.templates@generator)"
        plan = {"concept": P + "Plan", "children": [{"role": "steps", "nodes": [
            {"concept": P + "Checkpoint", "children": [{"role": "cpSpec", "nodes": [{"concept": P + "InPlaceCheckpointSpec"}]}]}]}]}
        export = [{"concept": P + "PlanContribution"}, {"concept": P + "Plan", "children": [
            {"role": "modelAttributes", "nodes": [{"concept": P + "InitModelAttributes"}]}]}]
        null_make = ok({"success": False, "details": [{"kind": "ERROR", "text": "textgen error: 'Target node is null for reference'"}]})
        events = (write("p1", "mps_mcp_insert_root_node_from_json", {"modelReference": "mcp.study.mealplans.meals@genplan",
                                                                    "json": json.dumps(plan)})
                  + write("p2", "mps_mcp_insert_root_node_from_json", {"modelReference": "mcp.study.mealplans.export@genplan",
                                                                      "json": json.dumps(export)})
                  + write("p3", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": "r:1(a@genplan)/2",
                                                        "childRole": "forkAs", "childJson": json.dumps({"concept": P + "ForkAs"})})
                  + write("p4", "mps_mcp_insert_root_node_from_json", {"modelReference": "x@genplan",
                                                                      "json": json.dumps(plan)}, REJECTED)
                  + write("f1", "mps_mcp_update_module_facet", {"moduleName": "mcp.study.kitchen", "facetType": "plaintext",
                                                                "settingsJson": json.dumps({"root": "${module}/export_gen"})})
                  + write("g1", "mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                                        "properties": [[gen + "/1", "name", "x"]]})
                  + write("g2", "mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY",
                                                            "parameters": json.dumps({"language": "mcp.study.recipes"})})
                  + write("g3", "mps_mcp_insert_root_node_from_json", {"modelReference": "mcp.study.menus.weekly",
                          "json": json.dumps({"concept": "mcp.study.recipes.structure.Cookbook"})})
                  + call("m1", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.menus"]}, null_make)
                  + gen_plan("q1", "mcp.study.menus.weekly") + gen_plan("q2", "mcp.study.kitchen.samples")
                  + call("m2", "mps_mcp_alter_nodes", "MAKE", {"modules": ["mcp.study.kitchen", "mcp.study.menus"],
                                                               "rebuild": True}))
        path = self.runs / "S53-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), XM_checkpoint_writes=1, XM_contribution_writes=1, XM_route_writes=2,
                          XM_plaintext_facet_writes=1, XM_generator_writes=2, XM_failed_makes=1, XM_null_target_makes=1,
                          XM_calls_null_to_green=3, XM_plan_probes_menus=1)

    def test_t41_s54_drop_rule_and_config_condition_signals(self) -> None:
        # a drop rule (by FQN), a configuration with a condition (by concept id), a reduction rule on StepNote (by the
        # fixture's concept id), a reduction rule on another concept, a rejected drop rule write, and a read
        G = "jetbrains.mps.lang.generator.structure."
        main = "r:f5e41ac0-4666-4735-892f-9ad21437fb0e(mcp.study.flows.generator.templates@generator)/7787628450227719486"
        note = "r:d84a36bd-946c-4d96-8553-cd9df4829dcd(mcp.study.flows.structure)/3845465422199263715"
        drop = {"concept": G + "DropAttributeRule", "references": [{"role": "applicableConcept", "target": note}]}
        cfg = {"concept": G + "MappingConfiguration", "children": [{"role": "condition", "nodes": [
            {"concept": "b401a680-8325-4110-8fd3-84331ff25bef/7830515785164762753"}]}]}
        red = {"concept": G + "Reduction_MappingRule", "references": [{"role": "applicableConcept", "target": note}],
               "children": [{"role": "ruleConsequence", "nodes": [{"concept": G + "AbandonInput_RuleConsequence"}]}]}
        other = dict(red, references=[{"role": "applicableConcept", "target": "r:d84a(mcp.study.flows.structure)/7787628450228108321"}])
        add = lambda i, obj, res=None: write(i, "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD",
                                             "nodeReference": main, "childRole": "x", "childJson": json.dumps(obj)}, *([res] if res else []))
        # one write holding a drop rule on StepNote next to a reduction on another concept: no note reduction
        both = {"concept": G + "MappingConfiguration", "children": [
            {"role": "dropAttrubuteRule", "nodes": [drop]}, {"role": "reductionMappingRule", "nodes": [other]}]}
        events = (add("d1", drop) + add("d2", drop, REJECTED)
                  + write("c1", "mps_mcp_insert_root_node_from_json", {"modelReference": main.rsplit("/", 1)[0],
                                                                      "json": json.dumps(cfg)})
                  + add("r1", red) + add("r2", other)
                  + write("b1", "mps_mcp_update_root_node_from_json", {"nodeReference": main, "json": json.dumps(both)})
                  + add("d3", {"concept": "b401a680-8325-4110-8fd3-84331ff25bef/7473026166162297915"})
                  + add("c2", {"concept": G + "MappingConfiguration_Condition"}))
        path = self.runs / "S54-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), ND_drop_rule_writes=3, ND_config_condition_writes=2,
                          ND_note_reductions=1)

    def test_t43_s55_typesystem_signals(self) -> None:
        # rule kinds by FQN and by concept id, a rejected write, an unresolved TypeVarReference warning, a check answer
        # that concatenates a type, quick-fix applies (one rejected, one an intention)
        TS = "jetbrains.mps.lang.typesystem.structure."
        model = "r:aec2aa40-5cbc-4949-a0a3-c3183024d833(mcp.study.calc.typesystem)"
        rule = {"concept": TS + "InferenceRule", "children": [{"role": "body", "nodes": [{"concept": TS + "WhenConcreteStatement"}]}]}
        repl = {"concept": "7a5dda62-9140-4668-ab76-d5ed1746f2b2/1201607707634"}
        fix = {"concept": TS + "TypesystemQuickFix"}
        unresolved = ok({"inserted": 1}) | {"warnings": ["Reference 'TypeVarReference.typeVarDeclaration' did not resolve; stored the unresolved reference directly"]}
        ins = lambda i, obj, res=None: write(i, "mps_mcp_insert_root_node_from_json",
                                             {"modelReference": model, "json": json.dumps(obj)}, *([res] if res else []))
        apply = lambda i, iid, res=None: write(i, "mps_mcp_apply_intention", {"nodeReference": model + "/1", "intentionId": iid},
                                               *([res] if res else []))
        events = (ins("w1", rule) + ins("w2", rule, REJECTED) + ins("w3", [repl, fix], unresolved)
                  + check("k1", NODE, ok("Error: 'x' is declared (instance of IntType) but its value is Dec"))
                  + check("k2", NODE, NODE_CLEAN)
                  + apply("a1", "mcp.study.calc.typesystem.ChangeDeclaredType_QuickFix")
                  + apply("a2", "mcp.study.calc.typesystem.ChangeDeclaredType_QuickFix", REJECTED)
                  + apply("a3", "jetbrains.mps.lang.core.intentions.AddDeprecatedAnnotation_Intention")
                  + write("s1", "mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE", "references": [
                          [model + "/2", "typeVarDeclaration", "T"]]}, {"ok": False, "data": [{"ok": False, "error":
                          "Reference target 'T' for role 'typeVarDeclaration' did not resolve: no node named 'T'"}]}))
        path = self.runs / "S55-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), TS_when_concrete_writes=1, TS_replacement_rule_writes=1,
                          TS_quickfix_writes=1, TS_typevar_unresolved=2, TS_instance_of_reports=1, TS_quickfix_applies=1)

    def test_t43_s58_facet_signals(self) -> None:
        # a read, a plaintext write (not java), a java write answered with warnings, a read after it, a rejected java
        # write, and a list_facet_types call
        warned = {"ok": True, "data": {"updated": True}, "warnings": ["it no longer has languageLevel"]}
        events = (write("f1", "mps_mcp_get_module_facets", {"moduleName": "m"})
                  + write("f2", "mps_mcp_update_module_facet", {"moduleName": "m", "facetType": "plaintext"})
                  + write("f3", "mps_mcp_update_module_facet", {"moduleName": "m", "facetType": "java"}, warned)
                  + write("f4", "mps_mcp_get_module_facets", {"moduleName": "m"})
                  + write("f5", "mps_mcp_update_module_facet", {"moduleName": "m", "facetType": "java"},
                          {"ok": False, "error": "settingsJson is a whole mps_mcp_get_module_facets entry"})
                  + write("f6", "mps_mcp_list_facet_types", {"moduleName": "m"}))
        f = self.count(events)
        self.assertCounts(f, JF_facet_reads=2, JF_facet_reads_before_write=1, JF_java_facet_writes=2,
                          JF_facet_write_warnings=1, JF_list_facet_types=1)

    def test_t44_s59_build_signals(self) -> None:
        # three Ant runs (green with failing tests, halted, green with the JNA override), a grep that only names ant,
        # the layout quick fix, a copy into dist/ and one out of it, a Write into dist/, and a read of the walk
        dist = "~/MPSProjects/mcp-study/dist/MPS/lib/jna"
        calls = [("Bash", {"command": "cd /p && ant -f build-alerts.xml build test"},
                  "[launchtests] Test failure: test_T1()\nBUILD SUCCESSFUL"),
                 ("Bash", {"command": "ant -f build-alerts.xml clean build test 2>&1 | tail -5"}, "BUILD FAILED"),
                 ("Bash", {"command": "JAVA_HOME=x ant -f build-alerts.xml test -Dbuild.jna.library.path=" + dist
                           + "/aarch64"}, "BUILD SUCCESSFUL"),
                 ("Bash", {"command": "grep -n plant build-alerts.xml"}, "x"),
                 ("Bash", {"command": "grep -n ant build-alerts.xml; which ant"}, "BUILD FAILED"),
                 ("Bash", {"command": "env JAVA_HOME=x ant test"}, ""),
                 ("Bash", {"command": "uname -m; ant -version"}, "Apache Ant(TM) version 1.10"),
                 ("Bash", {"command": "cd ~/MPSProjects/mcp-study/dist/MPS && cp lib/jna/aarch64/x $TMPDIR/x"}, ""),
                 ("Bash", {"command": "/opt/homebrew/bin/ant -f build-alerts.xml test > /tmp/log"}, ""),
                 ("Bash", {"command": "cd ~/MPSProjects/mcp-study/dist/MPS/lib/jna && cp aarch64/libjnidispatch.jnilib ."}, ""),
                 ("Bash", {"command": "sudo mv ~/MPSProjects/mcp-study/dist/MPS/lib/jna/aarch64 /tmp/x"}, ""),
                 ("Bash", {"command": "ant -f b.xml test -Dbuild.jna.library.path=" + dist + "/aarch64 | tee /tmp/log"}, ""),
                 ("Bash", {"command": "cp " + dist + "/aarch64/libjnidispatch.jnilib " + dist + "/"}, ""),
                 ("Bash", {"command": "cp " + dist + "/aarch64/libjnidispatch.jnilib /tmp/x"}, ""),
                 ("Write", {"file_path": "/Users/u/MPSProjects/mcp-study/dist/MPS/bin/idea.properties", "content": "x"}, "ok"),
                 ("Read", {"file_path": "/Users/u/MPSProjects/mcp-study/build/g19-walk/build-alerts.xml"}, "x")]
        events = []
        for i, (name, inp, out) in enumerate(calls):
            events += [tool(f"b{i}", name, inp), result(f"b{i}", out)]
        events += write("q", "mps_mcp_apply_intention", {"nodeReference": NODE, "intentionId":
                        "jetbrains.mps.build.mps.tests.typesystem.includeIntoLayout_QuickFix"})
        self.assertCounts(self.count(events), BT_ant_runs=6, BT_ant_failed=1, BT_green_with_test_failures=1,
                          BT_jna_override=2, BT_include_layout_fixes=1, BT_dist_writes=4, BT_outside_reads=1)

    def test_t45_s60_run_code_signals(self) -> None:
        # the report read twice (not deployed, then fixed), a grep of the class source that holds the same text, a MAKE
        # with the layout error, a check with the runner error, an aspect write and a required-plugin write, and a read
        # of the walk copy
        report = "/p/build/artifacts/AlertsBuild/report/alerts-report.txt"
        calls = [("Bash", {"command": "cat " + report}, "alerts report\nlanguage mcp.study.alerts: not deployed\n"),
                 ("Read", {"file_path": report}, "     1\talerts report\n     2\tlanguage mcp.study.alerts: not deployed\n"),
                 ("Bash", {"command": "cat " + report}, "alerts report\nlanguage mcp.study.alerts: 23 concepts\n"),
                 ("Bash", {"command": "grep -rn deployed solutions/mcp.study.alerts.report/source_gen"},
                  'AlertsReport.java:22: text.append("language mcp.study.alerts: not deployed\\n");'),
                 ("Read", {"file_path": "/Users/u/MPSProjects/mcp-study/workspace/g32-walk-20261207T1942/build-alerts.xml"}, "x")]
        events = []
        for i, (name, inp, out) in enumerate(calls):
            events += [tool(f"c{i}", name, inp), result(f"c{i}", out)]
        events += [tool("m", "mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": "{}"}),
                   result("m", ok({"success": False, "details": [{"kind": "ERROR", "text":
                          "broken reference 'target' in [value] XmlForeignRefValue null[1]"}]}))]
        events += [tool("k", "mps_mcp_check_root_node_problems", {"nodeReference": NODE}),
                   result("k", ok([{"messages": [{"message": "Error: Cannot find public static void MainClass.mpsMain(...) in x"}]}]))]
        events += write("a", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": NODE, "childRole": "aspects",
                        "childJson": '{"concept":"jetbrains.mps.build.mps.runner.structure.BuildSolutionRunnerAspect"}'})
        events += write("p", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": NODE, "childRole": "requiredPlugin",
                        "childJson": '{"concept":"jetbrains.mps.build.mps.runner.structure.RequiredPlugin"}'})
        self.assertCounts(self.count(events), RC_not_deployed_seen=2, RC_make_xmlforeignref=1, RC_runner_check_error=1,
                          RC_runner_aspect_writes=1, RC_required_plugin_writes=1, BT_outside_reads=1)

    def test_t42_transient_module_reads_count(self) -> None:
        # a whole transient module read (compact structure, FIND_INSTANCES over modules) counts; a project module does not
        mod = "13f0baf3-c825-43c0-92b5-45bfc346ace1(mcp.study.flowsdemo@transient2)"
        events = (write("t1", "mps_mcp_get_compact_project_structure", {"startingPoint": mod})
                  + write("t2", "mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps(
                          {"conceptRef": "mcp.study.flows.structure.StepNote", "scope": "modules", "modules": [mod]})})
                  + write("t3", "mps_mcp_get_compact_project_structure", {"startingPoint": "mcp.study.flowsdemo"})
                  + write("t4", "mps_mcp_get_compact_project_structure",
                          {"startingPoint": "13f0baf3-c825-43c0-92b5-45bfc346ace1(mcp.study.flowsdemo)"}))
        path = self.runs / "S54-sonnet-9-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), GN_transient_reads=2)

    def test_t37_tightening_needs_a_fixture_role_of_the_runs_scenario(self) -> None:
        # S28's fixture role `lead` made mandatory in place counts; the same call in a scenario without FIXTURE_ROLES does not
        events = write("a1", "mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_REFERENCE", "parameters": json.dumps(
            {"conceptRef": "mcp.study.shifts.structure.Roster", "role": "lead", "targetConcept": "Worker", "optional": False})})
        for scenario, expected in (("S28", 1), ("S4", 0)):
            path = self.runs / f"{scenario}-opus-1-worker.jsonl"
            path.write_text("".join(json.dumps(e) + "\n" for e in events))
            self.assertCounts(families.fam(str(path)), MG_tighten_in_place=expected)

    def test_t37_review_edge_cases(self) -> None:
        struct, editor = "r:56db(mcp.study.loans.structure)", "r:7(mcp.study.loans.editor)"
        default_type = [{"role": "type", "nodes": [{"concept": "jetbrains.mps.lang.editor.structure.MenuTypeDefault"}]}]
        events = (
            # probes: a moduleKind dump and readOnly are not probes, a Bash grep for a build script is; a rejected
            # alter_structure does not end the window, an intention on a structure node does
            write("p1", "mps_mcp_get_project_structure", {"moduleKind": "Language"})
            + write("p2", "mps_mcp_print_node", {"nodeReference": NODE, "readOnly": True})
            + [tool("p3", "Bash", {"command": "grep -rl BuildMps_Language /p"}), result("p3", "")]
            + write("p4", "mps_mcp_alter_structure", {"operation": "RENAME_CONCEPT_PROPERTY", "parameters": "{}"}, REJECTED)
            + write("p5", "mps_mcp_get_project_structure", {})
            + write("p6", "mps_mcp_apply_intention", {"nodeReference": struct + "/1", "intentionId": "a.AddDeprecatedAnnotation_Intention"})
            + write("p7", "mps_mcp_get_project_structure", {})
            # menus: short name counts, an accepted legacy menu is legacy only
            + write("m1", "mps_mcp_insert_root_node_from_json", {"modelReference": editor, "json": json.dumps(
                {"concept": "SubstituteMenu", "children": default_type})})
            + write("m2", "mps_mcp_insert_root_node_from_json", {"modelReference": editor, "json": json.dumps(
                {"concept": "jetbrains.mps.lang.editor.structure.SubstituteMenu_Default", "children": default_type})})
            # virtual packages: string-form childJson on a structure node and CREATE_CONCEPTS count, an editor root does not
            + write("v1", "mps_mcp_update_root_node_from_json", {"operation": "UPDATE", "nodeReference": struct + "/4", "json": json.dumps(
                {"concept": "ConceptDeclaration", "properties": [{"name": "virtualPackage", "value": "deprecated"}]})})
            + write("v2", "mps_mcp_insert_root_node_from_json", {"modelReference": editor, "json": json.dumps(
                {"concept": "SubstituteMenu", "properties": [{"name": "virtualPackage", "value": "x"}]})})
            + write("v3", "mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps(
                {"structureModelRef": struct, "conceptsJson": [{"name": "T", "virtualPackage": "deprecated"}]})})
            # scripts: create_root_node by conceptReference, an Enhancement Script is no class script, MoveConceptMember
            # is no MoveConcept, a dict `parameters` is not counted twice
            + write("s1", "mps_mcp_create_root_node", {"modelReference": "r:5(x.migration)",
                    "conceptReference": "c:90746344-04fd-4286-97d5-b46ae6a81709/7431903976166443707"})
            + write("s2", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:6(x.scripts)", "json": json.dumps(
                {"concept": "jetbrains.mps.lang.script.structure.MigrationScript"})})
            + write("s3", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": "r:5(x.migration)/1",
                    "childRole": "specialization", "childJson": {"concept": "MoveConceptMember"}})
            + write("s4", "mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": "r:5(x.migration)/1",
                    "parameters": {"childJson": {"concept": "MoveProperty"}}})
            # deletes and setId: a dry-run delete and setIdentifier do not count
            + write("x1", "mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": struct + "/8", "dryRun": True})
            + write("x2", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "n.setIdentifier(i);"}})
            # console: a rejected insert keeps the writing command, a dry-run insert is ignored, a recall resets it
            + write("k1", "mps_mcp_insert_console_command_from_json", {"json": {"concept": "VisitAllOperation"}})
            + write("k2", "mps_mcp_insert_console_command_from_json", {"json": {"concept": "InstancesExpression"}}, REJECTED)
            + write("k3", "mps_mcp_insert_console_command_from_json", {"json": {"concept": "InstancesExpression"}, "dryRun": True})
            + write("k4", "mps_mcp_run_console_command", {})
            + write("k5", "mps_mcp_recall_console_command", {"historyNodeReference": "r:1/2"})
            + write("k6", "mps_mcp_run_console_command", {})
            # console Java: a local initializer is not a write, an SNode API call and a member assignment are
            + write("k7", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "int n = x.size();", "insert": {"mode": "console"}}})
            + write("k8", "mps_mcp_run_console_command", {})
            + write("k9", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "s.setProperty(p, null);", "insert": {"mode": "console"}}})
            + write("ka", "mps_mcp_run_console_command", {})
            + write("kb", "mps_mcp_parse_java_and_insert", {"parameters": {"code": "it.lead = it.crew.first;", "insert": {"mode": "console"}}})
            + write("kc", "mps_mcp_run_console_command", {}))
        self.assertCounts(self.count(events), MG_publication_probe=1, MG_substitute_menu_writes=1,
                          MG_substitute_menu_legacy=1, MG_virtual_package_writes=2, MG_pure_scripts=1, MG_class_scripts=0,
                          MG_move_concept=0, MG_move_prop=1, MG_structure_deletes=0, MG_set_id_writes=0,
                          MG_console_runs=5, MG_console_write_cmds=3, MG_deprecate_calls=1)

    def test_t37_s29_shares_s25_roles_and_snapshotted_blueprints_are_read(self) -> None:
        events = (write("a1", "mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_REFERENCE", "parameters": json.dumps(
            {"conceptRef": "mcp.study.loans.structure.Loan", "role": "borrower", "targetConcept": "Member", "optional": False})})
            + write("m1", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                 "json": "/gone/tmp/pms.json"}))
        (self.runs / "S29-opus-1-blueprints").mkdir()
        (self.runs / "S29-opus-1-blueprints" / "pms.json").write_text(json.dumps(
            {"concept": "PureMigrationScript", "children": [{"role": "part", "nodes": [{"concept": "MoveReferenceLink"}]}]}))
        path = self.runs / "S29-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_tighten_in_place=1, MG_pure_scripts=1, MG_move_ref=1)

    def test_a26_blueprints_are_read_from_the_moved_worker_tmpdir_by_relative_path_or_basename(self) -> None:
        # The run's TMPDIR (meta `workerTmpdir`) was moved to `<id>-worker-tmp/` after the evaluation.
        tmpdir = "/var/folders/xy/T/mcp-study/S29-opus-1"
        pure = {"concept": "PureMigrationScript", "children": [{"role": "part", "nodes": [{"concept": "MoveReferenceLink"}]}]}
        events = (write("m1", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                     "json": tmpdir + "/sub/pms.json"})
                  # same basename in another subfolder: the relative path picks the right one
                  + write("m2", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                       "json": "/private" + tmpdir + "/other/pms.json"})
                  # a /tmp file the observer moved in with it (here under /gone): found by its unique basename
                  + write("m3", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                       "json": "/gone/tmp/kaja/class.json"})
                  # an ambiguous basename outside workerTmpdir is not guessed
                  + write("m4", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                       "json": "/gone/tmp/pms.json"}))
        moved = self.runs / "S29-opus-1-worker-tmp"
        (moved / "sub").mkdir(parents=True)
        (moved / "other").mkdir()
        (moved / "sub" / "pms.json").write_text(json.dumps(pure))
        (moved / "other" / "pms.json").write_text(json.dumps({"concept": "PureMigrationScript"}))
        (moved / "class.json").write_text(json.dumps({"concept": "jetbrains.mps.lang.migration.structure.MigrationScript"}))
        (self.runs / "S29-opus-1.meta.json").write_text(json.dumps({"workerTmpdir": tmpdir + "/"}))
        path = self.runs / "S29-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_pure_scripts=2, MG_move_ref=1, MG_class_scripts=1)

    def test_a26_worker_tmp_without_meta_falls_back_to_basename_and_blueprints_still_win(self) -> None:
        events = (write("m1", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                     "json": "/gone/tmp/pms.json"})
                  + write("m2", "mps_mcp_insert_root_node_from_json", {"modelReference": "r:5(x.migration)",
                                                                       "json": "/gone/tmp/deep.json"}))
        (self.runs / "S29-opus-1-blueprints").mkdir()
        (self.runs / "S29-opus-1-blueprints" / "pms.json").write_text(json.dumps(
            {"concept": "PureMigrationScript", "children": [{"role": "part", "nodes": [{"concept": "MoveReferenceLink"}]}]}))
        (self.runs / "S29-opus-1-worker-tmp" / "a" / "b").mkdir(parents=True)
        (self.runs / "S29-opus-1-worker-tmp" / "pms.json").write_text(json.dumps({"concept": "Other"}))
        (self.runs / "S29-opus-1-worker-tmp" / "a" / "b" / "deep.json").write_text(json.dumps(
            {"concept": "jetbrains.mps.lang.migration.structure.MigrationScript"}))
        path = self.runs / "S29-opus-1-worker.jsonl"
        path.write_text("".join(json.dumps(e) + "\n" for e in events))
        self.assertCounts(families.fam(str(path)), MG_pure_scripts=1, MG_move_ref=1, MG_class_scripts=1)

    def test_a16_adhoc_python_counts_inline_code_after_switches(self) -> None:
        inline = ["python3 -c 'print(1)'", "python3 -I -c 'import json'", "python3 -I - <<'PY'\nprint(1)\nPY",
                  "cat r.json | python3 -I -", "python3 -IS -c 'x'", "python3 -Ic 'x'", "python -u -X utf8 -c 'x'",
                  "python3.12 -I -c 'x'", "python3 <<'PY'\nprint(1)\nPY", "python3 -I <<'PY'\nprint(1)\nPY",
                  "python3 - <<EOF\nEOF", "python3 -I -<<EOF\nEOF", "/usr/bin/python3 -I -c 'x'"]
        scripts = ["python3 scripts/check.py -c x", "python3 -I scripts/check.py", "python3 -m json.tool r.json",
                   "python3 -I -m json.tool", "python3 --version", "ipython -c x"]
        events = []
        for i, cmd in enumerate(inline + scripts):
            events += [tool(f"b{i}", "Bash", {"command": cmd}), result(f"b{i}", "ok")]
        self.assertCounts(self.count(events), Bp_adhoc_python=len(inline))

    def test_smoke_runs_are_skipped_and_out_writes_the_tsv(self) -> None:
        self.count(check("m", MODEL, MODEL_CLEAN))
        (self.runs / "SMOKE-opus-1-worker.jsonl").write_text("")
        out = Path(self.temp_dir.name) / "families.tsv"
        self.assertEqual(0, families.main([str(self.runs) + "/", "--out", str(out)]))
        lines = out.read_text().splitlines()
        self.assertEqual(2, len(lines))
        self.assertTrue(lines[1].startswith("runs-test\tS1-opus-1\t1\t"), lines[1])


AFTER = ("C_root_after_clean_model", "C_root_after_clean_model_batches", "C_after_summary",
         "C_after_summary_batches")


def per_model(directory: Path) -> dict:
    """model -> the four after-column sums over the directory's runs."""
    sums: dict = collections.defaultdict(lambda: [0] * len(AFTER))
    for _, rid, f in families.rows([str(directory)]):
        model = rid.split("-")[1]
        for i, key in enumerate(AFTER):
            sums[model][i] += f[key]
    return dict(sums)


def checks(directory: Path) -> dict:
    """run id -> (C_model_checks, C_root_checks)."""
    return {rid: (f["C_model_checks"], f["C_root_checks"]) for _, rid, f in families.rows([str(directory)])}


def message(text: str, count: int = 1, node: str | None = None, **extra) -> dict:
    return {"severity": "error", "message": text, "count": count, "node": node or f"{MODEL}/n-{text}", **extra}


def sampled_row(name: str, *messages: dict, **extra) -> dict:
    """A perRoot row with problems whose `messages` are given."""
    return {**row(name, errors=sum(m["count"] for m in messages)), "messages": list(messages), **extra}


ROOT_A, ROOT_B = f"{MODEL}/a", f"{MODEL}/b"
UNREACHABLE = message("Error: Unreachable command", count=3, node=f"{MODEL}/a1")  # round 44, S16-opus-1:16


class NodeSampleTest(unittest.TestCase):
    """D119: a node check after a perRoot row that named every text but not every node."""

    def setUp(self) -> None:
        self._tmp = tempfile.TemporaryDirectory()
        self.runs = Path(self._tmp.name) / "runs"
        self.runs.mkdir()

    def tearDown(self) -> None:
        self._tmp.cleanup()

    def count(self, events: list[dict]) -> collections.Counter:
        (self.runs / "S16-opus-1-worker.jsonl").write_text("\n".join(json.dumps(e) for e in events) + "\n")
        return families.rows([str(self.runs)])[0][2]

    def columns(self, answer: dict, ref: str, **extra) -> tuple[int, int]:
        """(C_after_summary, C_after_node_sample) for one perRoot check answered `answer`, then a check of `ref`."""
        f = self.count(check("m", MODEL, answer, perRoot=True) + check("a", ref, NODE_CLEAN, **extra))
        return f["C_after_summary"], f["C_after_node_sample"]

    def test_a1_mps40338_count_above_one_is_sampled(self) -> None:
        f = self.count(check("m", MODEL, ok([sampled_row("a", UNREACHABLE), row("b")], scope="model"), perRoot=True)
                       + check("a", ROOT_A, NODE_CLEAN))
        self.assertEqual((0, 1, 1), (f["C_after_summary"], f["C_after_node_sample"], f["C_after_node_sample_batches"]))

    def test_a2_listed_nodes_are_not_sampled(self) -> None:
        listed = {**UNREACHABLE, "nodes": [f"{MODEL}/a1", f"{MODEL}/a2"]}
        self.assertEqual((1, 0), self.columns(ok([sampled_row("a", listed)], scope="model", nodesPerMessage=5), ROOT_A))

    def test_a3_more_nodes_is_sampled(self) -> None:
        cut = {**UNREACHABLE, "count": 7, "nodes": [f"{MODEL}/a{i}" for i in range(5)], "moreNodes": 2}
        self.assertEqual((0, 1), self.columns(ok([sampled_row("a", cut)], scope="model", nodesPerMessage=5), ROOT_A))

    def test_a3a_object_entries_attribute_the_check_to_their_message(self) -> None:
        # D126 entries are objects: a check of a listed (not the first) node of a node-sampled message
        # is attributed through `nodes[].reference`
        cut = {**UNREACHABLE, "count": 7, "moreNodes": 2,
               "nodes": [{"reference": f"{MODEL}/a{i}", "concept": "Drop", "name": "drop"} for i in range(1, 6)]}
        answer = ok([sampled_row("a", cut)], scope="model", nodesPerMessage=5)
        self.assertEqual((0, 1), self.columns(answer, f"{MODEL}/a3"))

    def test_a3b_count_above_one_without_more_nodes_is_not_sampled_on_a_listing_server(self) -> None:
        # one node, or nodeless model-level items mixed in: the server gives only `node`
        self.assertEqual((1, 0), self.columns(ok([sampled_row("a", UNREACHABLE)], scope="model", nodesPerMessage=5), ROOT_A))

    def test_a4_cut_texts_stay_a_summary(self) -> None:
        answer = ok([sampled_row("a", UNREACHABLE, moreMessages=2)], scope="model", messagesPerRow=1)
        self.assertEqual((1, 0), self.columns(answer, ROOT_A))

    def test_a5_counts_only_rows_stay_a_summary(self) -> None:
        self.assertEqual((1, 0), self.columns(ok([row("a", errors=3)], scope="model"), ROOT_A))

    def test_a6_quick_fix_recheck_stays_a_summary(self) -> None:
        # round 44, S5-sonnet-1:3 -> :8
        fixable = message("The reference  Saffron (ingredient) is out of search scope", hasQuickFixes=True)
        self.assertEqual((1, 0), self.columns(ok([sampled_row("a", fixable)], scope="model"), ROOT_A))

    def test_a7_the_check_is_attributed_to_its_row(self) -> None:
        answer = ok([sampled_row("a", UNREACHABLE), sampled_row("b", message("once"))], scope="model")
        self.assertEqual((1, 0), self.columns(answer, ROOT_B))
        self.assertEqual((0, 1), self.columns(answer, f"{MODEL}/a1"))
        self.assertEqual((1, 0), self.columns(answer, f"{MODEL}/n-once"))
        self.assertEqual((1, 0), self.columns(answer, f"{MODEL}/unlisted"))

    def test_a7_a_root_match_wins_over_its_own_message(self) -> None:
        # the root carries an unsampled message of its own (S5's Salt row), and the row has a sampled one
        answer = ok([sampled_row("a", message("own", node=ROOT_A), UNREACHABLE)], scope="model")
        self.assertEqual((0, 1), self.columns(answer, ROOT_A))

    def test_a8_module_rows_match_by_model_and_ignore_the_module_prefix(self) -> None:
        model_row = {"model": MODEL, "name": "m", "rootsChecked": 2, "errors": 3, "warnings": 0, "messages": [UNREACHABLE]}
        answer = ok([model_row], scope="module")
        self.assertEqual((0, 1), self.columns(answer, f"{MODEL}/deep"))
        self.assertEqual((0, 1), self.columns(answer, "6b0c8e9a-1111-2222-3333-444455556666/" + f"{MODEL}/deep"))
        prefixed = {**model_row, "model": "6b0c8e9a-1111-2222-3333-444455556666/" + MODEL}
        self.assertEqual((0, 1), self.columns(ok([prefixed], scope="module"), f"{MODEL}/deep"))

    def test_a9_a_write_between_resets_the_summary(self) -> None:
        f = self.count(check("m", MODEL, ok([sampled_row("a", UNREACHABLE)], scope="model"), perRoot=True)
                       + [tool("u", "mcp__mps__mps_mcp_update_node", {}), result("u", ok("updated"))]
                       + check("a", ROOT_A, NODE_CLEAN))
        self.assertEqual((0, 0), (f["C_after_summary"], f["C_after_node_sample"]))

    def test_a10_auto_apply_counts_once_then_resets(self) -> None:
        f = self.count(check("m", MODEL, ok([sampled_row("a", UNREACHABLE)], scope="model"), perRoot=True)
                       + check("a", ROOT_A, NODE_CLEAN, autoApplyQuickFixes=True) + check("b", ROOT_A, NODE_CLEAN))
        self.assertEqual((0, 1), (f["C_after_summary"], f["C_after_node_sample"]))


class StudyTranscriptsA9Test(unittest.TestCase):
    """A9's re-run numbers (docs/a9-zsh-globs-and-clean-check-detector-plan.md, Validation)."""

    @unittest.skipUnless(BASELINE_RUNS.is_dir(), "baseline transcripts not found")
    def test_baseline_clean_model_checks_stay_genuine(self) -> None:
        self.assertEqual({"opus": [48, 5, 0, 0], "sonnet": [0, 0, 0, 0]}, per_model(BASELINE_RUNS))

    @unittest.skipUnless((STUDY_RUNS / "runs-r19").is_dir(), "runs-r19 transcripts not found")
    def test_round18_has_only_d83_shapes(self) -> None:
        self.assertEqual({"opus": [0, 0, 1, 1], "sonnet": [0, 0, 1, 1]}, per_model(STUDY_RUNS / "runs-r19"))
        moved = checks(STUDY_RUNS / "runs-r19")
        self.assertEqual({"S2-sonnet-1": (2, 2), "S3-sonnet-1": (1, 1), "S5-opus-1": (2, 0), "S5-sonnet-1": (3, 0)},
                         {rid: moved[rid] for rid in ("S2-sonnet-1", "S3-sonnet-1", "S5-opus-1", "S5-sonnet-1")})

    @unittest.skipUnless((STUDY_RUNS / "runs-r22").is_dir(), "runs-r22 transcripts not found")
    def test_round21_has_no_genuine_c(self) -> None:
        self.assertEqual({"opus": [0, 0, 0, 0], "sonnet": [0, 0, 4, 2]}, per_model(STUDY_RUNS / "runs-r22"))
        expected = {"S1-opus-1": (7, 1), "S1-sonnet-1": (8, 1), "S10-opus-1": (1, 0), "S2-opus-1": (6, 0),
                    "S2-sonnet-1": (2, 3), "S5-opus-1": (3, 0), "S5-sonnet-1": (2, 0), "S6-opus-1": (5, 1),
                    "S6-sonnet-1": (8, 1), "S8-opus-1": (2, 0), "S8-sonnet-1": (2, 0)}
        moved = checks(STUDY_RUNS / "runs-r22")
        self.assertEqual(expected, {rid: moved[rid] for rid in expected})


class StudyTranscriptsS25S29Test(unittest.TestCase):
    """The MG_* columns on the 2026-10-31 rehearsal (archive/runs/s25-s29), as its evaluators read the runs."""
    RUNS = STUDY_RUNS / "archive" / "runs" / "s25-s29"

    def setUp(self) -> None:
        if not self.RUNS.is_dir():
            self.skipTest(f"{self.RUNS} not present")
        self.rows = {rid: f for _, rid, f in families.rows([str(self.RUNS)])}

    def test_published_cells_keep_and_replace(self) -> None:
        f = self.rows["S25-opus-1"]
        self.assertEqual((2, 0, 0, 1, 1, 1, 0), (f["MG_deprecate_calls"], f["MG_structure_deletes"],
                         f["MG_tighten_in_place"], f["MG_pure_scripts"], f["MG_move_child"], f["MG_move_ref"],
                         f["MG_console_runs"]))
        f = self.rows["S26-opus-1"]
        self.assertEqual((1, 2, 1, 1, 0), (f["MG_move_concept"], f["MG_move_prop"], f["MG_substitute_menu_writes"],
                                           f["MG_virtual_package_writes"], f["MG_substitute_menu_legacy"]))
        f = self.rows["S27-opus-1"]
        self.assertEqual((1, 0, 1, 1), (f["MG_class_scripts"], f["MG_pure_scripts"], f["MG_check_method_writes"],
                                        f["MG_apply_with_errors"]))

    def test_local_cell_uses_the_console_and_no_migration(self) -> None:
        f = self.rows["S28-opus-1"]
        self.assertEqual((2, 2, 2, 1, 0, 0, 0), (f["MG_console_runs"], f["MG_console_write_cmds"],
                         f["MG_structure_deletes"], f["MG_tighten_in_place"], f["MG_migration_models"],
                         f["MG_run_apply"], f["MG_sandbox_node_writes"]))

    def test_unknown_status_cell_takes_the_published_route(self) -> None:
        f = self.rows["S29-opus-1"]
        self.assertEqual((1, 0, 1, 1), (f["MG_deprecate_calls"], f["MG_tighten_in_place"], f["MG_move_ref"],
                                        f["MG_run_apply"]))
        # its first step was a plain project dump, which is orientation, not a search for a build script
        self.assertEqual([0] * 5, [self.rows[r]["MG_publication_probe"] for r in sorted(self.rows)])


if __name__ == "__main__":
    unittest.main()

