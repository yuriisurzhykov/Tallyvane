package tallyvane.resume.application.flow

import tallyvane.jobapplications.contract.command.ResumeBuiltHistoryCommand
import tallyvane.resume.application.port.storage.ResumeRepository

/**
 * Where the use cases that build or show a resume keep it, and where they tell the application it was built. Grouped
 * so a use case takes one collaborator for both.
 */
public class ResumeStorage(public val resumes: ResumeRepository, public val builtHistory: ResumeBuiltHistoryCommand) {
    override fun toString(): String = "ResumeStorage"
}
