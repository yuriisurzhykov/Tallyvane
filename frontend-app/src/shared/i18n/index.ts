import { createUseStrings } from "frontend-shared/i18n";
import consoleDictionary from "./locales/console.en.json" with { type: "json" };
import enDictionary from "./locales/en.json" with { type: "json" };
import ruDictionary from "./locales/ru.json" with { type: "json" };

/** The sign-in screens and the screens of the earlier design. */
export const useStrings = createUseStrings(enDictionary);

/** Every screen of the product design. */
export const useConsoleStrings = createUseStrings(consoleDictionary);

/** The language dates and relative times are written in on the same screens. */
export const CONSOLE_LOCALE = "en-US";

/** Russian strings for the Russian product screens. */
export const useRussianConsoleStrings = createUseStrings(ruDictionary);

/** Locale for Russian dates and relative times. */
export const RUSSIAN_CONSOLE_LOCALE = "ru";

export { enDictionary };
