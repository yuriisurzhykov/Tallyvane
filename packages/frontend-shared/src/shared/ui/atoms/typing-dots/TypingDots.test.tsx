import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { TypingDots } from "./TypingDots";

const dotsOf = (root: HTMLElement) => Array.from(root.children).slice(1) as HTMLElement[];

describe("TypingDots", () => {
    it("is announced as a status with its label", () => {
        render(<TypingDots label="Assistant is writing"/>);

        expect(screen.getByRole("status")).toHaveTextContent("Assistant is writing");
    });

    it("keeps the label out of sight but in the accessibility tree", () => {
        render(<TypingDots label="Assistant is writing"/>);

        expect(screen.getByText("Assistant is writing")).toHaveClass("sr-only");
    });

    it("draws three dots, each hidden from assistive tech", () => {
        render(<TypingDots label="Writing"/>);

        const dots = dotsOf(screen.getByRole("status"));
        expect(dots).toHaveLength(3);
        dots.forEach((dot) => expect(dot).toHaveAttribute("aria-hidden", "true"));
    });

    it("blinks every dot with the blink utility", () => {
        render(<TypingDots label="Writing"/>);

        dotsOf(screen.getByRole("status")).forEach((dot) => expect(dot).toHaveClass("animate-blink", "rounded-pill", "bg-current"));
    });

    it("staggers the dots by 0, 150 and 300 milliseconds", () => {
        render(<TypingDots label="Writing"/>);

        const delays = dotsOf(screen.getByRole("status")).map((dot) => dot.style.animationDelay);
        expect(delays).toEqual(["0ms", "150ms", "300ms"]);
    });

    it("takes layout classes on the root", () => {
        render(<TypingDots label="Writing" className="max-w-full"/>);

        expect(screen.getByRole("status")).toHaveClass("gap-inline-tight", "text-text-secondary", "max-w-full");
    });
});
