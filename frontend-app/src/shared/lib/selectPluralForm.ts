export interface PluralForms {
    /** The category `one`. */
    readonly one: string;
    /** The category `few` in Russian. */
    readonly few: string;
    /** The category `many` in Russian. */
    readonly many: string;
    /** The category `other` in English and other languages. */
    readonly other: string;
}

/** The locale's noun form that agrees with the number. */
export function selectPluralForm(count: number, forms: PluralForms, locale = "en-US"): string {
    switch (new Intl.PluralRules(locale).select(count)) {
        case "one":
            return forms.one;
        case "few":
            return forms.few;
        case "many":
            return forms.many;
        default:
            return forms.other;
    }
}
