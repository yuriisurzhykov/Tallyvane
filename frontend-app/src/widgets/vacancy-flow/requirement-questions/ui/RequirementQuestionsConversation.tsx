"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Button } from "frontend-shared/ui/button";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { ConversationColumn, ConversationMessages } from "@/entities/conversation";
import { ConversationAnswerComposer } from "@/features/answer-by-text-or-voice";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { AskedRequirement } from "../model/AskedRequirement";
import { useRequirementQuestions } from "../model/useRequirementQuestions";

/** Long enough to read the last message. */
const LEAVE_AFTER_MS = 1500;

export interface RequirementQuestionsConversationProps {
    readonly vacancyId: string;
    readonly firstQuestion: AskedRequirement;
}

/** The questions about the vacancy. After the last answer it goes back to the comparison by itself. */
export function RequirementQuestionsConversation({ vacancyId, firstQuestion }: RequirementQuestionsConversationProps) {
    const strings = useConsoleStringLookup();
    const router = useRouter();
    const conversation = useRequirementQuestions(vacancyId, firstQuestion);
    const { messages, asked, hasFollowUp, isPending, answer, declineExperience } = conversation;
    const isFinished = asked === null;

    useEffect(() => {
        if (!isFinished) return;
        const leaving = setTimeout(() => {
            router.push(consolePaths.vacancyComparison(vacancyId));
        }, LEAVE_AFTER_MS);
        return () => {
            clearTimeout(leaving);
        };
    }, [isFinished, router, vacancyId]);

    const progress = asked?.progress ?? null;
    const canDecline = !isFinished && !isPending && !hasFollowUp;
    return (
        <Stack gap="stack">
            {progress === null ? null : (
                <Text variant="small" color="secondary" className="self-center">
                    {strings("requirementQuestions.progress", { number: progress.number, total: progress.totalCount })}
                </Text>
            )}
            <ConversationColumn
                title={strings("requirementQuestions.title")}
                messages={
                    <ConversationMessages
                        messages={messages}
                        isAssistantTyping={isPending}
                        quickReply={
                            canDecline ? (
                                <Button tone="neutral" shape="pill" onClick={() => { declineExperience(); }}>
                                    {strings("requirementQuestions.neverHad")}
                                </Button>
                            ) : null
                        }
                    />
                }
                composer={isFinished ? null : <ConversationAnswerComposer isBusy={isPending} onAnswer={answer} />}
            />
        </Stack>
    );
}
