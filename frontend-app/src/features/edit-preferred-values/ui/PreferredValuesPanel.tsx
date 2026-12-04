"use client";

import { Grid } from "frontend-shared/ui/grid";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Surface } from "frontend-shared/ui/surface";
import { Text } from "frontend-shared/ui/text";
import { useConsoleStrings } from "@/shared/i18n";
import { addPreferredValue } from "../model/addPreferredValue";
import { AddPreferredValueForm } from "./AddPreferredValueForm";

/** The server refuses a longer list. */
const MAX_VALUE_COUNT = 20;

export interface PreferredValuesPanelProps {
    readonly title: string;
    readonly addLabel: string;
    readonly values: readonly string[];
    readonly onChange: (values: readonly string[]) => void;
}

/** A card with a list of short values: regions or positions. The caller keeps the list and saves it. */
export function PreferredValuesPanel({ title, addLabel, values, onChange }: PreferredValuesPanelProps) {
    return (
        <Panel variant="elevated" padding="lg" divided={false} title={title}>
            <Stack gap="stack">
                {values.length === 0 ? null : (
                    <Grid columns={3} gap="stack">
                        {values.map((value) => (
                            <PreferredValue
                                key={value}
                                value={value}
                                onRemove={() => { onChange(values.filter((kept) => kept !== value)); }}
                            />
                        ))}
                    </Grid>
                )}
                {values.length < MAX_VALUE_COUNT ? (
                    <AddPreferredValueForm
                        label={addLabel}
                        onAdd={(typedValue) => { onChange(addPreferredValue(values, typedValue)); }}
                    />
                ) : null}
            </Stack>
        </Panel>
    );
}

function PreferredValue({ value, onRemove }: { readonly value: string; readonly onRemove: () => void }) {
    const t = useConsoleStrings("jobPreferences");
    return (
        <Surface variant="inset">
            <Row gap="inline" className="py-inline pr-inline pl-stack">
                <Text variant="body" className="min-w-0 flex-1 break-words">{value}</Text>
                <IconButton tone="ghost" size="sm" label={t("removeValue", { value })} onClick={onRemove}>
                    <Icon name="close" />
                </IconButton>
            </Row>
        </Surface>
    );
}
