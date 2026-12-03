# chip-button

A `Chip` that can be pressed. An atom.

## What needed doing

2026-12-03. The approved design changes an application's status by pressing its status chip, and uses the same small
shape for "sign out" on a device row and "issue new codes".

## Why nothing existing could be reused

`Button` starts at 32px with button geometry and no status tones. `Tag` is a label with one fixed action (remove).

## What was done

`Chip` rendered as a native `<button type="button">`, with hover, focus and disabled states and an optional trailing
glyph. It offers no `size`, because the small chip is lower than the 24px minimum target.

## Understandable, scalable, extensible

Every chip option except size carries over, so a new tone reaches it without a change here.

## SOLID

Single responsibility: making a chip pressable. The look stays in `Chip`.
