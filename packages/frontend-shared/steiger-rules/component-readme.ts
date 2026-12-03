import { basename } from "node:path";
import { getLayers, getSegments } from "@feature-sliced/filesystem";
import type { File, Folder, PartialDiagnostic, Rule } from "@steiger/toolkit";

const REQUIRED_FILES = ["README.md", "index.ts"] as const;

/**
 * `File`/`Folder` from `@feature-sliced/filesystem` expose only `path` and
 * `type` — no `name` — so the filename has to be pulled out of `path`
 * ourselves. Matching with a hardcoded `/` separator broke on Windows,
 * where `path` uses `\`: verified empirically (a manual tree walk found
 * `theme/README.md` correctly; the real Steiger CLI run still reported
 * `theme` as missing one) before reaching for `path.basename`, which is
 * separator-agnostic by construction rather than a second hardcoded guess.
 */
function hasFile(folder: Folder, name: string): boolean {
    return folder.children.some((child: File | Folder) => child.type === "file" && basename(child.path) === name);
}

/** The atomic-design levels, plus the one folder under `shared/ui` that is not a component. */
const LEVELS = new Set(["atoms", "molecules", "organisms", "templates"]);
const NOT_COMPONENTS = new Set(["theme"]);

/**
 * `shared/ui` holds atomic-design level folders (and `theme`), and every component directory inside a level has a
 * public API (`index.ts`, which `fsd/public-api` no longer reaches at this depth) and a live, colocated `README.md`
 * (`development-methodology.mdc` §3, `component-authoring/SKILL.md` §7). Modeled on
 * `@feature-sliced/steiger-plugin`'s own `fsd/public-api` rule. Which level may import which is
 * `.dependency-cruiser.cjs`'s job.
 */
const componentReadme = {
    name: "local/component-readme" as const,
    check(root: Folder) {
        const diagnostics: PartialDiagnostic[] = [];
        const layers = getLayers(root);
        const shared = layers.shared;
        if (!shared) return { diagnostics };

        const segments = getSegments(shared);
        const ui = segments.ui;
        if (ui?.type !== "folder") return { diagnostics };

        for (const child of ui.children) {
            if (child.type !== "folder" || NOT_COMPONENTS.has(basename(child.path))) continue;
            if (!LEVELS.has(basename(child.path))) {
                diagnostics.push({
                    message: `${child.path} is not an atomic-design level — a component belongs in atoms/, molecules/, organisms/ or templates/.`,
                    location: { path: child.path },
                });
                continue;
            }
            for (const component of child.children) {
                if (component.type !== "folder") continue;
                for (const name of REQUIRED_FILES) {
                    if (hasFile(component, name)) continue;
                    diagnostics.push({
                        message: `${component.path} is missing ${name} — every shared/ui component has a public API and a live, colocated README (development-methodology.mdc §3).`,
                        location: { path: component.path },
                    });
                }
            }
        }

        return { diagnostics };
    },
} satisfies Rule;

export default componentReadme;
