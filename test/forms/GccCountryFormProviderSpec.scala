package forms

import forms.behaviours.OptionFieldBehaviours
import models.GccCountry
import play.api.data.FormError

class GccCountryFormProviderSpec extends OptionFieldBehaviours {

  val form = new GccCountryFormProvider()()

  ".value" - {

    val fieldName = "value"
    val requiredKey = "gccCountry.error.required"

    behave like optionsField[GccCountry](
      form,
      fieldName,
      validValues  = GccCountry.values,
      invalidError = FormError(fieldName, "error.invalid")
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )
  }
}
