import { Meter as BaseMeter } from "@base-ui/react/meter";
import type { DotTone } from "../../atoms/dot";
import { VisuallyHidden } from "../../atoms/visually-hidden";

export interface MeterSegment {
    /** The shared status tone from `Dot`; `neutral` is an empty segment. */
    readonly tone: DotTone;
}

interface MeterCommonProps {
    /** Copy arrives as a prop below Tier 3 (`COMPONENTS.md` §12) — this component owns no words of its own. Wired to Base UI's `Meter.Label` via `aria-labelledby`. */
    readonly label: string;
    /** Screen-reader text for the whole value, passed through as `aria-valuetext`. */
    readonly valueText?: string;
    /** Keeps the label for assistive tech only, through `VisuallyHidden`. */
    readonly hideLabel?: boolean;
    readonly className?: string;
}

export interface MeterValueProps extends MeterCommonProps {
    readonly value: number;
    /** @default 0, Base UI's own default. */
    readonly min?: number;
    /** @default 100, Base UI's own default. */
    readonly max?: number;
    readonly segments?: never;
}

export interface MeterSegmentsProps extends MeterCommonProps {
    /** One equal-width bar per entry. Non-neutral segments count as the value out of the total. */
    readonly segments: readonly MeterSegment[];
    readonly value?: never;
    readonly min?: never;
    readonly max?: never;
}

/** Either a continuous `value` within `min`/`max`, or a row of `segments`. */
export type MeterProps = MeterValueProps | MeterSegmentsProps;

/**
 * Same tone-to-colour pairing as `atoms/dot` (text role, not fill role).
 * `neutral` is the empty segment here, not Dot's muted dot.
 */
const SEGMENT_TONE_CLASS: Record<DotTone, string> = {
    neutral: "bg-surface-inset",
    info: "bg-status-info-text",
    attention: "bg-status-attention-text",
    success: "bg-status-success-text",
    danger: "bg-status-danger-text",
    dormant: "bg-status-dormant-text",
};

const countFilled = (segments: readonly MeterSegment[]): number =>
    segments.filter((segment) => segment.tone !== "neutral").length;

/**
 * Tier 0 — a value within a range, semantically distinct from `Progress`
 * (task completion) even though the two currently share a visual language.
 * Behaviour, `aria-valuenow`/`min`/`max`/`valuetext`, and the default
 * percentage formatting are all Base UI's own (`@base-ui/react/meter`,
 * ADR-031); this component supplies only tokens and the smaller public
 * surface over the compound `Root`/`Track`/`Indicator`/`Label`/`Value` API.
 *
 * Two looks: a continuous bar for `value`, or a row of equal segments for
 * `segments`, where each segment carries a `Dot` tone (`neutral` is empty).
 * In segments mode the meter's value is the count of non-neutral segments
 * out of the total. `valueText` becomes `aria-valuetext` in both modes.
 *
 * Unlike the native HTML `<meter>`, Base UI's own `Meter` has no
 * `low`/`high`/`optimum` sub-range attributes — a value-within-a-range only,
 * so this component adds nothing on top.
 */
export function Meter(props: MeterProps) {
    const { label, valueText, hideLabel, className } = props;
    const rootProps = props.segments
        ? { value: countFilled(props.segments), min: 0, max: props.segments.length }
        : { value: props.value, min: props.min, max: props.max };
    // Base UI's default text is the value as a percentage, which for a count of segments would be wrong.
    const spokenText = valueText ?? (props.segments ? `${ String(rootProps.value) } / ${ String(props.segments.length) }` : undefined);
    const labelNode = (
        <BaseMeter.Label className="text-small text-text-secondary">{ label }</BaseMeter.Label>
    );

    return (
        <BaseMeter.Root
            value={ rootProps.value }
            { ...(rootProps.min === undefined ? {} : { min: rootProps.min }) }
            { ...(rootProps.max === undefined ? {} : { max: rootProps.max }) }
            { ...(spokenText === undefined ? {} : { getAriaValueText: () => spokenText }) }
            className={ ["flex flex-col gap-inline-tight", className].filter(Boolean).join(" ") }
        >
            <div className="flex items-center justify-between gap-inline">
                { hideLabel ? <VisuallyHidden>{ labelNode }</VisuallyHidden> : labelNode }
                { props.segments ? null : <BaseMeter.Value className="text-small text-text-secondary"/> }
            </div>
            { props.segments ? (
                <div aria-hidden="true" className="flex gap-inline-tight">
                    { props.segments.map((segment, index) => (
                        <span key={ index } className={ `flex-1 h-inline rounded-chip ${ SEGMENT_TONE_CLASS[segment.tone] }` }/>
                    )) }
                </div>
            ) : (
                /* Same track/indicator shape as `Progress`, and the same reasoning for it — see that component's README. */
                <BaseMeter.Track className="relative h-inline-tight overflow-hidden rounded-pill bg-surface-inset">
                    <BaseMeter.Indicator className="absolute rounded-pill bg-interactive-primary"/>
                </BaseMeter.Track>
            ) }
        </BaseMeter.Root>
    );
}
