/** How a vacancy meets the person's experience, in two numbers. */
export interface ComparisonSummary {
    readonly company: string | null;
    readonly position: string | null;
    /** Mandatory requirements the experience covers. */
    readonly coveredCount: number;
    /** All mandatory requirements. */
    readonly requiredCount: number;
}
