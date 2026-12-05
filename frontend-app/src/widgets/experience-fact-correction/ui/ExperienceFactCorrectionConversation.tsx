"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { ConversationColumn, ConversationMessages, useConversationTranscript } from "@/entities/conversation";
import { ExperienceWordsApi, type ExperienceFact } from "@/entities/work-experience";
import { ConversationAnswerComposer } from "@/features/answer-by-text-or-voice";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { selectCorrectionFailureKey } from "../model/selectCorrectionFailureKey";

export interface ExperienceFactCorrectionConversationProps {
    readonly fact: ExperienceFact;
}

/** Asks what is wrong with one fact and corrects it by the answer. */
export function ExperienceFactCorrectionConversation({ fact }: ExperienceFactCorrectionConversationProps) {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const transcript = useConversationTranscript(strings("experienceConversations.whatToCorrect", { words: fact.quote }));
    const correcting = useServerRequest();
    const [isCorrected, setIsCorrected] = useState(false);

    const correct = (words: string) => {
        transcript.addPersonMessage(words);
        void correcting.send(async () => {
            try {
                await new ExperienceWordsApi(api).correctFact(fact.id, words);
                transcript.addAssistantMessage(strings("experienceConversations.corrected"));
                setIsCorrected(true);
            } catch (failure) {
                transcript.addAssistantMessage(strings(selectCorrectionFailureKey(failure)));
            }
        });
    };

    return (
        <ConversationColumn
            title={strings("experienceConversations.correctionTitle")}
            messages={<ConversationMessages messages={transcript.messages} isAssistantTyping={correcting.isPending} />}
            composer={
                isCorrected ? null : (
                    <ConversationAnswerComposer isBusy={correcting.isPending} onAnswer={({ words }) => { correct(words); }} />
                )
            }
        />
    );
}
