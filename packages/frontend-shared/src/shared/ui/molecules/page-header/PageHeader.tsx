import type { ReactNode } from "react";
import { Heading } from "../../atoms/heading";
import { Text } from "../../atoms/text";

export interface PageHeaderProps {
    /** The page's only h1. */
    readonly title: string;
    /** A short line above the title. */
    readonly eyebrow?: string;
    /** A line under the title. */
    readonly subtitle?: string;
    /** Before the text, usually an icon button that brings its own accessible name. */
    readonly back?: ReactNode;
    /** After the text, a control that brings its own accessible name. */
    readonly action?: ReactNode;
    /** Centres the text column; back and action keep their sides. */
    readonly align?: "start" | "center";
    /** Layout only, applied to the header. */
    readonly className?: string;
}

const ROW_CLASS = "flex items-start gap-stack-tight";
const TEXT_COLUMN_CLASS = "flex min-w-0 flex-1 flex-col gap-inline-tight";

/** The top of a screen: optional back and action slots either side of the title, eyebrow and subtitle. */
export function PageHeader({ title, eyebrow, subtitle, back, action, align = "start", className }: PageHeaderProps) {
    const textColumnClass = align === "center" ? `${ TEXT_COLUMN_CLASS } text-center` : TEXT_COLUMN_CLASS;

    return (
        <header className={ [ROW_CLASS, className].filter(Boolean).join(" ") }>
            { back }
            <div className={ textColumnClass }>
                { eyebrow ? <Text variant="small" color="secondary">{ eyebrow }</Text> : null }
                <Heading level={ 1 } variant="title1">{ title }</Heading>
                { subtitle ? <Text variant="small" color="secondary">{ subtitle }</Text> : null }
            </div>
            { action }
        </header>
    );
}
