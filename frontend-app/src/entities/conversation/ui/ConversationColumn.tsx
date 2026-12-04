import type { ReactNode } from "react";
import { Stack } from "frontend-shared/ui/stack";
import { VisuallyHidden } from "frontend-shared/ui/visually-hidden";
import { Heading } from "frontend-shared/ui/heading";

export interface ConversationColumnProps {
    /** The name of the screen. Only a screen reader gets it: the first message says the same to the eye. */
    readonly title: string;
    readonly messages: ReactNode;
    /** The bar the person answers in. Left out once there is nothing more to answer. */
    readonly composer?: ReactNode;
}

/** The layout of a conversation screen: the messages, and the answer bar under them. */
export function ConversationColumn({ title, messages, composer = null }: ConversationColumnProps) {
    return (
        <Stack gap="stack">
            <VisuallyHidden>
                <Heading level={1} variant="title1">{title}</Heading>
            </VisuallyHidden>
            {messages}
            {composer}
        </Stack>
    );
}
