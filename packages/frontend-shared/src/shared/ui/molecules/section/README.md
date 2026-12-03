# section

A titled block of a page: a heading, an optional lead line under it, then the content. A molecule.

## What needed doing

2026-12-03. Screens repeat the same stack by hand: a heading, a grey line under it, then the content, with the spacing
typed again each time. The region should be named by its title so that a screen reader can list the page's sections.

## Why nothing existing could be reused

`Heading` and `Text` supply the two lines but not the block around them, and neither gives a `<section>` a name. `Stack`
spaces children without a heading, a lead, or a region. `Panel` draws a surface, which a section on a plain page does not
need.

## What was done

`Section` renders a `<section>` whose `aria-labelledby` points at the title, with the id taken from `useId`, so it works in
server components too. The title is a `Heading` in the `bodyStrong` variant at `level`, which defaults to 2. The lead is a
`Text` in the `small` variant with the secondary colour, and it is rendered only when given. `Heading` accepts no `id`, so
the id sits on a plain `div` around the heading; the lead is outside that wrapper, which keeps it out of the region's name.
The header uses `gap-inline-tight` between title and lead, and the section uses
`gap-stack-tight` between the header and the content. The rejected alternative was wrapping the block in `Panel`, which
draws a surface a plain page section does not need.

## Understandable, scalable, extensible

The component takes a title string, an optional lead, a level, children and a class name, and nothing else. Anything more
elaborate, such as actions beside the title, belongs to a new component that composes this one rather than new props here.

## SOLID

Single responsibility: it arranges a titled block and nothing else. Open/closed: a page that needs a different header is
built from `Heading` and `Text` directly rather than by editing this component. Liskov: it takes a `className` for layout
only and passes children through unchanged. Dependency inversion: it depends on the `Heading` and `Text` atoms and on no
page or feature.
