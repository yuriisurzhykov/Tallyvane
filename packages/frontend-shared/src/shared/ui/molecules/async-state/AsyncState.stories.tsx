import { Text } from "../../atoms/text";
import { EmptyState } from "../empty-state";
import { AsyncState, type AsyncStateProps } from "./AsyncState";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<AsyncStateProps> = { title: "Feedback/AsyncState", component: AsyncState };
export default meta;

export const Loading: Story<AsyncStateProps> = { args: { status: "loading", loadingLabel: "Loading devices…", errorMessage: "Could not load your devices." } };
export const Failed: Story<AsyncStateProps> = {
    args: { status: "error", loadingLabel: "Loading devices…", errorMessage: "Could not load your devices.", retryLabel: "Try again", onRetry: () => undefined },
};
export const ErrorWithoutRetry: Story<AsyncStateProps> = {
    args: { status: "error", loadingLabel: "Loading devices…", errorMessage: "Could not load your devices." },
};
export const Empty: Story<AsyncStateProps> = {
    args: { status: "empty", loadingLabel: "Loading devices…", errorMessage: "Could not load.", empty: <EmptyState title="No devices yet" description="Devices you sign in on appear here." /> },
};
export const Ready: Story<AsyncStateProps> = { args: { status: "ready", loadingLabel: "Loading devices…", errorMessage: "Could not load.", children: <Text variant="body" render={<span />}>Content</Text> } };
