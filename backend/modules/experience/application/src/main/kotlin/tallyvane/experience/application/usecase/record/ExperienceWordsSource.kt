package tallyvane.experience.application.usecase.record

import kotlin.uuid.Uuid

/**
 * Where the words came from: the channel, the workplace the person had open and, when the words answer a question,
 * the detail it asked for and the entry it was about.
 */
public class ExperienceWordsSource(
    public val channel: String,
    public val answeringDetail: String?,
    public val workplaceId: Uuid?,
    public val answeringEntryId: Uuid?,
) {
    override fun toString(): String = "ExperienceWordsSource(workplace=$workplaceId, entry=$answeringEntryId)"
}
