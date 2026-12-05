"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { useApi } from "frontend-shared/api";
import type { Vacancy } from "@/entities/vacancy";
import { compareNewVacancy, type VacancyCheckOutcome } from "./compareNewVacancy";

export interface VacancyCheck {
    /** `null` while the server is at work. */
    readonly outcome: VacancyCheckOutcome | null;
    readonly checkAgain: () => void;
}

/**
 * Checks the vacancy once when the screen opens, and again only when asked. A ref remembers that the first check
 * has started, because React may run the effect twice. Another ref stops two checks from running at once.
 */
export function useVacancyCheck(vacancy: Vacancy): VacancyCheck {
    const api = useApi();
    const [outcome, setOutcome] = useState<VacancyCheckOutcome | null>(null);
    const hasStarted = useRef(false);
    const isChecking = useRef(false);

    const check = useCallback(() => {
        if (isChecking.current) return;
        isChecking.current = true;
        void compareNewVacancy(api, vacancy).then((result) => {
            isChecking.current = false;
            setOutcome(result);
        });
    }, [api, vacancy]);

    useEffect(() => {
        if (hasStarted.current) return;
        hasStarted.current = true;
        check();
    }, [check]);

    const checkAgain = () => {
        setOutcome(null);
        check();
    };

    return { outcome, checkAgain };
}
