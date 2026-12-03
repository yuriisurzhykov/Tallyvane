# choice-card

One large selectable option inside a `RadioGroup`, such as a résumé template or a mentor. A molecule.

## What needed doing

2026-12-03. Choosing a résumé template or a mentor needs a card rather than a bare radio: a title, a note that
explains the option, and an optional picture, with the whole area clickable and the checked option visibly
different from the others.

## Why nothing existing could be reused

`Radio` draws only the circle and has no label of its own. `RadioGroup` coordinates the selection and the arrow
keys but lays radios out as a plain list. `Tile` is the right box for a picture but knows nothing about selection.
Composing these three in each screen would repeat the label wrapping, the naming and the checked styling everywhere.

## What was done

`ChoiceCard` builds on the `Radio` atom, so checked state, arrow keys and disabled semantics still come from Base UI
through `RadioGroup`. The card is a `label` around everything, so a click on any part reaches the radio's hidden
native input. Base UI names a radio after a wrapping `label` by default, which here would be the whole card,
including the note and the picture. The card therefore passes `aria-labelledby` pointing at the title alone, and
`aria-describedby` pointing at the note when there is one. The picture is a `Tile` with `aria-hidden`; the circle
shape maps to the tile's round shape and the thumbnail shape to its square shape, which uses the control radius.
The checked and disabled looks use `has-[[data-checked]]` and `has-[[data-disabled]]` on the label, because Base UI
reports those states as attributes on the radio. The rejected alternative was to pass `checked` down from the
card, which would duplicate state that `RadioGroup` already owns.

The radio is shown at the end of the card in both orientations. A vertical card therefore ends with the radio
under its text, not beside it. That was the smallest layout that keeps one radio per card in the same place.

## Understandable, scalable, extensible

The props are the content and the two shape choices: `title`, `note`, `media`, `mediaShape` and `orientation`.
Looks are fixed by the component, and `className` is for layout only. A new option is one more `ChoiceCard` inside
the same `RadioGroup`, with no new wiring.

## SOLID

Single responsibility: one card for one option, with selection left to `RadioGroup`. Open/closed: a new media shape
or orientation means one more entry in a lookup table, not a change to the markup. Liskov: the card takes the
radio's `value` and `disabled` meaning unchanged. Interface segregation: a caller passes only the content it has,
and optional parts such as `note` and `media` are not rendered at all when absent. Dependency inversion: the card
depends on the `Radio`, `Tile` and `Text` atoms and not on Base UI directly.
