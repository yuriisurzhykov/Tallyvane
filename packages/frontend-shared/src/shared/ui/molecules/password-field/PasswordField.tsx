import { useState } from "react";
import { Icon } from "../../atoms/icon";
import type { InputProps, InputSize } from "../../atoms/input";
import { IconButton, type IconButtonSize } from "../../atoms/icon-button";
import { InputGroup } from "../input-group";

export interface PasswordFieldOwnProps {
    /** Accessible name for the toggle while the password is hidden — announces the action the click performs, not the current state. */
    readonly showPasswordLabel: string;
    /** Accessible name for the toggle while the password is shown. */
    readonly hidePasswordLabel: string;
}

/** `type` is owned by this component's own visibility state — a caller cannot override what `Input` beneath it renders as. */
export type PasswordFieldProps = PasswordFieldOwnProps & Omit<InputProps, "type">;

/** The toggle sits inside the frame, so it is always a step smaller than the field. */
const TOGGLE_SIZE: Record<InputSize, IconButtonSize> = { sm: "xs", md: "sm", lg: "md" };

/**
 * A password field with a visibility toggle: `InputGroup` with an `IconButton` after the text.
 *
 * `visible` is internal, uncontrolled state — nothing above this component (`Field`, `Form`) has any reason to know
 * or drive whether the password is masked, since it is a local rendering detail orthogonal to the field's value.
 */
export function PasswordField({ showPasswordLabel, hidePasswordLabel, size = "md", className, ...rest }: PasswordFieldProps) {
    const [visible, setVisible] = useState(false);

    return (
        <InputGroup
            {...rest}
            {...(className ? { className } : {})}
            size={size}
            type={visible ? "text" : "password"}
            trailing={
                <IconButton
                    tone="ghost"
                    size={TOGGLE_SIZE[size]}
                    label={visible ? hidePasswordLabel : showPasswordLabel}
                    aria-pressed={visible}
                    onClick={() => { setVisible((current) => !current); }}
                >
                    {visible ? <Icon name="eyeOff" /> : <Icon name="eye" />}
                </IconButton>
            }
        />
    );
}
