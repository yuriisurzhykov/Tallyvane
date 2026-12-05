import { describe, expect, it } from "vitest";
import { SentMessageHistory } from "./sentMessageHistory";

describe("SentMessageHistory", () => {
    it("keeps the five latest messages, oldest first", () => {
        const history = new SentMessageHistory();

        ["1", "2", "3", "4", "5", "6"].forEach(history.remember);

        expect(history.read()).toEqual(["2", "3", "4", "5", "6"]);
    });

    it("trims, and skips empty messages and repeats of the latest", () => {
        const history = new SentMessageHistory();

        ["  hello  ", "   ", "hello"].forEach(history.remember);

        expect(history.read()).toEqual(["hello"]);
    });
});
