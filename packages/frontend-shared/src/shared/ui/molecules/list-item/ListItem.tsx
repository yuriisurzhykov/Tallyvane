import type { ReactElement, ReactNode } from "react";
import { useRender } from "@base-ui/react/use-render";
import { mergeProps } from "@base-ui/react/merge-props";
import { Text } from "../../atoms/text";

export type ListItemDensity = "regular" | "slim";
export type ListItemOrientation = "row" | "tile";

interface ListItemFrameProps {
    /** Controls after the main area, outside the element given in `render`. */
    readonly actions?: ReactNode;
    /** Extra content under the row, such as a status chooser. */
    readonly panel?: ReactNode;
    /** `slim` keeps title and subtitle on one line, with less padding. @default "regular" */
    readonly density?: ListItemDensity;
    /** `tile` stacks `leading` above the text. @default "row" */
    readonly orientation?: ListItemOrientation;
    /** @default false */
    readonly selected?: boolean;
    /** Layout only, applied to the root. */
    readonly className?: string;
}

interface ListItemTextProps extends ListItemFrameProps {
    readonly title: ReactNode;
    readonly subtitle?: ReactNode;
    /** At the end of the main area: a `Chip`, a date. Not a control, because the main area may itself be one. */
    readonly meta?: ReactNode;
    /** Before the text: usually a `Tile` or an `Avatar`. */
    readonly leading?: ReactNode;
    /** What the main area is rendered as: an `<a href>` or a `<button type="button">`. */
    readonly render?: ReactElement;
    readonly content?: never;
}

interface ListItemContentProps extends ListItemFrameProps {
    /**
     * A main area the caller lays out, for one that holds its own controls or block elements. It is a plain `div`,
     * never a link or button, and `actions` line up with its top.
     */
    readonly content: ReactNode;
    readonly title?: never;
    readonly subtitle?: never;
    readonly meta?: never;
    readonly leading?: never;
    readonly render?: never;
}

export type ListItemProps = ListItemTextProps | ListItemContentProps;

const MAIN_PADDING: Record<ListItemDensity, string> = {
    regular: "px-stack py-stack",
    slim: "px-stack py-inline-tight",
};

const MAIN_DIRECTION: Record<ListItemOrientation, string> = {
    row: "flex-row items-center",
    tile: "flex-col items-start",
};

const TEXT_WIDTH: Record<ListItemOrientation, string> = {
    row: "flex-1",
    tile: "w-full",
};

const TEXT_CLASS: Record<ListItemDensity, string> = {
    regular: "flex-col",
    slim: "flex-row items-baseline gap-inline",
};

const LINE_CLASS: Record<ListItemDensity, string> = {
    regular: "break-words",
    slim: "truncate",
};

const INTERACTIVE_CLASS = "cursor-pointer outline-none transition-hover focus-visible:focus-ring";

/** A node React would draw nothing for gets no wrapper, so `cond && <x/>` leaves no empty gap. */
function isShown(node: ReactNode): boolean {
    return node !== undefined && node !== null && node !== "" && typeof node !== "boolean";
}

interface MainLook {
    readonly custom: boolean;
    readonly interactive: boolean;
    readonly density: ListItemDensity;
    readonly orientation: ListItemOrientation;
    readonly selected: boolean;
}

/** Caller-laid content gets padding and the selected fill only; the text layout also reacts to the pointer. */
function mainClassName({ custom, interactive, density, orientation, selected }: MainLook): string {
    const fill = selected ? "bg-surface-selected" : undefined;
    if (custom) {
        return ["min-w-0 flex-1", MAIN_PADDING[density], fill].filter(Boolean).join(" ");
    }
    return [
        "flex min-w-0 flex-1 gap-inline rounded-control text-left",
        MAIN_DIRECTION[orientation],
        MAIN_PADDING[density],
        interactive ? INTERACTIVE_CLASS : undefined,
        // A selected row keeps its own fill under the pointer.
        interactive && !selected ? "hover:bg-surface-row-hover" : undefined,
        fill,
    ].filter(Boolean).join(" ");
}

interface RowTextParts {
    readonly title: ReactNode;
    readonly subtitle: ReactNode;
    readonly meta: ReactNode;
    readonly leading: ReactNode;
    readonly density: ListItemDensity;
    readonly orientation: ListItemOrientation;
}

/** Leading, the two text lines and meta. Spans throughout: a `<button>` may hold only phrasing content. */
function rowText({ title, subtitle, meta, leading, density, orientation }: RowTextParts): ReactNode {
    return (
        <>
            { isShown(leading) ? <span className="flex shrink-0 items-center">{ leading }</span> : null }
            <span className={ `flex min-w-0 ${ TEXT_WIDTH[orientation] } ${ TEXT_CLASS[density] }` }>
                <Text variant="bodyStrong" render={ <span/> } className={ LINE_CLASS[density] }>{ title }</Text>
                { isShown(subtitle) ? <Text variant="small" color="secondary" className={ LINE_CLASS[density] }>{ subtitle }</Text> : null }
            </span>
            { isShown(meta) ? <span className="flex shrink-0 items-center gap-inline-tight text-small text-text-muted">{ meta }</span> : null }
        </>
    );
}

/**
 * The one row a list is made of. The list wraps each one in its own `<li>`. Only the main area becomes the link or
 * button, so `actions` and `panel` are never nested inside it.
 */
export function ListItem({
    title,
    subtitle,
    meta,
    leading,
    actions,
    panel,
    render,
    density = "regular",
    orientation = "row",
    selected = false,
    className,
    content,
}: ListItemProps) {
    const custom = content !== undefined;
    const mainClassNames = mainClassName({ custom, interactive: render !== undefined, density, orientation, selected });
    const children = custom ? content : rowText({ title, subtitle, meta, leading, density, orientation });

    const main = useRender({
        defaultTagName: "div",
        ...(render ? { render } : {}),
        props: mergeProps<"div">({ className: mainClassNames, children }, selected ? { "aria-current": true } : {}),
    });

    return (
        <div className={ ["flex min-w-0 flex-col", className].filter(Boolean).join(" ") }>
            <div className={ custom ? "flex flex-wrap items-start" : "flex items-center" }>
                { main }
                { isShown(actions) ? <div className={ `flex shrink-0 items-center gap-inline-tight pr-stack ${ custom ? "py-stack" : "pl-inline" }` }>{ actions }</div> : null }
            </div>
            { isShown(panel) ? <div className="px-stack pb-stack">{ panel }</div> : null }
        </div>
    );
}
