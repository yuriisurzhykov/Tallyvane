/** «NP» for «Northwind Pay», «Pr» for «Proseware», an empty text for an empty name. */
export function selectNameInitials(name: string): string {
    const words = name.trim().split(/\s+/);
    const firstWord = words[0] ?? "";
    const secondWord = words[1];
    return secondWord === undefined ? firstWord.slice(0, 2) : `${firstWord.charAt(0)}${secondWord.charAt(0)}`.toUpperCase();
}
