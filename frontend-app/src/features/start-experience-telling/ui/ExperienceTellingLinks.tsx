"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Icon } from "frontend-shared/ui/icon";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ExperienceQuestionKey } from "../model/experienceQuestionKeys";

/** The ways to start telling about work. The parent lays them out in two equal columns. */
export function ExperienceTellingLinks({ questionKey }: { readonly questionKey: ExperienceQuestionKey }) {
    const strings = useConsoleStringLookup();
    return (
        <>
            <Button
                tone="primary"
                size="lg"
                block
                leadingIcon={<Icon name="mic" />}
                nativeButton={false}
                render={<Link href={consolePaths.tellExperience("voice", questionKey)} />}
            >
                {strings("experienceTelling.tellByVoice")}
            </Button>
            <Button
                tone="neutral"
                size="lg"
                block
                leadingIcon={<Icon name="edit" />}
                nativeButton={false}
                render={<Link href={consolePaths.tellExperience("text", questionKey)} />}
            >
                {strings("experienceTelling.tellInWriting")}
            </Button>
        </>
    );
}
