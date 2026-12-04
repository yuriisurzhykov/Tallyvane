import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";

/** The person's account, at the end of the home header. */
export function OpenAccountLink() {
    const t = useConsoleStrings("common");
    return (
        <IconButton tone="soft" shape="round" label={t("openAccount")} render={<Link href={consolePaths.account} />}>
            <Icon name="user" />
        </IconButton>
    );
}
