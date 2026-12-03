import { TypingDots, type TypingDotsProps } from "./TypingDots";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    readonly tags?: readonly string[];
}

const meta: StoryMeta<TypingDotsProps> = { title: "Feedback/TypingDots", component: TypingDots };
export default meta;

export const Default: Story<TypingDotsProps> = { args: { label: "Assistant is writing" }, tags: ["no-visible-text"] };
export const Short: Story<TypingDotsProps> = { args: { label: "Writing" }, tags: ["no-visible-text"] };
