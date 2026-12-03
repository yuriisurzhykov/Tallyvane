# Shared UI progress

State on 2026-12-03, branch `claude/shared-ui-rest` (on top of `claude/shared-ui-components`). `COMPONENTS.md` says
what each component is for; this file says what is built and what is left.

## Done

New: `Chip`, `ChipButton`, `Tile`, `InputGroup` (with `InputFrame`), `Section`, `PageHeader`, `ListItem`, `List`,
`AsyncState`, `ChoiceCard`, `Dock`, `AuthLayout`, `Waveform`, `TypingDots`, `MessageBubble`, `MessageLog`,
`Highlight`, `Timeline`, `Board`.

Extended or rebuilt: `Icon`, `Button`, `IconButton`, `Badge`, `Tag`, `Avatar`, `Surface`, `Input`, `Field`,
`SearchField`, `PasswordField`, `NumberField`, `Autocomplete`, `Combobox`, `Panel`, `Stat`, `Toggle`, `ToggleGroup`,
`Grid`, `Row`, `Stack`, `FileDrop`, `Composer`, `Meter`, `Drawer`, `Dialog`, `ProductShell`.

Moved onto them in the apps: both sign-in frames (`AuthLayout`), the device and activity lists (`List`, `ListItem`,
`AsyncState`).

Of the gap document, only `DateTimeField` is not built.

Fixed after a second pass against the gap document: the `Drawer` scrolling body was unreachable by keyboard; the toast
entrance offset and the `Select` indicator width produced no CSS; `Track` carried a class that did nothing; `Stack`,
`Row` and `Grid` each held a copy of the gap class map.

## Checks

- `verify` passes.
- Accessibility suite passes.
- Contrast suite: 1556 of 1564 pass. The 8 failures are listed under "Left to do".

## Left to do

### Defects

- [ ] `DeviceNameEdit` in the app puts a `div` and a `p` inside the button of `InlineEdit`. A `span` is banned outside
      `shared/ui`, and `Text` has no other way to render one in `bodyStrong`.
- [ ] Contrast: `Chip` tone `dormant` in the dark theme reaches Lc 72.9 of 75.
- [ ] Contrast: the subtitle of a selected `ListItem` in the light theme reaches Lc 74.8 of 75.
- [ ] Contrast: `AuthLayout` footer links have no text style (4 tests). They inherit 16px, and no text style is 16px.
- [ ] Contrast: the `Drawer` "With header" story (2 WCAG tests). axe cannot judge text in a scrolled drawer body and
      reports "Element midpoint exceeds the grid bounds". A story that does not scroll passes, and then the
      accessibility suite no longer reaches the scrolling body.
- [ ] `TypingDots` inside `MessageLog` is a live region inside a live region (confirmed in the DOM, not with a screen
      reader).
- [ ] The selected large `Toggle` and the current `Track` label were meant to be weight 600; the theme registers no
      such utility at body size.
- [ ] `agent-check.mjs` passes a literal `--` to the script, so filters such as a test path or `-g` are ignored.

### Checks not run

- [ ] Visual baselines: they are expected to change and were not regenerated.
- [ ] Screen reader.
- [ ] A person has not looked through the components. Some were screenshotted: popup alignment of `Autocomplete` and
      `Combobox` and the dark `Highlight` colours looked right.

### Not built or not moved

- [ ] `DateField` / `DateTimeField`: waits for the date input decision.
- [ ] The product screens of the design. Most new components have no call site yet.
- [ ] Admin lists `VersionList`, `ProviderCards`, `CostTable` are still built by hand.
- [ ] `PageFrame` draws its own header instead of `PageHeader` (left as is by decision).
- [ ] Capitals labels remain in `RouteCard`, `StepCard`, `ResumeSheet` and in some admin widgets.

### In the inventory, not built, outside this work

`ActionMenu`, `CommandPalette`, `Toolbar`, `LoadMore`, `SearchableList`, `Prose`, `TableOfContents`, `Breadcrumbs`,
`DateTime`, `RelativeTime`, `CopyButton`, `DiffView`, `ThreeColumnLayout`, `TwoPaneLayout`, `FocusLayout`,
`ContentLayout`, `DocsLayout`, `PrintLayout`. `AsyncState` covers what `ErrorState` and `LoadingRegion` were planned
for, and `AuthLayout` covers `CenteredLayout` for sign-in.

## Open questions

- Type scale: the design uses 16/24 body and 26/32 panel headings, and its muted grey fails APCA Lc 90. Unchanged.
- Date input: native, React Aria or our own (`COMPONENTS.md` §13).
- Is the contacts explanation window (screen 4и-1) an approved modal? ADR-102 does not list it.
- `COMPONENTS.md` §13 still calls the `Icon` API undecided, while `Icon` is built with a `name` prop.
- `BoardColumn` shows its `count` on a line under the heading; decorative counts in headings were rejected.
- `Input` defaults to 40px; the design's 56px field is `size="lg"`.
- `ToggleGroup` takes `layout="columns"` (three) where the gap document says `columns={3}`; `MessageBubble` sides are
  `bot` / `me` where it says assistant / person.
- `Dock` draws what it is given above its buttons; opening and closing that area is left to the caller.
- `ProductShell` widths 1176 and 1392 include the side padding.

## Smaller points noted in review

Not decided and not confirmed by a run.

- `Tile` size `sm` (32px) is not in the gap document.
- `Panel` with `header={null}` and no title renders an empty section.
- The toast entrance offset is 4px; 8px is the other candidate.
- `FileDrop` and other molecules that use hooks have no `"use client"`.
- The inline `Field` label is a quarter of the width.
- `AuthLayout` takes its card width from the drawer token and has no `main` landmark.
- A `Dock` with content above its buttons may cover the end of the page.
- The focus ring of the scrolling `Drawer` body may fall off screen at the edges.
- `Drawer` and `Dialog` each hold a copy of `FULL_VIEWPORT_STYLE`.
