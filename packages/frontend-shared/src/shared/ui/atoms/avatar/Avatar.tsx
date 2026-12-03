import type { ReactNode } from "react";
import { Avatar as BaseAvatar } from "@base-ui/react/avatar";
import { Tile, type TileSize, type TileTone } from "../tile";

export type AvatarSize = TileSize;

export interface AvatarRootOwnProps {
    /** @default "md" */
    readonly size?: AvatarSize;
    /** The colour behind the fallback. @default "neutral" */
    readonly tone?: TileTone;
    readonly children: ReactNode;
    readonly className?: string;
}

export type AvatarRootProps = AvatarRootOwnProps & Omit<BaseAvatar.Root.Props, "children" | "className">;

/** The box is `Tile`'s, as a circle; Base UI's root supplies the image-loading state inside it. */
function Root({ size = "md", tone = "neutral", children, className, ...rest }: AvatarRootProps) {
    return (
        <Tile size={ size } tone={ tone } shape="circle" { ...(className ? { className } : {}) } render={ <BaseAvatar.Root { ...rest }/> }>
            { children }
        </Tile>
    );
}

export interface AvatarImageOwnProps {
    readonly className?: string;
}

export type AvatarImageProps = AvatarImageOwnProps & Omit<BaseAvatar.Image.Props, "className">;

const IMAGE_CLASS = "h-full w-full object-cover";

function Image({ className, ...rest }: AvatarImageProps) {
    return <BaseAvatar.Image className={ [IMAGE_CLASS, className].filter(Boolean).join(" ") } { ...rest } />;
}

export interface AvatarFallbackOwnProps {
    /**
     * Whatever should show in place of a missing or failed image — initials
     * text, a generic person glyph, anything. Deliberately generic: see this
     * component's README for why `Avatar` itself does not compute initials
     * from a name.
     */
    readonly children: ReactNode;
    readonly className?: string;
}

export type AvatarFallbackProps = AvatarFallbackOwnProps & Omit<BaseAvatar.Fallback.Props, "children" | "className">;

// Type and colour come from the `Tile` around it.
const FALLBACK_CLASS = "flex h-full w-full items-center justify-center";

function Fallback({ children, className, ...rest }: AvatarFallbackProps) {
    return (
        <BaseAvatar.Fallback className={ [FALLBACK_CLASS, className].filter(Boolean).join(" ") } { ...rest }>
            { children }
        </BaseAvatar.Fallback>
    );
}

/**
 * Tier 0 — "one of only two round things in the system" (`COMPONENTS.md`'s
 * "Marks and identity" row; `Dot` is the other). Behaviour is Base UI's
 * `@base-ui/react/avatar` (ADR-031) end to end: `Fallback` already renders
 * exactly when there is no image, the image is still loading, or it failed
 * to load (verified against `AvatarFallback.js`'s own `enabled` condition,
 * `imageLoadingStatus !== 'loaded'`), so this wrapper adds no loading-state
 * logic of its own — only tokens, and the compound `Root`/`Image`/
 * `Fallback` surface Base UI already ships.
 */
export const Avatar = { Root, Image, Fallback };
