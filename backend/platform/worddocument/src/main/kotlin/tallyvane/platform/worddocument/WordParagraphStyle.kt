package tallyvane.platform.worddocument

/**
 * The four kinds of paragraph a résumé or a pasted vacancy text needs: a title, a heading, a bullet and running text.
 *
 * Only these kinds cross the port, so no caller learns a Word style name or a numbering definition.
 */
public enum class WordParagraphStyle { Title, Heading, Body, Bullet }
