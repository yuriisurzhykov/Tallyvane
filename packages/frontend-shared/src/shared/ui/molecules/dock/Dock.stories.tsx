import { Button } from "../../atoms/button";
import { Text } from "../../atoms/text";
import { Dock, type DockProps } from "./Dock";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<DockProps> = { title: "Layout/Dock", component: Dock };
export default meta;

export const ThreeActions: Story<DockProps> = {
    args: {
        label: "Main actions",
        children: (
            <>
                <Button tone="neutral">Save</Button>
                <Button tone="neutral">Share</Button>
                <Button tone="primary">Apply</Button>
            </>
        ),
    },
};

export const TwoActions: Story<DockProps> = {
    args: {
        label: "Main actions",
        columns: 2,
        children: (
            <>
                <Button tone="neutral">Back</Button>
                <Button tone="primary">Continue</Button>
            </>
        ),
    },
};

export const WithTitle: Story<DockProps> = {
    args: {
        label: "Main actions",
        title: "Next step",
        columns: 2,
        children: (
            <>
                <Button tone="neutral">Skip</Button>
                <Button tone="primary">Start</Button>
            </>
        ),
    },
};

export const WithAbove: Story<DockProps> = {
    args: {
        label: "Main actions",
        title: "Next step",
        above: <Text variant="small" color="secondary">Two things are still open.</Text>,
        columns: 1,
        children: <Button tone="primary">Continue</Button>,
    },
};
