package tallyvane.platform.webpage

/**
 * Reads the visible text of a web page.
 *
 * The one place the platform talks to the open web. An implementation answers every problem with a
 * [WebPageFetchingOutcome] and does not throw for a bad page or a refused address.
 */
public interface WebPageFetcher {
    /**
     * Reads the page at [address] and says what came of it.
     */
    public suspend fun fetch(address: WebPageAddress): WebPageFetchingOutcome
}
