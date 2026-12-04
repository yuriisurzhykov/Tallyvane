import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { Field } from "../../molecules/field";
import { DateField, DateTimeField } from "./DateField";

describe("DateField", () => {
    it.each([
        ["date", DateField],
        ["datetime-local", DateTimeField],
    ] as const)("renders a native %s input with the date styles and the caller's classes", (type, Component) => {
        render(<Component aria-label="Starts" className="max-w-full" />);

        const input = screen.getByLabelText("Starts");
        expect(input).toHaveAttribute("type", type);
        expect(input).toHaveClass("date-input", "max-w-full", "h-(--control-height-md)");
    });

    it("takes its label and error from Field", () => {
        render(
            <Field label="Earliest start" error="Pick a day">
                <DateField />
            </Field>,
        );

        expect(screen.getByLabelText("Earliest start")).toHaveAttribute("aria-invalid", "true");
    });

    it("reports the chosen day in the native format", () => {
        const onValueChange = vi.fn();
        render(<DateField aria-label="Posted" onValueChange={onValueChange} />);

        fireEvent.change(screen.getByLabelText("Posted"), { target: { value: "2026-12-03" } });

        expect(onValueChange).toHaveBeenCalledWith("2026-12-03", expect.anything());
    });
});
