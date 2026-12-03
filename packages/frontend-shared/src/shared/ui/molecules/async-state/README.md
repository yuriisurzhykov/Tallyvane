# async-state

One component that shows loading, error with retry, empty, or the content, chosen by a single `status` — Tier 1, composing `Spinner`, `Callout`, `Button` and `Stack`/`Row` (Tier 0).

## What needed doing

2026-12-03. The device list and the activity list each write the same four-way branch by hand: a skeleton with a visually hidden "loading" word, a danger callout with a "try again" button, an empty state, and the content. Each copy makes its own choices about where the retry sits, whether the alert is a live region and what the loading announcement says. A shared component removes that drift, and it needs to exist before the next list is written.

## Why nothing existing could be reused

`Spinner` covers only the loading view, and its own `label` already makes it a `role="status"` region, so it is the right loading atom but not a state switch. `Callout` gives the danger message but is a `role="note"` with no `role` prop, so an alert region has to wrap it from outside. `EmptyState` covers the empty view and is passed in through the `empty` slot rather than rebuilt here. `Skeleton`, which the widgets use for loading, shows placeholder boxes rather than a labelled spinner, so reusing it would have meant a second, separate loading style. Nothing else chooses between views.

## What was done

`status` picks one of four views. Loading renders `Spinner` with `loadingLabel`, so the spinner is the one status region and the label is not announced twice. Error renders a `role="alert"` wrapper around `Callout tone="danger"` with `errorMessage`, and a neutral `Button` for retry only when both `retryLabel` and `onRetry` are given; the button sits outside the alert so the alert announces only the message. Empty renders the `empty` slot as given. Ready renders `children`. A plain `div` carries `className` for every status, so layout reaches whichever view is showing. The rejected alternative was a compound API with `<AsyncState.Loading>` and similar parts; the four views are mutually exclusive and share one `status`, so a single prop union is simpler for callers and keeps the choice in one place. Because `errorMessage` is optional in the API, an error state with no message shows an empty alert region; this is left as the caller's responsibility rather than inventing a fallback text.

## Understandable, scalable, extensible

Understandable: one `status` prop chooses the view, and each view reads top to bottom in `renderStatus`. Scalable: a new list adopts the component by passing its four inputs and does not restate the branch. Extensible: a fifth status or a different retry placement changes one function, and existing callers keep their current props.

## SOLID

Single responsibility: choosing and laying out the four views, while each view's visuals stay in their own atoms and molecules. Open/closed: a new status is an added union member and branch, with no existing branch changed. Interface segregation: the props are flat and optional, and a caller that needs no retry omits both retry props. Dependency inversion: the component depends only on the public props of `Spinner`, `Callout`, `Button` and `Stack`/`Row`, and takes the `empty` content as a `ReactNode`, so it never imports `EmptyState` or a feature type.
