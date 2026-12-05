"use client";

import { useId, type KeyboardEvent, type Ref, type SyntheticEvent } from "react";
import { Icon } from "../../atoms/icon";
import { IconButton } from "../../atoms/icon-button";
import { Numeric } from "../../atoms/numeric";
import { Waveform } from "../../atoms/waveform";
import { FileDrop } from "../../molecules/file-drop";
import { useSentMessageRecall } from "./use-sent-message-recall";

interface ComposerFrameProps {
    readonly onSubmit: () => void;
    /** The accessible name of the send button. */
    readonly submitLabel: string;
    /** @default false */
    readonly busy?: boolean;
    readonly className?: string;
}

/** The attach button appears only with both its handler and its name, so neither can be given alone. */
type ComposerAttachProps =
    | { readonly onAttach: () => void; readonly attachLabel: string }
    | { readonly onAttach?: never; readonly attachLabel?: never };

/** The voice button, on the same terms as the attach button. */
type ComposerVoiceActionProps =
    | { readonly onVoice: () => void; readonly voiceLabel: string }
    | { readonly onVoice?: never; readonly voiceLabel?: never };

export type ComposerTextProps = ComposerFrameProps &
    ComposerAttachProps &
    ComposerVoiceActionProps & {
        /** @default "text" */
        readonly mode?: "text";
        /** The accessible name of the field. */
        readonly label: string;
        readonly placeholder: string;
        readonly value: string;
        readonly onChange: (value: string) => void;
        readonly maxLength?: number;
        /** The text area itself, for a screen that moves the cursor here when the person chooses to answer. */
        readonly fieldRef?: Ref<HTMLTextAreaElement>;
        /** Messages sent earlier, oldest first. ArrowUp in an empty field brings them back. */
        readonly sentMessages?: readonly string[];
    };

export type ComposerVoiceProps = ComposerFrameProps & {
    readonly mode: "voice";
    /** Loudness of the recording so far, one value from 0 to 1 per bar. */
    readonly levels: readonly number[];
    /** The accessible name of the waveform. */
    readonly waveformLabel: string;
    /** Time recorded, already formatted. */
    readonly elapsed: string;
    readonly onCancel: () => void;
    readonly cancelLabel: string;
};

export type ComposerFileProps = ComposerFrameProps & {
    readonly mode: "file";
    readonly file: File | null;
    readonly onFileChange: (file: File | null) => void;
    /** The instruction shown while there is no file. */
    readonly dropLabel: string;
    readonly browseLabel: string;
    /** The accessible name of the button that removes the chosen file. */
    readonly clearLabel: string;
    /** Passed to the file input; it narrows the Browse dialog, not a drop. */
    readonly accept?: string;
    readonly onCancel: () => void;
    readonly cancelLabel: string;
};

export type ComposerProps = ComposerTextProps | ComposerVoiceProps | ComposerFileProps;

type Submit = (event: SyntheticEvent) => void;

const NOTHING_SENT: readonly string[] = [];

function hasSomethingToSend(props: ComposerProps): boolean {
    if (props.mode === "voice") return true;
    if (props.mode === "file") return props.file !== null;
    return props.value.trim() !== "";
}

/**
 * Tier 1 — the one frame pinned to the bottom of a screen: say what is new, then send. A pill while it is one
 * line high, because it is the single thing on the screen that is always there; a taller field keeps the same
 * corner radius and straightens its sides.
 *
 * `mode` picks what fills the frame: a text field, a voice recording or a file. In text, Enter sends,
 * Shift+Enter starts a new line and ArrowUp recalls what was sent. Nothing is sent while there is nothing to send or a send is under way. All state
 * is the caller's; this component records nothing and keeps no timer.
 */
