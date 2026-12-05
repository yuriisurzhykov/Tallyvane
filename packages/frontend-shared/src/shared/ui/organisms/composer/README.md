# composer

The pill pinned to the bottom of the product's screens: say or attach something, then send — Tier 1.

## What needed doing

The product asks for words and does the rest, so the one control that must always be within reach is the place
to put them. It had been a bordered text area with a button under it, which read as a form to fill in rather
than a thing to talk to.

## What was actually done

One rounded field with a growing text area and a send button inside it. It is the only pill in the system, on
purpose: the one thing that is always there is the one thing shaped differently. Enter sends, Shift+Enter
starts a new line, and composition in progress (an IME) is never mistaken for Enter. Nothing is sent while the
field is empty or while a send is under way, and the send button says so by being disabled. The caller owns the
value and the sending; the composer owns only how it looks and which key does what.

## 2026-12-03: text, voice and file modes in one frame

The chat sends typed words, a voice recording or a file from the same place. `mode` is `"text"` (the default, so
existing callers are unchanged), `"voice"` or `"file"`, and `ComposerProps` is a union discriminated by it: each
mode requires its own props, and a text composer given `levels` does not compile. The frame, the send button,
`busy` and the rule for what can be sent are written once. Compound parts (`Composer.Voice`, `Composer.File`) were
rejected because the caller already holds which mode is on, and parts would let two bodies share a frame, or none,
and would split the send rule across them.

Text mode takes an optional attach button before the field (`onAttach` with `attachLabel`) and a voice button
after it (`onVoice` with `voiceLabel`); the types require each pair together. Voice mode is cancel, `Waveform` of
the caller's `levels`, the already formatted `elapsed` string and send; nothing is recorded or timed here. The
waveform clips what does not fit at its end, so the caller passes only as many recent levels as should show. File
mode is cancel, `FileDrop` at size `sm` holding the caller's `file`, and send, disabled until there is a file.
`busy` only blocks sending, in every mode; the other controls stay usable, as the field always has. Focus is not
moved when the mode changes; a caller that wants the cursor in the field uses `fieldRef`.

Every button the composer draws is an `IconButton`, which dims itself when disabled, so the send button adds no styling
of its own.

## Round buttons

2026-12-03. Corners follow the pill (owner). Send, attach, voice and cancel are circles (`shape="round"`), and the
file mode uses `FileDrop` with `shape="pill"`. Its dashed 16px box had read as a second frame set against the pill,
and its 56px height made the file mode taller than the others.

## 2026-12-04: a fixed radius instead of the pill's

The frame had `rounded-pill` (9999px), which rounds by half of whatever the height is, so a long message turned
the field into a bubble with the text running into its curve (owner). The radius is now half of the one-line
height, `calc(var(--control-height-lg) / 2)`: one line looks as before and stays concentric with the round send
button, and a taller field only has rounded corners. `radius-surface` (24px) was not used, because it would have
left a flat stretch on the ends of the one-line field. "Pill" above means that one-line shape.

## 2026-12-04: ArrowUp brings back sent messages

Text mode takes an optional `sentMessages`, oldest first (owner). `useSentMessageRecall` holds only where in that
list the field is; which messages are kept, and how many, is the caller's. A recalled message counts as recalled
only while it is unedited, and the arrows walk the list only while the cursor stays at its end, so a long message
can still be edited line by line after one move of the cursor. Typed words are never replaced.
