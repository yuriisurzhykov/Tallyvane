package tallyvane.server.config

import org.slf4j.event.Level
import tallyvane.platform.kernel.Environment
import tallyvane.platform.kernel.Secret
import tallyvane.platform.persistence.DEFAULT_SIZE
import tallyvane.platform.persistence.DatabaseAccess
import java.nio.file.InvalidPathException
import java.nio.file.Path

/**
 * Reads [Configuration] out of the process environment, and refuses the whole of it at once.
 *
 * Two properties a caller can rely on. A refusal lists **every** variable that is missing or
 * unusable, so one failed start is enough to learn everything that has to be fixed. And a refusal
 * never quotes a value, only the name of the variable and what was expected of it — the message is
 * read by whoever is fixing a deploy, and it must be safe to paste.
 *
 * @param environment where the values come from.
 */
public class EnvironmentConfiguration(private val environment: Environment) {
    /**
     * @return the settings, all of them valid.
     * @throws IllegalStateException naming **every** variable that is missing or unusable.
     */
    public fun read(): Configuration {
        val faults = mutableListOf<String>()
        // Optional. Blank is absent; a value that is not a file path is refused, and its text is not quoted back.
        val typstProgram = environment.read(RESUME_TYPST_PROGRAM)?.takeIf { it.isNotBlank() }?.let { raw ->
            try {
                Path.of(raw)
            } catch (expected: InvalidPathException) {
                // The value is deliberately not quoted: the message is pasted into logs and must not echo it.
                faults += "$RESUME_TYPST_PROGRAM is not a valid file path"
                null
            }
        }
        val settings =
            Configuration(
                database =
                DatabaseAccess(
                    url = text(URL, faults),
                    user = text(USER, faults),
                    password = Secret(text(PASSWORD, faults)),
                ),
                pool = number(POOL, DEFAULT_SIZE, MIN_POOL..MAX_POOL, faults),
                port = number(PORT, DEFAULT_PORT, MIN_PORT..MAX_PORT, faults),
                level = level(faults),
                healthToken = token(faults),
                signIn = signIn(faults),
                model = model(faults),
                speechRecognition = speechRecognition(),
                // Optional, and a positive whole number. Absent means ResumeConfiguration.DEFAULT_LINES_PER_WORKPLACE.
                resume = ResumeConfiguration(
                    linesPerWorkplace = number(
                        RESUME_LINES_PER_WORKPLACE,
                        ResumeConfiguration.DEFAULT_LINES_PER_WORKPLACE,
                        1..Int.MAX_VALUE,
                        faults,
                    ),
                    typstProgram = typstProgram,
                ),
            )
        check(faults.isEmpty()) {
            faults.joinToString(separator = "\n", prefix = "Refusing to start.\n") { "  - $it" }
        }
        return settings
    }

    /**
     * A mandatory value. Blank counts as absent, so whitespace fails at startup rather than at the
     * first request that needs it.
     */
    private fun text(name: String, faults: MutableList<String>): String =
        environment.read(name)?.takeIf { it.isNotBlank() }
            ?: "".also { faults += "$name is not set" }

    private fun model(faults: MutableList<String>): ModelConfiguration =
        ModelConfiguration(tokensADay = number(MODEL_BUDGET, DEFAULT_BUDGET, MIN_BUDGET..MAX_BUDGET, faults))

    /**
     * Both optional. The provider built from them refuses a value it does not know when the process
     * starts, so nothing is checked here.
     */
    private fun speechRecognition(): SpeechRecognitionSettingsConfiguration = SpeechRecognitionSettingsConfiguration(
        kind = environment.read(SPEECH_RECOGNITION_KIND),
        languages = environment.read(SPEECH_RECOGNITION_LANGUAGES),
    )

    private fun number(name: String, fallback: Int, allowed: IntRange, faults: MutableList<String>): Int {
        val raw = environment.read(name) ?: return fallback
        val parsed = raw.toIntOrNull()
        return when {
            parsed == null -> fallback.also { faults += "$name is not a whole number" }
            parsed !in allowed -> fallback.also { faults += "$name is outside $allowed" }
            else -> parsed
        }
    }

    private fun level(faults: MutableList<String>): Level {
        val raw = environment.read(LEVEL) ?: DEFAULT_LEVEL
        return Level.entries.firstOrNull { it.name == raw.uppercase() }
            ?: Level.INFO.also {
                faults += "$LEVEL is not one of ${Level.entries.joinToString { level -> level.name }}"
            }
    }

    /**
     * Mandatory, and at least [TOKEN_FLOOR] characters. An absent token closes the detailed health
     * report; a short one opens it to anybody willing to guess, which is worse.
     */
    private fun token(faults: MutableList<String>): Secret {
        val raw = environment.read(HEALTH_TOKEN)
        return when {
            raw == null -> Secret("").also { faults += "$HEALTH_TOKEN is not set" }
            raw.length < TOKEN_FLOOR ->
                Secret("").also { faults += "$HEALTH_TOKEN is shorter than $TOKEN_FLOOR characters" }
            else -> Secret(raw)
        }
    }

