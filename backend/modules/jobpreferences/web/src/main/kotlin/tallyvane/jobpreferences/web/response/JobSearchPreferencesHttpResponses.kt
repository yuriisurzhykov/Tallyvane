package tallyvane.jobpreferences.web.response

import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import kotlin.uuid.Uuid

/**
 * Turns job preferences into the body the routes answer with, by reading them through [JobSearchPreferences.writeTo].
 */
internal class JobSearchPreferencesHttpResponses {
    fun of(preferences: JobSearchPreferences): JobSearchPreferencesHttpResponse {
        val reading = Reading()
        preferences.writeTo(reading)
        return JobSearchPreferencesHttpResponse(reading.salary, reading.regions, reading.positions)
    }

    override fun toString(): String = "JobSearchPreferencesHttpResponses"

    /**
     * Gathers what [JobSearchPreferences.writeTo] tells, for one response.
     */
    private class Reading : JobSearchPreferences.Record {
        var salary: Long? = null
        val regions = mutableListOf<String>()
        val positions = mutableListOf<String>()

        override fun preferences(account: Uuid, salaryFromCents: Long?) {
            salary = salaryFromCents
        }

        override fun region(name: String) {
            regions += name
        }

        override fun position(name: String) {
            positions += name
        }

        override fun toString(): String = "Reading"
    }
}
