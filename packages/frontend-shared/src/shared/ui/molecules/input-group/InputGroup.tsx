import type { ReactNode } from "react";
import { Input, type InputProps, type InputSize } from "../../atoms/input";

const FRAME_SIZE: Record<InputSize, string> = {
    sm: "h-(--control-height-sm) rounded-control",
    md: "h-(--control-height-md) rounded-control",
    lg: "h-(--control-height-lg) rounded-control-large",
};

/**
 * The frame draws what a lone field draws (line, fill, corner, focus, invalid, disabled) and takes it all off the
 * input inside. The input's focus ring is removed only because the frame shows it. A button in the frame takes the corner that fits inside the frame's.
 */
const FRAME_CLASS =
    "flex w-full items-center border border-border-default bg-surface-elevated transition-hover " +
    "has-[input:focus-visible]:focus-ring has-[input[aria-invalid=true]]:border-status-danger has-[input[data-invalid]]:border-status-danger " +
    "has-[input:disabled]:opacity-60 [&_input:disabled]:opacity-100 [&_button]:rounded-chip " +
    "[&_input]:h-full [&_input]:min-w-0 [&_input]:flex-1 [&_input]:border-0 [&_input]:bg-transparent [&_input:focus-visible]:outline-none";

export interface InputFrameProps {
    /** @default "md" */
    readonly size?: InputSize;
    /** Before the control: a glyph or a short unit. */
    readonly leading?: ReactNode;
    /** After the control: a unit, a button or both. A button here brings its own accessible name. */
    readonly trailing?: ReactNode;
    /** Layout only, applied to the frame. */
    readonly className?: string;
    /** The control: one that renders a real `<input>`. */
    readonly children: ReactNode;
}

/**
 * The frame alone, for a control that is not this package's `Input`, such as a Base UI part that must stay the
 * rendered element because it carries the parsing or the field wiring.
 */
export function InputFrame({ size = "md", leading, trailing, className, children }: InputFrameProps) {
    return (
        <div className={ [FRAME_CLASS, FRAME_SIZE[size], className].filter(Boolean).join(" ") }>
            { leading ? <span className="flex shrink-0 items-center pl-stack text-text-muted">{ leading }</span> : null }
            { children }
            { trailing ? <span className="flex shrink-0 items-center gap-inline-tight pr-inline text-text-muted">{ trailing }</span> : null }
        </div>
    );
}

export type InputGroupOwnProps = Pick<InputFrameProps, "leading" | "trailing" | "className">;

/** Everything else goes to the input, so `Field`, `ref` and event handlers reach the control and not the frame. */
export type InputGroupProps = InputGroupOwnProps & Omit<InputProps, "className">;

/** One field made of a text input and what sits beside it inside the same frame. */
export function InputGroup({ leading, trailing, size = "md", className, ...inputProps }: InputGroupProps) {
    return (
        <InputFrame
            size={ size }
            leading={ leading }
            trailing={ trailing }
            { ...(className ? { className } : {}) }
        >
            <Input { ...inputProps } size={ size }/>
        </InputFrame>
    );
}
