"use client";

import { useState } from "react";
import { MoneyField } from "frontend-shared/ui/money-field";
import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Text } from "frontend-shared/ui/text";
import { useStrings } from "@/shared/i18n";

/** The limits of the server, in cents: one dollar and ten million dollars. */
const MIN_SALARY_CENTS = 100;
const MAX_SALARY_CENTS = 1_000_000_000;

export interface MinimumSalaryPanelProps {
    readonly savedCents: number | null;
    /** The person finished with the field. `null` when they left it empty. */
    readonly onCommit: (cents: number | null) => void;
}

/** The lowest yearly salary the person agrees to. It is reported when the person leaves the field, not on every digit. */
export function MinimumSalaryPanel({ savedCents, onCommit }: MinimumSalaryPanelProps) {
        const [typedCents, setTypedCents] = useState(savedCents);

    return (
        <Panel variant="elevated" padding="lg" divided={false} title={useStrings("jobPreferences.minimumSalary")}>
            <Row gap="stack">
                <MoneyField.Root
                    className="flex-1"
                    value={typedCents}
                    min={MIN_SALARY_CENTS}
                    max={MAX_SALARY_CENTS}
                    onValueChange={(cents) => { setTypedCents(cents); }}
                    onValueCommitted={(cents) => { onCommit(cents); }}
                >
                    <MoneyField.Group size="lg">
                        <MoneyField.Input aria-label={useStrings("jobPreferences.minimumSalary")} placeholder={useStrings("jobPreferences.salaryPlaceholder")} />
                    </MoneyField.Group>
                </MoneyField.Root>
                <Text variant="body" as="span" color="secondary">{useStrings("jobPreferences.salaryUnit")}</Text>
            </Row>
        </Panel>
    );
}
