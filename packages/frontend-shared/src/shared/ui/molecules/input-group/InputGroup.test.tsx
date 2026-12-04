import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Field } from "../field";
import { InputFrame, InputGroup } from "./InputGroup";

describe("InputGroup", () => {
    it("puts the input between its slots, in one frame", () => {
        render(<InputGroup aria-label="Salary" leading={ <span>$</span> } trailing={ <span>a year</span> }/>);

        const input = screen.getByRole("textbox", { name: "Salary" });
        const frame = input.parentElement;
        expect(frame).toHaveTextContent("$a year");
        expect(frame).toHaveClass("border", "bg-surface-elevated");
    });

    it("gives the input what Field wires up, not the frame", () => {
        render(
            <Field label="Region" error="Name one">
                <InputGroup/>
            </Field>,
        );

        const input = screen.getByRole("textbox", { name: "Region" });
        expect(input).toHaveAttribute("aria-invalid", "true");
    });

    it("reports typing from the input", () => {
        const onChange = vi.fn();
        render(<InputGroup aria-label="Link" onChange={ onChange }/>);

        fireEvent.change(screen.getByRole("textbox", { name: "Link" }), { target: { value: "https://example.test" } });

        expect(onChange).toHaveBeenCalled();
    });

    it("takes the tall frame's corner at the large size", () => {
        render(<InputGroup aria-label="Tall" size="lg" className="max-w-full"/>);

        expect(screen.getByRole("textbox", { name: "Tall" }).parentElement).toHaveClass("rounded-control-large", "max-w-full");
    });

    it("gives a button in the frame the corner that fits inside it", () => {
        render(<InputGroup aria-label="Region" trailing={ <button type="button">Add</button> }/>);

        expect(screen.getByRole("textbox", { name: "Region" }).parentElement).toHaveClass("[&_button]:rounded-chip");
    });

    it("frames a control that is not the package's Input", () => {
        render(
            <InputFrame trailing="kg">
                <input aria-label="Weight" />
            </InputFrame>,
        );

        const input = screen.getByRole("textbox", { name: "Weight" });
        expect(input.parentElement).toHaveClass("border", "bg-surface-elevated");
        expect(input.parentElement).toHaveTextContent("kg");
    });
});
