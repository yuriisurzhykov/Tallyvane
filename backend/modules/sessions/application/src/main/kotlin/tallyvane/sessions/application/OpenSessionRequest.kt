package tallyvane.sessions.application

import tallyvane.platform.kernel.Secret
import tallyvane.platform.kernel.Surface
import tallyvane.sessions.domain.UserAgent

/**
 * What a browser asks for when it exchanges a completed sign-in for a session: the sign-in's secret, what the
 * browser said about itself, the door the request came through, and the city the network named, if it named one.
 *
 * Holds the attempt secret, so [toString] names only the door: a copy in a log line would be a leak.
 */
public class OpenSessionRequest(
    public val attempt: Secret?,
    public val agent: UserAgent,
    public val surface: Surface,
    public val city: String?,
) {
    override fun toString(): String = "OpenSessionRequest(surface=$surface)"
}
