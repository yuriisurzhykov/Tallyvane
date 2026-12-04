"use client";

import { useCallback, useRef, useState } from "react";
import { StepUpDeclined } from "frontend-shared/api";

export interface ServerRequest {
    readonly isPending: boolean;
    /** Why the last request failed, or `null`. Cleared by the next request. */
    readonly failure: unknown;
    /** Runs the request unless one is already running. Never rejects. */
    readonly send: (request: () => Promise<void>) => Promise<void>;
}

/** One thing the person asks the server to do. Declining to confirm who they are is not a failure. */
export function useServerRequest(): ServerRequest {
    const [isPending, setIsPending] = useState(false);
    const [failure, setFailure] = useState<unknown>(null);
    const isRunning = useRef(false);

    const send = useCallback(async (request: () => Promise<void>) => {
        if (isRunning.current) return;
        isRunning.current = true;
        setIsPending(true);
        setFailure(null);
        try {
            await request();
        } catch (reason) {
            if (!(reason instanceof StepUpDeclined)) setFailure(reason);
        } finally {
            isRunning.current = false;
            setIsPending(false);
        }
    }, []);

    return { isPending, failure, send };
}
