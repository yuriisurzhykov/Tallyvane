# icon

The icon set behind one component — Tier 0, listed under "Marks and identity" in `COMPONENTS.md`.

## What needed doing

The product screens need a handful of glyphs: a microphone, a send arrow, a back chevron, a folder, a play
mark and a tick. Importing the icon library at each call site would let the library, not the design, decide
which glyphs exist, and would make swapping the set a hunt through every screen.

## What was actually done

`Icon` takes a `name` from a short union and renders the matching `lucide-react` glyph at the control icon size
(`md`, or 1.5 times that for `lg`), with a fixed stroke so every glyph weighs the same. It is always `aria-hidden`: an icon next to
text repeats the text, and an icon alone sits inside a control (`IconButton`) that already requires an
accessible name. A glyph that needs a name of its own is a different component. Adding a glyph is one line in
the map and one member of the union.

2026-12-03. The approved design needs more glyphs, so the map grew, and the components that imported
`lucide-react` themselves (checkbox, select, tag, the data table and the rest) or drew their own dismiss cross
(`Popover`, `Drawer`, the toast region) now go through `Icon`. `.dependency-cruiser.cjs` fails the build if
another file in this package imports the library. A second size, `lg`, exists for a glyph that stands alone.

## Why nothing existing could be reused

Nothing else owns the glyph set; the library itself is what this component keeps out of every other file.

## SOLID

One responsibility: naming glyphs. Open to new glyphs by adding a line to the map; the name type follows from the
map, so the two cannot disagree.
