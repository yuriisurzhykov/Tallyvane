package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to `GET /work-experience`: the workplaces, and the facts that have none.
 */
@Serializable
internal class WorkExperienceHttpResponse(
    val workplaces: List<WorkplaceHttpResponse>,
    val withoutWorkplace: List<ExperienceFactHttpResponse>,
)
