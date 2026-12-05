"use client";

import { Dock } from "frontend-shared/ui/dock";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ExperienceQuestionKey } from "../model/experienceQuestionKeys";
import { ExperienceTellingLinks } from "./ExperienceTellingLinks";

export interface ExperienceTellingDockProps {
    readonly questionKey: ExperienceQuestionKey;
    /** Shows the question itself over the buttons. @default false */
    readonly showsQuestion?: boolean;
}

/** The floating bar that starts telling about work. Its page keeps room for it: `leavesRoomForDock` of the frame. */
export function ExperienceTellingDock({ questionKey, showsQuestion = false }: ExperienceTellingDockProps) {
    const strings = useConsoleStringLookup();
    return (
        <Dock
            label={strings("experienceTelling.dockLabel")}
            columns={2}
            {...(showsQuestion ? { title: strings(`experienceQuestions.${questionKey}`) } : {})}
        >
            <ExperienceTellingLinks questionKey={questionKey} />
        </Dock>
    );
}
