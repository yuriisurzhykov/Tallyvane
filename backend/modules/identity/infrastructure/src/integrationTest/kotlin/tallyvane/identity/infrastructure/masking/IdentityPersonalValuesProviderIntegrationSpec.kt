package tallyvane.identity.infrastructure.masking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.identity.domain.Account
import tallyvane.identity.domain.DisplayName
import tallyvane.identity.infrastructure.IdentityStorageFactory
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.llm.masking.PersonalValueKind
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("0199a000-0000-7000-8000-0000000000a1")
private val STRANGER = Uuid.parse("0199a000-0000-7000-8000-0000000000a2")
private val AT = Instant.parse("2026-10-02T09:00:00Z")

/**
 * The provider over the real `identity` table, read through the persistence module's bookkeeping runner.
 */
class IdentityPersonalValuesProviderIntegrationSpec : StringSpec() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "gives the name, its words and the mail address of an account" {
            val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
            val accounts = IdentityStorageFactory().accounts()
            persistence.transactions.inTransaction {
                Verdict.Commit(
                    accounts.add(
                        Account(ADA, "google-1", checkNotNull(DisplayName.of("Ada Lovelace")), "ada@example.com", AT),
                    ),
                )
            }

            val values = IdentityStorageFactory().personalValues(persistence.bookkeeping).valuesOf(ADA)

            values.map { it.value.revealed() to it.kind } shouldBe listOf(
                "Ada Lovelace" to PersonalValueKind.Name,
                "Ada" to PersonalValueKind.Name,
                "Lovelace" to PersonalValueKind.Name,
                "ada@example.com" to PersonalValueKind.Email,
            )
        }

        "gives nothing for an account nobody registered" {
            val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }

            IdentityStorageFactory().personalValues(persistence.bookkeeping).valuesOf(STRANGER) shouldBe emptyList()
        }
    }
}
