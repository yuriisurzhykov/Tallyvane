import { Children, isValidElement, type ReactNode } from "react";

/** `grouped` is one container with lines between rows; `separate` gives each row its own card; `plain` has no borders. */
export type ListVariant = "grouped" | "separate" | "plain";

export interface ListProps {
    /** @default "grouped" */
    readonly variant?: ListVariant;
    /** The accessible name of the list. */
    readonly label?: string;
    /** Each child gets its own list item. Anything can be a child, including nothing. */
    readonly children: ReactNode;
    /** Layout and position only, applied to the `ul`. */
    readonly className?: string;
}

const LIST_CLASS: Record<ListVariant, string> = {
    grouped: "divide-y divide-border-subtle rounded-card border border-border-subtle bg-surface-elevated",
    separate: "flex flex-col gap-stack-tight",
    plain: "flex flex-col gap-inline",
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
export function List({ variant = "grouped", label, children, className }: ListProps) {
    const items = Children.toArray(children);
    const listClass = [LIST_CLASS[variant], className].filter(Boolean).join(" ");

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
