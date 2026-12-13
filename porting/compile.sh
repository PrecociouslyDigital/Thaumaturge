#!/usr/bin/env bash
# Compiles a tree's main sources with javac directly and writes one TSV row per error.
# Gradle runs out of memory when javac reports thousands of errors, so this bypasses it.
#
# Usage: porting/compile.sh <tree root> <output dir>
#   Writes <output dir>/javac.log and <output dir>/errors.tsv, and prints the error count.
#   The classpath comes from the 1.20.1 build. Run `porting/compile.sh --refresh-classpath`
#   from the 1.20.1 checkout after changing dependencies.
#   JAVAC overrides the compiler, for example to measure upstream with JDK 21.
#   PORTING_TESTS=1 also compiles src/test against the main classes, into test-javac.log and test-errors.tsv,
#   and prints that count on a second line. Test errors count only once main compiles.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cache="${PORTING_CACHE:-$HOME/.cache/thaumaturge-porting}/classpath"

if [[ "${1:-}" == "--refresh-classpath" ]]; then
    checkout="$(cd "$porting_dir/.." && pwd)"
    (cd "$checkout" && ./gradlew --console=plain -q --init-script porting/classpath.init.gradle portingClasspath)
    mkdir -p "$cache"
    cp "$checkout"/build/porting/{main.classpath,test.classpath,test-runtime.classpath,javac} "$cache"/
    exit 0
fi

tree="$(cd "${1:?usage: compile.sh <tree root> <output dir>}" && pwd)"
out="$(mkdir -p "${2:?usage: compile.sh <tree root> <output dir>}" && cd "$2" && pwd)"
[[ -f "$cache/main.classpath" ]] || { echo "no classpath yet: run porting/compile.sh --refresh-classpath" >&2; exit 2; }

javac="${JAVAC:-$(cat "$cache/javac")}"
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
find "$tree/src/main/java" -name '*.java' > "$classes/sources"

set +e
# javac drops a javac.<date>.args file in its working directory when it fails, so it runs inside the scratch directory.
(cd "$classes" && "$javac" -d "$classes" -cp "$(cat "$cache/main.classpath")" -proc:none -encoding UTF-8 -nowarn \
    -Xmaxerrs 100000 "@$classes/sources") > "$out/javac.log" 2>&1
set -e

python3 -I "$porting_dir/errors.py" parse "$out/javac.log" "$tree" > "$out/errors.tsv"
wc -l < "$out/errors.tsv" | tr -d ' '

if [[ "${PORTING_TESTS:-}" == "1" ]]; then
    tests="$(mktemp -d)"
    trap 'rm -rf "$classes" "$tests"' EXIT
    find "$tree/src/test/java" -name '*.java' > "$tests/sources"
    set +e
    (cd "$tests" && "$javac" -d "$tests" -cp "$classes:$(cat "$cache/test.classpath")" -proc:none -encoding UTF-8 \
        -nowarn -Xmaxerrs 100000 "@$tests/sources") > "$out/test-javac.log" 2>&1
    set -e
    python3 -I "$porting_dir/errors.py" parse "$out/test-javac.log" "$tree" > "$out/test-errors.tsv"
    wc -l < "$out/test-errors.tsv" | tr -d ' '
fi
