import { Text } from "../../atoms/text";
import { List, type ListProps } from "./List";

/** See `panel/Panel.stories.tsx` for why this local shape stands in for CSF3's real types. */
interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<ListProps> = { title: "Lists/List", component: List };
export default meta;

const rows = [
    <Text key="first" variant="body" render={<span />}>{"Product designer, Tallinn"}</Text>,
    <Text key="second" variant="body" render={<span />}>{"Frontend engineer, remote"}</Text>,
    <Text key="third" variant="body" render={<span />}>{"Design lead, Berlin"}</Text>,
];

export const Grouped: Story<ListProps> = { args: { label: "Saved searches", variant: "grouped", children: rows } };
export const Separate: Story<ListProps> = { args: { label: "Saved searches", variant: "separate", children: rows } };
export const Plain: Story<ListProps> = { args: { label: "Saved searches", variant: "plain", children: rows } };
