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

export const Plain: Story<SectionProps> = { args: { title: "Experience", children: "Three roles in product design." } };
export const WithLead: Story<SectionProps> = { args: { title: "Experience", lead: "Roles from the last five years, newest first.", children: "Three roles in product design." } };
export const NestedLevel: Story<SectionProps> = { args: { title: "Skills", level: 3, children: "Interviewing, facilitation, research." } };
