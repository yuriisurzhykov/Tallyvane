import { Icon, type IconName } from "./Icon";

interface Meta {
    readonly title: string;
    readonly component: () => React.ReactElement;
}

const NAMES: readonly IconName[] = [
    "arrowDown", "arrowUp", "attach", "back", "briefcase", "check", "chevronDown", "chevronRight", "chevronsUpDown",
    "close", "download", "edit", "eye", "eyeOff", "file", "folder", "history", "laptop", "logout", "mail", "mic", "minus",
    "phone", "play", "plus", "search", "shield", "sliders", "template", "upload", "user",
];

function Gallery() {
    return (
        <ul className="flex flex-wrap gap-stack text-text-primary">
            {NAMES.map((name) => (
                <li key={name} className="flex items-center gap-inline">
                    <Icon name={name} />
                    <span className="text-small">{name}</span>
                </li>
            ))}
        </ul>
    );
}

const meta: Meta = { title: "Marks/Icon", component: Gallery };
export default meta;

export const AllGlyphs = {};
