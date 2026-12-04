"use client";

import type { ReactNode } from "react";
import { Drawer as BaseDrawer } from "@base-ui/react/drawer";
import { IconButton } from "../../atoms/icon-button";
import { Text } from "../../atoms/text";
import { Icon } from "../../atoms/icon";

/** See `Popover.tsx` for why `Trigger` is re-exported directly rather than wrapped with nothing to add. */
const DrawerTrigger = BaseDrawer.Trigger;

export type DrawerTriggerProps<Payload = unknown> = BaseDrawer.Trigger.Props<Payload>;

export type DrawerRootProps<Payload = unknown> = BaseDrawer.Root.Props<Payload>;

/**
 * The one place this module overrides a Base UI default: `swipeDirection`
 * defaults to `'down'` (a bottom sheet) upstream, but every drawer in this
 * product is the side creation panel (`COMPONENTS.md`, "the creation
 * surface"), so
 * `'right'` is this component's own default — still Base UI's real prop,
 * still overridable, just not left at an upstream default that would slide
 * the wrong way for every call site here.
 */
function DrawerRoot<Payload = unknown>({ swipeDirection = "right", ...props }: DrawerRootProps<Payload>) {
    return <BaseDrawer.Root swipeDirection={swipeDirection} {...props} />;
}

/**
 * Width is `--ds-component-drawer-width`. A layout *role* with one
 * consumer would trip DS102; the component token is the shape that rule
 * asks for. `inset: 0` stays a numeric zero — geometry that covers the
 * viewport, not a spacing decision, and `inset-0` compiles to nothing
 * because the adapter clears Tailwind's bare `--spacing` multiplier.
 */
const FULL_VIEWPORT_STYLE = { position: "fixed", inset: 0 } as const;

const POPUP_CLASS =
    "flex h-full max-w-full flex-col border-l border-border-subtle bg-surface-elevated text-body text-text-primary shadow-elevation3 outline-none transition-drawer data-[starting-style]:translate-x-full data-[ending-style]:translate-x-full";

/** The popup scrolls as a whole, unless a header has to stay put; then only the area under it scrolls. */
const SCROLLING_CLASS = "gap-stack overflow-y-auto p-stack";

/** Keeps lines of text readable in a panel wider than the reading column. */
const COLUMN_CLASS = "flex w-full max-w-(--layout-column-max-width) flex-col gap-stack";

export type DrawerWidth = "default" | "half";

export interface DrawerPopupOwnProps {
    readonly children: ReactNode;
    /** `half` is half the viewport. @default "default" */
    readonly width?: DrawerWidth;
    /** Stays in place while the children scroll under it; usually a `Drawer.Header`. */
    readonly header?: ReactNode;
    readonly className?: string;
}

export type DrawerPopupProps = DrawerPopupOwnProps & Omit<BaseDrawer.Popup.Props, "className" | "children">;

/**
 * Bundles `Portal` > `Backdrop` + `Viewport` > `Popup`: the same "reduce
 * boilerplate, keep behaviour real" reasoning as `Popover.Popup`. `modal`
 * defaults to `true` upstream (verified against `DrawerRoot.d.ts`), which is
 * exactly what makes this the load-bearing one — focus trap and page-scroll
 * lock both come from that default, not from anything written here.
 */
