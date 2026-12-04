package tallyvane.platform.webpage

import java.net.URI

/**
 * What came back when a [WebPageFetcher] tried to read a page: the visible text, or the reason it could not.
 *
 * Every refusal is a value, so the caller can tell the person what went wrong without catching anything.
 */
public sealed interface WebPageFetchingOutcome {
    /**
     * The page was read. [text] is what a person would see, and [finalAddress] is where it came from after redirects.
     */
    public class Fetched(public val text: String, public val finalAddress: URI) : WebPageFetchingOutcome {
        override fun equals(other: Any?): Boolean =
            other is Fetched && text == other.text && finalAddress == other.finalAddress

        override fun hashCode(): Int = 31 * text.hashCode() + finalAddress.hashCode()

        override fun toString(): String = "WebPageFetchingOutcome.Fetched(textLength=${text.length})"
    }

    /**
     * The address leads to a private or local network, so the page was not requested.
     */
    public class Forbidden : WebPageFetchingOutcome {
        override fun equals(other: Any?): Boolean = other is Forbidden

        override fun hashCode(): Int = 0

        override fun toString(): String = "WebPageFetchingOutcome.Forbidden"
    }

    /**
     * The page could not be read: no connection, a server error, too many redirects or the time limit passed.
     */
    public class Unreachable : WebPageFetchingOutcome {
        override fun equals(other: Any?): Boolean = other is Unreachable

        override fun hashCode(): Int = 0

        override fun toString(): String = "WebPageFetchingOutcome.Unreachable"
    }

    /**
     * The page is larger than the platform reads, so the body was not kept.
     */
    public class TooLarge : WebPageFetchingOutcome {
        override fun equals(other: Any?): Boolean = other is TooLarge

        override fun hashCode(): Int = 0

        override fun toString(): String = "WebPageFetchingOutcome.TooLarge"
    }

    /**
     * The address answered with something that is not an HTML or plain text page, such as an image.
     */
    public class NotText : WebPageFetchingOutcome {
        override fun equals(other: Any?): Boolean = other is NotText

        override fun hashCode(): Int = 0

        override fun toString(): String = "WebPageFetchingOutcome.NotText"
    }
}
