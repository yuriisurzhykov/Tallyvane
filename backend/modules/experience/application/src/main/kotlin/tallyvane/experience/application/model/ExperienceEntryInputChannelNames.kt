package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntryInputChannel

/**
 * The names the channels of the words go by outside this module.
 */
internal class ExperienceEntryInputChannelNames {
    fun nameOf(channel: ExperienceEntryInputChannel): String = when (channel) {
        ExperienceEntryInputChannel.Voice -> "voice"
        ExperienceEntryInputChannel.Typed -> "typed"
        ExperienceEntryInputChannel.DocumentImport -> "document_import"
        ExperienceEntryInputChannel.RequirementAnswer -> "requirement_answer"
        ExperienceEntryInputChannel.FactCorrection -> "fact_correction"
        ExperienceEntryInputChannel.ResumeLineEdit -> "resume_line_edit"
    }

    fun channelNamed(name: String): ExperienceEntryInputChannel? =
        ExperienceEntryInputChannel.entries.firstOrNull { nameOf(it) == name }

    override fun toString(): String = "ExperienceEntryInputChannelNames"
}
