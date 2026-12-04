"use client";

import { useDevices } from "@/entities/device";

/** On how many devices the person is signed in. */
export function SignedInDeviceCount() {
    const { state } = useDevices();
    return state.status === "ready" ? state.devices.length : null;
}
