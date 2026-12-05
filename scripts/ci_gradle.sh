#!/usr/bin/env bash
# Retry transient dependency transport failures while keeping build/test failures immediate.
set -euo pipefail
log=$(mktemp)
trap 'rm -f -- "$log"' EXIT
for attempt in 1 2 3; do
  if gradle "$@" 2>&1 | tee "$log"; then
    exit 0
  else
    status=${PIPESTATUS[0]}
  fi
  if (( attempt == 3 )) || ! grep -Eq 'Received status code (429|502|503|504) from server|ConnectTimeoutException|SocketTimeoutException' "$log"; then
    exit "$status"
  fi
  delay=$((15 * attempt))
  echo "Transient dependency transport failure. Retrying in ${delay}s." >&2
  sleep "$delay"
done
