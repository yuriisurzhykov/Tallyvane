"use client";

import { useCallback, useEffect, useState } from "react";

export type ServerResourceState<Value> =
    | { readonly status: "loading" }
    /** `isOutdated` when the last read failed: `value` is what the screen already had. */
    | { readonly status: "ready"; readonly value: Value; readonly isOutdated: boolean }
    | { readonly status: "failed"; readonly failure: unknown };

export interface ServerResource<Value> {
    readonly state: ServerResourceState<Value>;
    /** Reads again. A value already on the screen stays there until the new one arrives. */
    readonly refresh: () => void;
    /** Puts in a value the server has just answered with, without reading again. */
    readonly replace: (value: Value) => void;
}

/**
 * Reads one thing from the server when the screen opens and whenever asked. `read` must keep its identity
 * between renders (`useCallback`): a new `read` means another thing to read.
 */
export function useServerResource<Value>(read: () => Promise<Value>): ServerResource<Value> {
    const [state, setState] = useState<ServerResourceState<Value>>({ status: "loading" });
    const [readCount, setReadCount] = useState(0);

    useEffect(() => {
        let isCurrent = true;
        read().then(
            (value) => {
                if (isCurrent) setState({ status: "ready", value, isOutdated: false });
            },
            (failure: unknown) => {
                if (isCurrent) {
                    setState((now) => (now.status === "ready" ? { ...now, isOutdated: true } : { status: "failed", failure }));
                }
            },
        );
        return () => {
            isCurrent = false;
        };
    }, [read, readCount]);

    const refresh = useCallback(() => {
        setState((now) => (now.status === "failed" ? { status: "loading" } : now));
        setReadCount((count) => count + 1);
    }, []);

    const replace = useCallback((value: Value) => {
        setState({ status: "ready", value, isOutdated: false });
    }, []);

    return { state, refresh, replace };
}
