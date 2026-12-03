import type { ReactNode } from "react";
import { Chip, type ChipTone } from "../chip";
import { Icon } from "../icon";
import { IconButton } from "../icon-button";

export type TagTone = ChipTone;

export interface TagProps {
    /** @default "neutral" */
    readonly tone?: TagTone;
    /** The content — a tech tag, a skill, or any other short removable value. */
    readonly children: ReactNode;
    /** Fires when the dismiss affordance is activated. Required: a `Tag` with no way to remove it is a `Chip`. */
    readonly onRemove: () => void;
    /** Accessible name for the dismiss button — Tier 0 owns no copy of its own. */
    readonly removeLabel: string;
    readonly className?: string;
}

/** A removable value: an outlined `Chip` holding its own remove button. What `MultiSelect` renders a choice as. */
export function Tag({ tone = "neutral", children, onRemove, removeLabel, className }: TagProps) {
    return (
        <Chip tone={ tone } treatment="outline" { ...(className ? { className } : {}) }>
            { children }
            <IconButton label={ removeLabel } tone="ghost" size="xs" onClick={ onRemove }>
                <Icon name="close"/>
            </IconButton>
        </Chip>
    );
}
