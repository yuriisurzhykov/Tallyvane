import type { ReactNode } from "react";
import { Stack } from "../../atoms/stack";
import { VisuallyHidden } from "../../atoms/visually-hidden";

export type MessageBubbleSide = "bot" | "me";

export interface MessageBubbleProps {
    /** Which end of the conversation the message sits at: `bot` from the start, `me` from the end. */
    readonly side: MessageBubbleSide;
    /** Who speaks. Read by screen readers only, before the content. */
    readonly author: string;
    /** The message text. */
    readonly children?: ReactNode;
    /** Rich content such as a found job, drawn under `children` with tighter padding. */
    readonly card?: ReactNode;
    /** Layout only. */
    readonly className?: string;
}

const SIDE_CLASS: Record<MessageBubbleSide, string> = {
    bot: "self-start border border-border-subtle bg-surface-elevated text-text-primary",
    me: "self-end bg-interactive-primary text-text-on-accent",
};

const BASE_CLASS = "max-w-3/4 rounded-card animate-rise";

/** Nothing to draw: the slot was left out, or passed as `null`, `false` or an empty string. */
const isEmpty = (node: ReactNode): boolean => node === undefined || node === null || node === false || node === "";

/**
 * One message in a conversation. A molecule: a `Stack` for the content and a `VisuallyHidden` for the author, on a
 * themed bubble that aligns to the side of its speaker. Renders nothing when there is neither text nor a card.
 */
export function MessageBubble({ side, author, children, card, className }: MessageBubbleProps) {
    if (isEmpty(children) && isEmpty(card)) return null;

    const padding = isEmpty(card) ? "p-stack" : "p-inline";
    const classNames = [BASE_CLASS, SIDE_CLASS[side], padding, className].filter(Boolean).join(" ");

    return (
        <div className={ classNames }>
            <VisuallyHidden>{ author }</VisuallyHidden>
            <Stack gap="stack-tight">
                { children }
                { isEmpty(card) ? null : card }
            </Stack>
        </div>
    );
}
