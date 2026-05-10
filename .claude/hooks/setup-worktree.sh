#!/bin/bash
# Creates a new git worktree and copies gitignored local config files into it.
# Invoked by Claude Code's WorktreeCreate hook.
# Expected to print the worktree path to stdout on success.
#
# Worktree location follows the naming convention in CLAUDE.md:
#   {sibling-dir}/{repo}-claude-worktree-{name}
# e.g. ~/AndroidStudioProjects/OnTheGoBingo-claude-worktree-feature-oauth

set -e

payload=$(cat)
echo "setup-worktree: payload=$payload" >&2

worktree_name=$(echo "$payload" | python3 -c "import sys, json; d=json.load(sys.stdin); print(d.get('name') or d.get('worktree_name') or '')")

if [ -z "$worktree_name" ]; then
  echo "setup-worktree: ERROR: could not determine worktree name from payload" >&2
  exit 1
fi

project_dir="$CLAUDE_PROJECT_DIR"

# Resolve the main git worktree root (CLAUDE_PROJECT_DIR may itself be a linked worktree).
main_worktree=$(git -C "$project_dir" worktree list --porcelain | grep '^worktree ' | head -1 | awk '{print $2}')

# Place the new worktree as a sibling of the repo root, not inside it.
repo_name=$(basename "$main_worktree")
parent_dir=$(dirname "$main_worktree")
worktree_path="$parent_dir/$repo_name-claude-worktree-$worktree_name"

echo "setup-worktree: creating worktree at $worktree_path" >&2

# Create the git worktree on a new branch named claude/{name} (idempotent).
branch_name="claude/$worktree_name"
if [ -d "$worktree_path" ]; then
  echo "setup-worktree: worktree already exists at $worktree_path, skipping git worktree add" >&2
else
  git -C "$main_worktree" worktree add "$worktree_path" -b "$branch_name" HEAD >&2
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

# Output the worktree path for the harness.
echo "$worktree_path"
