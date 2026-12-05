import { describe, expect, it } from "vitest";
import { ProblemError } from "frontend-shared/api";
import { selectContactFieldErrorKey } from "./selectContactFieldErrorKey";

function refusedWith(errors: readonly { readonly field: string; readonly code: string }[]): ProblemError {
    return ProblemError.from({
        status: 422,
        headers: new Headers(),
        body: {
            type: "https://tallyvane.com/errors/validation-failed",
            title: "Invalid",
            status: 422,
            errors,
        },
    });
}

describe("selectContactFieldErrorKey", () => {
    it("asks to check the email when the server says it is not an email address", () => {
        const failure = refusedWith([{ field: "email", code: "not_an_email" }]);

        expect(selectContactFieldErrorKey(failure, "email")).toBe("wrongEmail");
    });

    it("says the text is too long when the server refuses a field as too long", () => {
        const failure = refusedWith([{ field: "address", code: "too_long" }]);

        expect(selectContactFieldErrorKey(failure, "address")).toBe("tooLong");
    });

    it("asks to check the phone number when the server says it cannot be read", () => {
        const failure = refusedWith([{ field: "phone", code: "cannot_be_read" }]);

        expect(selectContactFieldErrorKey(failure, "phone")).toBe("phoneCannotBeRead");
    });

    it("has no message for a field the server did not refuse", () => {
        const failure = refusedWith([{ field: "email", code: "not_an_email" }]);

        expect(selectContactFieldErrorKey(failure, "phone")).toBeNull();
    });

    it("has no message for a failure that is not a ProblemError", () => {
        expect(selectContactFieldErrorKey(new Error("Network is down"), "email")).toBeNull();
    });
});
