import type { Api } from "frontend-shared/api";

/** The language the browser should recognise, or `null` when recognition is not the browser's work. */
export async function readSpeechLanguage(api: Api): Promise<string | null> {
    const configuration = await api.get("/speech-recognition-configuration");
    return configuration.kind === "built_into_browser" ? (configuration.languages[0] ?? null) : null;
}
