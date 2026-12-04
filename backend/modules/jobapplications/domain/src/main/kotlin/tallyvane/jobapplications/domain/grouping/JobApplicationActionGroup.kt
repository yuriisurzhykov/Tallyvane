package tallyvane.jobapplications.domain.grouping

/**
 * What an application asks of the person: an answer or a step now, a reply still awaited, or nothing left to do.
 * [key] is how the API spells the group.
 */
public enum class JobApplicationActionGroup(public val key: String) {
    NeedsAction("needs_action"),
    AwaitingReply("awaiting_reply"),
    Closed("closed"),
}
