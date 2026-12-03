import { Text } from "../../atoms/text";
import { Section, type SectionProps } from "./Section";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<SectionProps> = { title: "Layout/Section", component: Section };
export default meta;

export const Plain: Story<SectionProps> = { args: { title: "Experience", children: <Text variant="body">Three roles in product design.</Text> } };
export const WithLead: Story<SectionProps> = { args: { title: "Experience", lead: "Roles from the last five years, newest first.", children: <Text variant="body">Three roles in product design.</Text> } };
export const NestedLevel: Story<SectionProps> = { args: { title: "Skills", level: 3, children: <Text variant="body">Interviewing, facilitation, research.</Text> } };
