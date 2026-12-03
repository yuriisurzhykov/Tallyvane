import { defineContract } from "design-token-engine";

/**
 * One role per kind of thing this interface rounds. `controlLarge` is the tall button and field, rounder
 * than the small controls so that both keep the same look at their own height.
 *
 * `surface` is where this departs from the specification, which calls the role
 * `panel`. Same meaning, and the name was chosen deliberately.
 */
export const radiusContract = defineContract({
    category: "radius",
    required: ["chip", "control", "controlLarge", "card", "surface", "pill"],
});
