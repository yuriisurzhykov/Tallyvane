package tallyvane.platform.llm.masking

import org.slf4j.Logger
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.core.Model

/**
 * A [Model] that hides an account's personal values from the model it wraps, and puts them back in the answer.
 *
 * It refuses to ask at all when a value is still in the request after masking, because sending it would leak the
 * value. The refusal is logged by spec only, so the log never holds the value.
 */
public class PersonalValuesMaskingModel(
    private val inner: Model,
    private val providers: List<PersonalValuesProvider>,
    private val log: Logger,
) : Model {
    override suspend fun ask(call: ModelCall): ModelReply {
        val values = providers.flatMap { it.valuesOf(call.onBehalfOf) }
        val masking = PersonalValueMasking(values)
        val masked = masking.mask(call.input)
        if (masking.leaksIn(masked)) {
            log.warn("Personal data could not be removed from a request of {}.", call.spec)
            return ModelReply.Unavailable("Personal data could not be removed from the request.")
        }
        val reply = inner.ask(ModelCall(call.spec, call.tier, call.instructions, masked, call.onBehalfOf))
        return if (reply is ModelReply.Answered) {
            ModelReply.Answered(masking.unmask(reply.text), reply.tokens, reply.remembered)
        } else {
            reply
        }
    }

    override fun toString(): String = "PersonalValuesMaskingModel(providers=${providers.size})"
}
