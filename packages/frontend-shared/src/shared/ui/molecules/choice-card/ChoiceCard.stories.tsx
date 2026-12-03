import { Icon } from "../../atoms/icon";
import { RadioGroup } from "../radio-group";
import { ChoiceCard, type ChoiceCardProps } from "./ChoiceCard";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

/** A `ChoiceCard` only means something inside a `RadioGroup`, so the stories render a small group around the options. */
interface ChoiceCardDemoProps {
    readonly groupLabel: string;
    readonly defaultValue: string;
    readonly options: readonly ChoiceCardProps[];
}

function ChoiceCardDemo({ groupLabel, defaultValue, options }: ChoiceCardDemoProps) {
    return (
        <RadioGroup aria-label={ groupLabel } defaultValue={ defaultValue }>
            { options.map((option) => <ChoiceCard key={ option.value } { ...option }/>) }
        </RadioGroup>
    );
}

const meta: StoryMeta<ChoiceCardDemoProps> = { title: "Forms/ChoiceCard", component: ChoiceCardDemo };
export default meta;

export const Horizontal: Story<ChoiceCardDemoProps> = {
    args: {
        groupLabel: "Template",
        defaultValue: "classic",
        options: [
            { value: "classic", title: "Classic", note: "One column, serif headings", media: <Icon name="briefcase"/> },
            { value: "modern", title: "Modern", note: "Two columns, sans-serif headings", media: <Icon name="briefcase"/> },
        ],
    },
};

export const ThumbnailVertical: Story<ChoiceCardDemoProps> = {
    args: {
        groupLabel: "Template",
        defaultValue: "modern",
        options: [
            { value: "classic", title: "Classic", note: "One column, serif headings", media: <Icon name="briefcase"/>, mediaShape: "thumbnail", orientation: "vertical" },
            { value: "modern", title: "Modern", note: "Two columns, sans-serif headings", media: <Icon name="briefcase"/>, mediaShape: "thumbnail", orientation: "vertical" },
        ],
    },
};

export const WithoutNoteOrMedia: Story<ChoiceCardDemoProps> = {
    args: {
        groupLabel: "Mentor",
        defaultValue: "any",
        options: [
            { value: "any", title: "Any mentor" },
            { value: "same-field", title: "Same field" },
        ],
    },
};

export const Disabled: Story<ChoiceCardDemoProps> = {
    args: {
        groupLabel: "Template",
        defaultValue: "classic",
        options: [
            { value: "classic", title: "Classic", note: "One column, serif headings", media: <Icon name="briefcase"/> },
            { value: "modern", title: "Modern", note: "Not available on this plan", media: <Icon name="briefcase"/>, disabled: true },
        ],
    },
};
