# timeline

The history of one application as a vertical list of events: a status dot, a connector to the next event, the date, the title and an optional note. A molecule, built from `Dot` and `Text`.

## What needed doing

2026-12-03. An application has a history of dated events (applied, screened, interviewed, offered), and the person needs to read it top to bottom and see which event they are at now. Dates arrive already formatted, so the component formats nothing and knows nothing about what an event means. The dot's colour is the caller's `tone`, so the status vocabulary stays in the domain layer, and the current event is announced to assistive technology as the step.

## Why nothing existing could be reused

`Track` (atoms/track) is the closest thing and it cannot be reused. It draws stops in a horizontal row, with its connectors as `before:` pseudo-elements that run sideways between columns, and it scrolls horizontally on narrow screens. A vertical history needs the connector running down the gutter beside each event, and `Track`'s layout has no vertical axis to adapt. Changing `Track` to support both orientations would widen a component whose README says it draws a route, which is a different thing from an event history, so it stays as it is.

`Dot` is reused as the marker. It has no label, so it is `aria-hidden` and the date and title carry the meaning, which is what the dot's own README asks for when a dot accompanies text that already says the same thing.

The connector takes its colour and width from the `timelineConnector` component tokens, which `theme/generated/tokens.css` emits as `--ds-component-timeline-connector-*`; the classes read those variables directly, as `status-badge` does with its own.

## What was done

`Timeline` renders an `<ol aria-label>` with one `<li>` per item. Each item is a row of two columns. The gutter holds a `Dot` on a fixed `h-group-gap` row, centred, and then a connector that is a zero-width column with a left border, so it stretches from below the dot to the top of the next item and is omitted after the last item. The content column holds the date as `Text caption muted`, the title as `Text bodyStrong` and the note as `Text small secondary` when it is given. The current item gets `aria-current="step"`, and its title is `primary` while the other titles are `secondary`. Gaps between items use the `stack` role on the content column, and the last item has none.

The rejected alternative was an absolutely positioned connector drawn by the list over the items. That needs the list to measure each row to place the line, which breaks when a note wraps, and `Track`'s README already records the same objection to an overlay. The chosen form keeps the connector inside each row, so it cannot fall out of step with the items.

The dot's vertical position is approximate. The caption line is 22px and the dot is 8px, so a dot centred in the 24px `h-group-gap` row sits within 1px of the date's centre. Nothing was rendered to check this in a browser.

Tone defaults to `neutral` when an item leaves it out, because the dot needs some tone and `neutral` is the only one with no status meaning.

## Understandable, scalable, extensible

A reader sees the whole component in one file: a list, a row, a gutter with a dot and a line, and a column of three texts. Adding a sixth tone or a fourth text field is a local change. The component takes items as data and has no knowledge of applications, statuses or dates beyond the strings it is given. Layout classes come only through `className` on the list.

## SOLID

Single responsibility: the component draws a vertical event list and nothing else; formatting dates and mapping statuses to tones are the caller's. Open/closed: a new tone is a new `DotTone` member that `Dot` already covers, so the timeline does not change. Dependency inversion: the component depends on `Dot` and `Text` through their public props, not on their class names, and it receives its data through `items` rather than fetching it.
