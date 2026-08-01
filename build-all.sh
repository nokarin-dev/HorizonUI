#!/usr/bin/env bash
# Build all MC versions locally (no publish). JARs are collected to build/release/.
exec "$(dirname "$0")/release.sh" "$@"
