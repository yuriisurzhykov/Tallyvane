import { Field } from "frontend-shared/ui/field";
import { Input } from "frontend-shared/ui/input";
import type { ResumeContactField } from "@/entities/resume-contact";
import { useConsoleStrings } from "@/shared/i18n";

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
    readonly errorKey: "wrongEmail" | "tooLong" | null;
    readonly onChange: (value: string) => void;
}

/** One contact with its label on the left. */
export function ResumeContactInput({ field, value, errorKey, onChange }: ResumeContactInputProps) {
    const t = useConsoleStrings("resumeContacts");
    const { type, autoComplete, placeholderKey } = FIELD_LOOK[field];
    return (
        <Field label={t(field)} orientation="inline" {...(errorKey === null ? {} : { error: t(errorKey) })}>
            <Input
                name={field}
                type={type}
                size="lg"
                value={value}
                autoComplete={autoComplete}
                {...(placeholderKey === null ? {} : { placeholder: t(placeholderKey) })}
                onChange={(event) => { onChange(event.target.value); }}
            />
        </Field>
    );
}
