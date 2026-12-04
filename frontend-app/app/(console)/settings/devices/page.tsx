import { redirect } from "next/navigation";
import { consolePaths } from "@/shared/config";

/** The old address of the devices screen. */
export default function OldDevicesRoute(): never {
    redirect(consolePaths.signedInDevices);
}
