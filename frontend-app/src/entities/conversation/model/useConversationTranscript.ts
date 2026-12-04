"use client";

import { useCallback, useState, type ReactNode } from "react";
import type { ConversationMessage } from "./ConversationMessage";

export interface ConversationTranscript {
    readonly messages: readonly ConversationMessage[];
    readonly addAssistantMessage: (text: string) => void;
    readonly addAssistantCard: (card: ReactNode) => void;
    readonly addPersonMessage: (text: string) => void;
}

/** The messages of one conversation while its screen is open. An opening text is what the assistant says first. */
export function useConversationTranscript(openingText: string | null): ConversationTranscript {
    const [messages, setMessages] = useState<readonly ConversationMessage[]>(
        openingText === null ? [] : [{ id: 0, author: "assistant", text: openingText }],
    );

    const addAssistantMessage = useCallback((text: string) => {
        setMessages((shown) => [...shown, { id: shown.length, author: "assistant", text }]);
    }, []);
    const addAssistantCard = useCallback((card: ReactNode) => {
        setMessages((shown) => [...shown, { id: shown.length, author: "assistant", card }]);
    }, []);
    const addPersonMessage = useCallback((text: string) => {
        setMessages((shown) => [...shown, { id: shown.length, author: "person", text }]);
    }, []);

    return { messages, addAssistantMessage, addAssistantCard, addPersonMessage };
}
