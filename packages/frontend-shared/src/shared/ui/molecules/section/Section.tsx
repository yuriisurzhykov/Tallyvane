import { useId, type ReactNode } from "react";
import { Heading, type HeadingLevel } from "../../atoms/heading";
import { Text } from "../../atoms/text";

export interface SectionProps {
    /** The section's name: the heading text, and the accessible name of the region. */
    readonly title: string;
    /** One short line under the title, saying what the section holds. */
    readonly lead?: string;
    /** The place in the page's outline; 2 unless the section sits under another heading. */
    readonly level?: HeadingLevel;
    readonly children: ReactNode;
    /** Layout only, applied to the section. */
    readonly className?: string;
}

/**
 * A titled block of a page: a heading, an optional lead line under it, then the content. The region is named by
 * the title alone, so the lead stays out of its name. `Heading` takes no `id`, so the id sits on a wrapper around it.
 */
export function Section({ title, lead, level = 2, children, className }: SectionProps) {
    const titleId = useId();

    return (
        <section aria-labelledby={ titleId } className={ ["flex flex-col gap-stack-tight", className].filter(Boolean).join(" ") }>
            <div className="flex flex-col gap-inline-tight">
                <div id={ titleId }>
                    <Heading level={ level } variant="bodyStrong">{ title }</Heading>
                </div>
                { lead ? <Text variant="small" color="secondary">{ lead }</Text> : null }
            </div>
            { children }
        </section>
    );
}
