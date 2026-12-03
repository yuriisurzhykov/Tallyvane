import { Timeline, type TimelineProps } from "./Timeline";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<TimelineProps> = { title: "Lists/Timeline", component: Timeline };
export default meta;

export const History: Story<TimelineProps> = {
    args: {
        label: "History of Acme Analytics",
        items: [
            { id: "applied", date: "Mar 2, 2026", title: "Applied", note: "Sent through the careers page", tone: "info" },
            { id: "screen", date: "Mar 9, 2026", title: "Recruiter screen", note: "Thirty minutes with Dana", tone: "attention", current: true },
            { id: "interview", date: "Mar 20, 2026", title: "Technical interview", tone: "neutral" },
            { id: "offer", date: "Apr 2, 2026", title: "Offer", note: "Reply due in a week", tone: "success" },
        ],
    },
};

export const Single: Story<TimelineProps> = {
    args: {
        label: "History of Globex",
        items: [{ id: "applied", date: "Mar 2, 2026", title: "Applied", tone: "info", current: true }],
    },
};
