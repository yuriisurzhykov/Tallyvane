package tallyvane.platform.llm.masking

import tallyvane.platform.kernel.Secret

/**
 * One personal value of an account, kept as a [Secret] so that it cannot reach a log line by accident.
 *
 * @property value The text as the account has it, such as a name or an address.
 * @property kind What the value is, which decides the label it gets.
 */
public class PersonalValue(public val value: Secret, public val kind: PersonalValueKind) {
    override fun equals(other: Any?): Boolean {
        val theirs = other as? PersonalValue ?: return false
        return theirs.value == value && theirs.kind == kind
    }

    override fun hashCode(): Int = 31 * value.hashCode() + kind.hashCode()

    override fun toString(): String = "PersonalValue($kind)"
}
