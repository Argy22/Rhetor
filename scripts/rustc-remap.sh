#!/usr/bin/env bash
set -euo pipefail

# Cargo supplies the compiler (or workspace wrapper) and its arguments.
# Use one argument even when the checkout path contains spaces.
if [[ -n ${RHETOR_OUTER_WRAPPER:-} && "$RHETOR_OUTER_WRAPPER" != "$0" ]]; then
    set -- "$RHETOR_OUTER_WRAPPER" "$@"
fi
exec "$@" "--remap-path-prefix=${RHETOR_SOURCE_ROOT:?}=."
