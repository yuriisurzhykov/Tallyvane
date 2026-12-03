import { Dot, type DotTone } from "../../atoms/dot";
import { Text } from "../../atoms/text";

/** One event in the history. `date` arrives already formatted for display. */
export interface TimelineItem {
    readonly id: string;
    readonly date: string;
    readonly title: string;
    readonly note?: string;
    /** The meaning of the dot. Defaults to `neutral` when left out. */
    readonly tone?: DotTone;
    /** Marks the event the application is at now. */
    readonly current?: boolean;
}

export interface TimelineProps {
    /** Names the whole list for assistive technology. */
    readonly label: string;
    /** Events in order, first to last from top to bottom. */
    readonly items: readonly TimelineItem[];
    /** Layout only, applied to the list. */
    readonly className?: string;
}

/**
 * The vertical hairline between two dots. It sits in the gutter after the dot and stretches to the next item, so
 * the last item has none. Colour and width are the `timelineConnector` tokens.
 */
const CONNECTOR_CLASS =
    "w-0 flex-1 border-l-(length:--ds-component-timeline-connector-width) border-l-(color:--ds-component-timeline-connector-color)";

/**
 * The history of one application as a vertical list of events, each with a status dot, a date, a title and an
 * optional note. The current event is announced as the step the user is on.
 */
export function Timeline({ label, items, className }: TimelineProps) {
    const listClassName = ["m-0 flex list-none flex-col p-0", className].filter(Boolean).join(" ");

    return (
        <ol aria-label={ label } className={ listClassName }>
            { items.map((item, index) => {
                const isLast = index === items.length - 1;
                const contentClassName = isLast ? "flex min-w-0 flex-col" : "flex min-w-0 flex-col pb-stack";

                return (
                    <li
                        key={ item.id }
                        aria-current={ item.current ? "step" : undefined }
                        className="flex gap-inline"
                    >
                        <div aria-hidden="true" className="flex flex-col items-center">
                            <div className="flex h-group-gap items-center">
                                <Dot tone={ item.tone ?? "neutral" }/>
                            </div>
                            { isLast ? null : <span className={ CONNECTOR_CLASS }/> }
                        </div>
                        <div className={ contentClassName }>
                            <Text variant="caption" color="muted">{ item.date }</Text>
                            <Text variant="bodyStrong" color={ item.current ? "primary" : "secondary" }>{ item.title }</Text>
                            { item.note ? <Text variant="small" color="secondary">{ item.note }</Text> : null }
                        </div>
                    </li>
                );
            }) }
        </ol>
    );
}
