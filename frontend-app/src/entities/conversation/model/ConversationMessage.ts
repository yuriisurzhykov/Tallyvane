import type { ReactNode } from "react";

/** One message of a conversation. A card is something the assistant found and the person can open. */
export type ConversationMessage =
    | { readonly id: number; readonly author: "assistant" | "person"; readonly text: string }
    | { readonly id: number; readonly author: "assistant"; readonly card: ReactNode };
