import "server-only";
import { cache } from "react";
import { cookies, headers } from "next/headers";
import { getConsoleI18n } from "./consoleI18n";
import { CONSOLE_LANGUAGE_COOKIE, resolveConsoleLanguage } from "./consoleLanguage";

/** Resolves the request's persisted choice or browser language once per render request. */
export const getServerConsoleLanguage = cache(async () => {
    const [cookieJar, requestHeaders] = await Promise.all([cookies(), headers()]);
    return resolveConsoleLanguage(
        cookieJar.get(CONSOLE_LANGUAGE_COOKIE)?.value ?? null,
        requestHeaders.get("accept-language"),
    );
});

/** The server component form of the same translator and formatters used by the client context. */
export const getServerConsoleI18n = cache(async () => {
    const { locale } = await getServerConsoleLanguage();
    return getConsoleI18n(locale);
});
