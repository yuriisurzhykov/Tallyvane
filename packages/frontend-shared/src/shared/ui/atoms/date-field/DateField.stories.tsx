import { DateField, DateTimeField, type DateFieldProps } from "./DateField";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
    readonly render?: (props: TProps) => React.ReactElement;
    /** A native input's value is not a DOM text node, so the APCA text check has nothing to measure. */
    readonly tags?: readonly string[];
}

const meta: StoryMeta<DateFieldProps> = { title: "Inputs/DateField", component: DateField };
export default meta;

export const Empty: Story<DateFieldProps> = { args: { "aria-label": "Posted on" }, tags: ["no-visible-text"] };
export const Filled: Story<DateFieldProps> = { args: { "aria-label": "Posted on", size: "lg", defaultValue: "2026-12-03" }, tags: ["no-visible-text"] };
export const DateAndTime: Story<DateFieldProps> = {
    args: { "aria-label": "Interview", defaultValue: "2026-12-03T14:30" },
    render: (props) => <DateTimeField {...props} />,
    tags: ["no-visible-text"],
};
export const Invalid: Story<DateFieldProps> = { args: { "aria-label": "Earliest start", "aria-invalid": "true" }, tags: ["no-visible-text"] };
export const Disabled: Story<DateFieldProps> = { args: { "aria-label": "Posted on", disabled: true, defaultValue: "2026-12-03" }, tags: ["no-visible-text"] };
