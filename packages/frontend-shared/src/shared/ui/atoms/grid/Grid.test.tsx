import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Grid, type GridColumns, type GridProps, type SpacingRole } from "./Grid";

describe("Grid", () => {
    it("renders as a grid with the requested column count", () => {
        render(
            <Grid columns={3} gap="stack">
                <p>Cell</p>
            </Grid>,
        );

        const grid = screen.getByText("Cell").parentElement;
        expect(grid).toHaveClass("grid");
        expect(grid).toHaveStyle({ gridTemplateColumns: "repeat(3, minmax(0, 1fr))" });
    });

    it("renders a ratio as one fractional track per entry", () => {
        render(
            <Grid columns={[2, 1, 1]} gap="stack">
                <p>Cell</p>
            </Grid>,
        );

        expect(screen.getByText("Cell").parentElement).toHaveStyle({
            gridTemplateColumns: "minmax(0,2fr) minmax(0,1fr) minmax(0,1fr)",
        });
    });

    it("keeps a single-entry ratio distinct from the count form", () => {
        render(
            <Grid columns={[1]} gap="stack">
                <p>Cell</p>
            </Grid>,
        );

        expect(screen.getByText("Cell").parentElement).toHaveStyle({ gridTemplateColumns: "minmax(0,1fr)" });
    });

    it("rejects an empty ratio at the type level", () => {
        // @ts-expect-error an empty array is not a column ratio
        const props: GridProps = { columns: [], gap: "stack", children: null };
        expect(props.columns).toEqual([]);
    });

    it("rejects a plain number array, which may be empty, at the type level", () => {
        const ratios: number[] = [2, 1];
        // @ts-expect-error a mutable number[] may be empty, so it is not a column ratio
        const columns: GridColumns = ratios;
        expect(columns).toEqual([2, 1]);
    });

    const gapCases: [SpacingRole, string][] = [
        ["inline-tight", "gap-inline-tight"],
        ["inline", "gap-inline"],
        ["stack-tight", "gap-stack-tight"],
        ["stack", "gap-stack"],
        ["group-gap", "gap-group-gap"],
        ["section-gap", "gap-section-gap"],
    ];

    it.each(gapCases)("applies the %s role as the %s class", (gap, expectedClass) => {
        render(
            <Grid columns={2} gap={gap}>
                <p>Cell</p>
            </Grid>,
        );

        expect(screen.getByText("Cell").parentElement).toHaveClass(expectedClass);
    });

    it("renders its children", () => {
        render(
            <Grid columns={2} gap="stack">
                <p>First</p>
                <p>Second</p>
            </Grid>,
        );

        expect(screen.getByText("First")).toBeInTheDocument();
        expect(screen.getByText("Second")).toBeInTheDocument();
    });

    it("appends a caller-supplied className", () => {
        render(
            <Grid columns={2} gap="stack" className="p-screen-padding">
                <p>Cell</p>
            </Grid>,
        );

        expect(screen.getByText("Cell").parentElement).toHaveClass("p-screen-padding");
    });
});
