# waveform

A row of vertical bars showing the loudness of a voice recording, one bar per level. An atom.

## What needed doing

2026-12-03. Voice recording needs a live figure that shows how loud the user is speaking. The figure needs a label for
screen readers and a visible shape for everyone else.

## Why nothing existing could be reused

`Progress` and `Slider` describe one value along a track; a waveform is a sequence of values drawn side by side.
`Skeleton` pulses without carrying data. No existing atom draws a list of heights.

## What was done

`Waveform` takes `levels`, each from 0 to 1, and draws one `aria-hidden` span per level with its height as a percentage
of the row. Values outside the range are clamped rather than rejected, because a microphone reading can briefly
overshoot and a render should not throw for it. A level of 0 is drawn at 10 percent, so the figure never disappears
during a silent moment; drawing nothing for silence was the rejected alternative. The root is a `role="img"`
carrying the label, so the figure is announced once and its bars are not read one by one. The component records
nothing and holds no state: the caller samples the microphone and passes the latest levels in.

## Understandable, scalable, extensible

It is a dumb renderer: the same props give the same bars. Sampling, smoothing and the recording lifecycle live with
the caller. Colour comes from the surrounding text colour through `bg-current`, so a caller changes the tone by
changing text colour, not by a prop.

## SOLID

Single responsibility: it draws levels and does nothing else. Open/closed: a new recording screen reuses it without
edits. Interface segregation: three props, all of which every caller needs.
