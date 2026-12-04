import { redirect } from "next/navigation";
import { consolePaths } from "@/shared/config";

/** The old address of the authenticator code screen. */
export default function OldSecurityRoute(): never {
    redirect(consolePaths.authenticatorCode);
}
