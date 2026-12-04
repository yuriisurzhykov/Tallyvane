"use client";

import { useCallback } from "react";
import { useRouter } from "next/navigation";
import { useApi } from "frontend-shared/api";
import { ResumeContactsApi } from "@/entities/resume-contact";
import { ResumeContactsForm } from "@/features/edit-resume-contacts";
import { useServerResource } from "@/shared/api/client";
import { ServerResourceView } from "@/shared/ui";

/** Reads the contacts into the form, and leaves for the screen the person came from once they are saved. */
export function SavedResumeContacts({ returnHref }: { readonly returnHref: string }) {
    const api = useApi();
    const router = useRouter();
    const contacts = useServerResource(useCallback(() => new ResumeContactsApi(api).read(), [api]));

    return (
        <ServerResourceView resource={contacts}>
            {(savedContacts) => (
                <ResumeContactsForm savedContacts={savedContacts} onSaved={() => { router.push(returnHref); }} />
            )}
        </ServerResourceView>
    );
}
