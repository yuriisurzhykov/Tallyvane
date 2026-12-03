import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Dock } from "./Dock";

describe("Dock", () => {
    it("is a named region pinned to the bottom centre above the page", () => {
        render(
            <Dock label="Main actions">
                <span>Save</span>
            </Dock>,
        );

        const region = screen.getByRole("region", { name: "Main actions" });
        expect(region.tagName).toBe("SECTION");
        expect(region).toHaveClass("fixed", "bottom-section-gap", "left-1/2", "-translate-x-1/2", "z-fab");
        expect(region).toHaveClass("max-w-(--layout-column-max-width)");
    });

    it("draws the bar's surface with its border, fill, corner, padding and shadow", () => {
        render(
            <Dock label="Main actions">
                <span>Save</span>
            </Dock>,
        );

        const surface = screen.getByRole("region", { name: "Main actions" }).firstElementChild;
        expect(surface).toHaveClass("rounded-surface", "border", "border-border-default", "bg-surface-elevated", "p-stack", "shadow-elevation2");
    });

    it("shares the actions in three equal columns by default", () => {
        render(
            <Dock label="Main actions">
                <span>Save</span>
            </Dock>,
        );

        const grid = screen.getByText("Save").parentElement;
        expect(grid).toHaveClass("grid", "gap-stack");
        expect(grid).toHaveStyle({ gridTemplateColumns: "repeat(3, minmax(0, 1fr))" });
    });

    it("uses the column count it is given", () => {
        render(
            <Dock label="Main actions" columns={1}>
                <span>Save</span>
            </Dock>,
        );

        expect(screen.getByText("Save").parentElement).toHaveStyle({ gridTemplateColumns: "repeat(1, minmax(0, 1fr))" });
    });

    it("draws the title as a centred bodyStrong line outside the action grid", () => {
        render(
            <Dock label="Main actions" title="Next step" columns={2}>
                <span>Save</span>
            </Dock>,
        );

        const title = screen.getByText("Next step");
        expect(title).toHaveClass("text-body-strong", "text-center");
        expect(title.parentElement).not.toHaveClass("grid");
        expect(title.nextElementSibling).toHaveClass("grid");
    });

    it("draws the above area over the actions, and only when given", () => {
        render(
            <Dock label="Main actions" above={<span>Details</span>}>
                <span>Save</span>
            </Dock>,
        );

        const aboveWrapper = screen.getByText("Details").parentElement;
        expect(aboveWrapper?.nextElementSibling).toHaveClass("grid");
    });

    it("renders only the action grid when there is no title and no above area", () => {
        render(
            <Dock label="Main actions">
                <span>Save</span>
            </Dock>,
        );

        const surface = screen.getByRole("region", { name: "Main actions" }).firstElementChild;
        expect(surface?.children).toHaveLength(1);
        expect(surface?.firstElementChild).toHaveClass("grid");
    });

    it("adds the layout class it is given to the region", () => {
        render(
            <Dock label="Main actions" className="custom-layout">
                <span>Save</span>
            </Dock>,
        );

        expect(screen.getByRole("region", { name: "Main actions" })).toHaveClass("custom-layout", "fixed");
    });
});
