import type { ReactNode } from "react";
import { Row } from "../../atoms/row";
import { Stack } from "../../atoms/stack";
import { Text } from "../../atoms/text";

export type StatDeltaTone = "success" | "danger" | "neutral";

export interface StatDelta {
    /** Already formatted, e.g. `"+12%"` or `"−3 today"` — `Stat` lays it out, it does not compute it. */
    readonly value: string;
    /** `"success"`/`"danger"` for a real up/down, `"neutral"` for no change — deliberately narrower than the five-value `Tone` union: a delta only ever moves one of three ways. */
    readonly tone: StatDeltaTone;
}

export type StatSize = "md" | "lg";
export type StatAlign = "start" | "center";

export interface StatProps {
    readonly label: string;
    /** Typically a `Numeric` or `Money` the caller already built — `Stat` lays it out, it never formats it itself. */
    readonly value: ReactNode;
    readonly delta?: StatDelta;
    /** `"lg"` sets the value in the display style, for a summary figure. Defaults to `"md"`. */
    readonly size?: StatSize;
    /** `"center"` centres the label and the value row. Defaults to `"start"`. */
    readonly align?: StatAlign;
    /** Layout and position only — see `COMPONENTS.md` §11. */
    readonly className?: string;
}

const CENTRED_STACK_CLASS = "items-center text-center";
const CENTRED_ROW_CLASS = "justify-center";

/**
 * Forwards `tone` straight to `Text`'s own tone resolution rather than a
 * second `Record<StatDeltaTone, string>` lookup — `COMPONENTS.md` §2's
 * "Text's variant/tone resolution counts as neither [domain nor
 * presentation knowledge]" applies here exactly the way it already does
 * for every other component that reuses `Text` for a coloured label.
 * `"neutral"` is the one case `Text`'s own tone union leaves to `color`,
 * so it is spelled out explicitly rather than relying on `Text`'s default.
 */
function DeltaText({ tone, children }: { readonly tone: StatDeltaTone; readonly children: ReactNode }) {
    return tone === "neutral" ? (
        <Text variant="small" color="secondary">
            {children}
        </Text>
    ) : (
        <Text variant="small" tone={tone}>
            {children}
        </Text>
    );
}

/**
 * Tier 1 — composes `Row`/`Stack`/`Text` (Tier 0) to lay out one large
 * number with a label and an optional delta: analytics, and the Today
 * header. Per `COMPONENTS.md` §4, this component does not format `value`
 * itself — the caller passes an already-rendered `Numeric`/`Money`, and
 * `Stat`'s own job is only where the label and delta sit around it.
 */
export function Stat({ label, value, delta, size = "md", align = "start", className }: StatProps) {
    const centred = align === "center";
    const stackClassName = [centred ? CENTRED_STACK_CLASS : null, className].filter(Boolean).join(" ");

    return (
        <Stack gap="stack-tight" {...(stackClassName ? { className: stackClassName } : {})}>
            <Text variant="caption" color="secondary">
                {label}
            </Text>
            <Row gap="inline-tight" {...(centred ? { className: CENTRED_ROW_CLASS } : {})}>
                {size === "lg" ? <Text variant="display">{value}</Text> : value}
                {delta ? <DeltaText tone={delta.tone}>{delta.value}</DeltaText> : null}
            </Row>
        </Stack>
    );
}
