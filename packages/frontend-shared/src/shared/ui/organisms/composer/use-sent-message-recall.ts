import { useState, type KeyboardEvent } from "react";

type FieldKeyEvent = KeyboardEvent<HTMLTextAreaElement>;

/** An arrow on its own: with a modifier, or inside an IME composition, it belongs to the browser. */
function isPlainArrow(event: FieldKeyEvent): boolean {
    if (event.key !== "ArrowUp" && event.key !== "ArrowDown") return false;
    return !(event.shiftKey || event.altKey || event.ctrlKey || event.metaKey || event.nativeEvent.isComposing);
}

function isCursorAtEnd({ value, selectionStart, selectionEnd }: HTMLTextAreaElement): boolean {
    return selectionStart === value.length && selectionEnd === value.length;
}

/**
 * The place in the history this arrow leads to, or `null` when the arrow is the cursor's. `shown` is the place of
 * the recalled message now in the field, `null` when the field holds none; a place equal to `count` is past the
 * latest.
 */
function nextPlace(event: FieldKeyEvent, shown: number | null, count: number): number | null {
    const older = event.key === "ArrowUp";
    if (event.currentTarget.value === "") return older && count > 0 ? count - 1 : null;
    if (shown === null || !isCursorAtEnd(event.currentTarget)) return null;
    return older ? Math.max(shown - 1, 0) : shown + 1;
}

/**
 * Brings sent messages back into the field, the way a shell does. ArrowUp in an empty field shows the latest.
 * While that message is unedited and the cursor is still at its end, ArrowUp goes older and ArrowDown newer, and
 * past the latest the field is empty again. Everywhere else the arrows move the cursor as usual.
 *
 * `sentMessages` is oldest first. Returns the key handler for the text area.
 */
export function useSentMessageRecall(
    sentMessages: readonly string[],
    value: string,
    onChange: (value: string) => void,
) {
    const [position, setPosition] = useState<number | null>(null);

    return (event: FieldKeyEvent) => {
        if (!isPlainArrow(event)) return;
        const shown = position !== null && sentMessages[position] === value ? position : null;
        const next = nextPlace(event, shown, sentMessages.length);
        if (next === null) return;

        event.preventDefault();
        setPosition(next);
        onChange(sentMessages[next] ?? "");
    };
}
