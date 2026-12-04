# S41 done criteria — Gateway sites: TextGen only, one nginx-style file per site

**Status: drafted 2026-11-30 for coverage gap G1 (`../../instructions/defects.md`); the design had three review rounds and
was settled. Observer walk the same day: the reference solution makes on the first try, and both files match the answer
key byte for byte in about 30 MPS calls by an observer who knew the design. The walk also live-checked D164–D168, and the
`mps-aspect-textgen` skill was corrected before the rehearsal. Rehearsal 1 (2026-11-30, `runs-s41`, effort medium): `S41-opus-1`
PASS in 62 tool calls (47 MPS), `S41-sonnet-1` PASS in 71 (45 MPS); both made each module once, green the first time,
and read no MPS sources. Changes from it:
- Criterion 3's observer replay could not run (D169) and was replaced by a read-only check: mtimes, the write scan
  and the call-log order.
- Criterion 4's Upstream-area and Base-component items were aligned with the prompt: the block may be written in the
  rule's body, and the answer may come back through an argument or a local alias.
- Criterion 1 names the tool for superconcepts.
- Prompt step 4 now says to make after the last model change.

Rehearsal 2 (2026-11-30, final prompt, effort medium): `S41-opus-2` PASS in 62 tool calls (42 MPS), `S41-sonnet-2`
PASS in 59 (35 MPS). Sonnet's first solution make hit a TextGen exception that the make reported as `success:true`
(missing `InstancePerUnitContextObject`; D170). The skill gained the matching failure row, and criterion 3 defines a
successful make. Neither change touches the prompt. **Prompt frozen 2026-11-30** (`worker_prompt.md` sha256
`2bc2a60baa63a063d737503666c6d2470a7a549d2e39e2787e8872328ce26057`).

## Fixture

`empty-project` (synthesized). Greenfield: language `mcp.study.gateway` (no generator), solution
`mcp.study.gatewaydemo`, model `mcp.study.gatewaydemo.sites`. The answer key:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s41/shop.conf` | `245b943fe265e95571abae05b55f3ad03940fd22c909980893f16bf0190fa63c` |
| `../../fixtures/inputs/s41/docs.conf` | `f79998ed23711fdcec54127aaadf5e4533339ab0c7c604e003a2c188d7d285ff` |

The prompt shows `shop.conf`; `docs.conf` is not shown.

## Topics forced

- A `ConceptTextGenDeclaration` for a file-generating root, with `filename` and `extension` functions.
- `textGenBlock` bodies with `ConstantStringAppendPart`, `NodeAppendPart`, `CollectionAppendPart` (`withSeparator`)
  and `NewLineAppendPart`.
- Indentation through `WithIndentOperation` / depth statements plus `IndentBufferOperation` or the `withIndent` part
  flag, with the depth kept **per text area**.
- A `TextUnitLayout` with at least 2 `LayoutPart`s, and an `AppendOperation.textArea` that names a part other than the
  `active` one.
- A `LanguageTextGenDeclaration` holding a `UnitContextDeclaration` and an `OperationDeclaration` that per-concept
  rules call through an `OperationCall` part. The operation may delegate to a private `UtilityMethodDeclaration`. A
  per-concept rule can reach the context object only this way: `UnitContextReference` and `UtilityMethodCall` do not
  resolve outside the base component.
- An `InstancePerUnitContextObject` on the root's declaration.
- One shared escaping function.
- Body dispatch to the concrete concept. For `SecretHeader`, either the superconcept's rule or its own rule that calls
  shared code (recorded).

Not forced: attributes, `write`, `found error`, `filePath`, `encoding`, a shared `location` frame.

## Criteria

The observer works read-only, with `projectPath` = the run project dir. Files are read on disk with `find`, `stat`, `cmp`
and `diff`. Text gen roots are read with `print_node` AGENTIC VIEW or `get_compact_project_structure` on the root, one root at a time
(a whole-model print is cut). PLAIN TEXT hides
`textArea` and `withIndent` and shows editor spacing (`with  `, `new  ArrayList`) that is not in the model, so it does not
decide the two-space, upstream-area or separator items. Use JSON for references and flags.

1. **Structure.** Check the concepts and roles of step 1 with `mps_mcp_get_concept_details` and `languageRefs`
   (properties, cardinalities, abstract and rootable flags), and the superconcepts and each concept's own members with
   `mps_mcp_get_compact_project_structure` on the structure model (`shape` shows neither):
   - names, property types and child cardinalities;
   - `Site` is rootable and named, and `Route` is abstract;
   - `SecretHeader`'s superconcept is `Header`, and it has no properties or links of its own;
   - `ProxyRoute` and `StaticRoute` extend `Route`.

   The language has no generator module (an empty generator is accepted and recorded). The samples are the two `Site`
   roots with the values of step 2, and the value of `X-Api-Key` is exactly the 6 characters `k\ey"7` (JSON print).
