# Current fixture tarballs

The only record of a current tarball's sha256. Rebuild notes point here instead of copying the hash.
Files live in `~/MPSProjects/mcp-study/fixtures/`, not in git. An empty project is synthesized by
`scripts/new_study_project.py` and has no tarball.

| fixture | sha256 | date |
|---|---|---|
| `expressions` | `5c0720b056207ea7987ab7729cd408b12ac4b02c6ec90170667ac0dfc69b8b40` | file date not separately documented |
| `flow-java` | `027d26ec143b71461851d3d6fd81c209df86ed622dd0598d25b786a70c045b41` | file date not separately documented |
| `alerts` | `7557fde745c46c15e5a0589358fedcc88dadbb0601f8d783d8ef7c4155d3a801` | 2026-11-01 (base of `alerts2`; ad-hoc editor exercises E1–E4) |
| `alerts2` | `0db5f86f350f5a47c3f79516d3f96b1c54f313903faa2cebab181e35bb28b7a6` | 2026-11-01 (S31, S33, S38a; base of `alerts2-broken` and `alerts2-unmute`) |
| `alerts-build` | `6e3ed251d9d56639b629f0f80c6086f24d6bb5412a8d7544d1e900fa0075582c` | 2026-12-07 (S59; `alerts2` + `java/alerts-cli/src/…/Main.java`, recipe `inputs/s59/FIXTURE.md`; no MPS call) |
| `alerts-report` | `ac5aaecef01a5fee59b304c556e0971ec67f1f3d627fc741dcfa1af9c56bc46c` | 2026-12-07 (S60; `alerts-build` without `java/`, plus the plugin-only `AlertsBuild` script and `mcp.study.alerts.report`, made in the G32 walk; recipe `inputs/s60/FIXTURE.md`, from the snapshot `archive/g32-fixture-snapshot-2026-12-07.tar.gz`, sha256 `c6985984…25bc5f75`) |
| `alerts2-broken` | `96631ae2acf303e1ec96a8914dc17cf9887361c49857fbcac11205263c7007b2` | 2026-11-01 (S34) |
| `alerts2-unmute` | `000769424ec1360f0b0b3a4af4774103ea427ffa4a62e50d7c4d8cd97f685586` | 2026-12-05 (S49; `alerts2` + intentions model with the planted `UnmuteAlert`, recipe `inputs/s49/FIXTURE.md`; MPS 261.25134 from sources) |
| `alerts2-compact` | `69849f69cd2027b047f0296b5859b1962a47d78563a8e0c0484723dcc424ccdb` | 2026-11-09 (S38b; the audited H1-opus-2 scratch) |
| `alerts3` | `54fbd2302d3648e2f9c595aa19e16c523370b3b0c7b8bf574e75b98653a88895` | 2026-11-11 (S39a; `alerts2-compact` + book `Night`, recipe `inputs/s39/FIXTURE.md`) |
| `alerts3-broken` | `812229f04228498d65e8426e9b25206cb77b6bf4acd7cbbc8615ea86a773f1af` | 2026-11-11 (retired; S39b rev. 3; `alerts3` + reference Triage view + seeds D-A…D-F, `inputs/s39/FIXTURE.md`) |
| `alerts3-hard` | `62df2d48a48057e8214f43986119dc69c0fed614fcf25b45555a50834b438f8a` | 2026-11-11 (S39b rev. 2; `alerts3` + reference Triage view + seeds H1–H5, D-C, D-D, D-F, `inputs/s39/FIXTURE.md` Step 4) |
| `control` | `a1d68fb0000afa311cff10c17220c4e93155b98abdadbeb28c332e3482f86107` | 2026-12-05 (S48; `mcp.study.control` with `loop` / `when` and no dataflow aspect, sandbox `Samples`, recipe `inputs/s48/FIXTURE.md`; MPS 261.25134 from sources) |
| `fleet` | `2c813cea120ec6afb6bd4cfb0a266586a89b59217b90b7096f6b593c1d8f8ba7` | 2026-10-31 |
| `flows-gen` | `af093a666e49b573bbacf1155ea94080349c2f957c9a6eabb5115739995ed8cc` | 2026-10-30 |
| `flows-notes` | `eb660a181f6f708e3219029670c82807527cb01a9cedf018b19231e0f7a39183` | 2026-12-07 (S54; `flows-gen` with the rule order undone, the attribute `StepNote` and notes on three steps; recipe `inputs/s54/FIXTURE.md`; MPS 261.25134 from sources) |
| `calc` | `9f7c9140b888a9c9a4d9ae364ab2e8ad2b2b6a6e3c93e4c7e88d40f183d42303` | 2026-12-07 (S55; `mcp.study.calc` with structure, editors and the `ListType.getPresentation()` behavior, an empty typesystem model, sandbox sheet `Budget`; recipe `inputs/s55/FIXTURE.md`; MPS 261.25134 from sources) |
| `calc-typed` | `0e767aea0f19cb6f13f34eb63223f0934d196c50f3c2bd469fedb3e5ef961a68` | 2026-12-07 (S56; `calc` plus S55's reference typesystem, the concepts `HoursLiteral`, `HoursType`, `EqExpr`, `PriceType`, `CastExpr` with editors, the rule `typeof_CastExpr`, eight entries appended to `Budget`; recipe `inputs/s56/FIXTURE.md`; MPS 261.25134 from sources) |
| `calc-fn` | `41038115a1883fd99415a9dc87b9c4fc63041076736ebeb724661eb790c89791` | 2026-12-07 (S57; `calc-typed` plus S56's reference typesystem, the concepts `RangeLiteral`, `RangeType`, `SumExpr`, `AvgExpr`, `RoundExpr`, `AbsExpr` with editors, the rules `typeof_RangeLiteral` and `Range_extends_List`, thirteen entries appended to `Budget`; recipe `inputs/s57/FIXTURE.md`; MPS 261.25134 from sources) |
| `kaja-dataflow` | `e8ee8fc579774969e883d18326243075a1fa16666409e3804dac446899406aec` | file date not separately documented |
| `kaja-dataflow-2` | `47964de81ba0999d06db198f12ec603492412fbc91454f64d048536160113acf` | file date not separately documented |
| `kaja-editor` | `8a64206f7adac869e93c812fa7faf3019337f0595744b756505a26f12ae1c312` | 2026-11-01 (S35) |
| `kaja-build` | `9e47ad47f886bdf85aac167e7546d67afa9db2293a50f1d7c537751e7df6cfb7` | 2026-11-24 (S40a, S40b; `samples/robot_Kaja` at `b2b3c24ae8d8`, made with MPS 261.25134 from sources) |
| `loans` | `a1dd53cc86df503c25fd523513d54fc0064425073b8a0d1e89ab859218870711` | 2026-10-31 |
| `meters` | `8e0423dd014790f1eff848028419d8e3de5475d0c887ebb8ea0136ee660c8cb7` | 2026-12-06 (S51; `mcp.study.meters` + `mcp.study.meters.billing` with a sandbox, billing's id ordered first in MPS's script hash order, recipe `inputs/s51/FIXTURE.md`; MPS 261.25134 from sources) |
| `meters-r1` | `e75636b1d8fa0cc9ca2e30a28db3805fd11f8a4100fdd9cf2c1793011d3dd3c7` | 2026-12-06 (S51 revision 2; `meters` + release 1 shipped: `Site.address_old` deprecated with `MoveAddress`, enum `Tariff`; **pair** with `meters-customer`; recipe `inputs/s51r2/FIXTURE.md`; MPS 261.25134 from sources) |
| `meters-customer` | `fae0d20cd8b9a8afa070a1af4ba365f7e69084865da7604567f7f91615afd6e4` | 2026-12-06 (S51 revision 2 probe; the solution `mcp.study.meters.customer` alone, stamps 0/0; **pair** with `meters-r1`, works only with its ids) |
| `meters-r2` | `3801dbc56a86384779f4ad8fcc8593c403e3f576ab1e8609d7d6bc5c57aff7e7` | 2026-12-06 (S52; `meters-r1` + release 2 shipped (S51 r2's reference solution), the in-project customer `mcp.study.meters.customer` on release 1 (stamps 1/0) and `ReadingUpgrade`; recipe `inputs/s52/FIXTURE.md`; MPS 261.25134 from sources) |
| `recipes` | `40f91e40596ec449625663e92658c16336ff4da75dd3a008824a45b0c440ce81` | 2026-09-24 (the r3/r4/r12 copy; the 2026-09-16 file pinned before was `recipes-full` plus a doc surface, now `archive/fixtures/wrong-recipes-2026-09-16/`) |
| `recipes-editor` | `fb40e0c196cd14f25a39d5e0bbd1f579552c92d2340da871f14ab29d893dbaa5` | 2026-11-01 (S32) |
| `recipes-broken` | `0dc4878ee65187a3cf227730e79aa0827f5a2d55660e5c035e02e4d774893bf1` | file date not separately documented |
| `recipes-full` | `37d9c83af98f27514534086edff4181b9faaa3e0156dc98dd0e27f91a7df5953` | file date not separately documented |
| `recipes-gen` | `e9fd62584d0c0358affd82d729662197c1871d6a5a62618d2c421744092a96f3` | 2026-10-29 |
| `recipes-gen-broken` | `a0370dbd8445e098dd7fdad6988c0d5c66e2a4d63363e64aea1ecef3b303c6ce` | 2026-11-02 (S36) |
| `recipes-xmodel` | `3740034f492fe88518114d218856968ac68f7db53d04472185d0e1636b0e5a20` | 2026-12-06 (S53; `recipes-gen` + the `recipeClass` label and a `map Cookbook` rule with a label lookup, cookbook `WeeknightBasics`; recipe `inputs/s53/FIXTURE.md`; MPS 261.25134 from sources) |
| `recipes-tools` | `9049a6da7e985bbc287e0715d51cea5f1e20d3982c192ca5bd0f8c8352e87a17` | 2026-12-07 (S58; `recipes-gen` + the solution `mcp.study.kitchen.tools` compiled outside MPS, `PantryReport` and `lib/pantry-stock.jar`; recipe `inputs/s58/FIXTURE.md`; MPS 261.25134 from sources) |
| `recipes-planner` | `c54e48ba0765caf6226d28b53c955792c69015bd5c1d482630872131610b5a97` | 2026-12-01 (S42; `recipes-full` + brunch data + `PlannerTest`, recipe `inputs/s42/FIXTURE.md`) |
| `recipes-misgen` | `ec971bc6005223ae608ae37b30851aabdc2f0eb0710b84a299b3448cc8709199` | 2026-10-23 |
| `shifts` | `f5e15bf37f5c80301c80c824327419ff1d641db3614b8a02f2a5bde8bba3bc35` | 2026-10-31 |
| `statechart` | `d9dd23be9843b99d2487caae16601648290062c2b042eebc545a83fe21c7820e` | file date not separately documented |
| `tickets` | `6d45a25cb5c7c85fed139a08f9de89322b1e99c385bafa8fa49a02c1921e732b` | 2026-10-31 |
| `venues` | `04c960578e54743b9ff5e0935e7cde2df4badfdf6dc3428c146684b4c5b2819e` | 2026-12-05 (S47; four languages with two planted extension problems, recipe `inputs/s47/FIXTURE.md`; MPS 261.25134 from sources) |

The current `statechart` file is the copy shared by the later `fixtures-r8` and `fixtures-r12` archives. The older `fixtures-r6` copy differed and was not promoted; it remains under `archive/fixtures/r6/`.

## `dist/` for S40a and S40b (outside the tarballs)

`~/MPSProjects/mcp-study/dist/` on the observer machine, as of 2026-11-24 (variant G):

| link | target | build | source |
|---|---|---|---|
| `dist/MPS` | `dist/MPS-2026.1.2/MPS 2026.1.2` (unpacked `MPS-2026.1.2.zip`) | `MPS-261.27258.1085` | `https://download.jetbrains.com/mps/2026.1/MPS-2026.1.2.zip`, sha256 `adcc8a2bfd1f6f32518e386c523f608aba157fdb41ab503372fbcf7a9365d75d` (matches the published `.sha256`), 699,807,194 bytes, kept in `dist/dl-2026.1.2/` |
| `dist/jdk` | `~/Library/Java/JavaVirtualMachines/jbr-25.0.4/Contents/Home` | JBR 25.0.4 | the machine's JBR |
