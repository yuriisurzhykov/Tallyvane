/** The fields in the order every screen shows them. */
export const RESUME_CONTACT_FIELDS = ["name", "email", "phone", "city", "address", "github", "linkedin"] as const;

export type ResumeContactField = (typeof RESUME_CONTACT_FIELDS)[number];

/** What stands at the top of every résumé. A field the person left out is an empty text. */
export type ResumeContacts = Readonly<Record<ResumeContactField, string>>;

/** «ada@example.com · Portland, OR»: everything but the name, without the fields left out. */
export function joinResumeContactLine(contacts: ResumeContacts): string {
    return RESUME_CONTACT_FIELDS.filter((field) => field !== "name" && contacts[field] !== "")
        .map((field) => contacts[field])
        .join(" · ");
}
