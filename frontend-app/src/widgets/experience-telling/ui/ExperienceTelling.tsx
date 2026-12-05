"use client";

import { ConversationColumn, ConversationMessages } from "@/entities/conversation";
import { ConversationAnswerComposer, type AnswerInputMode } from "@/features/answer-by-text-or-voice";
import { useConsoleStringLookup } from "@/shared/i18n";
import { useExperienceTelling } from "../model/useExperienceTelling";

export interface ExperienceTellingProps {
    /** The question the conversation opens with, already in the language of the console. */
    readonly openingQuestion: string;
    readonly initialMode: AnswerInputMode;
}

/** A conversation in which the person tells about their work, for as long as they like. */
export function ExperienceTelling({ openingQuestion, initialMode }: ExperienceTellingProps) {
    const strings = useConsoleStringLookup();
    const conversation = useExperienceTelling(openingQuestion);
    return (
        <ConversationColumn
            title={strings("experienceConversations.tellingTitle")}
            messages={<ConversationMessages messages={conversation.messages} isAssistantTyping={conversation.isPending} />}
            composer={
                <ConversationAnswerComposer initialMode={initialMode} isBusy={conversation.isPending} onAnswer={conversation.tell} />
            }
        />
    );
}
