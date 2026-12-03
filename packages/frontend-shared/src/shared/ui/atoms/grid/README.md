# grid

Tier 0 — column layout with token-driven gaps. One of the three flow
primitives (alongside `Stack` and `Row`) that make the spacing scale the
only way to put air between elements.

## What needed doing

A CSS grid with a chosen number of equal-width columns and a *deliberate*
gap shows up anywhere content needs to line up in columns — card grids,
form layouts, settings panels. Without this component, every call site
would either hand-write `grid-template-columns` and an arbitrary `gap-*`
value, or reach for a raw Tailwind spacing utility that bypasses the
project's spacing-role scale entirely (`gap-4` instead of a role that means
something). `Stack`/`Row` cover one-dimensional flow; nothing already
covered the two-dimensional case.

## What was actually done

No Base UI primitive underneath — there's no interaction to delegate in a
CSS grid layout, only tokens. `gap` is a required prop with **no default**,
a deliberate choice shared with `Stack`/`Row`: forcing a role to be named at
every call site is what keeps a spacing decision from silently defaulting to
whatever role happened to be convenient. `columns` is the one inline style
(`gridTemplateColumns`), because no token in the system names an arbitrary
column count or ratio the way `gap` tokens name a spacing role — the same
class of exception as a column *count*, which is not a CSS length. Drawer
width and scrollbar thickness are tokens now; this `columns` value is still
a count or a ratio, not a token. Simple enough that there's no wrong turn here.

## 2026-12-03 — ratio columns

`columns` also accepts a non-empty ratio tuple, `[2, 1, 1]`, which becomes
`minmax(0,2fr) minmax(0,1fr) minmax(0,1fr)`. A number still produces
`repeat(N, minmax(0, 1fr))` exactly as before. The empty array is a type
error (the type is `number | readonly [number, ...number[]]`), so a ratio
can never silently collapse to no tracks. The rejected alternative was a
second prop such as `ratio`, which would leave two ways to say the same
thing and let both be set at once.

## 2026-12-03 — shared spacing role

`SpacingRole` now lives in `atoms/stack/spacing-role.ts` and is imported
here from `../stack`, so `Stack`, `Row` and `Grid` share one union and
cannot drift apart. The `SpacingRole` export from this folder's index is
unchanged. The rejected alternative was a `shared/ui` level-wide types file,
which would add a file above the atoms for a type only atoms use.

## SOLID

Single responsibility: resolve a spacing role to a `gap-*` class and set the
one numeric that has no token, nothing about what the columns contain.
Interface segregation: three props, and `gap`'s lack of a default is itself
part of the interface — a caller cannot accidentally skip the one decision
this component exists to force. No dependency to invert: like `Surface`,
this component's whole contract is a token lookup, not a delegated behavior
that could be swapped later.
