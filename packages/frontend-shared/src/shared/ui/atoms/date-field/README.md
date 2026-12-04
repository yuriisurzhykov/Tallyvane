# date-field

`DateField` and `DateTimeField`: the browser's own date input, drawn like every other field — Tier 0.

## What needed doing

2026-12-03. Interview times, posting dates and the earliest start need a date to be typed or picked. `COMPONENTS.md`
§13 held the choice open between the native input, React Aria and a component of our own. The owner chose the native
input, styled like the rest of the project.

## Why nothing existing could be reused

`Input` accepts `type="date"` as it is, and `DateField` is built on it. What `Input` does not do is draw the parts the
browser puts inside a date input, such as its own picker glyph, which belongs to no theme.

## What was done

Both components pass the type to `Input` and add the `date-input` utility from `theme/adapters/tailwind.css`. The
utility colours the separators and masks the picker button into the product's calendar glyph. The button stays the
browser's, so no script, no string for an accessible name and no client boundary is needed.

The first version styled the focused segment and the focused button with `:focus` and `:focus-visible` written after
the pseudo-elements. A screenshot showed that Chrome 151 drops such rules: the segment stayed system blue and the
button had no visible focus at all. The segment rules were removed. The button's ring now keys off the input, which
has `:focus-within` but not `:focus-visible` while focus is on the button; the ring is a second mask layer, because a
mask clips an outline. No automated suite covers this, so a change here needs a look in a browser.

An `IconButton` of our own calling `showPicker()` was rejected: it needs a label from the caller and client script,
and Firefox, which cannot hide its own button, would show two.

Limits, all from the platform:

- The popup calendar cannot be styled. It follows light or dark through `color-scheme`.
- The focused segment is highlighted in the system's colour.
- Firefox keeps its own picker button.
- The order of day and month follows the browser's language, not the product's.
- The value carries no time zone.

## Understandable, scalable, extensible

One function, two names for the two types. Another native temporal type, such as `time`, is one more export. The look
is in one utility.

## SOLID

Single responsibility: entering a date or a date with a time. Parsing, zones and display belong to the caller. The
props are `Input`'s without `type`, so anything that accepts an input's props accepts these.
