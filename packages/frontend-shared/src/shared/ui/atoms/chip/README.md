# chip

The one small labelled shape in the system: `tone`, treatment, size, shape, an optional shared width and a leading
dot. An atom.

## What needed doing

2026-12-03. `Badge` and `Tag` each held their own table of the same five tones, and the approved design needs the
same shape a third time as something clickable (a status you can change) and a fourth tone family for "no reply".
A third copy of the tone table was the alternative.

## Why nothing existing could be reused

`Badge` is a passive label with one geometry; `Tag` requires a remove action. Neither could be the base for the
other without props that contradict it.

## What was done

`Chip` owns the tone tables and the geometry. `Badge` is `Chip` as a pill, `Tag` is `Chip` outlined with a remove
button, `ChipButton` is `Chip` rendered as a button. The `dormant` tone (violet) came with it: the design marks an
application that went silent, which none of the four statuses means. The fixed width is a `statusBadge` component
token.

## Understandable, scalable, extensible

A new tone is one line in each table, and the types stop the build until all of them have it. A new role composes
`Chip` through `render` instead of copying classes.

## SOLID

Single responsibility: how a small labelled shape looks. Open to new roles through composition; closed to them
changing this file.
