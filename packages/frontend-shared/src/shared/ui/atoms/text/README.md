# text

Renders one of the eleven text styles on a polymorphic element — Tier 0, and
per its own row in `COMPONENTS.md`, "the only way type is applied." Every
other typographic primitive in this package (`Numeric`, and any future
`Money`/`DateTime`) is a composition on top of this one, not a second way to
reach the same eleven styles.

## What needed doing

Nothing in the DOM or in Base UI gives a "render one of our ten design-token
text styles" primitive — Base UI ships behavior, not typography. Without
this component, every call site would either hardcode the variant class
names directly (a hole in the token discipline, the same class of problem
`COMPONENTS.md` §11 already calls out for colour) or invent its own
one-off styling. Centralizing the variant → class and tone/color → class
mappings in `VARIANT_CLASS`/`COLOR_CLASS`/`TONE_CLASS` means a token rename
touches this one file, not every screen that renders text.

## What was actually done

No Base UI component backs this — there is nothing to reuse for "pick a
text style," only the `useRender`/`mergeProps` utilities `ADR-031` already
designates as this project's polymorphism mechanism, the same pair
`VisuallyHidden` uses. The eleven variants (`hero`, `display`, `title1`–`title3`,
`body`, `bodyStrong`, `small`, `caption`, `overline`, `numeric`) are fixed
in a `Record<TextVariant, string>`, and the default-tag switch ends in
`default: { const exhaustive: never = variant; ... }` — a twelfth variant
without a case is a compile error, not a silent fallthrough.

**2026-08-27 — `hero` added, the one variant this component didn't have a
slot for.** Design-exploration for the public landing page (still
hand-coded, ahead of `content-kit`) found the existing ceiling — `display`,
36px fixed — read as flat next to a marketing hero's headline once actually
rendered and looked at, not just reasoned about. `display`'s own fixed,
non-fluid sizing is deliberately correct for the console (`tokens/typography.ts`'s
own comment: a resizing heading there just makes two windows disagree) but
that reasoning is scoped to the console, not the one hero headline on a
public page spanning phone to desktop with no second window to disagree
with. `hero` is built on a new, fluid-only primitive step (`typography.size.9`,
`typography.line.9` unitless) rather than bending `display`'s existing fixed
step — every other console screen keeps topping out at `display` unchanged.

Colour is a discriminated union, not two independent optional props:
`tone?: "neutral"` leaves `color` free to pick among `primary`/`secondary`/
`muted`, while any real status tone (`info`/`attention`/`success`/`danger`)
sets `color?: never`. A status tone already implies its own text colour, so
allowing both to be set would leave one of them silently ignored — the test
suite asserts this is a compile-time-only rejection (`@ts-expect-error`),
not a runtime guard.

The default-tag choice is the one place this component makes a real,
deliberate call rather than an obvious one: heading variants (`hero`,
`display`, `title1`–`title3`) default to `<span>`, not a real heading tag. axe's
heading-order and one-`<h1>`-per-page rules assume a document outline, and
this component has no way to know whether a given usage is the page's one
true heading or the fifteenth card title in a list — reusing the variant
tag anywhere else on the page would silently produce a broken outline the
moment a real heading element became the default. A caller that knows a
usage genuinely is a heading opts in explicitly via `render={<h1 />}` (through
`h6`), verified by both the "regression guard" test (`title1` stays a
`SPAN`) and the `AsPageHeading` story. `body`/`bodyStrong` default to a real
`<p>` instead, since paragraphs carry no such uniqueness constraint. There
was no wrong turn to correct here — this is the shipped design, not a fix.

## SOLID

Single responsibility: resolving variant/tone/color into a class name and
picking a sensible default tag — nothing about what the text says, which
arrives as `children` from the caller. Open/closed: the `render` prop lets
a caller swap the emitted element (a real `<h1>`, a `<label>`, whatever
`useRender` accepts) without this component's body ever branching on
caller intent; the only closed part is the eleven-variant switch itself, and
that closure is deliberate — a twelfth variant is meant to be a compile
error. Interface segregation: the tone/color discriminated union means a
caller asking for a status tone is never even offered the `color` prop at
the type level, rather than being allowed to set it and having it silently
ignored at runtime.

## `as="span"`

2026-12-03. `DeviceNameEdit` put `body` text inside the button of `InlineEdit`, which may hold only phrasing content,
and `bodyStrong` draws a `p`. Apps may not write a `span` of their own, so `render={<span />}` was closed to them.
`as="span"` changes the default tag and nothing else; `render` wins over it.
