import type { ReactNode } from "react";

export type HighlightCategory = "place" | "project" | "tech" | "result" | "mentor" | "docs";

export interface HighlightProps {
    /** Which kind of phrase this is; sets its colour. */
    readonly category: HighlightCategory;
    /** Pressed state, read only when `onClick` is set. Leave it out for an action that is not a toggle. */
    readonly active?: boolean;
    /** The marked phrase. */
    readonly children: ReactNode;
    /** Makes the phrase a keyboard-reachable button. Without it the phrase is plain marked text. */
    readonly onClick?: () => void;
    /** Layout only, applied to the mark. */
    readonly className?: string;
}

const MARK_CLASS = "rounded-chip px-inline-tight box-decoration-clone";

/** Full class names, not built from the category, so Tailwind sees every one. */
const IDLE_CLASS: Record<HighlightCategory, string> = {
    place: "bg-category-place text-text-primary border-b-2 border-category-place-text",
    project: "bg-category-project text-text-primary border-b-2 border-category-project-text",
    tech: "bg-category-tech text-text-primary border-b-2 border-category-tech-text",
    result: "bg-category-result text-text-primary border-b-2 border-category-result-text",
    mentor: "bg-category-mentor text-text-primary border-b-2 border-category-mentor-text",
    docs: "bg-category-docs text-text-primary border-b-2 border-category-docs-text",
};

const ACTIVE_CLASS: Record<HighlightCategory, string> = {
    place: "bg-category-place-text text-text-on-accent",
    project: "bg-category-project-text text-text-on-accent",
    tech: "bg-category-tech-text text-text-on-accent",
    result: "bg-category-result-text text-text-on-accent",
    mentor: "bg-category-mentor-text text-text-on-accent",
    docs: "bg-category-docs-text text-text-on-accent",
};

/** A plain button that takes its font and colour from the mark around it, so the phrase reads as running text. */
const BUTTON_CLASS = "inline cursor-pointer border-0 bg-transparent p-0 [font:inherit] [color:inherit] rounded-chip focus-visible:focus-ring";

/** A phrase marked inside running text in the colour of its category. With `onClick` the phrase is a button. */
export function Highlight({ category, active, children, onClick, className }: HighlightProps) {
    const isActive = active === true;
    const markClass = [MARK_CLASS, isActive ? ACTIVE_CLASS[category] : IDLE_CLASS[category], className].filter(Boolean).join(" ");

    if (!onClick) {
        return <mark className={ markClass }>{ children }</mark>;
    }

    return (
        <mark className={ markClass }>
            <button type="button" className={ BUTTON_CLASS } aria-pressed={ active } onClick={ onClick }>
                { children }
            </button>
        </mark>
    );
}
