/** The value of a date and time field, `2026-12-03T15:00`, in the time zone of this device. */
export function formatLocalDateTime(moment: Date): string {
    const twoDigits = (part: number) => String(part).padStart(2, "0");
    const day = [moment.getFullYear(), twoDigits(moment.getMonth() + 1), twoDigits(moment.getDate())].join("-");
    return `${day}T${twoDigits(moment.getHours())}:${twoDigits(moment.getMinutes())}`;
}
