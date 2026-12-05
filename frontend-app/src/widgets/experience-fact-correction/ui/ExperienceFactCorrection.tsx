"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { findExperienceFact, WorkExperienceApi } from "@/entities/work-experience";
import { useServerResource } from "@/shared/api/client";
import { ServerResourceView } from "@/shared/ui";
import { ExperienceFactCorrectionConversation } from "./ExperienceFactCorrectionConversation";

/** Finds the fact the address names and opens the conversation about it. */
export function ExperienceFactCorrection({ factId }: { readonly factId: string }) {
    const api = useApi();
    const readFact = useCallback(async () => {
        const fact = findExperienceFact(await new WorkExperienceApi(api).read(), factId);
        if (fact === null) throw new Error(`There is no fact ${factId}.`);
        return fact;
    }, [api, factId]);
    const fact = useServerResource(readFact);
    return (
        <ServerResourceView resource={fact}>
            {(foundFact) => <ExperienceFactCorrectionConversation fact={foundFact} />}
        </ServerResourceView>
    );
}
