import { useId, type ReactNode } from "react";
import { Radio } from "../../atoms/radio";
import { Tile, type TileShape } from "../../atoms/tile";
import { Text } from "../../atoms/text";

export type ChoiceCardMediaShape = "circle" | "thumbnail";
export type ChoiceCardOrientation = "horizontal" | "vertical";

export interface ChoiceCardProps {
    /** The option this card answers to inside a `RadioGroup`. */
    readonly value: string;
    /** The radio's accessible name. */
    readonly title: string;
    /** Shown under the title and read as the radio's description. */
    readonly note?: string;
    /** Decorative: hidden from assistive technology, so `title` is what gets announced. */
    readonly media?: ReactNode;
    /** @default "circle" */
    readonly mediaShape?: ChoiceCardMediaShape;
    /** @default "horizontal" */
    readonly orientation?: ChoiceCardOrientation;
    /** @default false */
    readonly disabled?: boolean;
    /** Layout and position only. */
    readonly className?: string;
}

const TILE_SHAPE: Record<ChoiceCardMediaShape, TileShape> = {
    circle: "circle",
    thumbnail: "square",
};

const ORIENTATION_CLASS: Record<ChoiceCardOrientation, string> = {
    horizontal: "flex-row items-center",
    vertical: "flex-col items-start",
};

/**
 * The whole card is the `label`, so a click anywhere on it reaches the radio's hidden native input. The checked and
 * disabled looks read the `data-checked` and `data-disabled` attributes Base UI puts on the radio.
 */
const CARD_CLASS =
    "flex cursor-pointer gap-inline rounded-card border border-border-default bg-surface-elevated p-stack transition-hover " +
    "has-[[data-checked]]:border-text-primary has-[[data-checked]]:bg-surface-inset " +
    "has-[[data-disabled]]:cursor-not-allowed has-[[data-disabled]]:opacity-60";

/**
 * Tier 1 — one large selectable option inside a `RadioGroup`. Checked state and arrow-key movement come from
 * `RadioGroup`; the card adds the wrapping `label`, the title and note, and an optional decorative media tile.
 *
 * Base UI would name the radio after any wrapping `label`, which here is the whole card. `aria-labelledby` points
 * at the title alone, so the name stays the title and the note stays the description.
 */
export function ChoiceCard({
    value,
    title,
    note,
    media,
    mediaShape = "circle",
    orientation = "horizontal",
    disabled = false,
    className,
}: ChoiceCardProps) {
    const id = useId();
    const titleId = `${ id }-title`;
    const noteId = `${ id }-note`;

    return (
        <label className={ [CARD_CLASS, ORIENTATION_CLASS[orientation], className].filter(Boolean).join(" ") }>
            { media !== undefined && (
                <Tile aria-hidden shape={ TILE_SHAPE[mediaShape] } size="xl">
                    { media }
                </Tile>
            ) }
            <span className="flex min-w-0 flex-1 flex-col gap-stack-tight">
                <Text id={ titleId } variant="bodyStrong" render={ <span/> }>{ title }</Text>
                { note !== undefined && <Text id={ noteId } variant="small" color="secondary">{ note }</Text> }
            </span>
            <Radio
                value={ value }
                disabled={ disabled }
                aria-labelledby={ titleId }
                aria-describedby={ note !== undefined ? noteId : undefined }
            />
        </label>
    );
}
