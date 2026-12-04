package tallyvane.vacancymatching.application.model.evaluation

import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage

/**
 * The model's answer before it is written: the key of the comparison, the coverages of the requirements the model was
 * asked about, and the stamp of the reads made before the model was called. The requirements it was not asked about
 * are read again when the answer is written.
 */
public class ComparisonDraft(
    public val key: ComparisonKey,
    public val asked: List<RequirementCoverage>,
    public val stamp: ComparisonStamp,
) {
    override fun toString(): String = "ComparisonDraft"
}
