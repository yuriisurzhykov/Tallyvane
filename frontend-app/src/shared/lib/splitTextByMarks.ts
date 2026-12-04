export interface TextMark<Meaning> {
    /** Position of the first character, counted from the start of the text. */
    readonly start: number;
    /** Position after the last character. */
    readonly end: number;
    readonly meaning: Meaning;
}

export interface TextPart<Meaning> {
    /** Unique inside one text: the position the part starts at. */
    readonly start: number;
    readonly text: string;
    /** `null` for the plain text between marks. */
    readonly meaning: Meaning | null;
}

/**
 * Cuts a text into plain and marked parts, in order, losing no character. A mark that begins before the
 * previous one ends, or lies outside the text, is skipped.
 */
export function splitTextByMarks<Meaning>(text: string, marks: readonly TextMark<Meaning>[]): TextPart<Meaning>[] {
    const parts: TextPart<Meaning>[] = [];
    let position = 0;
    for (const mark of [...marks].sort((left, right) => left.start - right.start)) {
        if (mark.start < position || mark.end <= mark.start || mark.end > text.length) continue;
        if (mark.start > position) parts.push({ start: position, text: text.slice(position, mark.start), meaning: null });
        parts.push({ start: mark.start, text: text.slice(mark.start, mark.end), meaning: mark.meaning });
        position = mark.end;
    }
    if (position < text.length) parts.push({ start: position, text: text.slice(position), meaning: null });
    return parts;
}
