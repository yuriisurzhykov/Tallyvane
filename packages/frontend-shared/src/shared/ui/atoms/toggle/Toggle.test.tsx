import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Toggle } from "./Toggle";

describe("Toggle", () => {
    it("is unpressed by default (uncontrolled)", () => {
        render(<Toggle>Table view</Toggle>);

        const toggle = screen.getByRole("button", { name: "Table view" });
        expect(toggle).toHaveAttribute("aria-pressed", "false");
        expect(toggle).not.toHaveAttribute("data-pressed");
    });

    it("becomes pressed after a real click, uncontrolled", () => {
        render(<Toggle>Table view</Toggle>);
        const toggle = screen.getByRole("button", { name: "Table view" });

        fireEvent.click(toggle);

        expect(toggle).toHaveAttribute("aria-pressed", "true");
        expect(toggle).toHaveAttribute("data-pressed");
        expect(toggle).toHaveClass("data-[pressed]:bg-interactive-primary-subtle");
    });

    it("starts pressed when defaultPressed is set", () => {
        render(<Toggle defaultPressed>Table view</Toggle>);
        expect(screen.getByRole("button", { name: "Table view" })).toHaveAttribute("aria-pressed", "true");
    });

    it("stays under caller control when pressed/onPressedChange are set, reporting the next value on click", () => {
        const onPressedChange = vi.fn();
        render(
            <Toggle pressed onPressedChange={onPressedChange}>
                Table view
            </Toggle>,
        );
        const toggle = screen.getByRole("button", { name: "Table view" });

        fireEvent.click(toggle);

        expect(onPressedChange).toHaveBeenCalledTimes(1);
        expect(onPressedChange.mock.calls[0]?.[0]).toBe(false);
        // Controlled: the DOM state does not change on its own since the
        // caller did not feed the new value back in.
        expect(toggle).toHaveAttribute("aria-pressed", "true");
    });

    it("marks itself data-disabled and ignores a click when disabled", () => {
        const onPressedChange = vi.fn();
        render(
            <Toggle disabled onPressedChange={onPressedChange}>
                Table view
            </Toggle>,
        );
        const toggle = screen.getByRole("button", { name: "Table view" });

        fireEvent.click(toggle);

        expect(toggle).toHaveAttribute("data-disabled");
        expect(onPressedChange).not.toHaveBeenCalled();
    });

    it("carries the focus-visible ring utility, required of every interactive component in this system", () => {
        render(<Toggle>Table view</Toggle>);
        expect(screen.getByRole("button", { name: "Table view" })).toHaveClass("focus-visible:focus-ring");
    });

    it("keeps the default size free of the large look and of any dot", () => {
        render(<Toggle>Table view</Toggle>);
        const toggle = screen.getByRole("button", { name: "Table view" });

        expect(toggle).toHaveClass("rounded-control");
        expect(toggle).not.toHaveClass("h-(--control-height-lg)");
        expect(toggle).not.toHaveClass("data-[pressed]:inset-ring");
        expect(toggle.querySelector("[aria-hidden]")).toBeNull();
    });

    it("draws the large size with its own height, corner and selected look", () => {
        render(<Toggle size="lg">Remote</Toggle>);
        const toggle = screen.getByRole("button", { name: "Remote" });

        expect(toggle).toHaveClass(
            "h-(--control-height-lg)",
            "rounded-control-large",
            "data-[pressed]:border-text-primary",
            "data-[pressed]:inset-ring",
            "data-[pressed]:inset-ring-text-primary",
            "data-[pressed]:bg-surface-inset",
        );
        expect(toggle).not.toHaveClass("rounded-control");
        expect(toggle).not.toHaveClass("data-[pressed]:bg-interactive-primary-subtle");
    });

    it("puts a hidden dot of the given tone before the label without changing the name", () => {
        render(<Toggle dotTone="success">Open</Toggle>);
        const dot = screen.getByRole("button", { name: "Open" }).firstElementChild;

        expect(dot).toHaveAttribute("aria-hidden", "true");
        expect(dot).toHaveClass("bg-status-success-text");
    });

    it.each(["md", "lg"] as const)("replaces the %s pressed fill with the tone's wash and text colour", (size) => {
        render(
            <Toggle size={size} tone="danger">
                No
            </Toggle>,
        );
        const toggle = screen.getByRole("button", { name: "No" });

        expect(toggle).toHaveClass("data-[pressed]:bg-status-danger-subtle", "data-[pressed]:text-status-danger-text");
        expect(toggle).not.toHaveClass("data-[pressed]:bg-interactive-primary-subtle");
        expect(toggle).not.toHaveClass("data-[pressed]:bg-surface-inset");
    });

    it("merges a caller-provided className with its own classes", () => {
        render(<Toggle className="mt-stack">Table view</Toggle>);
        const toggle = screen.getByRole("button", { name: "Table view" });

        expect(toggle).toHaveClass("rounded-control");
        expect(toggle).toHaveClass("mt-stack");
    });
});
