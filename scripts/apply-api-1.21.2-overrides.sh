#!/usr/bin/env bash
# Copy McCompat shim into every Stonecutter node for MC >= 1.21.2.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
exec "$ROOT/scripts/apply-api-overrides.sh"
