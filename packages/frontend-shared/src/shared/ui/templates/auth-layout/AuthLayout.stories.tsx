import { Badge } from "../../atoms/badge";
import { Logo } from "../../atoms/logo";
import { Text } from "../../atoms/text";
import { AuthLayout, type AuthLayoutProps } from "./AuthLayout";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<AuthLayoutProps> = { title: "Templates/AuthLayout", component: AuthLayout };
export default meta;

const footerLinks = [
    { href: "/privacy", label: "Privacy" },
    { href: "/terms", label: "Terms" },
    { href: "/help", label: "Help" },
];

export const Default: Story<AuthLayoutProps> = {
    args: {
        brand: <Logo text="Acme Corp" mark="A" />,
        title: "Sign in",
        lead: "Use the account you signed up with.",
        footerLinks,
        footerLabel: "Legal and help",
        children: <Text variant="body">The sign-in form renders here.</Text>,
    },
};

export const WithBadge: Story<AuthLayoutProps> = {
    args: { ...Default.args, badge: <Badge tone="attention">admin</Badge> },
};

export const CardOnly: Story<AuthLayoutProps> = {
    args: { brand: <Logo text="Acme Corp" />, title: "Sign in", children: <Text variant="body">The sign-in form renders here.</Text> },
};
