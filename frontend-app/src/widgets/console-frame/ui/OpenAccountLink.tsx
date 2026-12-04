import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** The person's account, at the end of the home header. */
export async function OpenAccountLink() {
    const { strings } = await getServerConsoleI18n();
    return (
        <IconButton tone="soft" shape="round" label={strings("common.openAccount")} render={<Link href={consolePaths.account} />}>
            <Icon name="user" />
        </IconButton>
    );
}
