package tallyvane.platform.webpage

/**
 * A [WebPageFetcher] that records every address it is asked for and answers with a fixed [outcome].
 *
 * Lives in `src/testFixtures` so other modules' tests can exercise code that reads pages without the network.
 */
public class WebPageFetcherFake(private val outcome: WebPageFetchingOutcome = WebPageFetchingOutcome.Unreachable()) :
    WebPageFetcher {
    private val recorded = mutableListOf<WebPageAddress>()

    /**
     * The addresses handed to [fetch], in the order they arrived.
     */
    public val requested: List<WebPageAddress>
        get() = recorded.toList()

    override suspend fun fetch(address: WebPageAddress): WebPageFetchingOutcome {
        recorded += address
        return outcome
    }
}
