import { useState } from "react";
import { describe, expect, it, vi } from "vitest";
import { act, fireEvent, render, screen } from "@testing-library/react";
import { Field } from "@base-ui/react/field";
import { Form } from "@base-ui/react/form";
import { NumberField } from "./NumberField";

function BasicNumberField(props: {
    readonly defaultValue?: number;
    readonly min?: number;
    readonly max?: number;
    readonly step?: number
}) {
    return (
        <NumberField.Root id="amount" { ...props }>
            <label htmlFor="amount">Amount</label>
            <NumberField.Group>
                <NumberField.Decrement label="Decrease amount"/>
                <NumberField.Input/>
                <NumberField.Increment label="Increase amount"/>
            </NumberField.Group>
        </NumberField.Root>
    );
}

function getInput() {
    return screen.getByRole("textbox", { name: "Amount" });
}

describe("NumberField", () => {
    it("renders a labeled input and named, real stepper buttons", () => {
        render(<BasicNumberField defaultValue={ 5 }/>);

        expect(getInput()).toHaveValue("5");
        const increment = screen.getByRole("button", { name: "Increase amount" });
        const decrement = screen.getByRole("button", { name: "Decrease amount" });
        expect(increment.tagName).toBe("BUTTON");
        expect(decrement.tagName).toBe("BUTTON");
    });

    it("renders lucide plus/minus glyphs by default", () => {
        const { container } = render(<BasicNumberField defaultValue={ 0 }/>);
        expect(container.querySelectorAll("svg")).toHaveLength(2);
    });

    it("accepts a custom glyph via children", () => {
        render(
            <NumberField.Root id="amount" defaultValue={ 0 }>
                <label htmlFor="amount">Amount</label>
                <NumberField.Group>
                    <NumberField.Decrement label="Decrease amount">
                        <span data-testid="custom-minus"/>
                    </NumberField.Decrement>
                    <NumberField.Input/>
                    <NumberField.Increment label="Increase amount"/>
                </NumberField.Group>
            </NumberField.Root>,
        );

        expect(screen.getByTestId("custom-minus")).toBeInTheDocument();
    });

    describe("uncontrolled", () => {
        it("increments and decrements by the default step of 1", () => {
            render(<BasicNumberField defaultValue={ 5 }/>);

            fireEvent.click(screen.getByRole("button", { name: "Increase amount" }));
            expect(getInput()).toHaveValue("6");

            fireEvent.click(screen.getByRole("button", { name: "Decrease amount" }));
            fireEvent.click(screen.getByRole("button", { name: "Decrease amount" }));
            expect(getInput()).toHaveValue("4");
        });

        it("honors a custom step", () => {
            render(<BasicNumberField defaultValue={ 0 } step={ 5 }/>);

            fireEvent.click(screen.getByRole("button", { name: "Increase amount" }));
            expect(getInput()).toHaveValue("5");
        });

        it("clamps to max and disables Increment at the boundary", () => {
            render(<BasicNumberField defaultValue={ 9 } max={ 10 }/>);

            fireEvent.click(screen.getByRole("button", { name: "Increase amount" }));
            expect(getInput()).toHaveValue("10");
            expect(screen.getByRole("button", { name: "Increase amount" })).toBeDisabled();
        });

        it("clamps to min and disables Decrement at the boundary", () => {
            render(<BasicNumberField defaultValue={ 1 } min={ 0 }/>);

            fireEvent.click(screen.getByRole("button", { name: "Decrease amount" }));
            expect(getInput()).toHaveValue("0");
            expect(screen.getByRole("button", { name: "Decrease amount" })).toBeDisabled();
        });
    });

    describe("controlled", () => {
        function ControlledNumberField() {
            const [value, setValue] = useState<number | null>(2);
            return (
                <NumberField.Root id="amount" value={ value } onValueChange={ setValue }>
                    <label htmlFor="amount">Amount</label>
                    <NumberField.Group>
                        <NumberField.Decrement label="Decrease amount"/>
                        <NumberField.Input/>
                        <NumberField.Increment label="Increase amount"/>
                    </NumberField.Group>
                </NumberField.Root>
            );
        }

        it("reflects external value changes and reports every change via onValueChange", () => {
            render(<ControlledNumberField/>);
            expect(getInput()).toHaveValue("2");

            fireEvent.click(screen.getByRole("button", { name: "Increase amount" }));
            expect(getInput()).toHaveValue("3");
        });

        it("does not advance when the caller ignores onValueChange (stays controlled)", () => {
            const onValueChange = vi.fn();
            render(
                <NumberField.Root id="amount" value={ 5 } onValueChange={ onValueChange }>
                    <label htmlFor="amount">Amount</label>
                    <NumberField.Group>
                        <NumberField.Decrement label="Decrease amount"/>
                        <NumberField.Input/>
                        <NumberField.Increment label="Increase amount"/>
                    </NumberField.Group>
                </NumberField.Root>,
            );

            fireEvent.click(screen.getByRole("button", { name: "Increase amount" }));
            expect(onValueChange).toHaveBeenCalledWith(6, expect.anything());
            // Still 5 — the caller (via `value`) never applied the change.
            expect(getInput()).toHaveValue("5");
        });
    });

    describe("keyboard behavior", () => {
        it("ArrowUp/ArrowDown step the value from the input", () => {
            render(<BasicNumberField defaultValue={ 5 }/>);
            const input = getInput();
            input.focus();

            fireEvent.keyDown(input, { key: "ArrowUp" });
            expect(input).toHaveValue("6");

            fireEvent.keyDown(input, { key: "ArrowDown" });
            fireEvent.keyDown(input, { key: "ArrowDown" });
            expect(input).toHaveValue("4");
        });

        it("Home jumps to min and End jumps to max, when defined", () => {
            render(<BasicNumberField defaultValue={ 5 } min={ 0 } max={ 20 }/>);
            const input = getInput();
            input.focus();

            fireEvent.keyDown(input, { key: "End" });
            expect(input).toHaveValue("20");

            fireEvent.keyDown(input, { key: "Home" });
            expect(input).toHaveValue("0");
        });

        it("typing digits sets the value directly", () => {
            render(<BasicNumberField defaultValue={ 0 }/>);
            const input = getInput();

            fireEvent.change(input, { target: { value: "42" } });
            expect(input).toHaveValue("42");
        });
    });

    describe("sizes", () => {
        it.each(["sm", "md", "lg"] as const)("renders the %s control-height role on the input's frame", (size) => {
            render(
                <NumberField.Root id="amount" defaultValue={ 0 }>
                    <label htmlFor="amount">Amount</label>
                    <NumberField.Group size={ size }>
                        <NumberField.Decrement label="Decrease amount"/>
                        <NumberField.Input/>
                        <NumberField.Increment label="Increase amount"/>
                    </NumberField.Group>
                </NumberField.Root>,
            );

            expect(getInput().parentElement).toHaveClass(`h-(--control-height-${ size })`);
        });

        it("defaults to md with no Group ancestor size set", () => {
            render(<BasicNumberField defaultValue={ 0 }/>);
            expect(getInput().parentElement).toHaveClass("h-(--control-height-md)");
        });
    });

    it("shows the focus ring on a frame around the input only", () => {
        render(<BasicNumberField defaultValue={ 0 }/>);
        const frame = getInput().parentElement;

        expect(frame).toHaveClass("has-[input:focus-visible]:focus-ring");
        expect(frame).not.toContainElement(screen.getByRole("button", { name: "Increase amount" }));
    });

    it("applies Input's className to the frame", () => {
        render(
            <NumberField.Root>
                <NumberField.Input aria-label="Amount" className="self-start"/>
            </NumberField.Root>,
        );

        expect(getInput().parentElement).toHaveClass("self-start");
    });

    it("submits its value once, as a number, inside Field.Root and Form", async () => {
        const validate = vi.fn((_value: unknown) => null);
        const onFormSubmit = vi.fn();
        const { container } = render(
            <Form onFormSubmit={ onFormSubmit }>
                <Field.Root name="salary" validationMode="onBlur" validate={ validate }>
                    <Field.Label>Amount</Field.Label>
                    <NumberField.Root defaultValue={ 1000 }>
                        <NumberField.Group>
                            <NumberField.Input/>
                        </NumberField.Group>
                    </NumberField.Root>
                </Field.Root>
                <button type="submit">Save</button>
            </Form>,
        );
        const input = getInput();

        await act(() => {
            input.focus();
            fireEvent.change(input, { target: { value: "2000" } });
            return Promise.resolve();
        });
        await act(() => { input.blur(); return Promise.resolve(); });
        await act(() => { fireEvent.click(screen.getByRole("button", { name: "Save" })); return Promise.resolve(); });

        const form = container.querySelector("form");
        if (form === null) throw new Error("the form is not rendered");
        expect([...new FormData(form).entries()]).toEqual([["salary", "2000"]]);
        expect(onFormSubmit).toHaveBeenCalledWith({ salary: 2000 }, expect.anything());
        expect(validate).toHaveBeenCalled();
        expect(validate.mock.calls.map(([value]) => typeof value)).not.toContain("string");
    });

    it("renders a ScrubArea wrapping caller-supplied content", () => {
        render(
            <NumberField.Root id="amount" defaultValue={ 0 }>
                <NumberField.ScrubArea>
                    <label htmlFor="amount">Amount</label>
                </NumberField.ScrubArea>
                <NumberField.Group>
                    <NumberField.Decrement label="Decrease amount"/>
                    <NumberField.Input/>
                    <NumberField.Increment label="Increase amount"/>
                </NumberField.Group>
            </NumberField.Root>,
        );

        expect(screen.getByText("Amount")).toBeInTheDocument();
        expect(getInput()).toBeInTheDocument();
    });
});
