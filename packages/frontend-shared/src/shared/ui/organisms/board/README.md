# board

A generic column-and-card shell: `Board` lays out `BoardColumn`s, and each column holds cards. An organism.

## What needed doing

2026-12-03. A board view needs a named region with titled columns side by side, in a ratio the screen chooses, which
becomes one column on narrow screens. Each column has a title, an optional count and lead line, and a run of cards.

## Why nothing existing could be reused

`Grid` lays out columns but gives no named region and keeps its columns at every width. `Section` is one titled block with
no place for a count and no spacing between cards. `List` arranges rows inside one container and has no columns or heading.
`DataTable` is a table of rows and cells, not columns of free-form cards.

## What was done

`Board` is a `<section>` named by `label` around a `Grid` with the caller's `columns` and the `stack` gap. `Grid` writes
its tracks as an inline style, so the narrow layout uses `max-md:grid-cols-1!`: an important utility in the stylesheet
beats a normal inline style, and it needs no change to `Grid`. `BoardColumn` composes `Section`, which supplies the
heading, lead and region, then adds the count and a `Stack` of the cards. `Section` has no slot beside its title, so the
count sits on its own line under the header and is not part of the region's name. The count is left out for `undefined`,
`null` and booleans, and zero is shown. The rejected alternative was a separate column header with its own heading, which
would put the count beside the title at the cost of repeating `Section`'s heading and region logic.

## Understandable, scalable, extensible

The ratio belongs to the caller, so a board of any number of columns needs no change here. Cards are plain children, so a
`Panel`, a `ListItem` or a domain card all work. There is no drag and drop and no knowledge of what a card stands for.

## SOLID

Single responsibility: `Board` arranges columns and `BoardColumn` arranges one column's cards. Open/closed: new card kinds
are new children. Liskov: any node is accepted as a card. Interface segregation: each component takes only what it draws.
Dependency inversion: both depend on `Grid`, `Section`, `Stack` and `Text`, and on no feature or page.
