package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.command.MissingExperienceDeclarationCommand
import tallyvane.experience.contract.command.WorkExperienceRecordingCommand

/**
 * The two commands of the experience module that an answer or a decline to a requirement question writes through. They
 * are grouped so a use case takes one collaborator for both.
 */
public class ComparisonExperienceCommands(
    public val recording: WorkExperienceRecordingCommand,
    public val declarations: MissingExperienceDeclarationCommand,
) {
    override fun toString(): String = "ComparisonExperienceCommands"
}
