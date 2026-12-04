import { redirect } from "next/navigation";
import { consolePaths } from "@/shared/config";

/** The old address of the journal. */
export default function OldActivityRoute(): never {
    redirect(consolePaths.signInJournal);
}
