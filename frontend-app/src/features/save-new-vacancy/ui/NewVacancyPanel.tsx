"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useApi } from "frontend-shared/api";
import { Field } from "frontend-shared/ui/field";
import { Form } from "frontend-shared/ui/form";
import { Heading } from "frontend-shared/ui/heading";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { Panel } from "frontend-shared/ui/panel";
import { Spinner } from "frontend-shared/ui/spinner";
import { VacanciesApi } from "@/entities/vacancy";
import { useServerRequest } from "@/shared/api/client";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";
import { selectSaveVacancyFailureKey } from "../model/selectSaveVacancyFailureKey";

/** Takes a vacancy by its link or its text, keeps it and goes on to checking it. */
export function NewVacancyPanel() {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const router = useRouter();
    const saving = useServerRequest();
    const [linkOrText, setLinkOrText] = useState("");
    const fieldLabel = strings("newVacancy.linkOrText");
    const failureKey = selectSaveVacancyFailureKey(saving.failure);
    const error = failureKey === null ? {} : { error: strings(failureKey) };

    const saveVacancy = () =>
        saving.send(async () => {
            const enteredVacancy = linkOrText.trim();
            if (enteredVacancy === "") return;
            router.push(consolePaths.vacancyCheck(await new VacanciesApi(api).save(enteredVacancy)));
        });

    return (
        <Panel
            variant="elevated"
            padding="lg"
            divided={false}
            header={<Heading level={2} variant="bodyStrong" className="text-center">{strings("newVacancy.title")}</Heading>}
        >
            <Form className="relative" onFormSubmit={() => void saveVacancy()}>
                <Field label={fieldLabel} hideLabel {...error}>
                    <textarea
                        className="w-full field-sizing-content resize-none rounded-control-large border border-border-default bg-transparent py-stack ps-group-gap pe-[calc(var(--control-height-md)+2*var(--spacing-inline))] text-body text-text-primary placeholder:text-text-muted focus-visible:focus-ring aria-invalid:border-status-danger"
                        rows={1}
                        value={linkOrText}
                        placeholder={fieldLabel}
                        onChange={(event) => { setLinkOrText(event.target.value); }}
                    />
                </Field>
                <IconButton
                    type="submit"
                    tone="primary"
                    label={strings("newVacancy.next")}
                    className="absolute end-inline top-inline"
                    disabled={saving.isPending}
                    aria-busy={saving.isPending}
                >
                    {saving.isPending ? <Spinner /> : <Icon name="arrowRight" />}
                </IconButton>
            </Form>
        </Panel>
    );
}
