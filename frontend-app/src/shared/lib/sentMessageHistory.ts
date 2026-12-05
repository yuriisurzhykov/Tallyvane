"use client";

import { useSyncExternalStore } from "react";

const KEPT_MESSAGES = 5;
const NOTHING_SENT: readonly string[] = [];

/**
 * The last messages the person sent, oldest first, so that a field can bring one back. They are held in the
 * memory of the tab only: these are personal words, so nothing goes to the browser's storage, and a full page
 * load, which both signing out and signing in make, forgets them.
 */
export class SentMessageHistory {
    private messages = NOTHING_SENT;
    private readonly listeners = new Set<() => void>();

    /** Keeps the message as the latest one. An empty message, or a repeat of the latest, changes nothing. */
    public readonly remember = (message: string): void => {
        const words = message.trim();
        if (words === "" || words === this.messages.at(-1)) return;
        this.messages = [...this.messages, words].slice(-KEPT_MESSAGES);
        this.listeners.forEach((listener) => { listener(); });
    };

    public readonly read = (): readonly string[] => this.messages;

    public readonly subscribe = (listener: () => void): (() => void) => {
        this.listeners.add(listener);
        return () => { this.listeners.delete(listener); };
    };
}

/** The one history every message field of the app shares. */
export const sentMessageHistory = new SentMessageHistory();

export function useSentMessages(): readonly string[] {
    return useSyncExternalStore(sentMessageHistory.subscribe, sentMessageHistory.read, () => NOTHING_SENT);
}
