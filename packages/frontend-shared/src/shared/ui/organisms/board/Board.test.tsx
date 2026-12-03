import { describe, expect, it } from "vitest";
import { render, screen, within } from "@testing-library/react";
import { Board, BoardColumn } from "./Board";

describe("Board", () => {
    it("is a region named by its label, holding a region per column", () => {
        render(
            <Board label="Hiring stages" columns={ 2 }>
                <BoardColumn title="Open">First card</BoardColumn>
                <BoardColumn title="Closed">Second card</BoardColumn>
            </Board>,
        );

        const board = screen.getByRole("region", { name: "Hiring stages" });
        expect(within(board).getByRole("region", { name: "Open" })).toHaveTextContent("First card");
        expect(within(board).getByRole("region", { name: "Closed" })).toHaveTextContent("Second card");
    });

    it("lays the columns out with the caller's ratio", () => {
        render(
            <Board label="Stages" columns={ [2, 1, 1] }>
                <BoardColumn title="Open">Card</BoardColumn>
            </Board>,
        );

        expect(screen.getByRole("region", { name: "Open" }).parentElement).toHaveStyle({
            gridTemplateColumns: "minmax(0,2fr) minmax(0,1fr) minmax(0,1fr)",
        });
    });

    it("overrides the inline tracks with one column below md", () => {
        render(
            <Board label="Stages" columns={ [2, 1, 1] }>
                <BoardColumn title="Open">Card</BoardColumn>
            </Board>,
        );

        // The important marker is what lets the class beat the inline style.
        expect(screen.getByRole("region", { name: "Open" }).parentElement).toHaveClass("max-md:grid-cols-1!");
    });

    it("applies className to the board region", () => {
        render(<Board label="Stages" columns={ 1 } className="min-w-0">Empty</Board>);

        expect(screen.getByRole("region", { name: "Stages" })).toHaveClass("min-w-0");
    });
});

describe("BoardColumn", () => {
    it("is named by its title alone, with a heading", () => {
        render(<BoardColumn title="Open" count="3 cards" lead="Waiting for a reply.">Card</BoardColumn>);

        expect(screen.getByRole("region", { name: "Open" })).toBeInTheDocument();
        expect(screen.getByRole("heading", { level: 2, name: "Open" })).toBeInTheDocument();
        expect(screen.getByText("Waiting for a reply.")).toBeInTheDocument();
        expect(screen.getByText("3 cards")).toBeInTheDocument();
    });

    it("shows a count of zero", () => {
        render(<BoardColumn title="Open" count={ 0 }>Card</BoardColumn>);

        expect(screen.getByText("0")).toBeInTheDocument();
    });

    it.each([undefined, null, false])("adds no count wrapper for %s", (count) => {
        const { container } = render(<BoardColumn title="Open" count={ count }>Card</BoardColumn>);

        expect(container.querySelector(".text-small")).toBeNull();
    });

    it("stacks the cards with the stack gap", () => {
        render(
            <BoardColumn title="Open">
                <p>First</p>
                <p>Second</p>
            </BoardColumn>,
        );

        const stack = screen.getByText("First").parentElement;
        expect(stack).toHaveClass("flex-col", "gap-stack");
        expect(screen.getByText("Second").parentElement).toBe(stack);
    });

    it("applies className to the column", () => {
        render(<BoardColumn title="Open" className="min-w-0">Card</BoardColumn>);

        expect(screen.getByRole("region", { name: "Open" })).toHaveClass("min-w-0");
    });
});
