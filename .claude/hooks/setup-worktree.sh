#!/bin/bash
# Copies gitignored local config files from the project root into a new worktree.
# Invoked by Claude Code's WorktreeCreate hook.

set -e

payload=$(cat)
worktree_path=$(echo "$payload" | python3 -c "import sys, json; print(json.load(sys.stdin)['worktree_path'])")

if [ -z "$worktree_path" ]; then
  echo "setup-worktree: could not determine worktree_path" >&2
  exit 1
fi

project_dir="$CLAUDE_PROJECT_DIR"

copy_if_exists() {
  local src="$1"
  local dst="$2"
  if [ -f "$src" ]; then
    mkdir -p "$(dirname "$dst")"
    cp "$src" "$dst"
    echo "setup-worktree: copied $(basename "$src") -> $dst"
  else
    echo "setup-worktree: skipping $(basename "$src") (not found at $src)"
  fi
}

copy_if_exists "$project_dir/local.properties" "$worktree_path/local.properties"
copy_if_exists "$project_dir/iosApp/Configuration/Secrets.xcconfig" "$worktree_path/iosApp/Configuration/Secrets.xcconfig"
