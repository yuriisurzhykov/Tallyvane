"use client";

import { useState } from "react";
import { Field } from "frontend-shared/ui/field";
import { Form } from "frontend-shared/ui/form";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { InputGroup } from "frontend-shared/ui/input-group";

/** The server refuses a longer value. */
const MAX_VALUE_LENGTH = 100;

export interface AddPreferredValueFormProps {
    /** Names both the field and its button. */
    readonly label: string;
    readonly onAdd: (typedValue: string) => void;
}

/** A field that adds one value on Enter or on its plus button, and empties itself for the next one. */
export function AddPreferredValueForm({ label, onAdd }: AddPreferredValueFormProps) {
    const [typedValue, setTypedValue] = useState("");

    const addTypedValue = () => {
        onAdd(typedValue);
        setTypedValue("");
    };

    return (
        <Form onFormSubmit={addTypedValue}>
            <Field label={label} hideLabel>
                <InputGroup
                    size="lg"
                    value={typedValue}
                    placeholder={label}
                    maxLength={MAX_VALUE_LENGTH}
                    autoComplete="off"
                    onChange={(event) => { setTypedValue(event.target.value); }}
                    trailing={
                        <IconButton type="submit" tone="soft" size="sm" label={label}>
                            <Icon name="plus" />
                        </IconButton>
                    }
                />
            </Field>
        </Form>
    );
}
