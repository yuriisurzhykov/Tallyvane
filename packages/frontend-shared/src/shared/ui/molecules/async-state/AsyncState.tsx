import type { ReactNode } from "react";
import { Button } from "../../atoms/button";
import { Row } from "../../atoms/row";
import { Spinner } from "../../atoms/spinner";
import { Stack } from "../../atoms/stack";
import { VisuallyHidden } from "../../atoms/visually-hidden";
import { Callout } from "../callout";

export type AsyncStatus = "loading" | "error" | "empty" | "ready";

export interface AsyncStateProps {
    /** Which of the four views to show. */
    readonly status: AsyncStatus;
    /** Shown beside the spinner while loading, and announced once. */
    readonly loadingLabel: string;
    /** Drawn instead of the spinner, e.g. skeleton rows; the label is then for screen readers only. */
    readonly placeholder?: ReactNode;
    /** The explanation shown in the alert when status is "error". */
    readonly errorMessage: string;
    /** The retry button's label. The button appears only with `onRetry` too. */
    readonly retryLabel?: string;
    /** Called when the retry button is pressed. */
    readonly onRetry?: () => void;
    /** Shown when status is "empty", normally an `EmptyState`. */
    readonly empty?: ReactNode;
    /** Shown when status is "ready". */
    readonly children?: ReactNode;
    /** Layout only. */
    readonly className?: string;
}

/**
 * Loading, error, empty or content, chosen by one `status`. The loading
 * spinner is itself the `role="status"` element, so the label is announced
 * once. The retry button sits outside the `role="alert"` region, so the
 * alert announces only the message.
 */
export function AsyncState(props: AsyncStateProps) {
    return <div className={props.className}>{renderStatus(props)}</div>;
}

function renderStatus({ status, loadingLabel, placeholder, errorMessage, retryLabel, onRetry, empty, children }: AsyncStateProps): ReactNode {
    if (status === "loading") {
        if (placeholder === undefined) return <Spinner label={loadingLabel} />;
        return (
            <div role="status">
                <VisuallyHidden>{loadingLabel}</VisuallyHidden>
                {placeholder}
            </div>
        );
    }

    if (status === "error") {
        return (
            <Stack gap="stack">
                <div role="alert">
                    <Callout tone="danger">{errorMessage}</Callout>
                </div>
                {retryLabel !== undefined && onRetry !== undefined ? (
                    <Row gap="inline">
                        <Button tone="neutral" onClick={onRetry}>{retryLabel}</Button>
                    </Row>
                ) : null}
            </Stack>
        );
    }

    if (status === "empty") {
        return empty;
    }

    return children;
}
