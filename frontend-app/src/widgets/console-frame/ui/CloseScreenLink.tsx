import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** Leaves the screen for the one it stands over. */
export async function CloseScreenLink({ href }: { readonly href: string }) {
    const { strings } = await getServerConsoleI18n();
    return (
        <IconButton tone="soft" label={strings("common.closeScreen")} render={<Link href={href} />}>
            <Icon name="close" />
        </IconButton>
    );
}
