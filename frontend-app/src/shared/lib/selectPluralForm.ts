export interface PluralForms {
    /** 1 */
    readonly one: string;
    /** 0, 2, 3 and so on */
    readonly other: string;
}

const ENGLISH_PLURALS = new Intl.PluralRules("en-US");

/** The form of an English noun that agrees with the number. */
export function selectPluralForm(count: number, forms: PluralForms): string {
    return ENGLISH_PLURALS.select(count) === "one" ? forms.one : forms.other;
}
