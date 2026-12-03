# Dialog

The modal window, over Base UI's Dialog. Used only where the owner approved one (ADR-102); by default a screen edits in place and creates in a `Drawer`. Controlled (`open`), no close button of its own: the caller decides how it ends, so a blocking window ignores Escape and the backdrop and an explanatory one closes on both.

## The approved design

2026-12-03. The window now has its own width (`--layout-dialog-max-width`) instead of borrowing the drawer's, the `surface` radius, `section-gap` padding (the 32px spacing role), and `align="start" | "center"` on `Popup`, default `start`. Centring is text alignment only, so a direct child such as the action keeps its full width. A `dismissible` prop was rejected because the caller already decides: a controlled window with no `onOpenChange` ignores Escape and the backdrop, and one that acts on it closes on both, so a second switch could only contradict the first.
