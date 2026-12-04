"use client";

import { Callout } from "frontend-shared/ui/callout";
import { Composer } from "frontend-shared/ui/composer";
import { Stack } from "frontend-shared/ui/stack";
import { useConsoleStrings } from "@/shared/i18n";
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
    "speech-unavailable": "speechUnavailable",
    "microphone-refused": "microphoneRefused",
    "nothing-heard": "nothingHeard",
} as const satisfies Record<AnswerInputProblem, string>;

/** The bar the person answers in: a text field, or a recording with its waveform and time. */
export function ConversationAnswerComposer({ initialMode = "text", isBusy, onAnswer }: ConversationAnswerComposerProps) {
    const t = useConsoleStrings("conversation");
    const input = useAnswerInput(initialMode, onAnswer);

    return (
        <Stack gap="inline">
            {input.problem === null ? null : <Callout tone="attention">{t(PROBLEM_KEY[input.problem])}</Callout>}
            {input.mode === "voice" ? (
                <Composer
                    mode="voice"
                    levels={input.recording.levels}
                    waveformLabel={t("recordingLevel")}
                    elapsed={formatRecordingTime(input.recording.elapsedSeconds)}
                    onCancel={input.cancelRecording}
                    cancelLabel={t("cancelRecording")}
                    onSubmit={input.sendRecording}
                    submitLabel={t("sendRecording")}
                    busy={isBusy}
                />
            ) : (
                <Composer
                    label={t("answerField")}
                    placeholder={t("answerField")}
                    value={input.draft}
                    onChange={input.setDraft}
                    maxLength={MAX_ANSWER_LENGTH}
                    fieldRef={input.fieldRef}
                    onVoice={input.startRecording}
                    voiceLabel={t("answerByVoice")}
                    onSubmit={input.sendDraft}
                    submitLabel={t("sendAnswer")}
                    busy={isBusy}
                />
            )}
        </Stack>
    );
}
