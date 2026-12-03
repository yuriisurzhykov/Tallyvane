import type { ReactNode } from "react";
import { Input, type InputProps, type InputSize } from "../../atoms/input";

const FRAME_SIZE: Record<InputSize, string> = {
    sm: "h-(--control-height-sm) rounded-control",
    md: "h-(--control-height-md) rounded-control",
    lg: "h-(--control-height-lg) rounded-control-large",
};

/**
 * The frame draws what a lone field draws (line, fill, corner, focus, invalid, disabled) and takes it all off the
 * input inside. The input's focus ring is removed only because the frame shows it.
 */
const FRAME_CLASS =
    "flex w-full items-center border border-border-default bg-surface-elevated transition-hover " +
    "has-[input:focus-visible]:focus-ring has-[input[aria-invalid=true]]:border-status-danger has-[input:disabled]:opacity-60 " +
    "[&_input]:h-full [&_input]:min-w-0 [&_input]:flex-1 [&_input]:border-0 [&_input]:bg-transparent [&_input:focus-visible]:outline-none";

export interface InputGroupOwnProps {
    /** Before the text: a glyph or a short unit. */
    readonly leading?: ReactNode;
    /** After the text: a unit, a button or both. A button here brings its own accessible name. */
    readonly trailing?: ReactNode;
    /** Layout only, applied to the frame. */
    readonly className?: string;
}

/** Everything else goes to the input, so `Field`, `ref` and event handlers reach the control and not the frame. */
export type InputGroupProps = InputGroupOwnProps & Omit<InputProps, "className">;

/** One field made of a text input and what sits beside it inside the same frame. */
export function InputGroup({ leading, trailing, size = "md", className, ...inputProps }: InputGroupProps) {
    return (
        <div className={ [FRAME_CLASS, FRAME_SIZE[size], className].filter(Boolean).join(" ") }>
            { leading ? <span className="flex shrink-0 items-center pl-stack text-text-muted">{ leading }</span> : null }
            <Input { ...inputProps } size={ size }/>
            { trailing ? <span className="flex shrink-0 items-center gap-inline-tight pr-inline text-text-muted">{ trailing }</span> : null }
        </div>
    );
}
