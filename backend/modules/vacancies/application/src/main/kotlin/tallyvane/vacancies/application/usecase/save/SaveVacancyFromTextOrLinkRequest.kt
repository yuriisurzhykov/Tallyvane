package tallyvane.vacancies.application.usecase.save

import kotlin.uuid.Uuid

/**
 * Asks for the vacancy that [textOrLink] names to be saved for [account]. It is either the vacancy text itself
 * or one web address of the vacancy.
 */
public class SaveVacancyFromTextOrLinkRequest(public val account: Uuid, public val textOrLink: String) {
    override fun toString(): String = "SaveVacancyFromTextOrLinkRequest"
}
