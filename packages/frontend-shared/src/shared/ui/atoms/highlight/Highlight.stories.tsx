import { Highlight, type HighlightProps } from "./Highlight";

/** See `molecules/input-group/InputGroup.stories.tsx` for why this local shape stands in for CSF3's real types. */
interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<HighlightProps> = { title: "Marks/Highlight", component: Highlight };
export default meta;

export const Place: Story<HighlightProps> = { args: { category: "place", children: "Lisbon" } };
export const Pressable: Story<HighlightProps> = { args: { category: "tech", children: "React", onClick: () => undefined } };
export const Active: Story<HighlightProps> = { args: { category: "mentor", children: "Mentor", active: true, onClick: () => undefined } };
