import { afterEach, describe, expect, it } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { MessageLog } from "./MessageLog";

interface Metrics {
    scrollHeight: number;
    clientHeight: number;
    scrollTop: number;
}

/** jsdom does no layout, so the scroll geometry is a plain object the test moves by hand. */
const stubMetrics = (target: object, metrics: Metrics): void => {
    Object.defineProperties(target, {
        scrollHeight: { configurable: true, get: () => metrics.scrollHeight },
        clientHeight: { configurable: true, get: () => metrics.clientHeight },
        scrollTop: { configurable: true, get: () => metrics.scrollTop, set: (value: number) => { metrics.scrollTop = value; } },
    });
};

const log = (count: number) => (
    <MessageLog label="Conversation">
        { Array.from({ length: count }, (_, index) => <p key={ index }>Message { index + 1 }</p>) }
    </MessageLog>
);

/** A log 200 tall over 600 of content, with the reader at `scrollTop` and the position reported. */
const renderScrolledTo = (scrollTop: number) => {
    const view = render(log(1));
    const element = screen.getByRole("log", { name: "Conversation" });
    const metrics: Metrics = { scrollHeight: 600, clientHeight: 200, scrollTop };
    stubMetrics(element, metrics);
    fireEvent.scroll(element);
    return { ...view, metrics };
};

describe("MessageLog", () => {
    afterEach(() => {
        for (const name of ["scrollHeight", "clientHeight", "scrollTop"]) Reflect.deleteProperty(HTMLElement.prototype, name);
    });

    it("is a named, focusable log that scrolls", () => {
        render(log(1));

        const element = screen.getByRole("log", { name: "Conversation" });
        expect(element).toHaveAttribute("tabindex", "0");
        expect(element).toHaveClass("overflow-y-auto", "focus-visible:focus-ring");
        expect(element.firstElementChild).toHaveClass("mt-auto", "gap-stack");
    });

    it("starts at the end", () => {
        const metrics: Metrics = { scrollHeight: 600, clientHeight: 200, scrollTop: 0 };
        stubMetrics(HTMLElement.prototype, metrics);

        render(log(3));

        expect(metrics.scrollTop).toBe(600);
    });

    it("follows new content when the reader is at the end", () => {
        const { rerender, metrics } = renderScrolledTo(400);

        metrics.scrollHeight = 700;
        rerender(log(2));

        expect(metrics.scrollTop).toBe(700);
    });

    it("follows new content when the reader is near the end", () => {
        const { rerender, metrics } = renderScrolledTo(360);

        metrics.scrollHeight = 700;
        rerender(log(2));

        expect(metrics.scrollTop).toBe(700);
    });

    it("leaves a reader who scrolled up where they are", () => {
        const { rerender, metrics } = renderScrolledTo(100);

        metrics.scrollHeight = 700;
        rerender(log(2));

        expect(metrics.scrollTop).toBe(100);
    });

    it("follows again once the reader returns to the end", () => {
        const { rerender, metrics } = renderScrolledTo(100);

        metrics.scrollTop = 400;
        fireEvent.scroll(screen.getByRole("log"));
        metrics.scrollHeight = 700;
        rerender(log(2));

        expect(metrics.scrollTop).toBe(700);
    });

    it("does not move the reader on a render that adds no height", () => {
        const { rerender, metrics } = renderScrolledTo(400);
        rerender(log(1));

        metrics.scrollTop = 370;
        fireEvent.scroll(screen.getByRole("log"));
        rerender(log(1));

        expect(metrics.scrollTop).toBe(370);
    });

    it("draws the typing indicator after the messages and the quick reply last, at the end side", () => {
        render(
            <MessageLog label="Conversation" typing={ <span>Dots</span> } quickReply={ <button type="button">Yes</button> }>
                <p>Question</p>
            </MessageLog>,
        );

        const message = screen.getByText("Question");
        const typing = screen.getByText("Dots");
        const reply = screen.getByRole("button", { name: "Yes" });
        expect(message.compareDocumentPosition(typing) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
        expect(typing.compareDocumentPosition(reply) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
        expect(typing.parentElement).toHaveClass("self-start");
        expect(reply.parentElement).toHaveClass("justify-end");
    });

    it("adds no wrappers for slots that are switched off", () => {
        render(
            <MessageLog label="Conversation" typing={ false } quickReply={ null }>
                <p>Only message</p>
            </MessageLog>,
        );

        expect(screen.getByRole("log").firstElementChild?.children).toHaveLength(1);
    });
});
