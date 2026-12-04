import { FileDrop, type FileDropProps } from "./FileDrop";

/** See `field/Field.stories.tsx` for why this local shape stands in for CSF3's real types. */
interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<FileDropProps> = {
    title: "Inputs/FileDrop",
    component: FileDrop,
};
export default meta;

// Drag-over is internal state with no prop, so it has no story; "file selected" is reached through `file`.
export const Idle: Story<FileDropProps> = {
    args: {
        label: "Drag and drop your résumé here",
        browseLabel: "Browse files",
        clearLabel: "Remove selected file",
        accept: ".pdf,.doc,.docx",
        onFileChange: () => undefined,
    },
};

export const Disabled: Story<FileDropProps> = {
    args: {
        label: "Drag and drop your résumé here",
        browseLabel: "Browse files",
        clearLabel: "Remove selected file",
        disabled: true,
        onFileChange: () => undefined,
    },
};

const copy: FileDropProps = {
    label: "Drag and drop your résumé here",
    browseLabel: "Browse files",
    clearLabel: "Remove selected file",
};

const sampleFile = new File(["résumé"], "resume.pdf", { type: "application/pdf" });

export const ControlledFile: Story<FileDropProps> = { args: { ...copy, file: sampleFile } };

export const Small: Story<FileDropProps> = { args: { ...copy, size: "sm" } };

export const SmallControlledFile: Story<FileDropProps> = { args: { ...copy, size: "sm", file: sampleFile } };

export const SmallDisabled: Story<FileDropProps> = { args: { ...copy, size: "sm", disabled: true } };

export const Pill: Story<FileDropProps> = { args: { ...copy, shape: "pill" } };

export const PillControlledFile: Story<FileDropProps> = { args: { ...copy, shape: "pill", file: sampleFile } };
