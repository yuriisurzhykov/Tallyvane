import { Icon } from "../icon";
import { Tile, type TileProps } from "./Tile";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    /** No visible text. Opts out of the APCA suite's text-contrast check, which has nothing to measure here. */
    readonly tags?: readonly string[];
}

const meta: StoryMeta<TileProps> = { title: "Marks/Tile", component: Tile };
export default meta;

/** An icon only: the glyph is not text, so there is nothing for the contrast check to measure. */
export const WithIcon: Story<TileProps> = { args: { children: <Icon name="briefcase"/> }, tags: ["no-visible-text"] };
export const Initials: Story<TileProps> = { args: { size: "lg", children: "PR" } };
export const Face: Story<TileProps> = { args: { size: "xl", shape: "circle", tone: "strong", children: "AK" } };
/** An icon only, as in the success state of a row. */
export const Success: Story<TileProps> = {
    args: { size: "lg", tone: "success", children: <Icon name="shield" size="lg"/> },
    tags: ["no-visible-text"],
};
