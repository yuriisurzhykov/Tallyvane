"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { useConversationTranscript, type ConversationMessage } from "@/entities/conversation";
import { RequirementAnswersApi, type VacancyComparison } from "@/entities/vacancy-comparison";
import { ExperienceWordsApi, selectQuestionStillOwed, type ExperienceFollowUpQuestion } from "@/entities/work-experience";
import { selectAnswerFailureKey, type ConversationAnswer } from "@/features/answer-by-text-or-voice";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { readRefreshedComparison } from "../api/readRefreshedComparison";
import type { AskedRequirement } from "./AskedRequirement";
import { describeAnsweredStep } from "./describeAnsweredStep";
import { selectAnsweredStep } from "./selectAnsweredStep";
import { toCompanyQuestion } from "./toCompanyQuestion";

export interface RequirementQuestions {
    readonly messages: readonly ConversationMessage[];
    /** `null` once there is nothing more to ask. */
    readonly asked: AskedRequirement | null;
    /** A follow-up question of the server waits for the words; "never had" is not offered meanwhile. */
    readonly hasFollowUp: boolean;
    readonly isPending: boolean;
    readonly answer: (answer: ConversationAnswer) => void;
    readonly declineExperience: () => void;
}

/** A follow-up question of the server, with the comparison that came with the answer it follows. */
interface WaitingForFollowUp {
    readonly question: ExperienceFollowUpQuestion;
    readonly comparison: VacancyComparison;
}

/** Asks about requirements one after another, or about the one the person chose. */
export function useRequirementQuestions(vacancyId: string, firstQuestion: AskedRequirement): RequirementQuestions {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const sending = useServerRequest();
    const [asked, setAsked] = useState<AskedRequirement | null>(firstQuestion);
    const [waiting, setWaiting] = useState<WaitingForFollowUp | null>(null);
    const transcript = useConversationTranscript(strings("requirementQuestions.question", { phrase: firstQuestion.phrase }));

    const showFailure = (failure: unknown) => {
        transcript.addAssistantMessage(strings(`conversation.${selectAnswerFailureKey(failure)}`));
    };
    const goOn = (current: AskedRequirement, comparison: VacancyComparison) => {
        const step = selectAnsweredStep(comparison, current);
        setAsked(step.next);
        setWaiting(null);
        transcript.addAssistantMessage(describeAnsweredStep(step, strings));
    };
    const showFollowUp = (owed: WaitingForFollowUp) => {
        setWaiting(owed);
        transcript.addAssistantMessage(owed.question.text);
    };
    const sendPersonText = (personText: string, act: (current: AskedRequirement) => Promise<void>) => {
        if (asked === null) return;
        const current = asked;
        transcript.addPersonMessage(personText);
        void sending.send(() => act(current));
    };

    const answerRequirement = ({ words, channel }: ConversationAnswer) => {
        sendPersonText(words, async (current) => {
            try {
                const reply = await new RequirementAnswersApi(api, vacancyId).answer(current.requirementId, words, channel);
                if (reply.followUp === null) goOn(current, reply.comparison);
                else showFollowUp({ question: toCompanyQuestion(reply.followUp), comparison: reply.comparison });
            } catch (failure) {
                showFailure(failure);
            }
        });
    };

    const tellFollowUp = ({ words, channel }: ConversationAnswer, owed: WaitingForFollowUp) => {
        sendPersonText(words, async (current) => {
            try {
                const nextQuestion = await new ExperienceWordsApi(api).tell(words, channel, owed.question);
                if (nextQuestion !== null) {
                    showFollowUp({ question: nextQuestion, comparison: owed.comparison });
                    return;
                }
                goOn(current, await readRefreshedComparison(api, vacancyId, owed.comparison));
            } catch (failure) {
                showFailure(failure);
                if (selectQuestionStillOwed(owed.question, failure) === null) goOn(current, owed.comparison);
            }
        });
    };

    const declineExperience = () => {
        sendPersonText(strings("requirementQuestions.neverHad"), async (current) => {
            try {
                goOn(current, await new RequirementAnswersApi(api, vacancyId).decline(current.requirementId));
            } catch (failure) {
                showFailure(failure);
            }
        });
    };

    return {
        messages: transcript.messages,
        asked,
        hasFollowUp: waiting !== null,
        isPending: sending.isPending,
        answer: (answer) => {
            if (waiting === null) answerRequirement(answer);
            else tellFollowUp(answer, waiting);
        },
        declineExperience,
    };
}
