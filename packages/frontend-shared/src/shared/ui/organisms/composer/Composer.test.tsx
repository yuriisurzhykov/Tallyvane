import { useState } from "react";
import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Composer } from "./Composer";

function setup(value: string, busy = false) {
    const onSubmit = vi.fn();
    const onChange = vi.fn();
    render(
        <Composer
            label="What's new"
            placeholder="Tell me"
            value={value}
            onChange={onChange}
            onSubmit={onSubmit}
            submitLabel="Send"
            busy={busy}
        />,
    );
    return { onSubmit, onChange };
}

describe("Composer", () => {
    it("reports what is typed", () => {
        const { onChange } = setup("");

        fireEvent.change(screen.getByLabelText("What's new"), { target: { value: "hi" } });

        expect(onChange).toHaveBeenCalledWith("hi");
    });

    it("sends on Enter and not on Shift+Enter", () => {
        const { onSubmit } = setup("hello");
        const field = screen.getByLabelText("What's new");

        fireEvent.keyDown(field, { key: "Enter", shiftKey: true });
        expect(onSubmit).not.toHaveBeenCalled();

        fireEvent.keyDown(field, { key: "Enter" });
        expect(onSubmit).toHaveBeenCalledTimes(1);
    });

    it("sends nothing while empty or busy, and disables the button", () => {
        const empty = setup("   ");
        fireEvent.keyDown(screen.getByLabelText("What's new"), { key: "Enter" });
        expect(empty.onSubmit).not.toHaveBeenCalled();
        expect(screen.getByRole("button", { name: "Send" })).toBeDisabled();
    });

    it("does not send again while a send is under way", () => {
        const busy = setup("hello", true);
        fireEvent.keyDown(screen.getByLabelText("What's new"), { key: "Enter" });
        expect(busy.onSubmit).not.toHaveBeenCalled();
    });
});

describe("Composer recalling sent messages", () => {
    function Recalling({ sentMessages }: { readonly sentMessages: readonly string[] }) {
        const [value, setValue] = useState("");
        return (
            <Composer
                label="Message"
                placeholder="Write"
                submitLabel="Send"
                value={value}
                onChange={setValue}
                onSubmit={vi.fn()}
                sentMessages={sentMessages}
            />
        );
    }

    function setupRecall(sentMessages: readonly string[] = ["first", "second"]) {
        render(<Recalling sentMessages={sentMessages} />);
        const field = screen.getByLabelText<HTMLTextAreaElement>("Message");
        const press = (key: string, extra: object = {}) => fireEvent.keyDown(field, { key, ...extra });
        const type = (text: string) => fireEvent.change(field, { target: { value: text } });
        return { field, press, type };
    }

    it("walks back to the oldest on ArrowUp and forward to an empty field on ArrowDown", () => {
        const { field, press } = setupRecall();

        press("ArrowUp");
        expect(field).toHaveValue("second");
        press("ArrowUp");
        expect(field).toHaveValue("first");
        press("ArrowUp");
        expect(field).toHaveValue("first");
        press("ArrowDown");
        expect(field).toHaveValue("second");
        press("ArrowDown");
        expect(field).toHaveValue("");
    });

    it("never replaces words the person typed or edited", () => {
        const { field, press, type } = setupRecall();

        type("draft");
        press("ArrowUp");
        expect(field).toHaveValue("draft");

        type("");
        press("ArrowUp");
        type("second, changed");
        press("ArrowUp");
        expect(field).toHaveValue("second, changed");
    });

    it("leaves the arrows to the cursor once it has moved, or with a modifier held", () => {
        const { field, press } = setupRecall();

        press("ArrowUp", { shiftKey: true });
        expect(field).toHaveValue("");

        press("ArrowUp");
        field.setSelectionRange(0, 0);
        press("ArrowUp");
        expect(field).toHaveValue("second");
    });

    it("does nothing when nothing has been sent", () => {
        const { field, press } = setupRecall([]);

        press("ArrowUp");

        expect(field).toHaveValue("");
    });
});

describe("Composer shape", () => {
    it("rounds its buttons with the pill", () => {
        setup("hello");

        expect(screen.getByRole("button", { name: "Send" })).toHaveClass("rounded-pill");
    });

    it("keeps a fixed corner radius, so a tall field does not turn into a bubble", () => {
        setup("hello");
        const frame = screen.getByLabelText("What's new").closest("form");

        expect(frame).toHaveClass("rounded-[calc(var(--control-height-lg)/2)]");
        expect(frame).not.toHaveClass("rounded-pill");
    });
});

