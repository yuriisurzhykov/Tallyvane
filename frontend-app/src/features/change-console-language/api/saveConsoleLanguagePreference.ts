"use server";

import { cookies } from "next/headers";
import { Viewers } from "auth-kit/entities/viewer";
import { serverApi } from "@/shared/api";
import { CONSOLE_LANGUAGE_COOKIE, isConsoleLanguagePreference } from "@/shared/i18n/consoleLanguage";

const COOKIE_MAX_AGE_SECONDS = 31_536_000;

/** Saves an explicit console language or clears the choice to follow the browser. */
export async function saveConsoleLanguagePreference(preference: unknown): Promise<void> {
    if (!isConsoleLanguagePreference(preference)) throw new Error("Unsupported console language preference.");

    const viewer = await new Viewers(await serverApi()).current();
    if (viewer === undefined) throw new Error("A signed-in person is required to change the console language.");

    const cookieJar = await cookies();
    if (preference === "browser") {
        cookieJar.delete(CONSOLE_LANGUAGE_COOKIE);
        return;
    }
    cookieJar.set(CONSOLE_LANGUAGE_COOKIE, preference, {
        httpOnly: true,
        secure: process.env.NODE_ENV === "production",
        sameSite: "lax",
        path: "/",
        maxAge: COOKIE_MAX_AGE_SECONDS,
    });
}
