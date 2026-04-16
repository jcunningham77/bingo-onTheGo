#!/bin/bash
# Creates a new git worktree and copies gitignored local config files into it.
# Invoked by Claude Code's WorktreeCreate hook.
# Expected to print the worktree path to stdout on success.

set -e

payload=$(cat)
worktree_name=$(echo "$payload" | python3 -c "import sys, json; print(json.load(sys.stdin).get('name', ''))")

project_dir="$CLAUDE_PROJECT_DIR"
worktree_path="$project_dir/.claude/worktrees/$worktree_name"

# Create the git worktree on a new branch
git -C "$project_dir" worktree add "$worktree_path" -b "$worktree_name" HEAD >&2

copy_if_exists() {
  local src="$1"
  local dst="$2"
  if [ -f "$src" ]; then
    mkdir -p "$(dirname "$dst")"
    cp "$src" "$dst"
    echo "setup-worktree: copied $(basename "$src") -> $dst" >&2
  else
    echo "setup-worktree: skipping $(basename "$src") (not found at $src)" >&2
  fi
}

copy_if_exists "$project_dir/local.properties" "$worktree_path/local.properties"
copy_if_exists "$project_dir/iosApp/Configuration/Secrets.xcconfig" "$worktree_path/iosApp/Configuration/Secrets.xcconfig"

# Output the worktree path for the caller
echo "$worktree_path"
