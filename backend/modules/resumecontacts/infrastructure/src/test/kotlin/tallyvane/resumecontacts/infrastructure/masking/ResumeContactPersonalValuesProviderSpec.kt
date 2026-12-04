package tallyvane.resumecontacts.infrastructure.masking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.platform.llm.masking.PersonalValue
import tallyvane.platform.llm.masking.PersonalValueKind
import tallyvane.resumecontacts.application.ResumeContactDetailsRepositoryFake
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import tallyvane.resumecontacts.infrastructure.factory.ResumeContactsInfrastructureFactory
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

class ResumeContactPersonalValuesProviderSpec :
    StringSpec(
        {
            "offers no values for an account that saved nothing" {
                val provider = ResumeContactsInfrastructureFactory().personalValues(
                    ResumeContactDetailsRepositoryFake(),
                    TransactionRunnerFake(),
                )

                provider.valuesOf(ADA).shouldBeEmpty()
            }

            "offers the name whole and by its words longer than two letters, then the mail, phone, address and links" {
                val repository = ResumeContactDetailsRepositoryFake()
                repository.save(
                    ResumeContactDetails.of(
                        ADA,
                        ResumeContactFields(
                            name = "Ada de Lovelace",
                            email = "ada@example.test",
                            phone = "+49 30 1234",
                            city = "Berlin",
                            address = "Main street 1",
                            github = "github.test/ada",
                            linkedin = "linkedin.test/ada",
                        ),
                    ),
                )
                val provider = ResumeContactsInfrastructureFactory().personalValues(repository, TransactionRunnerFake())

                provider.valuesOf(ADA).map { it.kind to it.value.revealed() } shouldContainExactly listOf(
                    PersonalValueKind.Name to "Ada de Lovelace",
                    PersonalValueKind.Name to "Ada",
                    PersonalValueKind.Name to "Lovelace",
                    PersonalValueKind.Email to "ada@example.test",
                    PersonalValueKind.Phone to "+49 30 1234",
                    PersonalValueKind.Address to "Main street 1",
                    PersonalValueKind.Link to "github.test/ada",
                    PersonalValueKind.Link to "linkedin.test/ada",
                )
            }

            "does not offer the city, and offers nothing of another account" {
                val repository = ResumeContactDetailsRepositoryFake()
                repository.save(
                    ResumeContactDetails.of(OTHER, ResumeContactFields("Grace", null, null, null, null, null, null)),
                )
                repository.save(
                    ResumeContactDetails.of(ADA, ResumeContactFields(null, null, null, "Berlin", null, null, null)),
                )
                val provider = ResumeContactsInfrastructureFactory().personalValues(repository, TransactionRunnerFake())

                provider.valuesOf(ADA).shouldBeEmpty()
                provider.valuesOf(OTHER).map(PersonalValue::kind) shouldContainExactly
                    listOf(PersonalValueKind.Name, PersonalValueKind.Name)
            }
        },
    )
