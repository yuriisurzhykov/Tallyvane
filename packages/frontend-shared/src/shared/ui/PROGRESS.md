# Shared UI progress

State on 2026-12-03, branch `claude/shared-ui-components`. `COMPONENTS.md` says what each component is for; this file
says what is built and what is left.

## Done

New: `Chip`, `ChipButton`, `Tile`, `InputGroup` (with `InputFrame`), `Section`, `PageHeader`, `ListItem`, `List`,
`AsyncState`, `ChoiceCard`, `Dock`, `AuthLayout`, `Waveform`, `TypingDots`, `MessageBubble`, `MessageLog`,
`Highlight`, `Timeline`, `Board`.

Extended or rebuilt: `Icon`, `Button`, `IconButton`, `Badge`, `Tag`, `Avatar`, `Surface`, `Input`, `Field`,
`SearchField`, `PasswordField`, `NumberField`, `Autocomplete`, `Combobox`, `Panel`, `Stat`, `Toggle`, `ToggleGroup`,
`Grid`, `Row`, `Stack`, `FileDrop`, `Composer`, `Meter`, `Drawer`, `Dialog`, `ProductShell`.

Moved onto them in the apps: both sign-in frames (`AuthLayout`), the device and activity lists (`List`, `ListItem`,
`AsyncState`).

## Left to do

### Defects

- [ ] Accessibility suite: 780 pass, 2 fail, both the `Drawer` "With header" story (light and dark). The cause is not
      confirmed; the likely one is a scrolling body that the keyboard cannot reach.
- [ ] Classes that produce no CSS, older than this branch: `font-semibold` (`Track`; also keeps a selected large
      `Toggle` at weight 500), `w-4` (`Select`), `data-[starting-style]:translate-y-1` (`ToastRegion`).
- [ ] `DeviceNameEdit` in the app puts a `div` and a `p` inside the button of `InlineEdit`.

### Checks not run

- [ ] Contrast suite (`test:contrast`).
- [ ] Visual baselines: they are expected to change and were not regenerated.
- [ ] Nothing was looked at in a browser: popup alignment of `Autocomplete` and `Combobox`, new layouts, dark
      `Highlight` colours.
- [ ] Screen reader: `TypingDots` inside `MessageLog` may be announced twice.

### Not built or not moved

- [ ] `DateField` / `DateTimeField`: waits for the date input decision.
- [ ] The product screens of the design. Most new components have no call site yet.
- [ ] Admin lists `VersionList`, `ProviderCards`, `CostTable` are still built by hand.
- [ ] `PageFrame` draws its own header instead of `PageHeader` (left as is by decision).
- [ ] Capitals labels remain in `RouteCard`, `StepCard`, `ResumeSheet`.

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
