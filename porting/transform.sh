#!/usr/bin/env bash
# Rewrites an upstream 1.21.1 commit for Forge 1.20.1 and commits the result to vendor/1.21.1-rewritten.
#
# Usage: porting/transform.sh [upstream sha]
#   The sha defaults to porting/upstream.sha. The script must run from a 1.20.1 checkout
#   whose porting/ directory is committed, because each vendor commit records that version.
#   Upstream compiles with JDK 21 and runs its Gradle daemon on JDK 25. Run this in `devenv shell`, which provides both.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
checkout="$(cd "$porting_dir/.." && pwd)"
cache="${PORTING_CACHE:-$HOME/.cache/thaumaturge-porting}"
work="$cache/upstream"
branch="vendor/1.21.1-rewritten"
sha="$(git -C "$checkout" rev-parse --verify "${1:-$(cat "$porting_dir/upstream.sha")}^{commit}")"

if [[ -n "$(git -C "$checkout" status --porcelain -- porting)" ]]; then
    echo "porting/ has uncommitted changes. Commit them so the vendor commit can name the tool version." >&2
    exit 1
fi
tool_commit="$(git -C "$checkout" rev-parse HEAD)"
tool_tree="$(git -C "$checkout" rev-parse HEAD:porting)"

gradle_jdk_args=("-Porg.gradle.java.installations.paths=${JDK21_HOME:?run this in devenv shell},${JDK25_HOME:?run this in devenv shell}")

echo "== building recipes"
(cd "$checkout" && ./gradlew --console=plain -q -p porting/recipes build)
# The rewrite plugin caches recipe classloaders by path inside a warm daemon, so each jar gets a content-addressed name.
built="$porting_dir/recipes/build/libs/thaumaturge-porting-recipes.jar"
recipes="$cache/recipes/$(shasum -a 256 "$built" | cut -c1-16).jar"
mkdir -p "$cache/recipes"
cp "$built" "$recipes"

echo "== checking out $sha in $work"
if [[ ! -d "$work" ]]; then
    mkdir -p "$cache"
    git -C "$checkout" worktree add --detach "$work" "$sha"
fi
git -C "$work" checkout -q --detach -f "$sha"
git -C "$work" reset -q --hard
git -C "$work" clean -q -fd

echo "== running recipes"
(cd "$work" && ./gradlew --console=plain --no-configuration-cache "${gradle_jdk_args[@]}" \
    --init-script "$porting_dir/rewrite.init.gradle" "-PthaumaturgeRecipes=$recipes" rewriteRun)

echo "== dropping sources"
grep -vE '^[[:space:]]*(#|$)' "$porting_dir/dropped.txt" | while IFS= read -r path; do
    rm -rf "${work:?}/$path"
done

echo "== moving resources"
"$porting_dir/resources.sh" "$work"

echo "== formatting"
(cd "$work" && ./gradlew --console=plain -q "${gradle_jdk_args[@]}" spotlessApply)

echo "== committing"
git -C "$work" add -A
tree="$(git -C "$work" write-tree)"
if parent="$(git -C "$checkout" rev-parse --verify -q "refs/heads/$branch")"; then
    if [[ "$(git -C "$checkout" rev-parse "$parent^{tree}")" == "$tree" ]]; then
        echo "$branch already holds this result"
        exit 0
    fi
else
    parent="$sha"
fi
commit="$(git -C "$work" commit-tree "$tree" -p "$parent" -F - <<EOF
Transform upstream 1.21.1 at ${sha:0:12}

upstream: $sha
porting: $tool_commit (porting tree $tool_tree)
EOF
)"
git -C "$checkout" update-ref "refs/heads/$branch" "$commit"
git -C "$work" reset -q
echo "$branch is now $commit"
