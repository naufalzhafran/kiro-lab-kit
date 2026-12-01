#!/bin/sh
# Pre Tool Use hook for shell commands (see .kiro/hooks/backend-guard.json).
# Kiro sends the tool call as JSON on stdin. A non-zero exit blocks the
# command, and what we print on stderr is sent to the agent as the reason.
input=$(cat)
if printf '%s' "$input" | grep -Eq 'curl|wget|git push|rm -rf'; then
  echo "Blocked by backend-guard: no network calls, pushes or rm -rf from the agent." >&2
  exit 1
fi
exit 0
