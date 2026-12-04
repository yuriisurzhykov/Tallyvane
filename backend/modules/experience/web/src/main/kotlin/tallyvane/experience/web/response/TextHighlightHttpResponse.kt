package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * A quoted place in the words: from the character at [start] up to, not including, the one at [end].
 */
@Serializable
internal class TextHighlightHttpResponse(val start: Int, val end: Int)
