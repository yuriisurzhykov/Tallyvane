"use client";

import { useLayoutEffect, useRef, type ReactNode, type UIEvent } from "react";
import { Stack } from "../../atoms/stack";

export interface MessageLogProps {
    /** The accessible name of the log. */
    readonly label: string;
    /** The messages, oldest first. */
    readonly children: ReactNode;
    /** Drawn after the messages while a reply is being written, from the start side. */
    readonly typing?: ReactNode;
    /** Answer buttons drawn last, aligned to the end. */
    readonly quickReply?: ReactNode;
    /** Layout only; the caller bounds the height here or in the parent, otherwise nothing scrolls. */
    readonly className?: string;
}

/** How far from the end, in CSS pixels, the reader may be and still be followed. */
const NEAR_END_PX = 48;

const ROOT_CLASS = "flex min-h-0 flex-col overflow-y-auto focus-visible:focus-ring";

/** Nothing to draw: the slot was left out, or passed as `null`, `false` or an empty string. */
const isEmpty = (node: ReactNode): boolean => node === undefined || node === null || node === false || node === "";

/**
 * The scrolling column of a conversation. An organism: a `role="log"` scroll container around a `Stack`, with the
 * messages resting on the bottom edge.
 *
 * It starts at the end and follows new content only while the reader is at or near the end, so someone who scrolled
 * up to read is left where they are. Content is checked when the log re-renders.
 */
export function MessageLog({ label, children, typing, quickReply, className }: MessageLogProps) {
    const logRef = useRef<HTMLDivElement>(null);
    // Recorded on scroll, because after new content lands the distance to the end no longer says where the reader was.
    const atEndRef = useRef(true);
    const heightRef = useRef<number | null>(null);

    // No dependency list: any render may bring content, and the height comparison filters out those that did not.
    useLayoutEffect(() => {
        const log = logRef.current;
        if (!log || log.scrollHeight === heightRef.current) return;

        heightRef.current = log.scrollHeight;
        if (atEndRef.current) log.scrollTop = log.scrollHeight;
    });

    const trackPosition = ({ currentTarget }: UIEvent<HTMLDivElement>) => {
        const { scrollHeight, scrollTop, clientHeight } = currentTarget;
        atEndRef.current = scrollHeight - scrollTop - clientHeight <= NEAR_END_PX;
    };

    return (
        <div
            ref={ logRef }
            role="log"
            aria-label={ label }
            tabIndex={ 0 }
            onScroll={ trackPosition }
            className={ [ROOT_CLASS, className].filter(Boolean).join(" ") }
        >
            <Stack gap="stack" className="mt-auto">
                { children }
                { isEmpty(typing) ? null : <div className="self-start">{ typing }</div> }
                { isEmpty(quickReply) ? null : <div className="flex flex-wrap justify-end gap-inline">{ quickReply }</div> }
            </Stack>
        </div>
    );
}
