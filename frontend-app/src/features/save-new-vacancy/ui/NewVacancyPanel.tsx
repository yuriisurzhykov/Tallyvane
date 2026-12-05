"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useApi } from "frontend-shared/api";
import { Button } from "frontend-shared/ui/button";
import { Field } from "frontend-shared/ui/field";
import { Form } from "frontend-shared/ui/form";
import { Icon } from "frontend-shared/ui/icon";
import { Panel } from "frontend-shared/ui/panel";
import { TextArea } from "frontend-shared/ui/text-area";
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
    const failureKey = selectSaveVacancyFailureKey(saving.failure);
    const error = failureKey === null ? {} : { error: strings(failureKey) };

    const saveVacancy = () =>
        saving.send(async () => {
            const enteredVacancy = linkOrText.trim();
            if (enteredVacancy === "") return;
            router.push(consolePaths.vacancyCheck(await new VacanciesApi(api).save(enteredVacancy)));
        });

    return (
        <Panel variant="elevated" padding="lg" divided={false} title={strings("newVacancy.title")}>
            <Form onFormSubmit={() => void saveVacancy()}>
                <Field label={strings("newVacancy.linkOrText")} hideLabel {...error}>
                    <TextArea
                        rows={2}
                        value={linkOrText}
                        placeholder={strings("newVacancy.linkOrText")}
                        onChange={(event) => { setLinkOrText(event.target.value); }}
                    />
                </Field>
                <Button
                    type="submit"
                    tone="primary"
                    size="lg"
                    block
                    loading={saving.isPending}
                    trailingIcon={<Icon name="chevronRight" />}
                >
                    {strings("newVacancy.next")}
                </Button>
            </Form>
        </Panel>
    );
}
