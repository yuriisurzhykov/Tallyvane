import type { ReactNode } from "react";
import { Grid, type GridColumns } from "../../atoms/grid";
import { Stack } from "../../atoms/stack";
import { Text } from "../../atoms/text";
import { Section } from "../../molecules/section";

export interface BoardProps {
    /** The accessible name of the board's region. */
    readonly label: string;
    /** Passed to `Grid`: a count of equal columns, or one fraction per column. Applies from the `md` breakpoint up. */
    readonly columns: GridColumns;
    /** The `BoardColumn`s, in reading order. */
    readonly children: ReactNode;
    /** Layout only, applied to the region. */
    readonly className?: string;
}

export interface BoardColumnProps {
    /** The column's heading, and the accessible name of its region. */
    readonly title: string;
    /** Shown under the heading, above the cards. A zero is shown. */
    readonly count?: ReactNode;
    /** One short line under the title, saying what the column holds. */
    readonly lead?: string;
    /** The cards. */
    readonly children: ReactNode;
    /** Layout only, applied to the column. */
    readonly className?: string;
}

/** A named region that lays its columns side by side, and in one column below `md`. */
export function Board({ label, columns, children, className }: BoardProps) {
    return (
        <section aria-label={ label } { ...(className !== undefined ? { className } : {}) }>
            {/* `Grid` sets its tracks inline, so only an important utility can override them on narrow screens. */}
            <Grid columns={ columns } gap="stack" className="max-md:grid-cols-1!">
                { children }
            </Grid>
        </section>
    );
}

/** A titled column of cards. It stacks whatever it is given and knows nothing about what a card is. */
export function BoardColumn({ title, count, lead, children, className }: BoardColumnProps) {
    const hasCount = count !== undefined && count !== null && typeof count !== "boolean";

    return (
        <Section
            title={ title }
            { ...(lead !== undefined ? { lead } : {}) }
            { ...(className !== undefined ? { className } : {}) }
        >
            { hasCount ? <Text variant="small" color="secondary" render={ <div/> }>{ count }</Text> : null }
            <Stack gap="stack">{ children }</Stack>
        </Section>
    );
}
