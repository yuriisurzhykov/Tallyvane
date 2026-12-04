import type { components } from "frontend-shared/api";

type Wire = components["schemas"]["SecondFactorState"];

/**
 * What the signed-in person has set up as a second factor: nothing (or a set-up begun and not confirmed),
 * an authenticator that works, or one retired because a recovery code was spent, so that only the
 * remaining recovery codes work until it is set up again (ADR-093).
 */
export class Standing {
    private readonly wire: Wire;

    public constructor(wire: Wire) {
        this.wire = wire;
    }

    public isOff(): boolean {
        return this.wire.standing === "off";
    }

    public isActive(): boolean {
        return this.wire.standing === "active";
    }

    public isRetired(): boolean {
        return this.wire.standing === "retired";
    }

    /** Recovery codes still unspent. */
    public codesLeft(): number {
        return this.wire.recovery_codes_remaining;
    }

    /** When the authenticator in force was turned on, or `null` when the server does not know. */
    public turnedOnAt(): Date | null {
        return this.wire.turned_on_at === undefined ? null : new Date(this.wire.turned_on_at);
    }

    /** How many recovery codes were issued with the ones still left, or `null` when the server does not know. */
    public codesIssued(): number | null {
        return this.wire.recovery_codes_total ?? null;
    }
}
