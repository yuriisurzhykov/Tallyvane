"use client";

import { useCallback, useRef } from "react";
import { useApi } from "frontend-shared/api";
import { useServerResource, type ServerResource } from "@/shared/api/client";
import { readComparedVacancy, type ComparedVacancy } from "../api/readComparedVacancy";

/**
 * Reads the comparison screen of a vacancy. React may start the read twice, and a read may refresh the comparison
 * at the model's cost, so a second read for the same vacancy waits for the running one.
 */
export function useComparedVacancy(vacancyId: string): ServerResource<ComparedVacancy | null> {
    const api = useApi();
    const readsInFlight = useRef(new Map<string, Promise<ComparedVacancy | null>>());

    const read = useCallback(() => {
        const inFlight = readsInFlight.current;
        const running = inFlight.get(vacancyId);
        if (running !== undefined) return running;
        const reading = readComparedVacancy(api, vacancyId);
        const forget = () => {
            if (inFlight.get(vacancyId) === reading) inFlight.delete(vacancyId);
        };
        inFlight.set(vacancyId, reading);
        void reading.then(forget, forget);
        return reading;
    }, [api, vacancyId]);

    return useServerResource(read);
}
