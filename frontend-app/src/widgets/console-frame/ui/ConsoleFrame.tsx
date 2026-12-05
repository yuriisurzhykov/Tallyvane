import type { ReactNode } from "react";
import Link from "next/link";
import { Logo } from "frontend-shared/ui/logo";
import { ProductShell } from "frontend-shared/ui/product-shell";
import { Stack } from "frontend-shared/ui/stack";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { BackToScreenLink, type BackToScreenLinkProps } from "./BackToScreenLink";
import { CloseScreenLink } from "./CloseScreenLink";
import { OpenAccountLink } from "./OpenAccountLink";

/** The home leads to the account. Every other screen closes, and may also lead back to the screen it was opened from. */
export type ConsoleFrameNavigation =
    | { readonly kind: "home" }
    | {
          readonly kind: "screen";
          readonly closeHref: string;
          readonly back?: BackToScreenLinkProps;
          /** @default "content" */
          readonly backPlacement?: "content" | "header";
      };

export interface ConsoleFrameProps {
    readonly navigation: ConsoleFrameNavigation;
    /** @default "column" */
    readonly width?: "column" | "product" | "product-wide";
    /** Centres the content in the height under the header. @default false */
    readonly isCentered?: boolean;
    /** Keeps the end of the page clear of a `Dock` that the content draws. @default false */
    readonly leavesRoomForDock?: boolean;
    readonly children: ReactNode;
}

/** The frame of every signed-in screen: the wordmark, one way out at the end of the header, and the content. */
export async function ConsoleFrame({
    navigation,
    width = "column",
    isCentered = false,
    leavesRoomForDock = false,
    children,
}: ConsoleFrameProps) {
    const { strings } = await getServerConsoleI18n();
    const back = navigation.kind === "screen" ? navigation.back : undefined;
    const isBackInHeader = navigation.kind === "screen" && navigation.backPlacement === "header";

    return (
        <ProductShell
            skipLinkLabel={strings("common.skipToContent")}
            brand={
                <Link href={consolePaths.home} aria-label={strings("common.goHome")}>
                    <Logo text={strings("common.productName")} mark={strings("common.productMark")} />
                </Link>
            }
            actions={
                <>
                    {back !== undefined && isBackInHeader ? <BackToScreenLink {...back} /> : null}
                    {navigation.kind === "home" ? <OpenAccountLink /> : <CloseScreenLink href={navigation.closeHref} />}
                </>
            }
            width={width}
            centered={isCentered}
            // The shell reserves the room when it is given a floating dock; the dock itself is fixed and drawn by the content.
            {...(leavesRoomForDock ? { dock: null, dockPlacement: "floating" as const } : {})}
        >
            <Stack gap="stack">
                {back !== undefined && !isBackInHeader ? <BackToScreenLink {...back} /> : null}
                {children}
            </Stack>
        </ProductShell>
    );
}
