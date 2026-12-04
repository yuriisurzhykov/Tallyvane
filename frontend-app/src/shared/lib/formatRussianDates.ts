const LOCALE = "ru";
const DAY_MS = 86_400_000;

/** «3 октября» */
export function formatRussianDayAndMonth(moment: Date): string {
    return new Intl.DateTimeFormat(LOCALE, { day: "numeric", month: "long" }).format(moment);
}

/** «15:00» */
export function formatRussianTimeOfDay(moment: Date): string {
    return new Intl.DateTimeFormat(LOCALE, { hour: "2-digit", minute: "2-digit" }).format(moment);
}

/** «сегодня», «вчера», «завтра» or «3 октября» */
export function formatRussianNearbyDay(moment: Date, now: Date): string {
    const daysAgo = Math.round((startOfDay(now) - startOfDay(moment)) / DAY_MS);
    if (daysAgo === 0) return "сегодня";
    if (daysAgo === 1) return "вчера";
    if (daysAgo === -1) return "завтра";
    return formatRussianDayAndMonth(moment);
}

/** «сегодня, 08:12» or «10 октября, 21:40» */
export function formatRussianNearbyDayAndTime(moment: Date, now: Date): string {
    return `${formatRussianNearbyDay(moment, now)}, ${formatRussianTimeOfDay(moment)}`;
}

/** «2023–2025», «2023 – сейчас», or empty text when the beginning is unknown. Months come as `2023-04`. */
export function formatRussianYearRange(startedMonth: string | null, endedMonth: string | null): string {
    if (startedMonth === null) return "";
    const startedYear = startedMonth.slice(0, 4);
    if (endedMonth === null) return `${startedYear} – сейчас`;
    const endedYear = endedMonth.slice(0, 4);
    return startedYear === endedYear ? startedYear : `${startedYear}–${endedYear}`;
}

function startOfDay(moment: Date): number {
    return new Date(moment.getFullYear(), moment.getMonth(), moment.getDate()).getTime();
}
