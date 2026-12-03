"use client";

import type { ReactNode } from "react";
import { Dialog as BaseDialog } from "@base-ui/react/dialog";
import { Text } from "../../atoms/text";

export type DialogRootProps = BaseDialog.Root.Props;

const DialogRoot = BaseDialog.Root;

const FULL_VIEWPORT_STYLE = { position: "fixed", inset: 0 } as const;

export type DialogAlign = "start" | "center";

const ALIGN_CLASS: Record<DialogAlign, string> = {
    start: "text-start",
    center: "text-center",
};

export interface DialogPopupProps {
    readonly children: ReactNode;
    /** Text alignment of the whole window; a direct child such as an action stays full width either way. */
    readonly align?: DialogAlign;
    readonly className?: string;
}

/** Portal > Backdrop + Viewport > Popup, centred. Focus trap, scroll lock and Escape are Base UI's own. */
function DialogPopup({ children, align = "start", className }: DialogPopupProps) {
    return (
        <BaseDialog.Portal>
            <BaseDialog.Backdrop
                style={FULL_VIEWPORT_STYLE}
                className="z-scrim bg-surface-overlay transition-popover data-[starting-style]:opacity-0 data-[ending-style]:opacity-0"
            />
            <BaseDialog.Viewport style={FULL_VIEWPORT_STYLE} className="z-modal flex items-center justify-center p-stack">
                <BaseDialog.Popup
                    className={[
                        "flex w-full max-w-(--layout-dialog-max-width) flex-col gap-stack rounded-surface border border-border-subtle bg-surface-elevated p-section-gap text-body text-text-primary shadow-elevation3 outline-none transition-popover data-[starting-style]:opacity-0 data-[ending-style]:opacity-0",
                        ALIGN_CLASS[align],
                        className,
                    ]
                        .filter(Boolean)
                        .join(" ")}
                >
                    {children}
                </BaseDialog.Popup>
            </BaseDialog.Viewport>
        </BaseDialog.Portal>
    );
}

export interface DialogTextProps {
    readonly children: ReactNode;
}

function DialogTitle({ children }: DialogTextProps) {
    return (
        <Text variant="title2" render={<BaseDialog.Title />}>
            {children}
        </Text>
    );
}

function DialogDescription({ children }: DialogTextProps) {
    return (
        <Text variant="body" color="muted" render={<BaseDialog.Description />}>
            {children}
        </Text>
    );
}

/**
 * Tier 0 — the modal window, used only where the owner approved one (ADR-102); by default a screen edits
 * in place and creates in a drawer. In use today: the session ended under the user's hands (ADR-084,
 * ADR-089), and a dangerous act that needs a recent proof of who they are (ADR-092). It has no close
 * button of its own: the caller decides how it ends, by controlling `open`.
 */
export const Dialog = {
    Root: DialogRoot,
    Popup: DialogPopup,
    Title: DialogTitle,
    Description: DialogDescription,
};
