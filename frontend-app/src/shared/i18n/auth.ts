import { createUseStrings } from "frontend-shared/i18n";
import enDictionary from "./locales/en.json" with { type: "json" };

/** English copy for sign-in and the earlier product design. */
export const useAuthStrings = createUseStrings(enDictionary);
export { enDictionary };
