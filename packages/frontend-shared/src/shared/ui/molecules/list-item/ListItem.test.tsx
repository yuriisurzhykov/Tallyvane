import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { ListItem } from "./ListItem";

describe("ListItem", () => {
    it("is plain content in a div when nothing is rendered over it", () => {
        const { container } = render(<ListItem title="Laptop" subtitle="Lisbon" meta="Today" leading={ <span>L</span> }/>);

        const root = container.firstElementChild;
        expect(root?.tagName).toBe("DIV");
        expect(root).toHaveTextContent("LLaptopLisbonToday");
        expect(screen.queryByRole("button")).toBeNull();
        expect(screen.queryByRole("link")).toBeNull();
        expect(container.querySelector("[aria-current]")).toBeNull();
        expect(root?.firstElementChild?.firstElementChild).not.toHaveClass("hover:bg-surface-row-hover");
    });

    it("makes the main area the link, with actions and panel outside it", () => {
        render(
            <ListItem
                title="Designer"
                meta="2 May"
                render={ <a href="/applications/1"/> }
                actions={ <button type="button">Archive</button> }
                panel={ <button type="button">Interview</button> }
            />,
        );

        const link = screen.getByRole("link", { name: /Designer/ });
        expect(link).toHaveAttribute("href", "/applications/1");
        expect(link).toHaveTextContent("Designer2 May");
        expect(link).toHaveClass("hover:bg-surface-row-hover", "focus-visible:focus-ring");
        expect(link).not.toContainElement(screen.getByRole("button", { name: "Archive" }));
        expect(link).not.toContainElement(screen.getByRole("button", { name: "Interview" }));
    });

    it("presses the main area and an action separately", () => {
        const onOpen = vi.fn();
        const onRemove = vi.fn();
        render(
            <ListItem
                title="Resume"
                render={ <button type="button" onClick={ onOpen }/> }
                actions={ <button type="button" onClick={ onRemove }>Remove</button> }
            />,
        );

        fireEvent.click(screen.getByRole("button", { name: "Remove" }));
        expect(onOpen).not.toHaveBeenCalled();

        fireEvent.click(screen.getByRole("button", { name: "Resume" }));
        expect(onOpen).toHaveBeenCalledTimes(1);
        expect(onRemove).toHaveBeenCalledTimes(1);
    });

    it("keeps block elements out of a button", () => {
        render(<ListItem title="Phone" subtitle="Porto" meta="Now" leading={ <span>P</span> } render={ <button type="button"/> }/>);

        expect(screen.getByRole("button").querySelector("div, p")).toBeNull();
    });

    it("marks a selected main area as current and drops its hover fill", () => {
        render(<ListItem title="Session" render={ <button type="button"/> } selected/>);

        const main = screen.getByRole("button", { name: "Session" });
        expect(main).toHaveAttribute("aria-current", "true");
        expect(main).toHaveClass("bg-surface-selected");
        expect(main).not.toHaveClass("hover:bg-surface-row-hover");
    });

    it("draws no wrapper for slots a condition left out", () => {
        const { container } = render(<ListItem title="File" subtitle={ false } meta={ null } actions={ false } panel={ false }/>);

        // Root, row, main area, text column, title.
        expect(container.querySelectorAll("*")).toHaveLength(5);
    });

    it("keeps a zero, which React does draw", () => {
        render(<ListItem title="Replies" meta={ 0 }/>);

        expect(screen.getByText("0")).toBeInTheDocument();
    });

    it("puts the text on one truncated line when slim", () => {
        render(<ListItem title="Viewed" subtitle="Yesterday" density="slim"/>);

        const text = screen.getByText("Viewed").parentElement;
        expect(text).toHaveClass("flex-row");
        expect(screen.getByText("Viewed")).toHaveClass("truncate");
        expect(text?.parentElement).toHaveClass("py-inline-tight");
    });

    it("puts caller content straight into a plain block, with the actions level with its top", () => {
        render(
            <ListItem
                content={ <div data-testid="body"><button type="button">Rename</button></div> }
                actions={ <button type="button">Sign out</button> }
            />,
        );

        const main = screen.getByTestId("body").parentElement;
        expect(main?.tagName).toBe("DIV");
        expect(main).toHaveClass("flex-1", "min-w-0", "py-stack");
        expect(main?.closest("span, button, a")).toBeNull();
        expect(main).not.toContainElement(screen.getByRole("button", { name: "Sign out" }));
        expect(main?.parentElement).toHaveClass("items-start", "flex-wrap");
        expect(screen.getByRole("button", { name: "Sign out" }).parentElement).toHaveClass("py-stack");
    });

    it("stacks the main area as a tile", () => {
        render(<ListItem title="Letter" orientation="tile" render={ <button type="button"/> } className="w-full"/>);

        const main = screen.getByRole("button", { name: "Letter" });
        expect(main).toHaveClass("flex-col");
        expect(main.parentElement?.parentElement).toHaveClass("w-full");
    });
});
