/** The requirement the screen asks about now. `progress` is there only while the mandatory questions go one after another. */
export interface AskedRequirement {
    readonly requirementId: string;
    readonly phrase: string;
    readonly progress: { readonly number: number; readonly totalCount: number } | null;
}
