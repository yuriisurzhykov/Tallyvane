import { VisuallyHidden } from "../visually-hidden";

export interface TypingDotsProps {
    /** What is happening, read aloud by screen readers, for example "Assistant is writing". */
    readonly label: string;
    /** Layout only, applied to the root. */
    readonly className?: string;
}

const ROOT_CLASS = "inline-flex items-center gap-inline-tight text-text-secondary";
const DOT_CLASS = "h-inline w-inline shrink-0 rounded-pill bg-current animate-blink";

/** Start offsets that make the dots blink in a wave rather than in unison. */
const DOT_DELAYS_MS = [0, 150, 300] as const;

/** Three dots that blink in turn while the assistant is writing. The label is for screen readers only. */
export function TypingDots({ label, className }: TypingDotsProps) {
    return (
        <span role="status" className={ [ROOT_CLASS, className].filter(Boolean).join(" ") }>
            <VisuallyHidden>{ label }</VisuallyHidden>
            { DOT_DELAYS_MS.map((delay) => (
                <span key={ delay } aria-hidden="true" className={ DOT_CLASS } style={ { animationDelay: `${ String(delay) }ms` } }/>
            )) }
        </span>
    );
}
