import consoleEn from "./locales/console/en.json" with { type: "json" };
import consoleRu from "./locales/console/ru.json" with { type: "json" };
import {
    formatDayAndMonth,
    formatNearbyDay,
    formatNearbyDayAndTime,
    formatRelativeTime,
    formatTimeOfDay,
    formatYearRange,
    type NearbyDayWords,
    selectPluralForm,
    type PluralForms,
} from "@/shared/lib";
import type { ConsoleLocale } from "./consoleLanguage";

export type ConsoleNamespace = keyof typeof consoleEn;
export type ConsoleStringKey = {
    [Namespace in ConsoleNamespace]: `${ Namespace }.${ Extract<keyof (typeof consoleEn)[Namespace], string> }`;
}[ConsoleNamespace];

export type ConsoleStringVariables = Record<string, string | number>;
export type ConsoleStringLookup = (key: ConsoleStringKey, variables?: ConsoleStringVariables) => string;

export interface ConsoleFormatting {
    readonly dayAndMonth: (moment: Date) => string;
    readonly timeOfDay: (moment: Date) => string;
    readonly nearbyDay: (moment: Date, now: Date) => string;
    readonly nearbyDayAndTime: (moment: Date, now: Date) => string;
    readonly yearRange: (startedMonth: string | null, endedMonth: string | null) => string;
    readonly relativeTime: (moment: Date, now: Date) => string;
    readonly pluralForm: (count: number, forms: PluralForms) => string;
}

export interface ConsoleI18n {
    readonly strings: ConsoleStringLookup;
    readonly format: ConsoleFormatting;
}

type ConsoleDictionary = Record<string, Record<string, string>>;

const RUSSIAN_DICTIONARY: typeof consoleEn = consoleRu;
const ENGLISH_STRINGS = flattenDictionary(consoleEn);
const RUSSIAN_STRINGS = flattenDictionary(RUSSIAN_DICTIONARY);

/** Creates one locale-bound copy and formatting API. The Russian dictionary must have the full English key shape. */
export function getConsoleI18n(locale: ConsoleLocale): ConsoleI18n {
    const messages = locale === "ru-RU" ? RUSSIAN_STRINGS : ENGLISH_STRINGS;
    const strings: ConsoleStringLookup = (key, variables) => {
        const message = messages[key];
        if (message === undefined) throw new Error(`Unknown console string: ${ key }`);
        if (variables === undefined) return message;
        return Object.entries(variables).reduce(
            (text, [name, value]) => text.replaceAll(`{${ name }}`, () => String(value)),
            message,
        );
    };
    const words: NearbyDayWords = {
        today: strings("dates.today"),
        yesterday: strings("dates.yesterday"),
        tomorrow: strings("dates.tomorrow"),
    };
    return {
        strings,
        format: {
            dayAndMonth: (moment) => formatDayAndMonth(moment, locale),
            timeOfDay: (moment) => formatTimeOfDay(moment, locale),
            nearbyDay: (moment, now) => formatNearbyDay(moment, now, locale, words),
            nearbyDayAndTime: (moment, now) => formatNearbyDayAndTime(moment, now, locale, words),
            yearRange: (startedMonth, endedMonth) => formatYearRange(startedMonth, endedMonth, strings("dates.now")),
            relativeTime: (moment, now) => formatRelativeTime(moment, now, locale),
            pluralForm: (count, forms) => selectPluralForm(count, forms, locale),
        },
    };
}

function flattenDictionary(dictionary: ConsoleDictionary): Record<string, string> {
    const flattened: Record<string, string> = {};
    for (const [namespace, values] of Object.entries(dictionary)) {
        for (const [key, value] of Object.entries(values)) {
            flattened[`${ namespace }.${ key }`] = value;
        }
    }
    return flattened;
}
