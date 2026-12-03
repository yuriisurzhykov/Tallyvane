import { Avatar } from "../../atoms/avatar";
import { Chip } from "../../atoms/chip";
import { ChipButton } from "../../atoms/chip-button";
import { Icon } from "../../atoms/icon";
import { IconButton } from "../../atoms/icon-button";
import { Tile } from "../../atoms/tile";
import { ListItem, type ListItemProps } from "./ListItem";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<ListItemProps> = { title: "Lists/ListItem", component: ListItem };
export default meta;

const glyph = <Tile><Icon name="attach"/></Tile>;

export const Plain: Story<ListItemProps> = { args: { title: "Product designer", subtitle: "Remote, full time" } };
export const AsLink: Story<ListItemProps> = {
    args: {
        title: "Product designer",
        subtitle: "Remote, full time",
        leading: <Avatar.Root><Avatar.Fallback>AC</Avatar.Fallback></Avatar.Root>,
        meta: <Chip tone="info">Interview</Chip>,
        render: <a href="#application"/>,
    },
};
export const WithActions: Story<ListItemProps> = {
    args: { title: "resume.pdf", subtitle: "Added 2 May", leading: glyph, actions: <IconButton label="Add" tone="ghost" size="sm"><Icon name="plus"/></IconButton> },
};
export const WithPanel: Story<ListItemProps> = {
    args: { title: "Product designer", render: <button type="button"/>, panel: <ChipButton tone="success">Offer</ChipButton> },
};
export const Slim: Story<ListItemProps> = { args: { title: "Status changed", subtitle: "Applied to interview", meta: "2 May", density: "slim" } };
export const AsTile: Story<ListItemProps> = { args: { title: "Cover letter", subtitle: "PDF", leading: glyph, orientation: "tile", render: <button type="button"/> } };
export const Selected: Story<ListItemProps> = { args: { title: "This device", subtitle: "Lisbon", render: <button type="button"/>, selected: true } };
