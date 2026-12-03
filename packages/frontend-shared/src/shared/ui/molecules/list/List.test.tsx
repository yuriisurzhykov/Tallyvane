import { describe, expect, it } from "vitest";
import { render, screen, within } from "@testing-library/react";
import { List } from "./List";

describe("List", () => {
    it("renders a labelled ul with one li per child", () => {
        render(
            <List label="Applications">
                <span>First</span>
                <span>Second</span>
            </List>,
        );

        const list = screen.getByRole("list", { name: "Applications" });
        expect(list.tagName).toBe("UL");
        expect(within(list).getAllByRole("listitem")).toHaveLength(2);
    });

    it("drops null, false and undefined children without leaving empty items", () => {
        render(
            <List label="Rows">
                {null}
                <span>Kept</span>
                {false}
                {undefined}
            </List>,
        );

        expect(screen.getAllByRole("listitem")).toHaveLength(1);
        expect(screen.getByRole("listitem")).toHaveTextContent("Kept");
    });

    it("draws one bordered container with lines between rows by default", () => {
        render(
            <List label="Grouped">
                <span>A</span>
                <span>B</span>
            </List>,
        );

        const list = screen.getByRole("list", { name: "Grouped" });
        expect(list).toHaveClass("divide-y", "border", "rounded-card", "bg-surface-elevated");
        expect(screen.getAllByRole("listitem")[0]).not.toHaveClass("border");
    });

    it("gives each row its own card in the separate variant", () => {
        render(
            <List label="Separate" variant="separate">
                <span>A</span>
                <span>B</span>
            </List>,
        );

        const list = screen.getByRole("list", { name: "Separate" });
        expect(list).toHaveClass("gap-stack-tight");
        expect(list).not.toHaveClass("divide-y");
        for (const item of screen.getAllByRole("listitem")) {
            expect(item).toHaveClass("border", "rounded-card", "bg-surface-elevated");
        }
    });

    it("has no borders in the plain variant", () => {
        render(
            <List label="Plain" variant="plain">
                <span>A</span>
            </List>,
        );

        expect(screen.getByRole("list", { name: "Plain" })).toHaveClass("gap-inline");
        expect(screen.getByRole("listitem")).not.toHaveClass("border");
        expect(screen.getByRole("list", { name: "Plain" })).not.toHaveClass("border");
    });

    it("applies className to the ul only", () => {
        render(
            <List label="Layout" className="max-w-full">
                <span>A</span>
            </List>,
        );

        expect(screen.getByRole("list", { name: "Layout" })).toHaveClass("max-w-full");
        expect(screen.getByRole("listitem")).not.toHaveClass("max-w-full");
    });

    it("lets the caller set the space between separate rows", () => {
        render(
            <List variant="separate" gap="stack" label="Devices">
                <span>one</span>
            </List>,
        );

        const list = screen.getByRole("list", { name: "Devices" });
        expect(list).toHaveClass("gap-stack");
        expect(list).not.toHaveClass("gap-stack-tight");
    });
});