    private fun signIn(faults: MutableList<String>): SignInConfiguration {
        val appOrigin = origin(APP_ORIGIN, faults)
        val adminOrigin = origin(ADMIN_ORIGIN, faults)
        if (appOrigin.isNotEmpty() && hostOf(appOrigin) == hostOf(adminOrigin)) {
            faults += "$ADMIN_ORIGIN must differ from $APP_ORIGIN in its host"
        }
        return SignInConfiguration(
            googleClientId = text(GOOGLE_CLIENT_ID, faults),
            googleClientSecret = Secret(text(GOOGLE_CLIENT_SECRET, faults)),
            appOrigin = appOrigin,
            apiOrigin = origin(API_ORIGIN, faults),
            adminOrigin = adminOrigin,
            tokenPepper = pepper(faults),
            pepperVersion = number(TOKEN_PEPPER_VERSION, 1, 1..MAX_PEPPER_VERSION, faults),
            totpKeyset = Secret(text(TOTP_KEYSET, faults)),
        )
    }

    private fun hostOf(origin: String): String = origin.substringAfter("://").substringBefore(":")

    /**
     * A mandatory origin: scheme and host, no path and no trailing slash, so `"$origin/path"` is
     * always a well-formed address.
     */
    private fun origin(name: String, faults: MutableList<String>): String {
        val raw = environment.read(name)?.takeIf { it.isNotBlank() }
        return when {
            raw == null -> "".also { faults += "$name is not set" }
            !ORIGIN.matches(raw) ->
                "".also { faults += "$name is not an origin like https://app.example.com, with no path or slash" }
            else -> raw
        }
    }

    /**
     * Mandatory, and at least [PEPPER_FLOOR] characters: a short pepper can be guessed, and then every
     * digest it made can be computed.
     */
    private fun pepper(faults: MutableList<String>): Secret {
        val raw = environment.read(TOKEN_PEPPER)
        return when {
            raw == null -> Secret("").also { faults += "$TOKEN_PEPPER is not set" }
            raw.length < PEPPER_FLOOR ->
                Secret("").also { faults += "$TOKEN_PEPPER is shorter than $PEPPER_FLOOR characters" }
            else -> Secret(raw)
        }
    }

    public companion object {
        /**
         * The contract with the deploy. Public so that a test can pin the names, and gathered in
         * one place so that anything else needing them reads them from here instead of repeating
         * the strings.
         */
        public const val URL: String = "TALLYVANE_DB_URL"

        public const val MODEL_BUDGET: String = "TALLYVANE_MODEL_TOKENS_A_DAY"

        public const val SPEECH_RECOGNITION_KIND: String = "TALLYVANE_SPEECH_RECOGNITION_KIND"

        public const val SPEECH_RECOGNITION_LANGUAGES: String = "TALLYVANE_SPEECH_RECOGNITION_LANGUAGES"

        public const val RESUME_LINES_PER_WORKPLACE: String = "TALLYVANE_RESUME_LINES_PER_WORKPLACE"

        public const val RESUME_TYPST_PROGRAM: String = "TALLYVANE_TYPST_PROGRAM"

        private const val DEFAULT_BUDGET = 200_000
        private const val MIN_BUDGET = 1_000
        private const val MAX_BUDGET = 10_000_000

        public const val USER: String = "TALLYVANE_DB_USER"

        public const val PASSWORD: String = "TALLYVANE_DB_PASSWORD"

        public const val HEALTH_TOKEN: String = "TALLYVANE_HEALTH_TOKEN"

        public const val PORT: String = "TALLYVANE_HTTP_PORT"

        public const val LEVEL: String = "TALLYVANE_LOG_LEVEL"

        public const val POOL: String = "TALLYVANE_DB_POOL_SIZE"

        public const val GOOGLE_CLIENT_ID: String = "TALLYVANE_GOOGLE_CLIENT_ID"

        public const val GOOGLE_CLIENT_SECRET: String = "TALLYVANE_GOOGLE_CLIENT_SECRET"

        public const val APP_ORIGIN: String = "TALLYVANE_APP_ORIGIN"

        public const val API_ORIGIN: String = "TALLYVANE_API_ORIGIN"

        public const val ADMIN_ORIGIN: String = "TALLYVANE_ADMIN_ORIGIN"

        public const val TOKEN_PEPPER: String = "TALLYVANE_TOKEN_PEPPER"

        public const val TOKEN_PEPPER_VERSION: String = "TALLYVANE_TOKEN_PEPPER_VERSION"

        public const val TOTP_KEYSET: String = "TALLYVANE_TOTP_KEYSET"

        /**
         * As long as `Digests.Hmac` insists on.
         */
        public const val PEPPER_FLOOR: Int = 32

        public const val MAX_PEPPER_VERSION: Int = 1_000

        private val ORIGIN = Regex("^https?://[A-Za-z0-9.-]+(:[0-9]{1,5})?$")

        /**
         * Long enough that nobody types one by accident.
         */
        public const val TOKEN_FLOOR: Int = 40

        public const val DEFAULT_PORT: Int = 8080

        public const val DEFAULT_LEVEL: String = "INFO"

        public const val MIN_PORT: Int = 1

        public const val MAX_PORT: Int = 65_535

        public const val MIN_POOL: Int = 1

        /**
         * A sanity bound that catches a typo, not a tuning limit: the real ceiling is the server's
         * `max_connections`, which this class cannot see.
         */
        public const val MAX_POOL: Int = 32
    }
}
