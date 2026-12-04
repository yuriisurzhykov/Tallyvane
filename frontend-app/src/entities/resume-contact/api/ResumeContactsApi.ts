import type { Api } from "frontend-shared/api";
import { RESUME_CONTACT_FIELDS, type ResumeContacts } from "../model/ResumeContacts";

/** The signed-in person's contact details on the server. They are never sent to a model. */
export class ResumeContactsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async read(): Promise<ResumeContacts> {
        const wire = await this.api.get("/resume-contact-details");
        return {
            name: wire.name ?? "",
            email: wire.email ?? "",
            phone: wire.phone ?? "",
            city: wire.city ?? "",
            address: wire.address ?? "",
            github: wire.github ?? "",
            linkedin: wire.linkedin ?? "",
        };
    }

    /** Replaces everything that was there. A blank field is left out, which is how the server learns it is gone. */
    public async save(contacts: ResumeContacts): Promise<void> {
        const filledFields = RESUME_CONTACT_FIELDS.map((field) => [field, contacts[field].trim()] as const).filter(
            ([, value]) => value !== "",
        );
        await this.api.put("/resume-contact-details", Object.fromEntries(filledFields));
    }
}
