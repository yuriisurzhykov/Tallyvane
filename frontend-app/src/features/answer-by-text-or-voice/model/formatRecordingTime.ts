/** «0:07», «1:20» */
export function formatRecordingTime(elapsedSeconds: number): string {
    return `${String(Math.floor(elapsedSeconds / 60))}:${String(elapsedSeconds % 60).padStart(2, "0")}`;
}
