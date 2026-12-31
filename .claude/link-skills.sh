#!/usr/bin/env bash
# Links every skill under .agents/skills into .claude/skills using symbolic links (macOS, Linux).
# Safe to run again after a skill is added, renamed or removed.

set -euo pipefail

case "$(uname -s)" in
  MINGW* | MSYS* | CYGWIN*)
    echo "On Windows run: pwsh ./.claude/link-skills.ps1" >&2
    exit 1
    ;;
esac

cd "$(dirname "${BASH_SOURCE[0]}")/.."
mkdir -p .claude/skills

# Remove earlier links first. rm on a symbolic link never touches the skill behind it.
for link in .claude/skills/*; do
  if [[ -L "${link}" && "$(readlink "${link}")" == *.agents/skills/* ]]; then
    rm "${link}"
  fi
done

count=0
while IFS= read -r file; do
  dir="$(dirname "${file}")"
  link=".claude/skills/$(basename "${dir}")"
  if [[ -e "${link}" || -L "${link}" ]]; then
    echo "Cannot link ${dir}: ${link} already exists." >&2
    exit 1
  fi
  ln -s "../../${dir}" "${link}"
  count=$((count + 1))
done < <(find .agents/skills -name SKILL.md)

echo "Linked ${count} skills into .claude/skills"
