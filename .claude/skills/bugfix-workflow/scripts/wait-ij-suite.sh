#!/bin/sh
# Waits for an IDEA JUnit suite run started with execute_run_configuration(waitForExit=false).
#
# Usage:
#   sh wait-ij-suite.sh <fullOutputPath> <LastSuiteClass> <SuiteMainClassFQN> [timeoutSec=3600] [jvmGraceSec=300]
#   sh wait-ij-suite.sh --running      # lists running IDEA test JVMs; exit 0 when none, 1 otherwise
#
#   fullOutputPath   the ij_run__*.log returned by execute_run_configuration
#   LastSuiteClass   simple name of the last class that runs: the last entry of @Suite.SuiteClasses (a package prefix
#                    and a trailing ".class" are ignored); for an MCP_TESTS selection, the sub-suite holding the last
#                    selected class; "-" for a run of one test class or method (IDEA then writes the class's
#                    testSuiteFinished after every method): the script waits for the test JVM to exit instead
#   SuiteMainClass   e.g. jetbrains.mps.testsuites.PlatformTestSuite
#
# Prints one line and exits:
#   0  FINISHED (or EXITED for "-": the JVM is gone, read the verdict from the log)
#   2  ABORTED: the JVM is gone without the marker
#   3  NO_JVM: none seen within the grace period (not started, or ended before the first poll) - check the log
#   4  TIMEOUT: the JVM keeps running
#   5  MULTIPLE_JVMS: more than one test JVM for that main class
#   64 usage error
# Run it as a file with Bash run_in_background (or as a Monitor command), in a call of its own: a shell command line that
# itself contains "/java ... JUnitStarter ... <FQN>" would be taken for the test JVM. It leaves no processes behind.
#
# Why not ps/pgrep on the suite name or tail -F: the suite name also matches NoPlatformTestSuite and every waiter
# (and orphaned waiter) whose command line holds the ij_run__<Suite>_*.log path; `tail -F log | grep | while ... exit`
# leaves tail running forever; and procps pgrep -f sees only the first 4 KB of the ~48 KB JVM command line.
# The JVM is found by its full command line (java binary ... JUnitStarter ... <FQN>) and then tracked by PID.

STARTER=JUnit""Starter

jvms() {
  ps -A -ww -o pid= -o args= 2>/dev/null | RE="$1" awk 'BEGIN { re = ENVIRON["RE"] } $0 ~ re { print $1 }'
}

if [ "$1" = "--running" ]; then
  found=$(ps -A -ww -o pid= -o args= 2>/dev/null | S="$STARTER" awk '
    BEGIN { s = ENVIRON["S"] }
    $0 ~ "/java .*" s " " { i = index($0, s); print $1, substr($0, i, 200) }')
  if [ -z "$found" ]; then echo "no test JVM running"; exit 0; fi
  printf '%s\n' "$found"; exit 1
fi

if [ $# -lt 3 ]; then
  echo "usage: sh wait-ij-suite.sh <fullOutputPath> <LastSuiteClass> <SuiteMainClassFQN> [timeoutSec] [jvmGraceSec] | --running" >&2
  exit 64
fi
LOG=$1; LAST=${2%.class}; LAST=${LAST##*.}; MAIN=$3; LIMIT=${4:-3600}; GRACE=${5:-300}
[ "$2" = "-" ] && LAST=-
case "$LAST" in -) ;; ''|*[!A-Za-z0-9_\$]*) echo "usage: <LastSuiteClass> must be a simple class name, got '$2'" >&2; exit 64 ;; esac
case "$LIMIT$GRACE" in *[!0-9]*) echo "usage: timeoutSec and jvmGraceSec must be whole seconds" >&2; exit 64 ;; esac
MARK="##teamcity[testSuiteFinished name='$LAST'"
MAIN_RE=$(printf '%s' "$MAIN" | sed 's/[][\.^$*+?(){}|]/\\&/g')
JVM_RE="/java .*$STARTER .* $MAIN_RE(,| |\$)"
start=$(date +%s); pid=

seen() { [ "$LAST" != "-" ] && [ -f "$LOG" ] && command grep -qF -- "$MARK" "$LOG"; }

while :; do
  if seen; then echo "FINISHED: $MARK"; exit 0; fi
  now=$(date +%s)
  if [ -z "$pid" ]; then
    pids=$(jvms "$JVM_RE")
    if [ "$(printf '%s\n' "$pids" | grep -c .)" -gt 1 ]; then
      echo "MULTIPLE_JVMS: test JVMs for $MAIN:" $pids; exit 5
    fi
    pid=$pids
    [ -n "$pid" ] && echo "test JVM pid=$pid" >&2
    if [ -z "$pid" ] && [ $((now - start)) -ge "$GRACE" ]; then
      echo "NO_JVM: no test JVM for $MAIN after ${GRACE}s (check the log)"; exit 3
    fi
  elif ! kill -0 "$pid" 2>/dev/null; then
    sleep 5
    if seen; then echo "FINISHED: $MARK"; exit 0; fi
    if [ "$LAST" = "-" ]; then echo "EXITED: test JVM $pid is gone; read the verdict from $LOG"; exit 0; fi
    echo "ABORTED: JVM $pid exited without $MARK"; exit 2
  fi
  if [ $((now - start)) -ge "$LIMIT" ]; then
    echo "TIMEOUT after ${LIMIT}s (JVM pid=${pid:-none} keeps running)"; exit 4
  fi
  sleep 10
done
