"use client";

import { Board, BoardColumn } from "frontend-shared/ui/board";
import { Grid } from "frontend-shared/ui/grid";
import type { RequirementColumn, VacancyComparison } from "@/entities/vacancy-comparison";
import { useConsoleStringLookup } from "@/shared/i18n";
import { RequirementTile } from "./RequirementTile";

/** The covered column is twice as wide and holds its tiles in two columns, so every tile on the board is equally wide. */
const COLUMNS: readonly { readonly name: RequirementColumn; readonly tilesInRow: number }[] = [
    { name: "requiredCovered", tilesInRow: 2 },
    { name: "requiredMissing", tilesInRow: 1 },
    { name: "niceToHave", tilesInRow: 1 },
];
const COLUMN_RATIO = [2, 1, 1] as const;

export interface RequirementColumnsProps {
    readonly vacancyId: string;
    readonly comparison: VacancyComparison;
}

/** Everything the vacancy asks for, sorted by whether the person has it. */
export function RequirementColumns({ vacancyId, comparison }: RequirementColumnsProps) {
    const strings = useConsoleStringLookup();
    return (
        <Board label={strings("vacancyComparison.requirementsLabel")} columns={COLUMN_RATIO}>
            {COLUMNS.map(({ name, tilesInRow }) => (
                <BoardColumn key={name} title={strings(`vacancyComparison.${name}`)}>
                    <Grid columns={tilesInRow} gap="stack" className="items-start">
                        {comparison.requirements
                            .filter(({ column }) => column === name)
                            .map((requirement) => (
                                <RequirementTile key={requirement.id} vacancyId={vacancyId} requirement={requirement} />
                            ))}
                    </Grid>
                </BoardColumn>
            ))}
        </Board>
    );
}
