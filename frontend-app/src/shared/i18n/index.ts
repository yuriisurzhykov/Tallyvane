import { createUseStrings } from "frontend-shared/i18n";
import enDictionary from "./locales/en.json" with { type: "json" };
import ruDictionary from "./locales/ru.json" with { type: "json" };

/** The sign-in screens, which are in English. */
export const useStrings = createUseStrings(enDictionary);

/** Every screen of the product design. */
export const useConsoleStrings = createUseStrings(ruDictionary);

/** The language dates and relative times are written in on the same screens. */
export const CONSOLE_LOCALE = "ru";

export { enDictionary };
