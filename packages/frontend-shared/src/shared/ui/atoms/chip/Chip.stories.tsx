import { Chip, type ChipProps } from "./Chip";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<ChipProps> = { title: "Status/Chip", component: Chip };
export default meta;

export const Neutral: Story<ChipProps> = { args: { tone: "neutral", children: "Draft" } };
export const Info: Story<ChipProps> = { args: { tone: "info", children: "Sent" } };
export const Attention: Story<ChipProps> = { args: { tone: "attention", children: "Interview" } };
export const Success: Story<ChipProps> = { args: { tone: "success", children: "Offer" } };
export const Danger: Story<ChipProps> = { args: { tone: "danger", children: "Rejected" } };
export const Dormant: Story<ChipProps> = { args: { tone: "dormant", children: "No reply" } };
export const Solid: Story<ChipProps> = { args: { tone: "dormant", treatment: "solid", children: "No reply" } };
export const Outline: Story<ChipProps> = { args: { tone: "info", treatment: "outline", children: "Sent" } };
export const SmallPill: Story<ChipProps> = { args: { tone: "neutral", size: "sm", shape: "pill", children: "Draft" } };
export const FixedWidthWithDot: Story<ChipProps> = { args: { tone: "success", fixedWidth: true, dot: true, children: "Offer" } };
