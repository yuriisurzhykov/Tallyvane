package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to `GET /workplace-experience/{id}`: the words behind the facts of the workplace.
 */
@Serializable
internal class WorkplaceExperienceHttpResponse(val entries: List<ExperienceEntryHttpResponse>)
