import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { Waveform } from "./Waveform";

const barsOf = (root: HTMLElement) => Array.from(root.children) as HTMLElement[];

describe("Waveform", () => {
    it("is found as an image by its label", () => {
        render(<Waveform levels={[0.5]} label="Recording level"/>);

        expect(screen.getByRole("img", { name: "Recording level" })).toBeInTheDocument();
    });

    it("draws one bar per level, each hidden from assistive tech", () => {
        render(<Waveform levels={[0.25, 0.5, 0.75]} label="Level"/>);

        const bars = barsOf(screen.getByRole("img", { name: "Level" }));
        expect(bars).toHaveLength(3);
        bars.forEach((bar) => expect(bar).toHaveAttribute("aria-hidden", "true"));
    });

    it("makes each bar as tall as its level", () => {
        render(<Waveform levels={[0.25, 0.5, 0.75]} label="Level"/>);

        const heights = barsOf(screen.getByRole("img", { name: "Level" })).map((bar) => bar.style.height);
        expect(heights).toEqual(["25%", "50%", "75%"]);
    });

    it("clamps levels to the range, with a 10 percent stub as the floor", () => {
        render(<Waveform levels={[-1, 2, 0.5]} label="Clamped"/>);

        const heights = barsOf(screen.getByRole("img", { name: "Clamped" })).map((bar) => bar.style.height);
        expect(heights).toEqual(["10%", "100%", "50%"]);
    });

    it("draws a visible stub for a silent level", () => {
        render(<Waveform levels={[0]} label="Silent"/>);

        const heights = barsOf(screen.getByRole("img", { name: "Silent" })).map((bar) => bar.style.height);
        expect(heights).toEqual(["10%"]);
    });

    it("renders no bars for empty levels", () => {
        render(<Waveform levels={[]} label="Empty"/>);

        expect(barsOf(screen.getByRole("img", { name: "Empty" }))).toHaveLength(0);
    });

    it("takes layout classes on the root", () => {
        render(<Waveform levels={[]} label="Layout" className="max-w-full"/>);

        expect(screen.getByRole("img", { name: "Layout" })).toHaveClass("h-(--control-height-md)", "max-w-full");
    });
});
