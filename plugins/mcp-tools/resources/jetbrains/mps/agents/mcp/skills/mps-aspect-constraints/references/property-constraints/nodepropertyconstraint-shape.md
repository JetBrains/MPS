## Shape of `NodePropertyConstraint`

`NodePropertyConstraint`:
- `applicableProperty` — ref to the `PropertyDeclaration`
- `propertyGetter` — `ConstraintFunction_PropertyGetter` body; returns what the editor shows / callers read
- `propertySetter` — `ConstraintFunction_PropertySetter` body; receives `propertyValue` and `node`, stores transformed value (e.g. clamp, normalize, parse)
- `propertyValidator` — `ConstraintFunction_PropertyValidator` body; returns `boolean`; rejects invalid user input without storing

Available parameters inside the body (concept FQNs under `jetbrains.mps.lang.constraints.structure`):
- `node` — `ConstraintsFunctionParameter_node` — the owning node (typed)
- `propertyValue` — `ConstraintsFunctionParameter_propertyValue` — candidate value (setter/validator)

> **⚠ Watch out — naming inconsistency**: property-constraint parameters use `Constraint**s**FunctionParameter_*` (plural `Constraints`), while most placement-rule parameters in `references/canbe-rules.md` use the singular `ConstraintFunctionParameter_*`. The only placement-rule parameter that follows the plural form is `ConstraintsFunctionParameter_node`. Copy the FQNs exactly — a missing or extra `s` silently fails to resolve and the blueprint will be rejected.

Use setters for normalization (trim, clamp, uppercase), validators for pure acceptance checks, getters only when the stored value differs from the displayed value. The body's trailing expression is the returned value — no explicit `return` keyword is required on a validator/getter.

**Where the bodies run.** Getters, setters and validators run for the editor and for smodel code: `node.prop = x` and `node.prop` go through `SNodeAccessUtil`, which calls the setter or getter, inherited ones included (the rule may sit on a superconcept or on an interface that declares the property). The MCP write tools (`mps_mcp_update_node` `SET PROPERTY`, blueprint property values in `mps_mcp_update_node`, `mps_mcp_insert_root_node_from_json`, `mps_mcp_update_root_node_from_json`, `mps_mcp_insert_console_command_from_json` and the `name` of `mps_mcp_create_root_node`) run them too by default: a value is checked like editor input (data type, then validator) and, if it passes, written through the setter (`limit` `-3` becomes `0` under a clamping setter); a value that fails is not written, and a warning says so. Pass `runConstraintHandlers=false` to store the raw value instead; a rejected value then surfaces only in the next `check_root_node_problems`. Smodel code is not validated: `node.prop = x` runs the setter but not the validator. `mps_mcp_print_node` reads through getters.
