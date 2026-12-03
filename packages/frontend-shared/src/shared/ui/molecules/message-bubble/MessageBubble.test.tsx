import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { MessageBubble } from "./MessageBubble";

/** The bubble is the nearest ancestor carrying the shared `rounded-card` shape. */
const bubbleOf = (text: string): HTMLElement => {
    const bubble = screen.getByText(text).closest<HTMLElement>(".rounded-card");
    if (!bubble) throw new Error(`"${text}" is not inside a bubble`);
    return bubble;
};

describe("MessageBubble", () => {
    it("aligns a bot message to the start with the elevated surface", () => {
        render(<MessageBubble side="bot" author="Assistant">Hello</MessageBubble>);

        const bubble = bubbleOf("Hello");
        expect(bubble).toHaveClass("self-start", "bg-surface-elevated", "border-border-subtle", "text-text-primary");
        expect(bubble).not.toHaveClass("self-end", "bg-interactive-primary");
    });

    it("aligns my message to the end with the primary fill", () => {
        render(<MessageBubble side="me" author="You">Hi there</MessageBubble>);

        const bubble = bubbleOf("Hi there");
        expect(bubble).toHaveClass("self-end", "bg-interactive-primary", "text-text-on-accent");
        expect(bubble).not.toHaveClass("self-start", "bg-surface-elevated");
    });

    it("gives both sides the same shape and entrance", () => {
        const { unmount } = render(<MessageBubble side="bot" author="Assistant">Bot shape</MessageBubble>);
        expect(bubbleOf("Bot shape")).toHaveClass("max-w-3/4", "rounded-card", "animate-rise", "p-stack");
        unmount();

        render(<MessageBubble side="me" author="You">Me shape</MessageBubble>);
        expect(bubbleOf("Me shape")).toHaveClass("max-w-3/4", "rounded-card", "animate-rise", "p-stack");
    });

    it("renders the author for screen readers only, before the content", () => {
        render(<MessageBubble side="bot" author="Assistant">Body text</MessageBubble>);

        const author = screen.getByText("Assistant");
        const body = screen.getByText("Body text");
        expect(author).toHaveClass("sr-only");
        expect(author.compareDocumentPosition(body) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });

    it("draws the card under the children with tighter padding", () => {
        render(
            <MessageBubble side="bot" author="Assistant" card={ <span>Found job card</span> }>
                Here is one
            </MessageBubble>,
        );

        const bubble = bubbleOf("Here is one");
        expect(bubble).toHaveClass("p-inline");
        expect(bubble).not.toHaveClass("p-stack");

        const text = screen.getByText("Here is one");
        const card = screen.getByText("Found job card");
        expect(text.compareDocumentPosition(card) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });

    it("renders a card without children", () => {
        render(<MessageBubble side="me" author="You" card={ <span>Only a card</span> }/>);

        expect(screen.getByText("Only a card")).toBeInTheDocument();
        expect(bubbleOf("Only a card")).toHaveClass("p-inline");
    });

    it("renders nothing when there are neither children nor a card", () => {
        const { container } = render(<MessageBubble side="bot" author="Assistant"/>);

        expect(container).toBeEmptyDOMElement();
    });

    it("passes className through to the bubble for layout", () => {
        render(<MessageBubble side="bot" author="Assistant" className="min-w-0">Layout</MessageBubble>);

        expect(bubbleOf("Layout")).toHaveClass("min-w-0", "self-start");
    });
});
