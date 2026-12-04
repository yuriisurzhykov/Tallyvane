# auth-layout

The page every signed-out screen shares: the brand, one card in the middle, the small links below — Tier 2.

## What needed doing

2026-12-03. The product app and the admin app each carried their own `AuthFrame`, the same page twice, differing only in the badge beside the mark. Both drew the title as plain text, so the signed-out screens had no heading in their outline.

## Why nothing existing could be reused

`PageFrame`, `AppShell` and `ProductShell` are frames for a signed-in person: a side column or a header, a content column and a skip link past the navigation. None of them centres a single card in the page's height or puts links under it.

## What was done

`AuthLayout` composes `Stack`, `Row`, `Surface`, `Heading`, `Text` and `Link` with the classes the two frames already used, and the title is now the page's `h1`. It holds no strings and no addresses: the brand, badge and card content are slots, and the footer links arrive as `href` and `label` pairs. `footerLabel` turns the links into a named `nav`; without it they stay a plain row, because an unnamed landmark tells a screen reader little. It adds no `main` landmark or skip link, which the frames it replaces did not have either. A `variant="admin"` switch was rejected: the admin difference is just something beside the brand, which a `badge` slot says without the template knowing which apps exist.

## Understandable, scalable, extensible

One file read top to bottom matches the page from top to bottom. Another signed-out screen is only new children, and another app is only a different brand, badge and link list. `className` is for how the page sits in its parent.

## SOLID

The template has one reason to change, the placement of a signed-out page. Slots keep it open to new content without edits, and it depends only on atoms, never on an app's dictionary or routes. Its props are the few things that actually differ between callers.

## Footer link size

2026-12-03. The footer links carried no text style and inherited 16px, which the contrast suite cannot judge because no
text style has that size. They take `text-small`, chosen by the owner.
