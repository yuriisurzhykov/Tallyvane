import { Waveform, type WaveformProps } from "./Waveform";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    readonly tags?: readonly string[];
}

const meta: StoryMeta<WaveformProps> = { title: "Marks/Waveform", component: Waveform };
export default meta;

export const Silent: Story<WaveformProps> = { args: { label: "Recording, no sound", levels: [0, 0, 0, 0, 0] }, tags: ["no-visible-text"] };
export const Speaking: Story<WaveformProps> = { args: { label: "Recording, speaking", levels: [0.2, 0.55, 0.9, 0.4, 0.7, 0.3, 0.6, 0.15] }, tags: ["no-visible-text"] };
export const Loud: Story<WaveformProps> = { args: { label: "Recording, loud", levels: [1, 0.95, 1, 0.8, 1, 0.9] }, tags: ["no-visible-text"] };
