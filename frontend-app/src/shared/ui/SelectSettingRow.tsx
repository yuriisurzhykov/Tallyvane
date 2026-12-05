"use client";

import type { ReactNode } from "react";
import { ListItem } from "frontend-shared/ui/list-item";
import { Select } from "frontend-shared/ui/select";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { Tile } from "frontend-shared/ui/tile";

export interface SelectSettingOption<Value extends string> {
    readonly value: Value;
    readonly label: string;
    readonly icon?: ReactNode;
}

export interface SelectSettingRowProps<Value extends string> {
    /** What the setting is: the row's text and the dropdown's accessible name. */
    readonly title: string;
    readonly icon: ReactNode;
    /** `null` while the present choice is not known yet; the dropdown then shows nothing. */
    readonly value: Value | null;
    readonly options: readonly SelectSettingOption<Value>[];
    readonly onChange: (value: Value) => void;
    /** @default false */
    readonly isDisabled?: boolean;
    /** Shown under the row, such as a failure to save. */
    readonly panel?: ReactNode;
}

/** One setting changed in place: what it is, and a dropdown with its choices. Every dropdown has the same width. */
export function SelectSettingRow<Value extends string>({
    title,
    icon,
    value,
    options,
    onChange,
    isDisabled = false,
    panel,
}: SelectSettingRowProps<Value>) {
    const selected = options.find((option) => option.value === value);

    return (
        <ListItem
            title={title}
            leading={<Tile shape="circle">{icon}</Tile>}
            actions={
                <Stack gap="inline-tight" className="w-[calc(var(--control-height-md)*5)]">
                    <Select.Root
                        value={value}
                        disabled={isDisabled}
                        onValueChange={(next) => { if (next !== null) onChange(next); }}
                    >
                        <Select.Trigger aria-label={title}>
                            <Select.Value>{() => (selected ? <OptionText option={selected} /> : null)}</Select.Value>
                            <Select.Icon />
                        </Select.Trigger>
                        {/* A plain dropdown: laid over the trigger, the list is cut off at the bottom of the window. */}
                        <Select.Popup alignItemWithTrigger={false} sideOffset={8}>
                            {options.map((option) => (
                                <Select.Item key={option.value} value={option.value} label={option.label}>
                                    <OptionText option={option} />
                                </Select.Item>
                            ))}
                        </Select.Popup>
                    </Select.Root>
                </Stack>
            }
            panel={panel}
        />
    );
}

function OptionText<Value extends string>({ option }: { readonly option: SelectSettingOption<Value> }) {
    return (
        <Text variant="body" as="span" className="flex items-center gap-inline-tight">
            {option.icon}
            {option.label}
        </Text>
    );
}
