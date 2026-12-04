package tallyvane.experience.application.model

/**
 * Everything a person has told about their work: the workplaces, and the facts that have none yet.
 */
public class WorkExperienceOverviewView(
    public val workplaces: List<WorkplaceOverviewView>,
    public val withoutWorkplace: List<FactOverviewView>,
) {
    override fun equals(other: Any?): Boolean = other is WorkExperienceOverviewView &&
        other.workplaces == workplaces &&
        other.withoutWorkplace == withoutWorkplace

    override fun hashCode(): Int = listOf(workplaces, withoutWorkplace).hashCode()

    override fun toString(): String =
        "WorkExperienceOverviewView(workplaces=${workplaces.size}, unplaced=${withoutWorkplace.size})"
}
