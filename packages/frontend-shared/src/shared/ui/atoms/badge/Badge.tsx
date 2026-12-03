import type { ReactNode } from "react";
import { Chip, type ChipTone } from "../chip";

export type BadgeTone = ChipTone;
export type BadgeTreatment = "solid" | "subtle";

export interface BadgeProps {
    /** A badge with no tone is unstyled by accident, not by choice — no ambient default, same reasoning as `Dot`'s `tone`. */
    readonly tone: BadgeTone;
    /** @default "subtle" */
    readonly treatment?: BadgeTreatment;
    /** The label. */
    readonly children: ReactNode;
    readonly className?: string;
}

/** A status label that cannot be pressed: `Chip` with fully round ends, which say "label" without another cue. */
export function Badge({ tone, treatment = "subtle", children, className }: BadgeProps) {
    return (
        <Chip tone={ tone } treatment={ treatment } shape="pill" { ...(className ? { className } : {}) }>
            { children }
        </Chip>
    );
}
