"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { useConversationTranscript, type ConversationMessage } from "@/entities/conversation";
import { ExperienceWordsApi, type ExperienceFollowUpQuestion } from "@/entities/work-experience";
import { selectAnswerFailureKey, type ConversationAnswer } from "@/features/answer-by-text-or-voice";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { selectQuestionStillOwed } from "./selectQuestionStillOwed";

export interface ExperienceTellingConversation {
    readonly messages: readonly ConversationMessage[];
    readonly isPending: boolean;
    readonly tell: (answer: ConversationAnswer) => void;
}

/** The words the person tells about their work, the server's answer to each, and the question the server still waits for. */
export function useExperienceTelling(openingQuestion: string): ExperienceTellingConversation {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const transcript = useConversationTranscript(openingQuestion);
    const telling = useServerRequest();
    const [owedQuestion, setOwedQuestion] = useState<ExperienceFollowUpQuestion | null>(null);

    const tell = ({ words, channel }: ConversationAnswer) => {
        transcript.addPersonMessage(words);
        void telling.send(async () => {
            try {
                const nextQuestion = await new ExperienceWordsApi(api).tell(words, channel, owedQuestion);
                setOwedQuestion(nextQuestion);
                transcript.addAssistantMessage(nextQuestion?.text ?? strings("experienceConversations.wordsKept"));
            } catch (failure) {
                setOwedQuestion(selectQuestionStillOwed(owedQuestion, failure));
                transcript.addAssistantMessage(strings(`conversation.${selectAnswerFailureKey(failure)}`));
            }
        });
    };

    return { messages: transcript.messages, isPending: telling.isPending, tell };
}
