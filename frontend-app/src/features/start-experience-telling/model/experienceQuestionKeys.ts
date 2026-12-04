/** The questions the home may ask under its dock, one at a time. */
export const HOME_EXPERIENCE_QUESTION_KEYS = [
    "newAtWork",
    "weekAchievement",
    "difficulty",
    "helpedSomeone",
    "learned",
    "correction",
] as const;

export type HomeExperienceQuestionKey = (typeof HOME_EXPERIENCE_QUESTION_KEYS)[number];

/** What a conversation about experience can open with; a key of the `experienceQuestions` strings. */
export type ExperienceQuestionKey = HomeExperienceQuestionKey | "lastJob" | "addition";

/** The question named in the address, or the addition when the address names none or an unknown one. */
export function selectExperienceQuestionKey(keyInAddress: string | undefined): ExperienceQuestionKey {
    const knownKeys: readonly ExperienceQuestionKey[] = ["lastJob", "addition", ...HOME_EXPERIENCE_QUESTION_KEYS];
    return knownKeys.find((key) => key === keyInAddress) ?? "addition";
}
