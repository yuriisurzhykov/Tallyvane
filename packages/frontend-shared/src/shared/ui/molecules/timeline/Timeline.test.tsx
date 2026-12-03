import { describe, expect, it } from "vitest";
import { render, screen, within } from "@testing-library/react";
import { Timeline, type TimelineItem } from "./Timeline";

const ITEMS: readonly TimelineItem[] = [
    { id: "applied", date: "Mar 2, 2026", title: "Applied", note: "Sent through the careers page", tone: "info" },
    { id: "screen", date: "Mar 9, 2026", title: "Recruiter screen", tone: "attention", current: true },
    { id: "offer", date: "Mar 20, 2026", title: "Offer", tone: "success" },
];

const CONNECTOR = '[class*="timeline-connector-width"]';

describe("Timeline", () => {
    it("names the list and renders one item per event in order", () => {
        render(<Timeline label="History of Acme" items={ ITEMS }/>);

        const list = screen.getByRole("list", { name: "History of Acme" });
        const entries = within(list).getAllByRole("listitem");
        expect(entries.map((entry) => entry.textContent)).toEqual([
            "Mar 2, 2026AppliedSent through the careers page",
            "Mar 9, 2026Recruiter screen",
            "Mar 20, 2026Offer",
        ]);
    });

    it("marks only the current item as the step", () => {
        render(<Timeline label="History" items={ ITEMS }/>);

        const entries = screen.getAllByRole("listitem");
        expect(entries[1]).toHaveAttribute("aria-current", "step");
        expect(entries[0]).not.toHaveAttribute("aria-current");
        expect(entries[2]).not.toHaveAttribute("aria-current");
    });

    it("draws the title in primary text when current and in secondary text otherwise", () => {
        render(<Timeline label="History" items={ ITEMS }/>);

        expect(screen.getByText("Recruiter screen")).toHaveClass("text-text-primary");
        expect(screen.getByText("Applied")).toHaveClass("text-text-secondary");
        expect(screen.getByText("Applied")).not.toHaveClass("text-text-primary");
    });

    it("renders the date as a muted caption and the note as small secondary text", () => {
        render(<Timeline label="History" items={ ITEMS }/>);

        expect(screen.getByText("Mar 2, 2026")).toHaveClass("text-caption", "text-text-muted");
        expect(screen.getByText("Sent through the careers page")).toHaveClass("text-small", "text-text-secondary");
    });

    it("omits the note element when an item has no note", () => {
        const { container } = render(<Timeline label="History" items={ [{ id: "bare", date: "Mar 9, 2026", title: "Screen" }] }/>);

        expect(container.querySelectorAll(".text-small")).toHaveLength(0);
    });

    it("gives each dot the tone of its item, and neutral when none is set", () => {
        render(
            <Timeline
                label="History"
                items={ [
                    { id: "a", date: "d", title: "Toned", tone: "danger" },
                    { id: "b", date: "d", title: "Plain" },
                ] }
            />,
        );

        const [toned, plain] = screen.getAllByRole("listitem");
        expect(toned?.querySelector(".size-inline")).toHaveClass("bg-status-danger-text");
        expect(plain?.querySelector(".size-inline")).toHaveClass("bg-text-muted");
    });

    it("draws a connector between items but not after the last one", () => {
        const { container } = render(<Timeline label="History" items={ ITEMS }/>);

        expect(container.querySelectorAll(CONNECTOR)).toHaveLength(ITEMS.length - 1);
        const [, , last] = screen.getAllByRole("listitem");
        expect(last?.querySelector(CONNECTOR)).toBeNull();
    });

    it("hides each item's gutter of dot and connector from assistive technology", () => {
        render(<Timeline label="History" items={ ITEMS }/>);

        for (const entry of screen.getAllByRole("listitem")) {
            expect(entry.firstElementChild).toHaveAttribute("aria-hidden", "true");
        }
    });

    it("appends a caller className to the list without dropping its own classes", () => {
        render(<Timeline label="History" items={ ITEMS } className="max-w-full"/>);

        const list = screen.getByRole("list", { name: "History" });
        expect(list).toHaveClass("max-w-full", "list-none", "flex-col");
    });
});
