#!/bin/bash
# usage: variants_fn.sh <proj> <variant-spec>...   (a spec is comma-joined variants, "ref" for none)
P=$1; shift
cd ~/MPSProjects/mcp-study/build
for spec in "$@"; do
  v=${spec//,/ }; [ "$spec" = ref ] && v=""
  python3 calc_fn_reference_ts.py "$P" $v > /tmp/install-$spec.txt 2>&1
  tail -1 /tmp/install-$spec.txt | cut -c1-120
  python3 fn_probe.py "$P" > /tmp/probe-$spec.txt 2>&1
  echo "== $spec"; diff /tmp/probe-ref.txt /tmp/probe-$spec.txt
done
