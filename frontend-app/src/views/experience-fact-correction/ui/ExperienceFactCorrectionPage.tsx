import { ExperienceFactCorrection } from "@/widgets/experience-fact-correction";
import { ConsoleFrame } from "@/widgets/console-frame";
import { consolePaths } from "@/shared/config";

export interface ExperienceFactCorrectionPageProps {
    readonly params: Promise<{ readonly factId: string }>;
}

/** A conversation that corrects one fact. */
export async function ExperienceFactCorrectionPage({ params }: ExperienceFactCorrectionPageProps) {
    const { factId } = await params;
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.workExperience }}>
            <ExperienceFactCorrection factId={factId} />
        </ConsoleFrame>
    );
}
