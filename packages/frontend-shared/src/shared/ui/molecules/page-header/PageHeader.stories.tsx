import { Icon } from "../../atoms/icon";
import { IconButton } from "../../atoms/icon-button";
import { PageHeader, type PageHeaderProps } from "./PageHeader";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<PageHeaderProps> = { title: "Layout/PageHeader", component: PageHeader };
export default meta;

export const TitleOnly: Story<PageHeaderProps> = { args: { title: "Applications" } };
export const WithEyebrowAndSubtitle: Story<PageHeaderProps> = { args: { eyebrow: "Search", title: "Saved jobs", subtitle: "Roles to come back to." } };
export const WithBackAndAction: Story<PageHeaderProps> = { args: { title: "Senior engineer", back: <IconButton label="Back" tone="ghost"><Icon name="back"/></IconButton>, action: <IconButton label="More options" tone="soft"><Icon name="chevronDown"/></IconButton> } };
export const Centred: Story<PageHeaderProps> = { args: { align: "center", eyebrow: "Profile", title: "Your résumé", subtitle: "The version you send out.", back: <IconButton label="Back" tone="ghost"><Icon name="back"/></IconButton> } };