export function Composer(props: ComposerProps) {
    const { submitLabel, onSubmit, busy = false, className } = props;
    const sendable = !busy && hasSomethingToSend(props);
    const isText = props.mode === undefined || props.mode === "text";

    const submit: Submit = (event) => {
        event.preventDefault();
        if (sendable) onSubmit();
    };

    return (
        <form
            onSubmit={ submit }
            className={ [
                // Half of the one-line height, not `rounded-pill`: a pill's radius grows with the text into a bubble.
                "flex gap-inline rounded-[calc(var(--control-height-lg)/2)] border border-border-default bg-surface-elevated py-inline pr-inline shadow-elevation1",
                isText ? "items-end" : "items-center",
                // A bare field needs room from the rounded end; a leading button sits as close as the send button.
                isText && !props.onAttach ? "pl-group-gap" : "pl-inline",
                className,
            ]
                .filter(Boolean)
                .join(" ") }
        >
            { props.mode === "voice" ? (
                <VoiceContent { ...props }/>
            ) : props.mode === "file" ? (
                <FileContent { ...props }/>
            ) : (
                <TextContent { ...props } onEnter={ submit }/>
            ) }
            <IconButton type="submit" shape="round" tone="primary" label={ submitLabel } disabled={ !sendable }>
                <Icon name="arrowUp"/>
            </IconButton>
        </form>
    );
}

function TextContent(props: ComposerTextProps & { readonly onEnter: Submit }) {
    const { label, placeholder, value, onChange, maxLength, fieldRef, onEnter, sentMessages = NOTHING_SENT } = props;
    const id = useId();
    const recall = useSentMessageRecall(sentMessages, value, onChange);

    const keyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
        if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) onEnter(event);
        else recall(event);
    };

    return (
        <>
            { props.onAttach ? (
                <IconButton shape="round" tone="ghost" label={ props.attachLabel } onClick={ props.onAttach }>
                    <Icon name="attach"/>
                </IconButton>
            ) : null }
            <label htmlFor={ id } className="sr-only">
                { label }
            </label>
            <textarea
                id={ id }
                ref={ fieldRef }
                rows={ 1 }
                value={ value }
                placeholder={ placeholder }
                maxLength={ maxLength }
                onChange={ (event) => { onChange(event.target.value); } }
                onKeyDown={ keyDown }
                className="field-sizing-content max-h-[40dvh] min-h-(--control-height-md) min-w-0 flex-1 resize-none bg-transparent py-inline text-body text-text-primary outline-none placeholder:text-text-muted"
            />
            { props.onVoice ? (
                <IconButton shape="round" tone="ghost" label={ props.voiceLabel } onClick={ props.onVoice }>
                    <Icon name="mic"/>
                </IconButton>
            ) : null }
        </>
    );
}

function CancelButton({ label, onCancel }: { readonly label: string; readonly onCancel: () => void }) {
    return (
        <IconButton shape="round" tone="ghost" label={ label } onClick={ onCancel }>
            <Icon name="close"/>
        </IconButton>
    );
}

function VoiceContent({ levels, waveformLabel, elapsed, cancelLabel, onCancel }: ComposerVoiceProps) {
    return (
        <>
            <CancelButton label={ cancelLabel } onCancel={ onCancel }/>
            <Waveform levels={ levels } label={ waveformLabel } className="min-w-0 flex-1"/>
            <Numeric className="shrink-0">{ elapsed }</Numeric>
        </>
    );
}

function FileContent({ file, onFileChange, dropLabel, browseLabel, clearLabel, accept, cancelLabel, onCancel }: ComposerFileProps) {
    return (
        <>
            <CancelButton label={ cancelLabel } onCancel={ onCancel }/>
            <FileDrop
                size="sm"
                shape="pill"
                file={ file }
                onFileChange={ onFileChange }
                label={ dropLabel }
                browseLabel={ browseLabel }
                clearLabel={ clearLabel }
                { ...(accept === undefined ? {} : { accept }) }
                className="min-w-0 flex-1"
            />
        </>
    );
}
