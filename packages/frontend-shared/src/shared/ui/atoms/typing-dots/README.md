# typing-dots

Three blinking dots that show the assistant is writing. An atom.

## What needed doing

2026-12-03. While the assistant writes a reply the chat needs a visible sign that work is in progress, and screen reader
users need to hear the same state through a label. The sign must not be a text message, because the wording of a
status line is a product decision the caller owns.

## Why nothing existing could be reused

`Skeleton` pulses a block of placeholder space but carries no meaning and has no stagger. `Waveform` draws levels from
a microphone, not an activity state. `Spinner`-style indicators rotate rather than blink in sequence. No existing atom
draws a row of dots that blink in turn.

## What was done

`TypingDots` takes a `label` and an optional `className` for layout. The root is a `role="status"` span that holds the
label inside `VisuallyHidden`, so the state is announced once and stays out of the visible layout, and three dots
marked `aria-hidden`. Each dot carries the `animate-blink` utility and a start offset of 0, 150 and 300 milliseconds,
which makes the dots blink in a wave. The dots take their colour from the root's `text-text-secondary` through
`bg-current`, so a caller changes the tone by changing text colour, not by a prop. The root is `inline-flex`, so the
indicator can sit at the end of a line of text; a block-level `flex` root was the rejected alternative, because a
typing indicator usually follows the words already written. The label is required rather than defaulted, because the
component contains no literal text. The `animate-blink` utility is not defined here; the theme owns the keyframes.

## Understandable, scalable, extensible

It is a dumb renderer: the same props always give the same markup. The caller decides when the indicator is shown and
what it says. Timing lives in one constant array, so changing the stagger touches one line. Adding a fourth dot would
mean extending that array, and the component would still be the only place that knows about the dots.

## SOLID

Single responsibility: it shows an in-progress state and nothing else. Open/closed: a new chat surface reuses it through
props and layout classes without edits. Interface segregation: two props, and every caller needs both.
