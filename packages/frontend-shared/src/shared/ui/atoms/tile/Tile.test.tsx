import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Tile, type TileSize } from "./Tile";

const SIZE_CLASS: Record<TileSize, string> = {
    sm: "h-(--control-height-sm)",
    md: "h-(--control-height-md)",
    lg: "h-(--ds-component-tile-size-lg)",
    xl: "h-(--control-height-lg)",
};

describe("Tile", () => {
    describe.each(Object.entries(SIZE_CLASS))('size "%s"', (size, expected) => {
        it(`is a box of "${ expected }"`, () => {
            render(<Tile size={ size as TileSize }>PR</Tile>);
            expect(screen.getByText("PR")).toHaveClass(expected);
        });
    });

    it("is a neutral square by default, and a strong circle when asked", () => {
        render(
            <>
                <Tile>AB</Tile>
                <Tile shape="circle" tone="strong">CD</Tile>
            </>,
        );
        expect(screen.getByText("AB")).toHaveClass("rounded-control", "bg-surface-inset");
        expect(screen.getByText("CD")).toHaveClass("rounded-pill", "bg-interactive-primary");
    });

    it("passes attributes through and renders as another element", () => {
        render(<Tile render={ <a href="/me"/> } aria-label="Account">ME</Tile>);
        expect(screen.getByRole("link", { name: "Account" })).toHaveAttribute("href", "/me");
    });
});
