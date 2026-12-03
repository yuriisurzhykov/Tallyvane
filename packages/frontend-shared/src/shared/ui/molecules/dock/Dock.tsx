import type { ReactNode } from "react";
import { Grid } from "../../atoms/grid";
import { Text } from "../../atoms/text";

export type DockColumns = 1 | 2 | 3;

export interface DockProps {
    /** How many equal columns the actions share. @default 3 */
    readonly columns?: DockColumns;
    /** A centred line across the top of the bar. Omit for a bar with no title. */
    readonly title?: string;
    /** Expandable content drawn above the actions, inside the bar. Omit when there is none. */
    readonly above?: ReactNode;
    /** The accessible name of the region. */
    readonly label: string;
    /** The main actions, one per column cell. */
    readonly children: ReactNode;
    /** Layout and position only. */
    readonly className?: string;
}

/** Pinned to the bottom centre of the screen, over the page; `z-fab` keeps it below an open scrim or dialog. */
const ROOT_CLASS = "fixed bottom-section-gap left-1/2 z-fab w-full max-w-(--layout-column-max-width) -translate-x-1/2";

/** Drawn as its own surface: the shared `Surface` has no shadow and a subtler border, and a dock needs both. */
const SURFACE_CLASS =
    "flex flex-col gap-stack rounded-surface border border-border-default bg-surface-elevated p-stack shadow-elevation2";

/**
 * A floating bar of the screen's main actions. The title and the `above` area span the full width; the actions
 * share the bar in equal columns.
 */
export function Dock({ columns = 3, title, above, label, children, className }: DockProps) {
    return (
        <section aria-label={ label } className={ [ROOT_CLASS, className].filter(Boolean).join(" ") }>
            <div className={ SURFACE_CLASS }>
                { title ? <Text variant="bodyStrong" className="text-center">{ title }</Text> : null }
                { above ? <div>{ above }</div> : null }
                <Grid columns={ columns } gap="stack">{ children }</Grid>
            </div>
        </section>
    );
}
