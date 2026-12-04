import type { ReactNode } from "react";
import { AuthLayout } from "frontend-shared/ui/auth-layout";
import { Logo } from "frontend-shared/ui/logo";
import { useAuthStrings } from "@/shared/i18n/auth";

const FOOTER_LINKS = [
    { key: "privacy", href: "https://tallyvane.com/privacy" },
    { key: "terms", href: "https://tallyvane.com/terms" },
    { key: "help", href: "https://tallyvane.com/help" },
] as const;

export interface AuthFrameProps {
    readonly title: string;
    /** One sentence under the title. */
    readonly lead: ReactNode;
    readonly children: ReactNode;
}

/** The page every signed-out screen shares: the mark, one card in the middle, the small links below. */
export function AuthFrame({ title, lead, children }: AuthFrameProps) {
    const t = useAuthStrings("auth");
    return (
        <AuthLayout
            brand={<Logo text={t("productName")} mark={t("mark")} />}
            title={title}
            lead={lead}
            footerLinks={FOOTER_LINKS.map((link) => ({ href: link.href, label: t(link.key) }))}
        >
            {children}
        </AuthLayout>
    );
}
