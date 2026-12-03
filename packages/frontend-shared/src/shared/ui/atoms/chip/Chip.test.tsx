import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Chip, type ChipTone } from "./Chip";

const WASH: Record<ChipTone, string> = {
    neutral: "bg-surface-inset",
    info: "bg-status-info-subtle",
    attention: "bg-status-attention-subtle",
    success: "bg-status-success-subtle",
    danger: "bg-status-danger-subtle",
    dormant: "bg-status-dormant-subtle",
};

describe("Chip", () => {
    describe.each(Object.entries(WASH))('tone "%s"', (tone, expected) => {
        it(`washes with "${ expected }"`, () => {
            render(<Chip tone={ tone as ChipTone }>Sent</Chip>);
            expect(screen.getByText("Sent")).toHaveClass(expected);
        });
    });

    it("adds an edge to the wash when outlined, and a fill when solid", () => {
        render(
            <>
                <Chip tone="info" treatment="outline">Edge</Chip>
                <Chip tone="info" treatment="solid">Fill</Chip>
            </>,
        );
        expect(screen.getByText("Edge")).toHaveClass("border", "border-status-info", "bg-status-info-subtle");
        expect(screen.getByText("Fill")).toHaveClass("bg-status-info", "text-text-on-solid");
    });

    it("takes the shared width when asked, and draws a decorative dot", () => {
        render(<Chip tone="success" fixedWidth dot>Offer</Chip>);

        const chip = screen.getByText("Offer");
        expect(chip).toHaveClass("w-(--ds-component-status-badge-fixed-width)");
        expect(chip.querySelector("[aria-hidden='true']")).not.toBeNull();
    });

    it("renders as another element through render", () => {
        render(<Chip tone="neutral" render={ <a href="/status"/> }>Draft</Chip>);
        expect(screen.getByRole("link", { name: "Draft" })).toHaveAttribute("href", "/status");
    });
});
