#!/usr/bin/env bash
# Retry only build dependency transport failures, never test invocations.
set -euo pipefail
for arg in "$@"; do
  case "$arg" in
    *connected*AndroidTest|*test*UnitTest|*:test|test|*Check|*:check|check|*device*AndroidTest)
      exec gradle "$@" ;;
  esac
done
log=$(mktemp)
trap 'rm -f -- "$log"' EXIT
for attempt in 1 2 3; do
  if gradle "$@" 2>&1 | tee "$log"; then
    exit 0
  else
    status=${PIPESTATUS[0]}
  fi
  if (( attempt == 3 )) ||
      ! grep -Eq 'Could not (resolve|download|get resource|GET|HEAD)' "$log" ||
      ! grep -Eq 'Received status code (429|502|503|504) from server|ConnectTimeoutException|SocketTimeoutException' "$log" ||
      grep -Eq '^e: |^FAILURE:.*test|There were failing tests|Tests.*failed:|AssertionError' "$log"; then
    exit "$status"
  fi
  delay=$((15 * attempt))
  echo "Transient build dependency transport failure. Retrying in ${delay}s." >&2
  sleep "$delay"
done
