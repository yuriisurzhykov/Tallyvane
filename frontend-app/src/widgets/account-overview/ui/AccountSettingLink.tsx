import type { ReactNode } from "react";
import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { ListItem } from "frontend-shared/ui/list-item";
import { Tile } from "frontend-shared/ui/tile";

export interface AccountSettingLinkProps {
    readonly href: string;
    readonly title: string;
    readonly icon: ReactNode;
    /** The present value of the setting. Draws nothing until it is known. */
    readonly currentValue?: ReactNode;
}

/** One row of the account: what it is, how it stands now, and the way to its screen. */
export function AccountSettingLink({ href, title, icon, currentValue = null }: AccountSettingLinkProps) {
    return (
        <ListItem
            title={title}
            leading={<Tile shape="circle">{icon}</Tile>}
            meta={
                <>
                    {currentValue}
                    <Icon name="chevronRight" />
                </>
            }
            render={<Link href={href} />}
        />
    );
}
