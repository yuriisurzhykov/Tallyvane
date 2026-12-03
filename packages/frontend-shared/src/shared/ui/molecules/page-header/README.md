# page-header

The top of a screen: an optional back control, an optional eyebrow, the page title, an optional subtitle and an optional trailing action. A molecule.

## What needed doing

2026-12-03. Every screen needs the same top block, and today each one writes it out by hand around a `Heading`. The approved designs also need a back control before the title on detail screens, and a single trailing action on list screens, with the title as the only h1 on the page. The eyebrow stays in sentence case, so it is drawn as small secondary text, not as an overline.

## Why nothing existing could be reused

`Heading` and `Text` draw the words but know nothing about a row with a back slot, a text column and an action slot. `TopBar` is the application shell's strip above the main region: it holds a title and an actions region, but it has no back slot, no eyebrow and no subtitle, and it is not meant to sit inside a screen. `PageFrame` keeps its own inline header with its own layout, so changing it would change every page at once. None of them can be given these three slots without becoming something else.

## What was done

The component renders a `<header>` with a row of three parts: the `back` node as given, a text column that takes the remaining width and may shrink below its content, and the `action` node as given. The text column holds the eyebrow, then the title as `Heading` at level 1 in the `title1` variant, then the subtitle; the eyebrow and subtitle are `Text` in the `small` variant with the secondary colour. `align="center"` adds `text-center` to that column only, so the slots keep their sides. The slots are not wrapped, so the caller's own element and accessible name reach the DOM unchanged. I rejected a `backHref` and `onBack` pair, since the caller's `IconButton` or link already carries the behaviour and its name, and a fixed button would have forced an icon and a label into this component.

## Understandable, scalable, extensible

Reading the component top to bottom gives the order of the screen top: back, eyebrow, title, subtitle, action. A new slot would be one more prop beside these, and the row classes are the only layout decisions in one place. The text column is a separate constant, so a later alignment option changes one line.

## SOLID

Single responsibility: it arranges the top of a screen and nothing else; each slot's behaviour belongs to the node the caller passes in. Open/closed: a new kind of back control or action needs no change here, since both slots take any node. Interface segregation: a screen without a back control or an action passes neither, and nothing is required beyond the title.
