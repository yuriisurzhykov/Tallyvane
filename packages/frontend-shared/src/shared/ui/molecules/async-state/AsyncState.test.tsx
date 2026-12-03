import { describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { EmptyState } from "../empty-state";
import { AsyncState } from "./AsyncState";

describe("AsyncState", () => {
    it("shows the loading label once, inside the only status region", () => {
        render(<AsyncState status="loading" loadingLabel="Loading devices" errorMessage="Could not load." />);

        expect(screen.getAllByRole("status")).toHaveLength(1);
        expect(screen.getByRole("status")).toHaveTextContent("Loading devices");
        expect(screen.getAllByText("Loading devices")).toHaveLength(1);
    });

    it("hides the children while loading", () => {
        render(<AsyncState status="loading" loadingLabel="Loading" errorMessage="Could not load." >Content</AsyncState>);

        expect(screen.queryByText("Content")).not.toBeInTheDocument();
    });

    it("announces the error message in an alert", () => {
        render(<AsyncState status="error" loadingLabel="Loading" errorMessage="Could not load devices" />);

        expect(screen.getByRole("alert")).toHaveTextContent("Could not load devices");
        expect(screen.queryByRole("status")).not.toBeInTheDocument();
    });

    it("renders a neutral retry button that calls onRetry", () => {
        const onRetry = vi.fn();
        render(
            <AsyncState status="error" loadingLabel="Loading" errorMessage="Failed" retryLabel="Try again" onRetry={onRetry} />,
        );

        fireEvent.click(screen.getByRole("button", { name: "Try again" }));

        expect(onRetry).toHaveBeenCalledTimes(1);
    });

    it("keeps the retry button outside the alert, so the alert announces only the message", () => {
        render(
            <AsyncState status="error" loadingLabel="Loading" errorMessage="Failed" retryLabel="Try again" onRetry={() => undefined} />,
        );

        expect(screen.getByRole("alert")).not.toContainElement(screen.getByRole("button", { name: "Try again" }));
    });

    it("omits the retry button when only retryLabel is given", () => {
        render(<AsyncState status="error" loadingLabel="Loading" errorMessage="Failed" retryLabel="Try again" />);

        expect(screen.queryByRole("button")).not.toBeInTheDocument();
    });

    it("omits the retry button when only onRetry is given", () => {
        render(<AsyncState status="error" loadingLabel="Loading" errorMessage="Failed" onRetry={() => undefined} />);

        expect(screen.queryByRole("button")).not.toBeInTheDocument();
    });

    it("renders the empty slot and hides the children when empty", () => {
        render(
            <AsyncState
                status="empty"
                loadingLabel="Loading" errorMessage="Could not load."
                empty={<EmptyState title="No devices yet" />}
            >
                Content
            </AsyncState>,
        );

        expect(screen.getByText("No devices yet")).toBeInTheDocument();
        expect(screen.queryByText("Content")).not.toBeInTheDocument();
    });

    it("renders the children and no status or alert when ready", () => {
        render(<AsyncState status="ready" loadingLabel="Loading" errorMessage="Could not load.">Content</AsyncState>);

        expect(screen.getByText("Content")).toBeInTheDocument();
        expect(screen.queryByRole("status")).not.toBeInTheDocument();
        expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    });

    it("applies className to the root for every status", () => {
        const { container } = render(<AsyncState status="ready" loadingLabel="Loading" errorMessage="Could not load." className="max-w-full">Content</AsyncState>);

        expect(container.firstElementChild).toHaveClass("max-w-full");
    });

    it("draws the placeholder instead of the spinner and still announces the label", () => {
        render(<AsyncState status="loading" loadingLabel="Loading devices" errorMessage="Could not load." placeholder={<div data-testid="rows" />} />);

        const status = screen.getByRole("status");
        expect(status).toHaveTextContent("Loading devices");
        expect(status).toContainElement(screen.getByTestId("rows"));
        expect(screen.getAllByRole("status")).toHaveLength(1);
    });
});
