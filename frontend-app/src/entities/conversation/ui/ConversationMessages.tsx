"use client";

import type { ReactNode } from "react";
import { MessageBubble } from "frontend-shared/ui/message-bubble";
import { MessageLog } from "frontend-shared/ui/message-log";
import { TypingDots } from "frontend-shared/ui/typing-dots";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ConversationMessage } from "../model/ConversationMessage";

export interface ConversationMessagesProps {
    readonly messages: readonly ConversationMessage[];
    readonly isAssistantTyping: boolean;
    /** A ready answer the person can press instead of writing. */
    readonly quickReply?: ReactNode;
}

/** The height of the window less the header and the answer bar, which together take about four large controls. */
const LOG_HEIGHT_CLASS = "h-[calc(100dvh-var(--control-height-lg)*4)]";

/** The messages of a conversation, oldest first, resting on the bottom edge. */
export function ConversationMessages({ messages, isAssistantTyping, quickReply = null }: ConversationMessagesProps) {
    const strings = useConsoleStringLookup();
    return (
        <MessageLog
            label={strings("conversation.messagesLabel")}
            className={LOG_HEIGHT_CLASS}
            typing={isAssistantTyping ? <TypingDots label={strings("conversation.assistantIsTyping")} /> : null}
            quickReply={quickReply}
        >
            {messages.map((message) => (
                <MessageBubble
                    key={message.id}
                    side={message.author === "person" ? "me" : "bot"}
                    author={message.author === "person" ? strings("conversation.personAuthor") : strings("conversation.assistantAuthor")}
                    {...("card" in message ? { card: message.card } : {})}
                >
                    {"card" in message ? null : message.text}
                </MessageBubble>
            ))}
        </MessageLog>
    );
}
