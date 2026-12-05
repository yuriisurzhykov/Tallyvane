/** A vacancy as the person brought it. */
export interface Vacancy {
    readonly id: string;
    readonly company: string | null;
    readonly position: string | null;
    /** `null` when the person gave the text and not a link. */
    readonly link: string | null;
    readonly text: string;
    /** False until the server has found what the vacancy asks for. */
    readonly hasRequirements: boolean;
}
