"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { useApi } from "frontend-shared/api";
import { readSpeechLanguage } from "../api/readSpeechLanguage";
import { BrowserSpeechRecognizer } from "./BrowserSpeechRecognizer";
import { MicrophoneLevelMeter } from "./MicrophoneLevelMeter";

/** One bar of the waveform each. */
const SHOWN_LEVEL_COUNT = 44;
const SILENT_LEVELS: readonly number[] = Array.from({ length: SHOWN_LEVEL_COUNT }, () => 0);
const SECOND_MS = 1000;

/** `cancelled` when the person left the recording while the browser was still asking for the microphone. */
export type SpeechRecordingStart = "started" | "speech-unavailable" | "microphone-refused" | "cancelled";

export interface SpeechRecording {
    /** The last 44 loudness values, oldest first. */
    readonly levels: readonly number[];
    readonly elapsedSeconds: number;
    readonly start: () => Promise<SpeechRecordingStart>;
    /** Ends the recording and gives the recognised words; an empty text when nothing was recognised. */
    readonly finish: () => Promise<string>;
    readonly cancel: () => void;
}

interface RunningRecording {
    readonly recognizer: BrowserSpeechRecognizer;
    readonly meter: MicrophoneLevelMeter;
    readonly clock: ReturnType<typeof setInterval>;
}

/** Records the person's voice and turns it into words. This code neither keeps nor sends the sound. */
export function useSpeechRecording(): SpeechRecording {
    const api = useApi();
    const [levels, setLevels] = useState(SILENT_LEVELS);
    const [elapsedSeconds, setElapsedSeconds] = useState(0);
    const running = useRef<RunningRecording | null>(null);
    /** Grows with every start, cancel and finish, so a start overtaken by any of them gives the microphone back. */
    const attempt = useRef(0);

    const release = useCallback((): RunningRecording | null => {
        const released = running.current;
        running.current = null;
        if (released !== null) {
            clearInterval(released.clock);
            released.meter.close();
        }
        return released;
    }, []);

    const cancel = useCallback(() => {
        attempt.current += 1;
        release()?.recognizer.cancel();
    }, [release]);

    useEffect(() => cancel, [cancel]);

    const start = useCallback(async (): Promise<SpeechRecordingStart> => {
        cancel();
        const thisAttempt = attempt.current;
        const language = await readSpeechLanguage(api).catch(() => null);
        const recognizer = language === null ? null : BrowserSpeechRecognizer.create(language);
        if (recognizer === null) return "speech-unavailable";
        const meter = await MicrophoneLevelMeter.open().catch(() => null);
        if (meter === null) return "microphone-refused";
        if (attempt.current !== thisAttempt) {
            meter.close();
            return "cancelled";
        }
        setLevels(SILENT_LEVELS);
        setElapsedSeconds(0);
        recognizer.start();
        meter.start((level) => { setLevels((shown) => [...shown.slice(1), level]); });
        const clock = setInterval(() => { setElapsedSeconds((seconds) => seconds + 1); }, SECOND_MS);
        running.current = { recognizer, meter, clock };
        return "started";
    }, [api, cancel]);

    const finish = useCallback(async () => {
        attempt.current += 1;
        return (await release()?.recognizer.finish()) ?? "";
    }, [release]);

    return { levels, elapsedSeconds, start, finish, cancel };
}
