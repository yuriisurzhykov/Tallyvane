import type { ReactNode } from "react";
import { Heading } from "../../atoms/heading";
import { Link } from "../../atoms/link";
import { Row } from "../../atoms/row";
import { Stack } from "../../atoms/stack";
import { Surface } from "../../atoms/surface";
import { Text } from "../../atoms/text";

export interface AuthLayoutLink {
    readonly href: string;
    readonly label: string;
}

export interface AuthLayoutProps {
    /** The product's mark, at the top of the page. */
    readonly brand: ReactNode;
    /** Set beside the brand, to tell one app's sign-in from another's. */
    readonly badge?: ReactNode;
    /** The page's one heading. */
    readonly title: string;
    /** One sentence under the heading. */
    readonly lead?: ReactNode;
    readonly children: ReactNode;
    /** The small links under the card. */
    readonly footerLinks?: readonly AuthLayoutLink[];
    /** Names the footer links, which makes them a navigation landmark; without it they are a plain row. */
    readonly footerLabel?: string;
    /** Layout and position only. */
    readonly className?: string;
}

/** Tier 2 — the page every signed-out screen shares: the brand, one card in the middle, the small links below. */
export function AuthLayout({ brand, badge, title, lead, children, footerLinks = [], footerLabel, className }: AuthLayoutProps) {
    const links =
        footerLinks.length > 0 ? (
            <Row gap="group-gap" className="justify-center">
                {footerLinks.map((link) => (
                    <Link key={link.href} href={link.href} className="text-small">
                        {link.label}
                    </Link>
                ))}
            </Row>
        ) : null;

    return (
        <Stack gap="section-gap" className={["min-h-screen bg-surface-inset p-section-gap", className].filter(Boolean).join(" ")}>
            {badge === undefined ? (
                brand
            ) : (
                <Row gap="inline">
                    {brand}
                    {badge}
                </Row>
            )}
            <Row gap="inline" className="flex-1 justify-center">
                <Surface variant="elevated" className="w-full max-w-(--ds-component-drawer-width) p-section-gap">
                    <Stack gap="group-gap">
                        <Stack gap="stack-tight">
                            <Heading level={1} variant="title1">
                                {title}
                            </Heading>
                            {lead !== undefined ? (
                                <Text variant="body" color="secondary">
                                    {lead}
                                </Text>
                            ) : null}
                        </Stack>
                        {children}
                    </Stack>
                </Surface>
            </Row>
            {links !== null && footerLabel !== undefined ? <nav aria-label={footerLabel}>{links}</nav> : links}
        </Stack>
    );
}
