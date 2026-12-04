package tallyvane.jobapplications.domain.tracking

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/**
 * When a sent application counts as silent: the employer has not answered for two weeks since the status last changed.
 * Only a sent application can be silent by time; a silent status set by hand stays as it was set.
 */
public class SilentEmployerPolicy {
    /**
     * Whether an application with [status], last changed at [statusChangedAt], is silent at [now].
     */
    public fun isSilent(status: JobApplicationStatus, statusChangedAt: Instant, now: Instant): Boolean =
        status == JobApplicationStatus.Sent && now - statusChangedAt >= WAIT

    override fun toString(): String = "SilentEmployerPolicy"

    private companion object {
        val WAIT: Duration = 14.days
    }
}
