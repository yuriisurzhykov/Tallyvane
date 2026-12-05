import { Field } from "frontend-shared/ui/field";
import { Input } from "frontend-shared/ui/input";
import type { ResumeContactField } from "@/entities/resume-contact";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ContactFieldErrorKey } from "../model/selectContactFieldErrorKey";

/** How the browser fills and checks each field, and the hint inside it. */
const FIELD_LOOK = {
    name: { type: "text", autoComplete: "name", placeholderKey: null },
    email: { type: "text", autoComplete: "email", placeholderKey: null },
    phone: { type: "tel", autoComplete: "tel", placeholderKey: null },
    city: { type: "text", autoComplete: "off", placeholderKey: "cityPlaceholder" },
    address: { type: "text", autoComplete: "street-address", placeholderKey: "addressPlaceholder" },
    github: { type: "text", autoComplete: "off", placeholderKey: "linkPlaceholder" },
    linkedin: { type: "text", autoComplete: "off", placeholderKey: "linkPlaceholder" },
} as const satisfies Record<ResumeContactField, object>;

export interface ResumeContactInputProps {
    readonly field: ResumeContactField;
    readonly value: string;
    readonly errorKey: ContactFieldErrorKey | null;
    readonly onChange: (value: string) => void;
}

/** One contact with its label on the left. */
export function ResumeContactInput({ field, value, errorKey, onChange }: ResumeContactInputProps) {
    const strings = useConsoleStringLookup();
    const { type, autoComplete, placeholderKey } = FIELD_LOOK[field];
    const label = strings(`resumeContacts.${field}`);
    const error = errorKey === null ? undefined : strings(`resumeContacts.${errorKey}`);
    const placeholder = placeholderKey === null ? undefined : strings(`resumeContacts.${placeholderKey}`);
    return (
        <Field label={label} orientation="inline" {...(error === undefined ? {} : { error })}>
            <Input
                name={field}
                type={type}
                size="lg"
                value={value}
                autoComplete={autoComplete}
                {...(placeholder === undefined ? {} : { placeholder })}
                onChange={(event) => { onChange(event.target.value); }}
            />
        </Field>
    );
}
