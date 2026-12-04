package tallyvane.experience.application.published

/**
 * How the model answered about the words of a draft, with the name each answer has in the contract.
 */
internal enum class ExperienceRecordingModelStatus(val contractName: String) {
    Heard("heard"),
    Unavailable("unavailable"),
    OverBudget("over_budget"),
}
