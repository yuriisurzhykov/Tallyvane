import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Section } from "./Section";

describe("Section", () => {
    it("is a region named by its title", () => {
        render(<Section title="Experience">Three roles.</Section>);

        expect(screen.getByRole("region", { name: "Experience" })).toHaveTextContent("Three roles.");
    });

    it("keeps the lead out of the region's name", () => {
        render(<Section title="Experience" lead="The last five years.">Three roles.</Section>);

        expect(screen.getByRole("region", { name: "Experience" })).toBeInTheDocument();
    });

    it("renders the title as a level 2 heading by default", () => {
        render(<Section title="Experience">Three roles.</Section>);

        expect(screen.getByRole("heading", { level: 2, name: "Experience" })).toBeInTheDocument();
    });

    it("renders the title at the requested level", () => {
        render(<Section title="Experience" level={ 3 }>Three roles.</Section>);

        expect(screen.getByRole("heading", { level: 3, name: "Experience" })).toBeInTheDocument();
    });

    it("renders the lead as small secondary text when given", () => {
        render(<Section title="Experience" lead="The last five years.">Three roles.</Section>);

        expect(screen.getByText("The last five years.")).toHaveClass("text-small", "text-text-secondary");
    });

    it("renders no lead when none is given", () => {
        const { container } = render(<Section title="Experience">Three roles.</Section>);

        expect(container.querySelector(".text-small")).toBeNull();
    });

    it("applies className to the section", () => {
        render(<Section title="Skills" className="max-w-prose">Typing.</Section>);

        expect(screen.getByRole("region", { name: "Skills" })).toHaveClass("max-w-prose");
    });
});
