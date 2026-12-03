# list-item

The one row every list is made of: devices, sessions, applications, files, activity. A molecule.

## What needed doing

2026-12-03. Lists of devices, sessions, applications, files and activity all need the same row: something leading, a
title with a line under it, something at the end, controls, and sometimes extra content below, with the row itself
opening a page or being picked.

## Why nothing existing could be reused

`Row` and `Stack` only space children. `Panel` is a card with header, body and footer. `Tile`, `Avatar`, `Chip` and
`Text` are pieces of a row, and this component takes or composes them; none of them decides where the link ends and
the controls begin.

## What was done

The root is a `div`; the list owns `ul` and `li`. `render` swaps only the main area (leading, text, meta) through
`useRender`, so `actions` and `panel` are siblings of the link or button and interactive elements never nest. The main
area is built from spans so a `button` stays valid HTML. `selected` fills the main area and sets `aria-current` on it.
Wrapping the whole row in the link, or stretching an invisible overlay link across it, was rejected: the first nests
controls and the second makes every control fight the overlay for the pointer.

## Understandable, scalable, extensible

Content arrives as slots, so a new kind of list needs no new prop. `density` and `orientation` are the only layout
variants. `meta` and `leading` sit inside the main area and must not contain controls.

## SOLID

Single responsibility: the layout of one row and which part of it is pressable. Open/closed: slots and `render` extend
it without edits. Dependency inversion: it knows no router and no domain type; the caller passes the element.

## Caller-laid content

2026-12-03. A device row has a name that turns into a field, a badge beside it and two lines in different colours. The
title is wrapped in a `span`, which cannot hold those blocks. `content` replaces `title`, `subtitle`, `meta` and
`leading` with a plain `div` the caller lays out, and top-aligns `actions` beside it. The prop types make `content` and
`render` exclusive, so those controls never end up inside a link or button. Letting `title` drop its wrapper was
rejected: it would still carry one text style and one subtitle colour, and could be combined with `render`.
