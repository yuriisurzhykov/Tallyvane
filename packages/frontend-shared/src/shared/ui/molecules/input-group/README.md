# input-group

A text input and the things beside it inside one frame: a unit, a glyph, a button. A molecule.

## What needed doing

2026-12-03. The approved design has "$ a year" inside the salary field, an add button inside the region field, a
button inside the job-link field and the conversation's input row. `SearchField` and `PasswordField` each solved the
same problem by absolutely positioning over the input and padding it to match.

## Why nothing existing could be reused

`Input` is one control with its own frame. Positioning over it needs the padding to be computed from what sits on
top, which only works for a known glyph or a square button, not for a word.

## What was done

The frame draws line, fill, corner, focus, invalid and disabled; the input inside gives those up through descendant
selectors, so `Input` itself is unchanged. `InputGroup` renders the input rather than taking one as a child, because
`Field` attaches its label and error to whatever element it renders: everything but `leading`, `trailing` and
`className` goes to the input.

## Understandable, scalable, extensible

Two slots take any node. A multi-line field is not this component's job; the composer has its own frame.

## SOLID

Single responsibility: one frame around an input and its neighbours. Liskov: it takes every `Input` prop, so it can
stand wherever an `Input` stood.

## The frame on its own

2026-12-03. Some controls cannot be this package's `Input`: a Base UI part that parses numbers or carries the field
wiring has to be the rendered element, and nesting `Input` inside it registers the value in a form twice.
`InputFrame` is the frame with the control as `children`; `InputGroup` is now `InputFrame` around `Input`, so there
is still one definition of the frame. A disabled input is dimmed once, by the frame.

## Corners of buttons in a field

2026-12-03. A button's corner follows its parent's (owner): the parent's radius less the button's inset. In
`InputFrame` that is the chip radius at all three sizes (12 less 4 at `sm` and `md`, 16 less 8 at `lg`), set on the
frame so that a caller's own action gets it too. The `MultiSelect` box does the same. Inside a pill the buttons are
circles: see `Composer`. The `NumberField` steppers stand beside the field and keep its own corner.
