# list

The container for rows, in three arrangements: one grouped box, separate cards, or plain spacing. A molecule.

## What needed doing

2026-12-03. Several screens render a run of rows (saved searches, applications, conversation items) and each one repeats the
same wrapper: a `ul`, a border, the lines between rows, and the gap. The arrangement needs to be a choice the caller
makes, not something each screen rebuilds.

## Why nothing existing could be reused

`KeyValueList` is a fixed label and value per row, with its own gap and no borders, so it cannot hold arbitrary rows or
draw a container. `Stack` and `Panel` lay out children but render a `div` and do not wrap each child in a list item, so
they give no list semantics to screen readers.

## What was done

`List` renders a `ul` and wraps every child, from `Children.toArray`, in its own `li`. `toArray` drops `null`, `false`
and `undefined`, so a conditional row leaves no empty item. The row component is never imported: whatever is passed as a
child is the row. The rejected alternative was a `ListItem` part with a compound API; the variant only changes classes on
the `ul` and the `li`, so a prop is enough and no context is needed. Keys come from the children that `toArray` already
keys, with the position used for text children.

## Understandable, scalable, extensible

One record maps each variant to the classes of the `ul`, and one maps it to the classes of each `li`. A fourth
arrangement adds one entry to each. `className` changes layout of the `ul` only, and colour comes from the variant alone.

## SOLID

Single responsibility: arranging a run of rows in a list. Open/closed: a new arrangement is a new entry in the variant
records and no branch in the render. Liskov: any node is accepted as a child, so a caller can swap what a row is without
changing the list.

## Row spacing

2026-12-03. The app's device and activity cards sit a `stack` apart, wider than a separate list's default. `gap` sets
that per list. Overriding with an `important` class from the screen was rejected: `className` is for placing the list,
and the override would depend on stylesheet order.
