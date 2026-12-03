# message-bubble

One message in a conversation, aligned to its speaker's side, with an optional card under the text. A molecule.

## What needed doing

2026-12-03. The conversation shows the assistant's messages from the start and the user's from the end, and some
assistant messages carry a rich card such as a found job. Each call site would otherwise decide the alignment, the
fill, the padding and the screen-reader name of the speaker again.

## Why nothing existing could be reused

`Surface` gives a themed background and border, but it has no alignment and no fill for the user's side, and it
draws a border on every variant. `Panel` adds a header, body and footer that a message does not have. `Stack` lays
out content but knows nothing about a bubble. The bubble is therefore a new molecule that composes `Stack` for the
content and `VisuallyHidden` for the speaker's name.

## What was done

`side` chooses the alignment and the colours: `bot` takes the elevated surface with a subtle border and primary
text, `me` takes the primary interactive fill with on-accent text, the same pair `Button` uses for its primary tone.
Both share the corner, the width limit and the entrance animation. When a `card` is given, the padding drops from
the stack role to the inline role, and the card sits under the children with the tight stack gap. The gap is the
one spacing choice made here, since the brief did not name one. When there is neither children nor card, the
component renders nothing rather than an empty bubble. The rejected alternative was a `variant` prop per colour;
`side` was kept because it also decides alignment, so one prop describes the whole role of the message.

## Understandable, scalable, extensible

Each visual decision sits in one lookup table keyed by `side`, and the content goes through `children` and `card`
without the component inspecting either. Another kind of rich content later goes in `card`. The component does not
know what a job is.

## SOLID

Single responsibility: one message bubble, with no data fetching or conversation state. Open/closed: a new side would
be one new entry in the side table. Interface segregation: a caller passes only the slots it needs, and the rest are
optional.
