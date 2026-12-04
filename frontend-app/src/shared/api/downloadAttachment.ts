const API_PREFIX = "/api/v1";
const FILE_NAME_IN_HEADER = /filename="([^"]+)"/;

export interface AttachmentRequest {
    readonly method: "GET" | "POST";
    /** As `docs/openapi.yaml` spells it, with the values filled in and the query appended. */
    readonly path: string;
    /** Used when the answer does not name the file. */
    readonly fallbackFileName: string;
}

/** Asks the server for a file and saves it through the browser. Rejects when the server did not give the file. */
export async function downloadAttachment({ method, path, fallbackFileName }: AttachmentRequest): Promise<void> {
    const response = await fetch(`${API_PREFIX}${path}`, {
        method,
        headers: method === "POST" ? { "idempotency-key": crypto.randomUUID() } : {},
    });
    if (!response.ok) {
        throw new Error(`The file was not given: HTTP ${String(response.status)}`);
    }
    const disposition = response.headers.get("content-disposition") ?? "";
    saveInBrowser(await response.blob(), FILE_NAME_IN_HEADER.exec(disposition)?.[1] ?? fallbackFileName);
}

function saveInBrowser(file: Blob, fileName: string): void {
    const address = URL.createObjectURL(file);
    const link = document.createElement("a");
    link.href = address;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(address);
}
