import { createUseStrings } from "frontend-shared/i18n";
import consoleDictionary from "./locales/console.en.json" with { type: "json" };
import enDictionary from "./locales/en.json" with { type: "json" };

/** The sign-in screens and the screens of the earlier design. */
export const useStrings = createUseStrings(enDictionary);

/** Every screen of the product design. */
export const useConsoleStrings = createUseStrings(consoleDictionary);

/** The language dates and relative times are written in on the same screens. */
export const CONSOLE_LOCALE = "en-US";

export { enDictionary };
