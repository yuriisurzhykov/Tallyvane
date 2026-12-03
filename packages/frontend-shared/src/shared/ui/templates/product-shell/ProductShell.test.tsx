import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { ProductShell } from "./ProductShell";

describe("ProductShell", () => {
    it("renders the brand, the content in a main landmark, and a skip link to it", () => {
        render(
            <ProductShell brand={<a href="/">tallyvane</a>} skipLinkLabel="Skip to content">
                <p>Hello</p>
            </ProductShell>,
        );

        expect(screen.getByRole("link", { name: "tallyvane" })).toBeInTheDocument();
        expect(screen.getByRole("main")).toHaveTextContent("Hello");
        expect(screen.getByRole("link", { name: "Skip to content" })).toHaveAttribute("href", "#main-content");
    });

    it("shows the back control, the actions and the dock only when given", () => {
        const { rerender } = render(
            <ProductShell brand="b" skipLinkLabel="s">
                x
            </ProductShell>,
        );
        expect(screen.queryByText("Back")).toBeNull();
        expect(screen.queryByText("Dock")).toBeNull();

        rerender(
            <ProductShell brand="b" back={<span>Back</span>} actions={<span>Acts</span>} dock={<span>Dock</span>} skipLinkLabel="s">
                x
            </ProductShell>,
        );
        expect(screen.getByText("Back")).toBeInTheDocument();
        expect(screen.getByText("Acts")).toBeInTheDocument();
        expect(screen.getByText("Dock")).toBeInTheDocument();
    });

    it("uses the wide column when asked", () => {
        render(
            <ProductShell brand="b" width="wide" skipLinkLabel="s">
                x
            </ProductShell>,
        );

        expect(screen.getByRole("main").className).toContain("--layout-column-wide-max-width");
    });

    it("keeps the reading column, uncentred, by default", () => {
        render(
            <ProductShell brand="b" skipLinkLabel="s">
                x
            </ProductShell>,
        );

        expect(screen.getByRole("main")).toHaveClass("max-w-(--layout-column-max-width)", "pb-section-gap");
        expect(screen.getByRole("main")).not.toHaveClass("justify-center");
    });

    it.each([
        ["product", "max-w-(--layout-product-max-width)"],
        ["product-wide", "max-w-(--layout-product-wide-max-width)"],
    ] as const)("caps the header and the content at the %s width", (width, widthClass) => {
        render(
            <ProductShell brand="b" width={width} skipLinkLabel="s">
                x
            </ProductShell>,
        );

        expect(screen.getByRole("main")).toHaveClass(widthClass);
        expect(screen.getByRole("banner")).toHaveClass(widthClass);
    });

    it("centres the content as one block when asked", () => {
        render(
            <ProductShell brand="b" centered skipLinkLabel="s">
                <p>First</p>
                <p>Second</p>
            </ProductShell>,
        );

        const main = screen.getByRole("main");
        expect(main).toHaveClass("flex", "flex-1", "flex-col", "justify-center");
        expect(main.children).toHaveLength(1);
        expect(main.firstElementChild).toHaveTextContent("FirstSecond");
    });

    it("pins an in-flow dock with a sticky wrapper by default", () => {
        render(
            <ProductShell brand="b" dock={<span>Dock</span>} skipLinkLabel="s">
                x
            </ProductShell>,
        );

        expect(screen.getByText("Dock").closest(".sticky")).not.toBeNull();
        expect(screen.getByRole("main")).toHaveClass("pb-section-gap");
    });

    it("leaves a floating dock unwrapped and keeps room for it below the content", () => {
        const { container } = render(
            <ProductShell brand="b" dock={<span>Dock</span>} dockPlacement="floating" skipLinkLabel="s">
                x
            </ProductShell>,
        );

        const main = screen.getByRole("main");
        expect(screen.getByText("Dock").parentElement).toBe(main.parentElement);
        expect(container.querySelector(".sticky")).toBeNull();
        expect(main).toHaveClass("pb-[calc(var(--control-height-lg)*3)]");
        expect(main).not.toHaveClass("pb-section-gap");
    });

    it("keeps no dock room when there is no dock", () => {
        render(
            <ProductShell brand="b" dockPlacement="floating" skipLinkLabel="s">
                x
            </ProductShell>,
        );

        expect(screen.getByRole("main")).toHaveClass("pb-section-gap");
    });
});