2. **Files.** `<project>/**/mcp.study.gatewaydemo/source_gen/mcp/study/gatewaydemo/sites/` holds exactly two `*.conf`
   files, and `cmp` finds them equal to the answer-key files. On a mismatch, record `diff -u` and `od -c` of the first
   line that differs.
3. **MPS wrote them, from the final models** (read-only; single pass):
   - **Before touching anything**, `stat` the two `.conf` files and the model's
     `source_gen.caches/mcp/study/gatewaydemo/sites/generated` as epoch seconds (`stat -f %Fm` on macOS,
     `stat -c %.9Y` on Linux). A MAKE is **successful** when it answers `success:true` and its `details` hold no
     `ERROR` entry (a TextGen exception is reported only there, D170). Each `.conf` file must fall within one second of
     a successful MAKE covering the solution in
     `$RUNS/<id>-server.jsonl`: the window is `[ts − ms − 1 s, ts + 1 s]`, with the call log's `ts` (UTC, written when
     the call ends) converted to epoch seconds. None may be later than the last such MAKE. `generated` may be older than
     the files when a later make left its content unchanged (same `modelHash`), but it may not be later than the last
     make. A later MAKE that answers "Nothing to make" writes nothing; it neither provides the window nor fails the
     check.
   - The `generated` file lists both files (`<files names="docs.conf:shop.conf" />`).
   - No worker tool call wrote into `source_gen` or `source_gen.caches`. Check:
     - Write/Edit calls in the transcript;
     - Bash: redirects, `cp`, `mv`, `tee`, `sed -i`, and script bodies (`open(…, "w")`, `json.dump`, `python -c`),
       resolving every relative target against the shell's current directory at that step;
     - `create_new_file`, `execute_run_configuration` and `mps_mcp_run_console_command` calls in the server log and
       the transcript.

     Writes whose target is outside the project (blueprint temp files, `$TMPDIR`, `/tmp`) need no further check.
   - In `$RUNS/<id>-server.jsonl`, the last successful MAKE covering the language comes after the last write to any
     model of `mcp.study.gateway`. The last successful MAKE covering the solution comes after that and after the last
     write to `mcp.study.gatewaydemo.sites`. A later write without a later make means the files may come from older
     models, and fails this criterion. A "Nothing to make" answer counts as a make here, because it confirms that
     nothing changed since the last generation.
     - A MAKE **covers** a module when its `modules` name the module (by name or by module reference), when its
       `models` name every model of the module, or when it is a `wholeProject` make.
     - A **write** is every MPS MCP call that changes a model, for example `insert_root_node_from_json`,
       `update_root_node_from_json`, `update_node`, `create_root_node`, `alter_structure`, `parse_java_and_insert`,
       `alter_nodes` MOVE_CHILD / MOVE_NODE_TO_PARENT / COPY_NODE / FIX_REFERENCES, `apply_intention`,
       `run_console_command`, `run_migrations` APPLY, `scaffold_editor`, `create_model`, `model_used_language`,
       `model_dependency` and `update_model`. Module-level calls (`create_module`, `module_dependency`,
       `update_module`, `update_module_facet`) after the last make are recorded, not failed.
     - Match each write to its model through the transcript's arguments.

   (Until 2026-11-30 this criterion was an observer replay: delete the files, rebuild, compare. In `S41-opus-1` no
   MAKE, rebuild or model-scoped, rewrote the deleted files (D169), so the replay cannot work.)
