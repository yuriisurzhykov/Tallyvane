package tallyvane.resume.web

import tallyvane.catalog.contract.RoleTrack
import tallyvane.catalog.contract.SkillCatalog
import tallyvane.catalog.contract.SkillName
import tallyvane.catalog.contract.Station

/**
 * A [SkillCatalog] of three skills and one role, the same as the catalog fake the application tests use, for the
 * resume routes tests. The line check reads the skill names from it.
 */
class ResumeSkillCatalogFake : SkillCatalog {
    override fun skills(): List<SkillName> = listOf(
        SkillName("architecture", "Architecture"),
        SkillName("kotlin", "Kotlin"),
        SkillName("mentoring", "Mentoring"),
    )

    override fun roles(): List<RoleTrack> = listOf(
        RoleTrack(
            "staff-android",
            "Staff Android Engineer",
            listOf(Station("kotlin", 0.9), Station("architecture", 1.0), Station("mentoring", 0.7)),
        ),
    )

    override fun role(slug: String): RoleTrack? = roles().firstOrNull { it.slug == slug }

    override fun toString(): String = "ResumeSkillCatalogFake"
}
