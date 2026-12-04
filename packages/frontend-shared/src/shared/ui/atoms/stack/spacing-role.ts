/** Every spacing role a flow primitive (`Stack`, `Row`, `Grid`) accepts for `gap`. */
export type SpacingRole = "inline-tight" | "inline" | "stack-tight" | "stack" | "group-gap" | "section-gap";

/** The one class per role, kept beside the union so the three primitives cannot space things differently. */
export const GAP_CLASS_NAME: Record<SpacingRole, string> = {
    "inline-tight": "gap-inline-tight",
    inline: "gap-inline",
    "stack-tight": "gap-stack-tight",
    stack: "gap-stack",
    "group-gap": "gap-group-gap",
    "section-gap": "gap-section-gap",
};
