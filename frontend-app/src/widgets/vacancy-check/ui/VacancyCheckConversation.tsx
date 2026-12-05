"use client";

import { ConversationColumn, ConversationMessages, type ConversationMessage } from "@/entities/conversation";
import type { Vacancy } from "@/entities/vacancy";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { VacancyCheckOutcome } from "../model/compareNewVacancy";
import { useVacancyCheck } from "../model/useVacancyCheck";
import { ComparedVacancyCard } from "./ComparedVacancyCard";
import { VacancyCheckWayOn } from "./VacancyCheckWayOn";

export interface VacancyCheckConversationProps {
    readonly vacancy: Vacancy;
}

/** The vacancy the person brought, and what came of comparing it. */
export function VacancyCheckConversation({ vacancy }: VacancyCheckConversationProps) {
    const strings = useConsoleStringLookup();
    const { outcome, checkAgain } = useVacancyCheck(vacancy);

    const outcomeMessage = (shown: VacancyCheckOutcome): ConversationMessage =>
        shown.kind === "compared"
            ? { id: 2, author: "assistant", card: <ComparedVacancyCard vacancyId={vacancy.id} summary={shown.summary} /> }
            : { id: 2, author: "assistant", text: strings(`vacancyCheck.${shown.kind}`) };

    const messages: readonly ConversationMessage[] = [
        { id: 0, author: "person", text: vacancy.link ?? vacancy.text },
        { id: 1, author: "assistant", text: strings("vacancyCheck.accepted") },
        ...(outcome === null ? [] : [outcomeMessage(outcome)]),
    ];

    return (
        <ConversationColumn
            title={strings("vacancyCheck.title")}
            messages={
                <ConversationMessages
                    messages={messages}
                    isAssistantTyping={outcome === null}
                    quickReply={outcome === null ? null : <VacancyCheckWayOn outcomeKind={outcome.kind} onCheckAgain={checkAgain} />}
                />
            }
        />
    );
}
