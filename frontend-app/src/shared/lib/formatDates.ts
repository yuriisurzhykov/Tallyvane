const LOCALE = "en-US";
const DAY_MS = 86_400_000;

/** “October 3” */
export function formatDayAndMonth(moment: Date): string {
    return new Intl.DateTimeFormat(LOCALE, { day: "numeric", month: "long" }).format(moment);
}

/** “3:00 PM” */
export function formatTimeOfDay(moment: Date): string {
    return new Intl.DateTimeFormat(LOCALE, { hour: "numeric", minute: "2-digit" }).format(moment);
}

/** “today”, “yesterday”, “tomorrow” or “October 3” */
export function formatNearbyDay(moment: Date, now: Date): string {
    const daysAgo = Math.round((startOfDay(now) - startOfDay(moment)) / DAY_MS);
    if (daysAgo === 0) return "today";
    if (daysAgo === 1) return "yesterday";
    if (daysAgo === -1) return "tomorrow";
    return formatDayAndMonth(moment);
}

/** “today, 8:12 AM” or “October 10, 9:40 PM” */
export function formatNearbyDayAndTime(moment: Date, now: Date): string {
    return `${formatNearbyDay(moment, now)}, ${formatTimeOfDay(moment)}`;
}

/** “2023–2025”, “2023 – present”, or an empty text when the beginning is not known. Months come as `2023-04`. */
export function formatYearRange(startedMonth: string | null, endedMonth: string | null): string {
    if (startedMonth === null) return "";
    const startedYear = startedMonth.slice(0, 4);
    if (endedMonth === null) return `${startedYear} – present`;
    const endedYear = endedMonth.slice(0, 4);
    return startedYear === endedYear ? startedYear : `${startedYear}–${endedYear}`;
}

function startOfDay(moment: Date): number {
    return new Date(moment.getFullYear(), moment.getMonth(), moment.getDate()).getTime();
}
