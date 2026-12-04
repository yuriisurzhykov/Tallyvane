package tallyvane.experience.application

import tallyvane.experience.application.port.model.FollowUpQuestionWriter

/**
 * The fake judged by the same suite the model adapter is.
 */
class FollowUpQuestionWriterFakeSpec : FollowUpQuestionWriterConformance() {
    override fun fresh(): FollowUpQuestionWriter = FollowUpQuestionWriterFake()
}
