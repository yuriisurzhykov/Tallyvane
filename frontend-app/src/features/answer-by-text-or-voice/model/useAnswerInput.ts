"use client";

import { useCallback, useEffect, useRef, useState, type RefObject } from "react";
import { sentMessageHistory } from "@/shared/lib";
import { useSpeechRecording, type SpeechRecording } from "./useSpeechRecording";

export type AnswerInputMode = "text" | "voice";

/** Why the person is back at the text field without having asked for it. */
export type AnswerInputProblem = "speech-unavailable" | "microphone-refused" | "nothing-heard";

/** The words the person sent and how they gave them. The server takes `channel` as it is. */
export interface ConversationAnswer {
    readonly words: string;
    readonly channel: "typed" | "voice";
}

export interface AnswerInput {
    readonly mode: AnswerInputMode;
    readonly problem: AnswerInputProblem | null;
    readonly draft: string;
    readonly setDraft: (draft: string) => void;
    readonly fieldRef: RefObject<HTMLTextAreaElement | null>;
    readonly recording: SpeechRecording;
    readonly sendDraft: () => void;
    readonly startRecording: () => void;
    readonly cancelRecording: () => void;
    readonly sendRecording: () => void;
}

/** What the answer bar is doing: a text field, or a recording that falls back to the field when it cannot go on. */
export function useAnswerInput(initialMode: AnswerInputMode, onAnswer: (answer: ConversationAnswer) => void): AnswerInput {
    const [mode, setMode] = useState(initialMode);
    const [problem, setProblem] = useState<AnswerInputProblem | null>(null);
    const [draft, setDraft] = useState("");
    const fieldRef = useRef<HTMLTextAreaElement>(null);
    const recording = useSpeechRecording();
    const { start, finish, cancel } = recording;

    const returnToText = useCallback((reason: AnswerInputProblem | null) => {
        setProblem(reason);
        setMode("text");
    }, []);

    useEffect(() => {
        if (mode === "text") {
            fieldRef.current?.focus();
            return;
        }
        void start().then((outcome) => {
            if (outcome === "speech-unavailable" || outcome === "microphone-refused") returnToText(outcome);
        });
    }, [mode, start, returnToText]);

    const sendDraft = () => {
        setProblem(null);
        setDraft("");
        const words = draft.trim();
        sentMessageHistory.remember(words);
        onAnswer({ words, channel: "typed" });
    };
    const startRecording = () => {
        setProblem(null);
        setMode("voice");
    };
    const cancelRecording = () => {
        cancel();
        returnToText(null);
    };
    const sendRecording = () => {
        void finish().then((words) => {
            returnToText(words === "" ? "nothing-heard" : null);
            if (words === "") return;
            sentMessageHistory.remember(words);
            onAnswer({ words, channel: "voice" });
        });
    };

    return { mode, problem, draft, setDraft, fieldRef, recording, sendDraft, startRecording, cancelRecording, sendRecording };
}
