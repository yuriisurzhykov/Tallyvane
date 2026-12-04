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

/** A bubble colours its own text, so the content sets only a text style and inherits the colour. */
export const Bot: Story<MessageBubbleProps> = {
    args: { side: "bot", author: "Assistant", children: <span className="text-body">Three new roles match your search.</span> },
};
export const Me: Story<MessageBubbleProps> = {
    args: { side: "me", author: "You", children: <span className="text-body">Show me the remote ones.</span> },
};
export const WithCard: Story<MessageBubbleProps> = {
    args: {
        side: "bot",
        author: "Assistant",
        children: <span className="text-body">This one fits your salary range.</span>,
        card: <span className="text-small">Senior frontend engineer, remote</span>,
    },
};
