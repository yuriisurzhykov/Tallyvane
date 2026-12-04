package tallyvane.vacancies.domain.requirement

/**
 * How much a vacancy insists on a requirement: a must-have, or something that would only be a plus.
 */
public enum class VacancyRequirementPriority(public val key: String) {
    /**
     * The vacancy asks for it outright.
     */
    Required("required"),

    /**
     * The vacancy would welcome it, but does not ask for it.
     */
    NiceToHave("nice_to_have"),
    ;

    public companion object {
        /**
         * The priority with the [key] storage and the API use for it, or null for a key that names none.
         */
        public fun keyed(key: String): VacancyRequirementPriority? = entries.firstOrNull { it.key == key }
    }
}
