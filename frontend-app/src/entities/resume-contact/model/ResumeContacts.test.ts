import { describe, expect, it } from "vitest";
import { joinResumeContactLine, type ResumeContacts } from "./ResumeContacts";

const FULL_CONTACTS: ResumeContacts = {
    name: "Ada Lovelace",
    email: "ada@example.com",
    phone: "+1 555 0100",
    city: "Portland, OR",
    address: "1 Analytical Way",
    github: "github.com/ada",
    linkedin: "linkedin.com/in/ada",
};

describe("joinResumeContactLine", () => {
    it("never puts the name into the line", () => {
        expect(joinResumeContactLine(FULL_CONTACTS)).not.toContain("Ada Lovelace");
    });

    it("skips the fields left empty", () => {
        const contacts = { ...FULL_CONTACTS, phone: "", address: "", linkedin: "" };

        expect(joinResumeContactLine(contacts)).toBe("ada@example.com · Portland, OR · github.com/ada");
    });

    it("keeps the order the fields are shown in, whatever order the object has them in", () => {
        const contacts: ResumeContacts = {
            linkedin: "linkedin.com/in/ada",
            github: "github.com/ada",
            address: "1 Analytical Way",
            city: "Portland, OR",
            phone: "+1 555 0100",
            email: "ada@example.com",
            name: "Ada Lovelace",
        };

        expect(joinResumeContactLine(contacts)).toBe(
            "ada@example.com · +1 555 0100 · Portland, OR · 1 Analytical Way · github.com/ada · linkedin.com/in/ada",
        );
    });

    it("is empty when only the name is filled", () => {
        const contacts = { ...FULL_CONTACTS, email: "", phone: "", city: "", address: "", github: "", linkedin: "" };

        expect(joinResumeContactLine(contacts)).toBe("");
    });
});
