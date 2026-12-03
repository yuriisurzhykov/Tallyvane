import { Button } from "../../atoms/button";
import { TypingDots } from "../../atoms/typing-dots";
import { MessageBubble } from "../../molecules/message-bubble";
import { MessageLog, type MessageLogProps } from "./MessageLog";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<MessageLogProps> = { title: "Conversation/MessageLog", component: MessageLog };
export default meta;

const exchange = [
    <MessageBubble key="question" side="bot" author="Assistant">What role are you looking for?</MessageBubble>,
    <MessageBubble key="answer" side="me" author="You">Frontend engineer, remote.</MessageBubble>,
];

export const Short: Story<MessageLogProps> = { args: { label: "Conversation", children: exchange } };
export const Typing: Story<MessageLogProps> = {
    args: { label: "Conversation", children: exchange, typing: <TypingDots label="Assistant is writing"/> },
};
export const QuickReply: Story<MessageLogProps> = {
    args: { label: "Conversation", children: exchange, quickReply: <Button tone="primary">Show me the roles</Button> },
};
export const Long: Story<MessageLogProps> = {
    args: {
        label: "Conversation",
        className: "h-[60dvh]",
        children: Array.from({ length: 30 }, (_, index) => (
            <MessageBubble key={ index } side={ index % 2 === 0 ? "bot" : "me" } author={ index % 2 === 0 ? "Assistant" : "You" }>
                Message { index + 1 }
            </MessageBubble>
        )),
    },
};