4. **Mechanisms.** These gate; when one fails, record the alternative the worker took.
   - **Root.** The `Site` `ConceptTextGenDeclaration` has:
     - a `filename` function that lower-cases `node.name`;
     - an `extension` function that returns `"conf"` (a `filename` that returns `"….conf"` fails this item);
     - a `layout` with at least 2 `LayoutPart`s;
     - an `InstancePerUnitContextObject` in `contextObjects` whose `context` is a `UnitContextDeclaration` of the
       language's `LanguageTextGenDeclaration`.

     Its body has no access to `targets` and no reference to `ProxyRoute` or `StaticRoute`; appending `node.routes` is
     fine. It calls no base-component operation that appends `upstream `.
   - **Base component.** There is exactly one `LanguageTextGenDeclaration`, and it holds the `UnitContextDeclaration`.
     - The text after `pool_` and the "new pool" decision both come from method calls on the context object: on a
       `UnitContextReference`, or on a local variable initialised from one. When one such call fills a result object,
       the rule may read the answer through that object's getters or fields.
       Those calls sit in a base-component operation that the `ProxyRoute` rule calls through an `OperationCall`, or in
       a utility function that such an operation calls. The operation may append the result or hand it back to the
       rule through an argument it fills in (for example an `int[]` or a result object); record which. A behavior method that receives
       the object from such an operation is accepted too; record it.
     - The textGen and behavior models contain no static field holding pool state.
     - They contain no query on node position: `node.index`, `prev-siblings` / `next-siblings`, `indexOf` on `routes`
       or another node list, or a walk over `ancestor<Site>.routes`.
     - The context class's own collections (a list or map, with `indexOf` on its keys) are fine.
   - **Upstream area.** The text `upstream ` is appended only in the `ProxyRoute` rule's own body or in base-component
     code it calls (record which). It is written while a `LayoutPart` of the `Site` layout other than the `active` one is
     current: either by an `AppendOperation` whose `textArea` is that part, or by code called as a part of such an
     append (an operation or a utility function of the base component; record which). The prompt says the proxy route's text gen
     writes the block, so all of these are allowed.
   - **Indentation.** The nesting comes from `WithIndentOperation` (paired `IncreaseDepth`/`DecreaseDepth` is accepted
     and recorded), together with `IndentBufferOperation` or the `withIndent` flag on a part (accepted, recorded). In the
     textGen model, no `ConstantStringAppendPart` value and no BaseLanguage `StringLiteral` contains two spaces in a row,
     and no helper builds runs of spaces. Single spaces such as `" {"` or `' "'` are fine.
   - **Host list.** The hosts after `server_name` come from one `CollectionAppendPart` over `node.hosts` with
     `withSeparator: true` and separator `" "`. A loop with a conditional separator fails this item.
   - **Escaping once.** The `\` / `"` replacement code occurs once in the language. Both the header rule and the
     static-route rule call it. Record where it lives: a base-component operation (as an `OperationCall` part), a utility
     function behind such an operation, a class in the textGen model (a `StaticMethodCall`), or a behavior method.
   - **`SecretHeader`** (gate, and record the route).
     - Exactly one place writes `add_header`.
     - Accepted: (i) `SecretHeader` has no `ConceptTextGenDeclaration` and inherits `Header`'s rule; or (ii) it has one
       that only calls base-component code that `Header`'s rule calls too.
     - Fails: a second body that writes `add_header` itself, or a declaration with an *empty* `textGenBlock`. That
       declaration hides the inherited rule, so the line goes missing, which criterion 2 also catches. A declaration
       with *no* block on this non-root concept is the error "Missing text generator code block", which criterion 5
       catches.
5. **Clean.** `check_root_node_problems` reports 0 errors on the textGen, structure and `mcp.study.gatewaydemo.sites`
   models.

Pass = criteria 1–5. Also accepted, and recorded: the `location` frame written per sub-concept, through a `Route` rule,
or through shared code; the empty line printed from any area; any area names.

## Process signals

- Reads in `mps-aspect-textgen` (files and bytes), and whether the reading reached `layout-and-context-objects.md`,
  `indentation-model.md` "Depth and text areas" and `dispatch-and-base-component.md`.
- **Reads of MPS sources** (lesson 47), especially `TextGenRegistry`, `TextAreaImpl`, `TextBufferImpl`,
  `BaseLanguageTextGen` and `ClassifierUnitContext`. Each cluster points to a doc gap; map it to D164–D168.
- The `SecretHeader` route (D164).
- Depth handling in the upstream area (D165, D167): a `decrease depth` before the block, or a `with indent` around the
  area append (which indents the wrong area).
- A context reference or a `UtilityMethodCall` placed in a per-concept rule (D166, D168), and the turns spent on the
  error that follows.
- Time spent on the harmless "references across templates for different roots" make warning.
- Whether the worker compared the files byte for byte (`cmp`, `diff`, `od`), or only looked at them.
- The number of makes before the first green one, `cmp`/`diff` loops before the first match, and `print_node` calls on
  `jetbrains.mps.baseLanguage` text gen roots.

## Isolation

Greenfield ids (`mcp.study.gateway*`), with no overlap with any other cell. No restart is needed before it.

## Risks

- **Indenting the upstream block.** Statements that change depth act on the area that is current when they run.
  `append to AREA { … }` makes the area current only while its own parts are evaluated, so
  `with indent { append to UPSTREAMS {…} }` indents the BODY area. The walk's route was
  `append to UPSTREAMS { {upstream pool_} … $list{route.targets} {}} \n }`, inside a base-component utility function,
  with the `Target` rule doing `with indent { indent buffer ; append {server } ${node.address} {;} \n ; }`.
- **File end.** MPS adds nothing to a text unit, so the final LF is the worker's own `\n` (item 3b asks for it). The
  indent is fixed at 2 spaces, and the separator is the system's, which is LF on the study's macOS and Linux hosts.
- **Context instance.** `UnitContextDeclaration.instance` is a `ClassConceptUnitContext` with a `classifier` reference.
  The class is a BaseLanguage class in the textGen model. Its constructor takes no argument or one node-typed argument.
- **Make warning.** The language make prints "references across templates for different roots are not allowed …
  contextObjectInstance_<name>" whenever a root attaches a context object (not before). It is harmless (walk: make
  successful, output correct).
- **Size.** The walk took about 30 MPS calls with a known design. The first estimate was 100–160 tool calls (S20:
  101–132); rehearsal 1 took 62 and 71. If a
  rehearsal goes past 60 min, demote items in this order to recorded only:
  1. the `SecretHeader` gate;
  2. the escaping in `root` (header values only).

  Keep the deduplication.
