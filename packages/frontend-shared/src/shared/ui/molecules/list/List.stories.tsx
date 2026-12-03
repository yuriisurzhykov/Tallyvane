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
    <span key="first">{"Product designer, Tallinn"}</span>,
    <span key="second">{"Frontend engineer, remote"}</span>,
    <span key="third">{"Design lead, Berlin"}</span>,
];

export const Grouped: Story<ListProps> = { args: { label: "Saved searches", variant: "grouped", children: rows } };
export const Separate: Story<ListProps> = { args: { label: "Saved searches", variant: "separate", children: rows } };
export const Plain: Story<ListProps> = { args: { label: "Saved searches", variant: "plain", children: rows } };
