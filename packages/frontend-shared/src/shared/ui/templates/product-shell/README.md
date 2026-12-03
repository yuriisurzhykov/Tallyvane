# product-shell

The frame of the product's screens: a header, one centred column, an optional dock — Tier 2.

## What needed doing

`AppShell` is a console: a sidebar of places and a bar with a title. The product is not a console. Its home
is one next step with the route behind it, and the design canvas the screens follow draws it as a single calm
column with the wordmark above and the "what's new?" field pinned below. A sidebar made the product look like
the thing it explicitly is not.

## What was actually done

`ProductShell` takes the wordmark, an optional way back, optional header actions, an optional dock, and a
width. The widths are layout roles, not numbers in a class. By default the dock is sticky with a fade above
it, so content scrolling under the composer dissolves instead of being cut. It owns the `#main-content`
landmark, the same id `AppShell` uses, so a skip link means the same thing in both frames.

`AppShell` stays for the admin app, where a list of places is exactly what is wanted.

## Product widths, centring and a floating dock

2026-12-03. `width` gained `product` (`--layout-product-max-width`) and `product-wide`
(`--layout-product-wide-max-width`) beside `column` and `wide`; `column` stays the default, so existing screens
keep their look. `centered` centres the content, wrapped as one block, in the height left under the header and
above any dock room; it is not offset to compensate for the header. `dockPlacement="floating"` is for a dock that
is fixed by itself, such as `Dock`: the shell renders it unwrapped and replaces the bottom padding of the content
with three large control heights, enough for a title and one row of actions. A taller dock will cover the end of
the page. Removing the sticky wrapper altogether was rejected because the home passes `Composer`, which is in the
page flow and would stop being pinned. Measuring the dock was rejected because it would make the frame a client
component.