function DrawerPopup({ width = "default", header, className, children, ...rest }: DrawerPopupProps) {
    const hasHeader = header !== undefined;
    const isHalf = width === "half";
    const column = <div className={COLUMN_CLASS}>{children}</div>;

    return (
        <BaseDrawer.Portal>
            <BaseDrawer.Backdrop
                style={FULL_VIEWPORT_STYLE}
                className="z-scrim bg-surface-overlay transition-popover data-[starting-style]:opacity-0 data-[ending-style]:opacity-0"
            />
            <BaseDrawer.Viewport style={FULL_VIEWPORT_STYLE} className="z-modal flex items-stretch justify-end">
                <BaseDrawer.Popup
                    className={[POPUP_CLASS, hasHeader ? "" : SCROLLING_CLASS, isHalf ? "w-1/2" : "", className]
                        .filter(Boolean)
                        .join(" ")}
                    {...(isHalf ? {} : { style: { width: "var(--ds-component-drawer-width)" } })}
                    {...rest}
                >
                    {hasHeader ? (
                        <>
                            {header}
                            {/* Focusable, so the keyboard can scroll a body that holds only text. */}
                            <div tabIndex={0} className="min-h-0 flex-1 overflow-y-auto p-stack focus-visible:focus-ring">
                                {column}
                            </div>
                        </>
                    ) : isHalf ? (
                        column
                    ) : (
                        children
                    )}
                </BaseDrawer.Popup>
            </BaseDrawer.Viewport>
        </BaseDrawer.Portal>
    );
}

export interface DrawerTitleProps {
    readonly children: ReactNode;
    readonly className?: string;
}

/** Composes `Text` for the drawer's heading — see `Field.tsx` for the same `render={<Base... />}` pattern. */
function DrawerTitle({ children, className, ...rest }: DrawerTitleProps) {
    return (
        <Text variant="title2" render={<BaseDrawer.Title {...rest} />} {...(className ? { className } : {})}>
            {children}
        </Text>
    );
}

export interface DrawerDescriptionProps {
    readonly children: ReactNode;
    readonly className?: string;
}

function DrawerDescription({ children, className, ...rest }: DrawerDescriptionProps) {
    return (
        <Text
            variant="body"
            color="muted"
            render={<BaseDrawer.Description {...rest} />}
            {...(className ? { className } : {})}
        >
            {children}
        </Text>
    );
}

export interface DrawerCloseProps {
    /** The accessible name for the close button — required, per `IconButton`'s own contract. */
    readonly label: string;
    readonly className?: string;
}

/** Composes `IconButton` for the dismiss affordance — see `Popover.Close` for the same pattern. */
function DrawerClose({ label, className }: DrawerCloseProps) {
    return (
        <BaseDrawer.Close
            render={
                <IconButton label={label} tone="ghost" size="sm" {...(className ? { className } : {})}>
                    <Icon name="close" />
                </IconButton>
            }
        />
    );
}

export interface DrawerHeaderProps {
    /** The title. */
    readonly children: ReactNode;
    /** The accessible name of the close button. */
    readonly closeLabel: string;
    readonly className?: string;
}

/** The title at the start, the close button at the end and a line below. Pass it to `Drawer.Popup`'s `header`. */
function DrawerHeader({ children, closeLabel, className }: DrawerHeaderProps) {
    return (
        <div className={["shrink-0 border-b border-border-subtle p-stack", className].filter(Boolean).join(" ")}>
            <div className="flex min-h-(--control-height-lg) items-center justify-between gap-stack">
                <DrawerTitle className="min-w-0">{children}</DrawerTitle>
                <DrawerClose label={closeLabel} />
            </div>
        </div>
    );
}

/**
 * Tier 0 — the creation surface. By default (`ARCHITECTURE.md` §12.9,
 * ADR-102) a "new item" flow in the product is this component holding a
 * form. Behaviour — portal, focus trap while open, page-scroll lock,
 * dismiss-on-outside-click, Escape-to-close, focus return to the trigger on
 * close, and swipe-to-dismiss — is entirely Base UI's own
 * (`@base-ui/react/drawer`, ADR-031); load-bearing enough that
 * `Drawer.test.tsx` verifies the focus trap and the return directly rather
 * than assuming Base UI's `modal: true` default delivers them for free.
 */
export const Drawer = {
    Root: DrawerRoot,
    Trigger: DrawerTrigger,
    Popup: DrawerPopup,
    Header: DrawerHeader,
    Title: DrawerTitle,
    Description: DrawerDescription,
    Close: DrawerClose,
};
