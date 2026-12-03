# message-log

The scrolling column of a conversation: messages rest on the bottom and new ones are followed. An organism.

## What needed doing

2026-12-03. The conversation needs one place that scrolls, keeps a short exchange next to the bottom edge, shows the
typing indicator and the answer buttons after the messages, and follows new content without pulling a reader away from
older messages. Screen readers need new messages announced, and keyboard users need to be able to scroll.

## Why nothing existing could be reused

`ScrollArea` draws styled scrollbars, but its only props are `children` and `className`. The element that scrolls is
Base UI's viewport inside it, and the atom forwards no ref, scroll handler, role, name or focus ring to that element,
so the follow rule could only reach it by walking the atom's internal DOM. Building on it needs those props added to
`ScrollArea` first; until then this log scrolls natively, with the browser's scrollbar. `LiveRegion` is a visually
hidden announcer fed with separate text, while the log is itself the visible live region, so using both would announce
each message twice. `List` and `AsyncState` have no scroll behaviour. `Stack` provides the column and is composed here
for the messages.

## What was done

The root is a focusable `role="log"` element with `aria-label`, which implies a polite live region, so no `aria-live`
is added. A `Stack` with `mt-auto` inside it holds the messages, then `typing` from the start side, then `quickReply`
wrapped and aligned to the end. Switched-off slots add no wrapper, so they add no gap.

Whether the reader is at the end is recorded on every scroll event, since after content lands the distance to the end
no longer tells where they were. "Near" means within 48 CSS pixels. After a render, a layout effect scrolls to the end
only if the content height changed and the reader was there, before the browser paints. The effect runs on commits of
`MessageLog`, so height that changes inside a child without the log re-rendering, such as a late image, is picked up
only at the next render. The rejected alternative was a `ResizeObserver`, which would cover that case but adds an
observer that nothing needs yet. Server-rendered markup sits at the top until hydration.

The caller must bound the height through `className` or its parent layout.

## Understandable, scalable, extensible

The follow rule is one effect and one scroll handler. The log never inspects its children, so another kind of message
needs no change here. A jump-to-latest control, if designed, could read the same recorded position.

## SOLID

Single responsibility: layout and scroll position of a conversation, with no message data or state. Open/closed: new
content arrives through `children` and the two slots. Interface segregation: only `label` and `children` are required.
Dependency inversion: the typing indicator and buttons are passed in, not imported.
