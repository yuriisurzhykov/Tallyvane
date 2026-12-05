"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { VacanciesApi } from "@/entities/vacancy";
import { useServerResource } from "@/shared/api/client";
import { ServerResourceView } from "@/shared/ui";
import { VacancyCheckConversation } from "./VacancyCheckConversation";

/** Reads the vacancy the address names and checks it. */
export function NewVacancyCheck({ vacancyId }: { readonly vacancyId: string }) {
    const api = useApi();
    const vacancy = useServerResource(useCallback(() => new VacanciesApi(api).read(vacancyId), [api, vacancyId]));
    return (
        <ServerResourceView resource={vacancy}>
            {(savedVacancy) => <VacancyCheckConversation vacancy={savedVacancy} />}
        </ServerResourceView>
    );
}
