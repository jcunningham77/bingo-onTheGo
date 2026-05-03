#!/bin/bash
# Creates a new git worktree and copies gitignored local config files into it.
# Invoked by Claude Code's WorktreeCreate hook.
# Expected to print the worktree path to stdout on success.

set -e

payload=$(cat)
worktree_name=$(echo "$payload" | python3 -c "import sys, json; print(json.load(sys.stdin).get('name', ''))")

project_dir="$CLAUDE_PROJECT_DIR"
worktree_path="$project_dir/.claude/worktrees/$worktree_name"

# Resolve the main git worktree root (CLAUDE_PROJECT_DIR may be a linked worktree,
# so we can't use it as the source for gitignored config files).
main_worktree=$(git -C "$project_dir" worktree list --porcelain | grep '^worktree ' | head -1 | awk '{print $2}')

# Create the git worktree on a new branch (idempotent: skip if it already exists)
if [ -d "$worktree_path" ]; then
  echo "setup-worktree: worktree already exists at $worktree_path, skipping git worktree add" >&2
else
  git -C "$project_dir" worktree add "$worktree_path" -b "$worktree_name" HEAD >&2
fi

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

copy_if_exists "$main_worktree/local.properties" "$worktree_path/local.properties"
copy_if_exists "$main_worktree/iosApp/Configuration/Secrets.xcconfig" "$worktree_path/iosApp/Configuration/Secrets.xcconfig"

# Output the worktree path for the caller
echo "$worktree_path"
