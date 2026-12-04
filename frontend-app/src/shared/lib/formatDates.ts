const DAY_MS = 86_400_000;

export interface NearbyDayWords {
    readonly today: string;
    readonly yesterday: string;
    readonly tomorrow: string;
}

const ENGLISH_NEARBY_DAY_WORDS: NearbyDayWords = {
    today: "today",
    yesterday: "yesterday",
    tomorrow: "tomorrow",
};

/** “October 3” */
export function formatDayAndMonth(moment: Date, locale = "en-US"): string {
    return new Intl.DateTimeFormat(locale, { day: "numeric", month: "long" }).format(moment);
}

/** “3:00 PM” */
export function formatTimeOfDay(moment: Date, locale = "en-US"): string {
    const hour: "2-digit" | "numeric" = locale === "ru-RU" ? "2-digit" : "numeric";
    return new Intl.DateTimeFormat(locale, { hour, minute: "2-digit" }).format(moment);
}

/** “today”, “yesterday”, “tomorrow” or “October 3” */
export function formatNearbyDay(
    moment: Date,
    now: Date,
    locale = "en-US",
    words: NearbyDayWords = ENGLISH_NEARBY_DAY_WORDS,
): string {
    const daysAgo = Math.round((startOfDay(now) - startOfDay(moment)) / DAY_MS);
    if (daysAgo === 0) return words.today;
    if (daysAgo === 1) return words.yesterday;
    if (daysAgo === -1) return words.tomorrow;
    return formatDayAndMonth(moment, locale);
}

/** “today, 8:12 AM” or “October 10, 9:40 PM” */
export function formatNearbyDayAndTime(
    moment: Date,
    now: Date,
    locale = "en-US",
    words: NearbyDayWords = ENGLISH_NEARBY_DAY_WORDS,
): string {
    return `${formatNearbyDay(moment, now, locale, words)}, ${formatTimeOfDay(moment, locale)}`;
}

/** “2023–2025”, “2023 – present”, or an empty text when the beginning is not known. Months come as `2023-04`. */
export function formatYearRange(startedMonth: string | null, endedMonth: string | null, present = "present"): string {
    if (startedMonth === null) return "";
    const startedYear = startedMonth.slice(0, 4);
    if (endedMonth === null) return `${startedYear} – ${present}`;
    const endedYear = endedMonth.slice(0, 4);
    return startedYear === endedYear ? startedYear : `${startedYear}–${endedYear}`;
}

/** A short relative time for activity that is not current. */
export function formatRelativeTime(moment: Date, now: Date, locale: string): string {
    const elapsed = Math.max(0, now.getTime() - moment.getTime());
    const format = new Intl.RelativeTimeFormat(locale, { numeric: "auto" });
    if (elapsed < 3_600_000) return format.format(-Math.floor(elapsed / 60_000), "minute");
    if (elapsed < DAY_MS) return format.format(-Math.floor(elapsed / 3_600_000), "hour");
    return format.format(-Math.floor(elapsed / DAY_MS), "day");
}

function startOfDay(moment: Date): number {
    return new Date(moment.getFullYear(), moment.getMonth(), moment.getDate()).getTime();
}
