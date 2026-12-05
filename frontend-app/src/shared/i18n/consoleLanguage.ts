export const CONSOLE_LANGUAGE_COOKIE = "tallyvane-console-language";

export type ConsoleLocale = "en-US" | "ru-RU";
export type ConsoleLanguagePreference = ConsoleLocale | "browser";

export interface ConsoleLanguageResolution {
    readonly preference: ConsoleLanguagePreference;
    readonly locale: ConsoleLocale;
}

interface LanguageRange {
    readonly tag: string;
    readonly quality: number;
    readonly specificity: number;
    readonly order: number;
}

const SUPPORTED_LOCALES: readonly ConsoleLocale[] = ["en-US", "ru-RU"];
const DEFAULT_LOCALE: ConsoleLocale = "en-US";
const QUALITY_PATTERN = /^(?:0(?:\.\d{0,3})?|1(?:\.0{0,3})?)$/;

/** The saved console choice wins; an invalid cookie is ignored and browser preferences are considered. */
export function resolveConsoleLanguage(cookieValue: string | null, acceptLanguage: string | null): ConsoleLanguageResolution {
    if (isConsoleLocale(cookieValue)) return { preference: cookieValue, locale: cookieValue };
    return { preference: "browser", locale: resolveAcceptLanguage(acceptLanguage) };
}

/** Accepts only exact language tags supported by the console. */
export function isConsoleLocale(value: unknown): value is ConsoleLocale {
    return value === "en-US" || value === "ru-RU";
}

/** Validates the radio's explicit choice or browser-reset option at the server boundary. */
export function isConsoleLanguagePreference(value: unknown): value is ConsoleLanguagePreference {
    return value === "browser" || isConsoleLocale(value);
}

function resolveAcceptLanguage(header: string | null): ConsoleLocale {
    const ranges = parseLanguageRanges(header);
    const ranked = SUPPORTED_LOCALES.map((locale) => ({ locale, match: mostSpecificRange(locale, ranges) }))
        .filter((candidate) => candidate.match !== undefined && candidate.match.quality > 0)
        .sort((left, right) => {
            const qualityDifference = (right.match?.quality ?? 0) - (left.match?.quality ?? 0);
            return qualityDifference || (left.match?.order ?? 0) - (right.match?.order ?? 0);
        });
    return ranked[0]?.locale ?? DEFAULT_LOCALE;
}

function parseLanguageRanges(header: string | null): LanguageRange[] {
    if (header === null || header.trim() === "") return [];
    return header.split(",").flatMap((part, order) => {
        const [rawTag, ...parameters] = part.trim().split(";");
        const tag = rawTag?.trim().toLowerCase();
        if (tag === undefined || !isLanguageRange(tag)) return [];
        const qualityParameter = parameters.find((parameter) => /^\s*q\s*=/i.test(parameter));
        const qualityMatch = qualityParameter?.match(/^\s*q\s*=\s*([^=;]+)\s*$/i);
        if (qualityParameter !== undefined && qualityMatch === null) return [];
        const qualityText = qualityMatch?.[1]?.trim() ?? "1";
        if (!QUALITY_PATTERN.test(qualityText)) return [];
        const quality = Number(qualityText);
        return [{ tag, quality, specificity: tag === "*" ? 0 : tag.split("-").length, order }];
    });
}

function isLanguageRange(tag: string): boolean {
    if (tag === "*") return true;
    try {
        return Intl.getCanonicalLocales(tag).length === 1;
    } catch {
        return false;
    }
}

function mostSpecificRange(locale: ConsoleLocale, ranges: readonly LanguageRange[]): LanguageRange | undefined {
    const normalizedLocale = locale.toLowerCase();
    const language = normalizedLocale.split("-")[0];
    const exact = ranges.filter((range) => range.tag === normalizedLocale);
    if (exact.length > 0) return exact.sort((left, right) => left.order - right.order)[0];
    return ranges
        .filter(
            (range) =>
                range.tag === "*" ||
                normalizedLocale === range.tag ||
                normalizedLocale.startsWith(`${range.tag}-`) ||
                range.tag.split("-")[0] === language,
        )
        .sort((left, right) => right.specificity - left.specificity || left.order - right.order)[0];
}
