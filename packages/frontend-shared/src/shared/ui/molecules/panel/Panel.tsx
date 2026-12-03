import { Fragment, type ReactNode } from "react";
import { Surface, type SurfaceVariant } from "../../atoms/surface";
import { Separator } from "../../atoms/separator";
import { Heading, type HeadingLevel } from "../../atoms/heading";

/** `lg` is the panel a screen is built around: more room and the large corner. */
export type PanelPadding = "md" | "lg";
export type PanelAlign = "start" | "center";

export interface PanelProps {
    /**
     * Proxies `Surface`'s own three variants rather than fixing one — which
     * surface level a header/body/footer card sits at (a plain card in the
     * page flow, a raised one, a recessed one) is exactly the decision
     * `Surface` already owns; `Panel` composes it, not re-decides it.
     * @default "primary"
     */
    readonly variant?: SurfaceVariant;
    /** @default "md" */
    readonly padding?: PanelPadding;
    /** @default "start" */
    readonly align?: PanelAlign;
    /** Draws a line between header, body and footer. Without it they are spaced apart instead. @default true */
    readonly divided?: boolean;
    /** The panel's heading, drawn first in the header area. */
    readonly title?: string;
    /** @default 2 */
    readonly titleLevel?: HeadingLevel;
    /** Rendered before `children`. Omit for a panel with no header. */
    readonly header?: ReactNode;
    /** The body. Every panel has one — a panel with nothing to show is an `EmptyState`, not an empty `Panel`. */
    readonly children: ReactNode;
    /** Rendered after `children`. Omit for a panel with no footer. */
    readonly footer?: ReactNode;
    /** Layout and position only — see `COMPONENTS.md` §11. Forwarded to `Surface`, never used for colour. */
    readonly className?: string;
}

const PADDING_CLASS: Record<PanelPadding, string> = {
    md: "p-stack",
    lg: "p-section-gap",
};

/**
 * Tier 0 composing Tier 0 (`COMPONENTS.md` §2): `Surface` already owns
 * background, border and radius for all three of its variants, and this
 * component's only job on top is three structural slots and the dividers
 * between whichever of them are actually present — it imposes no
 * competing visual decision of its own, which is exactly the test §2 sets
 * for one Tier-0 primitive composing another.
 *
 * `header`/`footer` are plain `ReactNode` props, not compound
 * `Panel.Header`/`Panel.Footer` parts. `SKILL.md` §3.2 reserves a
 * Context-backed compound API for a component "genuinely drowning in
 * configuration," with real structural variability for its parts to
 * coordinate on — three stable, non-interacting slots in a fixed visual
 * order is precisely the "two or three stable props... wrapping that in a
 * compound API is pure ceremony" case that same section calls out.
 * `Button`'s own `leadingIcon`/`trailingIcon` sitting beside a required
 * `children` is the direct sibling precedent for "optional named slot next
 * to required content" already established in this package.
 */
export function Panel({
    variant = "primary",
    padding = "md",
    align = "start",
    divided = true,
    title,
    titleLevel = 2,
    header,
    children,
    footer,
    className,
}: PanelProps) {
    const head =
        title === undefined && header === undefined ? undefined : (
            <>
                { title === undefined ? null : <Heading level={ titleLevel } variant="title2">{ title }</Heading> }
                { header }
            </>
        );
    const sections = [head, children, footer].filter((section) => section !== undefined);
    const classNames = [align === "center" ? "text-center" : undefined, className].filter(Boolean).join(" ");

    return (
        <Surface variant={ variant } radius={ padding === "lg" ? "large" : "card" } { ...(classNames ? { className: classNames } : {}) }>
            { divided ? (
                sections.map((section, index) => (
                    // Sections have a fixed order, so the position identifies each one.
                    <Fragment key={ index }>
                        { index === 0 ? null : <Separator/> }
                        <div className={ PADDING_CLASS[padding] }>{ section }</div>
                    </Fragment>
                ))
            ) : (
                <div className={ `flex flex-col gap-group-gap ${ PADDING_CLASS[padding] }` }>
                    { sections.map((section, index) => <div key={ index }>{ section }</div>) }
                </div>
            ) }
        </Surface>
    );
}
