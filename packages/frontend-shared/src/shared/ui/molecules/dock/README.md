# dock

A floating bar of a screen's main actions, pinned to the bottom centre of the screen. A molecule.

## What needed doing

2026-12-03. The product's screens need one bar of main actions that stays at the bottom centre while the page scrolls
under it. The bar can carry a centred title line and an area above the actions that opens over them. The actions
share the bar in equal columns, one, two or three, so the same bar serves a single next step and a choice of three.

## Why nothing existing could be reused

`ProductShell` takes a `dock` slot, but that slot is a sticky wrapper with a fade and no shape of its own, so the bar
it holds has to be built elsewhere. `Surface` draws a themed block in the page flow with a subtle border and no shadow;
a dock floats above content it did not lay out, which is the one case the surface rules reserve for elevation, and it
needs the default border and a shadow, so `Surface` would have to be overridden in its own class names. `Panel` adds
dividers and separate header, body and footer sections, none of which a dock has. `Grid` already does the column
layout with a stack gap and is reused as it is.

## What was done

`Dock` renders a `<section>` named by `label`, so the bar is a region landmark, and positions it with the layout and
stacking roles: `bottom-section-gap`, `left-1/2` with `-translate-x-1/2`, `w-full` capped by
`--layout-column-max-width`, and `z-fab`. The fab rung was chosen because the theme describes it as floating and places
it above the page and below the scrim, so an open dialog covers the bar; no rung is named for a bottom bar. The bar's
surface is a `div` carrying the border, fill, corner, padding and shadow. `title` is a `Text` in `bodyStrong`, centred,
and sits outside the grid so it spans every column. `above` renders as a plain block between the title and the actions
when given. The brief called it expandable, but no open or close control was specified, so the component renders what
it is given and leaves expansion to the caller. `children` go into `Grid` with `gap="stack"`.

## Understandable, scalable, extensible

The props say what each part is: a label, an optional title, an optional area above the actions, the actions, and a
column count. Nothing is computed from the children, so a caller can read the bar's shape from its props. A new
arrangement of the actions is a new column count rather than a new component.

## SOLID

Single responsibility: the component places a bar and lays out its actions, and leaves the actions' own content to the
caller. Open/closed: the content of the actions and the area above them is passed in, so the component does not change
when a screen adds an action. Dependency inversion: it depends on `Grid` and `Text`, which are lower-level atoms, and
receives its content as nodes.
