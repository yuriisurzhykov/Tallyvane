import { Highlight, type HighlightProps } from "./Highlight";
import { Text } from "../text";

/** See `molecules/input-group/InputGroup.stories.tsx` for why this local shape stands in for CSF3's real types. */
interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    readonly render: (props: TProps) => React.ReactElement;
}

const meta: StoryMeta<HighlightProps> = { title: "Marks/Highlight", component: Highlight };
export default meta;

/** A highlight takes its text style from the sentence around it, so the stories show it inside one. */
function inSentence(props: HighlightProps) {
    return (
        <Text variant="body">
            Two years with <Highlight { ...props }/> on the team.
        </Text>
    );
}

export const Place: Story<HighlightProps> = { args: { category: "place", children: "Lisbon" }, render: inSentence };
export const Pressable: Story<HighlightProps> = {
    args: { category: "tech", children: "React", onClick: () => undefined },
    render: inSentence,
};
export const Active: Story<HighlightProps> = {
    args: { category: "mentor", children: "Mentor", active: true, onClick: () => undefined },
    render: inSentence,
};
