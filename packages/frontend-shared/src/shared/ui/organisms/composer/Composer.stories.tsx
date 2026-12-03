import { Composer, type ComposerProps } from "./Composer";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    /** `no-visible-text` opts a textless story out of the APCA suite's text-contrast check. */
    readonly tags?: readonly string[];
}

const meta: StoryMeta<ComposerProps> = { title: "Conversation/Composer", component: Composer };
export default meta;

const noop = () => undefined;
const send = { submitLabel: "Send", onSubmit: noop } as const;
const text = { ...send, label: "What's new", placeholder: "What's new", value: "", onChange: noop } as const;
const voice = {
    ...send,
    mode: "voice",
    levels: [0.1, 0.3, 0.8, 0.6, 0.9, 0.4, 0.2, 0.5, 0.7, 0.3],
    waveformLabel: "Recording level",
    elapsed: "0:07",
    cancelLabel: "Discard recording",
    onCancel: noop,
} as const;
const file = {
    ...send,
    mode: "file",
    file: null,
    onFileChange: noop,
    dropLabel: "Drop a file here",
    browseLabel: "Browse",
    clearLabel: "Remove file",
    cancelLabel: "Close",
    onCancel: noop,
} as const;

/** Nothing is typed here: the only text is the placeholder, an attribute of the field that the suite cannot measure. Same as `TextArea`. */
export const Text: Story<ComposerProps> = { args: text, tags: ["no-visible-text"] };
export const TextWithAttachAndVoice: Story<ComposerProps> = {
    args: { ...text, value: "I shipped the search page", onAttach: noop, attachLabel: "Attach a file", onVoice: noop, voiceLabel: "Record voice" },
};
export const TextBusy: Story<ComposerProps> = { args: { ...text, value: "Sending this", busy: true } };
export const Voice: Story<ComposerProps> = { args: voice };
export const FileEmpty: Story<ComposerProps> = { args: file };
export const FileChosen: Story<ComposerProps> = { args: { ...file, file: new File(["text"], "resume.pdf", { type: "application/pdf" }) } };
