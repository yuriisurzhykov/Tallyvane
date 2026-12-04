import { Callout } from "frontend-shared/ui/callout";
import type { ServerRequest } from "@/shared/api/client";

export interface RequestFailureNoticeProps {
    readonly request: ServerRequest;
    /** What did not happen and what to do, in the person's language. */
    readonly message: string;
}

/** Says that the last action did not go through. Draws nothing while there is nothing to say. */
export function RequestFailureNotice({ request, message }: RequestFailureNoticeProps) {
    return request.failure === null ? null : <Callout tone="danger">{message}</Callout>;
}
