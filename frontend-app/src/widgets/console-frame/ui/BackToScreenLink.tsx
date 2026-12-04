import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Icon } from "frontend-shared/ui/icon";

export interface BackToScreenLinkProps {
    readonly href: string;
    /** The name of the screen it leads to. */
    readonly label: string;
}

/** The way back to the screen this one was opened from. */
export function BackToScreenLink({ href, label }: BackToScreenLinkProps) {
    return (
        <Button
            tone="ghost"
            leadingIcon={<Icon name="back" />}
            nativeButton={false}
            render={<Link href={href} />}
            className="self-start"
        >
            {label}
        </Button>
    );
}
