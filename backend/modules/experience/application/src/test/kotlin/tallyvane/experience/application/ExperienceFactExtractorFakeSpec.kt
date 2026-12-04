package tallyvane.experience.application

import tallyvane.experience.application.port.model.ExperienceFactExtractor

/**
 * The fake judged by the same suite the model adapter is.
 */
class ExperienceFactExtractorFakeSpec : ExperienceFactExtractorConformance() {
    override fun fresh(): ExperienceFactExtractor = ExperienceFactExtractorFake()
}
