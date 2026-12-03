import { Icon } from "../icon";
import { Tile, type TileProps } from "./Tile";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<TileProps> = { title: "Marks/Tile", component: Tile };
export default meta;

export const WithIcon: Story<TileProps> = { args: { children: <Icon name="briefcase"/> }, };
export const Initials: Story<TileProps> = { args: { size: "lg", children: "PR" } };
export const Face: Story<TileProps> = { args: { size: "xl", shape: "circle", tone: "strong", children: "AK" } };
export const Success: Story<TileProps> = { args: { size: "lg", tone: "success", children: <Icon name="shield" size="lg"/> } };
