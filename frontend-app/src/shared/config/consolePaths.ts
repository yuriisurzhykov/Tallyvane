/** Every address of the console. A screen never writes an address by hand. */
export const consolePaths = {
    home: "/",
    tellExperience: (inputMode: "voice" | "text", questionKey?: string) =>
        `/experience/tell?mode=${inputMode}${questionKey === undefined ? "" : `&question=${questionKey}`}`,
    workExperience: "/experience",
    workplaceWords: (workplaceId: string, factId?: string) =>
        `/experience/workplaces/${workplaceId}${factId === undefined ? "" : `?fact=${factId}`}`,
    correctExperienceFact: (factId: string) => `/experience/facts/${factId}/correction`,
    jobPreferences: "/preferences",
    jobApplications: "/applications",
    jobApplicationDetails: (applicationId: string) => `/applications/${applicationId}`,
    interviewPreparation: (applicationId: string) => `/applications/${applicationId}/interview-preparation`,
    vacancyCheck: (vacancyId: string) => `/vacancies/${vacancyId}/check`,
    vacancyComparison: (vacancyId: string) => `/vacancies/${vacancyId}/comparison`,
    requirementQuestions: (vacancyId: string, requirementId?: string) =>
        `/vacancies/${vacancyId}/questions${requirementId === undefined ? "" : `?requirement=${requirementId}`}`,
    tailoredResume: (vacancyId: string) => `/vacancies/${vacancyId}/resume`,
    rewriteResumeLine: (vacancyId: string, lineId: string) => `/vacancies/${vacancyId}/resume/lines/${lineId}/rewrite`,
    account: "/account",
    resumeContacts: "/account/contacts",
    resumeContactsFromResume: (vacancyId: string) => `/account/contacts?vacancy=${vacancyId}`,
    reminderSettings: "/account/reminders",
    authenticatorCode: "/account/authenticator-code",
    signedInDevices: "/account/devices",
    signInJournal: "/account/sign-in-journal",
} as const;
