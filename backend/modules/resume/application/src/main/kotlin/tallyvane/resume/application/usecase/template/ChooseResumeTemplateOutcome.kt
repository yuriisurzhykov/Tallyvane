package tallyvane.resume.application.usecase.template

import tallyvane.platform.kernel.Failure
import tallyvane.resume.domain.resume.ResumeTemplate

/**
 * What choosing a template answers: the template now in use, or the reason it was not changed.
 */
public sealed interface ChooseResumeTemplateOutcome {
    /**
     * The resume takes [template] from now on.
     */
    public class Chosen(public val template: ResumeTemplate) : ChooseResumeTemplateOutcome {
        override fun equals(other: Any?): Boolean = other is Chosen && other.template == template

        override fun hashCode(): Int = template.hashCode()

        override fun toString(): String = "Chosen(${template.key})"
    }

    /**
     * The template was not changed.
     */
    public sealed interface Failed :
        ChooseResumeTemplateOutcome,
        Failure {
        /**
         * "There is no résumé for this vacancy yet." No resume of the account is built for the vacancy.
         */
        public class NotBuiltYet : Failed {
            override fun equals(other: Any?): Boolean = other is NotBuiltYet

            override fun hashCode(): Int = NotBuiltYet::class.hashCode()

            override fun toString(): String = "Failed.NotBuiltYet"
        }

        /**
         * "This template is not known." The spelling names no template.
         */
        public class UnknownTemplate : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownTemplate

            override fun hashCode(): Int = UnknownTemplate::class.hashCode()

            override fun toString(): String = "Failed.UnknownTemplate"
        }

        /**
         * "This résumé was sent and cannot be changed." The resume is frozen.
         */
        public class Frozen : Failed {
            override fun equals(other: Any?): Boolean = other is Frozen

            override fun hashCode(): Int = Frozen::class.hashCode()

            override fun toString(): String = "Failed.Frozen"
        }
    }
}
