import {
    ArrowDown, ArrowRight, ArrowUp, Briefcase, Check, ChevronDown, ChevronLeft, ChevronRight, ChevronsUpDown, Download, Eye, EyeOff,
    FileText, FolderOpen, Globe, History, Laptop, LayoutTemplate, LogOut, Mail, Mic, Minus, Monitor, Moon, Palette,
    Paperclip, Pencil, Play, Plus, Search, Shield, SlidersHorizontal, Smartphone, Sun, Upload, User, X, type LucideIcon,
} from "lucide-react";
// The file, not the `lib` barrel: the barrel holds a client hook, and `Icon` also renders on the server.
import { CONTROL_ICON_CLASS } from "../../../lib/control-icon-class";

const GLYPH = {
    arrowDown: ArrowDown,
    arrowRight: ArrowRight,
    arrowUp: ArrowUp,
    attach: Paperclip,
    back: ChevronLeft,
    briefcase: Briefcase,
    check: Check,
    chevronDown: ChevronDown,
    chevronRight: ChevronRight,
    chevronsUpDown: ChevronsUpDown,
    close: X,
    download: Download,
    edit: Pencil,
    eye: Eye,
    eyeOff: EyeOff,
    file: FileText,
    folder: FolderOpen,
    globe: Globe,
    history: History,
    laptop: Laptop,
    logout: LogOut,
    mail: Mail,
    mic: Mic,
    minus: Minus,
    monitor: Monitor,
    moon: Moon,
    palette: Palette,
    phone: Smartphone,
    play: Play,
    plus: Plus,
    search: Search,
    shield: Shield,
    sliders: SlidersHorizontal,
    sun: Sun,
    template: LayoutTemplate,
    upload: Upload,
    user: User,
} satisfies Record<string, LucideIcon>;

export type IconName = keyof typeof GLYPH;
export type IconSize = "md" | "lg";

/** `md` sits inside controls; `lg` stands on its own, in a drop area or a large tile. */
const SIZE_CLASS: Record<IconSize, string> = {
    md: CONTROL_ICON_CLASS,
    lg: "h-[calc(var(--control-icon)*1.5)] w-[calc(var(--control-icon)*1.5)]",
};

export interface IconProps {
    readonly name: IconName;
    /** @default "md" */
    readonly size?: IconSize;
    /** Layout only, per `COMPONENTS.md` §11. */
    readonly className?: string;
}

/**
 * Tier 0 — the one place the icon set is named, so the set can be swapped without touching a screen.
 *
 * Always decorative: an icon beside text repeats the text, and an icon alone sits inside a control that
 * already carries an accessible name (`IconButton` requires one). A glyph with a meaning of its own would
 * need its own prop, and nothing needs one yet.
 */
export function Icon({ name, size = "md", className }: IconProps) {
    const Glyph = GLYPH[name];
    return <Glyph aria-hidden="true" strokeWidth={1.8} className={[SIZE_CLASS[size], "shrink-0", className].filter(Boolean).join(" ")} />;
}
