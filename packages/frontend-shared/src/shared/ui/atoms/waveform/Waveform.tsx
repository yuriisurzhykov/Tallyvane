export interface WaveformProps {
    /** One loudness per bar, each from 0 to 1. Values outside that range are clamped. */
    readonly levels: readonly number[];
    /** What the figure stands for, read aloud by screen readers. */
    readonly label: string;
    /** Layout only, applied to the root. */
    readonly className?: string;
}

const ROOT_CLASS = "flex h-(--control-height-md) items-center gap-inline-tight overflow-hidden text-text-primary";
const BAR_CLASS = "w-inline-tight shrink-0 rounded-pill bg-current";

/** A silent level still draws a stub, so the bar stays visible while nothing is being said. */
const MIN_PERCENT = 10;

const toPercent = (level: number): number => Math.min(100, Math.max(MIN_PERCENT, level * 100));

/** Draws the loudness it is given as a row of bars during voice recording. It records nothing itself. */
export function Waveform({ levels, label, className }: WaveformProps) {
    return (
        <span role="img" aria-label={ label } className={ [ROOT_CLASS, className].filter(Boolean).join(" ") }>
            { levels.map((level, index) => (
                <span key={ index } aria-hidden="true" className={ BAR_CLASS } style={ { height: `${ String(toPercent(level)) }%` } }/>
            )) }
        </span>
    );
}
