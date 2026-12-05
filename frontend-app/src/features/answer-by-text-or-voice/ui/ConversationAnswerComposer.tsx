"use client";

import { Callout } from "frontend-shared/ui/callout";
import { Composer } from "frontend-shared/ui/composer";
import { Stack } from "frontend-shared/ui/stack";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ConsoleStringKey } from "@/shared/i18n/consoleI18n";
import { useSentMessages } from "@/shared/lib";
import { formatRecordingTime } from "../model/formatRecordingTime";
import { useAnswerInput, type AnswerInputMode, type AnswerInputProblem, type ConversationAnswer } from "../model/useAnswerInput";

export interface ConversationAnswerComposerProps {
    /** @default "text" */
    readonly initialMode?: AnswerInputMode;
    /** True while an answer is on its way: nothing more can be sent. */
    readonly isBusy: boolean;
    readonly onAnswer: (answer: ConversationAnswer) => void;
}

const MAX_ANSWER_LENGTH = 20_000;

const PROBLEM_KEY = {
    "speech-unavailable": "conversation.speechUnavailable",
    "microphone-refused": "conversation.microphoneRefused",
    "nothing-heard": "conversation.nothingHeard",
} as const satisfies Record<AnswerInputProblem, ConsoleStringKey>;

/** The bar the person answers in: a text field, or a recording with its waveform and time. */
export function ConversationAnswerComposer({ initialMode = "text", isBusy, onAnswer }: ConversationAnswerComposerProps) {
    const strings = useConsoleStringLookup();
    const input = useAnswerInput(initialMode, onAnswer);
    const sentMessages = useSentMessages();

    return (
        <Stack gap="inline">
            {input.problem === null ? null : <Callout tone="attention">{strings(PROBLEM_KEY[input.problem])}</Callout>}
            {input.mode === "voice" ? (
                <Composer
                    mode="voice"
                    levels={input.recording.levels}
                    waveformLabel={strings("conversation.recordingLevel")}
                    elapsed={formatRecordingTime(input.recording.elapsedSeconds)}
                    onCancel={input.cancelRecording}
                    cancelLabel={strings("conversation.cancelRecording")}
                    onSubmit={input.sendRecording}
                    submitLabel={strings("conversation.sendRecording")}
                    busy={isBusy}
                />
            ) : (
                <Composer
                    label={strings("conversation.answerField")}
                    placeholder={strings("conversation.answerField")}
                    value={input.draft}
                    onChange={input.setDraft}
                    maxLength={MAX_ANSWER_LENGTH}
                    fieldRef={input.fieldRef}
                    sentMessages={sentMessages}
                    onVoice={input.startRecording}
                    voiceLabel={strings("conversation.answerByVoice")}
                    onSubmit={input.sendDraft}
                    submitLabel={strings("conversation.sendAnswer")}
                    busy={isBusy}
                />
            )}
        </Stack>
    );
}
