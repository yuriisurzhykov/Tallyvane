/** What the person wants from the next job. The server keeps it as a whole. */
export interface JobPreferences {
    /** Yearly, in cents of a US dollar. `null` when the person named no amount. */
    readonly minimumSalaryCents: number | null;
    readonly regions: readonly string[];
    readonly positions: readonly string[];
}
