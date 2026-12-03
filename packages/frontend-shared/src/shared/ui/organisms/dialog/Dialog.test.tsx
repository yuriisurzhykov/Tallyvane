import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Dialog, type DialogPopupProps } from "./Dialog";

/** Controlled and held open, as callers use it: closing is only ever a request to them. */
function renderOpen(onOpenChange?: (open: boolean) => void, align?: DialogPopupProps["align"]) {
    render(
        <Dialog.Root open {...(onOpenChange ? { onOpenChange } : {})}>
            <Dialog.Popup {...(align ? { align } : {})}>
                <Dialog.Title>Signed out</Dialog.Title>
            </Dialog.Popup>
        </Dialog.Root>,
    );
    return screen.getByRole("dialog");
}

function pressEscape(dialog: HTMLElement) {
    fireEvent.keyDown(dialog, { key: "Escape" });
}

function pressBackdrop() {
    const viewport = screen.getByRole("dialog").parentElement;
    if (!viewport?.previousElementSibling) throw new Error("no backdrop behind the popup");
    const backdrop = viewport.previousElementSibling;
    fireEvent.pointerDown(backdrop, { pointerType: "mouse", button: 0 });
    fireEvent.mouseDown(backdrop, { button: 0 });
    fireEvent.pointerUp(backdrop, { pointerType: "mouse", button: 0 });
    fireEvent.mouseUp(backdrop, { button: 0 });
    fireEvent.click(backdrop, { button: 0 });
}

describe("Dialog", () => {
    it("renders its title and description in a dialog role when open", () => {
        render(
            <Dialog.Root open>
                <Dialog.Popup>
                    <Dialog.Title>Signed out</Dialog.Title>
                    <Dialog.Description>Sign in again to continue</Dialog.Description>
                </Dialog.Popup>
            </Dialog.Root>,
        );
        const dialog = screen.getByRole("dialog", { name: "Signed out" });
        expect(dialog).toHaveAccessibleDescription("Sign in again to continue");
    });

    it("renders nothing when closed", () => {
        render(
            <Dialog.Root open={false}>
                <Dialog.Popup>
                    <Dialog.Title>Signed out</Dialog.Title>
                </Dialog.Popup>
            </Dialog.Root>,
        );
        expect(screen.queryByRole("dialog")).toBeNull();
    });

    it("aligns to the start unless asked to centre", () => {
        expect(renderOpen()).toHaveClass("text-start");
    });

    it("centres its text on request", () => {
        const dialog = renderOpen(undefined, "center");
        expect(dialog).toHaveClass("text-center");
        expect(dialog).not.toHaveClass("text-start");
    });

    it("stays open on Escape and backdrop press when the caller does not listen", () => {
        const dialog = renderOpen();
        pressEscape(dialog);
        pressBackdrop();
        expect(screen.getByRole("dialog")).toBeInTheDocument();
    });

    it("asks the caller to close on Escape", () => {
        const onOpenChange = vi.fn();
        pressEscape(renderOpen(onOpenChange));
        expect(onOpenChange).toHaveBeenCalledWith(false, expect.objectContaining({ reason: "escape-key" }));
    });

    it("asks the caller to close on a backdrop press", () => {
        const onOpenChange = vi.fn();
        renderOpen(onOpenChange);
        pressBackdrop();
        expect(onOpenChange).toHaveBeenCalledWith(false, expect.objectContaining({ reason: "outside-press" }));
    });
});
