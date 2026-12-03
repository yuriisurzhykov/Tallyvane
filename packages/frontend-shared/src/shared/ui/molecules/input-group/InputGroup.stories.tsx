import { Icon } from "../../atoms/icon";
import { IconButton } from "../../atoms/icon-button";
import { InputGroup, type InputGroupProps } from "./InputGroup";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    /** Opts out of the APCA suite's text-contrast check where the story has no visible text to measure. */
    readonly tags?: readonly string[];
}

const meta: StoryMeta<InputGroupProps> = { title: "Forms/InputGroup", component: InputGroup };
export default meta;

export const Unit: Story<InputGroupProps> = { args: { "aria-label": "Salary", size: "lg", placeholder: "120000", trailing: <span className="text-small">$ a year</span> } };
export const LeadingGlyph: Story<InputGroupProps> = { args: { "aria-label": "Job link", placeholder: "Paste a link", leading: <Icon name="attach"/> }, tags: ["no-visible-text"] };
export const WithAction: Story<InputGroupProps> = { args: { "aria-label": "Region", size: "lg", placeholder: "Add a region", trailing: <IconButton label="Add" tone="soft" size="sm"><Icon name="plus"/></IconButton> }, tags: ["no-visible-text"] };
