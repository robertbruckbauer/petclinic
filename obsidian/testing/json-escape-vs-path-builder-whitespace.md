---
category: testing
related:
  - not-blank-constraint-violation.md
  - moc.md
status: current
updated: 2026-12-16
---

# Whitespace constraint fixtures differ for JSON text vs `JsonJpaBuilder`

`@NotBlank` rejects tab and newline.
In a JSON text block, Java `"\\t"` / `"\\n"` become JSON escapes `\t` / `\n` and deserialize to real whitespace.
`JsonJpaBuilder` sets values without that escape layer, so the same Java literals are backslash+letter and pass `@NotBlank`.
Use `"\t"` / `"\n"` (or explicit char literals) when building entity fixtures with `JsonJpaBuilder`.
