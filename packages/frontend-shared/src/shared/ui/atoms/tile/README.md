# tile

The fixed square or round box that fronts a row: an icon, initials or a picture. An atom.

## What needed doing

2026-12-03. The approved design draws this box on the home sections, account rows, company rows, the résumé head and
the account face, in three sizes and two shapes. `Avatar` covered only a circle with a picture.

## Why nothing existing could be reused

`Avatar` is Base UI's image-with-fallback machinery; most of these boxes hold an icon and never load anything.
`IconButton` is the same geometry but is a button.

## What was done

`Tile` draws the box: `size` 32/40/48/56, `shape`, `tone`. The 32, 40 and 56 sizes read the control heights so a
tile lines up with the controls beside it; 48 is a `tile` component token. `Avatar` renders through it. It takes
`render`, so a tile can be a link without a wrapper.

## Understandable, scalable, extensible

One box, three props. New content needs no change, because content is `children`.

## SOLID

Single responsibility: the box. Loading a picture stays in `Avatar`; meaning stays with the caller.
