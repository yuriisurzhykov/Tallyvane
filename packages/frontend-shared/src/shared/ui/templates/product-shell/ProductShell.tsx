import type { ReactNode } from "react";
import { SkipLink } from "../../atoms/skip-link";

const MAIN_CONTENT_ID = "main-content";

export interface ProductShellProps {
    /** The product's wordmark, usually a link home. Always shown, at the start of the header. */
    readonly brand: ReactNode;
    /** A way back, for a screen that is one step inside another. It sits before the wordmark. */
    readonly back?: ReactNode;
    /** What sits at the end of the header: a shortcut, the account. */
    readonly actions?: ReactNode;
    /** Stays at the bottom of the screen while the page scrolls under it. */
    readonly dock?: ReactNode;
    /**
     * `sticky` is for content in the page flow: the shell pins it over a fade. `floating` is for a dock that
     * positions itself, such as `Dock`: the shell renders it as it is and keeps room below the content.
     * @default "sticky"
     */
    readonly dockPlacement?: "sticky" | "floating";
    /**
     * `column` is the narrow reading column and `wide` sets a document beside its notes. `product` and
     * `product-wide` are for screens laid out across the page.
     * @default "column"
     */
    readonly width?: "column" | "wide" | "product" | "product-wide";
    /** Centres the content vertically in the height left under the header. @default false */
    readonly centered?: boolean;
    /** `SkipLink`'s label — a prop, because copy belongs to the caller below Tier 3. */
    readonly skipLinkLabel: string;
    readonly children: ReactNode;
}

const WIDTH_CLASS = {
    column: "max-w-(--layout-column-max-width)",
    wide: "max-w-(--layout-column-wide-max-width)",
    product: "max-w-(--layout-product-max-width)",
    "product-wide": "max-w-(--layout-product-wide-max-width)",
} as const;

/** Room for a floating dock with a title and one row of large controls, so the end of the page can scroll clear of it. */
const FLOATING_DOCK_ROOM_CLASS = "pb-[calc(var(--control-height-lg)*3)]";

/**
 * Tier 2 — the product's own frame: a calm header, one centred column, and an optional dock at the bottom.
 * There is no sidebar: the product is a conversation with one next step, not a console to navigate, and
 * everything that is not the next step is a quiet icon in the header.
 *
 * Owns the `#main-content` landmark the skip link jumps to, like `AppShell`, so the two frames agree on what
 * "the content" is.
 */
export function ProductShell({
    brand,
    back,
    actions,
    dock,
    dockPlacement = "sticky",
    width = "column",
    centered = false,
    skipLinkLabel,
    children,
}: ProductShellProps) {
    const column = `mx-auto w-full ${WIDTH_CLASS[width]} px-screen-padding`;
    const floating = dock !== undefined && dockPlacement === "floating";
    const mainClass = [
        column,
        "flex-1 pt-stack-tight",
        floating ? FLOATING_DOCK_ROOM_CLASS : "pb-section-gap",
        centered ? "flex flex-col justify-center" : "",
    ]
        .filter(Boolean)
        .join(" ");

    return (
        <div className="flex min-h-dvh flex-col">
            <SkipLink href={`#${MAIN_CONTENT_ID}`}>{skipLinkLabel}</SkipLink>
            <header className={`${column} flex items-center gap-stack-tight py-stack`}>
                {back}
                <div className="flex-1">{brand}</div>
                {actions !== undefined ? <div className="flex items-center gap-inline">{actions}</div> : null}
            </header>
            <main id={MAIN_CONTENT_ID} className={mainClass}>
                {/* One wrapper, so centring moves the content as a block and leaves its own layout alone. */}
                {centered ? <div>{children}</div> : children}
            </main>
            {floating ? dock : null}
            {dock !== undefined && !floating ? (
                <div className="sticky bottom-0 bg-linear-to-t from-surface-primary from-60% to-transparent pt-stack pb-stack">
                    <div className={column}>{dock}</div>
                </div>
            ) : null}
        </div>
    );
}
