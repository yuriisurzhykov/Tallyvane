import { defineComponentTokens } from "design-token-engine";

/**
 * The square or round tile that fronts a row: an icon, initials or a picture.
 *
 * Only the 48px step lives here. The other tile sizes are the control heights, so a tile lines up with the buttons
 * beside it; nothing else is 48px tall, so that step has no shared role to borrow.
 */
export const tileTokens = defineComponentTokens("tile", {
    sizeLg: "{dimension.12}",
});
