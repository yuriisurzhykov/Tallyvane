import { MessageBubble, type MessageBubbleProps } from "./MessageBubble";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<MessageBubbleProps> = { title: "Conversation/MessageBubble", component: MessageBubble };
export default meta;

export const Bot: Story<MessageBubbleProps> = { args: { side: "bot", author: "Assistant", children: "Three new roles match your search." } };
export const Me: Story<MessageBubbleProps> = { args: { side: "me", author: "You", children: "Show me the remote ones." } };
export const WithCard: Story<MessageBubbleProps> = {
    args: {
        side: "bot",
        author: "Assistant",
        children: "This one fits your salary range.",
        card: <span className="text-small">Senior frontend engineer, remote</span>,
    },
};
