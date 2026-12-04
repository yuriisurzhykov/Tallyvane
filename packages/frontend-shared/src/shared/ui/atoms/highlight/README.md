# highlight

A phrase marked inside running text in the colour of its category, optionally a keyboard-reachable button. An atom.

## What needed doing

2026-12-03. The approved screens mark phrases inside a sentence of running text (a place, a project, a technology, a
result, a mentor, a docs link) and let the reader press one to see what it refers to. The colours per category are
theme tokens (`--ds-color-category-*`, with `-text` and `tint`/`ink` pairs in `theme/generated/tokens.css`).

## Why nothing existing could be reused

`Chip` and `Badge` are boxed, padded objects that sit beside text and break the line. `Button` and `ChipButton` have
their own font, colour and minimum height, which is wrong for a word inside a sentence. A plain `mark` cannot be
pressed, and a `span` with a click handler is not reachable by keyboard.

## What was done

The mark carries the colour, the button inside it inherits font and colour from the mark, and the button resets its
own border and background. A raw `button` is used here on purpose, because `Button` would bring a minimum height and
padding that break the running text. The rejected alternative was a `span` with `role="button"` and a key handler,
which would duplicate what a native button already does. Pressed state is `aria-pressed`, read only when `active` is
given, so a plain action does not announce itself as a toggle. The class names are full literal strings in two
`Record`s, so Tailwind sees each one. `className` goes to the mark for layout only.

## Understandable, scalable, extensible

One component with two render paths, chosen by whether `onClick` is present. Adding a category means one key in each
of the two records and a matching theme token pair. The category type is the single source of the allowed values.

## SOLID

Single responsibility: marking a phrase and making it pressable. Open/closed: a new category extends the records and
the component does not change. Liskov: the props are a closed set, so any caller of `HighlightProps` gets the same behaviour
wherever it is used.
