#!/usr/bin/env bash
# Prints the 1.20.1 signatures of a class, for example: porting/api.sh net.minecraft.world.level.block.Block
set -euo pipefail
cache="${PORTING_CACHE:-$HOME/.cache/thaumaturge-porting}/classpath"
javap="$(dirname "$(cat "$cache/javac")")/javap"
"$javap" -cp "$(cat "$cache/main.classpath")" -protected "$@"