describe("Composer text mode buttons", () => {
    const base = { label: "Message", placeholder: "Write", submitLabel: "Send" } as const;

    it("shows only send when no attach or voice handler is given", () => {
        render(<Composer {...base} value="" onChange={vi.fn()} onSubmit={vi.fn()} />);

        expect(screen.getAllByRole("button")).toHaveLength(1);
    });

    it("puts attach before the field and voice after it, and neither one sends", () => {
        const onSubmit = vi.fn();
        const onAttach = vi.fn();
        const onVoice = vi.fn();
        render(
            <Composer
                {...base}
                value="hello"
                onChange={vi.fn()}
                onSubmit={onSubmit}
                onAttach={onAttach}
                attachLabel="Attach"
                onVoice={onVoice}
                voiceLabel="Record"
            />,
        );
        const field = screen.getByLabelText("Message");
        const attach = screen.getByRole("button", { name: "Attach" });
        const voice = screen.getByRole("button", { name: "Record" });

        expect(attach.compareDocumentPosition(field)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
        expect(field.compareDocumentPosition(voice)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
        fireEvent.click(attach);
        fireEvent.click(voice);

        expect(onAttach).toHaveBeenCalledTimes(1);
        expect(onVoice).toHaveBeenCalledTimes(1);
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("sends from the send button", () => {
        const onSubmit = vi.fn();
        render(<Composer {...base} value="hello" onChange={vi.fn()} onSubmit={onSubmit} />);

        fireEvent.click(screen.getByRole("button", { name: "Send" }));

        expect(onSubmit).toHaveBeenCalledTimes(1);
    });
});

describe("Composer voice mode", () => {
    function setupVoice(busy = false) {
        const onSubmit = vi.fn();
        const onCancel = vi.fn();
        render(
            <Composer
                mode="voice"
                levels={[0.2, 0.9, 0.5]}
                waveformLabel="Recording"
                elapsed="0:07"
                cancelLabel="Discard"
                onCancel={onCancel}
                submitLabel="Send"
                onSubmit={onSubmit}
                busy={busy}
            />,
        );
        return { onSubmit, onCancel };
    }

    it("shows the caller's levels and time in place of the field", () => {
        setupVoice();

        expect(screen.getByRole("img", { name: "Recording" }).children).toHaveLength(3);
        expect(screen.getByText("0:07")).toBeInTheDocument();
        expect(screen.queryByRole("textbox")).not.toBeInTheDocument();
    });

    it("cancels without sending, and sends from the send button", () => {
        const { onSubmit, onCancel } = setupVoice();

        fireEvent.click(screen.getByRole("button", { name: "Discard" }));
        expect(onCancel).toHaveBeenCalledTimes(1);
        expect(onSubmit).not.toHaveBeenCalled();

        fireEvent.click(screen.getByRole("button", { name: "Send" }));
        expect(onSubmit).toHaveBeenCalledTimes(1);
    });

    it("cannot send while busy", () => {
        setupVoice(true);

        expect(screen.getByRole("button", { name: "Send" })).toBeDisabled();
    });
});

describe("Composer file mode", () => {
    const resume = new File(["text"], "resume.pdf", { type: "application/pdf" });

    function setupFile(file: File | null, busy = false) {
        const onSubmit = vi.fn();
        const onCancel = vi.fn();
        const onFileChange = vi.fn();
        const { container } = render(
            <Composer
                mode="file"
                file={file}
                onFileChange={onFileChange}
                dropLabel="Drop a file"
                browseLabel="Browse"
                clearLabel="Remove file"
                accept=".pdf"
                cancelLabel="Close"
                onCancel={onCancel}
                submitLabel="Send"
                onSubmit={onSubmit}
                busy={busy}
            />,
        );
        const input = container.querySelector<HTMLInputElement>("input[type=file]");
        if (!input) throw new Error("no file input");
        return { onSubmit, onCancel, onFileChange, input };
    }

    it("cannot send until the caller holds a file, and reports a pick without keeping it", () => {
        const { onFileChange, input } = setupFile(null);

        fireEvent.change(input, { target: { files: [resume] } });

        expect(input).toHaveAttribute("accept", ".pdf");
        expect(onFileChange).toHaveBeenCalledWith(resume);
        expect(screen.queryByText("resume.pdf")).not.toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Send" })).toBeDisabled();
    });

    it("sends the caller's file", () => {
        const { onSubmit } = setupFile(resume);

        expect(screen.getByText("resume.pdf")).toBeInTheDocument();
        fireEvent.click(screen.getByRole("button", { name: "Send" }));

        expect(onSubmit).toHaveBeenCalledTimes(1);
    });

    it("does not send when browsing or cancelling", () => {
        const { onSubmit, onCancel } = setupFile(null);

        fireEvent.click(screen.getByRole("button", { name: "Browse" }));
        fireEvent.click(screen.getByRole("button", { name: "Close" }));

        expect(onCancel).toHaveBeenCalledTimes(1);
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("clears the file without sending it", () => {
        const { onSubmit, onFileChange } = setupFile(resume);

        fireEvent.click(screen.getByRole("button", { name: "Remove file" }));

        expect(onFileChange).toHaveBeenCalledWith(null);
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("cannot send while busy", () => {
        setupFile(resume, true);

        expect(screen.getByRole("button", { name: "Send" })).toBeDisabled();
    });
});
