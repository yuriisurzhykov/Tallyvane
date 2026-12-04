import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { AuthLayout } from "./AuthLayout";

const LINKS = [
    { href: "/privacy", label: "Privacy" },
    { href: "/terms", label: "Terms" },
] as const;

describe("AuthLayout", () => {
    it("makes the title the page's one level-1 heading", () => {
        render(
            <AuthLayout brand={<span>Brand</span>} title="Sign in">
                <p>Form</p>
            </AuthLayout>,
        );

        expect(screen.getAllByRole("heading")).toHaveLength(1);
        expect(screen.getByRole("heading", { level: 1, name: "Sign in" })).toBeInTheDocument();
    });

    it("puts the brand, the heading, the children and the links in reading order", () => {
        render(
            <AuthLayout brand={<span>Brand</span>} badge={<span>Badge</span>} title="Sign in" lead="One line" footerLinks={LINKS}>
                <p>Form</p>
            </AuthLayout>,
        );

        const inOrder = [
            screen.getByText("Brand"),
            screen.getByText("Badge"),
            screen.getByRole("heading"),
            screen.getByText("One line"),
            screen.getByText("Form"),
            screen.getByRole("link", { name: "Privacy" }),
        ];
        inOrder.slice(1).forEach((later, index) => {
            expect(inOrder[index]?.compareDocumentPosition(later)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
        });
    });

    it("sets the badge in the brand's row", () => {
        render(
            <AuthLayout brand={<span>Brand</span>} badge={<span>Badge</span>} title="Sign in">
                <p>Form</p>
            </AuthLayout>,
        );

        expect(screen.getByText("Badge").parentElement).toBe(screen.getByText("Brand").parentElement);
        expect(screen.getByText("Brand").parentElement).toHaveClass("flex-row");
    });

    it("renders each footer link with its own address", () => {
        render(
            <AuthLayout brand={null} title="Sign in" footerLinks={LINKS}>
                <p>Form</p>
            </AuthLayout>,
        );

        expect(screen.getByRole("link", { name: "Privacy" })).toHaveAttribute("href", "/privacy");
        expect(screen.getByRole("link", { name: "Terms" })).toHaveAttribute("href", "/terms");
        expect(screen.getByRole("link", { name: "Terms" })).toHaveClass("text-small");
    });

    it("makes the links a named navigation only when a label is given", () => {
        const { rerender } = render(
            <AuthLayout brand={null} title="Sign in" footerLinks={LINKS}>
                <p>Form</p>
            </AuthLayout>,
        );
        expect(screen.queryByRole("navigation")).not.toBeInTheDocument();

        rerender(
            <AuthLayout brand={null} title="Sign in" footerLinks={LINKS} footerLabel="Legal">
                <p>Form</p>
            </AuthLayout>,
        );
        expect(screen.getByRole("navigation", { name: "Legal" })).toContainElement(screen.getByRole("link", { name: "Terms" }));
    });

    it("leaves no empty navigation behind when there are no links", () => {
        render(
            <AuthLayout brand={null} title="Sign in" footerLinks={[]} footerLabel="Legal">
                <p>Form</p>
            </AuthLayout>,
        );

        expect(screen.queryByRole("navigation")).not.toBeInTheDocument();
        expect(screen.queryByRole("link")).not.toBeInTheDocument();
    });

    it("adds the caller's layout classes to its own", () => {
        const { container } = render(
            <AuthLayout brand={null} title="Sign in" className="flex-1">
                <p>Form</p>
            </AuthLayout>,
        );

        expect(container.firstElementChild).toHaveClass("min-h-screen", "bg-surface-inset", "flex-1");
    });
});
