import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { PageHeader } from "./PageHeader";

describe("PageHeader", () => {
    it("gives the title to the page's only h1, inside a header", () => {
        render(<PageHeader title="Saved jobs"/>);

        const heading = screen.getByRole("heading", { level: 1, name: "Saved jobs" });
        expect(heading.closest("header")).not.toBeNull();
        expect(screen.getAllByRole("heading")).toHaveLength(1);
    });

    it("shows the eyebrow only when one is given", () => {
        const { rerender } = render(<PageHeader title="Saved jobs"/>);
        expect(screen.queryByText("Search")).not.toBeInTheDocument();

        rerender(<PageHeader title="Saved jobs" eyebrow="Search"/>);
        expect(screen.getByText("Search")).toBeInTheDocument();
    });

    it("shows the subtitle only when one is given", () => {
        const { rerender } = render(<PageHeader title="Saved jobs"/>);
        expect(screen.queryByText("Roles to come back to.")).not.toBeInTheDocument();

        rerender(<PageHeader title="Saved jobs" subtitle="Roles to come back to."/>);
        expect(screen.getByText("Roles to come back to.")).toBeInTheDocument();
    });

    it("renders back before the title and action after it", () => {
        render(
            <PageHeader
                title="Senior engineer"
                back={ <button type="button" aria-label="Back">back</button> }
                action={ <button type="button" aria-label="Share">share</button> }
            />,
        );

        const back = screen.getByRole("button", { name: "Back" });
        const heading = screen.getByRole("heading", { level: 1 });
        const action = screen.getByRole("button", { name: "Share" });

        expect(back.compareDocumentPosition(heading) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
        expect(heading.compareDocumentPosition(action) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });

    it("centres the text column only when asked", () => {
        const { rerender } = render(<PageHeader title="Profile"/>);
        expect(screen.getByRole("heading", { level: 1 }).parentElement).not.toHaveClass("text-center");

        rerender(<PageHeader title="Profile" align="center"/>);
        expect(screen.getByRole("heading", { level: 1 }).parentElement).toHaveClass("text-center");
    });
});
