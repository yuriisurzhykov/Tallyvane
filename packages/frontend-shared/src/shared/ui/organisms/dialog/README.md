# Dialog

The modal window, over Base UI's Dialog. Used only where the owner approved one (ADR-102); by default a screen edits in place and creates in a `Drawer`. Controlled (`open`), no close button of its own: the caller decides how it ends, so a blocking window ignores Escape and the backdrop and an explanatory one closes on both.
