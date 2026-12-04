package tallyvane.journal.web

import kotlinx.serialization.Serializable

/**
 * The summary in `GET /security-activity-summary`: how many notable entries the last [days] days hold. A count,
 * never the entries themselves.
 */
@Serializable
internal class SecurityActivitySummaryHttpResponse(val notableCount: Int, val days: Int)
