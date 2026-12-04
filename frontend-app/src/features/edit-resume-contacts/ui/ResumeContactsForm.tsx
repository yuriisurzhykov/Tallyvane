"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { Button } from "frontend-shared/ui/button";
import { Form } from "frontend-shared/ui/form";
import { Panel } from "frontend-shared/ui/panel";
import { Stack } from "frontend-shared/ui/stack";
import { RESUME_CONTACT_FIELDS, ResumeContactsApi, type ResumeContacts } from "@/entities/resume-contact";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStrings } from "@/shared/i18n";
import { RequestFailureNotice } from "@/shared/ui";
import { selectContactFieldErrorKey } from "../model/selectContactFieldErrorKey";
import { ResumeContactInput } from "./ResumeContactInput";

export interface ResumeContactsFormProps {
    readonly savedContacts: ResumeContacts;
    readonly onSaved: () => void;
}

/** The person's contact details, saved together by one button. */
export function ResumeContactsForm({ savedContacts, onSaved }: ResumeContactsFormProps) {
    const t = useConsoleStrings("resumeContacts");
    const common = useConsoleStrings("common");
    const api = useApi();
    const [contacts, setContacts] = useState(savedContacts);
    const saving = useServerRequest();
    const hasFieldError = RESUME_CONTACT_FIELDS.some((field) => selectContactFieldErrorKey(saving.failure, field) !== null);

    const saveContacts = () =>
        saving.send(async () => {
            await new ResumeContactsApi(api).save(contacts);
            onSaved();
        });

    return (
        <Panel variant="elevated" padding="lg">
            <Form onFormSubmit={() => void saveContacts()}>
                <Stack gap="inline">
                    {RESUME_CONTACT_FIELDS.map((field) => (
                        <ResumeContactInput
                            key={field}
                            field={field}
                            value={contacts[field]}
                            errorKey={selectContactFieldErrorKey(saving.failure, field)}
                            onChange={(value) => { setContacts({ ...contacts, [field]: value }); }}
                        />
                    ))}
                </Stack>
                {hasFieldError ? null : <RequestFailureNotice request={saving} message={common("saveFailed")} />}
                <Button type="submit" tone="primary" size="lg" block loading={saving.isPending}>{t("save")}</Button>
            </Form>
        </Panel>
    );
}
