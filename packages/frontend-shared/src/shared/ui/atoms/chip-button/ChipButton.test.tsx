import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { ChipButton } from "./ChipButton";

describe("ChipButton", () => {
    it("is a button that does not submit a form, drawn as a chip", () => {
        render(<ChipButton tone="info">Sent</ChipButton>);

        const button = screen.getByRole("button", { name: "Sent" });
        expect(button).toHaveAttribute("type", "button");
        expect(button).toHaveClass("bg-status-info-subtle");
    });

    it("reports a press, and not while disabled", () => {
        const onClick = vi.fn();
        render(
            <>
                <ChipButton tone="neutral" onClick={ onClick }>Sign out</ChipButton>
                <ChipButton tone="neutral" onClick={ onClick } disabled>Gone</ChipButton>
            </>,
        );

        fireEvent.click(screen.getByRole("button", { name: "Sign out" }));
        fireEvent.click(screen.getByRole("button", { name: "Gone" }));

        expect(onClick).toHaveBeenCalledTimes(1);
    });

    it("shows its trailing hint and takes an explicit name", () => {
        render(
            <ChipButton tone="neutral" aria-label="Change status" trailingIcon={ <span data-testid="hint"/> }>
                Draft
            </ChipButton>,
        );

        expect(screen.getByRole("button", { name: "Change status" })).toContainElement(screen.getByTestId("hint"));
    });
});
