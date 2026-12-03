import { Toggle } from "./Toggle";

/** See `button/Button.stories.tsx` for why this local shape stands in for CSF3's real types. */
interface StoryMeta {
    readonly title: string;
    readonly component: typeof Toggle;
}

interface Story {
    readonly args: {
        readonly defaultPressed?: boolean;
        readonly disabled?: boolean;
        readonly size?: "md" | "lg";
        readonly dotTone?: "success" | "attention";
        readonly tone?: "success" | "attention";
        readonly children: string;
    };
}

const meta: StoryMeta = {
    title: "Actions/Toggle",
    component: Toggle,
};
export default meta;

export const Unpressed: Story = { args: { children: "Table view" } };
export const Pressed: Story = { args: { defaultPressed: true, children: "Table view" } };
export const Disabled: Story = { args: { disabled: true, children: "Table view" } };

export const Large: Story = { args: { size: "lg", children: "Remote" } };
export const LargeSelected: Story = { args: { size: "lg", defaultPressed: true, children: "Remote" } };
export const LeadingDot: Story = { args: { dotTone: "success", children: "Open to offers" } };
export const Tinted: Story = { args: { tone: "attention", defaultPressed: true, children: "Maybe" } };
export const LargeTintedWithDot: Story = { args: { size: "lg", dotTone: "success", tone: "success", defaultPressed: true, children: "Yes" } };
