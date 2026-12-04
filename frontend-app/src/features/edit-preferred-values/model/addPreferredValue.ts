/** The list with the new value at its end, or the same list when the value is blank or already there in any letter case. */
export function addPreferredValue(values: readonly string[], typedValue: string): readonly string[] {
    const newValue = typedValue.trim();
    const isAlreadyThere = values.some((value) => value.toLowerCase() === newValue.toLowerCase());
    return newValue === "" || isAlreadyThere ? values : [...values, newValue];
}
