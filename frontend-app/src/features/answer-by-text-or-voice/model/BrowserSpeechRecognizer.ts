interface RecognitionResultEvent extends Event {
    readonly results: ArrayLike<ArrayLike<{ readonly transcript: string }>>;
}

/** The part of the Web Speech API used here. TypeScript's DOM library does not describe the recogniser. */
interface BrowserRecognition extends EventTarget {
    lang: string;
    continuous: boolean;
    interimResults: boolean;
    readonly start: () => void;
    readonly stop: () => void;
    readonly abort: () => void;
}

type BrowserRecognitionConstructor = new () => BrowserRecognition;

declare global {
    interface Window {
        readonly SpeechRecognition?: BrowserRecognitionConstructor;
        readonly webkitSpeechRecognition?: BrowserRecognitionConstructor;
    }
}

/** Turns the person's voice into text with the browser's own recogniser. One object is one recording. */
export class BrowserSpeechRecognizer {
    private readonly recognition: BrowserRecognition;
    private recognizedText = "";
    private hasEnded = false;

    private constructor(recognition: BrowserRecognition) {
        this.recognition = recognition;
    }

    /** `null` when the browser has no recogniser. */
    public static create(language: string): BrowserSpeechRecognizer | null {
        const Recognition = window.SpeechRecognition ?? window.webkitSpeechRecognition;
        if (Recognition === undefined) return null;
        const recognition = new Recognition();
        recognition.lang = language;
        recognition.continuous = true;
        recognition.interimResults = false;
        return new BrowserSpeechRecognizer(recognition);
    }

    public start(): void {
        this.recognition.addEventListener("result", (event) => {
            const { results } = event as RecognitionResultEvent;
            const phrases = Array.from(results, (alternatives) => alternatives[0]?.transcript.trim() ?? "");
            this.recognizedText = phrases.filter((phrase) => phrase !== "").join(" ");
        });
        this.recognition.addEventListener("end", () => { this.hasEnded = true; });
        this.recognition.start();
    }

    /** Ends the recording and gives its words. The last of them arrive after the stop; the browser may also have stopped by itself. */
    public finish(): Promise<string> {
        if (this.hasEnded) return Promise.resolve(this.recognizedText);
        return new Promise((resolve) => {
            this.recognition.addEventListener("end", () => { resolve(this.recognizedText); }, { once: true });
            this.recognition.stop();
        });
    }

    public cancel(): void {
        this.recognition.abort();
    }
}
