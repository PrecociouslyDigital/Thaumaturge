#!/usr/bin/env bash
# Starts the dev server, waits until it has loaded a world, stops it, and summarises the log.
#
# Usage: porting/smoke-server.sh <output dir> [gradle arguments]
#   Extra arguments go to Gradle, for example -PwithTrickyTrials to run with that optional mod.
#   Writes <output dir>/server.log and <output dir>/summary.txt, and prints the summary.
#   The world is run/<level-name> from run/server.properties. Delete it to test world generation again.
#   Mixin runs verbose, so the summary can list which of the mod's mixins applied.
set -euo pipefail

checkout="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
out="$(mkdir -p "${1:?usage: smoke-server.sh <output dir> [gradle arguments]}" && cd "$1" && pwd)"
shift
log="$out/server.log"

before="$(pgrep -f "fml.modFolders=thaumaturge%%$checkout/" || true)"
(cd "$checkout" && JAVA_TOOL_OPTIONS="-Dmixin.debug.verbose=true -Dmixin.debug.countInjections=true" \
    ./gradlew --console=plain "$@" runServer) > "$log" 2>&1 &
gradle_pid=$!

ready='Done \([0-9.]+s\)!'
while kill -0 "$gradle_pid" 2>/dev/null && ! grep -qE "$ready" "$log"; do
    sleep 2
done

if grep -qE "$ready" "$log"; then
    for pid in $(pgrep -f "fml.modFolders=thaumaturge%%$checkout/" || true); do
        grep -qx "$pid" <<< "$before" || kill -TERM "$pid"
    done
fi
wait "$gradle_pid" || true

# grep exits nonzero on a clean log, so the summary runs without errexit.
set +e +o pipefail
{
    if grep -qE "$ready" "$log"; then echo "world loaded"; else echo "world did not load"; fi
    echo "errors: $(grep -cE '/(ERROR|FATAL)\]' "$log" || true)"
    # Ids and numbers are masked, so entries that differ only in those count as one line.
    grep -E '/(ERROR|FATAL)\]' "$log" | sed -E 's/^\[[^]]*\] //; s/Worker-Main-[0-9]+/Worker-Main/; s/[a-z0-9_.-]+:[a-z0-9_.\/-]+/<id>/g; s/[0-9]+(\.[0-9]+)?/<n>/g' \
        | sort | uniq -c | sort -rn | head -40
    echo "root causes:"
    grep -E '^Caused by: |Failed to start the minecraft server|Exception in server tick loop' "$log" | sort | uniq -c | sort -rn | head -20
    echo "mixin failures:"
    grep -E 'InvalidInjectionException|InvalidMixinException|Critical injection failure|Mixin apply.*failed|MixinApplyError|InjectionError' "$log" \
        | sort -u | head -20
    echo "thaumaturge mixins applied:"
    grep -oE 'Mixing [A-Za-z0-9_.$]+ from thaumaturge[a-z-]*\.mixins\.json into [A-Za-z0-9_.$/]+' "$log" | sort -u
} > "$out/summary.txt"
cat "$out/summary.txt"
