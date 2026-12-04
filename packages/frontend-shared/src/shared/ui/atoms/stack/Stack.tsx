import type { ReactNode } from "react";
import { GAP_CLASS_NAME, type SpacingRole } from "./spacing-role";

export type { SpacingRole };

export interface StackProps {
    /** No default — forces a deliberate choice of role at every call site. */
    readonly gap: SpacingRole;
    readonly children: ReactNode;
    /** Layout and position only — see `COMPONENTS.md` §11. */
    readonly className?: string;
}

/** Tier 0 — vertical flow. Gaps only from the spacing roles; there is no other way to space children apart. */
export function Stack({ gap, children, className }: StackProps) {
    return <div
        className={ ["flex flex-col", GAP_CLASS_NAME[gap], className].filter(Boolean).join(" ") }>{ children }</div>;
}
