export interface RussianPluralForms {
    /** 1, 21, 31 */
    readonly one: string;
    /** 2–4, 22–24 */
    readonly few: string;
    /** 0, 5–20, 25–30 */
    readonly many: string;
}

const RUSSIAN_PLURALS = new Intl.PluralRules("ru");

/** The Russian form of a noun that agrees with the number. */
export function selectRussianPluralForm(count: number, forms: RussianPluralForms): string {
    switch (RUSSIAN_PLURALS.select(count)) {
        case "one":
            return forms.one;
        case "few":
            return forms.few;
        default:
            return forms.many;
    }
}
