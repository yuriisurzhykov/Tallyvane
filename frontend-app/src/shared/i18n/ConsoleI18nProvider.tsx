"use client";

import { createContext, use } from "react";
import { getConsoleI18n, type ConsoleI18n, type ConsoleStringKey, type ConsoleStringVariables } from "./consoleI18n";
import type { ConsoleLanguagePreference, ConsoleLocale } from "./consoleLanguage";

interface ConsoleI18nContextValue extends ConsoleI18n {
    readonly preference: ConsoleLanguagePreference;
}

export interface ConsoleI18nProviderProps {
    readonly locale: ConsoleLocale;
    readonly preference: ConsoleLanguagePreference;
    readonly children: React.ReactNode;
}

const ConsoleI18nContext = createContext<ConsoleI18nContextValue | null>(null);

/** Shares request-resolved console copy and locale-bound formatters with client components. */
export function ConsoleI18nProvider({ locale, preference, children }: ConsoleI18nProviderProps) {
    const i18n = getConsoleI18n(locale);
    return <ConsoleI18nContext value={{ ...i18n, preference }}>{children}</ConsoleI18nContext>;
}

/** Looks up one fully typed console key in the request's selected language. */
export function useStrings(key: ConsoleStringKey, variables?: ConsoleStringVariables): string {
    return useConsoleI18n().strings(key, variables);
}

/** Locale-bound date, relative-time and plural formatting for console screens. */
export function useConsoleFormatting(): ConsoleI18n["format"] {
    return useConsoleI18n().format;
}

/** The pure typed translator for interpolation from render callbacks and list mapping. */
export function useConsoleStringLookup(): ConsoleI18n["strings"] {
    return useConsoleI18n().strings;
}

/** The saved choice as shown in the profile control, including browser-following mode. */
export function useConsoleLanguagePreference(): ConsoleLanguagePreference {
    return useConsoleI18n().preference;
}

function useConsoleI18n(): ConsoleI18nContextValue {
    const value = use(ConsoleI18nContext);
    if (value === null) throw new Error("Console i18n hooks must be used inside ConsoleI18nProvider.");
    return value;
}
