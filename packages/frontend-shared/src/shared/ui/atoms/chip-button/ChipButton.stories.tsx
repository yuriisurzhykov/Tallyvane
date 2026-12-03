import { Icon } from "../icon";
import { ChipButton, type ChipButtonProps } from "./ChipButton";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<ChipButtonProps> = { title: "Actions/ChipButton", component: ChipButton };
export default meta;

export const Status: Story<ChipButtonProps> = {
    args: { tone: "attention", fixedWidth: true, trailingIcon: <Icon name="chevronDown"/>, children: "Interview" },
};
export const Quiet: Story<ChipButtonProps> = { args: { tone: "neutral", children: "Sign out" } };
export const Disabled: Story<ChipButtonProps> = { args: { tone: "neutral", disabled: true, children: "Sign out" } };
