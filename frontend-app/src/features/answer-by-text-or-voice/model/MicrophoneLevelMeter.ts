const SAMPLE_EVERY_MS = 70;
/** Speech stays near a quarter of the full scale, so it is raised to fill the waveform. */
const LOUDNESS_GAIN = 4;

/** Measures how loud the person speaks, for the waveform. It keeps no sound. */
export class MicrophoneLevelMeter {
    private readonly stream: MediaStream;
    private readonly audio: AudioContext;
    private timer: ReturnType<typeof setInterval> | undefined;

    private constructor(stream: MediaStream) {
        this.stream = stream;
        this.audio = new AudioContext();
    }

    /** Asks for the microphone. Rejects when the person or the browser refuses it. */
    public static async open(): Promise<MicrophoneLevelMeter> {
        return new MicrophoneLevelMeter(await navigator.mediaDevices.getUserMedia({ audio: true }));
    }

    /** Calls back with a loudness from 0 to 1 about fourteen times a second until `close`. */
    public start(onLevel: (level: number) => void): void {
        const analyser = this.audio.createAnalyser();
        this.audio.createMediaStreamSource(this.stream).connect(analyser);
        const samples = new Float32Array(analyser.fftSize);
        this.timer = setInterval(() => {
            analyser.getFloatTimeDomainData(samples);
            const meanSquare = samples.reduce((sum, sample) => sum + sample * sample, 0) / samples.length;
            onLevel(Math.min(1, Math.sqrt(meanSquare) * LOUDNESS_GAIN));
        }, SAMPLE_EVERY_MS);
    }

    public close(): void {
        clearInterval(this.timer);
        this.stream.getTracks().forEach((track) => { track.stop(); });
        void this.audio.close();
    }
}
