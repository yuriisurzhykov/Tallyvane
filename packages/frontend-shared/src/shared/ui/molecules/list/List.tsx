import { Children, isValidElement, type ReactNode } from "react";

/** `grouped` is one container with lines between rows; `separate` gives each row its own card; `plain` has no borders. */
export type ListVariant = "grouped" | "separate" | "plain";

export type ListGap = "stack-tight" | "inline" | "stack";

export interface ListProps {
    /** @default "grouped" */
    readonly variant?: ListVariant;
    /** The accessible name of the list. */
    readonly label?: string;
    /** Each child gets its own list item. Anything can be a child, including nothing. */
    readonly children: ReactNode;
    /** Space between rows. Defaults to what suits the variant; a grouped list draws lines instead and ignores it. */
    readonly gap?: ListGap;
    /** Layout and position only, applied to the `ul`. */
    readonly className?: string;
}

const LIST_CLASS: Record<ListVariant, string> = {
    grouped: "divide-y divide-border-subtle rounded-card border border-border-subtle bg-surface-elevated",
    separate: "flex flex-col",
    plain: "flex flex-col",
};

const DEFAULT_GAP: Record<ListVariant, ListGap | undefined> = {
    grouped: undefined,
    separate: "stack-tight",
    plain: "inline",
};

const GAP_CLASS: Record<ListGap, string> = {
    "stack-tight": "gap-stack-tight",
    inline: "gap-inline",
    stack: "gap-stack",
};

const ITEM_CLASS: Record<ListVariant, string | undefined> = {
    grouped: undefined,
    separate: "rounded-card border border-border-subtle bg-surface-elevated",
    plain: undefined,
};

/**
 * The container for rows. It knows nothing about what a row is: every child, element or text, is wrapped in its own
 * `li`. `Children.toArray` drops `null`, `false` and `undefined`, so conditional rows leave no empty item behind.
 */
export function List({ variant = "grouped", label, gap, children, className }: ListProps) {
    const items = Children.toArray(children);
    const rowGap = variant === "grouped" ? undefined : (gap ?? DEFAULT_GAP[variant]);
    const listClass = [LIST_CLASS[variant], rowGap ? GAP_CLASS[rowGap] : undefined, className].filter(Boolean).join(" ");

    return (
        <ul aria-label={ label } className={ listClass }>
            { items.map((child, index) => (
                // `toArray` keys every element; text children have no key, so their position stands in.
                <li key={ isValidElement(child) ? (child.key ?? index) : index } className={ ITEM_CLASS[variant] }>
                    { child }
                </li>
            )) }
        </ul>
    );
}
