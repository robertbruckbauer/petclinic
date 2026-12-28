# Links every skill under .agents/skills into .claude/skills using directory junctions (Windows).
# Safe to run again after a skill is added, renamed or removed.

$ErrorActionPreference = 'Stop'

$rootDir = Split-Path $PSScriptRoot -Parent
$sourceDir = Join-Path $rootDir '.agents\skills'
$targetDir = Join-Path $PSScriptRoot 'skills'

New-Item -ItemType Directory -Force $targetDir | Out-Null

# Remove earlier links first. Directory.Delete removes the junction only, never the skill behind it.
Get-ChildItem $targetDir -Force |
    Where-Object { $_.LinkType -eq 'Junction' -and "$($_.Target)" -match '[\\/]\.agents[\\/]skills[\\/]' } |
    ForEach-Object { [System.IO.Directory]::Delete($_.FullName) }

$allSkill = @(Get-ChildItem $sourceDir -Recurse -Filter SKILL.md | ForEach-Object { $_.Directory })
foreach ($skill in $allSkill) {
    $link = Join-Path $targetDir $skill.Name
    if (Test-Path $link) {
        throw "Cannot link $($skill.FullName): $link already exists."
    }
    New-Item -ItemType Junction -Path $link -Target $skill.FullName | Out-Null
}

Write-Output "Linked $($allSkill.Count) skills into $targetDir"
