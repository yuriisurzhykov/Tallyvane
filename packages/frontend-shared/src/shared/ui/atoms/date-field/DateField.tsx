import { Input, type InputProps } from "../input";

export type DateFieldProps = Omit<InputProps, "type">;

/** `date-input` draws the browser's segments and picker button, see `theme/adapters/tailwind.css`. */
function nativeDateInput(type: "date" | "datetime-local", { className, ...props }: DateFieldProps) {
    return <Input {...props} type={type} className={["date-input", className].filter(Boolean).join(" ")} />;
}

/** One calendar day, entered in the browser's own date input. The value is `yyyy-mm-dd`, or empty. */
export function DateField(props: DateFieldProps) {
    return nativeDateInput("date", props);
}

/**
 * A day and a time of day. The value is `yyyy-mm-ddThh:mm` as the person's clock reads it, with no time zone:
 * the caller decides which zone it belongs to.
 */
export function DateTimeField(props: DateFieldProps) {
    return nativeDateInput("datetime-local", props);
}
