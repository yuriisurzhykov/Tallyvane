package tallyvane.platform.llm.masking

/**
 * What a personal value is, so that its label says it: `[[email:1]]` for an address, `[[name:1]]` for a name.
 */
public enum class PersonalValueKind {
    Name,
    Email,
    Phone,
    Address,
    Link,
}
