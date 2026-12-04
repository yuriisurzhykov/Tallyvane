import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { useConsoleStrings } from "@/shared/i18n";

/** Leaves the screen for the one it stands over. */
export function CloseScreenLink({ href }: { readonly href: string }) {
    const t = useConsoleStrings("common");
    return (
        <IconButton tone="soft" label={t("closeScreen")} render={<Link href={href} />}>
            <Icon name="close" />
        </IconButton>
    );
}
