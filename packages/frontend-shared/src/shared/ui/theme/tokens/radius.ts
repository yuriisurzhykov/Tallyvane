import { definePrimitives } from "design-token-engine";

/**
 * Corner radii. Deliberately larger than is usual for a developer tool — that
 * generosity is part of the warm character, and it is the one place the design
 * spends softness freely.
 *
 * `full` is reserved for round shapes: true circles (avatars, status dots)
 * and pills/capsules on a non-square box (the `pill` role, `Badge`/`Tag`'s
 * own shape) — anything where the intent is "as round as this box allows",
 * not a fixed corner softness.
 */
export const radius = definePrimitives({
    sm: "0.5rem",
    md: "0.75rem",
    lg: "1rem",
    xl: "1.5rem",
    // px, alone in this file: `full` is not a size but the idiom for "as round
    // as this box allows", and scaling it with the reader's font size would be
    // meaningless.
    full: "9999px",
});
