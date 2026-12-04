package tallyvane.interviewpreparation.domain.briefing

import kotlin.uuid.Uuid

/**
 * The briefing a person has for one of their applications, with the fingerprint of the input it was written from.
 * It is written again only when that input changes, so the fingerprint says whether it is still the current one.
 */
public class InterviewBriefing private constructor(
    private val account: Uuid,
    private val applicationId: Uuid,
    private val sections: InterviewBriefingSections,
    private val inputFingerprint: String,
) {
    /**
     * Whether the briefing was written from the input whose fingerprint is [fingerprint].
     */
    public fun isStillValidFor(fingerprint: String): Boolean = inputFingerprint == fingerprint

    /**
     * Hands the state of the briefing to [record]; the briefing keeps it private otherwise.
     */
    public fun writeTo(record: Record) {
        record.briefing(account, applicationId, inputFingerprint)
        record.sections(sections)
    }

    override fun equals(other: Any?): Boolean = other is InterviewBriefing &&
        other.account == account &&
        other.applicationId == applicationId &&
        other.sections == sections &&
        other.inputFingerprint == inputFingerprint

    override fun hashCode(): Int = listOf(account, applicationId, sections, inputFingerprint).hashCode()

    override fun toString(): String = "InterviewBriefing($applicationId)"

    /**
     * Receives the state of a briefing when it is written out, one call for its identity and one for its text.
     */
    public interface Record {
        public fun briefing(account: Uuid, applicationId: Uuid, inputFingerprint: String)

        public fun sections(sections: InterviewBriefingSections)
    }

    public companion object {
        /**
         * A briefing written just now from the input whose fingerprint is [inputFingerprint].
         */
        @Suppress("LongParameterList") // the four parts of a briefing are not grouped anywhere else
        public fun made(
            account: Uuid,
            applicationId: Uuid,
            sections: InterviewBriefingSections,
            inputFingerprint: String,
        ): InterviewBriefing = InterviewBriefing(account, applicationId, sections, inputFingerprint)

        /**
         * The briefing as it was stored, with the fingerprint of the input it was written from.
         */
        @Suppress("LongParameterList") // the four parts of a briefing are not grouped anywhere else
        public fun restore(
            account: Uuid,
            applicationId: Uuid,
            sections: InterviewBriefingSections,
            inputFingerprint: String,
        ): InterviewBriefing = InterviewBriefing(account, applicationId, sections, inputFingerprint)
    }
}
