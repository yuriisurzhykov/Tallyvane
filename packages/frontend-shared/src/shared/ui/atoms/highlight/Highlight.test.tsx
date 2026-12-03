import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Highlight, type HighlightCategory } from "./Highlight";

const CATEGORIES: readonly HighlightCategory[] = ["place", "project", "tech", "result", "mentor", "docs"];

describe("Highlight", () => {
    it("is plain marked text when nothing can be pressed", () => {
        render(<p>Built in <Highlight category="place">Lisbon</Highlight> last year.</p>);

        expect(screen.getByText("Lisbon").tagName).toBe("MARK");
        expect(screen.queryByRole("button")).toBeNull();
    });

    it("holds a real button inside the mark when it has onClick", () => {
        const onClick = vi.fn();
        render(<Highlight category="tech" onClick={ onClick }>React</Highlight>);

        const button = screen.getByRole("button", { name: "React" });
        expect(button).toHaveAttribute("type", "button");
        expect(button.parentElement?.tagName).toBe("MARK");

        fireEvent.click(button);
        expect(onClick).toHaveBeenCalledTimes(1);
    });

    it("reports pressed state only when it is given", () => {
        const onClick = vi.fn();
        const { rerender } = render(<Highlight category="docs" onClick={ onClick }>Specs</Highlight>);
        expect(screen.getByRole("button", { name: "Specs" })).not.toHaveAttribute("aria-pressed");

        rerender(<Highlight category="docs" active={ true } onClick={ onClick }>Specs</Highlight>);
        expect(screen.getByRole("button", { name: "Specs" })).toHaveAttribute("aria-pressed", "true");

        rerender(<Highlight category="docs" active={ false } onClick={ onClick }>Specs</Highlight>);
        expect(screen.getByRole("button", { name: "Specs" })).toHaveAttribute("aria-pressed", "false");
    });

    it("draws the idle colour with an underline in the category's text colour", () => {
        render(<Highlight category="tech">React</Highlight>);

        const mark = screen.getByText("React");
        expect(mark).toHaveClass("bg-category-tech", "text-text-primary", "border-b-2", "border-category-tech-text");
        expect(mark).not.toHaveClass("bg-category-tech-text");
    });

    it("draws the active colour without the underline", () => {
        render(<Highlight category="tech" active={ true }>React</Highlight>);

        const mark = screen.getByText("React");
        expect(mark).toHaveClass("bg-category-tech-text", "text-text-on-accent");
        expect(mark).not.toHaveClass("border-b-2");
    });

    it.each(CATEGORIES)("gives %s its own colour classes, idle and active", (category) => {
        const { unmount } = render(<Highlight category={ category }>idle</Highlight>);
        expect(screen.getByText("idle")).toHaveClass(`bg-category-${category}`, `border-category-${category}-text`);
        unmount();

        render(<Highlight category={ category } active={ true }>active</Highlight>);
        expect(screen.getByText("active")).toHaveClass(`bg-category-${category}-text`);
    });

    it("applies layout classes to the mark", () => {
        render(<Highlight category="result" className="max-w-full">Shipped</Highlight>);

        expect(screen.getByText("Shipped")).toHaveClass("max-w-full", "rounded-chip", "box-decoration-clone");
    });
});
