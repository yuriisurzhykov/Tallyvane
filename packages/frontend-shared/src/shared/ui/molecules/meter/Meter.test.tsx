import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Meter } from "./Meter";

describe("Meter", () => {
    it("exposes role=meter with aria-valuenow/min/max derived from its props", () => {
        render(<Meter label="Salary within range" value={ 72000 } min={ 60000 } max={ 90000 }/>);
        const meter = screen.getByRole("meter");
        expect(meter).toHaveAttribute("aria-valuenow", "72000");
        expect(meter).toHaveAttribute("aria-valuemin", "60000");
        expect(meter).toHaveAttribute("aria-valuemax", "90000");
    });

    it("defaults min to 0 and max to 100, Base UI's own defaults, when omitted", () => {
        render(<Meter label="Value" value={ 40 }/>);
        const meter = screen.getByRole("meter");
        expect(meter).toHaveAttribute("aria-valuemin", "0");
        expect(meter).toHaveAttribute("aria-valuemax", "100");
    });

    it("associates the visible label as the meter's accessible name via aria-labelledby", () => {
        render(<Meter label="Compensation position" value={ 5 } min={ 0 } max={ 10 }/>);
        expect(screen.getByRole("meter", { name: "Compensation position" })).toBeInTheDocument();
    });

    it("renders the default percentage-formatted value text, hidden from the accessibility tree", () => {
        render(<Meter label="Value" value={ 30 } min={ 0 } max={ 100 }/>);
        const value = screen.getByText(/^30\s*%$/);
        expect(value).toHaveAttribute("aria-hidden", "true");
    });

    it("sizes the indicator's width from the value/min/max ratio", () => {
        const { container } = render(<Meter label="Value" value={ 25 } min={ 0 } max={ 100 }/>);
        const indicator = container.querySelector<HTMLElement>(".bg-interactive-primary");
        expect(indicator?.style.width).toBe("25%");
    });

    it("has no low/high/optimum sub-range attributes — Base UI's Meter does not implement the native <meter>'s sub-ranges", () => {
        render(<Meter label="Value" value={ 25 } min={ 0 } max={ 100 }/>);
        const meter = screen.getByRole("meter");
        expect(meter).not.toHaveAttribute("low");
        expect(meter).not.toHaveAttribute("high");
        expect(meter).not.toHaveAttribute("optimum");
    });

    it("merges a caller-provided className with its own layout classes", () => {
        const { container } = render(<Meter label="Value" value={ 5 } min={ 0 } max={ 10 } className="mt-stack"/>);
        expect(container.firstElementChild).toHaveClass("mt-stack");
    });

    it("passes valueText through as aria-valuetext in value mode", () => {
        render(<Meter label="Value" value={ 3 } min={ 0 } max={ 5 } valueText="3 of 5 covered"/>);
        expect(screen.getByRole("meter")).toHaveAttribute("aria-valuetext", "3 of 5 covered");
    });

    it("keeps the default aria-valuetext when valueText is omitted", () => {
        render(<Meter label="Value" value={ 30 }/>);
        expect(screen.getByRole("meter").getAttribute("aria-valuetext")).toMatch(/^30\s*%$/);
    });

    it("keeps the continuous indicator when segments are not given", () => {
        const { container } = render(<Meter label="Value" value={ 25 }/>);
        expect(container.querySelectorAll(".rounded-chip")).toHaveLength(0);
        expect(container.querySelector(".bg-interactive-primary")).not.toBeNull();
    });

    it("draws one equal-width segment per entry in segments mode", () => {
        const { container } = render(
            <Meter label="Requirements covered" segments={ [{ tone: "success" }, { tone: "attention" }, { tone: "neutral" }] }/>,
        );
        const segments = container.querySelectorAll(".flex-1.rounded-chip");
        expect(segments).toHaveLength(3);
        expect(segments[0]).toHaveClass("bg-status-success-text");
        expect(segments[1]).toHaveClass("bg-status-attention-text");
        expect(segments[2]).toHaveClass("bg-surface-inset");
    });

    it("exposes the count of non-neutral segments out of the total as the meter value", () => {
        render(<Meter label="Requirements covered" segments={ [{ tone: "success" }, { tone: "neutral" }, { tone: "danger" }, { tone: "neutral" }] }/>);
        const meter = screen.getByRole("meter");
        expect(meter).toHaveAttribute("aria-valuenow", "2");
        expect(meter).toHaveAttribute("aria-valuemin", "0");
        expect(meter).toHaveAttribute("aria-valuemax", "4");
    });

    it("gives the segments meter the caller's valueText as aria-valuetext", () => {
        render(<Meter label="Requirements covered" segments={ [{ tone: "success" }, { tone: "neutral" }] } valueText="1 of 2 requirements covered"/>);
        expect(screen.getByRole("meter")).toHaveAttribute("aria-valuetext", "1 of 2 requirements covered");
    });

    it("hides the label visually but keeps it as the accessible name when hideLabel is set", () => {
        render(<Meter label="Requirements covered" value={ 1 } min={ 0 } max={ 2 } hideLabel/>);
        const meter = screen.getByRole("meter", { name: "Requirements covered" });
        expect(meter).toBeInTheDocument();
        expect(screen.getByText("Requirements covered").closest(".sr-only")).not.toBeNull();
    });

    it("leaves the label visible when hideLabel is not set", () => {
        render(<Meter label="Requirements covered" value={ 1 } min={ 0 } max={ 2 }/>);
        expect(screen.getByText("Requirements covered").closest(".sr-only")).toBeNull();
    });

    it("reads segments as a count and shows no percentage", () => {
        render(<Meter label="Requirements covered" segments={ [{ tone: "success" }, { tone: "neutral" }, { tone: "success" }, { tone: "neutral" }] }/>);

        const meter = screen.getByRole("meter");
        expect(meter.getAttribute("aria-valuetext")).toBe("2 / 4");
        expect(meter).not.toHaveTextContent("%");
    });
});
