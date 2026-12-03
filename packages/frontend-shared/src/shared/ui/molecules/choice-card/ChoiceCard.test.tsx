import type { ReactNode } from "react";
import { describe, expect, it } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { RadioGroup } from "../radio-group";
import { ChoiceCard } from "./ChoiceCard";

/** A card always lives inside a `RadioGroup`, the same way a real call site renders it. */
function Choices(props: { readonly defaultValue?: string; readonly children: ReactNode }) {
    return (
        <RadioGroup aria-label="Template" { ...(props.defaultValue === undefined ? {} : { defaultValue: props.defaultValue }) }>
            { props.children }
        </RadioGroup>
    );
}

describe("ChoiceCard", () => {
    it("is named by its title and described by its note", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic" note="One column, serif"/>
            </Choices>,
        );

        const radio = screen.getByRole("radio", { name: "Classic" });
        expect(radio).toHaveAccessibleDescription("One column, serif");
    });

    it("has no description when it has no note", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic"/>
            </Choices>,
        );

        expect(screen.getByRole("radio", { name: "Classic" })).not.toHaveAccessibleDescription();
    });

    it("selects when the title is clicked, because the whole card is a label", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic"/>
                <ChoiceCard value="modern" title="Modern"/>
            </Choices>,
        );

        fireEvent.click(screen.getByText("Modern"));

        expect(screen.getByRole("radio", { name: "Modern" })).toBeChecked();
        expect(screen.getByRole("radio", { name: "Classic" })).not.toBeChecked();
    });

    it("shows the checked state on its border and background", () => {
        render(
            <Choices defaultValue="modern">
                <ChoiceCard value="classic" title="Classic"/>
                <ChoiceCard value="modern" title="Modern"/>
            </Choices>,
        );

        const modernCard = screen.getByRole("radio", { name: "Modern" }).closest("label");
        expect(modernCard).toHaveClass("has-[[data-checked]]:border-text-primary", "has-[[data-checked]]:bg-surface-inset");
    });

    it("moves selection with the arrow keys of its RadioGroup", async () => {
        render(
            <Choices defaultValue="classic">
                <ChoiceCard value="classic" title="Classic"/>
                <ChoiceCard value="modern" title="Modern"/>
            </Choices>,
        );
        const classic = screen.getByRole("radio", { name: "Classic" });
        classic.focus();

        fireEvent.keyDown(classic, { key: "ArrowDown" });

        await waitFor(() => expect(screen.getByRole("radio", { name: "Modern" })).toBeChecked());
    });

    it("does not select when disabled", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic" disabled/>
            </Choices>,
        );
        const radio = screen.getByRole("radio", { name: "Classic" });

        fireEvent.click(screen.getByText("Classic"));

        expect(radio).toHaveAttribute("data-disabled");
        expect(radio).not.toBeChecked();
    });

    it("hides a circle media tile from assistive technology and clips it round", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic" media={ <span>preview</span> }/>
            </Choices>,
        );

        const tile = screen.getByText("preview").closest("[aria-hidden]");
        expect(tile).toHaveAttribute("aria-hidden", "true");
        expect(tile).toHaveClass("rounded-pill", "overflow-hidden");
    });

    it("gives a thumbnail media tile the control radius", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic" mediaShape="thumbnail" media={ <span>preview</span> }/>
            </Choices>,
        );

        expect(screen.getByText("preview").closest("[aria-hidden]")).toHaveClass("rounded-control");
    });

    it("lays out horizontally by default and vertically when asked", () => {
        render(
            <Choices>
                <ChoiceCard value="classic" title="Classic"/>
                <ChoiceCard value="modern" title="Modern" orientation="vertical"/>
            </Choices>,
        );

        expect(screen.getByRole("radio", { name: "Classic" }).closest("label")).toHaveClass("flex-row");
        expect(screen.getByRole("radio", { name: "Modern" }).closest("label")).toHaveClass("flex-col");
    });
});
